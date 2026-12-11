<p align="center">
  <strong>🇬🇧 English</strong> • <a href="README.fa.md"><strong>🇮🇷 فارسی (Persian)</strong></a>
</p>

# Bale Plus for Android (`v1.0.2`)

100% Native **Kotlin + Jetpack Compose (Material 3)** Android client powered by a zero-telemetry **Rust JNI core** (`bale_plus_core`) — zero WebView, universal multi-ABI (`arm64-v8a`, `armeabi-v7a`, `x86_64`).

> [!IMPORTANT]
> **Disclaimer (Unofficial & Non-Affiliated):**
> **Bale Plus** is an independent, community-built, open-source client. It is **NOT affiliated with, endorsed by, sponsored by, or officially connected to Bale (Bale Messenger / Bank Melli / Sadad)** in any way. All product names, logos, and trademarks are the property of their respective owners. Use at your own discretion.

Looking for the **Desktop** version (Linux / Windows)? See the separate **bale-plus-desktop** repository (`Bale-Client`).

---

## Screenshots (Desktop & Mobile)

### Desktop Experience
![Bale Plus Desktop](docs/screenshots/desktop.png)

### Mobile Experience (Native Kotlin + Jetpack Compose & Privacy Hub)
| Chat & Living Canvas | Signal-Inspired Privacy Hub |
|:---:|:---:|
| ![Bale Plus Mobile](docs/screenshots/mobile.png) | ![Bale Plus Mobile Security](docs/screenshots/mobile-security.png) |

| **Customization Studio & Living Wallpapers** |
|:---:|
| ![Customization Studio](docs/screenshots/settings-studio.png) |


---

## What Makes Bale Plus Different from Official Bale?

| Feature | Bale Plus (`v1.0.2`) | Official Bale |
| :--- | :---: | :---: |
| **Built-in Telemetry & Ad Firewall** (blocks `bale.fanoos.v1.fanoos`, `bale.report.v1.Report`, `bale.feedback.v1.FeedBack`, `sentry.hamravesh.com`, `www.googletagmanager.com`) | ✅ Local Rust allow-list firewall + live counter | ❌ Sends analytics, crash reports & ad telemetry |
| **Ghost Mode** (read without sending read receipts or typing) | ✅ One-tap toggle | ❌ Not available |
| **Anti-Delete Vault** (local archive of sender-deleted messages) | ✅ Built-in per-chat vault | ❌ Messages vanish permanently |
| **Automatic EXIF & GPS Metadata Stripper** | ✅ Strips camera/location data before upload | ❌ Not built-in |
| **OS-Level Screen Shield (`FLAG_SECURE`)** | ✅ Blocks screenshots & screen recording | ❌ Not configurable |
| **Streamer Mode & Boss Key Decoy Screen** | ✅ Instant blur + harmless notes decoy | ❌ Not available |
| **Anonymous Device Hash Rotation & Panic Wipe** | ✅ One-tap device hash rotation & instant wipe | ❌ Static device fingerprint |
| **Link Guard & UTM Tracker Stripper** | ✅ Strips `utm_*`/`fbclid` & flags Punycode phishing | ❌ Opens links directly |
| **Floating Bale Meet PIP Bubble & Native LiveKit Theater** | ✅ Draggable magnetic-snap PIP bubble | ❌ Full-screen lock-in |
| **6 Native Themes, Custom Icon Switcher & GPU Living Wallpapers** | ✅ 6 skins, 6 icons, 4 animated GPU canvases | ❌ Limited built-in themes |
| **Interactive Saved Messages & Quick Notes** | ✅ Dedicated note composer & cross-chat bookmarks | ⚠️ Basic saved chat only |
| **Universal Adaptive Layout** | ✅ Phone, Foldable, Tablet two-pane & Desktop | ⚠️ Fixed layout |
| **Open-Source & Zero-WebView Native Engine** | ✅ Auditable Rust + Kotlin Compose / `iced` GPU | ❌ Closed-source |

---

## Build from Source (Android)

```bash
# 1. Cross-compile Rust JNI core for all 3 Android ABIs
cd native-core
cargo build --release --target aarch64-linux-android
cargo build --release --target armv7-linux-androideabi
cargo build --release --target x86_64-linux-android

# 2. Copy shared libraries into jniLibs
mkdir -p ../app/src/main/jniLibs/{arm64-v8a,armeabi-v7a,x86_64}
cp target/aarch64-linux-android/release/libbale_plus_core.so ../app/src/main/jniLibs/arm64-v8a/
cp target/armv7-linux-androideabi/release/libbale_plus_core.so ../app/src/main/jniLibs/armeabi-v7a/
cp target/x86_64-linux-android/release/libbale_plus_core.so ../app/src/main/jniLibs/x86_64/

# 3. Build release APK
cd ..
gradle assembleRelease
```

- **Package ID:** `ir.unofficial.baleplus`
- **Supported ABIs:** `arm64-v8a`, `armeabi-v7a`, `x86_64` (Android 7.0+ / API 24+)


## License

MIT License — see [LICENSE](LICENSE).
