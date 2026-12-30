# Minecraft 1.16.5

e4mc Retro support for Minecraft 1.16.5. Shared game hooks and backend code live in [`shared/`](shared/).

## Loaders

- [Forge](forge/README.md) (`:targets:1.16.5-forge:build`)
- [Fabric](fabric/README.md) (`:targets:1.16.5-fabric:build`)
- [Quilt](quilt/README.md) (`:targets:1.16.5-quilt:build`)

## Build

From the repository root:

```bash
./gradlew :targets:1.16.5-forge:build --configure-on-demand
./gradlew :targets:1.16.5-fabric:build --configure-on-demand
./gradlew :targets:1.16.5-quilt:build --configure-on-demand
```

The built jars are written to `versions/1.16.5/<loader>/build/libs/`.
