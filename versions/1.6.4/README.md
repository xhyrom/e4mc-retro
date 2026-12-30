# Minecraft 1.6.4

e4mc Retro support for Minecraft 1.6.4. Shared game hooks and backend code live in [`shared/`](shared/).

## Loaders

- [Forge](forge/README.md) (`:targets:1.6.4-forge:build`)
- [Legacy Fabric](fabric/README.md) (`:targets:1.6.4-fabric:build`)
- [Ornithe](ornithe/README.md) (`:targets:1.6.4-ornithe:build`)

## Build

From the repository root:

```bash
./gradlew :targets:1.6.4-forge:build --configure-on-demand
./gradlew :targets:1.6.4-fabric:build --configure-on-demand
./gradlew :targets:1.6.4-ornithe:build --configure-on-demand
```

The built jars are written to `versions/1.6.4/<loader>/build/libs/`.
