# APK delivery requirements

The owner requires changes to be batched, with main updated once the build is complete. Do not push every incremental edit to main. Every delivered APK's source must be on GitHub.

- Finish and review the intended source, resources, tests, build configuration and release documentation locally as a batch. Because Android builds currently run in GitHub Actions, push the complete candidate to a dedicated build branch for verification. Push corrections there only as needed for a failed build.
- After verification and APK signing pass, update main once to the tested commit. Verify main contains the exact build commit before delivery, and report the commit and verification outcome with the APK. Keep unrelated work intact and disclose anything not included.
- Preserve application ID `com.garmincodex.app.personal` and the certificate pinned in `signing-certificate.sha256`. Increment versionCode for each update. Never generate another signing key or change the package to bypass a missing key.
- Use `scripts/sign-apk.ps1` for local signing and certificate verification. CI artifacts are unsigned and must not be presented as installable APKs.
- Signing material is intentionally separate from source control. Never commit private keys, passwords, or the signing-backup archive, even when asked to push all changes.
- Before delivering an APK, confirm the original keystore and private recovery archive still exist. If either is missing, recover it securely; do not silently replace the key.
- Source pushes cannot recover a lost signing key. Keep an independently stored, private backup (a secure vault or separate drive); do not rely on CI caches or a second file on the same computer as the only recovery plan.

Signing material and its recovery archive are maintained privately outside this repository. Consult the owner's local release setup for their locations; do not publish private storage paths or credentials.
