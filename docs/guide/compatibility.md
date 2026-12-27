# Compatibility

## Supported versions

Only one Minecraft version is supported at a time. Download the jar file
whose name ends with that version. See
[version-policy.md](version-policy.md).

| Loader | Minecraft | Java | Jar file name ends with |
|--------|-----------|------|-------------------------|
| Fabric | 26.4.1 | 25 or newer | `+26.4.1` |

A jar file for a different Minecraft version may not load or work. Forge and
Quilt are not supported. Old versions (1.21.1, 26.3, 1.20.1, 1.21.11) are
no longer supported.

## What you need

| You need | Required? | Notes |
|----------|-----------|-------|
| Fabric Loader | Yes | 0.20.1 or newer |
| Fabric API | Yes | Any version for your Minecraft version |
| Anything else | No | No other mods are needed |

## Client and server

| Side | Required? | Why |
|------|-----------|-----|
| Server | **Yes** | The server checks class picks and abilities, and decides all damage and bonuses |
| Client | **Yes** | The client shows the class screen and the status display, and sends your key presses |

So: install the same jar file, for the same Minecraft version, on the
client and on the server. A client without the mod cannot play on a
server with the mod. A server without the mod cannot accept a client
with the mod.

## What is saved

- **Saved:** only the class choice. It stays after you log out and after
  you die, and it moves with your player data if you back up your world.
- **Not saved:** points (Momentum, Hot Hand), stances, bonuses, and waits
  (cooldowns). They clear when you log out, die, or change class.

It is safe to add this mod to a world you already play. Each player picks
a class on the next join. If you remove the mod, the saved class choice
stays in the player data but does nothing. If you install the mod again
later, the choice is still there.

## Licence

**All Rights Reserved.** See [LICENSE](../../LICENSE). You may include
this mod in a modpack if you give credit. Redistribution and changed
versions need permission. See [modpack-authors.md](modpack-authors.md).
