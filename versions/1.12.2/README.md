# Minecraft 1.12.2

e4mc Retro support for Minecraft 1.12.2. Shared game hooks and backend code live in [`shared/`](shared/).

## Loaders

- [Forge](forge/README.md) (`:targets:1.12.2-forge:build`)
- [Legacy Fabric](fabric/README.md) (`:targets:1.12.2-fabric:build`)
- [Ornithe](ornithe/README.md) (`:targets:1.12.2-ornithe:build`)

## Build

From the repository root:

```bash
./gradlew :targets:1.12.2-forge:build --configure-on-demand
./gradlew :targets:1.12.2-fabric:build --configure-on-demand
./gradlew :targets:1.12.2-ornithe:build --configure-on-demand
```

The built jars are written to `versions/1.12.2/<loader>/build/libs/`.
