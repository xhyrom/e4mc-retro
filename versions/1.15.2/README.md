# Minecraft 1.15.2

e4mc Retro support for Minecraft 1.15.2. Shared game hooks and backend code live in [`shared/`](shared/).

## Loaders

- [Forge](forge/README.md) (`:targets:1.15.2-forge:build`)
- [Fabric](fabric/README.md) (`:targets:1.15.2-fabric:build`)
- [Quilt](quilt/README.md) (`:targets:1.15.2-quilt:build`)

## Build

From the repository root:

```bash
./gradlew :targets:1.15.2-forge:build --configure-on-demand
./gradlew :targets:1.15.2-fabric:build --configure-on-demand
./gradlew :targets:1.15.2-quilt:build --configure-on-demand
```

The built jars are written to `versions/1.15.2/<loader>/build/libs/`.
