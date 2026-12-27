# Commands

All class commands start with `/class`.

## For players

### `/class` and `/class info`

Open to every player. They show **your own** class only. You cannot ask
about another player.

- First line: your class, for example `Class: Juggernaut`. If you have no
  class yet, it shows `No class chosen`.
- One line per ability, with the time left, for example `Offload: 3.4s`.
  A ready ability shows `ready`, for example `Onslaught: ready`.
- A Legionary also sees the current stance, for example
  `Stance: Gladius`.

### `/class pick`

This command needs permission level 2. On a server, that means operator
(`op`). In singleplayer, it means cheats are on.

It opens the class screen again, on your current class's page. It works
only for yourself. If you do not have this permission, the command does
not appear at all.

## For server admins

The commands in this section need permission level 2 (operator, or cheats
on in singleplayer).

### `/class set <player> <class>`

Sets a player's class. Use the full class name with the mod name in front:
`infusedclasses:juggernaut`, `infusedclasses:legionary`, or
`infusedclasses:gambler`. Press Tab to complete the name.

- A name only — for example, `juggernaut` alone — does not work. The game
  reads a bare name as a Minecraft name, so it never matches a class.
- If the name is not a class, you see `Unknown or locked class`. The
  player's class does not change.
- If the name works, the player's class changes at once. Bonuses and
  points from the old class are removed, and all waits (cooldowns) reset.

### `/class select <player>`

Opens the class screen for a player, on the page of the player's current
class. Admins use this when players must pick a class again after an
update. It is also a testing tool.

## Summary

| Command | Who can use it | What it does |
|---------|----------------|--------------|
| `/class` or `/class info` | Every player | Shows your class and ability times |
| `/class pick` | Permission level 2 | Opens your class screen again |
| `/class set <player> <class>` | Permission level 2, admins | Sets a player's class |
| `/class select <player>` | Permission level 2, admins | Opens a player's class screen |

## The class screen (no command needed)

- On your first join, the class screen opens by itself.
- The server accepts your pick only after it opened the screen for you.
- If you already have a class, joining again does not open the screen.
- Your Signature and Ultimate keys do different things for each class. By
  default they are `R` and `V`. Your keys stay the same when you change
  class. See [classes.md](classes.md).
