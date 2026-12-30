<h1 align="center">
  <img src="../../.github/cloudflared.png" alt="cloudflared thumbnail" width="640">
</h1>

**Cloudflared** is a package that downloads, verifies, and runs the `cloudflared` binary so e4mc-retro can expose a local Minecraft LAN server through a Cloudflare Quick Tunnel.

It detects the operating system and architecture, downloads the matching release from Cloudflare, checks the SHA-256 checksum, and manages the tunnel process lifecycle. The binary is cached in the user's cache directory and reused on later launches.
