# Instalasi dan operasi DDM

[Indeks](../README.md) · [Konfigurasi](CONFIGURATION.md) · [Validasi](VALIDATION.md)

## Pemasangan awal

1. Siapkan Java 21 dan server uji Paper target 1.21.1. [Build](DEVELOPMENT.md) menghasilkan `build/libs/DynamicDifficultyManager-1.0.0.jar`.
2. Hentikan server, salin JAR ke `plugins/`, hindari duplikat versi.
3. Untuk menyiapkan sebelum enable pertama, buat folder `plugins/DynamicDifficultyManager/` dan salin [config resource](../../src/main/resources/config.yml) sebagai `config.yml`. Cocokkan `time-world` dan pilih apakah semua world terpengaruh.
4. Mulai server dan periksa log aktif serta difficulty yang diterapkan. Jalankan `/ddm`.

Tidak ada dependensi plugin wajib/opsional dalam metadata, endpoint jaringan, atau kredensial pada implementasi DDM. Pemain hanya memiliki command status. Pengubahan config/difficulty/waktu server tetap merupakan akses administratif dari luar command DDM.

## Data, backup, restore dan upgrade

Data plugin berada di `getDataFolder()`, lazimnya `plugins/DynamicDifficultyManager/`: `config.yml` dan `data.yml`. State rotasi disimpan ketika hari bertambah, waktu mundur, first-run, dan disable. Tidak ada backup otomatis atau migrasi schema. Penulisan YAML langsung melalui `YamlConfiguration.save`; jangan menganggapnya transaksi crash-safe. Sumber: [RotationData.save](../../src/main/java/com/ddm/RotationData.java), [DayTracker](../../src/main/java/com/ddm/DayTracker.java), [DDMPlugin.onDisable](../../src/main/java/com/ddm/DDMPlugin.java).

Hentikan server normal, tunggu log `Data rotasi disimpan.`, periksa tidak ada `Gagal menyimpan data.yml!`, lalu salin JAR, folder plugin, dan backup world sumber pada waktu yang konsisten. Patokan hari tergantung `getFullTime` world, sehingga mengembalikan hanya YAML tanpa world dapat menghasilkan lompatan progres. Saat restore, kembalikan salinan yang cocok ketika server berhenti, mulai server, lalu periksa status dan difficulty. Menghapus `data.yml` akan memulai state awal berdasarkan waktu world saat enable berikutnya; simpan backup sebelum tindakan itu.

Untuk upgrade, uji JAR baru pada salinan world dan folder plugin, bandingkan resource config versi baru dan evaluasi perubahan tahap terhadap indeks/progres tersimpan. Tidak ada kebijakan kompatibilitas data lintas versi yang ditemukan. `saveDefaultConfig` tidak menambahkan key baru ke file lama sebagai migrasi tersendiri.

## Troubleshooting

| Kondisi/log | Penyebab yang terlihat pada implementasi | Langkah pemeriksaan |
|---|---|---|
| `World '...' belum tersedia. Menunggu world load...` | World sumber tidak ditemukan saat enable | Cocokkan nama dan pemuatan world; scheduler memeriksa setiap 20 tick tanpa batas waktu |
| Command status belum berfungsi saat world belum tersedia | Executor baru dipasang pada `startPlugin` | Pastikan world berhasil ditemukan dan log aktif muncul |
| `check-interval-ticks terlalu kecil` | Nilai <1 | Gunakan integer >=1; nilai efektif fallback 20 |
| `Stage #...` warning | Difficulty/days invalid | Perbaiki setiap entri sesuai referensi, lalu restart |
| `Tidak ada tahap difficulty valid ...` | Semua entri ditolak atau list kosong | Plugin memakai NORMAL 1 hari; periksa list sebelum restart |
| `Gagal membaca data.yml, memulai dari awal.` | Exception saat load | Simpan file bermasalah, periksa YAML dan pulihkan backup; parser YAML juga dapat melaporkan error sendiri |
| `Gagal menyimpan data.yml!` | IOException saat save | Periksa akses direktori dan ruang disk; log disable bukan bukti save sukses |
| Difficulty berbeda dari `/ddm` | Status membaca tahap, bukan difficulty aktual world | Periksa admin/plugin lain yang mengubah difficulty dan world yang baru dimuat |
| Hari tidak bertambah | `getFullTime()/24000` belum meningkat, world salah, atau waktu berhenti | Periksa world sumber dan game rule waktu pada server uji |
| Setelah lompatan waktu hanya satu notifikasi | Loop hanya broadcast tahap akhir | Sesuai implementasi; lihat progres dengan `/ddm` |
| Sound error saat tahap berubah | `Key.key` malformed dan tidak ditangkap lokal | Gunakan key valid/kosong atau matikan sound, lalu restart |

Sumber: [DDMPlugin](../../src/main/java/com/ddm/DDMPlugin.java), [RotationConfig](../../src/main/java/com/ddm/RotationConfig.java), [DifficultyRotationManager](../../src/main/java/com/ddm/DifficultyRotationManager.java). Tidak ada command pemulihan administratif DDM; pulihkan file dalam keadaan server berhenti.
