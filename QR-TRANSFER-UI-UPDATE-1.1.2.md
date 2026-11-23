# QuickDrop 1.1.2 – Connection and Transfer UI

- QR scanner orientation now follows the Android user's rotation preference (`user` orientation and unlocked scanner orientation).
- The connection-page drop animation uses larger, thin, expanding ripple outlines and continues after the peer connects.
- A successful native hotspot peer connection automatically opens File Transfers.
- Sending and receiving rows display per-file progress bars and percentage/status.
- Long-pressing a received file opens a vertically sectioned details view with file name, size, and saved path.
- Wi-Fi Direct Send and Receive now open a dedicated animated page using the same drop/ripple visual. The previous small home-page Wi-Fi Direct animation is hidden.
- Wi-Fi Direct Receive no longer lists nearby devices on screen.

Build version: 1.1.2 (versionCode 4).

Note: transfer history remains in-memory for the current app process, as in the previous release. This update is source-only; it has not been compiled or device-tested in this environment.
