<h1 align="center">
  SmartRoomMonitor 🏠
  <br>
  <img src="https://github.com/Ribersa/SmartRoomMonitor/raw/main/tampilan%20UI-refined/png/04%20Dashboard%20-%20Staff%20-%20Normal.png" alt="SmartRoomMonitor dashboard" title="SmartRoomMonitor dashboard" width="250">
  <br>
</h1>
<p align="center" style="font-size: 1.2rem;">Primitives to build a simple, real-time, role-based IoT room monitor: ESP32-S3 sensors, Firebase sync, Android Compose UI.</p>

> [Read the SRS v1.0](docs/SRS-SmartRoomMonitor-v1.0.md) |
> [See the 31-screen prototype](https://github.com/Ribersa/SmartRoomMonitor/tree/main/tampilan%20UI-refined) |
> [Agent contract](AGENTS.md)

<hr />

[![Contributors](https://img.shields.io/github/contributors/Ribersa/SmartRoomMonitor.svg)](https://github.com/Ribersa/SmartRoomMonitor/graphs/contributors)
[![Forks](https://img.shields.io/github/forks/Ribersa/SmartRoomMonitor.svg)](https://github.com/Ribersa/SmartRoomMonitor/network/members)
[![Stargazers](https://img.shields.io/github/stars/Ribersa/SmartRoomMonitor.svg)](https://github.com/Ribersa/SmartRoomMonitor/stargazers)
[![Issues](https://img.shields.io/github/issues/Ribersa/SmartRoomMonitor.svg)](https://github.com/Ribersa/SmartRoomMonitor/issues)

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Firebase](https://img.shields.io/badge/Firebase-DD2C00?logo=firebase&logoColor=white)](https://firebase.google.com/)
[![ESP32-S3](https://img.shields.io/badge/ESP32--S3-000000?logo=espressif&logoColor=white)](https://www.espressif.com/en/products/socs/esp32-s3)

## The problem

You need to monitor a room's temperature, air quality, light, and human presence in real time — and you want it accessible from a phone. You also want fans and lamps to react automatically, alarms to sound on danger (even offline), and staff vs visitor access to be enforced. Finally, it should follow a documented spec ([SRS v1.0](docs/SRS-SmartRoomMonitor-v1.0.md)) so firmware and app never disagree on data shapes.

## This solution

This repo offers both ends of the pipeline. The **ESP32-S3 firmware** (`firmware/`) reads SHT30-D (temp/RH), ENS160 (AQI/TVOC/eCO2), BH1750 (lux), and HLK-LD2410 mmWave radar (still/moving presence) on a dual-core FreeRTOS split, then syncs to **Firebase Realtime Database** under `/room1/*`. The **Android app** (`app/`, Kotlin + Jetpack Compose, MVVM) renders dashboard, 24h graphs, event log, controls, and an emergency MUTE — all driven by the contract in [firebase/schema-v0.9.json](firebase/schema-v0.9.json) and [firebase/database.rules.json](firebase/database.rules.json).

Key behaviors:

- Live dashboard every 5s, offline banner if data stalls > 15s
- Auto fan (hysteresis 31/30 °C), adaptive lamp, night alarm 22:00–06:00
- MUTE by Staff in ≤ 2 taps / ≤ 7s; Visitors stay read-only
- 24h graph (144 points @ 10 min) + filterable event log

## Table of Contents

- [Installation](#installation)
- [Usage](#usage)
- [Project structure](#project-structure)
- [Firebase contract](#firebase-contract)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [Contributors](#contributors)
- [License](#license)

## Installation

This project has two installable parts: the Android app and the ESP32-S3 firmware. Both need the same Firebase project (see [firebase/README.md](firebase/README.md)).

> You need JDK 17+, Android SDK (`platforms;android-35` + `build-tools;35.0.0`), and a Firebase project with Email/Password auth enabled. Firmware additionally needs Arduino CLI + ESP32 core.

```powershell
git clone https://github.com/Ribersa/SmartRoomMonitor.git

# 1. Firebase: enable Auth, import schema-v0.9.json, publish database.rules.json
# 2. Put google-services.json in app/ (package com.smartroommonitor, git-ignored)
# 3. Set sdk.dir in local.properties

# Android (APK: app/build/outputs/apk/debug/app-debug.apk)
.\gradlew.bat :app:assembleDebug

# Firmware (optional, FQBN esp32:esp32:esp32s3)
Copy-Item firmware\smartroom_esp32s3_firebase\secrets.h.example firmware\smartroom_esp32s3_firebase\secrets.h
powershell -File tools\build-firmware.ps1
```

## Usage

Log in as `staff@` to see MUTE + controls, or `pengunjung@` for read-only.

| Dashboard Staff | Alarm aktif |
|---|---|
| <img src="https://github.com/Ribersa/SmartRoomMonitor/raw/main/tampilan%20UI-refined/png/04%20Dashboard%20-%20Staff%20-%20Normal.png" width="250" alt="Dashboard"/> | <img src="https://github.com/Ribersa/SmartRoomMonitor/raw/main/tampilan%20UI-refined/png/07%20Dashboard%20-%20Alarm%20aktif.png" width="250" alt="Alarm"/> |

| Grafik 24 jam | Kontrol Staff |
|---|---|
| <img src="https://github.com/Ribersa/SmartRoomMonitor/raw/main/tampilan%20UI-refined/png/10%20Grafik%20-%20Ada%20data.png" width="250" alt="Grafik"/> | <img src="https://github.com/Ribersa/SmartRoomMonitor/raw/main/tampilan%20UI-refined/png/15%20Kontrol%20-%20Staff%20-%20Normal.png" width="250" alt="Kontrol"/> |

Quick checks: kill ESP32 power → offline banner ≤ 20s. Trigger alarm → Staff MUTE stops the buzzer ≤ 7s.

Full docs: [SRS v1.0](docs/SRS-SmartRoomMonitor-v1.0.md) · [PRD](docs/prd.md) · [Tasks](docs/tasks.md) · [UI spec](https://github.com/Ribersa/SmartRoomMonitor/tree/main/tampilan%20UI-refined)

## Project structure

```text
app/          # Android Kotlin + Compose (MVVM, Coroutines/StateFlow)
firmware/     # ESP32-S3 dual-core + tests/
firebase/     # schema-v0.9.json, database.rules.json, setup guide
docs/         # SRS v1.0, PRD, tasks, wiring, UML
tools/        # build-firmware.ps1
AGENTS.md     # mandatory contract for AI coding agents
```

Sensor wiring: I2C GPIO 4/5 → SHT30 `0x44`, ENS160 `0x53`, BH1750 `0x23`; radar LD2410 UART RX18/TX17; buzzer GPIO 6; fan GPIO 7; lamp relay GPIO 15. Details: [pinout & wiring](docs/lembar_panduan_pinout_dan_wiring_esp32s3.md).

## Firebase contract

App and firmware agree on one schema — never rename keys or enum strings (`"Staff"`, `"Pengunjung"`, `"auto"`, `"on"`, `"off"`, `"aktif"`, `"dibungkam"`, …) without updating both sides plus [schema](firebase/schema-v0.9.json) and [rules](firebase/database.rules.json):

- `users/{uid}/role` — `"Pengunjung"` (read-only) or `"Staff"` (control + mute)
- `room1/current` — live sensors + `timestamp` ms (offline if older than 15s)
- `room1/actuator` — Staff writes `fanMode` / `lampMode`
- `room1/alarm` — Staff writes `mute`; ESP32 owns `active`/`buzzer`/`status`
- `room1/history` — last 144 points @ 10 min for 24h graphs
- `room1/events` — written by ESP32 only, never by the app

## Roadmap

- [x] Dual-core firmware + Firebase RTDB sync
- [x] Compose app: auth, dashboard, alarm + MUTE, controls, graphs, events
- [x] SRS v1.0, PRD, 31-screen prototype + UI spec
- [ ] Physical testing + threshold calibration
- [ ] RBAC hardening + SRS checklist audit

See the [open issues](https://github.com/Ribersa/SmartRoomMonitor/issues) for proposed features and known issues.

## Contributing

Contributions are what make this team project work. Any contributions you make are **greatly appreciated**.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feat/AmazingFeature`)
3. Commit your Changes (`git commit -m 'feat: Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feat/AmazingFeature`)
5. Open a Pull Request

Read [AGENTS.md](AGENTS.md) first — it holds the Firebase contract, RBAC matrix, and pinout rules.

## Contributors

<a href="https://github.com/Ribersa/SmartRoomMonitor/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=Ribersa/SmartRoomMonitor" alt="contributors" />
</a>

| Nama | NIM | Modul |
|---|---|---|
| Deswiryawan Saragih | 241111008 | PO / M3 — kehadiran, alarm |
| Akhmad Zakariya | 241111010 | SM / M2 — udara, grafik |
| Fattih Kuwaka Bekti | 241111005 | M4 — cahaya, lampu |
| Ahmad Syakir Lathifuddin | 241111026 | M1 — suhu, kipas |

## License

Course project for **Rekayasa Perangkat Lunak (RPL)** — free to use and modify for learning.
