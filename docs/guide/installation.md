# Installation

## Requirements

| Requirement | Version |
|-------------|---------|
| Minecraft | **26.4.1** (the one supported version) |
| **Fabric Loader** | `>=0.19.5` |
| **Fabric API** | Any build matching your Minecraft version |
| **Java** | 25 |
| **Side** | Same jar on **both client and server** (server-required) |

No Forge/Quilt support. 1.21.1, 26.3, 1.20.1 and 1.21.11 are superseded, no longer supported — see [version-policy.md](version-policy.md).

## Steps

1. Install Fabric Loader and Fabric API for your Minecraft version.
2. Build or fetch the jar for your version: `./gradlew build` produces `build/libs/infusedclasses-<mod>+<mc>.jar` (currently `infusedclasses-0.6.0+26.4.1.jar`). The `+<mc>` suffix must match your game exactly.
3. Drop the same jar into `mods/` on both sides:
   - Singleplayer: `.minecraft/mods/`
   - Server: the server's `mods/` folder
4. Launch. A join with no class choice opens the picker automatically.

## First run

- The picker opens on every join until the player has a class choice. Picking validates server-side and closes only on confirm — a rejected pick stays open for retry.
- The class choice is the only saved fact (survives relog and respawn). Stacks and cooldowns are transient: they do not survive relog or respawn.
- After updates you may be told to reselect: `/class select <player>`.

## Updating

Replace the old jar with the new one, keeping the same `+<mc>` suffix as your game. If your class choice doesn't carry over, reselect: `/class select <player>`.

## Troubleshooting install problems

See [faq.md](faq.md). The usual causes are a missing/old Fabric API, the wrong Minecraft version, or the jar installed on only one side.
