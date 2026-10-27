# Validasi dan temuan DDM

[Indeks](../README.md) · [Pengembangan](DEVELOPMENT.md) · [Operasi](OPERATIONS.md)

## Pemeriksaan yang dilakukan, 26 Oktober 2026

| Jenis | Hasil dan batas bukti |
|---|---|
| Statis | Enam file Java, resource config/metadata, Gradle/settings/wrapper diperiksa; command `/ddm`, satu permission dan seluruh key dicocokkan dengan parser/consumer. Dokumentasi lama dan salinan build `.md`/`.mdx` tidak dipakai |
| Build awal | `rtk proxy .\gradlew.bat build --no-daemon` berhasil setelah percobaan download awal terhalang jaringan; task kompilasi memakai hasil UP-TO-DATE |
| Kompilasi ulang | `rtk proxy .\gradlew.bat build --rerun-tasks --no-daemon` berhasil, 18 detik; compileJava, processResources, jar dieksekusi |
| Pengujian otomatis | Task test ikut build dan `NO-SOURCE`; tidak ada test case ditemukan. Task test terpisah tidak dijalankan |
| Artefak | `build/libs/DynamicDifficultyManager-1.0.0.jar` ditemukan setelah build |
| Minecraft runtime | Server tidak dijalankan; perubahan waktu, world dan notifikasi belum diuji langsung |
| Dokumentasi | Tautan lokal, kelengkapan key dan konsistensi struktur diperiksa pada berkas baru saja |

## Rencana uji manual, belum dijalankan

Gunakan world/server terpisah dan backup awal. Perintah vanilla di bawah memerlukan akses admin; jangan jalankan pada world produksi.

| Skenario | Langkah dan hal yang perlu diverifikasi |
|---|---|
| First-run | Tanpa data sebelumnya: EASY tahap 1/3, progress 0; difficulty diterapkan saat startup |
| Batas hari | Pada world sumber uji, `/time add 24000`; tunggu poll lalu `/ddm`. Dengan default, tiga penambahan hari dari first-run memindahkan ke NORMAL |
| Multi-stage | Pada salinan bersih, tambah beberapa hari sekaligus; progress dihitung dan hanya tahap akhir diumumkan |
| Waktu mundur | Catat progress, mundurkan fullTime pada lingkungan uji, periksa patokan berubah tanpa progress turun; maju kembali dan amati perhitungan |
| Restart | Hentikan normal, periksa tiga key state, mulai lagi dan cocokkan tahap/progres |
| Cakupan world | Bandingkan apply-all-worlds true/false; muat world baru sesudah startup dan amati tidak ada listener apply langsung |
| World terlambat | Nama sumber belum dimuat: log menunggu; muat world, pastikan timer aktif dan command dipasang |
| Validasi config | Interval <1, difficulty salah, days 0/non-integer, list kosong; periksa warning dan fallback |
| Notifikasi | Aktifkan tiap kanal, cek placeholder dan title timings; action bar sekali, audience semua pemain |
| State invalid | Pada salinan berhenti saja, uji indeks di luar rentang dan progress tak wajar; simpan backup sebelum edit |
| Permission/console | `/ddm` untuk pemain dan console; tolak node melalui pengelola permission; argumen `reload` tetap status |
| Penyimpanan gagal | Pada salinan terisolasi, simulasikan folder tak dapat ditulis dan periksa error, tanpa menganggap data tersimpan |

## Temuan kode terpisah, tidak diperbaiki

1. [DifficultyRotationManager.tick](../../src/main/java/com/ddm/DifficultyRotationManager.java) mengubah `long newDays` menjadi int lalu menjumlahkannya ke int progress. Lompatan fullTime sangat besar dapat overflow. Tidak ada validasi rentang progress nonnegatif atau terlalu besar dari `data.yml`.
2. Sound memakai `Key.key` tanpa validasi ketika load dan tanpa catch lokal pada broadcast. Key malformed dapat menggagalkan pemanggilan task setelah state disimpan. Perilaku scheduler setelah exception perlu uji runtime.
3. `apply-all-worlds` hanya mengiterasi world yang dimuat saat apply; tidak ada listener untuk world baru. Status command melaporkan tahap internal, bukan membaca difficulty aktual world. Pengubahan difficulty dari luar dapat membuat keduanya berbeda sampai apply berikutnya.
4. Waktu mundur memperbarui patokan hari; ketika maju kembali, hari yang pernah terlewati dapat dihitung lagi dari patokan baru. Komentar tentang pencegahan double-count tidak menjadi jaminan perilaku. Dokumentasi mengikuti implementasi [DayTracker](../../src/main/java/com/ddm/DayTracker.java).
5. [RotationData.save](../../src/main/java/com/ddm/RotationData.java) menangkap IOException dan tidak mengembalikan status. Caller dapat melanjutkan apply/broadcast atau mencetak `Data rotasi disimpan.` meskipun save gagal. Tidak ada atomic replace, backup otomatis, atau schema migration yang ditemukan.

Ketersediaan server/world runtime, kompatibilitas lintas versi/Folia, serta lisensi project belum dipastikan. Tidak ada perubahan kode/config runtime/dependensi dalam tugas dokumentasi.
