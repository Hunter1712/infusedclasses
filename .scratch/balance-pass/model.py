#!/usr/bin/env python3
"""Budget model v3 for .scratch/balance-pass/spec.md (grill 2026-12-31).

Same method as v2, current rules (ADR-0041..0044): offense and defense on one
600s timeline, score = DPS x EHP vs the classless iron-sword referencer
(6 damage, 1.6 hits/s), armor via the CombatRules formula. What changed:

- Juggernaut: Bulwark (-0.2 swing, +2 armor, +1 toughness), continuous
  Momentum (1 + stacks x0.0055 deal, +0.05 armor/pt, fed 1 per 10 damage
  dealt, cap 60), Charge spends 15 on its 12s lane. No Onslaught/Offload.
- Legionary: five fixed ranks (Tiro..Centurion). Good parts scale linearly
  (each rank a quarter of the climb), downsides fixed (Gladius taken x1.30,
  Scutum dealt x0.85). No Oath/Testudo/Impetus. Rank is fixed per row.
- Gambler: Crooked Dice (15% crit x1.4, 5% betrayal x0.5, Hot Hand +8pp per
  point, points by damage dealt, cap 5 pts / 55% band, crit resets),
  Roulette 20s lane, seven casino bands. No All In/Bust.

Judged candidate sets (classless, Juggernaut, Gladius, Scutum, Gambler):
the band is +/-20% of the set mean (widened from +/-10% in the tuning
round: at +/-10% the iron Tiro/Centurion means differ by 28%, more than a
fixed row can span), checked bare AND with full iron (15 armor) worn by
both fighters. Tiro and Centurion sets are judged; middle
ranks print as context against the Tiro mean. Each row averages seeds
11..20 (repeatable, less luck noise). Windows fire on their lanes and pay
their prices; speed and knockback are unpriced (the dummy does not move).

Not a game simulation: every swing lands full-charge, no shields, no
healing, no knockback. Earning follows damage actually inflicted, so the
iron check feeds slower. Mults fold post-mitigation like the settle does
(DamageSettle): armor prices the base sword hit, then deal x take x dice
scales what landed. Recompute after tuning.

Tuning knobs are the named constants below (Bulwark rows, Momentum slopes,
dice bands, rank-table endpoints). Rank middles are never hand-picked:
each row derives linearly between its endpoints (CODING_STANDARDS scaling
rule); per-point payouts stay linear, only their slopes move.

    python3 .scratch/balance-pass/model.py
"""
import random

SECONDS = 600.0
REF_RATE = 1.6            # classless iron-sword attacker, full-charge hits/s
REF_CRIT = 1.025          # universal 10% x1.25 crit, expected multiplier
D = 6.0                   # iron sword damage
IRON_ARMOR = 15.0         # full iron set: 2 + 6 + 5 + 2
SEEDS = range(11, 21)
BAND = 0.20               # judged band: within +/-20% of the set mean

# --- Tuning knobs (declared constants; tune these, nothing else) ----------
# Juggernaut (Bulwark + Momentum + Charge, ADR-0042)
BULWARK_ARMOR = 2.0
BULWARK_TOUGH = 1.0
SWING_PENALTY = -0.2
MOM_DEAL_PER = 0.0055     # deal mult per point (30 pts = x1.165 at 0.0055)
MOM_ARMOR_PER = 0.05      # armor per point
CHARGE_COST = 15.0
CHARGE_LANE = 12.0

# Gambler (Crooked Dice + Hot Hand + Roulette, ADR-0037/0044)
CRIT_BASE = 0.15
CRIT_MULT = 1.4
BETRAYAL_CHANCE = 0.05
BETRAYAL_MULT = 0.5
HH_STEP = 0.08            # crit chance per Hot Hand point
CRIT_CAP = 0.55
WHEEL_LANE = 20.0
WHEEL_WINDOW = 10.0
WHEEL_DEAL_MULT = 1.3     # High Roller / Jackpot
WHEEL_ARMOR = 3.0         # Bodyguard / Jackpot
HH_GAIN = 2.0             # Double Down

# Legionary rank tables (RotateAbility, ADR-0043): endpoints only, middles
# derive as linear quarters. Downsides are fixed constants, not curves.
GLADIUS_DEAL_EP = (1.05, 1.22)     # Tiro -> Centurion
GLADIUS_SPEED_EP = (0.1, 0.45)
GLADIUS_TAKEN = 1.30               # fixed downside
SCUTUM_ARMOR_EP = (1.0, 3.0)
SCUTUM_TOUGH_EP = (0.0, 2.0)
SCUTUM_TAKEN_EP = (1.05, 0.90)
SCUTUM_DEAL = 0.85                 # fixed downside
RANKS = ["Tiro", "Miles", "Hastatus", "Princeps", "Centurion"]


