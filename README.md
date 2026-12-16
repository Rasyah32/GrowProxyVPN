# GrowProxy VPN Starter — Android + C++ (ARM64)

**Status: starter/diagnostic scaffold, not a working Growtopia proxy.**

This project provides:
- Android `VpnService` permission flow and foreground notification.
- ARM64-only native C++ JNI library.
- A diagnostic TUN interface restricted to the test subnet `10.77.0.0/24`.
- A GitHub Actions workflow to build a debug APK without requiring a payment card.

## Important limitation
The current native library only logs packet sizes. The VPN deliberately does **not** route all device traffic or Growtopia traffic, and does not forward packets to the internet. It is safe for checking that the Android VPN permission and native library load. It is not usable to connect to Growtopia yet.

A functional game-compatible proxy still needs a tested userspace TCP/UDP stack or tun2socks engine, correct DNS/endpoint handling, and a carefully tested forwarding path. Android `VpnService` only supplies the TUN interface; it does not automatically forward packets. See Android's official VPN documentation: https://developer.android.com/develop/connectivity/vpn

## Build APK for free with GitHub Actions
1. Create a new GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Select **Build GrowProxy APK** and press **Run workflow** (or push to `main`).
4. Open the completed workflow run, scroll to **Artifacts**, and download `GrowProxyVPN-debug`.
5. Extract the artifact and install `app-debug.apk` on Android 13 ARM64.

No credit card is required for standard GitHub Actions usage within the account's included free minutes/limits. GitHub may require account verification or impose usage limits.

## Continue development
Integrate a maintained TUN-to-socket forwarding engine and implement packet return paths before adding any default route or selecting Growtopia as an allowed app. Never enable full-device routing with the current diagnostic-only engine, because packets would be lost.
