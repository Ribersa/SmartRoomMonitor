# Peta Keterlacakan Modul M1

**Pemilik:** Ahmad Syakir Lathifuddin (241111026)  
**Baseline:** SRS v1.0, 24 November 2026  
**Kontrak data:** `firebase/schema-v0.9.json`, `firebase/database.rules.json`  
**Pemodelan:** `docs/uml_revisi_puml/`

Dokumen ini memetakan kebutuhan M1 ke berkas implementasi dan butir verifikasi. Dokumen ini tidak mengubah requirement, kontrak data, maupun perilaku aplikasi/firmware.

---

## 1. Ringkasan

| ID | Nama | Diagram UML | Bukti verifikasi |
|---|---|---|---|
| FR-01 | Suhu dan peringatan suhu tinggi | UC-03 (`04_sequence_uc03_suhu_ruangan.puml`) | `checklist-verifikasi-srs-v1.0.md` FR-01 |
| FR-02 | Kontrol kipas | UC-08 (`08_sequence_uc08_kontrol_kipas.puml`) | `checklist-verifikasi-srs-v1.0.md` FR-02 |
| NFR-01 | Kinerja | Tidak berlaku | `checklist-verifikasi-srs-v1.0.md` §2 NFR-01 |
| NFR-02 | Keandalan | UC-12 (`09_sequence_uc12_status_offline.puml`) | `checklist-verifikasi-srs-v1.0.md` §2 NFR-02 |

---

## 2. FR-01 — Suhu dan peringatan suhu tinggi

**Alur:** SHT30-D membaca suhu dan RH → ESP32 menulis `room1/current` → jika suhu > `tempAlert` ESP32 membunyikan buzzer, menulis `room1/alarm`, dan mencatat `room1/events` tipe `temp_high` → aplikasi menampilkan kartu suhu, badge, banner, dan label kelembapan.

| Lapisan | Berkas | Bagian |
|---|---|---|
| Sensor | `firmware/smartroom_esp32s3_firebase/SensorManager.cpp` | `bacaSemua()`, pembacaan SHT30-D dan label kelembapan |
| Ambang | `firmware/smartroom_esp32s3_firebase/config.h` | `SUHU_ALERT_DEFAULT`, `DEBOUNCE_EVENT_MS` |
| Alarm lokal | `firmware/smartroom_esp32s3_firebase/BuzzerManager.cpp` | `alarmSuhuTinggi()`, cabang `temp_high` |
| Evaluasi | `firmware/smartroom_esp32s3_firebase/smartroom_esp32s3_firebase.ino` | evaluasi alarm dan pencatatan event `temp_high` |
| Kirim data | `firmware/smartroom_esp32s3_firebase/FirebaseManager.cpp` | `pushCurrent()`, `syncAlarmIfDirty()` |
| Model | `app/src/main/java/com/smartroommonitor/domain/model/RoomCurrent.kt` | `temperature`, `humidityLabel`, `timestampMs` |
| Baca data | `app/src/main/java/com/smartroommonitor/data/rtdb/RoomCurrentDataSource.kt` | listener `room1/current` |
| Ambang app | `app/src/main/java/com/smartroommonitor/data/rtdb/ThresholdDataSource.kt` | `tempAlert` |
| UI | `app/src/main/java/com/smartroommonitor/ui/dashboard/DashboardScreen.kt` | `TemperatureCard()` dan badge “Di atas batas” |
| Banner | `app/src/main/java/com/smartroommonitor/ui/dashboard/AlarmBanner.kt` | banner `room1/alarm` |

**Kriteria lulus:** suhu > 35,0 °C menampilkan badge/banner, buzzer berbunyi, `room1/events` berisi `temp_high`, dan event yang sama tidak tercatat lagi dalam 60 detik.

---

## 3. FR-02 — Kontrol kipas

**Alur:** Staff memilih mode di aplikasi → aplikasi menulis `room1/actuator/fanMode` → ESP32 membaca perintah → `FanManager` menerapkan mode/histeresis → status fisik ditulis ke `room1/current/fanStatus` → aplikasi menampilkan status.

| Lapisan | Berkas | Bagian |
|---|---|---|
| Perintah | `app/src/main/java/com/smartroommonitor/data/rtdb/ActuatorDataSource.kt` | `setFanMode()`, nilai `auto`/`on`/`off` |
| UI kontrol | `app/src/main/java/com/smartroommonitor/ui/control/ControlScreen.kt` | segmented Kipas dan catatan histeresis |
| State kontrol | `app/src/main/java/com/smartroommonitor/ui/control/ControlViewModel.kt` | `setFanMode()`, status fisik `fanOn` |
| Ambang | `app/src/main/java/com/smartroommonitor/data/rtdb/ThresholdDataSource.kt` | `tempFanOn`, `tempFanHysteresis` |
| Aktuator | `firmware/smartroom_esp32s3_firebase/FanManager.cpp` | `evaluasiSuhu()`, `setModeFromString()` |
| Evaluasi | `firmware/smartroom_esp32s3_firebase/smartroom_esp32s3_firebase.ino` | pemanggilan `fan.evaluasiSuhu()` tiap siklus sensor |
| Kirim status | `firmware/smartroom_esp32s3_firebase/FirebaseManager.cpp` | `pushCurrent()` menulis `fanStatus` |
| UI dashboard | `app/src/main/java/com/smartroommonitor/ui/dashboard/DashboardScreen.kt` | `DeviceCard()`, baris Kipas |

