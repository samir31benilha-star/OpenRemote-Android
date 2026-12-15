# OpenRemote Android

Android controller starter for connecting to a TailRemote-compatible web viewer on a trusted LAN or VPN.

## Build
Use Android Studio with JDK 17 and Android SDK 35, then run:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Current scope
This starter provides an Android WebView controller shell. It does not yet include a remote-host implementation, screen capture, input injection, signaling server, or native USB/ADB transport. A compatible remote host must already be running and reachable at the address entered in the app.

## Network security
Use HTTPS for remote access. Cleartext HTTP is enabled for trusted local-network testing only; do not expose an unauthenticated remote-control service to the public internet.
