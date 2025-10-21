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

- Android Studio Bumblebee or newer
- Android device or emulator running Android 6.0+ (API level 23+)
- Java 8 or higher

---

## Installation

1. Clone the repository:

```bash
git clone https://github.com/kshitizsrf/telnet-client-android.git
