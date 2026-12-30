# Minecraft 1.4.7

e4mc Retro support for Minecraft 1.4.7. Shared game hooks and backend code live in [`shared/`](shared/).

## Loaders

- [Forge](forge/README.md) (`:targets:1.4.7-forge:build`)
- [Legacy Fabric](fabric/README.md) (`:targets:1.4.7-fabric:build`)
- [Ornithe](ornithe/README.md) (`:targets:1.4.7-ornithe:build`)

## Build

From the repository root:

```bash
./gradlew :targets:1.4.7-forge:build --configure-on-demand
./gradlew :targets:1.4.7-fabric:build --configure-on-demand
./gradlew :targets:1.4.7-ornithe:build --configure-on-demand
```

The built jars are written to `versions/1.4.7/<loader>/build/libs/`.
