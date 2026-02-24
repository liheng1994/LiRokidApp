# LiRokidApp (Rokid CXR-M SDK configured)

This project is initialized from `CXRMSamples` and configured per Rokid Glasses SDK import docs:
- Rokid Maven repository enabled in `settings.gradle.kts`
- `com.rokid.cxr:client-m` dependency added in `app/build.gradle.kts`
- `minSdk >= 28`
- Bluetooth / Wi-Fi / Internet permissions declared in `AndroidManifest.xml`

Notes:
- `CLIENT_SECRET` and `.lc` file are sample credentials/assets and should be replaced with your own.
- Current source package names remain `com.rokid.cxrmsamples` for compatibility with sample code; app `namespace` and `applicationId` are changed to `com.liheng.lirokidapp`.
