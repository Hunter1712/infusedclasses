# FAQ and problem solving

## Installation and starting the game

**Do I need Fabric API?**
Yes. Install Fabric API for Minecraft 26.4.1, Fabric Loader 0.20.1 or
newer, and Java 25. See [installation.md](installation.md).

**The game says a dependency is missing.**
Usually Fabric API is missing or too old, the jar file is for the wrong
Minecraft version, or the jar file is installed on only one side (client
or server). Install the same jar file on both sides.

**Can I join a server without this mod?**
No. Install the mod on the client and on the server. The server checks
class picks and abilities, and the client shows the class screen and the
status display. See [compatibility.md](compatibility.md).

**Can I add this mod to my existing world?**
Yes. Worlds load as normal. Each player picks a class on the next join.

## Class screen

**The class screen never opened.**
It opens on every join until you pick a class. If you rejoin with a class,
it does not open. An admin can open it again with
`/class select <player>`. If the server rejects your pick, the screen
stays open and you see a red `Unknown class` line in chat. Pick
again.

**My class is wrong after an update.**
An update can remove class choices. Pick a class again, or ask an admin
to run `/class set <player> <class>` for you.

## Playing the game

**My points are gone after I log out, die, or change class.**
This is correct. Only your class choice is saved. Momentum points, Streak,
stances, bonuses, and waits (cooldowns) are not saved. See
[stances-passives.md](stances-passives.md).

**Quick clicks give me nothing.**
Correct for your own hits. Only your full-charge hit (a hit with a fully
charged attack) gains Momentum and can be a critical hit. Wait for the
attack to charge between hits. But if another player hits you, a
Juggernaut gains Momentum from any damaging hit, at any speed.

**Onslaught did nothing, or said "Not enough Momentum".**
Onslaught needs at least 10 Momentum. It also has a 60-second wait after
each use. While Onslaught is active, each landed full-charge hit costs
2 Momentum, and
your hits deal x1.15 damage. You gain no new Momentum during this time.
Onslaught ends after 15 seconds, or when your Momentum runs out.

**Offload did nothing.**
Offload needs at least 5 Momentum. With less, you see "Not enough
Momentum" and nothing is spent. Offload also waits 10 seconds between
uses. If you press the Signature key during the wait, nothing happens.

**Rotate did nothing.**
Rotate waits 8 seconds between uses. Press the Signature key when Rotate
is ready (no number next to it in the status display).

**Do the Signature and Ultimate keys do different things for each class?**
Yes. The Signature key is Offload for Juggernaut, Rotate for Legionary,
and Roulette for Gambler. The Ultimate key is Onslaught for Juggernaut,
Aequilibrium for Legionary, and All In for Gambler. By default, Signature
is `R` and Ultimate is `V`. Your keys stay the same when you change
class. You
can change the keys in the Minecraft controls settings. The status
display and `/class info` always show ability names, so check there if
you are not sure which ability a key does.

## Report a problem

Please use [GitHub Issues](https://github.com/Hunter1712/infusedclasses/issues).
Write the jar file name, your Minecraft, Fabric Loader, and Fabric API
versions, the error part of `logs/latest.log` (copy the text, not a
picture), and the steps to reproduce the problem. Reports for wrong
loaders or wrong Minecraft versions, with no log file, are closed without
help.
