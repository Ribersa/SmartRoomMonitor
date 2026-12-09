# 🏠 SmartRoomMonitor — IoT Application Project

![ESP32-S3](https://img.shields.io/badge/Hardware-ESP32--S3_N16R8-blue?logo=espressif)
![Android](https://img.shields.io/badge/Platform-Android_minSdk_26+-green?logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin_Jetpack_Compose-purple?logo=kotlin)
![Firebase](https://img.shields.io/badge/Backend-Firebase_RTDB_%26_Auth-orange?logo=firebase)
![Course](https://img.shields.io/badge/Course-Rekayasa_Perangkat_Lunak_(RPL)-lightgrey)
![Status](https://img.shields.io/badge/Status-SRS_v1.0_Approved-brightgreen)

Sistem pemantauan dan otomatisasi kondisi ruangan **real-time** berbasis **ESP32-S3**: memantau suhu dan kelembapan presisi (**Sensirion SHT30-D**), kualitas udara multi-parameter AQI/TVOC/eCO2 (**ScioSense ENS160**), intensitas cahaya ruangan (**Rohm BH1750**), dan pelacakan keberadaan manusia diam maupun bergerak (**Radar mmWave 24 GHz HLK-LD2410**). 

Data dikirimkan secara kontinu via Wi-Fi ke **Firebase Realtime Database** dan divisualisasikan pada aplikasi mobile **Android Native (Kotlin + Jetpack Compose)**, lengkap dengan kontrol otomatis kipas (MOSFET), saklar lampu adaptif (Relay), alarm jam malam (Buzzer), serta grafik riwayat kejadian 24 jam.

> [!IMPORTANT]
> ## 🔥 MULAI DI SINI — Kontrak Firebase untuk Aplikasi Android (SRS v1.0 & Sinkron UML)
> Pengembang aplikasi Android (**Kotlin + Jetpack Compose**) **cukup mengacu pada 3 berkas Firebase berikut** untuk membangun model data, autentikasi peran, dashboard, grafik 24 jam, dan kontrol perangkat:
>
> * **Skema JSON Resmi (Kontrak Field & Tipe Data):** [`firebase/schema-v0.9.json`](firebase/schema-v0.9.json)
> * **Security Rules & Matriks Peran (`Pengunjung` / `Staff` / `Device`):** [`firebase/database.rules.json`](firebase/database.rules.json)
> * **Panduan Setup Firebase Console & Hak Akses:** [`firebase/README.md`](firebase/README.md)
> * **Aturan Kerja AI Coding Agent untuk Repo Ini:** [`AGENTS.md`](AGENTS.md)
>
> **Ringkasan Path RTDB yang Dipakai Aplikasi (100% Selaras UML):**
> | Path Firebase RTDB | Akses Aplikasi | Kegunaan di Aplikasi Android |
> |---|---|---|
> | `users/{uid}/role` | Read (milik sendiri) | Menentukan peran `"Pengunjung"` (read-only) atau `"Staff"` (boleh kontrol & mute). |
> | `room1/current` | Read (`addValueEventListener`, update tiap 3–5 dtk) | `temperature`, `humidity`, `airDelta`, `airLabel` (`Memanaskan`/`Baik`/`Sedang`/`Buruk`), `lightLux`, `lightLabel` (`Gelap`/`Terang`), `presence` (`tidak ada`/`bergerak`/`diam`), `fanStatus`, `lampStatus`, dan `timestamp` (ms, deteksi offline `> 15_000 ms`). |
> | `room1/actuator` | Read semua; **Staff** Write `fanMode`, `lampMode` | Pilihan mode kipas & lampu (`"auto"` / `"on"` / `"off"`). |
> | `room1/alarm` | Read semua; **Staff** Write `mute` | Membaca status alarm (`active`, `buzzer`, `status`: `"normal"`/`"aktif"`/`"dibungkam"`, `reason`) dan kirim `room1/alarm/mute = true` saat tombol MUTE ditekan (`<= 7 dtk`). |
> | `room1/thresholds` | Read-only (diubah via Firebase Console) | Membaca batas aktif (suhu > 35°C, kipas > 31°C, gelap < 40 lux, `airDelta >= 160`, jam malam 22:00–06:00). |
> | `room1/history/{epoch}` | Read (`limitToLast(144)`, interval 10 menit) | Sumber grafik 24 jam (144 titik) beserta min/max/rata-rata (**FR-04 / UC-07**). |
> | `room1/events/{pushId}` | Read (ditulis otonom oleh ESP32 `Device`) | Daftar log kejadian (`temp_high`, `air_bad`, `night_presence`) dengan filter 24 jam & tipe (**FR-04**). |

> 📄 **Dokumentasi Pendukung Lainnya:**
> * Panduan Aplikasi Android: [`app/README.md`](app/README.md)
> * PRD (6 fitur / 3 fase): [`docs/prd.md`](docs/prd.md)
> * Daftar Task Android: [`docs/tasks.md`](docs/tasks.md)
> * Checklist Verifikasi SRS: [`docs/checklist-verifikasi-srs-v1.0.md`](docs/checklist-verifikasi-srs-v1.0.md)
> * Spesifikasi UI & Prototipe: [`tampilan UI-refined/ui-spec.md`](tampilan%20UI-refined/ui-spec.md)
> * Dokumen SRS Resmi (Baseline): [`docs/SRS-SmartRoomMonitor-v1.0.md`](docs/SRS-SmartRoomMonitor-v1.0.md)
> * Sinkronisasi Hardware & SRS v1.0: [`docs/sinkronisasi-sensor-srs.md`](docs/sinkronisasi-sensor-srs.md)
> * Profil Tim & Pembagian Modul: [`PROFIL_TIM.md`](PROFIL_TIM.md)
> * Panduan Pinout & Wiring ESP32-S3: [`docs/lembar_panduan_pinout_dan_wiring_esp32s3.md`](docs/lembar_panduan_pinout_dan_wiring_esp32s3.md)

---

## ✨ Fitur Utama (Sesuai SRS v1.0)

Sistem dirancang berdasarkan **8 Kebutuhan Fungsional (FR)** dan **8 Kebutuhan Non-Fungsional (NFR)** yang dibagi rata ke seluruh anggota tim:

| ID | Fitur Utama | Deskripsi Fungsional | PIC Modul |
|---|---|---|---|
| **FR-01** | 🌡️ Suhu & Peringatan Suhu Tinggi | Menampilkan suhu (°C). Badge/banner & alarm berbunyi saat suhu > 35°C (debounce 60 detik). | M1 Syakir |
| **FR-02** | 🌀 Kontrol Kipas | Mode *Otomatis / Selalu ON / Selalu OFF*. Pada Otomatis, kipas menyala saat suhu > 31°C dan mati saat $\le$ 30°C (histeresis 1°C). | M1 Syakir |
| **FR-03** | 🍃 Kualitas Udara & Peringatan | Menampilkan status kualitas udara: *Memanaskan*, *Baik*, *Sedang*, atau *Buruk*. Alert & buzzer aktif jika udara Buruk (3 menit pertama warm-up). | M2 Zakariya |
| **FR-04** | 📈 Grafik 24 Jam & Event Log | Visualisasi tren 24 jam (min, max, rata-rata) serta pencatatan daftar log kejadian berbasis warna dan filter waktu. | M2 Zakariya |
| **FR-05** | 🧍 Kehadiran & Peringatan Jam Malam | Status kehadiran (*tidak ada / bergerak / diam*). Memicu banner/badge dan bunyi peringatan jika ada orang pada jam **22:00–06:00**. | M3 Deswiryawan |
| **FR-06** | 🔇 Bunyi Peringatan & Mute Darurat | Perangkat berbunyi saat ada peringatan (tetap berbunyi lokal saat offline). Staff dapat membungkam alarm maksimal 2 tap dalam $\le$ 7 detik. | M3 Deswiryawan |
| **FR-07** | 💡 Tingkat Cahaya & Label | Menampilkan tingkat cahaya (lux) atau tingkat kecerahan cahaya di aplikasi secara real-time. | M4 Fattih |
| **FR-08** | 💡 Kontrol Lampu | Mode *Otomatis / Selalu ON / Selalu OFF*. Pada Otomatis, lampu menyala saat gelap dan ada orang, dan mati saat terang/kosong. | M4 Fattih |
| **FR-B01** | 🔐 Autentikasi & Peran | Login/logout email & password. Membedakan hak akses antara peran **Pengunjung** (read-only) dan **Staff** (kontrol & mute). | Bersama |
| **FR-B02** | 📡 Dashboard & Deteksi Offline | Update data real-time tiap 5 detik. Banner *"Perangkat offline"* otomatis muncul jika data terhenti > 15 detik. | Bersama |

---

## 🏗️ Arsitektur Sistem

```text
  [ SENSOR MIKROKLIMAT ]       [ SENSOR UDARA ]         [ SENSOR CAHAYA ]        [ RADAR PRESENSI ]
     Sensirion SHT30-D         ScioSense ENS160            Rohm BH1750           Hilink HLK-LD2410
        (I2C 0x44)                (I2C 0x53)                (I2C 0x23)             (UART2 256000)
             │                         │                         │                        │
             +─────────────────────────+─────────────────────────+                        │
                                       │ (Bus I2C: GPIO 4 & 5)                            │ (GPIO 17 & 18)
                                       ▼                                                  ▼
                               +─────────────────────────────────────────────────────────────+
                               |                  ESP32-S3 DevKitC-1 N16R8                   |
                               |          (Dual-Core 240 MHz, 16MB Flash, 8MB PSRAM)         |
                               +─────────────────────────────────────────────────────────────+
                                       │                      │                       │
                (GPIO 7: ON/OFF)       │ (GPIO 15: Digital)   │ (GPIO 6: Digital)     │ (Wi-Fi 2.4 GHz)
                        ▼              ▼                      ▼                       ▼
                 [ Driver MOSFET ]  [ Modul Relay 5V ]  [ Active Buzzer ]    [ Firebase Realtime DB ]
                        │              │                      │                       │
                        ▼              ▼                      ▼                       ▼
                 [ Kipas DC 5V ]    [ Bohlam USB 5V ]   [ Alarm Lokal ]     [ Android App (Compose) ]
```

---

## 🔌 Pemetaan Pinout Hardware (ESP32-S3)

| Pin ESP32-S3 | Komponen Terhubung | Protokol / Fungsi | Keterangan Teknis |
|---|---|---|---|
| **3V3** | SHT30-D, ENS160, BH1750 | Suplai Daya 3.3V DC | Rail 3.3V Sensor I2C |
| **VIN (5V)** | Radar LD2410, Buzzer, Kipas, Relay | Suplai Daya 5V DC | Suplai dari Adaptor USB 5V 2A |
| **GND** | Semua Modul | Ground Bersama | Titik referensi *common ground* |
| **GPIO 4** | SHT30-D, ENS160, BH1750 | **I2C SDA** | Bus Data I2C bersama (logika 3.3V) |
| **GPIO 5** | SHT30-D, ENS160, BH1750 | **I2C SCL** | Bus Clock I2C bersama (logika 3.3V) |
| **GPIO 18** | HLK-LD2410 | **UART RX (S3)** | Input data serial telemetri radar |
| **GPIO 17** | HLK-LD2410 | **UART TX (S3)** | Output perintah konfigurasi radar |
| **GPIO 6** | Modul Active Buzzer | **Digital OUT** | Alarm jam malam & bahaya udara |
| **GPIO 7** | Modul MOSFET D4184 | **Digital OUT** | Saklar kipas 5V ON/OFF via gerbang MOSFET |
| **GPIO 15** | Modul Relay 1-Channel | **Digital OUT** | Pemicu saklar bohlam USB 5V |
| **GPIO 2** | Status LED | **Digital OUT** | Indikator visual koneksi Wi-Fi |

---

## 🗄️ Standarisasi Skema Data Firebase v0.9 (NFR-05)

Struktur data resmi dan aturan keamanan (*Security Rules* berbasis peran) tersedia di:
* Skema JSON Lengkap: [`firebase/schema-v0.9.json`](firebase/schema-v0.9.json)
* Aturan Keamanan RTDB: [`firebase/database.rules.json`](firebase/database.rules.json)
* Panduan Setup Firebase Console: [`firebase/README.md`](firebase/README.md)

---

## 📁 Struktur Repositori

```text
SmartRoomMonitor/
├── .gitignore                              # Proteksi kredensial (secrets.h, google-services.json)
├── AGENTS.md                               # Aturan main & kontrak arsitektur untuk AI coding agents
├── PROFIL_TIM.md                           # Profil tim & pembagian modul SRS v1.0
├── README.md                               # Dokumentasi utama proyek
├── gradlew / gradlew.bat                   # Gradle wrapper 8.9 (tanpa install Gradle)
├── settings.gradle.kts / build.gradle.kts  # Konfigurasi build root
├── gradle/libs.versions.toml               # Version catalog (AGP, Kotlin, Compose, Firebase, Room)
├── firebase/                               # Kontrak JSON v0.9, database.rules.json & panduan setup
│   ├── schema-v0.9.json
│   ├── database.rules.json
│   └── README.md
├── docs/                                   # Spesifikasi, PRD, task, wiring, & protokol uji sensor
│   ├── SRS-SmartRoomMonitor-v1.0.md        # Baseline resmi (Bab 7 kontrak data)
│   ├── SRS-SmartRoomMonitor-v1.0.docx      # Versi cetak + Lampiran C diagram UML
│   ├── prd.md                              # PRD 6 fitur / 3 fase
│   ├── tasks.md                            # 50 task dengan kondisi selesai
│   ├── sinkronisasi-sensor-srs.md
│   ├── blueprint-esp32s3-prototipe.md
│   ├── lembar_panduan_pinout_dan_wiring_esp32s3.md
│   └── uml_revisi_puml/                    # Sumber PlantUML + hasil render PNG/SVG
├── tools/
│   └── build-firmware.ps1                  # Compile firmware via arduino-cli
├── firmware/                               # Kode ESP32-S3 (Produksi Firebase & Uji Modular)
│   ├── smartroom_esp32s3_firebase/         # Firmware produksi Dual-Core + Firebase RTDB
│   ├── tests/                              # Skrip uji 01 s.d. 09 (termasuk BLE modular)
│   └── README.md
├── app/                                    # Aplikasi Android (Kotlin + Jetpack Compose)
│   ├── src/main/java/com/smartroommonitor/ # data / domain / ui / di
│   ├── src/main/res/font/                  # Plus Jakarta Sans (self-host)
│   ├── schemas/                            # Room schema export
│   ├── build.gradle.kts
│   └── README.md
└── tampilan UI-refined/                    # Prototipe UI 31 layar + spesifikasi token
    ├── ui-spec.md                          # Token light/dark, komponen, matriks layar
    ├── prototype/                          # index.html + style.css + app.js (interaktif)
    ├── png/                                # 31 layar 390x844 @2x
    └── tools/render.js                     # Render ulang via Chrome DevTools Protocol
```

---

## 📱 Menjalankan Aplikasi Android

Aplikasi sudah jadi: login, dashboard 5 metrik live, peringatan + MUTE, kontrol kipas/lampu, grafik 24 jam dengan chip expand, event log, profil, dan tema Terang/Gelap/Ikut sistem.

**Prasyarat:** JDK 17+ (diuji JDK 21) dan Android SDK dengan `platforms;android-35` + `build-tools;35.0.0`.

1. **Firebase** — ikuti [`firebase/README.md`](firebase/README.md): aktifkan Auth Email/Password, buat akun `device@`/`staff@`/`pengunjung@`, impor `schema-v0.9.json`, ganti placeholder UID dengan UID asli (`role` = `Device`/`Staff`/`Pengunjung`), lalu publish `database.rules.json`.
2. **`google-services.json`** — unduh dari Firebase Console (Android app, package `com.smartroommonitor`), taruh di `app/`. File ini di-ignore dan **tidak boleh di-commit** (NFR-04).
3. **`local.properties`** di root:
   ```properties
   sdk.dir=C\:\\path\\ke\\Android\\sdk
   ```
4. **Build:**
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```
   APK: `app/build/outputs/apk/debug/app-debug.apk`

Tanpa `google-services.json`, aplikasi tetap ter-build dan layar masuk tampil, tetapi login akan gagal karena Firebase belum terinisialisasi.

**Uji cepat yang disarankan:** login `staff@` (tombol MUTE terlihat) vs `pengunjung@` (MUTE dan kontrol disembunyikan), matikan ESP32 (banner "Perangkat offline" muncul ≤20 detik), tekan MUTE saat alarm aktif (buzzer berhenti ≤7 detik).

---

## 🔧 Build Firmware

```powershell
# sekali saja: pasang core + library
.\arduino-cli.exe core install esp32:esp32 --additional-urls https://espressif.github.io/arduino-esp32/package_esp32_index.json
.\arduino-cli.exe lib install "ArduinoJson" "Adafruit SHT31 Library" "DFRobot_ENS160" "BH1750" "ld2410"

# salin template kredensial, lalu isi
Copy-Item firmware\smartroom_esp32s3_firebase\secrets.h.example firmware\smartroom_esp32s3_firebase\secrets.h

# compile
powershell -File tools\build-firmware.ps1
```

FQBN: `esp32:esp32:esp32s3` dengan PSRAM OPI, Flash 16M, Partition `app3M_fat9M_16MB`. Hasil terakhir: 1.157.204 byte (36% flash), RAM 52.732 byte (16%).

---

## 👥 Tim Pengembang (Sesuai SRS v1.0)

| Nama | NIM | Peran & Modul |
|---|---|---|
| **Deswiryawan Saragih** | 241111008 | Product Owner / Modul M3 (FR-05, FR-06, NFR-05, NFR-06) |
| **Akhmad Zakariya** | 241111010 | Scrum Master / Modul M2 (FR-03, FR-04, NFR-03, NFR-04) |
| **Fattih Kuwaka Bekti** | 241111005 | Developer / Modul M4 (FR-07, FR-08, NFR-07, NFR-08) |
| **Ahmad Syakir Lathifuddin** | 241111026 | Developer / Modul M1 (FR-01, FR-02, NFR-01, NFR-02) |

---

## 📜 Lisensi & Etika Akademik

Proyek ini dikembangkan untuk pemenuhan tugas mata kuliah **Rekayasa Perangkat Lunak (RPL)**. Bebas digunakan dan dimodifikasi untuk tujuan pembelajaran dan pengembangan akademik.
