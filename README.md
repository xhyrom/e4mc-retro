<h1 align="center">
  <img src=".github/logo.png" alt="e4mc thumbnail" width="300">
</h1>

**e4mc Retro** is a backport of [e4mc](https://modrinth.com/mod/e4mc) mod, allowing you to open your Minecraft LAN world to anyone over the internet — even on older Minecraft versions.

> **⚠️ Minecraft 1.4.7 (Forge) installation:** put the downloaded `.jar` into the **`coremods`** folder, not `mods`. Modrinth and launchers cannot place Forge 1.4.7 coremods automatically — if the jar was downloaded into `mods`, move it to `coremods` before launching.

## What is e4mc?

e4mc is a reverse tunneling reverse proxy for Minecraft. In simpler terms, it's a software that allows you to temporarily expose a local Minecraft server to the internet.

## How do I use it?

Simply install the mod, and Open to LAN as normal. A public domain will appear alongside the local port. Others can simply connect to the public domain to connect to your LAN server.

On Minecraft 1.4.7 (Forge), place the mod jar in the `coremods` folder (see the note above). Connecting players need the same jar in their `coremods` folder when the host uses the default `cloudflared` backend.

## Version Support

| Version |                e4mc Retro                 |            e4mc            |
|---------|:-----------------------------------------:|:--------------------------:|
| 1.2.x   |                     ❌                     |             ❌              |
| 1.3.x   |                     ❌                     |             ❌              |
| 1.4.x   |               ✅² _(Forge)_                |             ❌              |
| 1.5.x   |                     ❌                     |             ❌              |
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