# Kalender Darussholah (Android)

Aplikasi Android berisi kalender Masehi, Hijriyah, dan Jawa (pasaran, weton, neptu), tanggal merah dan cuti bersama, jadwal sholat (kriteria Kemenag), dan alarm adzan yang tetap berbunyi saat HP terkunci.

## Unduh APK

File APK terbaru: https://github.com/zailasati-sys/Kalender-online/releases/latest/download/KalenderDarussholah.apk

## Cara membuat file APK

### Pilihan 1: lewat GitHub (tanpa memasang apa pun)
1. Unggah semua isi folder ini ke repositori GitHub.
2. Buka tab **Actions** dan tunggu proses "Buat APK" selesai (sekitar 5 menit).
3. Klik proses yang sudah selesai, lalu unduh **KalenderDarussholah-apk** di bagian Artifacts. Isinya file `app-release.apk`.

### Pilihan 2: dengan Android Studio di komputer
1. Buka Android Studio, pilih **Open**, lalu pilih folder ini.
2. Tunggu proses sinkronisasi selesai.
3. Pilih menu **Build > Build App Bundle(s) / APK(s) > Build APK(s)**.
4. File APK ada di `app/build/outputs/apk/`.

## Cara memasang di HP
1. Kirim file APK ke HP (misalnya lewat WhatsApp atau kabel data), lalu buka file tersebut.
2. Kalau muncul peringatan "sumber tidak dikenal", izinkan pemasangan dari aplikasi itu.
3. Buka aplikasinya dan izinkan notifikasi.
4. Di bagian **Lokasi dan alarm adzan**: pilih lokasi, tekan **Pilih suara adzan** untuk memilih file MP3 adzan dari HP, lalu tekan **Aktifkan alarm adzan**.

Khusus HP Xiaomi (MIUI/HyperOS): buka Setelan > Aplikasi > Kalender Darussholah, nyalakan **Mulai otomatis** dan atur **Penghemat baterai** ke **Tanpa batasan**, supaya alarm tidak dimatikan sistem.

## Catatan
- Libur nasional 2026 dan 2027 sesuai SKB 3 Menteri. Libur tahun lain adalah perkiraan.
- Tanggal Hijriyah memakai Umm al-Qura dan bisa dikoreksi ±1 hari.
- Isi tampilan ada di `app/src/main/assets/index.html`.
