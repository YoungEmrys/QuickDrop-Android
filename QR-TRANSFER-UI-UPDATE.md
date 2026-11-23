# QuickDrop Stage 1.14.2 — QR and transfer UI update

Changes in this source package:

- QR scanner activity is configured for full sensor orientation; scanner launch remains orientation-unlocked.
- Removed the separate Scan Sender QR Code button. Connect to Sender now launches the scanner.
- Create Connection opens a dedicated connection screen immediately. The animated drop/ripple remains centered; the ripple expands and fades.
- The sender QR code appears automatically over the animation when the private hotspot is ready.
- Removed visible SSID, password, and address details from the connection screen and scan confirmation.
- Added a File Transfers screen with separate Sending and Receiving tabs. Outgoing files show Sending/Sent states; received files appear in Receiving after completion.
- App version incremented to 1.1.1 (versionCode 3).

## Build

Open the project root in Android Studio, allow Gradle sync, then build the debug APK using Build > Build Bundle(s) / APK(s) > Build APK(s). Install the generated APK on both QuickDrop phones for a native-to-native transfer test.

This package contains source changes only; an Android build and on-device verification have not been performed in this environment.
