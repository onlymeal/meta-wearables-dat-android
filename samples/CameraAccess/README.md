# Camera Access App

A sample Android application demonstrating integration with Meta Wearables Device Access Toolkit. This app walks the SDK's camera lifecycle as explicit steps — start a session, start the preview, capture or record, stop the preview, end the session — on a single full-bleed camera screen.

## Features

- Connect to Meta AI glasses
- Explicit camera lifecycle: start/end a device session and start/stop the live preview
- Stream the camera feed from the device
- Capture photos
- Record video, with optional sound-in-video
- Keep recording while the app is backgrounded (foreground service)
- Preview and share captured photos and recorded videos
- Open the firmware update flow when required

## Prerequisites

- Android Studio Narwhal (2025.1.1) or newer
- JDK 17 or newer
- Android SDK 36 or newer
- Meta Wearables Device Access Toolkit (included as a dependency)
- A Meta AI glasses device for testing (optional for development)

## Building the app

### Using Android Studio

1. Clone this repository
1. Open the project in Android Studio
1. Add your personal access token (classic) to the `local.properties` file (see [SDK for Android setup](https://wearables.developer.meta.com/docs/develop/dat/build-integration-android#step-2-add-the-sdk-to-gradle))
1. Click **File** > **Sync Project with Gradle Files**
1. Click **Run** > **Run...** > **app**

### Building a signed release with GitHub Actions

The `CameraAccess Release Build` workflow (`.github/workflows/camera-access-release.yml`) builds a
signed release APK on JDK 17 and attaches it to the GitHub Release for the pushed tag (`v*` or
`camera-access-v*`). It can also be run manually via **workflow_dispatch**, which leaves the APK as
a workflow artifact instead.

Configure these repository secrets:

| Secret | Purpose |
| --- | --- |
| `GH_PACKAGES_TOKEN` | Classic PAT with `read:packages` to fetch the `com.meta.wearable` artifacts from GitHub Packages |
| `APPLICATION_ID` | Wearables Developer Center application ID, injected into the `mwdat_application_id` manifest placeholder |
| `CLIENT_TOKEN` | Wearables Developer Center client token, injected into the `mwdat_client_token` manifest placeholder |
| `KEYSTORE_BASE64` | Base64-encoded release keystore (`base64 -w0 release.keystore`) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias inside the keystore |
| `KEY_PASSWORD` | Key password |

All seven are required — the workflow checks them up front and fails with the list of missing ones,
because an unset secret arrives as an empty string and would otherwise surface much later as a
confusing `keystore password was incorrect` error. For a PKCS12 keystore (what `keytool` produces
by default) `KEY_PASSWORD` is the same value as `KEYSTORE_PASSWORD`.

A manual run also accepts `dev_mode`, which builds with `mwdat_application_id` and
`mwdat_client_token` set to `0` and R8 disabled. That is the Developer Mode configuration: it
skips release-channel gating, so the glasses become eligible with Developer Mode switched on in
the Meta AI app, without the project having been distributed. The APK is still signed with the
release keystore so it installs over a production build, its filename is suffixed `-devmode`, and
the workflow refuses to publish it to a Release.

The same settings work locally — put `mwdat_application_id`, `mwdat_client_token`,
`release_store_file`, `release_store_password`, `release_key_alias`, and `release_key_password` in
`local.properties`, or pass them as `-P` properties. When the release signing settings are absent,
the release build falls back to the checked-in `sample.keystore`.

`scripts/generate_release_keystore.sh` in the repository root generates a keystore and prints both
its base64 encoding and the certificate SHA-256 fingerprint to register in the Wearables Developer
Center.

## Running the app

1. Turn 'Developer Mode' on in the Meta AI app.
1. Launch the app.
1. Press the "Connect" button to complete app registration.
1. Tap "Start Session" to connect to your glasses, then "Preview" to begin the live camera feed.
1. Use the on-screen controls to:
   - Capture photos
   - Record video, toggling the microphone for sound-in-video
   - Preview and share captured photos and recorded videos
   - Stop the preview, end the session, or disconnect from the device
1. If a firmware update is required, tap "Update firmware".

## Troubleshooting

For issues related to the Meta Wearables Device Access Toolkit, please refer to the [developer documentation](https://wearables.developer.meta.com/docs/develop/dat/) or visit our [discussions forum](https://github.com/facebook/meta-wearables-dat-android/discussions)

## License

This source code is licensed under the license found in the LICENSE file in the root directory of this source tree.
