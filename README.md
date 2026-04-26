# test-Unictive

RESTful API sederhana untuk manajemen `User` dan `Hobby` menggunakan Spring Boot 3, Java 17, PostgreSQL, Redis, Flyway, JWT, dan Hibernate Envers.

Project ini memakai arsitektur MVC:

- `controller` untuk HTTP endpoint
- `service` untuk business logic
- `repository` untuk akses database
- `entity` untuk model JPA

## Fitur

- Auth dengan JWT
- RBAC `ADMIN` dan `USER`
- CRUD user
- CRUD hobby per user
- Audit trail `User` dan `Hobby` dengan Hibernate Envers
- Endpoint history perubahan user
- Upload profile picture
- Validasi file `.jpg`, `.jpeg`, `.png`
- Batas file upload maksimal `2MB`
- Image compression sebelum file disimpan
- Storage abstraction lewat `StorageService`
- Redis cache untuk list user
- Redis blacklist untuk JWT saat logout
- Flyway migration eksplisit

## Tech Stack

- Java 17
- Spring Boot 3.5.x
- Spring Web
- Spring Data JPA
- Spring Security
- PostgreSQL
- Redis
- Flyway
- Hibernate Envers
- JJWT
- Thumbnailator
- Lombok

## Struktur Singkat

```text
src/main/java/com/testunictive
|-- audit
|-- config
|-- controller
|-- dto
|-- entity
|-- enums
|-- exception
|-- mapper
|-- repository
|-- security
|-- service
`-- util
```

## Prasyarat

Sebelum menjalankan aplikasi, siapkan:

- Java 17
- Maven Wrapper `mvnw`
- PostgreSQL
- Redis

## Environment Variable

Konfigurasi default ada di [src/main/resources/application.yml](C:\Users\dimas\Documents\Project\test-Unictive\src\main\resources\application.yml).

Environment variable yang bisa dipakai:

| Variable | Default | Keterangan |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/test_unictive` | URL PostgreSQL |
| `DB_USERNAME` | `postgres` | Username database |
| `DB_PASSWORD` | `postgres` | Password database |
| `REDIS_HOST` | `localhost` | Host Redis |
| `REDIS_PORT` | `6379` | Port Redis |
| `JWT_SECRET` | string default panjang | Secret untuk sign JWT |
| `JWT_EXPIRATION` | `3600000` | Expired token dalam milidetik |
| `APP_STORAGE_PATH` | `storage` | Root folder penyimpanan file |

## Seed Default Admin

Saat Flyway berjalan, aplikasi akan membuat akun admin default:

- username: `admin`
- email: `admin@testunictive.local`
- password: `password`
- role: `ADMIN`

Data ini berasal dari migration [V7__seed_default_admin.sql](C:\Users\dimas\Documents\Project\test-Unictive\src\main\resources\db\migration\V7__seed_default_admin.sql).

## Database Migration

Semua schema dikelola oleh Flyway di folder:

[src/main/resources/db/migration](C:\Users\dimas\Documents\Project\test-Unictive\src\main\resources\db\migration)

Project ini tidak menggunakan `ddl-auto=update`.

## Endpoint Utama

### Auth

| Method | Endpoint | Keterangan |
|---|---|---|
| `POST` | `/api/auth/register` | Registrasi user biasa |
| `POST` | `/api/auth/login` | Login dan mendapatkan JWT |
| `POST` | `/api/auth/logout` | Logout dan blacklist token di Redis |

### User

| Method | Endpoint | Keterangan |
|---|---|---|
| `POST` | `/api/users` | Create user, hanya `ADMIN` |
| `GET` | `/api/users` | List user, hanya `ADMIN` |
| `GET` | `/api/users/{id}` | Detail user |
| `PUT` | `/api/users/{id}` | Update user |
| `DELETE` | `/api/users/{id}` | Delete user |
| `GET` | `/api/users/{id}/history` | Riwayat audit user |
| `POST` | `/api/users/{id}/profile-picture` | Upload foto profil |
| `GET` | `/api/users/{id}/profile-picture` | Ambil foto profil |

### Hobby

| Method | Endpoint | Keterangan |
|---|---|---|
| `POST` | `/api/users/{userId}/hobbies` | Tambah hobby |
| `GET` | `/api/users/{userId}/hobbies` | List hobby user |
| `PUT` | `/api/users/{userId}/hobbies/{hobbyId}` | Update hobby |
| `DELETE` | `/api/users/{userId}/hobbies/{hobbyId}` | Hapus hobby |

## Aturan Akses

- `ADMIN` bisa akses semua data
- `USER` hanya bisa akses data miliknya sendiri
- `POST /api/users` dan `GET /api/users` dibatasi untuk `ADMIN`

## Format Request

### Register

`POST /api/auth/register`

```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe"
}
```

### Login

`POST /api/auth/login`

```json
{
  "usernameOrEmail": "admin",
  "password": "password"
}
```

### Create User

Endpoint ini memakai `multipart/form-data`.

- part `request` berisi JSON
- part `profilePicture` opsional

Contoh isi part `request`:

```json
{
  "username": "alice",
  "email": "alice@example.com",
  "password": "password123",
  "fullName": "Alice",
  "role": "USER",
  "hobbies": [
    {
      "name": "Reading",
      "description": "Read books"
    },
    {
      "name": "Gaming",
      "description": "Play games"
    }
  ]
}
```

### Update User

`PUT /api/users/{id}`

```json
{
  "email": "alice.new@example.com",
  "fullName": "Alice New"
}
```

### Create Hobby

`POST /api/users/{userId}/hobbies`

```json
{
  "name": "Running",
  "description": "Morning run"
}
```

## Header Authorization

Untuk endpoint yang membutuhkan login:

```http
Authorization: Bearer <access_token>
```

## Upload Profile Picture

Aturan file:

- hanya `.jpg`, `.jpeg`, `.png`
- maksimal `2MB`
- file akan dikompresi sebelum disimpan

Implementasi storage saat ini menggunakan local storage melalui [LocalStorageService.java](C:\Users\dimas\Documents\Project\test-Unictive\src\main\java\com\testunictive\service\storage\LocalStorageService.java).

## Audit Trail

Entity berikut diaudit dengan Envers:

- `User`
- `Hobby`

Tabel audit dibuat eksplisit melalui Flyway:

- `users_aud`
- `hobbies_aud`
- `revinfo`

Endpoint riwayat:

`GET /api/users/{id}/history`

Response-nya berisi:

- nomor revisi
- waktu revisi
- actor
- jenis operasi
- snapshot sebelum perubahan
- snapshot sesudah perubahan

## Redis

Redis dipakai untuk dua hal:

### 1. Cache list user

Method `GET /api/users` menggunakan cache.

### 2. JWT blacklist

Saat logout, token akan dimasukkan ke Redis dengan TTL mengikuti sisa masa berlaku token.

## Testing

Untuk test lokal project ini sudah disiapkan konfigurasi H2 di:

[src/test/resources/application.yml](C:\Users\dimas\Documents\Project\test-Unictive\src\test\resources\application.yml)

Jalankan test:

```powershell
.\mvnw.cmd test
```

## Known Limitation

Implementasi ini sengaja dibuat ringkas dan simpel. Jadi ada beberapa hal yang masih bisa ditingkatkan:

- belum ada integration test endpoint yang lengkap
- belum ada refresh token
- belum ada pagination untuk list user
- belum ada OpenAPI/Swagger
- belum ada Docker setup

