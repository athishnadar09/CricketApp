# Gully Cricket Scorer - T20 Broadcast Edition 🏏

A professional, offline Android cricket scoring and statistics application designed for gully, street, and local club cricket matches. Built with a high-fidelity **T20 Broadcast TV UI**, real-time match analytics, custom house rules, and full offline persistence powered by Android Jetpack Room.

---

## ✨ Features

### ⚡ Live Match Scoring & Simulation
* **Thumb-Zone One-Handed Keypad**: High-efficiency keypads for fast ball-by-ball recording (`0`, `1`, `2`, `3`, `4`, `6`, `1D`, `2D`, `Wide`, `No Ball`, `Bye`, `Wicket`).
* **Vibrant Color Coding**: Instant visual distinction across keypads and over chips timeline:
  * 🟢 **4s**: Emerald Green (`#059669` / `#10B981`)
  * 🟣 **6s**: Royal Purple (`#7C3AED` / `#8B5CF6`)
  * 🔴 **Wickets**: Crimson Red (`#DC2626` / `#EF4444`)
  * 🟠 **Extras**: Amber Orange (`#D97706` / `#F97316`)
* **Big Pro Broadcast Scoreboard**: Prominent score display featuring giant total runs, overs, and current run rate (CRR).
* **1st Innings Projected Score**: Live projected total calculation at current CRR, @ 8 RPO, and @ 10 RPO.
* **2nd Innings Win Percentage Meter**: Dynamic logistic win probability calculation model for both teams with a live visual split progress bar.
* **Quick Match Controls**: Instant Undo, ball editing, strike swapping, batter retirement, bowler selection, and mid-match player additions.

---

### 📊 Full Scorecard & Interactive Analytics
* **Side-by-Side Team Scores**: Broadcast header displaying Team A's score and opponent Team B's score side-by-side at all times.
* **5 Interactive Tabs**:
  1. **LIVE**: Current batters, bowler, partnership runs/balls, last wicket, and over timeline.
  2. **SCORECARD**: Detailed innings scorecards with batting tables, bowling figures, extras breakdown, yet-to-bat list, and Fall of Wickets (FOW).
  3. **COMMENTARY**: Ball-by-ball text commentary with color-coded chips.
  4. **GRAPHS**: Interactive **Run Worm Chart** (`RunWormChartView`) and **Overs Bar Chart** (`OversBarChartView`).
  5. **MATCH INFO**: Official match details, toss result, gully rules, and automated **Man of the Match (MOTM)** calculations.
* **Scorecard Image Sharing**: One-tap PNG screenshot capture and native Android sharing for social media or messaging apps.

---

### 🏆 Gully House Rules & Toss Simulator
* **Custom Rules Support**:
  * Strike change on 1D (One-boundary Dot/Run)
  * Re-bowl Wide & No Ball configuration
  * Custom extra runs for Wides & No Balls
  * Free Hit on No Ball
  * Solo Last Man Batting mode
  * Six = Out rule (0 runs)
* **Animated Coin Toss**: Interactive toss simulator with realistic coin flip animations and sound effects (`CoinSoundPlayer`).

---

### 👤 Player Roster & Career Statistics
* **Saved Player Library**: Create player profiles with custom photo avatars.
* **Career Analytics**: Automatically accumulates total matches, innings, runs, highest score, batting average, strike rate, 4s, 6s, 50s, 100s, overs bowled, maidens, wickets, economy, and best bowling figures.
* **Roster Management**: Search, pick saved players, edit details, or archive player profiles.

---

### 📜 Match History & Persistence
* **Offline Storage**: SQLite database managed via Android Jetpack Room for persistent offline storage of matches, innings, players, and ball events.
* **Match Resume**: Seamlessly resume any live `IN_PROGRESS` match from the home screen.
* **Rematch Feature**: Quickly launch a new match reusing previous team rosters.

---

## 🛠️ Architecture & Tech Stack

* **Language**: Java / Android SDK
* **Architecture**: MVVM / Repository Pattern with Replayable State Engine (`MatchStateEngine`, `InningsState`)
* **Persistence**: Jetpack Room Database (`CricketDatabase`, `MatchDao`, `PlayerDao`, `InningsDao`, `BallEventDao`)
* **UI & Layout**: Material Design 3, ViewBinding, Custom Canvas Charts
* **Min SDK**: `24` (Android 7.0 Nougat+)
* **Target SDK**: `34` (Android 14)
* **Build System**: Gradle 9.6 with Android Gradle Plugin 8.3+

---

## 🚀 Building & Installation

### Prerequisites
* **Android Studio**: Jellyfish / Koala or newer
* **JDK**: Java 11 or higher
* **Android SDK**: API Level 34

### Build Commands
To build the debug APK via command line:
```bash
./gradlew assembleDebug
```

The compiled APK will be available at:
```
app/build/outputs/apk/debug/app-debug.apk
```

To run unit tests:
```bash
./gradlew testDebugUnitTest
```

---

## 📲 Installing on Physical Devices

If sharing the APK with friends:
1. Generate the standalone APK via **Build** $\rightarrow$ **Build Bundle(s) / APK(s)** $\rightarrow$ **Build APK(s)**.
2. Enable *"Install from unknown sources"* for your browser or file manager on the target phone.
3. If replacing a previous test installation, uninstall the older version first to avoid signature conflicts.

---

## 📄 License
Designed & Developed for offline Gully Cricket enthusiasts.
