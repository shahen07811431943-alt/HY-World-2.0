# HY World GPT — Android client

Native Android application built with Kotlin and Jetpack Compose. The phone is a remote client; GPU-heavy world generation is intended to run on a separately provisioned backend, not inside the APK.

## Build requirements
- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Android SDK platform 35

Build from the repository root:

```bash
gradle -p android :app:assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`.

## Backend configuration

Set the Gradle project property `HY_WORLD_API_BASE_URL` to the backend base URL, including a trailing slash:

```properties
HY_WORLD_API_BASE_URL=https://your-host.example/
```

The app calls `POST /api/v1/worlds` to create a task and polls `GET /api/v1/worlds/{task_id}` every three seconds. The default URL is deliberately non-routable; configure a real backend before testing network submission. For Android Emulator only, `http://10.0.2.2:8000/` can be configured for a local development server. Cleartext HTTP is not enabled in the app manifest, so use HTTPS for deployed servers.

## Current backend limitation

The current FastAPI backend stores tasks in process memory and returns them as queued. It has no durable database, task queue, GPU worker, GPT coordinator, or HY-World pipeline execution. Therefore this Android integration verifies request submission/status display only; it does not yet generate a 3D world. The 3D viewer is also not implemented.

## Automated APK

GitHub Actions builds a debug APK on changes under `android/` on branch `hy-world-gpt/android-app`, or via manual workflow dispatch. Download the `HY-World-GPT-debug` artifact from the successful workflow run. Debug APKs are for testing, not Play Store release.
