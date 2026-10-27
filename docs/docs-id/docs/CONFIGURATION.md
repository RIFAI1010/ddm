# Konfigurasi DDM

[Indeks](../README.md) · [Penggunaan](USAGE.md) · [Operasi](OPERATIONS.md)

Edit `plugins/DynamicDifficultyManager/config.yml` saat server berhenti, lalu mulai ulang. Tidak ada reload konfigurasi yang diimplementasikan. Tabel menunjukkan default resource instalasi baru; parser Java mempunyai fallback berbeda untuk sejumlah pesan. Sumber: [resource config.yml](../../src/main/resources/config.yml), [RotationConfig.load](../../src/main/java/com/ddm/RotationConfig.java).

| Key | Tipe | Default resource | Nilai/efek |
|---|---|---|---|
| `time-world` | string | `world` | Nama world sumber `getFullTime`; jika tidak ditemukan, plugin menunggu sampai tersedia |
| `apply-all-worlds` | boolean | `true` | `true`: semua world yang dimuat; `false`: hanya world sumber |
| `check-interval-ticks` | integer | `20` | >=1; jika <1, warning dan nilai efektif 20; tick bukan jaminan detik jam dinding |
| `stages` | list map | EASY 3, NORMAL 2, HARD 1 | Urutan tahap berulang |
| `stages[].difficulty` | string | `EASY`, `NORMAL`, `HARD` pada tiga entri | Enum `PEACEFUL`, `EASY`, `NORMAL`, `HARD`, case-insensitive melalui uppercase |
| `stages[].days` | integer | `3`, `2`, `1` pada tiga entri | Harus >=1; input diparse sebagai integer |
| `messages.chat.enabled` | boolean | `false` | Mengirim chat ketika tahap berubah |
| `messages.chat.text` | string | `&e[DDM] &fDifficulty changed to &b{difficulty} &ffor &a{days} &fdays! (Stage {stage}/{total_stages})` | Legacy ampersand |
| `messages.title.enabled` | boolean | `false` | Mengirim title saat berubah |
| `messages.title.text` | string | `&b{difficulty}` | Legacy ampersand |
| `messages.subtitle.enabled` | boolean | `false` | Bisa aktif meski title mati |
| `messages.subtitle.text` | string | `&fFor {days} days` | Legacy ampersand |
| `messages.actionbar.enabled` | boolean | `true` | Action bar sekali per perubahan tahap |
| `messages.actionbar.text` | string | `&fDifficulty changed to &b{difficulty} &7\| &fFor &e{days} &fdays` | Legacy ampersand; karakter pipe di dalam nilai, bukan pemisah konfigurasi |
| `messages.sound.enabled` | boolean | `false` | Suara saat perubahan tahap |
| `messages.sound.name` | string | `entity.ender_dragon.growl` | Adventure `Key.key`, misalnya nama bawaan atau namespaced key; kosong melewati suara |
| `messages.sound.volume` | angka | `1.0` | Cast float, tidak ada validasi/clamp plugin |
| `messages.sound.pitch` | angka | `1.0` | Cast float, tidak ada validasi/clamp plugin |

Untuk tabel Markdown ini, nilai `messages.actionbar.text` di atas mengandung pipe; nilai literal yang aman disalin:

```yaml
messages:
  actionbar:
    enabled: true
    text: "&fDifficulty changed to &b{difficulty} &7| &fFor &e{days} &fdays"
```

Gabungkan bagian itu ke map `messages` yang sudah ada, jangan menambahkan map duplikat. Contoh perubahan siklus minimal:

```yaml
stages:
  - difficulty: NORMAL
    days: 2
  - difficulty: HARD
    days: 1
```

Difficulty invalid, `days` bukan integer atau <1 menyebabkan entri dilewati dengan warning. List kosong atau tanpa entri valid diganti satu tahap NORMAL 1 hari. Objek list selain map/ConfigurationSection diabaikan. Bila mengubah urutan/durasi, pertahankan perhatian pada `data.yml`: indeks yang masih dalam rentang tetap menunjuk posisi yang sama walaupun arti tahap berubah, dan progress tidak otomatis direset. Indeks di luar rentang direset ke tahap 0 dan progress 0 pada `applyCurrentDifficulty`.

## Fallback Java dan placeholder

Saat key pesan hilang, `RotationConfig.load` memakai chat/title/subtitle/sound enabled `true`, actionbar enabled `false`; teks chat fallback `&e[DDM] &fDifficulty berubah menjadi &b{difficulty} &fselama &a{days} &fhari berikutnya!`, subtitle `&fSelama {days} hari berikutnya`, actionbar kosong. Nilai title/sound name/volume/pitch sama seperti resource. Resource instalasi baru berbeda; jangan menganggap menghapus key sama dengan mengembalikan resource default.

Semua empat teks mendukung `{difficulty}` (nama enum), `{days}` (durasi penuh tahap), `{stage}` (nomor tahap mulai 1), `{total_stages}`. `formatMessage` melakukan penggantian string lalu `LegacyComponentSerializer.legacyAmpersand` memparse teks; tidak ada MiniMessage atau PlaceholderAPI. String kosong menghasilkan pesan kosong. Sound key dibuat ketika broadcast, bukan divalidasi saat load; key malformed dapat melempar exception di task rotasi.

## Data internal, bukan konfigurasi admin

`data.yml` menyimpan `last-processed-day` (long patokan hari), `stage-index` (integer mulai 0), `day-progress` (integer jumlah hari di tahap). File hilang memakai -1/0/0 dan first-run. Jangan mengedit saat server berjalan; memori akan menimpa hasil edit. Tidak ada nomor versi schema atau command reset/migrasi. Lihat [prosedur backup/restore](OPERATIONS.md) dan [RotationData](../../src/main/java/com/ddm/RotationData.java).
