# ProtectionPlus Android

ProtectionPlus is the Android app shell for the offline FaceCheck scanner and MacroDroid integration.

## Included

- Home-screen launcher app named **ProtectionPlus** with a master dashboard.
- Built-in offline Google ML Kit face detector (`face-detection:16.1.7`, bundled model).
- **Scan Face Now** action: opens the device camera, captures a still image, runs local face detection, displays the result, then removes the temporary scan image.
- MacroDroid-compatible activity contract retained from FaceCheck:
  - Package: `com.facecheck.offline`
  - Activity: `com.facecheck.offline.MainActivity`
  - Launch action: `com.facecheck.offline.DETECT`
  - String extra: `image_path` (or `image_uri`)
  - Result broadcast: `com.facecheck.offline.RESULT`
  - Boolean extra: `face_detected`; additional extras: `face_count`, `result`, `error`, `request_id`
- No `INTERNET` permission. Detection and image processing stay on-device.

## Build on GitHub

1. Create a GitHub repository named `ProtectionPlus-Android`.
2. Upload the **contents** of this folder to the repository root, including `.github/workflows/android.yml`.
3. Push to `main`/`master`, or open **Actions → Build ProtectionPlus APK → Run workflow**.
4. Download the `ProtectionPlus-debug-apk` artifact from the completed workflow run. Extract it to get `app-debug.apk`.
5. Install the APK on your Android phone. The app appears in the launcher as **ProtectionPlus**.

The workflow builds with JDK 17, Android API 35, Android Gradle Plugin 8.7.2, Kotlin 2.1.20 and Gradle 8.9.

## MacroDroid integration

In MacroDroid's Launch Activity action, use:

- Package: `com.facecheck.offline`
- Activity: `com.facecheck.offline.MainActivity`
- Action: `com.facecheck.offline.DETECT`
- Extra: `image_path` = full path to the image MacroDroid captured

Listen for an Intent Received event with action `com.facecheck.offline.RESULT`. Read `face_detected` as a Boolean. `face_count` is an integer, `result` is `TRUE`/`FALSE`, and `error` is empty on successful processing.

The app sends the result broadcast specifically to MacroDroid (`com.arlosoft.macrodroid`). Do not delete a MacroDroid-created image until the result broadcast arrives. The app automatically cleans up only its own temporary camera scan files.

## Security and limitations

**Face detection is not facial identity authentication.** It only reports whether an image contains one or more faces. It does not compare a face to an enrolled owner, verify liveness, or prevent spoofing with a photograph. Keep Android's own fingerprint/PIN/password lock as the actual device authentication. The app does not unlock Android or bypass the lock screen.

The MacroDroid integration retains the legacy `image_path` interface. Android storage permissions and access to shared images vary by Android version and image location; a readable `content://` URI is preferable where possible.
