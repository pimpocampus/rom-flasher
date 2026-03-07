# ROM Flasher

A modern, feature-rich Android app for flashing custom ROMs, stock firmware, and rooting Samsung and Motorola devices.

## Features

- **One-Click ROM Flashing** – Browse and flash custom ROMs, stock firmware, and GSIs via ADB sideload or fastboot
- **Automatic Device Detection** – Real-time USB detection with live device status (connected, unauthorized, fastboot, download mode)
- **Recovery Installation** – Install TWRP, OrangeFox, and other custom recovery images
- **Root Options** – Install Magisk, KernelSU, or SuperSU with a single tap
- **Backup & Restore** – Create and restore partition-level device backups (boot, system, data, recovery)
- **ROM Browser** – Curated catalogue of compatible ROMs with search, filtering by type, and compatibility checking
- **In-App Purchases** – Premium subscription unlocks 500+ exclusive ROMs, advanced flash options, cloud backups, and an ad-free experience
- **Real-Time Progress** – Persistent foreground notification tracks flash operations even when the app is backgrounded
- **Material 3 Design** – Beautiful dark-first UI with deep purple/coral accent palette, smooth animations, and edge-to-edge display
- **Device Compatibility** – Supported brands: **Samsung** and **Motorola** (extensible to other brands)

## Architecture

```
app/
├── data/
│   ├── models/          # Domain data classes (Device, Rom, Recovery, etc.)
│   ├── local/           # Room database entities and DAOs
│   ├── remote/          # Retrofit API service
│   ├── repository/      # Repository layer (ADB, ROM, Recovery, Backup, Billing)
│   └── service/         # FlashForegroundService (background flash operations)
├── di/                  # Hilt dependency injection module
└── ui/
    ├── screens/         # Jetpack Compose screens
    │   ├── HomeScreen
    │   ├── RomBrowserScreen
    │   ├── FlashScreen
    │   ├── RecoveryScreen
    │   ├── RootScreen
    │   ├── BackupScreen
    │   ├── SettingsScreen
    │   └── PremiumScreen
    ├── theme/           # Material 3 color scheme and typography
    ├── Navigation.kt    # NavHost graph
    └── *ViewModel.kt    # ViewModels (MVVM)
```

**Technology stack:**
| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Database | Room |
| Network | Retrofit + Moshi + OkHttp |
| Async | Kotlin Coroutines + Flow |
| Device comms | ADB / Fastboot (platform-tools) |
| Billing | Google Play Billing Library |
| Preferences | DataStore |
| Background work | WorkManager + Foreground Service |

## Screens

| Screen | Description |
|--------|-------------|
| Home | Dashboard showing connected device status and quick-action shortcuts |
| ROM Browser | Searchable/filterable list of ROMs from the backend catalogue |
| Flash | Flash options, confirmation dialog, real-time progress view |
| Recovery | Browse and install TWRP / OrangeFox recovery images |
| Root | Choose and install Magisk / KernelSU / SuperSU |
| Backup & Restore | Select partitions, create named backups, restore from list |
| Settings | Theme (light/dark/system), ADB/Fastboot paths, notifications |
| Premium | Subscription plans (monthly/yearly/lifetime) via Google Play |

## Prerequisites

- Android Studio Ladybug (2024.2.1) or newer
- JDK 17
- Android device with **USB Debugging** enabled (for ADB operations)
- Unlocked bootloader for fastboot/recovery/root operations

## Building

```bash
# Clone the repo
git clone https://github.com/pimpocampus/rom-flasher.git
cd rom-flasher

# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest
```

## Configuration

Edit `app/build.gradle.kts` to point to your backend:

```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://your-api.example.com/v1/\"")
```

The backend API should implement the endpoints defined in `RomFlasherApiService.kt`.

## In-App Purchases

Billing SKUs are defined in `BillingRepository.kt`:

| SKU | Type | Description |
|-----|------|-------------|
| `premium_monthly` | Subscription | Monthly premium access |
| `premium_yearly` | Subscription | Yearly premium access (40% saving) |
| `premium_lifetime` | One-time | Lifetime premium access |

Register these products in Google Play Console before publishing.

## Security Notes

- Flash operations are destructive. The app requires explicit user confirmation with clear warnings before any wipe operation.
- Bootloader unlocking triggers a factory reset on the device (by design, enforced by the OEM).
- All ROM downloads are SHA-256 verified before flashing.
- No root permissions are required on the host device; all operations use standard ADB/fastboot protocols.

## Supported Devices

Initial support targets:
- **Samsung**: Galaxy S-series (S20–S24), A-series, Note-series
- **Motorola**: Edge series, Moto G series

Device compatibility is maintained server-side and delivered via the `/devices` API endpoint, making it easy to add new models without an app update.

## License

MIT License – see [LICENSE](LICENSE) for details.
