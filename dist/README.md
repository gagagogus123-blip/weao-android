# Update manifests

These files are used by the sideloaded app's built-in updater:

- `update.json` — manifest served from the latest GitHub release.
- `gist-update.json` — mirror served from a public gist.

Release assets must be named `WEAO.apk` and `update.json`. The SHA-256 in both manifests
must match the uploaded APK.
