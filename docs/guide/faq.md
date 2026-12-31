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
Momentum and Hot Hand points clear on logout, death, and class change.
A Legionary's Last Stand save is ready again after you log out, die, or
change class. See [stances-passives.md](stances-passives.md).

**Quick weak hits give me very little.**
Hits earn by damage dealt: 1 point per 10 damage. A weak hit deals less
damage, so it earns less, and it can still be a critical hit. Being hit
gains nothing.

**Charge did nothing.**
Charge needs at least 10 Momentum. With less, nothing happens and
nothing is spent. Your Momentum bar on screen shows your count. Charge
also waits 12 seconds between uses. If you press the skill key during
the wait, nothing happens.

**Rotate did nothing.**
Press the skill key when Rotate is ready (no number next to it in the
status display). Wait times: see [Stances and passives](stances-passives.md).

**Is there one skill key, or two?**
One. The skill key is Charge for Juggernaut, Rotate for Legionary, and
Roulette for Gambler. By default it is `V`. Your key stays the same when
you change class. You can change it in the Minecraft controls settings.
The status display and `/class info` always show ability names, so check
there if you are not sure which ability the key does.

## Report a problem

Please use [GitHub Issues](https://github.com/Hunter1712/infusedclasses/issues).
Write the jar file name, your Minecraft, Fabric Loader, and Fabric API
versions, the error part of `logs/latest.log` (copy the text, not a
picture), and the steps to reproduce the problem. Reports for wrong
loaders or wrong Minecraft versions, with no log file, are closed without
help.
