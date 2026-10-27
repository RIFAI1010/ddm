# Penggunaan DDM

[Indeks](../README.md) · [Konfigurasi](CONFIGURATION.md) · [Operasi](OPERATIONS.md)

## Pemain: melihat status

Jalankan `/ddm`. Output memuat difficulty tahap aktif, `Phase`, `Progress`, dan `Remaining` beserta difficulty tahap berikutnya. Contoh kondisi awal default yang dihitung dari kode: tahap 1/3, EASY, progress 0/3 hari, tersisa 3 hari menuju NORMAL. Ini contoh perhitungan, bukan hasil uji server.

| Sintaks | Alias | Pengguna dan permission | Efek dan contoh |
|---|---|---|---|
| `/ddm` | Tidak dideklarasikan | Pemain/console; `ddm.status` | Tampilkan status; console menggunakan `ddm` |

Handler tidak membaca argumen. `/ddm reload` tetap menampilkan status dan tidak memuat ulang konfigurasi. Tidak ada subcommand, command pengubahan tahap, tab completer khusus, GUI, item, atau custom event yang ditemukan. Sumber: [StatusCommand.onCommand](../../src/main/java/com/ddm/StatusCommand.java), registrasi pada [DDMPlugin.startPlugin](../../src/main/java/com/ddm/DDMPlugin.java).

| Node | Default metadata | Pemeriksaan dan fungsi |
|---|---|---|
| `ddm.status` | `true` | Permission pada metadata command `/ddm`; melihat status |

Tidak ada parent/children/wildcard atau pemeriksaan permission lain dalam kode. Executor tidak memeriksa permission ulang, sehingga pembatasan command berasal dari [plugin.yml](../../src/main/resources/plugin.yml).

## Administrator: memahami siklus

Hari adalah `world.getFullTime() / 24000` dengan pembagian integer pada `time-world`, bukan hari kalender atau lama pemain online. Pada startup pertama, hari sekarang menjadi patokan dan tidak menambahkan progres masa lalu. Tahap pertama segera diterapkan. Pada startup berikutnya, tahap tersimpan diterapkan; selisih hari baru diproses saat poll berikutnya.

Dengan default, setelah tiga pergantian hari sumber, tahap berubah dari EASY ke NORMAL. Dua hari berikutnya menjadi HARD, satu hari berikutnya kembali EASY. Ketika waktu melompat melewati beberapa tahap, loop memproses seluruh progres tetapi menerapkan dan mengumumkan hanya tahap akhir. Waktu mundur mengubah patokan `last-processed-day` tanpa mengurangi progres tahap; ketika waktu maju lagi, selisih dari patokan baru dapat dihitung kembali. Karena itu jangan menganggap manipulasi waktu bebas efek terhadap rotasi. Sumber: [DayTracker.pollAndReturnNewDays](../../src/main/java/com/ddm/DayTracker.java), [DifficultyRotationManager.tick](../../src/main/java/com/ddm/DifficultyRotationManager.java).

`apply-all-worlds=true` menerapkan difficulty pada semua world yang sedang dimuat ketika startup atau pergantian tahap. `false` hanya pada world sumber. Tidak ada listener world-load untuk langsung menyamakan world yang baru dimuat setelah rotasi berjalan. Pengubahan difficulty manual oleh admin/plugin lain tidak diperiksa atau dikoreksi pada setiap tick; kode menerapkan ulang saat startup dan saat tahap berubah.

Notifikasi ditujukan kepada audience server untuk chat, dan semua pemain online untuk title/action bar/suara, juga ketika difficulty hanya diterapkan ke world sumber. Title masuk 500 ms, tampil 3 detik, keluar 1 detik. Action bar dikirim saat perubahan tahap, bukan tampilan terus-menerus. `{days}` pada notifikasi berarti durasi penuh tahap, bukan progress atau sisa hari saat lompatan waktu. Startup menerapkan difficulty tanpa memanggil broadcast pergantian. Sumber: `setDifficultyToWorlds`, `broadcastChange`, dan `formatMessage` pada `DifficultyRotationManager`.
