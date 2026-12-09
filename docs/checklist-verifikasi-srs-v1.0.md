# Checklist Verifikasi — SmartRoomMonitor (SRS v1.0)

Dokumen kerja untuk mengeksekusi verifikasi **SRS v1.0** dan merekam buktinya. Checklist ini **tidak mengubah requirement**; bila ada hasil gagal, perbaiki kode/dokumen lalu ulangi butir terkait.

| Acuan | Berkas |
|---|---|
| Baseline kebutuhan | [`SRS-SmartRoomMonitor-v1.0.md`](SRS-SmartRoomMonitor-v1.0.md) |
| Kontrak data | [`../firebase/schema-v0.9.json`](../firebase/schema-v0.9.json), [`../firebase/database.rules.json`](../firebase/database.rules.json) |
| PRD | [`prd.md`](prd.md) |
| Spesifikasi UI | [`../tampilan UI-refined/ui-spec.md`](../tampilan%20UI-refined/ui-spec.md) |

**Aturan bukti:** simpan screenshot/foto/CSV/log di folder lokal `bukti/` (jangan commit kredensial, `google-services.json`, `secrets.h`, atau URL RTDB proyek). Isi kolom bukti dengan nama berkas, bukan isi rahasia.

---

## 0. Persiapan Lingkungan

| # | Item | Cara cek | Status |
|---|---|---|---|
| 0.1 | Repo di commit yang diuji | `git rev-parse --short HEAD` | ☐ |
| 0.2 | `google-services.json` ada di `app/` (lokal, tidak di-commit) | `ls app/google-services.json` | ☐ |
| 0.3 | `local.properties` menunjuk Android SDK | `cat local.properties` | ☐ |
| 0.4 | Akun `staff@`, `pengunjung@`, `device@` dibuat; `users/{uid}/role` = `Staff` / `Pengunjung` / `Device` | Firebase Console → Authentication & RTDB | ☐ |
| 0.5 | `schema-v0.9.json` diimpor; UID placeholder diganti UID asli | Firebase Console → RTDB → Data | ☐ |
| 0.6 | `database.rules.json` sudah **Publish** | Firebase Console → RTDB → Rules | ☐ |
| 0.7 | `secrets.h` firmware ada (disalin dari `.example`, tidak di-commit) | `ls firmware/smartroom_esp32s3_firebase/secrets.h` | ☐ |
| 0.8 | Hotspot 2.4 GHz aktif; ESP32 dan HP terhubung | Serial monitor + HP | ☐ |
| 0.9 | Dua HP Android minSdk 26 (8.0+) tersedia | `adb devices` | ☐ |
| 0.10 | Akses Firebase Console untuk mengubah `room1/thresholds` | Login Console | ☐ |

### Perintah dasar

```bash
# Android (Linux/macOS)
bash ./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W -n com.smartroommonitor/.MainActivity   # catat TotalTime

# Firmware (Windows, arduino-cli di root repo)
powershell -File tools/build-firmware.ps1
```

> FQBN yang dipakai skrip: `esp32:esp32:esp32s3:PSRAM=opi,FlashSize=16M,PartitionScheme=app3M_fat9M_16MB,CDCOnBoot=cdc`.
> Catat hasil compile (flash/RAM) di bukti NFR-08.

---

## 1. Build & Instalasi — NFR-08

| # | Uji | Kriteria lulus | Hasil | Bukti | Status |
|---|---|---|---|---|---|
| 1.1 | `:app:assembleDebug` | Selesai tanpa error | | | ☐ |
| 1.2 | Instal + buka di HP A (minSdk 26) | Tidak crash; layar masuk tampil | | | ☐ |
| 1.3 | Instal + buka di HP B | Sama seperti 1.2 | | | ☐ |
| 1.4 | Firmware `arduino-cli compile` | Selesai tanpa error; catat ukuran flash/RAM | | | ☐ |

---

## 2. Verifikasi NFR

### NFR-01 — Kinerja

**Cara uji latensi (10 sampel):** buka dashboard Staff, ubah `room1/current/temperature` di Firebase Console, jalankan stopwatch sampai angka di kartu Suhu berubah. Ulangi 10 kali.

| Sampel | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|---|---|---|---|---|---|---|---|---|---|---|
| Detik | | | | | | | | | | |

- **Lulus:** minimal 9 dari 10 sampel ≤ 7 detik.
- **Cold start:** `adb shell am start -W …` → `TotalTime` < 3000 ms (3 sampel, ambil terburuk).
- Hasil: ☐ Lulus ☐ Gagal — Bukti: ______

### NFR-02 — Keandalan

