# UI Guide - EEG Workbench Mobile

Visual guide to the EEG Workbench Mobile user interface, screens, and navigation flow.

## Table of Contents

1. [App Overview](#app-overview)
2. [Navigation Flow](#navigation-flow)
3. [Screen Details](#screen-details)
4. [UI Components](#ui-components)
5. [Color Scheme](#color-scheme)
6. [Icons Reference](#icons-reference)

---

## App Overview

EEG Workbench Mobile features a clean, modern Material Design 3 interface with three main screens for discovering, monitoring, and validating EEG data streams.

**Technology Stack:**
- **UI Framework:** Jetpack Compose
- **Design System:** Material Design 3
- **Theme:** Dark mode with blue primary color
- **Typography:** Sans-serif, responsive sizing

---

## Navigation Flow

```
┌─────────────────────────────────────────────────────────────┐
│                      APP NAVIGATION FLOW                     │
└─────────────────────────────────────────────────────────────┘

    ┌─────────────────┐
    │   APP LAUNCH    │
    └────────┬────────┘
             │
             ▼
    ┌─────────────────┐
    │   HOME SCREEN   │ ◄─────────────┐
    │  (Discovery)    │                │
    └────────┬────────┘                │
             │                         │
             │ Tap "Connect"           │
             │                         │
             ▼                         │
    ┌─────────────────┐                │
    │ MONITOR SCREEN  │                │
    │ (Visualization) │                │
    └────────┬────────┘                │
             │                         │
             │ Tap "Validate"          │
             │                         │
             ▼                         │
    ┌─────────────────┐                │
    │VALIDATION SCREEN│                │
    │ (Data Quality)  │                │
    └────────┬────────┘                │
             │                         │
             │ Tap "Continue"          │
             │ or Back Button          │
             │                         │
             └─────────────────────────┘


NAVIGATION GESTURES:
═══════════════════════════════════════════════════════════════

Home → Monitor:        Tap "Connect" button on stream card
Monitor → Home:        Tap back button or "Disconnect" icon
Monitor → Validation:  Tap "Validate EEG Data" button
Validation → Monitor:  Tap back button or "Continue"
```

---

## Screen Details

### Screen 1: Home Screen (Discovery)

**Route:** `home` (start destination)

```
╔════════════════════════════════════════════════════════════╗
║  ← EEG Workbench                                           ║  ← Top AppBar (Blue)
╠════════════════════════════════════════════════════════════╣
║                                                            ║
║                         🧠                                 ║  ← Psychology Icon
║                   (80dp x 80dp)                            ║     (Blue #2196F3)
║                                                            ║
║               EEG Workbench Mobile                         ║  ← Title (22sp, Bold)
║          Real-time EEG visualization via LSL               ║  ← Subtitle (14sp)
║                                                            ║
║  ┌──────────────────────────────────────────────────────┐ ║
║  │  🔍  Search for LSL Streams                          │ ║  ← Search Button
║  └──────────────────────────────────────────────────────┘ ║     (Full width)
║                                                            ║
║  ┌ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┐ ║
║    WHILE SEARCHING:                                        ║
║  │  ⟳  Searching for streams...                         │ ║  ← Loading State
║  └ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┘ ║
║                                                            ║
║  Available Streams                                         ║  ← Section Header
║  ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓ ║
║  ┃ 🧪  Simulated EEG                                    ┃ ║  ← Stream Card 1
║  ┃     8 channels • 250 Hz                              ┃ ║     (Elevated surface)
║  ┃     localhost                                        ┃ ║
║  ┃                                    [  Connect  ]     ┃ ║  ← Connect Button
║  ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛ ║
║                                                            ║
║  ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓ ║
║  ┃ 📡  OpenBCI-Stream                                   ┃ ║  ← Stream Card 2
║  ┃     16 channels • 256 Hz                             ┃ ║
║  ┃     192.168.1.100                                    ┃ ║
║  ┃                                    [  Connect  ]     ┃ ║
║  ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛ ║
║                                                            ║
║  ┌ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┐ ║
║    IF NO STREAMS FOUND:                                    ║
║  │  📡  No LSL Streams Found                           │ ║  ← Empty State
║  │      Tap search to discover streams on your network │ ║
║  └ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┘ ║
║                                                            ║
║  ┌ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┐ ║
║    IF CONNECTION ERROR:                                    ║
║  │  ⚠  Connection failed: Network timeout              │ ║  ← Error State
║  └ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┘ ║     (Red background)
║                                                            ║
╚════════════════════════════════════════════════════════════╝

INTERACTIONS:
─────────────────────────────────────────────────────────────
• Tap "Search for LSL Streams" → Starts UDP multicast discovery
• Tap "Connect" on stream card → Connects to stream and navigates to Monitor
• Streams auto-refresh during search
• Pull down to refresh stream list
```

**Key Features:**
- Stream discovery via LSL protocol
- Shows simulated EEG option for testing
- Displays stream metadata (channels, sample rate, hostname)
- Connection status feedback
- Empty state when no streams found

---

### Screen 2: Monitor Screen (Visualization)

**Route:** `monitor`

```
╔════════════════════════════════════════════════════════════╗
║  ← EEG Monitor                          ✓  🔗  ✕          ║  ← Top AppBar
║    Connected: Simulated EEG                                ║     Validate | Link | Disconnect
╠════════════════════════════════════════════════════════════╣
║                                                            ║
║  ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓ ║
║  ┃  ✓  Connected                                        ┃ ║  ← Status Card
║  ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛ ║     (Green background)
║                                                            ║
║  ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓ ║
║  ┃ EEG Signal                                           ┃ ║  ← Signal Plot Card
║  ┃ ┌──────────────────────────────────────────────────┐ ┃ ║
║  ┃ │ ╭─────╮      ╭───╮         ╭──╮                 │ ┃ ║  ← Channel 1 (Blue)
║  ┃ │╭╯     ╰╮    ╱     ╲       ╱    ╲                │ ┃ ║
║  ┃ ││       │   ╱       ╲     ╱      ╲               │ ┃ ║  ← Channel 2 (Red)
║  ┃ │╰╮     ╭╯  ╱         ╲   ╱        ╲──            │ ┃ ║
║  ┃ │ ╰─────╯  ╱           ╲─╱                        │ ┃ ║  ← Channel 3 (Green)
║  ┃ │    ╱╲   ╱╲          ╱╲   ╱╲                     │ ┃ ║
║  ┃ │   ╱  ╲ ╱  ╲        ╱  ╲ ╱  ╲                    │ ┃ ║  ← Channel 4 (Yellow)
║  ┃ │  ╱    ╲    ╲      ╱    ╲    ╲                   │ ┃ ║
║  ┃ │ ╱      ╲    ╲────╱      ╲────╲                  │ ┃ ║  ← Up to 8 channels
║  ┃ └──────────────────────────────────────────────────┘ ┃ ║     Different colors
║  ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛ ║     Dark background
║                                                            ║     200dp height
║  ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓ ║
║  ┃ Cognitive Metrics                                    ┃ ║  ← Metrics Card
║  ┃ ┌────────────┬────────────┬────────────────────┐   ┃ ║
║  ┃ │     ⊚      │     ⊚      │         ⊚          │   ┃ ║  ← Circular Gauges
║  ┃ │   ╱   ╲    │   ╱███╲    │      ╱█████╲       │   ┃ ║     Arc indicators
║  ┃ │  │  56 │   │  │ 72  │   │     │  43   │      │   ┃ ║     Show 0-100%
║  ┃ │   ╲   ╱    │   ╲███╱    │      ╲█████╱       │   ┃ ║
║  ┃ │    ─ ─     │    ─█─     │       ─███─        │   ┃ ║
║  ┃ │     56%    │     72%    │        43%         │   ┃ ║  ← Percentage
║  ┃ │ Engagement │   Focus    │    Relaxation      │   ┃ ║  ← Labels
║  ┃ └────────────┴────────────┴────────────────────┘   ┃ ║
║  ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛ ║
║                                                            ║
║  ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓ ║
║  ┃ Band Powers                                          ┃ ║  ← Band Powers Card
║  ┃ ┌──────────────────────────────────────────────────┐ ┃ ║
║  ┃ │   8.2μV  12.5μV  15.3μV  9.1μV   6.4μV          │ ┃ ║  ← Values
║  ┃ │     █      ██      ███     █      █             │ ┃ ║
║  ┃ │     █      ██      ███     ██     █             │ ┃ ║  ← Colored bars
║  ┃ │     █      ██      ███     ██     █             │ ┃ ║     Normalized height
║  ┃ │     █      ██      ███     ███    █             │ ┃ ║
║  ┃ │     █      ██      ███     ███    ██            │ ┃ ║
║  ┃ │   ─────  ──────  ───────  ──────  ─────         │ ┃ ║
║  ┃ │   Delta   Theta    Alpha    Beta   Gamma        │ ┃ ║  ← Band names
║  ┃ │  (Purple) (Blue)  (Green) (Orange) (Red)        │ ┃ ║     150dp height
║  ┃ └──────────────────────────────────────────────────┘ ┃ ║
║  ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛ ║
║                                                            ║
║  ┌──────────────────────────────────────────────────────┐ ║
║  │       ✓  Validate EEG Data                           │ ║  ← Validate Button
║  └──────────────────────────────────────────────────────┘ ║     (Full width, filled)
║                                                            ║
╚════════════════════════════════════════════════════════════╝

INTERACTIONS:
─────────────────────────────────────────────────────────────
• ← Back button → Disconnects and returns to Home
• ✓ Validate icon → Navigates to Validation screen
• ✕ Disconnect icon → Disconnects and returns to Home
• "Validate EEG Data" button → Navigates to Validation screen
• All charts update in real-time (30-60 FPS)
• Scrollable content for smaller screens
```

**Key Features:**
- Real-time multi-channel waveform visualization
- 8 different colors for up to 8 channels
- Cognitive metrics with circular gauge indicators
- Band power distribution bar chart
- Live connection status indicator
- Background data collection via foreground service

**Technical Details:**
- **Signal Plot:** Canvas-based rendering with automatic downsampling
- **Update Rate:** 30 Hz display refresh
- **Buffer Size:** Displays last 5 seconds of data
- **Colors:**
  - Engagement: Blue (#2196F3)
  - Focus: Green (#4CAF50)
  - Relaxation: Cyan (#45B7D1)

---

### Screen 3: Validation Screen (Data Quality)

**Route:** `validation`

```
╔════════════════════════════════════════════════════════════╗
║  ← EEG Validation                                          ║  ← Top AppBar
╠════════════════════════════════════════════════════════════╣
║                                                            ║
║  ┌ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┐ ║
║    LOADING STATE:                                          ║
║  │                    ⟳                                  │ ║  ← Spinner (80dp)
║  │                                                       │ ║
║  │           Analyzing EEG data...                      │ ║
║  │    Collecting 5 seconds of data for validation      │ ║
║  └ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┘ ║
║                                                            ║
║  ┌──────────────────────────────────────────────────────┐ ║
║  │ VALIDATION RESULT:                                   │ ║
║  │                                                      │ ║
║  │                    ╭──────╮                          │ ║
║  │                 ╱            ╲                       │ ║  ← Score Circle
║  │               ╱                ╲                     │ ║     (150dp diameter)
║  │              │       85%        │                    │ ║     Color-coded:
║  │              │                  │                    │ ║     Green ≥70%
║  │               ╲   EEG Score    ╱                     │ ║     Orange 50-69%
║  │                 ╲            ╱                       │ ║     Red <50%
║  │                    ╰──────╯                          │ ║
║  │                                                      │ ║
║  │       ✓ Data appears to be real EEG                 │ ║  ← Verdict
║  └──────────────────────────────────────────────────────┘ ║     (Green = pass)
║                                                            ║
║  ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓ ║
║  ┃ Validation Criteria                                  ┃ ║  ← Criteria Card
║  ┃ ┌──────────────────────────────────────────────────┐ ┃ ║
║  ┃ │ Amplitude Range                                  │ ┃ ║
║  ┃ │ ████████████████████░░░░  92%  ✓                │ ┃ ║  ← Progress bar
║  ┃ │                                                  │ ┃ ║     + percentage
║  ┃ │ Frequency Content                                │ ┃ ║     + status icon
║  ┃ │ ████████████████░░░░░░░░  78%  ✓                │ ┃ ║
║  ┃ │                                                  │ ┃ ║
║  ┃ │ Spectral Slope (1/f)                             │ ┃ ║
║  ┃ │ ████████████████████░░░░  85%  ✓                │ ┃ ║
║  ┃ │                                                  │ ┃ ║
║  ┃ │ Channel Correlation                              │ ┃ ║
║  ┃ │ ██████████████░░░░░░░░░░  65%  ✓                │ ┃ ║
║  ┃ │                                                  │ ┃ ║
║  ┃ │ Temporal Dynamics                                │ ┃ ║
║  ┃ │ ████████████████████████  90%  ✓                │ ┃ ║
║  ┃ └──────────────────────────────────────────────────┘ ┃ ║
║  ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛ ║
║                                                            ║
║  ┌ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┐ ║
║    IF WARNINGS EXIST:                                      ║
║  │ ⚠ Warnings                                          │ ║  ← Warnings Card
║  │                                                     │ ║     (Orange background)
║  │ • Low signal amplitude in channel 3                │ ║
║  │ • Unusual frequency distribution                   │ ║
║  └ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┘ ║
║                                                            ║
║  ┌──────────────────────┐  ┌──────────────────────────┐  ║
║  │  ↻  Re-validate      │  │      Continue            │  ║  ← Action Buttons
║  └──────────────────────┘  └──────────────────────────┘  ║     Outlined | Filled
║                                                            ║
╚════════════════════════════════════════════════════════════╝

VALIDATION CRITERIA EXPLAINED:
─────────────────────────────────────────────────────────────

1. Amplitude Range (Expected: 10-100 μV)
   • Checks if signal amplitudes are within typical EEG range
   • Too low → May be noise or poor contact
   • Too high → May be artifacts or EMG

2. Frequency Content (Expected: 1-50 Hz dominant)
   • Analyzes spectral distribution
   • EEG should have most power in delta-gamma range (0.5-50 Hz)
   • DC offset or line noise indicates problems

3. Spectral Slope (1/f) (Expected: -1 to -3)
   • Natural EEG follows 1/f power law
   • Flat spectrum → Random noise
   • Steep slope → Artifacts

4. Channel Correlation (Expected: 0.3-0.8)
   • Checks if channels show realistic correlation
   • Too low → Independent noise on each channel
   • Too high → Channels might be shorted

5. Temporal Dynamics (Expected: varying patterns)
   • Checks for realistic temporal variation
   • Flat signal → Not real neural activity
   • Periodic patterns → Artifacts or simulation

INTERACTIONS:
─────────────────────────────────────────────────────────────
• ← Back button → Returns to Monitor screen
• "Re-validate" → Runs validation again with new data
• "Continue" → Returns to Monitor screen
• Validation runs automatically on screen entry
```

**Key Features:**
- 5-criteria validation algorithm
- Visual score indicator (circular progress)
- Detailed criterion breakdown with progress bars
- Warning messages for specific issues
- Re-validation capability

**Validation States:**
1. **Loading:** Collecting and analyzing data (5 seconds)
2. **Result:** Shows score and detailed breakdown
3. **Empty:** Not enough data accumulated yet

---

## UI Components

### Custom Components

#### 1. SignalPlot Component

```
┌─────────────────────────────────────────────────────────┐
│ Component: SignalPlot.kt                                │
│ Type: Canvas-based custom composable                    │
│ Size: 200dp height, fillMaxWidth                        │
├─────────────────────────────────────────────────────────┤
│ Features:                                               │
│ • Multi-channel waveform rendering                      │
│ • 8 predefined colors for channels                      │
│ • Automatic downsampling for performance                │
│ • Dark background (#1E1E1E)                             │
│ • Real-time updates (30-60 FPS)                         │
│ • Auto-scaling per channel                              │
├─────────────────────────────────────────────────────────┤
│ Channel Colors:                                         │
│ 1. Blue    (#2196F3)    5. Magenta (#E91E63)           │
│ 2. Red     (#F44336)    6. Teal    (#009688)           │
│ 3. Green   (#4CAF50)    7. Cyan    (#00BCD4)           │
│ 4. Yellow  (#FFEB3B)    8. Orange  (#FF9800)           │
└─────────────────────────────────────────────────────────┘
```

#### 2. BandPowerChart Component

```
┌─────────────────────────────────────────────────────────┐
│ Component: BandPowerChart.kt                            │
│ Type: Canvas-based bar chart                            │
│ Size: 150dp height, fillMaxWidth                        │
├─────────────────────────────────────────────────────────┤
│ Frequency Bands:                                        │
│                                                         │
│   Delta (0.5-4 Hz)  → Purple (#9C27B0)                 │
│   Theta (4-8 Hz)    → Blue   (#2196F3)                 │
│   Alpha (8-13 Hz)   → Green  (#4CAF50)                 │
│   Beta (13-30 Hz)   → Orange (#FF9800)                 │
│   Gamma (30-50 Hz)  → Red    (#F44336)                 │
│                                                         │
├─────────────────────────────────────────────────────────┤
│ Layout:                                                 │
│ • 5 vertical bars with labels                           │
│ • Values displayed above bars                           │
│ • Band names below bars                                 │
│ • Bars normalized to max power                          │
└─────────────────────────────────────────────────────────┘
```

#### 3. MetricGauge Component

```
┌─────────────────────────────────────────────────────────┐
│ Component: MetricGauge.kt                               │
│ Type: Circular arc gauge                                │
│ Size: 80dp diameter                                     │
├─────────────────────────────────────────────────────────┤
│ Visual Structure:                                       │
│        ╭─────╮                                          │
│      ╱   72%   ╲      ← Percentage in center           │
│     │           │                                       │
│      ╲  Focus  ╱       ← Label below                   │
│        ╰─────╯                                          │
│                                                         │
│ Arc Properties:                                         │
│ • 180° sweep (half circle)                              │
│ • Stroke width: 12dp                                    │
│ • Color: Based on metric type                           │
│ • Smooth animation on value change                      │
└─────────────────────────────────────────────────────────┘
```

---

## Color Scheme

### Primary Colors

```
╔════════════════════════════════════════════════════════╗
║                   COLOR PALETTE                         ║
╠════════════════════════════════════════════════════════╣
║                                                         ║
║  PRIMARY COLORS:                                        ║
║  ┌──────────────┬──────────────┬──────────────┐       ║
║  │   Primary    │ Primary Dark │  Secondary   │       ║
║  │   #2196F3    │   #1976D2    │   #45B7D1    │       ║
║  │   ████████   │   ████████   │   ████████   │       ║
║  │   (Blue)     │ (Dark Blue)  │   (Cyan)     │       ║
║  └──────────────┴──────────────┴──────────────┘       ║
║                                                         ║
║  STATUS COLORS:                                         ║
║  ┌──────────────┬──────────────┬──────────────┐       ║
║  │   Success    │   Warning    │    Error     │       ║
║  │   #4CAF50    │   #FF9800    │   #F44336    │       ║
║  │   ████████   │   ████████   │   ████████   │       ║
║  │   (Green)    │  (Orange)    │    (Red)     │       ║
║  └──────────────┴──────────────┴──────────────┘       ║
║                                                         ║
║  BAND COLORS:                                           ║
║  ┌───────┬───────┬───────┬───────┬───────┐            ║
║  │ Delta │ Theta │ Alpha │  Beta │ Gamma │            ║
║  │#9C27B0│#2196F3│#4CAF50│#FF9800│#F44336│            ║
║  │ ████  │ ████  │ ████  │ ████  │ ████  │            ║
║  │Purple │ Blue  │ Green │Orange │  Red  │            ║
║  └───────┴───────┴───────┴───────┴───────┘            ║
║                                                         ║
║  DARK THEME:                                            ║
║  ┌──────────────┬──────────────┬──────────────┐       ║
║  │  Background  │   Surface    │Surface Light │       ║
║  │   #1E1E1E    │   #2D2D2D    │   #3D3D3D    │       ║
║  │   ████████   │   ████████   │   ████████   │       ║
║  │ (Very Dark)  │   (Dark)     │ (Mid Dark)   │       ║
║  └──────────────┴──────────────┴──────────────┘       ║
║                                                         ║
╚════════════════════════════════════════════════════════╝
```

### Typography

```
┌────────────────────────────────────────────────────────┐
│ TYPOGRAPHY SCALE (Material Design 3)                   │
├────────────────────────────────────────────────────────┤
│                                                        │
│ Display Large:   57sp, Regular  → Main titles         │
│ Headline Large:  32sp, Bold     → Screen headers      │
│ Headline Medium: 28sp, Bold     → Card headers        │
│ Title Large:     22sp, Bold     → Section titles      │
│ Title Medium:    16sp, Medium   → Subsection titles   │
│ Body Large:      16sp, Regular  → Main body text      │
│ Body Medium:     14sp, Regular  → Secondary text      │
│ Label Large:     14sp, Medium   → Button text         │
│ Label Small:     11sp, Medium   → Captions            │
│                                                        │
│ Font Family: Sans-serif (System default)              │
│ Line Height: 1.5x font size                           │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## Icons Reference

All icons are from **Material Icons** (androidx.compose.material.icons.filled):

```
╔════════════════════════════════════════════════════════╗
║                    ICONS USED                           ║
╠════════════════════════════════════════════════════════╣
║                                                         ║
║ HOME SCREEN:                                            ║
║  🧠 Psychology      → App logo / header icon           ║
║  🔍 Search          → Search button                    ║
║  📡 WifiFind        → Empty state icon                 ║
║  🧪 Science         → Simulated stream icon            ║
║  📡 Sensors         → Real stream icon                 ║
║  ⚠ Error           → Error state icon                  ║
║                                                         ║
║ MONITOR SCREEN:                                         ║
║  ← ArrowBack       → Back navigation                   ║
║  ✓ VerifiedUser    → Validate action icon              ║
║  🔗 LinkOff         → Disconnect icon                  ║
║  ✓ CheckCircle     → Connected status                  ║
║  ⟳ Sync            → Connecting status                 ║
║                                                         ║
║ VALIDATION SCREEN:                                      ║
║  ← ArrowBack       → Back navigation                   ║
║  ⟳ Refresh         → Re-validate button                ║
║  ⚠ Warning         → Warnings card icon                ║
║  ℹ Info            → Empty state icon                  ║
║  ✓ Check           → Criteria passed                   ║
║  ! PriorityHigh    → Criteria warning                  ║
║  ✕ Close           → Criteria failed                   ║
║                                                         ║
╚════════════════════════════════════════════════════════╝
```

---

## Responsive Design

The app uses responsive layouts that adapt to different screen sizes:

```
┌─────────────────────────────────────────────────────────┐
│ RESPONSIVE LAYOUT STRATEGY                              │
├─────────────────────────────────────────────────────────┤
│                                                         │
│ SMALL SCREENS (< 600dp width):                          │
│ • Vertical scrolling enabled for all content           │
│ • Signal plot uses full width                           │
│ • Metrics arranged in single row (3 columns)           │
│ • Cards stack vertically                                │
│                                                         │
│ MEDIUM SCREENS (600-840dp width):                       │
│ • More spacing between elements                         │
│ • Same layout as small screens                          │
│ • Larger touch targets (48dp minimum)                   │
│                                                         │
│ LARGE SCREENS (> 840dp width):                          │
│ • Content max width: 840dp                              │
│ • Centered on screen                                    │
│ • Extra padding on sides                                │
│                                                         │
│ ORIENTATION:                                            │
│ • Portrait: Default layouts (optimized)                 │
│ • Landscape: Same layouts with scrolling                │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## Accessibility Features

```
┌─────────────────────────────────────────────────────────┐
│ ACCESSIBILITY FEATURES                                  │
├─────────────────────────────────────────────────────────┤
│                                                         │
│ ✓ Content descriptions for all interactive elements    │
│ ✓ Minimum touch target size: 48x48dp                   │
│ ✓ High contrast colors (WCAG AA compliant)             │
│ ✓ Text scaling support (up to 200%)                    │
│ ✓ Screen reader compatible (TalkBack)                  │
│ ✓ No color-only information conveyance                 │
│ ✓ Focus indicators for keyboard navigation             │
│ ✓ Semantic headings and landmarks                      │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## Performance Considerations

```
┌─────────────────────────────────────────────────────────┐
│ PERFORMANCE OPTIMIZATIONS                               │
├─────────────────────────────────────────────────────────┤
│                                                         │
│ SIGNAL PLOT:                                            │
│ • Canvas rendering (no view hierarchy overhead)        │
│ • Automatic downsampling for large datasets            │
│ • 30 FPS update rate (balanced performance/smoothness) │
│ • Recomposition only when data changes                 │
│                                                         │
│ DATA COLLECTION:                                        │
│ • Background service for continuous streaming          │
│ • Buffered data flow (not blocking UI thread)          │
│ • Efficient FFT using existing library                 │
│                                                         │
│ MEMORY:                                                 │
│ • Fixed-size circular buffers                          │
│ • Automatic cleanup of old data                        │
│ • No memory leaks in coroutines                        │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## Summary

EEG Workbench Mobile provides a professional, modern interface for EEG monitoring with:

- **3 intuitive screens** with clear navigation flow
- **Real-time visualization** of multi-channel EEG data
- **Cognitive metrics** and frequency band analysis
- **Data validation** with detailed quality assessment
- **Material Design 3** with dark theme and professional color scheme
- **Responsive layouts** that work on all Android devices
- **Accessibility features** for all users

---

**For installation instructions, see:** [INSTALLATION.md](INSTALLATION.md)
**For usage instructions, see:** [README.md](README.md)

---

**Last Updated:** 2026-01-19
**Version:** 1.0.0
