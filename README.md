# Telnet Client Android

A lightweight Android application to connect to Telnet servers, ping network addresses, and interact with them. Built using Java, it demonstrates basic networking, asynchronous tasks, and dynamic UI handling on Android.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [Screenshots](#screenshots)
- [Getting Started](#getting-started)
- [Installation](#installation)
- [Usage](#usage)
- [Code Overview](#code-overview)
- [UI Layout](#ui-layout)
- [Project Structure](#project-structure)
- [Dependencies](#dependencies)
- [Contributing](#contributing)
- [License](#license)

---

## Project Overview

Telnet Client Android allows users to:

- Connect to a Telnet server with a specified hostname/IP and port.
- Optionally select a custom port or use the default Telnet port (23).
- Ping servers or network addresses to test connectivity.
- Display server responses in real-time using a scrollable TextView.
- Save and recall previous host and port entries using SharedPreferences.
- Dynamically update the UI to show connection status and progress.

---

## Features

- **Telnet Connection:** Connect/disconnect to servers via TCP sockets.
- **Ping Functionality:** Test server or network connectivity.
- **Automatic IP Detection:** Resolves hostname to IPv4 and IPv6 addresses.
- **Persistent Input:** Saves last used hostname and port.
- **Real-Time Output:** Updates UI dynamically during operations.
- **Simple UI:** Easy-to-use layout with input fields and buttons.

---

## Screenshots

*(Add screenshots here, e.g.,)*

- Main screen with IP and port fields
- Connected state
- Ping output

---

## Getting Started

### Prerequisites

- Android Studio Ladybug or newer (AGP 8.12.2 requires a recent Android Studio release)
- Android device or emulator running Android 7.0+ (API level 24+)
- Java 8 or higher

---

## Installation

1. Clone the repository:

```bash
git clone https://github.com/kshitizsrf/telnet-client-android.git
```

2. Open the project in Android Studio (`File > Open`, select the cloned `telnet-client-android` folder) and let Gradle sync.

3. Run the `app` configuration on a connected device or emulator, or build a debug APK from the command line:

```bash
./gradlew assembleDebug
```

---

## Usage

1. Launch the app — `MainActivity` opens with an IP/host field and a **Connect** / **Ping** button pair.
2. Enter a hostname or IP address in the **Enter IP Address** field.
3. If the server needs a non-default port, select **Yes** under "Specific port required?" to reveal the **Enter Port Number** field; otherwise the app connects on the default Telnet port (23).
4. Tap **Connect** to open a TCP socket to the resolved address. The output pane shows the resolved host/port, the detected IP version (IPv4/IPv6), every address the hostname resolved to, and the final connection result.
5. Once connected, the **Connect** button turns into **Disconnect** (and turns red) — tap it again to close the socket.
6. Tap **Ping** at any time to run a system `ping` against the entered address and show its raw output in the same result pane.
7. The last-used host and port are saved via `SharedPreferences` and restored automatically the next time the app is opened.

---

## Code Overview

| Class | Responsibility |
|---|---|
| [`MainActivity`](app/src/main/java/com/kshitiz/telnetclient/MainActivity.java) | Hosts the UI, wires up the Connect/Ping buttons and the port-required radio group, persists/restores the last host and port via `SharedPreferences`, and toggles the Connect button between "Connect" and "Disconnect" states. |
| [`LoadingTask`](app/src/main/java/com/kshitiz/telnetclient/LoadingTask.java) | A `Handler`-based poller that repeatedly refreshes `resultTextView` with the latest line captured from a running ping, giving a live "streaming output" effect while `PingTask` is in progress. |
| [`network/TelnetTask`](app/src/main/java/com/kshitiz/telnetclient/network/TelnetTask.java) | An `AsyncTask` that resolves the entered host to all its `InetAddress`es (reporting IPv4/IPv6), opens a raw TCP `Socket` to the first address that accepts a connection (5s timeout), and exposes `disconnect()` to close it. |
| [`network/PingTask`](app/src/main/java/com/kshitiz/telnetclient/network/PingTask.java) | An `AsyncTask` wrapper that runs `PingUtils.ping(...)` off the UI thread and writes the result to `resultTextView` when done. |
| [`network/PingUtils`](app/src/main/java/com/kshitiz/telnetclient/network/PingUtils.java) | Shells out to the device's own `ping -c <count> <address>` binary via `Runtime.exec`, streaming each output line into `LoadingTask.outputLine` as it arrives and returning the full output once the process exits. |

**Networking model:** both the Telnet connection and the ping run as classic `AsyncTask`s (no coroutines/executors/RxJava), and communicate back to `MainActivity` through static fields (`resultTextView`, `inetAddresses`, `resolvedAddress`, `loadingTask`) rather than callbacks or a ViewModel — this keeps the sample simple but ties the networking classes directly to the single activity's lifecycle.

---

## UI Layout

The UI is a single screen, defined in [`activity_main.xml`](app/src/main/res/layout/activity_main.xml), built with `ConstraintLayout`:

- **`appBar`** — a `TextView` header showing the app name (`Telnet Client`) on a teal background.
- **Output area** — a `ScrollView` (black background) containing `resultTextView`, which shows connection details, resolved addresses, ping output, and status/error messages. It grows to fill the space between the app bar and the input controls.
- **`staticInputLayout`** — a bottom-pinned vertical `LinearLayout` holding the input controls:
  - `ipEditText` — text field for the target hostname/IP.
  - `portEditText` — numeric field for a custom port; hidden by default (`visibility="invisible"`) and only shown when "port required" is set to **Yes**.
  - `portRequiredLayout` — a label plus a `RadioGroup` (`portRequiredRadioGroup`) with **Yes**/**No** `RadioButton`s controlling whether `portEditText` is shown; defaults to **No** (default port 23).
  - `actionButtonsLayout` — a horizontal, evenly-weighted (`weightSum="2"`) row with the **Connect** button (`connectButton`, styled with `NetworkActionButton`, turns red and relabels to "Disconnect" once connected) and the **Ping** button (`pingButton`, green-tinted).

Colors used (`res/values/colors.xml`): `black`/`white` for the output pane, `red` (`#CC0000`) for the connected/disconnect state, `green` (`#00B70F`) for the Ping button, and `default_button` (`#4858A5`) for the Connect button's idle state.

---

## Project Structure

```
telnet-client-android/
├── app/
│   ├── build.gradle.kts                 # App module config (SDK 24–36, AGP 8.12.2)
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # INTERNET permission, single launcher activity
│       │   ├── java/com/kshitiz/telnetclient/
│       │   │   ├── MainActivity.java
│       │   │   ├── LoadingTask.java
│       │   │   └── network/
│       │   │       ├── TelnetTask.java
│       │   │       ├── PingTask.java
│       │   │       └── PingUtils.java
│       │   └── res/
│       │       ├── layout/activity_main.xml
│       │       └── values/ (strings.xml, colors.xml, styles.xml, themes.xml)
│       ├── androidTest/                 # Instrumented test stub
│       └── test/                        # Unit test stub
├── gradle/libs.versions.toml            # Version catalog
├── build.gradle.kts                     # Root build script
└── settings.gradle.kts
```

---

## Dependencies

Declared in [`gradle/libs.versions.toml`](gradle/libs.versions.toml) and [`app/build.gradle.kts`](app/build.gradle.kts):

- `androidx.appcompat:appcompat:1.7.1`
- `com.google.android.material:material:1.12.0`
- `androidx.activity:activity:1.10.1`
- `androidx.constraintlayout:constraintlayout:2.2.1`
- `androidx.compose.ui:ui-android:1.9.0`
- Test: `junit:junit:4.13.2`, `androidx.test.ext:junit:1.3.0`, `androidx.test.espresso:espresso-core:3.7.0`

Build tooling: Android Gradle Plugin `8.12.2`, `compileSdk`/`targetSdk` `36`, `minSdk` `24`, Java 8 source/target compatibility.

**Permissions:** only `android.permission.INTERNET` is declared — required for the raw `Socket` connection; the ping feature shells out to the OS `ping` binary directly rather than using an app-level network API.

---

## Contributing

Issues and pull requests are welcome. If you're proposing a change, please open an issue first to discuss what you'd like to change.

---

## License

No license file is currently included in this repository. Until one is added, all rights are reserved by the repository owner — check with [@kshitizsrf](https://github.com/kshitizsrf) before reusing this code.
