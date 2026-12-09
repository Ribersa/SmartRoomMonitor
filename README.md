<a id="readme-top"></a>

[![Contributors][contributors-shield]][contributors-url]
[![Forks][forks-shield]][forks-url]
[![Stargazers][stars-shield]][stars-url]
[![Issues][issues-shield]][issues-url]

<br />
<div align="center">
  <h3 align="center">🏠 SmartRoomMonitor</h3>

  <p align="center">
    Pemantau ruangan real-time: ESP32-S3 + Firebase + Android Compose
    <br />
    <a href="tampilan UI-refined/ui-spec.md"><strong>Lihat prototipe 31 layar »</strong></a>
    <br />
    <br />
    <a href="https://github.com/Ribersa/SmartRoomMonitor/issues/new?labels=bug">Report Bug</a>
    &middot;
    <a href="https://github.com/Ribersa/SmartRoomMonitor/issues/new?labels=enhancement">Request Feature</a>
  </p>
</div>

<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#roadmap">Roadmap</a></li>
    <li><a href="#contributing">Contributing</a></li>
    <li><a href="#license">License</a></li>
    <li><a href="#contact">Contact</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>

## About The Project

[![Dashboard Staff][product-screenshot]](tampilan%20UI-refined/ui-spec.md)

Sistem pemantauan dan otomatisasi ruangan real-time: ESP32-S3 membaca suhu (SHT30-D), kualitas udara AQI/TVOC/eCO2 (ENS160), cahaya (BH1750), dan kehadiran diam/bergerak (radar mmWave LD2410), lalu sinkron ke Firebase Realtime Database dan divisualisasikan di aplikasi Android — lengkap dengan kipas otomatis, lampu adaptif, alarm jam malam, grafik 24 jam, dan event log.

Kenapa proyek ini ada:

* Pemantauan suhu/udara manual baru sadar setelah penghuni tidak nyaman
* Kipas dan lampu menyala terus saat ruangan kosong — boros energi
* Tidak ada deteksi aktivitas jam malam 22:00–06:00
* Sensor PIR biasa gagal mendeteksi orang diam/duduk/tidur — radar mmWave solusinya

<p align="right">(<a href="#readme-top">back to top</a>)</p>

### Built With

