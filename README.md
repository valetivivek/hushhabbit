<h1 align="center">HushHabbit</h1>

<p align="center">
  <strong>A modern, distraction-free habit tracking app for Android</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform"/>
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/Min%20SDK-26-blue?style=flat-square" alt="Min SDK"/>
  <img src="https://img.shields.io/badge/License-Proprietary-red?style=flat-square" alt="License"/>
</p>

---

## ✨ Overview

**HushHabbit** is a beautifully designed, privacy-focused habit tracking application that helps you build and maintain consistent routines without the noise. Track your goals, build streaks, and stay motivated—all with a clean, minimalist interface.

## 🎯 Features

- **🎨 Modern Material 3 Design** — Beautiful, adaptive UI with dynamic theming support
- **🔥 Streak Tracking** — Stay motivated with daily streak counts and streak freeze protection
- **📅 Flexible Scheduling** — Set custom schedules with daily, weekly, or custom patterns
- **🔔 Smart Reminders** — Configurable notifications that respect your completed goals
- **📊 Statistics Dashboard** — Visualize your progress with detailed statistics
- **🏷️ Categories** — Organize goals into custom categories
- **🌙 Dark Mode** — Easy on the eyes with full dark theme support
- **💾 Offline First** — All data stored locally using Room database
- **🔒 Privacy Focused** — No accounts, no cloud sync, your data stays on your device

## 📸 Screenshots

<p align="center">
  <em>Coming soon</em>
</p>

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| **Kotlin 2.0** | Primary language with modern language features |
| **Jetpack Compose** | Declarative UI framework with Material 3 |
| **Hilt** | Dependency injection |
| **Room** | Local SQLite database with KSP |
| **DataStore** | Preferences storage |
| **WorkManager** | Background task scheduling |
| **Navigation Compose** | In-app navigation |
| **Coroutines & Flow** | Asynchronous programming |

## 📁 Project Structure

```
app/
├── src/main/java/com/hushhabbit/
│   ├── app/                    # Application setup & seeding
│   ├── core/                   # Core utilities (haptics, notifications, workers)
│   ├── data/                   # Data layer
│   │   ├── db/                 # Room database, DAOs, entities
│   │   ├── prefs/              # DataStore preferences
│   │   └── repo/               # Repositories
│   ├── di/                     # Hilt dependency injection modules
│   └── ui/                     # Presentation layer
│       ├── navigation/         # Navigation setup
│       ├── screens/            # App screens
│       │   ├── creategoal/     # Goal creation
│       │   ├── goaldetail/     # Goal details & editing
│       │   ├── settings/       # App settings
│       │   ├── stats/          # Statistics dashboard
│       │   └── tracking/       # Main tracking screen
│       └── theme/              # Material 3 theming
└── src/main/res/               # Resources (drawables, strings, etc.)
```

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK 17** or later
- **Android SDK** with API level 26+

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/HushHabbit.git
   cd HushHabbit
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory

3. **Build and Run**
   - Wait for Gradle sync to complete
   - Select a device or emulator (API 26+)
   - Click **Run ▶️**

### Build Variants

| Variant | Description |
|---------|-------------|
| `debug` | Development build with debugging enabled |
| `release` | Optimized production build with ProGuard minification |

## ⚙️ Configuration

### Notification Permissions
The app requests the following permissions:
- `POST_NOTIFICATIONS` — For reminder notifications (Android 13+)
- `SCHEDULE_EXACT_ALARM` — For precise reminder scheduling
- `RECEIVE_BOOT_COMPLETED` — To reschedule alarms after device restart

### Theme Customization
Toggle between light and dark themes in **Settings > Appearance**.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📋 Roadmap

- [ ] Widget support for home screen
- [ ] Data export/import functionality
- [ ] Habit templates library
- [ ] Weekly and monthly summary reports
- [ ] Customizable app icons

## 📄 License

**© 2026 HushHabbit. All Rights Reserved.**

This project is proprietary software. No part of this codebase may be reproduced, distributed, or used without explicit written permission from the copyright holder. See the [LICENSE](LICENSE) file for details.

## 👏 Acknowledgments

- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose)
- Icons from [Material Design Icons](https://fonts.google.com/icons)
- Architecture inspired by [Android Architecture Components](https://developer.android.com/topic/architecture)

---

<p align="center">
  Made with ❤️ for Android
</p>