| # | Langkah | Kriteria | Hasil | Status |
|---|---|---|---|---|
| 2.1 | Biarkan sistem berjalan 15 menit | Tidak ada putus data yang tidak pulih | | ☐ |
| 2.2 | Matikan ESP32 (atau hotspot) | Banner "Perangkat offline" muncul ≤ 20 detik; data terakhir tetap tampil | | ☐ |
| 2.3 | Nyalakan kembali | Banner hilang ≤ 10 detik setelah data masuk | | ☐ |
| 2.4 | Putus-sambung Wi-Fi ESP32 3 kali | Perangkat tersambung ulang otomatis tanpa reboot | | ☐ |

### NFR-03 — Keamanan akses dan peran

Uji lewat aplikasi **dan** Firebase Console → Rules Playground.

| # | Aktor | Aksi | Harapan | Hasil | Status |
|---|---|---|---|---|---|
| 3.1 | Tanpa login | Baca `room1/current` | Ditolak | | ☐ |
| 3.2 | Pengunjung | Baca dashboard/grafik/kejadian | Diizinkan | | ☐ |
| 3.3 | Pengunjung | Tulis `actuator/fanMode` | Ditolak (dan UI tidak menampilkan kontrol) | | ☐ |
| 3.4 | Pengunjung | Tulis `alarm/mute` | Ditolak | | ☐ |
| 3.5 | Staff | Tulis `actuator/fanMode` & `lampMode` | Diizinkan | | ☐ |
| 3.6 | Staff | Tulis `alarm/mute` | Diizinkan | | ☐ |
| 3.7 | Staff | Tulis `current`, `history`, `events`, `alarm/active` | Ditolak | | ☐ |
| 3.8 | Staff/Pengunjung | Tulis `thresholds` | Ditolak (hanya Console) | | ☐ |
| 3.9 | Device | Tulis `current`, `alarm/{active,buzzer,status,reason}`, `history`, `events` | Diizinkan | | ☐ |
| 3.10 | Device | Tulis `actuator` | Ditolak | | ☐ |
| 3.11 | Tinjau kode app | Tidak ada penulisan `current`/`alarm` status/history/events | Tidak ditemukan | | ☐ |

### NFR-04 — Keamanan data dan kredensial

| # | Langkah | Kriteria | Hasil | Status |
|---|---|---|---|---|
| 4.1 | `git ls-files` + cari `secrets.h`, `google-services.json`, `.env`, API key | Tidak ada berkas/rahasia ter-commit | | ☐ |
| 4.2 | Cek `.gitignore` | Pola kredensial tercantum | | ☐ |
| 4.3 | Publish rules produksi | Rules aktif, bukan test mode | | ☐ |

### NFR-05 — Keterpeliharaan

| # | Pemeriksaan | Kriteria | Hasil | Status |
|---|---|---|---|---|
| 5.1 | Struktur paket `data/domain/ui/di` | Dipisah per tanggung jawab | | ☐ |
| 5.2 | Nama field `room1/current` | Sama dengan SRS §7.1 / `schema-v0.9.json` | | ☐ |
| 5.3 | Tabel penulis SRS §7.2 | Setiap path hanya satu penulis | | ☐ |
| 5.4 | Enum string | `"Staff"`, `"Pengunjung"`, `"Device"`, `"auto"`, `"on"`, `"off"`, label udara/cahaya/presensi sesuai kontrak | | ☐ |

### NFR-06 — Akurasi data (warm-up)

| # | Langkah | Kriteria | Hasil | Status |
|---|---|---|---|---|
| 6.1 | Boot ESP32, buka dashboard | 3 menit pertama `airLabel = "Memanaskan"`, `airWarmingUp = true` | | ☐ |
| 6.2 | Selama 3 menit | Tidak ada banner/buzzer bahaya udara | | ☐ |
| 6.3 | Setelah warm-up | Baseline TVOC terkunci; `airDelta` muncul | | ☐ |
| 6.4 | Paparan VOC (mis. alkohol) setelah warm-up | `airDelta ≥ 160` atau AQI ≥ 4 → label "Buruk", buzzer, event `air_bad` | | ☐ |

### NFR-07 — Usabilitas

Checklist 5 item:

| # | Butir | Bukti | Status |
|---|---|---|---|
| 7.1 | Semua kondisi utama ada di satu layar dashboard + tab Grafik/Kejadian/Kontrol/Profil | Screenshot layar 04/05/06/07 | ☐ |
| 7.2 | MUTE maksimal 2 tap, tombol ≥ 48 dp, berhenti ≤ 7 detik | Video/layar 07 | ☐ |
| 7.3 | Seluruh teks UI berbahasa Indonesia | Tinjauan layar | ☐ |
| 7.4 | Status berupa label (bukan hanya warna/angka) | Screenshot kartu metrik | ☐ |
| 7.5 | Uji 2 pengguna non-teknis | Catat waktu menemukan status & MUTE | ☐ |

- Catat hasil wawancara singkat (2 pengguna): nama/inisial, waktu, kendala.

### NFR-08 — Kompatibilitas

