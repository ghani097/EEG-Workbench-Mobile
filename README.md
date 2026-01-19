# EEG Workbench Mobile

Android application for real-time EEG visualization and analysis via Lab Streaming Layer (LSL).

![Android](https://img.shields.io/badge/Android-8.0+-green.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-blue.svg)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-purple.svg)
![License](https://img.shields.io/badge/license-MIT-blue.svg)

## Table of Contents

- [Getting Started](#getting-started)
- [Features](#features)
- [Screenshots](#screenshots)
- [Requirements](#requirements)
- [Installation](#installation)
- [Usage](#usage)
- [Project Structure](#project-structure)
- [LSL Integration](#lsl-integration)
- [Building](#building)
- [Dependencies](#dependencies)
- [Contributing](#contributing)
- [License](#license)
- [Related Projects](#related-projects)
- [Version History](#version-history)
- [Documentation](#documentation)
- [Contact](#contact)

## Getting Started

**New to this app?** Here's what you need:

1. **Device Requirements:** Android 8.0 (Oreo) or higher
2. **Installation:** Follow the [Installation Guide](INSTALLATION.md) to build and install the APK
3. **First Run:** Use the built-in "Simulated EEG" mode to test the app without hardware
4. **UI Overview:** Check out the [UI Guide](UI_GUIDE.md) to see what each screen does
5. **Connect Hardware:** Once familiar, connect to real EEG hardware via LSL

**Quick Links:**
- [Installation Instructions](INSTALLATION.md) - Detailed setup guide
- [UI Guide](UI_GUIDE.md) - Visual overview of all screens
- [Usage Instructions](#usage) - How to use the app (below)

## Features

### LSL Stream Connection
- **Auto Discovery**: Discover LSL streams on your local network
- **Simulated Mode**: Built-in simulated EEG for testing without hardware
- **Background Streaming**: Continuous data collection via foreground service

### Real-Time Visualization
- **Signal Plot**: Multi-channel EEG waveform display
- **Band Powers**: Delta, Theta, Alpha, Beta, Gamma power bars
- **Cognitive Metrics**: Engagement, Focus, Relaxation gauges

### EEG Data Validation
Same 5-criteria validation as desktop version:
- Amplitude Range
- Frequency Content
- Spectral Slope (1/f)
- Channel Correlation
- Temporal Dynamics

### Modern Android Stack
- **Kotlin** - 100% Kotlin codebase
- **Jetpack Compose** - Modern declarative UI
- **Material 3** - Latest Material Design
- **Hilt** - Dependency injection
- **Coroutines & Flow** - Reactive data streams

## Screenshots

*Coming soon*

**For detailed UI mockups and screen descriptions, see:** [UI_GUIDE.md](UI_GUIDE.md)

## Requirements

- Android 8.0 (API 26) or higher
- Network access for LSL stream discovery

## Installation

### Quick Start

**Option 1: Android Studio (Recommended)**
1. Clone the repository
2. Open in Android Studio (Arctic Fox or newer)
3. Connect your Android device (enable USB debugging) or start an emulator
4. Click Run (▶️) or press Shift+F10

**Option 2: Command Line**
```bash
# Clone repository
git clone https://github.com/YOUR_USERNAME/EEG-Workbench-Mobile.git
cd EEG-Workbench-Mobile

# Build debug APK
./gradlew assembleDebug

# APK will be at: app/build/outputs/apk/debug/app-debug.apk

# Install on connected device
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Detailed Installation Guide

**For comprehensive step-by-step instructions including:**
- Prerequisites and requirements
- Android Studio setup
- Device preparation (USB debugging, emulator setup)
- Building for release
- Troubleshooting common issues

**See:** [INSTALLATION.md](INSTALLATION.md)

### APK Download

*Coming soon - check releases*

## Usage

### 1. Connect to a Stream

1. Open the app
2. Tap **"Search for LSL Streams"**
3. Select a discovered stream or use **"Simulated EEG"** for testing
4. Tap **"Connect"**

### 2. Monitor EEG

Once connected, you'll see:
- Real-time signal waveforms
- Band power distribution
- Cognitive metrics (engagement, focus, relaxation)

### 3. Validate EEG

1. Tap **"Validate EEG"** button
2. Wait for analysis (collects 5 seconds of data)
3. Review the resemblance score and criteria breakdown

## Project Structure

```
app/src/main/java/com/eegworkbench/mobile/
├── EEGWorkbenchApp.kt          # Application class
├── MainActivity.kt              # Entry point
├── data/
│   ├── lsl/
│   │   └── LSLClient.kt        # LSL stream handling
│   ├── processing/
│   │   ├── SignalProcessor.kt  # FFT, filtering, metrics
│   │   └── EEGValidator.kt     # Data validation
│   └── repository/
│       └── EEGRepository.kt    # Data coordination
├── di/
│   └── AppModule.kt            # Hilt dependency injection
├── domain/
│   └── model/
│       └── EEGModels.kt        # Data classes
└── ui/
    ├── Navigation.kt           # Navigation graph
    ├── theme/
    │   ├── Theme.kt           # Material theme
    │   └── Type.kt            # Typography
    ├── screens/
    │   ├── HomeScreen.kt      # Stream discovery
    │   ├── MonitorScreen.kt   # Main visualization
    │   └── ValidationScreen.kt # EEG validation
    └── components/
        ├── SignalPlot.kt      # Waveform display
        ├── BandPowerChart.kt  # Band power bars
        └── MetricGauge.kt     # Circular gauges
```

## LSL Integration

The app uses a custom LSL client that:

1. **Discovery**: Uses UDP multicast (224.0.0.1:16571) to find LSL streams
2. **Streaming**: Receives data chunks and buffers them
3. **Simulation**: Provides realistic simulated EEG for testing

For real LSL hardware support, you'll need to add the native liblsl library.

## Building

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

## Dependencies

| Library | Purpose |
|---------|---------|
| Jetpack Compose | UI Framework |
| Material 3 | Design System |
| Hilt | Dependency Injection |
| Navigation Compose | Screen navigation |
| MPAndroidChart | Chart visualizations |
| DataStore | Preferences storage |
| Coroutines | Async operations |

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push and open a Pull Request

## License

MIT License - see [LICENSE](LICENSE)

## Related Projects

- [EEG-Workbench](https://github.com/YOUR_USERNAME/EEG-Workbench) - Desktop Python version
- [Lab Streaming Layer](https://github.com/sccn/labstreaminglayer) - LSL protocol

## Version History

- **v1.0.0** (2026-01-19)
  - Initial release
  - LSL stream discovery and connection
  - Simulated EEG mode
  - Real-time signal visualization
  - Band power display
  - Cognitive metrics
  - EEG data validation

## Documentation

- **[INSTALLATION.md](INSTALLATION.md)** - Comprehensive installation guide with troubleshooting
- **[UI_GUIDE.md](UI_GUIDE.md)** - Visual guide to all screens and UI components
- **[README.md](README.md)** - This file (overview and quick start)

## Contact

For issues and feature requests, please use GitHub Issues.
