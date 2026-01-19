# Installation Guide - EEG Workbench Mobile

This guide provides detailed step-by-step instructions for building and installing the EEG Workbench Mobile app on your Android device.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Method 1: Using Android Studio (Recommended)](#method-1-using-android-studio-recommended)
3. [Method 2: Command Line Build](#method-2-command-line-build)
4. [Method 3: Using Gradle Wrapper Only](#method-3-using-gradle-wrapper-only)
5. [Installing on Your Device](#installing-on-your-device)
6. [Troubleshooting](#troubleshooting)
7. [Building for Release](#building-for-release)

---

## Prerequisites

### Device Requirements
- **Android Device**: Android 8.0 (Oreo, API 26) or higher
- **Storage**: At least 100MB free space
- **Network**: WiFi connection for LSL stream discovery

### Development Requirements

#### For Android Studio Method:
- **Android Studio**: Arctic Fox (2020.3.1) or newer
  - Download from: https://developer.android.com/studio
- **JDK**: Java Development Kit 17 (bundled with Android Studio)
- **RAM**: 8GB minimum, 16GB recommended
- **Disk Space**: 10GB for Android Studio + SDK

#### For Command Line Method:
- **JDK 17**: Oracle JDK or OpenJDK 17
  - Download from: https://adoptium.net/
- **Android SDK**: Can be installed standalone or via Android Studio
- **Disk Space**: 5GB for SDK and build tools

---

## Method 1: Using Android Studio (Recommended)

This is the easiest method for most users and provides a complete development environment.

### Step 1: Install Android Studio

1. Download Android Studio from https://developer.android.com/studio
2. Install Android Studio following the setup wizard
3. During installation, ensure these components are selected:
   - Android SDK
   - Android SDK Platform
   - Android Virtual Device (if you want to use an emulator)

### Step 2: Clone the Repository

```bash
# Using HTTPS
git clone https://github.com/YOUR_USERNAME/EEG-Workbench-Mobile.git

# Or using SSH
git clone git@github.com:YOUR_USERNAME/EEG-Workbench-Mobile.git

# Navigate to the project directory
cd EEG-Workbench-Mobile
```

### Step 3: Open Project in Android Studio

1. Launch Android Studio
2. Click **"Open"** or **"Open an Existing Project"**
3. Navigate to the cloned `EEG-Workbench-Mobile` folder
4. Click **"OK"**

### Step 4: Sync Gradle

1. Android Studio will automatically start syncing Gradle
2. Wait for the sync to complete (check the bottom status bar)
3. If prompted to update Gradle or Android Gradle Plugin, click **"Update"**

**Expected Output:**
```
BUILD SUCCESSFUL in 30s
```

### Step 5: Prepare Your Android Device

#### Option A: Using a Physical Device (Recommended)

1. **Enable Developer Options** on your Android device:
   - Go to **Settings → About Phone**
   - Tap **Build Number** 7 times
   - You'll see "You are now a developer!"

2. **Enable USB Debugging**:
   - Go to **Settings → System → Developer Options**
   - Enable **"USB Debugging"**

3. **Connect Device**:
   - Connect your Android device to your computer via USB
   - On your device, authorize the USB debugging connection when prompted
   - Check the **"Always allow from this computer"** option

4. **Verify Connection**:
   - In Android Studio, check the device dropdown in the toolbar
   - Your device name should appear (e.g., "Samsung Galaxy S21")

#### Option B: Using an Emulator

1. **Create Virtual Device**:
   - In Android Studio, go to **Tools → Device Manager**
   - Click **"Create Device"**
   - Select a device definition (e.g., Pixel 4)
   - Choose a system image: **API 26 or higher** (Android 8.0+)
   - Click **"Finish"**

2. **Launch Emulator**:
   - Click the green play button next to your virtual device
   - Wait for the emulator to boot up

### Step 6: Build and Run

1. **Select Run Configuration**:
   - In the toolbar, ensure "app" is selected in the configuration dropdown

2. **Select Target Device**:
   - Choose your connected device or emulator from the device dropdown

3. **Run the App**:
   - Click the green **Run** button (▶️) or press **Shift+F10**
   - Android Studio will:
     - Build the project
     - Generate the APK
     - Install it on your device
     - Launch the app automatically

4. **Monitor Build Progress**:
   - Check the **Build** tab at the bottom for progress
   - First build may take 2-5 minutes

**Expected Output:**
```
BUILD SUCCESSFUL in 45s
52 actionable tasks: 52 executed
Installing APK 'app-debug.apk' on 'Device' using adb
Installed on 1 device.
```

### Step 7: Verify Installation

1. The app should launch automatically on your device
2. You should see the **Home Screen** with "EEG Workbench Mobile"
3. Try tapping **"Search for LSL Streams"** to verify functionality

---

## Method 2: Command Line Build

For users who prefer the command line or want a lighter setup.

### Step 1: Install Prerequisites

#### Install JDK 17

**On macOS (using Homebrew):**
```bash
brew install openjdk@17
```

**On Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

**On Windows:**
- Download from https://adoptium.net/
- Run installer and follow the wizard

**Verify Installation:**
```bash
java -version
# Should show: openjdk version "17.x.x"
```

#### Install Android SDK Command Line Tools

**On macOS/Linux:**
```bash
# Download command line tools
cd ~
wget https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip
unzip commandlinetools-linux-9477386_latest.zip -d android-sdk

# Set environment variables (add to ~/.bashrc or ~/.zshrc)
export ANDROID_HOME=$HOME/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin
export PATH=$PATH:$ANDROID_HOME/platform-tools

# Install required packages
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```

**On Windows (PowerShell):**
```powershell
# Download from: https://developer.android.com/studio#command-tools
# Extract to C:\Android\android-sdk
# Add to PATH environment variable
```

### Step 2: Clone and Build

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/EEG-Workbench-Mobile.git
cd EEG-Workbench-Mobile

# Make gradlew executable (macOS/Linux only)
chmod +x gradlew

# Build debug APK
./gradlew assembleDebug

# On Windows use:
# gradlew.bat assembleDebug
```

### Step 3: Locate the APK

After successful build, find your APK at:
```
app/build/outputs/apk/debug/app-debug.apk
```

**Verify APK:**
```bash
ls -lh app/build/outputs/apk/debug/app-debug.apk
# Should show file size around 5-10 MB
```

---

## Method 3: Using Gradle Wrapper Only

The simplest method - uses the included Gradle wrapper (no separate installation needed).

### Step 1: Clone Repository

```bash
git clone https://github.com/YOUR_USERNAME/EEG-Workbench-Mobile.git
cd EEG-Workbench-Mobile
```

### Step 2: Build APK

**On macOS/Linux:**
```bash
./gradlew assembleDebug
```

**On Windows:**
```cmd
gradlew.bat assembleDebug
```

### Step 3: Wait for Build

First build downloads all dependencies (may take 5-10 minutes):
```
> Task :app:compileDebugKotlin
> Task :app:mergeDebugResources
> Task :app:processDebugManifest
> Task :app:packageDebug

BUILD SUCCESSFUL in 8m 23s
```

**APK Location:**
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Installing on Your Device

Once you have the APK file, you can install it on your Android device.

### Method A: Install via USB (ADB)

**Prerequisites:**
- Android Debug Bridge (adb) installed
- USB debugging enabled on device
- Device connected via USB

**Steps:**
```bash
# Navigate to APK directory
cd app/build/outputs/apk/debug

# Verify device connection
adb devices
# Should show: List of devices attached
#             ABC123456    device

# Install APK
adb install app-debug.apk

# Or force reinstall if already installed
adb install -r app-debug.apk
```

**Expected Output:**
```
Performing Streamed Install
Success
```

**Launch App:**
```bash
adb shell am start -n com.eegworkbench.mobile/.MainActivity
```

### Method B: Install Manually (File Transfer)

**Steps:**

1. **Transfer APK to Device:**
   - Connect device via USB
   - Copy `app-debug.apk` to your device's Download folder
   - Or use cloud storage (Google Drive, Dropbox)
   - Or email the APK to yourself

2. **Enable Unknown Sources:**
   - Go to **Settings → Security**
   - Enable **"Install unknown apps"** for your file manager
   - Or on older Android: Enable **"Unknown sources"**

3. **Install APK:**
   - Open file manager on your device
   - Navigate to Downloads folder
   - Tap on `app-debug.apk`
   - Tap **"Install"**
   - Tap **"Open"** when installation completes

### Method C: Wireless Install (ADB over WiFi)

**Steps:**

1. **Enable ADB over WiFi** (on your device):
   ```bash
   # First connect via USB
   adb tcpip 5555

   # Find device IP address
   adb shell ip addr show wlan0 | grep inet
   ```

2. **Connect Wirelessly:**
   ```bash
   # Replace 192.168.1.100 with your device IP
   adb connect 192.168.1.100:5555
   ```

3. **Install APK:**
   ```bash
   adb install app-debug.apk
   ```

4. **Disconnect:**
   ```bash
   adb disconnect
   ```

---

## Troubleshooting

### Build Issues

#### Issue: "SDK location not found"

**Solution:**
```bash
# Create local.properties file
echo "sdk.dir=/path/to/your/android/sdk" > local.properties

# macOS default: /Users/USERNAME/Library/Android/sdk
# Linux default: /home/USERNAME/Android/Sdk
# Windows default: C:\\Users\\USERNAME\\AppData\\Local\\Android\\Sdk
```

#### Issue: "Unsupported Java Version"

**Solution:**
```bash
# Check Java version
java -version

# Should be Java 17
# If not, install JDK 17 and set JAVA_HOME
export JAVA_HOME=/path/to/jdk-17
```

#### Issue: "Gradle sync failed"

**Solution:**
```bash
# Clean and rebuild
./gradlew clean
./gradlew assembleDebug

# Or in Android Studio: Build → Clean Project → Rebuild Project
```

#### Issue: "Out of memory"

**Solution:**
Add to `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=512m
```

### Installation Issues

#### Issue: "App not installed"

**Possible causes and solutions:**

1. **Insufficient storage:**
   - Free up space on your device (need ~100MB)

2. **APK corrupted:**
   - Re-download or rebuild the APK
   - Verify file size is 5-10 MB

3. **Conflicting signature:**
   - Uninstall existing version first:
   ```bash
   adb uninstall com.eegworkbench.mobile
   ```

4. **Unknown sources disabled:**
   - Enable "Install unknown apps" in Settings

#### Issue: "adb: device not found"

**Solution:**
```bash
# Restart adb server
adb kill-server
adb start-server

# Check USB connection
adb devices

# Try different USB cable/port
# Ensure USB debugging is enabled
```

#### Issue: "INSTALL_FAILED_OLDER_SDK"

**Solution:**
- Your device is running Android 7.1 or older
- This app requires Android 8.0 (API 26) or higher
- You need to upgrade your device or use a different device

### Runtime Issues

#### Issue: App crashes on launch

**Check logs:**
```bash
# View app logs
adb logcat | grep EEGWorkbench

# Or view all logs
adb logcat
```

**Common solutions:**
- Ensure Android 8.0+ (API 26+)
- Clear app data: Settings → Apps → EEG Workbench → Clear Data
- Reinstall the app

#### Issue: "No streams found"

**Solution:**
- Ensure WiFi is enabled and connected
- Check that LSL streams are broadcasting on the same network
- Try using "Simulated EEG" mode first to verify app functionality

---

## Building for Release

For production/distribution builds with optimizations.

### Step 1: Generate Signing Key

```bash
# Generate keystore
keytool -genkey -v -keystore eeg-workbench.keystore \
  -alias eeg-workbench -keyalg RSA -keysize 2048 -validity 10000

# Enter password and information when prompted
```

### Step 2: Configure Signing

Create `keystore.properties` in project root:
```properties
storeFile=/path/to/eeg-workbench.keystore
storePassword=YOUR_STORE_PASSWORD
keyAlias=eeg-workbench
keyPassword=YOUR_KEY_PASSWORD
```

Add to `.gitignore`:
```bash
echo "keystore.properties" >> .gitignore
```

### Step 3: Build Release APK

```bash
./gradlew assembleRelease
```

**Release APK location:**
```
app/build/outputs/apk/release/app-release.apk
```

### Step 4: Verify APK

```bash
# Check if APK is signed
jarsigner -verify -verbose -certs app/build/outputs/apk/release/app-release.apk
```

---

## Quick Reference

### Common Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Clean build
./gradlew clean

# Install on device
adb install app-debug.apk

# Uninstall from device
adb uninstall com.eegworkbench.mobile

# View logs
adb logcat | grep EEGWorkbench
```

### File Locations

```
APK Files:
├── Debug:   app/build/outputs/apk/debug/app-debug.apk
└── Release: app/build/outputs/apk/release/app-release.apk

Configuration:
├── App Config:     app/build.gradle.kts
├── Gradle Wrapper: gradle/wrapper/gradle-wrapper.properties
└── SDK Location:   local.properties
```

---

## Next Steps

After successful installation:

1. **Launch the app** on your device
2. **Try Simulated Mode** first to verify functionality
3. **Connect to real EEG hardware** if available
4. **Review the [README.md](README.md)** for usage instructions
5. **Check [CONTRIBUTING.md](CONTRIBUTING.md)** if you want to contribute

---

## Getting Help

If you encounter issues not covered here:

1. **Check existing issues**: https://github.com/YOUR_USERNAME/EEG-Workbench-Mobile/issues
2. **Create new issue**: Include:
   - Android version
   - Device model
   - Build command used
   - Full error message
   - Logcat output (if app crashes)

---

## Additional Resources

- [Android Developer Guide](https://developer.android.com/guide)
- [Gradle Build Tool](https://gradle.org/)
- [Lab Streaming Layer](https://github.com/sccn/labstreaminglayer)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)

---

**Last Updated:** 2026-01-19
**Version:** 1.0.0
