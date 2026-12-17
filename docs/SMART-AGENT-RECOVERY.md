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

## Signing, first-install migration and rollback

This fork uses a new, owner-controlled signing key. The upstream 16.3.0 APK cannot be
updated in place with a different signature. Future versions signed by the same
owner key can be updated normally without clearing app data.

CI builds and tests the source before signing. It verifies APK signature v3 and
compares the APK certificate SHA-256 with the certificate exported from the
configured keystore. For extra protection on future releases, pin that public
fingerprint using the optional repository secret MTA_EXPECTED_SIGNER_SHA256.
The private key must remain outside source control. The required repository
secrets are MTA_KEYSTORE_BASE64, MTA_STORE_PASSWORD, MTA_KEY_ALIAS and MTA_KEY_PASSWORD.
The release provides an APK, SHA256SUMS.txt, signer-sha256.txt and activate-agent.sh.
This is a pre-release until device acceptance is complete.

### Migration checklist (manual; only when the signed release is available)

1. Verify SHA-256 of your download and compare signer-sha256.txt with your local
   signing key certificate. Keep the original upstream APK and its SHA-256.
2. Record current app options and battery/permissions settings. Private app data
   and Wireless ADB pairing are not backed up by copying the APK. The manifest
   disables Android backup. Do not remove GeminiWake or modify system settings.
3. Disable the old ColorGoogle watcher/desktop search and stop its shell agent
   via the shell-only desktopsearch provider; verify that the agent exits.
4. Only then uninstall ColorGoogle and install the new APK. Open it and complete
   the setup and permissions checklist. Restore the original app options.
5. Restore the READ_LOGS grant if requested; restore battery exception and
   ColorOS background/autostart options. Follow the in-app agent activation
   instructions or run the supplied activate-agent.sh on Android through adb shell.
   Re-pair Wireless ADB using the app and turn its auto-recovery back on.
6. Verify agent status (enabled and wakeActive according to chosen options),
   GeminiWake, Hey Google, Power/CTS, desktop search, reboot, Wi-Fi recovery,
   navbar and car Bluetooth. Compare 48h battery and stability.

### Rollback

If migration fails, stop the fork watcher/desktop search and shell agent,
uninstall the fork and reinstall the saved upstream APK (16.3.0).
Both packages use the same application ID, but different signing keys.
Manually restore the original permissions, settings and Wireless ADB pairing,
then use the original 16.3.0 agent activation procedure. Do not use a factory
reset, bootloader unlock, root or system modification.
