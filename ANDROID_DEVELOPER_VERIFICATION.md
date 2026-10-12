# Android Developer Verification

Scoop is distributed outside Google Play, so its existing package name and release signing
certificate must be registered in Android Developer Console.

## Verified app identity

- Package name: `com.scoop.app`
- Release certificate SHA-256:
  `88:73:F6:C8:8A:A8:FD:27:99:BF:3A:FE:E9:04:E5:3A:37:B2:7C:49:91:D3:0A:AB:A5:6C:84:17:6A:BB:B4:BA`
- Certificate subject: `CN=Vaibhav Sen, OU=Scoop, O=Scoop, L=, ST=, C=IN`
- Certificate validity: August 25, 2026 through January 10, 2054

The release signing configuration is in `android/app/build.gradle.kts`. It reads the local
`android/keystore.properties` file and uses the configured existing keystore for release builds.
The properties file and common keystore formats are ignored by Git. Never commit a keystore,
password, private key, or Android Developer Console ownership snippet.

## Build the ownership proof APK

Google requires this step when `com.scoop.app` is treated as an existing package name.

1. Finish identity verification and start package registration in Android Developer Console.
2. Select the eligible certificate whose SHA-256 fingerprint matches the value above.
3. In the console's **Upload APK** flow, copy the account-specific snippet.
4. Create `android/app/src/main/assets/adi-registration.properties` and paste the snippet into
   it exactly. This file is ignored by Git.
5. From `android`, build the signed arm64 release:

   ```powershell
   .\scripts\build_release_variants.ps1 -Abis arm64-v8a
   ```

6. Upload `android/app/build/outputs/apk/release/variants/Scoop-arm64-v8a.apk` to Android
   Developer Console.
7. After Google accepts the APK, delete
   `android/app/src/main/assets/adi-registration.properties`. Leaving it in place would include
   the ownership snippet in later APKs.

Do not use a debug APK. Scoop's debug build has the package suffix `.debug` and uses Android's
debug signing certificate, so it cannot prove ownership of the release package.

## Recheck a proof APK before upload

Use the Android SDK's `aapt` and `apksigner` tools and confirm all three values:

- package name is `com.scoop.app`
- SHA-256 signer digest is
  `8873f6c88aa8fd2799bf3afee904e53a37b27c4991d30aaba56c84176abbb4ba`
- APK signature verification succeeds

The colon-separated and compact SHA-256 values above are the same fingerprint.
