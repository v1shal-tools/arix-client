# Arix Client (repo)

- `arix-client/` core mod: modules, HUD, click GUI (Yarn mappings)
- `arix-ports/` mixin ports of Polyfrost PolyFullBright / PolyCrosshair / PolyNametag (Mojang mappings)
- `.github/workflows/build.yml` builds both jars on GitHub's servers, nothing is built on your PC.

## Get the jars without building locally
1. Create a GitHub repo and upload everything in this folder (including `.github`).
2. Open the **Actions** tab -> "Build Arix jars" -> it runs on every push (or press **Run workflow**).
3. When it finishes, open the run and download `arix-client-jar` and `arix-ports-jar` from **Artifacts** (each is a zip with the jar; the `-sources` jar can be ignored).
4. Put both jars in `.minecraft/mods` together with Fabric API (and run `arix-client/tools/install-mods.ps1` for Sodium etc.).

If a job fails, open it and copy the red error lines; those are the compile errors to fix.

Licenses: GPL-3.0-or-later. Ports adapt Polyfrost PolyFullBright, PolyCrosshair and PolyNametag (GPL-3.0).
