# Bundled yt-dlp

`android/app/src/main/res/raw/ytdlp` is the official platform-independent zipapp from:
https://github.com/yt-dlp/yt-dlp/releases/download/2026.12.12/yt-dlp

SHA-256: `64dc23fcd1838b1c085d20b4e60c63add7d8847f93348f58f28dc91ddf9a07cf`

Verified against the release's SHA2-256SUMS. Includes yt-dlp-ejs 0.9.0.
This resource overrides the older copy in youtubedl-android 0.18.1; that
dependency supplies Python, QuickJS and the Android process wrapper.
`BundledYtDlp` atomically refreshes installed copies on app upgrade and verifies
the packaged checksum. No runtime network updates or remote JS components are enabled.

`BundledCertificates` also replaces the dependency's CA list with the certifi copy in
`assets/gallery/runtime.zip` at startup. Update certifi in `scripts/gallery-packages.json`
and rerun `scripts/bundle_gallery.py` to refresh the CAs for both engines.

When updating, change the resource and the version/hash in `BundledYtDlp`
together, and test both a fresh installation and an upgrade. Preserve upstream
license notices in the zipapp (yt-dlp Unlicense; bundled third-party components
carry their own notices).
