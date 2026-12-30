# Status display (HUD)

While you have a class, the mod shows small text on the left side of your
screen. This small text is called the HUD (heads-up display), or status
display. It is the only place that shows your class state during a fight,
so watch it there.

## How to read it

Each line shows a name, then a number.

- **Name with a number** (bright text): the ability is waiting. The number
  is the seconds left. For example, `Roulette 13s` means Roulette is ready
  again in 13 seconds.
- **Name with no number** (dim text): the ability is ready. Press its key
  (your Signature or Ultimate key).
- Numbers always round up. You never see `0`: when the time is over, the
  number disappears.
- A second number can follow after a dot, like `Offload 10s · 5s`. This
  extra number shows how long a bonus will still last. When the extra
  number is gone, the bonus is gone. One exception: after Roulette, you
  also see the result name, like `· Jackpot 8s`, so you know what you
  rolled.

## Lines for each class

| Line | Juggernaut | Legionary | Gambler |
|------|------------|-----------|---------|
| Stance | — | `Gladius` or `Scutum` (no number) | — |
| Ability 1 (Signature key) | `Offload` | `Rotate` | `Roulette` |
| Ability 2 (Ultimate key) | `Onslaught` | `Aequilibrium` | `All In` |
| Points | `Momentum` | — | `Hot Hand` |

Points lines show only when the points are above zero, and counts show
one decimal (for example, `12.6`). The Momentum line shows your points.
While the 5-second timer runs, it also shows that time (for example,
`12.0 · 5s`). This number is the time before you start losing points.
After that time, you lose 1.0 points per second, and the number is gone.
At 15 points or more, it also shows your level name, for example
`22.0 · 5s · Braced`. The Hot Hand line shows points, not a percent.

Extra numbers by class:

- **Juggernaut:** after Offload, the time left of the speed bonus. After
  Onslaught, the time left of Onslaught.
- **Legionary:** your stance, with your rank and points beside it (for
  example, `Tiro · 7.0`; at the top it reads `Centurion · 200.0`). Rotate
  itself shows no extra number. After Aequilibrium, the time left of
  Aequilibrium.
- **Gambler:** after Roulette, the result name (Edge, Ward, Haste,
  Jackpot, or Bust) and the time left. Zero shows no extra number. After
  All In, the time left of All In.

The names are always ability names, never key names. So the display stays
correct if you change your keys in the controls settings. The command
`/class info` shows the same times in chat, with one decimal (for
example, `Offload: 3.4s`).

## When the display hides

The display hides when:

- you open a screen (for example, inventory),
- you hide the HUD with `F1`,
- you have no class.

There is no setting to move or turn off this text. The text uses only
words and numbers, with no pictures.
