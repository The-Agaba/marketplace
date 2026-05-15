# Marketplace API Postman Guide

Base URL: `http://localhost:8080`

Useful docs links:

- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 1) Import Into Postman

1. Import [`marketplace.postman_collection.json`](docs/postman/marketplace.postman_collection.json).
2. Import [`marketplace.postman_environment.json`](docs/postman/marketplace.postman_environment.json).
3. Select the `Marketplace Local` environment.
4. Set `accessToken`, `refreshToken`, and `adminToken` after logging in.

## 2) Auth Flow

1. Call `POST /auth/register` to create a user.
2. Call `POST /auth/login` to get `accessToken` and `refreshToken`.
3. Copy `data.accessToken` into `accessToken`.
4. Copy `data.refreshToken` into `refreshToken`.
5. Use `accessToken` as a Bearer token for protected routes.

## 3) Admin Routes

These require a token for a user with `ROLE_ADMIN`:

- `POST /api/phones`
- `PUT /api/phones/{id}`
- `DELETE /api/phones/{id}`
- `POST /api/files/upload`

If you do not already have an admin user, promote one in the database before testing these routes.

## 4) Multipart Notes

For `POST /api/phones` and `PUT /api/phones/{id}`:

- Send `phone` as `form-data` text with JSON content.
- Send `images` as one or more file parts.

For `POST /api/files/upload`:

- Send a single `file` field as `form-data` with an image file.

## 5) Endpoint Summary

| Method | Path | Auth | Body |
| --- | --- | --- | --- |
| POST | `/auth/register` | No | JSON |
| POST | `/auth/login` | No | JSON |
| POST | `/auth/google` | No | JSON |
| POST | `/auth/refresh` | No | JSON |
| POST | `/auth/logout` | Bearer token | None |
| PUT | `/auth/me/credentials` | Bearer token | JSON |
| GET | `/api/phones` | No | Query params |
| GET | `/api/phones/search` | No | Query params |
| GET | `/api/phones/{id}` | No | None |
| POST | `/api/phones` | Admin bearer token | Multipart |
| PUT | `/api/phones/{id}` | Admin bearer token | Multipart |
| DELETE | `/api/phones/{id}` | Admin bearer token | None |
| GET | `/api/reviews/{phoneId}` | Bearer token | None |
| POST | `/api/reviews/{phoneId}` | Bearer token | JSON |
| POST | `/api/files/upload` | Admin bearer token | Multipart |

## 6) Example Bodies

### Register

```json
{
  "name": "Collins User",
  "email": "user@example.com",
  "password": "secret123"
}
```

### Login

```json
{
  "email": "user@example.com",
  "password": "secret123"
}
```

### Google Login

```json
{
  "idToken": "your-google-id-token"
}
```

### Refresh Token

```json
{
  "refreshToken": "{{refreshToken}}"
}
```

### Update Credentials

```json
{
  "currentPassword": "secret123",
  "newEmail": "newuser@example.com",
  "newPassword": "newsecret123"
}
```

### Review

```json
{
  "rating": 5,
  "comment": "Great phone, smooth experience."
}
```

### Phone JSON for Multipart

```json
{
  "brand": "Samsung",
  "model": "Galaxy S23",
  "price": 850,
  "condition": "used",
  "description": "Flagship phone in very good condition.",
  "updateYears": 2,
  "displayDetails": "6.1 inch AMOLED, 8GB RAM",
  "extraDescription": "Includes charger and case.",
  "specification": {
    "ram": "8GB",
    "storage": "256GB",
    "battery": "3900mAh",
    "camera": "50MP"
  },
  "contactInfo": {
    "phoneNumber": "+255700000000",
    "whatsappNumber": "+255700000000"
  }
}
```

## 7) Query Examples

### List Phones

`GET /api/phones?page=0&size=10&sortBy=createdAt&sortDirection=desc`

### Search Phones

`GET /api/phones/search?page=0&size=10&brand=Samsung&minPrice=100&maxPrice=1000&condition=used&sortBy=price&sortDirection=asc`

## 8) Cloudinary Setup

Use either of these in your local `.env` file:

```env
CLOUDINARY_URL=cloudinary://<api_key>:<api_secret>@<cloud_name>
```

or:

```env
CLOUDINARY_CLOUD_NAME=<cloud_name>
CLOUDINARY_API_KEY=<api_key>
CLOUDINARY_API_SECRET=<api_secret>
```

Do not commit real secrets to the repository.
