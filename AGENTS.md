# APK delivery requirements

The owner requires every APK's changes to be pushed to GitHub before delivery. This applies to every release, including small fixes.

- Commit and push all intended source, resources, tests, build configuration and release documentation. Verify the remote branch contains the exact build commit. Do not deliver an APK built from uncommitted or unpushed changes.
- Run the relevant verification and build from that pushed commit. Report the commit and verification outcome with the APK. Keep unrelated work intact and disclose anything not included.
- Preserve application ID `com.garmincodex.app.personal` and the certificate pinned in `signing-certificate.sha256`. Increment versionCode for each update. Never generate another signing key or change the package to bypass a missing key.
- Use `scripts/sign-apk.ps1` for local signing and certificate verification. CI artifacts are unsigned and must not be presented as installable APKs.
- Signing material is intentionally separate from source control. Never commit private keys, passwords, or the signing-backup archive, even when asked to push all changes.
- Before delivering an APK, confirm the original keystore and private recovery archive still exist. If either is missing, recover it securely; do not silently replace the key.
- Source pushes cannot recover a lost signing key. Keep an independently stored, private backup (a secure vault or separate drive); do not rely on CI caches or a second file on the same computer as the only recovery plan.

Current local signing material: `C:/Users/abhim/Documents/Codex/PulseSigning`.
Current recovery archive: `outputs/Pulse-Personal-signing-backup.zip` in the parent workspace (outside this repository). It contains sensitive credentials and must remain private.
