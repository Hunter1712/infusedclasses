# Installation

## What you need

| You need | Version |
|----------|---------|
| Minecraft | **26.4.1** (the only supported version) |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | Any version for Minecraft 26.4.1 |
| Java | 25 |
| Where | The same jar file on the **client and the server** |

Forge and Quilt are not supported. Old Minecraft versions (1.21.1, 26.3,
1.20.1, 1.21.11) are no longer supported. See
[version-policy.md](version-policy.md).

## Steps

1. Install Fabric Loader and Fabric API for Minecraft 26.4.1.
2. Download the jar file. Its name ends with `+26.4.1`. The part after `+`
   must match your Minecraft version exactly.
3. Put the jar file in the `mods` folder:
   - Singleplayer: your `.minecraft/mods` folder
   - Server: the server's `mods` folder
4. Start the game. When you join for the first time, a screen asks you to
   pick a class.

## First time you play

- The class screen opens on every join until you pick a class.
- If the server does not accept your pick, the screen stays open. Pick
  again.
- Only your class choice is saved. Momentum, cooldowns (the wait before an
  ability is ready again), and other bonuses are **not** saved. They clear
  when you log out, die, or change class.
- After an update, an admin may ask you to pick again with
  `/class select <player>`.

## Update

1. Remove the old jar file.
2. Put the new jar file in `mods`, on the client and on the server. Keep
   the same `+26.4.1` ending.
3. If your class is gone after the update, pick a class again, or ask an
   admin for `/class select <player>`.

## If installation fails

See [faq.md](faq.md). The usual causes are: Fabric API is missing or too
old, the jar is for the wrong Minecraft version, or the jar is installed
on only one side (client or server).
