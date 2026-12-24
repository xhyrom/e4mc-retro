# Changelog

## 1.1.1

- **Added** support for Minecraft 1.4.7 on Forge. **Important:** place the mod jar in the `coremods` folder on this version (not `mods`); launchers/Modrinth downloads to `mods` must be moved manually. Connecting players need the jar in `coremods` as well when using the default `cloudflared` backend.
- **Fixed** the automatic cloudflared download on macOS: the checksum is now verified against the extracted `cloudflared` binary instead of the `.tgz` archive, so it no longer always falls back to quiclime.
- **Fixed** the automatic cloudflared download on Linux when `/tmp` is on a different filesystem (e.g. tmpfs), which failed with `AtomicMoveNotSupportedException: Invalid cross-device link` and fell back to quiclime.

## 1.1.0

- **Added** new backend implementation for connections using cloudflared.

## 1.0.2

- **Added** a new configuration option: `useInsecureTLS`
  This allows disabling TLS certificate validation for relay connections.
  ⚠️ **Warning:** This is insecure and not recommended. It is strongly advised to install the Azul Zulu 8 JDK or manually import the relay certificate instead.
  See [this comment](https://github.com/xhyrom/e4mc-retro/issues/2#issuecomment-3102506009) for detailed instructions and rationale.
- **Improved TLS handling** for broker HTTP connections:
  * If `useInsecureTLS` is enabled, the client uses an insecure trust manager that disables certificate validation.
  * If disabled (default), the client first attempts to use the system-default TLS validation. If that fails, it falls back to a bundled custom trust manager using `/certs/broker.e4mc.link.cert`.

## 1.0.1

- Fixed a bug where commands would not output and could crash due to a `NullPointerException` in the `sendCommandFeedback` mixin when `getServer()` returned null.
