# Release Signing & Packaging Guide

Release APKs and AABs built without local credentials are **unsigned** (`app-release-unsigned.apk`). Never commit private keystores or passwords to version control.

## Generate a Local Keystore

```powershell
keytool -genkey -v -keystore calc580-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias calc580
```

## Sign the Unsigned Release APK

```powershell
$bt = "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0"
& "$bt\zipalign.exe" -p -f 4 app\build\outputs\apk\release\app-release-unsigned.apk app-release-aligned.apk
& "$bt\apksigner.bat" sign --ks calc580-release.jks --ks-key-alias calc580 --out app-release-signed.apk app-release-aligned.apk
& "$bt\apksigner.bat" verify app-release-signed.apk
```

## Build Artifacts

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Unsigned Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk`
- Release App Bundle (AAB): `app/build/outputs/bundle/release/app-release.aab`
- Instrumentation Test APK: `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`

## Privacy Policy Summary

- Calc580 requires **zero** Android permissions.
- All calculations and settings remain strictly on-device.
- No data is collected, transmitted, or shared.