* [![Kotlin][Kotlin]][Kotlin-url]
* [![Compose][Compose]][Compose-url]
* [![Firebase][Firebase]][Firebase-url]
* [![ESP32][ESP32]][ESP32-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Getting Started

Untuk menjalankan lokal, ikuti langkah singkat berikut.

### Prerequisites

* JDK 17+ (diuji JDK 21) dan Android SDK (`platforms;android-35` + `build-tools;35.0.0`)
* Akun Firebase + file `google-services.json` (di-ignore, jangan di-commit)
* Arduino CLI + core ESP32 (khusus firmware)

### Installation

1. Clone repo
   ```sh
   git clone https://github.com/Ribersa/SmartRoomMonitor.git
   ```
2. Setup Firebase — ikuti [firebase/README.md](firebase/README.md): aktifkan Auth Email/Password, impor `schema-v0.9.json`, publish `database.rules.json`
3. Taruh `google-services.json` di `app/` (package `com.smartroommonitor`)
4. Isi `local.properties` di root
   ```properties
   sdk.dir=C\:\\path\\ke\\Android\\sdk
   ```
5. Build Android
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```
   APK: `app/build/outputs/apk/debug/app-debug.apk`
6. Build firmware (opsional)
   ```powershell
   Copy-Item firmware\smartroom_esp32s3_firebase\secrets.h.example firmware\smartroom_esp32s3_firebase\secrets.h
   powershell -File tools\build-firmware.ps1
   ```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Usage

Login sebagai `staff@` untuk melihat tombol MUTE dan kontrol, atau `pengunjung@` (kontrol disembunyikan / read-only).

| Dashboard Staff | Alarm aktif |
|---|---|
| <img src="tampilan%20UI-refined/png/04 Dashboard - Staff - Normal.png" width="250" alt="Dashboard"/> | <img src="tampilan%20UI-refined/png/07 Dashboard - Alarm aktif.png" width="250" alt="Alarm"/> |

| Grafik 24 jam | Kontrol Staff |
|---|---|
| <img src="tampilan%20UI-refined/png/10 Grafik - Ada data.png" width="250" alt="Grafik"/> | <img src="tampilan%20UI-refined/png/15 Kontrol - Staff - Normal.png" width="250" alt="Kontrol"/> |

Uji cepat: matikan ESP32 → banner *"Perangkat offline"* muncul ≤ 20 detik. Tekan MUTE saat alarm aktif → buzzer berhenti ≤ 7 detik.

_Dokumen lengkap: [SRS v1.0](docs/SRS-SmartRoomMonitor-v1.0.md) · [PRD](docs/prd.md) · [Tasks](docs/tasks.md) · [spesifikasi UI](tampilan%20UI-refined/ui-spec.md) · [aturan agent](AGENTS.md)_

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Roadmap

- [x] Firmware ESP32-S3 dual-core + Firebase RTDB sync
- [x] Aplikasi Compose: auth, dashboard, alarm + MUTE, kontrol, grafik, event log
- [x] SRS v1.0, PRD, 31 layar prototipe + UI spec
- [ ] Pengujian fisik + kalibrasi threshold (suhu, udara, lux, radar)
- [ ] Hardening RBAC + audit checklist SRS

See the [open issues](https://github.com/Ribersa/SmartRoomMonitor/issues) for a full list of proposed features (and known issues).

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Contributing

Kontribusi sangat diharapkan — ini proyek kuliah tim, pola yang dipakai: fork, branch `feat/*` / `fix/*`, PR ke `main`.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feat/AmazingFeature`)
3. Commit your Changes (`git commit -m 'feat: Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feat/AmazingFeature`)
5. Open a Pull Request

Aturan main wajib (kontrak Firebase, RBAC, pinout): baca [AGENTS.md](AGENTS.md) dulu.

### Top contributors:

<a href="https://github.com/Ribersa/SmartRoomMonitor/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=Ribersa/SmartRoomMonitor" alt="contrib.rocks image" />
</a>

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## License

Proyek tugas kuliah **Rekayasa Perangkat Lunak (RPL)** — bebas dipakai dan dimodifikasi untuk pembelajaran.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Contact

Deswiryawan Saragih (PO) — via [Issues](https://github.com/Ribersa/SmartRoomMonitor/issues)

Project Link: [https://github.com/Ribersa/SmartRoomMonitor](https://github.com/Ribersa/SmartRoomMonitor)

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Acknowledgments

* [Best-README-Template](https://github.com/othneildrew/Best-README-Template)
* [Img Shields](https://shields.io)
* [Firebase RTDB Docs](https://firebase.google.com/docs/database)
* [Jetpack Compose](https://developer.android.com/compose) · [Kotlin](https://kotlinlang.org)
* [Arduino ESP32](https://github.com/espressif/arduino-esp32)

<p align="right">(<a href="#readme-top">back to top</a>)</p>

[contributors-shield]: https://img.shields.io/github/contributors/Ribersa/SmartRoomMonitor.svg?style=for-the-badge
[contributors-url]: https://github.com/Ribersa/SmartRoomMonitor/graphs/contributors
[forks-shield]: https://img.shields.io/github/forks/Ribersa/SmartRoomMonitor.svg?style=for-the-badge
[forks-url]: https://github.com/Ribersa/SmartRoomMonitor/network/members
[stars-shield]: https://img.shields.io/github/stars/Ribersa/SmartRoomMonitor.svg?style=for-the-badge
[stars-url]: https://github.com/Ribersa/SmartRoomMonitor/stargazers
[issues-shield]: https://img.shields.io/github/issues/Ribersa/SmartRoomMonitor.svg?style=for-the-badge
[issues-url]: https://github.com/Ribersa/SmartRoomMonitor/issues
[product-screenshot]: tampilan%20UI-refined/png/04 Dashboard - Staff - Normal.png
[Kotlin]: https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white
[Kotlin-url]: https://kotlinlang.org/
[Compose]: https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white
[Compose-url]: https://developer.android.com/compose
[Firebase]: https://img.shields.io/badge/Firebase-DD2C00?style=for-the-badge&logo=firebase&logoColor=white
[Firebase-url]: https://firebase.google.com/
[ESP32]: https://img.shields.io/badge/ESP32--S3-000000?style=for-the-badge&logo=espressif&logoColor=white
[ESP32-url]: https://www.espressif.com/en/products/socs/esp32-s3