def lin(ep):
    """One consistent linear scaling: five ranks, equal quarter steps."""
    return [ep[0] + (ep[1] - ep[0]) * i / 4 for i in range(5)]


def tables():
    return (lin(GLADIUS_DEAL_EP), lin(GLADIUS_SPEED_EP), lin(SCUTUM_ARMOR_EP),
            lin(SCUTUM_TOUGH_EP), lin(SCUTUM_TAKEN_EP))


GLADIUS_DEAL, GLADIUS_SPEED, SCUTUM_ARMOR, SCUTUM_TOUGH, SCUTUM_TAKEN = tables()


def dr(armor, toughness, damage):
    """CombatRules: 1 - clamp(armor - damage/(2+toughness/4), armor*0.2, 20)/25."""
    inside = armor - damage / (2.0 + toughness / 4.0)
    return min(0.8, min(20.0, max(armor * 0.2, inside)) / 25.0)


def momentum_mult(stacks):
    return 1.0 + min(max(stacks, 0.0), 60.0) * MOM_DEAL_PER


def hh_cap_points():
    """Points where the crit band locks at CRIT_CAP (CritRule.hotHandCap)."""
    return (CRIT_CAP - CRIT_BASE) / HH_STEP if HH_STEP > 0 else 0.0


def hits(rate):
    step = 1.0 / rate
    t = step
    while t < SECONDS:
        yield t
        t += step


def simulate(cfg, worn, seed):
    rng = random.Random(seed)
    stacks = last_feed = 0.0        # Momentum
    charge_next = 0.0
    hot_hand = hh_last = 0.0        # Gambler points
    wheel_next = 0.0
    wheel_until = 0.0
    wheel_deal, wheel_armor, wheel_hh = 1.0, 0.0, 1.0
    out = in_ = 0.0
    t_prev = 0.0

    events = [(t, 0) for t in hits(cfg["rate"])] + [(t, 1) for t in hits(REF_RATE)]
    events.sort()
    for t, side in events:
        # Shared bleed: 1/s past a 5s quiet grace (never fires in a full-charge fight).
        if t - last_feed > 5.0:
            stacks = max(0.0, stacks - (t - max(last_feed + 5.0, t_prev)))
        if t - hh_last > 5.0:
            hot_hand = max(0.0, hot_hand - (t - max(hh_last + 5.0, t_prev)))

        if cfg.get("momentum") and t >= charge_next and stacks >= CHARGE_COST:
            stacks -= CHARGE_COST                # Charge (ADR-0042); speed unpriced
            charge_next = t + CHARGE_LANE
        if cfg.get("roulette") and t >= wheel_next:
            wheel_next = t + WHEEL_LANE          # Roulette lane (ADR-0044)
            wheel_until = t + WHEEL_WINDOW
            wheel_deal, wheel_armor, wheel_hh = 1.0, 0.0, 1.0
            roll = rng.random()
            if roll < 0.18 or 0.90 <= roll < 0.95:        # High Roller / Jackpot
                wheel_deal = WHEEL_DEAL_MULT
            if 0.18 <= roll < 0.36 or 0.90 <= roll < 0.95:  # Bodyguard / Jackpot
                wheel_armor = WHEEL_ARMOR
            if 0.72 <= roll < 0.90:                        # Double Down
                wheel_hh = HH_GAIN
            # Cash Out / Iron Chips: speed/knockback, unpriced. Zero: nothing.

        # Wheel effects live only inside their 10s window (live = t < wheel_until).
        live_deal = wheel_deal if t < wheel_until else 1.0
        live_armor = wheel_armor if t < wheel_until else 0.0
        live_hh = wheel_hh if t < wheel_until else 1.0

        if side == 0:  # outgoing hit on the dummy: landed base x combined mult
            combined = cfg["deal"] * live_deal
            if cfg.get("momentum"):
                combined *= momentum_mult(stacks)
            bump = False
            if cfg.get("gambler"):
                roll = rng.random()
                crit_up_to = min(CRIT_CAP, CRIT_BASE + HH_STEP * hot_hand)
                if roll < BETRAYAL_CHANCE:
                    combined *= BETRAYAL_MULT    # betrayal (still bumps)
                    bump = True
                elif roll < BETRAYAL_CHANCE + crit_up_to:
                    combined *= CRIT_MULT        # crit resets Hot Hand below
                else:
                    bump = True
            elif rng.random() < 0.10:
                combined *= 1.25                 # universal crit
            damage = D * (1.0 - dr(worn, 0.0, D)) * combined
            out += damage
            if cfg.get("momentum"):
                stacks = min(60.0, stacks + damage / 10.0)
                last_feed = t
            if cfg.get("gambler"):
                if bump:
                    hot_hand = min(hh_cap_points(), hot_hand + (damage / 10.0) * live_hh)
                else:
                    hot_hand = 0.0
                hh_last = t
        else:  # incoming hit: landed base x (attacker dice, expected) x take
            armor = worn + cfg["armor"] + live_armor
            if cfg.get("momentum"):
                armor += min(stacks, 60.0) * MOM_ARMOR_PER
            in_ += D * (1.0 - dr(armor, cfg["tough"], D)) * REF_CRIT * cfg["take"]
        t_prev = t

    dps = out / SECONDS
    ehp = 20.0 * (D * REF_RATE * REF_CRIT) / (in_ / SECONDS)
    return dps, ehp


