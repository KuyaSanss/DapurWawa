# DapurWawa API: Perkiraan Harga Resep

Backend untuk halaman **Discover** DapurWawa.
Resep tetap diambil dari **TheMealDB**. API ini hanya menyimpan **perkiraan harga** tiap resep.
Resep yang belum punya harga akan tampil `-` di aplikasi.

Stack: Express 5 + TypeScript + Prisma + SQLite.

## Cara menjalankan

Semua perintah dijalankan dari folder `backend` (di dalam project DapurWawa):

```bash
pnpm install
pnpm prisma:migrate   # membuat database + mengisi data awal (seed)
pnpm dev              # server jalan di http://localhost:3000
```

`.env` cukup disalin dari `.env.example`.
Untuk mengisi ulang data awal, jalankan `pnpm seed`.

Dari emulator Android, alamat server-nya adalah `http://10.0.2.2:3000/`.

## Struktur folder

```
prisma/schema.prisma   model RecipePrice (tabel database)
prisma/seed.ts         data awal: 15 harga resep
src/server.ts          menyalakan server
src/app.ts             middleware (cors, json), route, error handler
src/routes/            URL + method → controller
src/controllers/       validasi input + status code
src/services/          query database lewat Prisma
```

## Endpoint

| Method | URL | Body | Berhasil | Gagal |
|---|---|---|---|---|
| GET | `/prices` | – | 200, semua harga | – |
| GET | `/prices/:mealId` | – | 200, satu harga | 404 belum ada harga |
| POST | `/prices` | `{ "mealId": "53060", "mealName": "Burek", "price": 30000 }` | 201 | 400 input salah, 409 sudah ada |
| PATCH | `/prices/:mealId` | `{ "price": 32000 }` dan/atau `mealName` | 200 | 400, 404 |
| DELETE | `/prices/:mealId` | – | 204 (tanpa body) | 404 |

- `mealId` adalah `idMeal` dari TheMealDB.
- `price` dalam Rupiah, berupa bilangan bulat yang lebih dari 0.
- Format error: `{ "error": "pesan" }`.

## Pindah ke PostgreSQL (kalau diminta)

1. Di `prisma/schema.prisma`, ubah `provider = "sqlite"` menjadi `provider = "postgresql"`.
2. Di `.env`, isi `DATABASE_URL="postgresql://user:password@localhost:5432/dapurwawa"`.
3. Hapus folder `prisma/migrations`, lalu jalankan `pnpm prisma:migrate`.

## Catatan untuk aplikasi Android

- Base URL di aplikasi: `http://10.0.2.2:3000/` (file `data/remote/PriceApiService.kt`).
- Android 17 memblokir koneksi ke jaringan lokal sampai user memberi izin
  ("nearby devices" / `ACCESS_LOCAL_NETWORK`). Aplikasi meminta izin ini saat halaman Discover dibuka.
  Kalau ditolak, harga tampil `-`, tapi Discover tetap jalan.
- Server harus menyala (`pnpm dev`) supaya harga muncul.
