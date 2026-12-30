# Minecraft 1.14.4

e4mc Retro support for Minecraft 1.14.4. Shared game hooks and backend code live in [`shared/`](shared/).

## Loaders

- [Forge](forge/README.md) (`:targets:1.14.4-forge:build`)
- [Fabric](fabric/README.md) (`:targets:1.14.4-fabric:build`)
- [Ornithe](ornithe/README.md) (`:targets:1.14.4-ornithe:build`)
- [Quilt](quilt/README.md) (`:targets:1.14.4-quilt:build`)

## Build

From the repository root:

```bash
./gradlew :targets:1.14.4-forge:build --configure-on-demand
./gradlew :targets:1.14.4-fabric:build --configure-on-demand
./gradlew :targets:1.14.4-ornithe:build --configure-on-demand
./gradlew :targets:1.14.4-quilt:build --configure-on-demand
```

The built jars are written to `versions/1.14.4/<loader>/build/libs/`.
