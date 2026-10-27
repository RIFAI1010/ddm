# Pengembangan DDM

[Indeks](../README.md) · [AI guide](AI_GUIDE.md) · [Validasi](VALIDATION.md)

## Build lokal

Gunakan JDK 21 dari root `ddm` dengan akses Maven Central, repository Paper dan distribusi Gradle:

```powershell
rtk proxy .\gradlew.bat build --no-daemon
rtk proxy .\gradlew.bat test --no-daemon
```

Unix memakai `rtk proxy ./gradlew build --no-daemon` dan `rtk proxy ./gradlew test --no-daemon`. `rtk` mengikuti instruksi workspace; build project sendiri menggunakan Gradle wrapper 8.10.2. Artefak: `build/libs/DynamicDifficultyManager-1.0.0.jar` berdasarkan [settings.gradle.kts](../../settings.gradle.kts) dan [build.gradle.kts](../../build.gradle.kts). Paper API 1.21.1-R0.1-SNAPSHOT adalah compile-only. `processResources` mengganti `${version}` di `plugin.yml` dengan versi project `1.0.0`; tidak ada shading.

Tidak ditemukan test source/framework test, CI, signing, publishing, atau workflow release. Task test tetap ada dari plugin Java; `NO-SOURCE` bukan keberhasilan test case. Hasil sesi ini pada VALIDATION. Rilis manual yang disarankan: ubah versi Gradle, build, periksa metadata yang diproses, uji server pada salinan data/world, lalu distribusikan JAR. Itu bukan proses resmi otomatis yang ditemukan.

## Arsitektur dan lifecycle

| Area | Class/metode utama | Tanggung jawab |
|---|---|---|
| Entry point | [DDMPlugin.onEnable/startPlugin/onDisable](../../src/main/java/com/ddm/DDMPlugin.java) | Config, data, pencarian world, scheduler dan command |
| Config | [RotationConfig.load](../../src/main/java/com/ddm/RotationConfig.java) | Snapshot immutable, record Stage/MessageEntry/SoundEntry, validasi stage |
| Persistence | [RotationData.load/save](../../src/main/java/com/ddm/RotationData.java) | Tiga key state YAML, first-run, getter/setter |
| Sumber hari | [DayTracker.pollAndReturnNewDays](../../src/main/java/com/ddm/DayTracker.java) | Selisih integer hari fullTime, penanganan waktu mundur |
| Rotasi | [DifficultyRotationManager.tick](../../src/main/java/com/ddm/DifficultyRotationManager.java) | Akumulasi hari, loop tahap, save, apply dan broadcast |
| Command | [StatusCommand.onCommand](../../src/main/java/com/ddm/StatusCommand.java) | Menampilkan state, tidak mengubahnya |

Enable menyalin default, memuat snapshot config dan state. Jika world tidak ada, timer sinkron memeriksa setiap 20 tick; saat ditemukan, timer itu membatalkan dirinya lalu memulai plugin. `startPlugin` membuat DayTracker, menginisialisasi first-run, menerapkan tahap aktif, menjadwalkan tick dengan delay/period konfigurasi, lalu memasang executor `/ddm`. Tidak ada listener event.

Setiap poll membaca fullTime world, memperbarui patokan hari dan progres. Bila threshold dilampaui, loop berpindah indeks modulo jumlah stage; data disimpan sebelum difficulty dan notifikasi akhir diterapkan. Disable membatalkan tickTask jika ada dan menyimpan state. Timer penunggu tidak disimpan dalam field untuk dibatalkan eksplisit pada disable; scheduler dimiliki plugin. Tidak ada mekanisme reload config, cache lintas server, atau migrasi.

Semua scheduler yang dibuat adalah Bukkit sinkron. Pembacaan world, penulisan difficulty, command, broadcast dan I/O YAML berjalan pada jalur sinkron tersebut. Ini dapat menahan main thread ketika penyimpanan lambat; jangan memindahkan akses world ke async tanpa desain yang tepat. Tidak ada `folia-supported`, region/entity scheduler, maupun verifikasi Folia.

## Extension dan pola perubahan

Class/record dan getter public tersedia tetapi tidak ada API module, service registration, custom event, atau janji kompatibilitas eksternal. `DifficultyRotationManager.config()`/`data()` mengekspos objek internal; jangan menganggapnya extension point stabil. Tidak ada contoh integrasi plugin eksternal yang dapat diverifikasi.

Untuk menambah opsi, ubah resource dan parser snapshot bersama, kemudian consumer dan tabel CONFIGURATION. Untuk mekanik rotasi, periksa batas hari, first-run, lompatan maju/mundur, overflow, urutan save/apply, dan tahap tersimpan setelah konfigurasi berubah. Untuk command baru, ubah metadata, handler, registrasi dan permission. Untuk notifikasi, pertahankan substitusi token dan perilaku audience yang eksplisit. Rencana manual di VALIDATION harus dijalankan pada world uji, bukan produksi.

Glosarium: **hari** = indeks fullTime/24000; **stage/tahap** = satu entri difficulty dan durasinya; **progress** = hari yang terkumpul dalam tahap; **time-world/world sumber** = satu world yang menentukan waktu; **apply-all-worlds** = cakupan penerapan, bukan sumber waktu tambahan.
