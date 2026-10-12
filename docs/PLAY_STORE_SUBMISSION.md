# Google Play submission

The Play edition is a separate `playRelease` build of Scoop. It accepts direct HTTPS
video and audio file URLs, but does not offer streaming-site extraction, playlists,
FFmpeg conversion, or in-app APK updates. Do not upload the GitHub `release` APK to
Google Play.

## Build and verify

Use a unique, increasing Play version code. Code `33` (`1.3.1-play-beta1`) has
already been uploaded to Play Console. The next build uses code `34` and name
`1.3.1-play-beta2`; confirm the highest version code in Play Console before any
later upload.

```powershell
cd android
.\gradlew.bat :app:bundlePlayRelease :app:testPlayReleaseUnitTest '-PscoopVersionCode=34' '-PscoopVersionName=1.3.1-play-beta2'
```

Upload `android/app/build/outputs/bundle/playRelease/app-playRelease.aab`. The
`fastlane/metadata/android/en-US` listing and `images/phoneScreenshots` directory
contain Play-edition copy and screenshots. Inspect the generated bundle, including
its manifest and native libraries, before each upload. Test a Play-distributed build
on a physical device or Play's internal track; a local APK smoke test does not prove
Play App Signing or Play-delivered splits work.

## Console work

1. Create the Play app with package name `app.scoop.com`. The GitHub APK remains
   `com.scoop.app`, so the two editions install separately; Play cannot update an
   existing GitHub installation or migrate its local app data automatically. Set up
   Play App Signing and retain the upload key securely.
2. Use `https://vabxsen.github.io/Scoop/privacy/` for the Play Console Privacy Policy
   field and confirm it is live and matches the in-app About link. Complete App content, Data safety,
   content rating, target audience, ads, and store listing forms against the exact
   Play build. The app has no Scoop account, ads or analytics, but contacts user-supplied
   sites and supports optional Instagram sign-in for image galleries. Verify the final
   third-party SDK and WebView disclosures rather than assuming "no data collected."
3. Declare the `specialUse` foreground-service type for user-initiated local media
   downloads. Provide a short demo video showing an active download and its persistent
   notification if Play Console requests it. Explain why the task must continue while
   the app is backgrounded.
4. Explain optional Instagram sign-in under App access if reviewers need an account to
   reach a feature. Give them a usable test account or instructions for reviewing the
   direct-link flow without sign-in; do not put personal credentials in source control.
5. Upload to internal testing first. Review Play's pre-launch report, policy warnings,
   device coverage, crashes and ANRs, then use a closed test. A personal developer
   account created after November 13, 2023 normally needs at least 12 opted-in testers
   continuously for 14 days before requesting production access.

The app's gallery support may still receive a copyright or platform-policy review.
Publishing is not guaranteed by a clean local build. Use only media that the user owns
or has permission to save, and keep the listing aligned with the build being reviewed.
