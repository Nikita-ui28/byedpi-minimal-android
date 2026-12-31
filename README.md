# ByeDPI Minimal for Android

[Русский](README-ru.md)

An Android app with a single connect button and a small strategy selector. It runs
ByeDPI locally and uses Android's VPN permission to route device traffic through
the local proxy.

## Strategies

- **Auto** uses ByeDPI's built-in fallback (`--auto=torst`) with the documented
  disorder and TLS-record-split settings.
- **Strategies 1–8** are the numbered presets from the selector.
- **Split**, **Disorder**, and **Fake** select the corresponding ByeDPI presets.

The selected strategy is stored on the device. Changing it while connected is
disabled; disconnect first. The app does not send traffic to a remote strategy
testing service.
Strategy 1 assumes the leading `s1` in the supplied list meant `-s1`.
Strategy 7 uses `--md5sig`; some Android kernels do not support this option.

## Important

Android displays its own VPN consent dialog the first time the app connects.
This is required by Android and cannot be replaced by an in-app button. The app
does not provide an encrypted VPN, does not hide the device's IP address, and
does not send traffic to a remote server.

## Build

Open the **Actions** tab and run the Android build workflow to produce a debug
APK artifact. Building locally requires JDK 17, Android SDK/NDK, and CMake 3.22.1.
Clone with submodules and run `./gradlew assembleDebug`.

## Credits and license

This project is derived from [ByeDPIAndroid](https://github.com/dovecoteescapee/ByeDPIAndroid)
and uses [ByeDPI](https://github.com/hufrea/byedpi) and
[hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel). The Android
application is distributed under GPL-3.0; see `LICENSE`. Keep the licenses and
notices of the included dependencies when redistributing.
