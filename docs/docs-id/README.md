# DynamicDifficultyManager (DDM)

Plugin Paper yang mengganti difficulty secara otomatis berdasarkan pergantian hari Minecraft. Siklus bawaan adalah **EASY 3 hari → NORMAL 2 hari → HARD 1 hari**, lalu mengulang. Progres disimpan agar dapat dilanjutkan setelah restart.

Target build: **Paper API 1.21.1 dan Java 21**. Kompatibilitas runtime dan batas pengujian ada di [catatan validasi](docs/VALIDATION.md).

## Setup di server Minecraft

1. Build plugin dengan langkah di bawah, lalu hentikan server dan salin `build/libs/DynamicDifficultyManager-1.0.0.jar` ke `plugins/`.
2. Siapkan `plugins/DynamicDifficultyManager/config.yml` dari [konfigurasi bawaan](src/main/resources/config.yml), lalu sesuaikan pengaturan berikut.
3. Jalankan server dan pastikan log menampilkan `DynamicDifficultyManager aktif!`. Plugin langsung menerapkan difficulty tahap aktif.

| Pengaturan | Fungsi |
|---|---|
| `time-world` | World sumber perhitungan hari; bawaan `world` |
| `apply-all-worlds` | Terapkan difficulty ke semua world yang dimuat; bawaan `true` |
| `stages` | Urutan difficulty dan jumlah hari setiap tahap |
| `messages` | Notifikasi chat, title, subtitle, action bar, dan suara |

Gunakan `/ddm` untuk melihat tahap, progres, dan sisa hari. Command tersedia untuk pemain dan console melalui permission `ddm.status` (default semua pemain). Perubahan config memerlukan **restart server**; tidak ada command reload.

Hari dihitung dari waktu Minecraft pada world sumber, bukan hari kalender. Lihat [panduan penggunaan](docs/USAGE.md) untuk efek tidur dan perubahan waktu.

## Setup lokal untuk developer

Install **JDK 21**, clone repository, lalu build dari folder project. Gradle wrapper sudah tersedia; tidak perlu memasang Gradle terpisah.

```powershell
git clone https://github.com/RIFAI1010/ddm.git
cd ddm
.\gradlew.bat build --no-daemon
```

Linux/macOS: gunakan `./gradlew build --no-daemon`. Jika menjalankan perintah dalam workspace yang mewajibkan RTK, tambahkan `rtk proxy` di depannya.

Hasil build: `build/libs/DynamicDifficultyManager-1.0.0.jar`. Gunakan server dan world uji untuk mencoba perubahan waktu atau difficulty. Build menjalankan task test, tetapi belum ada test case otomatis.

## Dokumentasi detail

- [Penggunaan, command, permission, dan siklus hari](docs/USAGE.md)
- [Konfigurasi dan nilai default](docs/CONFIGURATION.md)
- [Instalasi, backup, restore, dan troubleshooting](docs/OPERATIONS.md)
- [Arsitektur, persistence, dan pengembangan](docs/DEVELOPMENT.md)
- [Hasil verifikasi, batas pengujian, dan temuan kode](docs/VALIDATION.md)
- [Panduan AI coding agent](docs/AI_GUIDE.md)
