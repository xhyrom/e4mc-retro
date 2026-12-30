<h1 align="center">
  <img src=".github/logo.png" alt="e4mc thumbnail" width="300">
</h1>

**e4mc Retro** is a backport of [e4mc](https://modrinth.com/mod/e4mc) mod, allowing you to open your Minecraft LAN world to anyone over the internet — even on older Minecraft versions.

## What is e4mc?

e4mc is a reverse tunneling reverse proxy for Minecraft. In simpler terms, it's a software that allows you to temporarily expose a local Minecraft server to the internet.

## How do I use it?

Simply install the mod, and Open to LAN as normal. A public domain will appear alongside the local port. Others can simply connect to the public domain to connect to your LAN server.

On Minecraft 1.4.7 and 1.5.2 (Forge), place the mod jar in the `coremods` folder (not `mods`). Connecting players need the same jar in their `coremods` folder when the host uses the default `cloudflared` backend. The 1.4.7 and 1.5.2 Legacy Fabric and Ornithe builds are regular mods and go in `mods`.

## Troubleshooting

### Mixin 0.7–0.8 compatibility (Minecraft 1.9–1.12.2)

If the game crashes with `org.spongepowered.asm.service.ServiceInitialisationException: ModLauncher is not available`, install the [Mixin 0.7-0.8 Compatibility](https://modrinth.com/mod/mixincompat) mod. This is caused by a Mixin version conflict with other mods such as JustEnoughIDs and SevPatches.

## Architecture

e4mc Retro builds one jar for each Minecraft version and mod loader, but they share build logic and backend libraries in one branch.

### Shared libraries

- `libs/neth`: shaded Netty and QUIC dependencies used by the tunnel backends.
- `libs/cloudflared`: cloudflared download, checksum, and process management.

### Version adapters

Each Minecraft version has one shared adapter in `versions/<minecraft>/shared/`. It contains the backend and game hooks for that version. The modules under `versions/<minecraft>/{forge,fabric,ornithe,quilt,rift}/` add the loader entrypoint and metadata.

The supported Minecraft versions, loaders, mappings, and loader versions are listed in `gradle/targets.json`. Adding a target means adding an entry there and the version adapter files. Code shared by the loaders of one Minecraft version lives once in `versions/<minecraft>/shared/`.

Build one target with:

```bash
./gradlew :targets:<minecraft>-<loader>:build --configure-on-demand
```

The output jar is written to `versions/<minecraft>/<loader>/build/libs/e4mc-retro_<loader>-<version>+<minecraft>.jar`.

## Version Support

| Version |                e4mc Retro                 |            e4mc            |
|---------|:-----------------------------------------:|:--------------------------:|
| 1.2.x   |                     ❌                     |             ❌              |
| 1.3.x   |                     ❌                     |             ❌              |
| 1.4.x   |     ✅² _(Forge, Legacy Fabric, Ornithe)_     |             ❌              |
| 1.5.x   |     ✅² _(Forge, Legacy Fabric, Ornithe)_     |             ❌              |
| 1.6.x   |                    ✅²                     |             ❌              |
| 1.7.x   |    ✅ _(Forge, Legacy Fabric, Ornithe)_    |             ❌              |
| 1.8.x   |    ✅ _(Forge, Legacy Fabric, Ornithe)_    |             ❌              |
| 1.9.x   |    ✅ _(Forge, Legacy Fabric, Ornithe)_    |             ❌              |
| 1.10.x  |    ✅ _(Forge, Legacy Fabric, Ornithe)_    |             ❌              |
| 1.11.x  |    ✅ _(Forge, Legacy Fabric, Ornithe)_    |             ❌              |
| 1.12.x  |    ✅ _(Forge, Legacy Fabric, Ornithe)_    |             ❌              |
| 1.13.x  | ✅ _(Forge, Legacy Fabric, Ornithe, Rift)_ |             ❌              |
| 1.14.x  |    ✅ _(Forge, Fabric, Ornithe, Quilt)_    |             ❌              |
| 1.15.x  |        ✅ _(Forge, Fabric, Quilt)_         |             ❌              |
| 1.16.x  |        ✅ _(Forge, Fabric, Quilt)_         |             ❌              |
| 1.17.x  |                     ❌                     | ✅ _(Forge, Fabric, Quilt)_ |
| 1.18.x  |                     ❌                     | ✅ _(Forge, Fabric, Quilt)_ |
| 1.19.x  |                     ❌                     | ✅ _(Forge, Fabric, Quilt)_ |
| 1.20.x  |                     ❌                     | ✅ _(Forge, Fabric, Quilt)_ |
| 1.21.x  |                     ❌                     | ✅ _(Forge, Fabric, Quilt)_ |

¹ Currently in testing and development, not released yet. You can build it yourself or explore its progress in other branches within this repository.
² Must launch with Java 8.