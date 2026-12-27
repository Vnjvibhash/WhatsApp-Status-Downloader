<p align="center">
  <img src="assets/logo_banner.png" alt="WhatsApp Status Saver Banner" width="720" />
</p>

# WhatsApp Status Saver

![Version](https://img.shields.io/badge/Version-1.3%20(Code%206)-128C7E?style=for-the-badge)
![Min SDK](https://img.shields.io/badge/Android-5.0%2B%20(API%2021)-25D366?style=for-the-badge)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-075E54?style=for-the-badge)
![Kotlin](https://img.shields.io/badge/Built%20with-Kotlin-7F52FF?style=for-the-badge)

## Overview
**WhatsApp Status Saver** makes it simple to browse, preview, share, repost, and save WhatsApp and WhatsApp Business status photos and videos directly to your device. Built with Kotlin and Material 3 with full Light & Dark mode support and Edge-to-Edge UI.

---

## Download Release APK

You can download the released Android APK directly from this repository or install from Google Play:

| Item | Details |
| :--- | :--- |
| **App Name** | WhatsApp Status Saver |
| **Package ID** | `in.innovateria.wa_statussaver` |
| **Latest Version** | `v1.3` (`versionCode: 6`) |
| **Minimum Android** | Android 5.0 (API 21) |
| **Target Android** | Android 16 (API 36) |
| **Direct APK Download** | **[Download app-release.apk (v1.3)](https://github.com/Vnjvibhash/WhatsApp-Status-Downloader/raw/main/app/release/app-release.apk)** |
| **GitHub Releases** | **[All Releases](https://github.com/Vnjvibhash/WhatsApp-Status-Downloader/releases)** |

<p>
  <a href="https://github.com/Vnjvibhash/WhatsApp-Status-Downloader/raw/main/app/release/app-release.apk">
    <img alt="Download Release APK" height="60" src="https://img.shields.io/badge/Download%20Release%20APK-v1.3-25D366?style=for-the-badge&logo=android&logoColor=white" />
  </a>
  &nbsp;
  <a href="https://play.google.com/store/apps/dev?id=7465684407391262508">
    <img alt="Get it on Google Play" height="60" src="https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png" />
  </a>
</p>

> **Tip:** On Android, enable *"Install unknown apps"* for your browser or file manager if prompted when installing the APK directly.

---

## Version Updates & Changelog

All version updates of **WhatsApp Status Saver**:

| Version | Code | Target SDK | Key Updates |
| :--- | :---: | :---: | :--- |
| **v1.3** *(Latest)* | `6` | `36` | • New **WhatsApp Status Saver** logo, adaptive & monochrome icons, and banner<br>• **3D Transparent (Glassmorphic)** floating bottom navigation bar with active lift animation<br>• Full Edge-to-Edge (`WindowInsets`) support and unified Light/Dark Material 3 themes<br>• Branded top headers, `3:4` status grid cards with `DiffUtil`, improved permission card, scrollable guide dialog, and live Share/Repost/Save preview toolbar<br>• Upgraded AGP `9.5.3`, Kotlin `2.2.10`, Gradle `9.6.0`, and AndroidX/Material dependencies |
| **v1.2** | `5` | `35` | • Updated `compileSdk`/`targetSdk` to `35`, AGP `8.8.0`, Gradle `8.10.2`, JVM `19`<br>• Updated launcher assets and Play Store metadata ([`a2956e2`](https://github.com/Vnjvibhash/WhatsApp-Status-Downloader/commit/a2956e2)) |
| **v1.0.1** | `3` | `34` | • Fixed theme/configuration-change navigation state restoration ([`04187d4`](https://github.com/Vnjvibhash/WhatsApp-Status-Downloader/commit/04187d4)) |
| **v1.0.0** | `2` | `34` | • Integrated Firebase Analytics and Play Integrity support ([`d2f5987`](https://github.com/Vnjvibhash/WhatsApp-Status-Downloader/commit/d2f5987)) |
| **v1.0** | `1` | `34` | • Initial release with WhatsApp & WhatsApp Business status browsing, saving, image zoom, and video playback ([`7e34e8f`](https://github.com/Vnjvibhash/WhatsApp-Status-Downloader/commit/7e34e8f)) |

---

## Features
- **WhatsApp & WhatsApp Business Support:** Switch seamlessly between personal and business statuses.
- **One-Tap Save:** Save status images and videos to `Internal Storage/Documents/WhatsApp Status Saver`.
- **Full-Screen Image & Video Preview:** Pinch-to-zoom image viewer, Media3 ExoPlayer video controls, plus direct **Share** and **Repost** actions.
- **3D Transparent Glass Bottom Bar & Day/Night Theme:** Modern translucent floating dock with adaptive Light and Dark Mode support.
- **No Login Required:** Instant local access via Android Storage Access Framework (SAF).

---

## How to Use
1. Open WhatsApp (or WhatsApp Business) and view the status photo or video you want to save.
2. Open **WhatsApp Status Saver** and grant access to the `.Statuses` folder when prompted.
3. Browse **Images** or **Videos**, tap any item to preview, or tap the download button to save it to your device.

---

## Build Locally
1. Clone the repository:
   ```bash
   git clone https://github.com/Vnjvibhash/WhatsApp-Status-Downloader.git
   ```
2. Open the project in Android Studio (JDK 21 / AGP 9.5.3+).
3. *(Optional)* Add your `app/google-services.json` if building with Firebase Analytics enabled (local builds work without it).
4. Run `./gradlew assembleDebug` or build a signed release APK from Android Studio (**Build → Generate Signed App Bundle / APK**).

---

## Screenshots
*Below are screenshots showcasing the app's interface and functionality.*

| | | |
| :---: | :---: | :---: |
| <img src="assets/image0.png" alt="Splash Screen" width="220" /> | <img src="assets/image01.png" alt="Folder Permission" width="220" /> | <img src="assets/image1.png" alt="WhatsApp Image Statuses" width="220" /> |
| <img src="assets/image2.png" alt="WhatsApp Video Statuses" width="220" /> | <img src="assets/image3.png" alt="WhatsApp Business Statuses" width="220" /> | <img src="assets/image4.png" alt="Settings & Disclaimer" width="220" /> |

---

## Contributing
Contributions are welcome! Fork the repository and submit a pull request for improvements or bug fixes.

## License
This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for more details.

## Repository
[WhatsApp Status Saver on GitHub](https://github.com/Vnjvibhash/WhatsApp-Status-Downloader)

## Contact
- **Email:** vnjvibhash@gmail.com
- **LinkedIn:** [@Vivekajee](https://www.linkedin.com/in/Vivekajee/)
- **Twitter:** [@ImVivekajee](https://twitter.com/ImVivekajee)