**Kriteria lulus:** mode Otomatis menyalakan kipas saat suhu > 31,0 °C dan mematikannya pada ≤ 30,0 °C; mode Selalu ON/OFF bekerja; `fanStatus` di dashboard berubah mengikuti kondisi fisik.

---

## 4. NFR-01 — Kinerja

**Target:** perubahan kondisi tampil ≤ 7 detik; cold start < 3 detik.

| Komponen | Nilai | Berkas |
|---|---|---|
| Interval evaluasi sensor | 2000 ms | `config.h` `INTERVAL_SENSOR_EVAL_MS` |
| Interval push telemetri | 3000 ms | `config.h` `INTERVAL_TELEMETRI_PUSH_MS` |
| Interval poll perintah | 2000 ms | `config.h` `INTERVAL_CONTROL_POLL_MS` |
| Listener aplikasi | `addValueEventListener` | `RoomCurrentDataSource.kt` |
| Cold start | `SessionLoadingScreen` + sesi lokal | `ui/navigation/AppNavHost.kt` |

**Cara uji:** ikuti §2 NFR-01 pada checklist. Isi 10 sampel latensi dan 3 sampel `am start -W`. Lulus bila 9/10 sampel ≤ 7 detik dan cold start < 3000 ms.

---

## 5. NFR-02 — Keandalan

**Target:** auto-reconnect setelah koneksi putus; banner offline muncul ≤ 20 detik; hilang ≤ 10 detik setelah data masuk; data terakhir tetap tampil.

| Komponen | Berkas | Bagian |
|---|---|---|
| Deteksi kesegaran | `app/src/main/java/com/smartroommonitor/domain/usecase/Freshness.kt` | `STALE_AFTER_MS = 15_000`, `freshnessOf()` |
| Timer kesegaran | `app/src/main/java/com/smartroommonitor/ui/dashboard/DashboardViewModel.kt` | loop 1 detik |
| Banner offline | `app/src/main/java/com/smartroommonitor/ui/dashboard/DashboardScreen.kt` | `OfflineBanner` saat `Stale`/`NoData` |
| Cache data | `app/src/main/java/com/smartroommonitor/data/local/AppDatabase.kt` | snapshot Room |
| Reconnect firmware | `firmware/smartroom_esp32s3_firebase/FirebaseManager.cpp` | `ensureWifiConnected()`, `WiFi.setAutoReconnect(true)` |
| Reconnect Firebase | `firmware/smartroom_esp32s3_firebase/FirebaseManager.cpp` | `ensureAuthenticated()`, retry loop Core 0 |

**Cara uji:** ikuti §2 NFR-02 pada checklist: 15 menit tanpa putus, matikan ESP32/hotspot, nyalakan kembali, dan putus-sambung Wi-Fi 3 kali.

---

## 6. Batas Tanggung Jawab

- **FR-B02** (dashboard 5 detik dan banner offline) dikerjakan bersama; bukti **NFR-02** tetap menjadi tanggung jawab M1.
- **FR-06** (tombol MUTE dan re-arm 60 detik) milik M3. M1 hanya menyediakan alarm suhu lokal dan event `temp_high`.
- **FR-03/FR-04** milik M2, **FR-05/FR-06** milik M3, **FR-07/FR-08** milik M4.
- Aplikasi tidak menulis `room1/current`, `room1/alarm/{active,buzzer,status,reason}`, `room1/history`, atau `room1/events`.

---

## 7. Catatan Terbuka

1. Banner suhu di aplikasi saat ini bergantung pada `room1/alarm`; fallback dari `temperature > tempAlert` belum ditambahkan.
2. Pembacaan SHT30-D yang gagal masih dikirim sebagai `0.0` °C oleh `FirebaseManager::pushCurrent()`, sehingga dashboard dapat menampilkan “Normal” secara keliru.
3. Perubahan `tempAlert`/`tempFanOn` dari Firebase Console sampai ke firmware paling lambat 30 detik (`INTERVAL_THRESHOLD_POLL_MS`), sedangkan aplikasi membaca threshold secara langsung.
4. Seluruh butir FR-01, FR-02, NFR-01, dan NFR-02 pada checklist masih menunggu bukti uji perangkat.
