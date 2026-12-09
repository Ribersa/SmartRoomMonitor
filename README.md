# 🏠 SmartRoomMonitor

<p align="center">
  <b>Pemantau ruangan real-time: ESP32-S3 + Firebase + Android Compose</b><br/>
  Suhu · Udara · Cahaya · Kehadiran → dashboard, alarm, kontrol otomatis
</p>

<p align="center">

![ESP32-S3](https://img.shields.io/badge/Hardware-ESP32--S3_N16R8-blue?logo=espressif)
![Android](https://img.shields.io/badge/Platform-Android_minSdk_26+-green?logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin_Compose-purple?logo=kotlin)
![Firebase](https://img.shields.io/badge/Backend-Firebase_RTDB-orange?logo=firebase)
![Status](https://img.shields.io/badge/SRS-v1.0_Approved-brightgreen)

</p>

## ✨ Fitur

- 🌡️ Suhu + alarm > 35 °C · 🌀 Kipas otomatis (histeresis 31/30 °C)
- 🍃 Kualitas udara AQI/TVOC/eCO₂ + warm-up 3 mnt · 📈 Grafik 24 jam + event log
- 🧍 Radar kehadiran (diam/gerak) + alarm jam malam 22:00–06:00 · 🔇 Mute ≤ 2 tap
- 💡 Cahaya lux + lampu adaptif · 🔐 Peran `Staff` / `Pengunjung` · 📡 Deteksi offline > 15 dtk

## 🚀 Mulai cepat

**Android** — [panduan lengkap](app/README.md):

1. Ikuti [setup Firebase](firebase/README.md): aktifkan Auth Email/Password, impor `schema-v0.9.json`, publish `database.rules.json`.
2. Taruh `google-services.json` di `app/` (di-ignore, jangan di-commit).
3. Isi `local.properties` (`sdk.dir=...`), lalu:
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```
   APK: `app/build/outputs/apk/debug/app-debug.apk`

**Firmware** — ESP32-S3 DevKitC-1 N16R8, FQBN `esp32:esp32:esp32s3`:

```powershell
Copy-Item firmware\smartroom_esp32s3_firebase\secrets.h.example firmware\smartroom_esp32s3_firebase\secrets.h
powershell -File tools\build-firmware.ps1
```

> [!TIP]
> Uji cepat: login `staff@` (MUTE terlihat) vs `pengunjung@` (kontrol disembunyikan), matikan ESP32 (banner offline ≤ 20 dtk).

## 📁 Struktur

```text
SmartRoomMonitor/
├── app/          # Android Kotlin + Compose
├── firmware/     # ESP32-S3 produksi + tests/
├── firebase/     # schema-v0.9.json, database.rules.json
├── docs/         # SRS v1.0, PRD, tasks, wiring, UML
├── tools/        # build-firmware.ps1
├── AGENTS.md     # kontrak wajib AI agent
└── PROFIL_TIM.md # tim & modul
```

<details>
<summary>🔌 Arsitektur & pinout (ringkas)</summary>

Sensor I2C (GPIO 4/5): SHT30 `0x44`, ENS160 `0x53`, BH1750 `0x23` · Radar LD2410 UART (RX 18 / TX 17) · Buzzer GPIO 6 · Kipas GPIO 7 · Relay lampu GPIO 15.

Detail: [pinout & wiring](docs/lembar_panduan_pinout_dan_wiring_esp32s3.md) · [sinkronisasi SRS](docs/sinkronisasi-sensor-srs.md).

</details>

## 📄 Dokumen

- Baseline: [SRS v1.0](docs/SRS-SmartRoomMonitor-v1.0.md) · [PRD](docs/prd.md) · [Tasks](docs/tasks.md) · [Checklist SRS](docs/checklist-verifikasi-srs-v1.0.md)
- Firebase: [schema](firebase/schema-v0.9.json) · [rules](firebase/database.rules.json) · [setup](firebase/README.md)
- UI: [spesifikasi & prototipe 31 layar](tampilan%20UI-refined/ui-spec.md) · [aturan agent](AGENTS.md)

## 👥 Tim

| Nama | NIM | Modul |
|---|---|---|
| Deswiryawan Saragih | 241111008 | PO / M3 — kehadiran, alarm |
| Akhmad Zakariya | 241111010 | SM / M2 — udara, grafik |
| Fattih Kuwaka Bekti | 241111005 | M4 — cahaya, lampu |
| Ahmad Syakir Lathifuddin | 241111026 | M1 — suhu, kipas |

## 📜 Lisensi

Tugas kuliah **Rekayasa Perangkat Lunak (RPL)** — bebas dipakai untuk pembelajaran.
