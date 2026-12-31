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
  (your skill key).
- Numbers always round up. You never see `0`: when the time is over, the
  number disappears.
- A second number can follow after a dot, like `Charge 12s · 6s`. This
  extra number shows how long a bonus will still last. When the extra
  number is gone, the bonus is gone. One exception: after Roulette, you
  also see the result name, like `· Jackpot 8s`, so you know what you
  rolled.

## Lines for each class

| Line | Juggernaut | Legionary | Gambler |
|------|------------|-----------|---------|
| Stance | — | `Gladius` or `Scutum` (no number) | — |
| Ability (skill key) | `Charge` | `Rotate` | `Roulette` |
| Points | `Momentum` | — | `Hot Hand` |

Points lines show only when the points are above zero, and counts show
one decimal (for example, `12.6`). The Momentum line shows your points.
While the 5-second timer runs, it also shows that time (for example,
`12.0 · 5s`). This number is the time before you start losing points.
After that time, you lose 1.0 points per second, and the number is gone.
The Hot Hand line shows points, not a percent.

Extra numbers by class:

- **Juggernaut:** after Charge, the time left of the speed bonus.
- **Legionary:** your stance. While Last Stand is coming back, a row
  shows the name and the time left (for example, `Last Stand 42s`).
  After a killing blow, Morale time rides after a dot (for example,
  `Last Stand · Morale 4s`). Rotate itself shows no extra number.
- **Gambler:** after Roulette, the result name (High Roller, Bodyguard,
  Cash Out, Iron Chips, Double Down, or Jackpot) and the time left. Zero
  shows no extra number.

The names are always ability names, never key names. So the display stays
correct if you change your keys in the controls settings. The command
`/class info` shows the same times in chat, with one decimal (for
example, `Charge: 3.4s`).

## When the display hides

The display hides when:

- you open a screen (for example, inventory),
- you hide the HUD with `F1`,
- you have no class.

There is no setting to move or turn off this text. The text uses only
words and numbers, with no pictures.