def row(cfg, worn):
    runs = [simulate(cfg, worn, seed) for seed in SEEDS]
    dps = sum(r[0] for r in runs) / len(runs)
    ehp = sum(r[1] for r in runs) / len(runs)
    return dps, ehp


def configs():
    rows = {
        "classless": {"rate": 1.6, "deal": 1.0, "take": 1.0, "armor": 0.0, "tough": 0.0},
        "juggernaut": {"rate": 1.6 + SWING_PENALTY, "deal": 1.0, "take": 1.0,
                       "armor": BULWARK_ARMOR, "tough": BULWARK_TOUGH, "momentum": True},
        "gambler": {"rate": 1.6, "deal": 1.0, "take": 1.0, "armor": 0.0, "tough": 0.0,
                    "gambler": True, "roulette": True},
    }
    g_deal, g_speed, s_armor, s_tough, s_taken = tables()
    for i, rank in enumerate(RANKS):
        rows[f"gladius-{rank.lower()}"] = {
            "rate": 1.6 + g_speed[i], "deal": g_deal[i],
            "take": GLADIUS_TAKEN, "armor": 0.0, "tough": 0.0}
        rows[f"scutum-{rank.lower()}"] = {
            "rate": 1.6, "deal": SCUTUM_DEAL, "take": s_taken[i],
            "armor": s_armor[i], "tough": s_tough[i]}
    return rows


def main():
    cfgs = configs()
    cache = {}

    def get(name, worn):
        if (name, worn) not in cache:
            cache[(name, worn)] = row(cfgs[name], worn)
        return cache[(name, worn)]

    for worn, label in [(0.0, "bare"), (IRON_ARMOR, "iron")]:
        for judged_rank in (0, 4):
            rank = RANKS[judged_rank].lower()
            names = ["classless", "juggernaut", f"gladius-{rank}", f"scutum-{rank}", "gambler"]
            scored = {n: get(n, worn)[0] * get(n, worn)[1] for n in names}
            mean = sum(scored.values()) / len(scored)
            print(f"== {label} (worn armor {worn:g} both sides), {RANKS[judged_rank]} set: "
                  f"mean {mean:.1f}, band {mean * (1 - BAND):.1f}-{mean * (1 + BAND):.1f} ==")
            print(f"{'row':<22}{'DPS':>7}{'EHP':>7}{'score':>8}{'rel mean':>9}  verdict")
            for n in names:
                dps, ehp = get(n, worn)
                rel = scored[n] / mean
                print(f"{n:<22}{dps:>7.2f}{ehp:>7.2f}{scored[n]:>8.1f}{rel:>9.2f}  "
                      f"{'PASS' if 1 - BAND <= rel <= 1 + BAND else 'FAIL'}")
            print()
        # Middle ranks: context only, against the Tiro set mean of this reference.
        tiro = ["classless", "juggernaut", "gladius-tiro", "scutum-tiro", "gambler"]
        tiro_mean = sum(get(n, worn)[0] * get(n, worn)[1] for n in tiro) / len(tiro)
        print(f"-- {label} middle ranks (context, rel to {label} Tiro mean {tiro_mean:.1f}) --")
        print(f"{'row':<22}{'DPS':>7}{'EHP':>7}{'score':>8}{'rel mean':>9}")
        for i in (1, 2, 3):
            for stance in ("gladius", "scutum"):
                n = f"{stance}-{RANKS[i].lower()}"
                dps, ehp = get(n, worn)
                print(f"{n:<22}{dps:>7.2f}{ehp:>7.2f}{dps * ehp:>8.1f}{dps * ehp / tiro_mean:>9.2f}")
        print()


if __name__ == "__main__":
    main()
