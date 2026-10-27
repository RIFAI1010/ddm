# Panduan AI coding agent: DDM

[Indeks](../README.md) · [Pengembangan](DEVELOPMENT.md) · [Validasi](VALIDATION.md)

DDM merotasi difficulty berdasarkan hari fullTime satu world. Periksa kode terbaru, jangan memakai dokumentasi sebagai pengganti penelusuran implementasi. Patuhi instruksi agen workspace.

| Perubahan | Sumber yang harus diperiksa |
|---|---|
| Key/default/notifikasi | `src/main/resources/config.yml`, `RotationConfig.load`, `DifficultyRotationManager.broadcastChange` |
| Hari/rotasi | `DayTracker.pollAndReturnNewDays`, `DifficultyRotationManager.tick/applyCurrentDifficulty` |
| State/migrasi | `RotationData.load/save`, seluruh pemanggil save, state world |
| Command/permission | `plugin.yml`, `StatusCommand`, `DDMPlugin.startPlugin` |
| Lifecycle/scheduler | `DDMPlugin.onEnable/scheduleWorldWait/startPlugin/onDisable` |
| Build/versi | `build.gradle.kts`, `settings.gradle.kts`, wrapper dan resource processing |

Dari root: `rtk proxy .\gradlew.bat build --no-daemon`, lalu `rtk proxy .\gradlew.bat test --no-daemon` bila ada test yang ditambahkan. Periksa hasil aktual di VALIDATION. Java 21, Gradle 8.10.2, Paper API 1.21.1; jangan menyatakan rentang dukungan runtime berdasarkan target kompilasi saja.

Pertahankan snapshot config immutable dan pemisahan tracker/rotasi/persistence. FullTime berbeda dari jam dinding. Tahap tersimpan berindeks 0, tampilan berindeks 1. World harus tersedia sebelum executor status dan tickTask aktif. Penulisan YAML sinkron; tidak ada migrasi atau transaksi atomik. Tidak ada listener world-load untuk apply ulang. Scheduler Bukkit sinkron tidak membuktikan Folia.

Sebelum menyatakan selesai: periksa semua stage validasi/fallback, first-run, restart, index invalid, waktu mundur/maju, target satu/semua world, notifikasi tahap akhir, dan perilaku config berubah dengan data lama. Jalankan build dan bedakan test NO-SOURCE dari test case. Jangan mengubah world produksi untuk pengujian. Perubahan command memperbarui USAGE, key memperbarui CONFIGURATION, state/operasi memperbarui OPERATIONS dan DEVELOPMENT, hasil uji/masalah memperbarui VALIDATION. Area yang perlu pemeriksaan tambahan: casting selisih hari ke int, progress data rusak, malformed sound key, pemuatan world terlambat, dan kegagalan save.
