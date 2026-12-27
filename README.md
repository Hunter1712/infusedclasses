# Infused Classes

Character classes for Minecraft (Fabric). Pick a class when you join. Your
class changes how you fight.

- **Juggernaut** — a strong fighter. You build Momentum by hitting and by
  getting hit. Spend it with Offload (Signature key) and Onslaught
  (Ultimate key).
- **Legionary** — sword and shield. Switch between two stances with Rotate
  (Signature key). Use Aequilibrium (Ultimate key) for a short
  power boost.
- **Gambler** — your hits depend on luck. Spin the Roulette wheel
  (Signature key) and use All In (Ultimate key) to make critical hits
  stronger.

Critical hits: a jumping hit no longer gives an automatic critical hit.
Instead, every full-charge hit (a hit with a fully charged attack) has a
10% chance to be a critical hit for x1.25 damage. This is true for every player, even with no class. The
Gambler has different chances. See [Classes](docs/guide/classes.md).

## What you need

- Minecraft **26.4.1**. Only this version is supported.
- Fabric Loader 0.20.1 or newer, Fabric API, and Java 25.
- The same jar file on the **client and the server**.
- Forge and Quilt are not supported. Old Minecraft versions (1.21.1, 26.3,
  1.20.1, 1.21.11) are no longer supported. See
  [Version policy](docs/guide/version-policy.md).

## Install

1. Install Fabric Loader and Fabric API for Minecraft 26.4.1.
2. Download the jar file. Its name ends with `+26.4.1`.
3. Put the jar file in the `mods` folder on the client and on the server.
4. Start the game. When you join for the first time, a screen asks you to
   pick a class.

Full steps: [Installation](docs/guide/installation.md).

## Report a problem

Please use [GitHub Issues](https://github.com/Hunter1712/infusedclasses/issues).
Write:

- the jar file name (it shows the mod version and the Minecraft version)
- your Minecraft, Fabric Loader, and Fabric API versions
- the error part of `logs/latest.log` (copy the text, do not send a picture)
- the steps to reproduce the problem: your class, your stance, and whether
  you played on a server or in singleplayer

## Player guide

- [Installation](docs/guide/installation.md) · [Classes](docs/guide/classes.md) · [Stances and passives](docs/guide/stances-passives.md) · [Status HUD](docs/guide/hud.md) · [Commands](docs/guide/commands.md)
- [Compatibility](docs/guide/compatibility.md) · [Version policy](docs/guide/version-policy.md) · [Modpack authors](docs/guide/modpack-authors.md) · [FAQ](docs/guide/faq.md)

## Licence

All Rights Reserved. See `LICENSE`. You may include this mod in a modpack
if you give credit. Redistribution and changed versions need permission.
