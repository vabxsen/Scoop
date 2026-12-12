# Scoop F-Droid submission bundle

This directory is a ready-to-review downstream packaging bundle for Scoop `com.scoop.app` version 1.2.8 (29), based on upstream commit `f30ffeb82398c534eaacf8f2d5445aefe8d94884`.

The bundle does not alter or push the upstream GitHub repository. Copy these two paths into a clean fork of `fdroid/fdroiddata`:

- `metadata/com.scoop.app.yml`
- `metadata/com.scoop.app/fdroid-variant.patch`

The patch creates an F-Droid build type that keeps all image, video, audio, playlist, storage, history, and Instagram-session download behavior. It disables the GitHub APK updater and yt-dlp self-update for the F-Droid build because F-Droid signs and reviews its own APKs. It also removes `REQUEST_INSTALL_PACKAGES` from that build.

The checked-in gallery runtime archive is reproducibly generated from the hash-pinned PyPI wheels listed in `android/scripts/gallery-packages.json`. The build recipe narrowly documents and ignores only that archive during the F-Droid source scan.

## Local validation completed

From the Android project directory, the patch was validated with:

```text
gradlew --offline --no-daemon :app:assembleFdroid :app:testFdroidUnitTest :app:lintFdroid
```

The result was a successful minified build, 10 passing unit tests, and lint with 0 errors. The generated APK has package `com.scoop.app`, versionName `1.2.8`, versionCode `29`, minSdk 24, arm64-v8a native libraries, no `REQUEST_INSTALL_PACKAGES` permission, and no signature, which is expected because F-Droid signs accepted builds.

## Submit to official F-Droid

1. Fork `https://gitlab.com/fdroid/fdroiddata` on GitLab.
2. Create a branch named `com.scoop.app` from current `master`.
3. Copy the two metadata paths from this bundle into the fork.
4. Run `fdroid readmeta`, `fdroid rewritemeta com.scoop.app`, `fdroid lint com.scoop.app`, and `fdroid build com.scoop.app`, or push the branch and use fdroiddata CI.
5. Commit with `New App: com.scoop.app`, push the branch to the GitLab fork, and open a merge request to `fdroid/fdroiddata:master` with the `New App` label.
6. Watch the pipeline and review thread. F-Droid maintainers make the final inclusion decision and may request changes to the documented gallery-runtime scan exception.

For every later Scoop release, update the versionName, versionCode, commit SHA, and CurrentVersion fields, then refresh and retest `fdroid-variant.patch` against that release commit.