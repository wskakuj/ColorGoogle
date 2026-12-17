# ColorGoogle 16.3.1 — Smart Agent Recovery candidate

Based on the 16.3.0 ColorOS 17 navbar fix branch, not upstream 17.0.1. Existing preferences,
app id, agent IPC, Power/CTS routing, Bluetooth and GeminiWake 0.4.6 remain unchanged.

- Distinguish an attached Binder from a verified cross-UID wake log session. Existing logd
  heartbeats detect stalls; a 45-second activation timeout covers missing callbacks.
- Restore lost log sessions via the existing Binder, before any wireless ADB activation.
  A live agent is never stopped by automatic recovery.
- Retry with 3s, 10s, 1m, 2m, 5m, 10m, then 15m cooldown. No catch-up bursts.
- Retry NSD discovery after timeouts and rediscover the local endpoint after a failure.
  Only previously paired, explicitly enabled wireless debugging is used.
- Keep diagnostics across watcher restarts: loss count/reason, session change timestamp,
  last activation attempt/error and successful attach count. No raw log capture added.
- Preserve shell-only agent bootstrapping and existing GeminiWake status contract:
  desktop-search enabled is distinct from wakeActive. No app-to-app invocation,
  microphone access, OS settings changes, or extra permissions.
- Unit tests cover duplicate endpoints, manual reset, long outages and retry cap.
- Device acceptance still required: 48h screen-off, reboot, Wi-Fi disconnect/reconnect,
  Hey Google, Power/CTS, navbar gesture (experimental), and car Bluetooth.

## Signing and rollback
Original 16.3.0 remains untouched; pre-existing branch is pinned at
2f8b9434368e0d3eb7bf1bff3cd6b3cac30befa4. Back up the installed APK before upgrading.
Do not uninstall the current app or install a debug-signature build to test an upgrade.
Android requires a matching signing certificate; the workflow only emits a release
artifact if the configured existing signer matches the installed APK's SHA-256 fingerprint.
The workflow requires the existing private key via repository secrets, never committed.
No release is claimed until build, signature verification and device test results exist.