| # | Pemeriksaan | Kriteria | Hasil | Status |
|---|---|---|---|---|
| 8.1 | `minSdk = 26`, Kotlin, Compose, Firebase | Sesuai `app/build.gradle.kts` | | ☐ |
| 8.2 | `assembleDebug` di mesin bersih | Lolos | | ☐ |
| 8.3 | Instalasi & pemakaian di 2 HP berbeda | Lolos | | ☐ |

---

## 3. Verifikasi Fungsional (FR)

Isi "Hasil" dengan ringkas (mis. "banner muncul 3 dtk") dan tautkan bukti.

| ID | Skenario | Langkah inti | Hasil yang diharapkan | Hasil aktual | Status |
|---|---|---|---|---|---|
| FR-01 | Suhu tinggi | Panaskan sensor > `tempAlert` (35 °C) | Kartu "Di atas batas", banner, buzzer, event `temp_high`; tidak berulang < 60 dtk | | ☐ |
| FR-02 | Kipas otomatis | Set `fanMode=auto`, suhu > 31 °C lalu turun ≤ 30 °C | `fanStatus` ON lalu OFF (histeresis 1 °C); mode ON/OFF manual juga bekerja | | ☐ |
| FR-03 | Kualitas udara | Lihat label saat warm-up dan setelahnya; beri paparan VOC | Memanaskan → Baik/Sedang/Buruk sesuai `airDelta`/AQI; banner & event saat Buruk | | ☐ |
| FR-04 | Grafik & event | Buka tab Grafik dan Kejadian | ≤144 titik, min/avg/max benar, filter 24 jam & per tipe bekerja | | ☐ |
| FR-05 | Kehadiran & jam malam | Masuk/keluar area radar; set `nightStartHour/nightEndHour` agar sekarang termasuk jam malam | `presence` tidak ada/bergerak/diam; alarm + event `night_presence` saat jam malam | | ☐ |
| FR-06 | Mute darurat | Saat alarm aktif, Staff tekan MUTE | Berhenti ≤ 7 dtk, status "dibungkam", aktif lagi ≤ 60 dtk bila bahaya berlanjut; tetap berbunyi lokal saat internet putus | | ☐ |
| FR-07 | Cahaya | Tutup/sorot BH1750 | `lightLux` berubah; label Gelap (<40) / Terang (≥40) | | ☐ |
| FR-08 | Lampu otomatis | Gelap + ada orang; lalu cahaya luar +200 lux; lalu kosongkan ruangan | Lampu ON saat gelap+orang; OFF saat terang atau kosong ≥10 dtk; mode ON/OFF manual bekerja | | ☐ |
| FR-B01 | Auth & peran | Login Staff, logout, login Pengunjung, buka ulang app saat sesi aktif | Hak akses sesuai peran; sesi tersimpan; logout melepas pembacaan Firebase | | ☐ |
| FR-B02 | Dashboard & offline | Amati pembaruan 5 dtk; putuskan data >15 dtk | Data tampil ≤5 dtk; banner "Perangkat offline" tanpa menghapus data terakhir | | ☐ |

---

## 4. Verifikasi Kontrak Data (SRS §7)

| # | Path | Field wajib | Penulis | Hasil | Status |
|---|---|---|---|---|---|
| 4.1 | `room1/current` | 17 field sesuai schema | Device | | ☐ |
| 4.2 | `room1/actuator` | `fanMode`, `lampMode` ∈ {auto,on,off} | Staff | | ☐ |
| 4.3 | `room1/alarm` | `active`, `buzzer`, `status`, `reason`, `mute` | Device (status), Staff (mute) | | ☐ |
| 4.4 | `room1/thresholds` | 10 field default SRS §7.4 | Console | | ☐ |
| 4.5 | `room1/history/{epochSec}` | `temperature`, `humidity`, `airDelta`, `airAqi`, `lightLux`, `timestamp` (ms) | Device | | ☐ |
| 4.6 | `room1/events/{id}` | `timestamp`, `type`, `severity`, `message` | Device | | ☐ |

---

## 5. Rekap & Tanda Tangan

| Area | Butir lulus | Butir gagal | Catatan |
|---|---|---|---|
| Build (NFR-08) | | | |
| NFR-01/02 | | | |
| NFR-03/04 | | | |
| NFR-05/06 | | | |
| NFR-07 | | | |
| FR-01…FR-08 | | | |
| FR-B01/B02 | | | |

| Peran | Nama | Tanggal | Tanda tangan |
|---|---|---|---|
| Penguji | | | |
| Reviewer (Scrum Master) | | | |
| Product Owner | | | |

> Setelah semua butir lulus, perbarui status task di [`tasks.md`](tasks.md), isi kolom Sumber/[OBS-xx] pada SRS Bab 3–4 bila observasi sudah dilakukan, dan lampirkan bukti pada laporan akhir.
