# Client Portal Frontend API Contract & Integration Guide

This document is the single source of truth for Frontend (FE) client applications (store, merchant, customer, player, mobile apps) communicating with the **Client Portal API** service on port **8022** (`/api/client`).

> [!IMPORTANT]
> **RULE BOOK REQUIREMENT**: Every time a client endpoint, request parameter, or response field is added or modified, this file **MUST** be updated immediately in the same commit/change.

---

### Public legal documents

- `GET /api/client/privacy-policy` and `GET /api/client/terms` return standalone HTML and require no account or token.
- Set `RIVO_PRIVACY_EMAIL` to a monitored mailbox in the client backend deployment before release. Both documents use it for questions and privacy requests. Use the deployed HTTPS privacy URL in Play Console and App Store Connect.
- Match request responses include the organizer’s display name. The organizer’s email address is private account information and is omitted.

## 1. General Architecture & Envelopes

### Base URLs & Service Discovery
- **Client Portal API Base URL**: `http://localhost:8022/api/client`
- **Interactive Swagger Documentation**: [`http://localhost:8022/swagger-ui.html`](http://localhost:8022/swagger-ui.html)
- **OpenAPI Schema (JSON)**: [`http://localhost:8022/v3/api-docs`](http://localhost:8022/v3/api-docs)
- **Frontend Vite Dev Proxy**: `http://localhost:5173` (proxies `/api/client` → `http://localhost:8022`)

### Global Response Envelope (`ResponseTemplate<T>`)
Every JSON response from the Client Portal backend is wrapped in the standard `ResponseTemplate<T>` matching `bazar-backend`:

```json
{
  "code": "0",
  "message": "Success",
  "data": { ... },
  "time": "2026-10-30T18:00:00.123456"
}
```

- `code`: Status code string (`"0"` indicates success, HTTP error codes e.g. `"400"`, `"401"`, `"403"`, `"404"`, `"500"` for failures).
- `message`: User-friendly status message.
- `data`: Payload containing the requested entity, paginated list, or scalar value.
- `time`: Server ISO-8601 timestamp string.

### Global Error Format

JSON request and response fields use camelCase. Unknown request fields, including snake_case names, return HTTP 400. For example, use `requestType` and `playersNeeded`.

```json
{
  "code": "400",
  "message": "Invalid JSON body. Use the documented camelCase field names.",
  "time": "2026-11-27T09:00:00"
}
```

When an exception occurs (e.g. 400, 401, 403, 404, 500), the response body is formatted consistently:

```json
{
  "code": "400",
  "message": "Validation or business error message",
  "data": null,
  "time": "2026-10-30T18:00:00.123456"
}
```

An unexpected server error returns HTTP 500 with this envelope. The `X-Request-ID` response header identifies the request in the server logs.

```json
{
  "code": "500",
  "message": "Internal Server Error",
  "data": null,
  "time": "2026-10-30T18:00:00.123456"
}
```

### Standard Pagination Envelope (`Page<T>`)
Endpoints ending in `/search` return `Page<T>` inside the envelope `data` property:

```json
{
  "code": "0",
  "message": "Success",
  "data": {
    "totalRecords": 45,
    "limit": 10,
    "currentPage": 1,
    "data": [
      { /* Item 1 */ },
      { /* Item 2 */ }
    ]
  },
  "time": "2026-10-30T18:00:00.123456"
}
```

### Standard Filter Body (`AbstractFilter`)

Paginated search requests use `AbstractFilter`. The optional integer fields `pageNumber` and `pageSize` default to 1 and 10.

```json
{
  "pageNumber": 1,
  "pageSize": 10,
  "searchParameter": "keyword to search",
  "sortField": "createdOn",
  "sortOrder": "DESC",
  "active": true
}
```

### Authentication & Security Standards
- **Authentication Channels**:
  - **HttpOnly Cookies**: `access_token` and `refresh_token`. Automatically included by browser requests.
  - **Bearer Header**: `Authorization: Bearer <token>` for non-browser / mobile clients.
- **CORS & Credentials**:
  - Frontend fetch / axios requests **MUST** include credentials (`credentials: 'include'` in `fetch` or `withCredentials: true` in `axios`).
  - Allowed origins in development: `http://localhost:3000`, `http://localhost:5173`, `http://localhost:8000`, `http://localhost:8021`, `http://localhost:8022`.

---

## 2. Health & Diagnostics

### 2.1 Health Check (`GET /health`)
- **Authority / Permission**: None (🟢 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/health`
- **Port**: 8022
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "status": "healthy",
      "environment": "development",
      "database": "connected"
    },
    "time": "2026-10-30T18:00:00.123456"
  }
  ```

### 2.2 Client Ping (`GET /api/client/ping`)
- **Authority / Permission**: None (🟢 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/ping`
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": "pong",
    "time": "2026-10-30T18:00:00.123456"
  }
  ```

---

## 3. Client Authentication & Session Management (`/api/client/auth`)

### 3.1 Client Login (`POST /api/client/auth/login`)
- **Authority / Permission**: None (🟢 **PUBLIC**)
- **Method**: `POST`
- **Path**: `/api/client/auth/login`
- **Request Body (`LoginRequest`)**:
  ```json
  {
    "email": "customer@example.com",
    "password": "CustomerPassword123!"
  }
  ```
- **Cookies Set**:
  - `access_token`: HttpOnly; Path=/; Max-Age=86400 (24 hours); SameSite=Lax
  - `refresh_token`: HttpOnly; Path=/; Max-Age=604800 (7 days); SameSite=Lax
- **Errors**:
  - `401 Unauthorized`: Invalid email or password (`{"code": "401", "message": "Invalid email or password"}`), inactive account (`{"code": "401", "message": "User account is inactive"}`), or unverified account (`{"code": "401", "message": "Account is not verified. Please verify your OTP."}`).
  - `429 Too Many Requests`: Exceeded 5 failed attempts within 1 minute.
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "name": "Jane Doe",
      "email": "customer@example.com",
      "phone": "+1234567890",
      "role": "CLIENT",
      "roles": [
        {
          "id": "c1234567-89ab-cdef-0123-456789abcdef",
          "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
          "role": "CLIENT",
          "createdOn": "2026-10-26T14:50:00Z",
          "modifiedOn": "2026-10-26T14:50:00Z",
          "active": true,
          "deleted": false
        }
      ],
      "verified": true,
      "accessToken": "<jwt-token>",
      "refreshToken": "<jwt-token>",
      "tokenType": "Bearer",
      "createdOn": "2026-10-26T14:50:00Z",
      "modifiedOn": "2026-10-26T14:50:00Z",
      "active": true,
      "deleted": false
    },
    "time": "2026-10-30T18:00:00.123456"
  }
  ```

### 3.2 Client Registration (`POST /api/client/auth/register`)
- **Authority / Permission**: None (🟢 **PUBLIC**)
- **Method**: `POST`
- **Path**: `/api/client/auth/register`
- **Request Body (`RegisterRequest`)**:
  ```json
  {
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "password": "SecurePassword123!",
    "phone": "+1234567890"
  }
  ```
- **Verification Workflow**:
  - Automatically creates client account with `verified: false`.
  - Generates a 6-digit numeric OTP and dispatches it to the client's email. In development, the server logs the OTP if no SMTP host is configured.
  - If dispatch fails, the server rolls back the account and OTP so registration can be retried.
  - No auth cookies are set at this stage. Account must be confirmed via `POST /api/client/auth/verify-otp`.
- **Dispatch failure**: `400 Bad Request` (`{"code": "400", "message": "Unable to send verification email. Please try again."}`).
- **Response**: `200 OK` (`UserResponse` without tokens, `verified: false`).
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "name": "Jane Doe",
      "email": "jane.doe@example.com",
      "phone": "+1234567890",
      "role": "CLIENT",
      "roles": [
        {
          "id": "c1234567-89ab-cdef-0123-456789abcdef",
          "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
          "role": "CLIENT",
          "createdOn": "2026-10-31T08:00:00Z",
          "modifiedOn": "2026-10-31T08:00:00Z",
          "active": true,
          "deleted": false
        }
      ],
      "verified": false,
      "createdOn": "2026-10-31T08:00:00Z",
      "modifiedOn": "2026-10-31T08:00:00Z",
      "active": true,
      "deleted": false
    },
    "time": "2026-10-31T08:00:00.123456"
  }
  ```

### 3.3 Client Verify OTP (`POST /api/client/auth/verify-otp`)
- **Authority / Permission**: None (🟢 **PUBLIC**)
- **Method**: `POST`
- **Path**: `/api/client/auth/verify-otp`
- **Request Body (`VerifyOtpRequest`)**:
  ```json
  {
    "email": "jane.doe@example.com",
    "otp": "481923"
  }
  ```
- **Validation & Business Rules**:
  - `email` must be a valid email format.
  - `otp` must be a 6-digit number string (`^[0-9]{6}$`).
  - Maximum 5 attempts allowed before OTP is invalidated.
  - Validates OTP within its 5-minute validity window.
  - On success, marks user `verified: true` and issues JWT access and refresh cookies.
- **Cookies Set**:
  - `access_token`: HttpOnly; Path=/; Max-Age=86400 (24 hours); SameSite=Lax
  - `refresh_token`: HttpOnly; Path=/; Max-Age=604800 (7 days); SameSite=Lax
- **Errors**:
  - `400 Bad Request`: Invalid OTP (`{"code": "400", "message": "Invalid OTP. 4 attempt(s) remaining."}`), expired OTP (`{"code": "400", "message": "OTP has expired. Please request a new OTP."}`), maximum attempts exceeded (`{"code": "400", "message": "Maximum verification attempts exceeded. Please request a new OTP."}`), or already verified (`{"code": "400", "message": "Account is already verified"}`).
  - `404 Not Found`: User not found with email.
- **Response**: `200 OK` (`UserResponse` with tokens, `verified: true`).
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "name": "Jane Doe",
      "email": "jane.doe@example.com",
      "phone": "+1234567890",
      "role": "CLIENT",
      "roles": [
        {
          "id": "c1234567-89ab-cdef-0123-456789abcdef",
          "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
          "role": "CLIENT",
          "createdOn": "2026-10-31T08:00:00Z",
          "modifiedOn": "2026-10-31T08:00:00Z",
          "active": true,
          "deleted": false
        }
      ],
      "verified": true,
      "accessToken": "<jwt-token>",
      "refreshToken": "<jwt-token>",
      "tokenType": "Bearer",
      "createdOn": "2026-10-31T08:00:00Z",
      "modifiedOn": "2026-10-31T08:00:00Z",
      "active": true,
      "deleted": false
    },
    "time": "2026-10-31T08:00:00.123456"
  }
  ```

### 3.4 Client Resend OTP (`POST /api/client/auth/resend-otp`)
- **Authority / Permission**: None (🟢 **PUBLIC**)
- **Method**: `POST`
- **Path**: `/api/client/auth/resend-otp`
- **Request Body (`ResendOtpRequest`)**:
  ```json
  {
    "email": "jane.doe@example.com"
  }
  ```
- **Cooldown & Throttling**:
  - Enforces a 60-second cooldown period between resend attempts.
  - Replaces any previous unconsumed OTPs after dispatch succeeds. If dispatch fails, the previous OTP and cooldown are preserved.
- **Errors**:
  - `400 Bad Request`: Cooldown still active (`{"code": "400", "message": "Please wait 45 seconds before requesting a new OTP."}`) or account already verified (`{"code": "400", "message": "Account is already verified"}`).
  - `400 Bad Request`: Email dispatch failed (`{"code": "400", "message": "Unable to send verification email. Please try again."}`).
  - `404 Not Found`: User not found with email.
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "message": "OTP resent successfully"
    },
    "time": "2026-10-31T08:00:00.123456"
  }
  ```

### 3.5 Client Token Refresh (`POST /api/client/auth/refresh`)
- **Authority / Permission**: Authenticated via `refresh_token` cookie or request body
- **Method**: `POST`
- **Path**: `/api/client/auth/refresh`
- **Request Body (Optional if cookie present)**:
  ```json
  {
    "refreshToken": "<jwt-refresh-token>"
  }
  ```
- **Cookies Updated**: `access_token`, `refresh_token`
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "accessToken": "<new-jwt-access-token>",
      "refreshToken": "<new-jwt-refresh-token>",
      "tokenType": "Bearer"
    },
    "time": "2026-10-30T18:00:00.123456"
  }
  ```

### 3.6 Client Logout (`POST /api/client/auth/logout`)
- **Authority / Permission**: None (🟢 **PUBLIC**)
- **Method**: `POST`
- **Path**: `/api/client/auth/logout`
- **Cookies Cleared**: `access_token`, `refresh_token`
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": null,
    "time": "2026-10-30T18:00:00.123456"
  }
  ```

### 3.7 Client Current User Profile (`GET /api/client/auth/me`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `GET`
- **Path**: `/api/client/auth/me`
- **Response**: `200 OK` (`UserResponse`). Client profile and authentication responses include the optional string `avatarId` when an illustrated avatar has been selected. Omitted `avatarId` means the app should display initials.

---

### 3.8 Password Reset and Change

All three routes use POST and the standard success envelope `{"code":"0","message":"Success","data":null,"time":"2026-12-10T10:00:00"}`.

| Path | Access | Example request |
| --- | --- | --- |
| `/api/client/auth/password/reset-code` | Public | `{"email":"player@example.com"}` |
| `/api/client/auth/password/reset` | Public | `{"email":"player@example.com","code":"481923","newPassword":"NewSecurePassword123!"}` |
| `/api/client/auth/password/change` | Authenticated | `{"currentPassword":"OldSecurePassword123!","newPassword":"NewSecurePassword123!"}` |

- Code requests return the same success message regardless of whether the account exists. The six-digit code is delivered by email to active, verified accounts. It expires in five minutes, allows five tries, and has a one-minute resend cooldown. Email delivery requires SMTP configuration.
- New passwords require at least eight characters, uppercase and lowercase letters, a digit and a special character, with no spaces and a maximum of 72 UTF-8 bytes.
- An invalid or expired code, incorrect current password, or invalid new password returns HTTP 400. Unauthenticated change requests return HTTP 401. Throttled calls return HTTP 429.
- A successful reset or change revokes existing client sessions and outstanding reset codes. Sign in again using the new password.

---

## 4. User Self-Management (`/api/client/users`)

### 4.1 User Registration Endpoint (`POST /api/client/users/register`)
- **Authority / Permission**: None (🟢 **PUBLIC**)
- **Method**: `POST`
- **Path**: `/api/client/users/register`
- **Request Body (`UserRegisterDto`)**:
  ```json
  {
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "password": "SecurePassword123!",
    "phone": "+1234567890"
  }
  ```
- **Response**: `200 OK` (`UserResponse`)

### 4.2 Client Read Current Profile (`GET /api/client/users/me`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `GET`
- **Path**: `/api/client/users/me`
- **Response**: `200 OK` (`UserResponse`)

### 4.3 Client Read User by ID (`GET /api/client/users/{userId}`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `GET`
- **Path**: `/api/client/users/{userId}`
- **Path Parameters**: `userId` (UUID string)
- **Authorization & Usecase Validation**: Client users can **only read their own data**. Attempting to read another user returns `403 Forbidden` (`"Access denied: You can only access your own profile"`).
- **Response**: `200 OK` (`UserResponse`)

### 4.4 Client Update User by ID (`PUT /api/client/users/{userId}`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `PUT`
- **Path**: `/api/client/users/{userId}`
- **Path Parameters**: `userId` (UUID string)
- **Request Body (`UserUpdateDto`)**:
  ```json
  {
    "name": "Jane Doe Updated",
    "email": "jane.doe@example.com",
    "phone": "+1987654321",
    "avatarId": "basketball"
  }
  ```
- **Avatar choice** — `avatarId` is optional. Supported values are `football`, `basketball`, `badminton`, `running`, `volleyball`, `cricket`, `tennis`, `cycling`, and `gaming`. Use `initials` to clear the selection. Omitting the field or sending null preserves the existing choice. An unsupported value returns HTTP 400.
- **Profile-only update** — Existing role assignments, account status, and verification status are preserved. Account email changes require a separate verification flow. Password updates use the password change endpoint.
- **Authorization & Usecase Validation**: Client users can **only update their own data**. Attempting to update another user returns `403 Forbidden` (`"Access denied: You can only update your own profile"`).
- **Response**: `200 OK` (`UserResponse`)

---

Example response after an avatar is selected. Remaining profile fields are omitted here for brevity.

```json
{
  "code": "0",
  "message": "Success",
  "data": {
    "name": "Jane Doe Updated",
    "avatarId": "basketball"
  },
  "time": "2026-12-08T09:06:00"
}
```

### 4.5 Account Deletion

- **In app** — `POST /api/client/users/me/delete-account`, authenticated. Send `{"currentPassword":"CurrentPassword123!","confirmed":true}`. The server rechecks the current password and deletes the signed-in account and associated data. HTTP 200 returns `{"code":"0","message":"Success","data":null,"time":"2026-12-11T10:00:00"}`. Clear local credentials and return to sign-in on success. An incorrect password or missing confirmation returns HTTP 400.
- **Outside the app** — `GET /api/client/account-deletion` serves the public Rivo deletion form. The form submits `POST /api/client/account-deletion` with URL-encoded email, current password and confirmation. It can be used without installing Rivo. Use its deployed HTTPS URL in Google Play Console.
- Deletion is permanent. Existing sessions can no longer be used. Deletion purges the profile, account verification codes, match posts and responses, related notifications and account audit records. Confirmed posts owned by another player are cancelled if their selected opponent deletes their account.

### 4.6 WhatsApp Sharing Preference

- **Authority** — `AUTHENTICATED`. Each player can read or update their own choice.
- **Read** — `GET /api/client/users/me/whatsapp-sharing`. No request body.
- **Update** — `PUT /api/client/users/me/whatsapp-sharing`. Send `enabled` as a required boolean. When enabling, send `phone` as the exact string from the player's current profile that they agreed to share. To withdraw consent, send `{"enabled": false}`.
- **Enable request example**:

  ```json
  {"enabled": true, "phone": "+9779800000000"}
  ```

- **Read and update response** — HTTP 200 with the current preference:

  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {"enabled": true},
    "time": "2026-11-27T09:06:00"
  }
  ```

- Sharing starts off for existing and new accounts. Changing or clearing the profile phone number turns it off.
- Enable the preference only after the player explicitly agrees to share the displayed number with confirmed opponents who have also opted in. This endpoint stores permission only. Phone ownership verification and contact delivery are outside this endpoint.
- HTTP 400 indicates an invalid request or that the supplied number no longer matches the profile. HTTP 404 indicates an unavailable profile.

---

## 5. Match Requests (`/api/client/match-requests`)

Used by customers/players to find opponents or teammates for sports and gaming sessions.

> [!IMPORTANT]
> **DATABASE MASTER DATA VALIDATION RULE**:
> All `category` and `game` values provided when creating or updating a match request **MUST exist in the database's master data** (`system.master_data` and `system.master_data_items`) created by system users:
> 1. **`category` validation**: Must match an active category in master data (e.g. `SPORTS`, `E_SPORTS`, or any custom category added by system admins). Matches by code, title, or UUID.
> 2. **`game` validation**: Must match an active game/activity defined under that specific category in master data (e.g. `Futsal` under `SPORTS`; `Valorant` under `E_SPORTS`). Cross-category submissions (e.g. `category: "SPORTS"` with `game: "Valorant"`) will fail with an HTTP 400 error.
> 3. Frontend applications should always populate Category and Game selectors dynamically from the Master Data / Categories APIs (`GET /api/client/categories/tree` or `GET /api/client/categories/{code}/items`).

### 5.1 Create Match Request (`POST /api/client/match-requests`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `POST`
- **Path**: `/api/client/match-requests`
- **Description**: Creates a new match request looking for opponents or teammates. Only logged-in users can create requests. `requestedBy` is automatically set to the authenticated user's ID. When looking for teammates (`requestType` = `TEAMMATE`), you can specify the number of players needed via `playersNeeded` (defaults to 1). For opponent challenges (`requestType` = `OPPONENT`), `playersNeeded` is automatically set to null.
- **Request Body (`MatchRequestCreateDto`)**:
  ```json
  {
    "category": "SPORTS",
    "game": "Futsal",
    "requestType": "TEAMMATE",
    "message": "Looking for 2 players to join our futsal team tonight!",
    "time": "2026-11-08T19:00:00",
    "durationMinutes": 60,
    "location": "Dillibazar Futsal Arena, Kathmandu",
    "playersNeeded": 2,
    "urgent": true
  }
  ```
- **Fields & Validations (`MatchRequestCreateDto`)**:
  - `category`: string, **required**, `@Size(max = 100)`. Must exist in DB master data under `CATEGORY` (e.g. `"SPORTS"`, `"E_SPORTS"`).
  - `game`: string, **required**, `@NotBlank`, `@Size(max = 100)`. Must be a valid active game/activity in DB master data under the selected `category`.
  - `requestType`: string, **required**, `@NotNull`, `@Pattern("OPPONENT|TEAMMATE")`
  - `message`: string, optional, `@Size(max = 2000)`
  - `time`: string (ISO 8601 local date-time). Required for `OPPONENT` and must be at least six hours ahead of the server's current local time. Optional for `TEAMMATE`.
  - `durationMinutes`: optional integer from 1 to 1440. Requires a start time. The estimated end is the start time plus this duration.
  - `location`: string, optional, `@Size(max = 255)`
  - `playersNeeded`: integer, optional (`@Min(1)`, `@Max(100)`). Number of players wanted when `requestType` is `TEAMMATE` (defaults to 1 if omitted). Ignored/null for `OPPONENT` requests. Also accepts `playersCount` and `numberOfPlayers`.
  - `urgent`: boolean, optional (defaults to `false`)
- **Validation Errors (`HTTP 400 Bad Request`)**:
  - If an `OPPONENT` challenge is missing `time` or has less than six hours of lead time:
    ```json
    {
      "code": "400",
      "message": "Opponent challenges must be scheduled at least 6 hours in advance",
      "data": null,
      "time": "2026-11-24T10:30:00.123456"
    }
    ```
  - If `category` is invalid or not in master data:
    ```json
    {
      "code": "400",
      "message": "Invalid category: '5v5 Casual'. Category must be an active category defined in master data.",
      "data": null,
      "time": "2026-11-08T10:30:00.123456"
    }
    ```
  - If `game` does not exist under the specified `category` in master data:
    ```json
    {
      "code": "400",
      "message": "Invalid game: 'Valorant'. Game must be a valid active game/activity under category 'SPORTS' from master data.",
      "data": null,
      "time": "2026-11-08T10:30:00.123456"
    }
    ```
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "e8334460-aefb-4171-872f-5ea3b1187c32",
      "requestedBy": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "requestType": "TEAMMATE",
      "status": "OPEN",
      "category": "SPORTS",
      "game": "Futsal",
      "message": "Looking for 2 players to join our futsal team tonight!",
      "time": "2026-11-08T19:00:00",
      "durationMinutes": 60,
      "location": "Dillibazar Futsal Arena, Kathmandu",
      "playersNeeded": 2,
      "urgent": true,
      "createdOn": "2026-11-08T10:30:00",
      "modifiedOn": "2026-11-08T10:30:00",
      "createdBy": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "modifiedBy": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "active": true,
      "deleted": false
    },
    "time": "2026-11-08T10:30:00.123456"
  }
  ```

### 5.2 Get Match Request by ID (`GET /api/client/match-requests/{id}`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `GET`
- **Path**: `/api/client/match-requests/{id}`
- **Path Parameters**: `id` (UUID string)
- **Authorization & Visibility Rule**: Users only get to see match requests that are in the future (`time` is in the future or not specified). Only the user who posted/created the request can view their own past match requests. If a user attempts to retrieve another user's past match request, the API responds with `403 Forbidden` (`"Access denied: You cannot view past match requests posted by other users"`). System administrators can view any match request.
- **Response**: `200 OK` (`MatchRequestResponseDto`). Match responses, including search results, include `durationMinutes` only when it is set.

### 5.3 Update Match Request by ID (`PUT /api/client/match-requests/{id}`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `PUT`
- **Path**: `/api/client/match-requests/{id}`
- **Path Parameters**: `id` (UUID string)
- **Authorization & Usecase Validation**:
  - Only the user who **created** the request can update it. Any other user attempting to update it receives `403 Forbidden` (`"Access denied: You can only update match requests you have created"`).
  - If `category` or `game` are updated, they are re-validated against active database master data (same rules as creation). Submitting an unknown category or cross-category game returns `400 Bad Request`.
- **Request Body (`MatchRequestUpdateDto`)**:
  ```json
  {
    "category": "SPORTS",
    "game": "Futsal",
    "requestType": "TEAMMATE",
    "status": "OPEN",
    "message": "Updated match notes: need 2 more players now",
    "time": "2026-11-08T20:00:00",
    "durationMinutes": 90,
    "location": "Dillibazar Futsal Arena, Kathmandu",
    "playersNeeded": 2,
    "urgent": false
  }
  ```
- **Fields & Validations (`MatchRequestUpdateDto`)**:
  - `category`: string, optional, `@Size(max = 100)`. If provided, must match an active category in master data.
  - `game`: string, optional, `@Size(max = 100)`. If provided, must match an active game/activity under the resolved category in master data.
  - `requestType`: string, optional, `@Pattern("OPPONENT|TEAMMATE")`
  - `status`: string, optional, `@Pattern("OPEN|MATCHED|FILLED|CANCELLED|COMPLETED")`
  - `message`: string, optional, `@Size(max = 2000)`
  - `time`: string (ISO 8601 local date-time), optional. When rescheduling an `OPPONENT` challenge or switching a request to `OPPONENT`, the resulting time must be at least six hours ahead of the server's current local time. The API returns the same HTTP 400 error as creation if that requirement fails.
  - `durationMinutes`: optional integer from 1 to 1440 with an existing or supplied start time. Send 0 to clear it. Omitting it or sending null preserves the current duration, including when the start moves.
  - `location`: string, optional, `@Size(max = 255)`
  - `playersNeeded`: integer, optional (`@Min(1)`, `@Max(100)`). Number of players needed for teammate requests.
  - `urgent`: boolean, optional
- **Opponent status validation** — Accepting a challenge response is how an opponent request moves to `MATCHED`. A confirmed opponent request cannot be reopened or change type. This update returns HTTP 400 for those invalid transitions.
- **Response**: `200 OK` (`MatchRequestResponseDto`)

### 5.4 Delete Match Request by ID (`DELETE /api/client/match-requests/{id}`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `DELETE`
- **Path**: `/api/client/match-requests/{id}`
- **Path Parameters**: `id` (UUID string)
- **Authorization & Usecase Validation**: Only the user who **created** the request can delete it. Any other user attempting to delete it receives `403 Forbidden` (`"Access denied: You can only delete match requests you have created"`).
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": null,
    "time": "2026-10-30T14:45:00.123456"
  }
  ```

### 5.5 Search Match Requests (`POST /api/client/match-requests/search`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `POST`
- **Path**: `/api/client/match-requests/search`
- **Visibility & Access Rules**:
  - **Future vs. Past Requests**: Users only get to see match requests that are in the future (`time` is in the future or not specified).
  - **Own Past Requests**: Only the user who posted a match request can see their own past requests. Other users' past requests are automatically filtered out.
  - **System Administrators**: Administrative accounts can view all match requests without time restriction.
- **Request Body (`MatchRequestFilter`)**:
  ```json
  {
    "pageNumber": 1,
    "pageSize": 10,
    "sortField": "createdOn",
    "sortOrder": "DESC",
    "game": "Futsal",
    "requestType": "TEAMMATE",
    "status": "OPEN",
    "location": "Kathmandu",
    "playersNeeded": 3,
    "urgent": true,
    "requestedBy": "optional-user-id",
    "upcomingOnly": false,
    "pastOnly": false
  }
  ```
- **Fields & Validations (`MatchRequestFilter`)**:
  - `pageNumber`: integer, page number (1-indexed, default 1)
  - `pageSize`: integer, page size (default 10)
  - `sortField`: string, sort column (`createdOn`, `time`, `game`, `category`, `location`, `playersNeeded`, `status`, `requestType`, `urgent`)
  - `sortOrder`: string (`ASC` or `DESC`)
  - `game`: string, optional partial match
  - `requestType`: string, optional (`OPPONENT` or `TEAMMATE`)
  - `status`: string, optional (`OPEN`, `MATCHED`, `FILLED`, `CANCELLED`, `COMPLETED`)
  - `location`: string, optional partial match
  - `playersNeeded`: integer, optional filter for required player count
  - `urgent`: boolean, optional
  - `requestedBy`: string (UUID), optional user filter
  - `timeFrom`: string (ISO-8601 date-time), optional filter for match time >= timeFrom
  - `timeTo`: string (ISO-8601 date-time), optional filter for match time <= timeTo
  - `upcomingOnly`: boolean, optional. When `true`, filters only future/upcoming match requests.
  - `pastOnly`: boolean, optional. When `true`, filters only past match requests (returns only the authenticated user's own past requests).
- **Response**: `200 OK` (`Page<MatchRequestResponseDto>`)
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "totalRecords": 1,
      "limit": 10,
      "currentPage": 1,
      "data": [
        {
          "id": "e8334460-aefb-4171-872f-5ea3b1187c32",
          "requestedBy": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
          "requestType": "TEAMMATE",
          "status": "OPEN",
          "game": "Futsal",
          "category": "5v5 Casual",
          "message": "Looking for 3 players to join our futsal team tonight!",
          "time": "2026-10-30T19:00:00",
          "location": "Dillibazar Futsal Arena, Kathmandu",
          "playersNeeded": 3,
          "urgent": true,
          "createdOn": "2026-10-30T14:40:00",
          "modifiedOn": "2026-10-30T14:40:00",
          "active": true,
          "deleted": false
        }
      ]
    },
    "time": "2026-10-30T14:45:00.123456"
  }
  ```

---

### 5.6 Respond to an Opponent Request

- **Authority / Permission** — **AUTHENTICATED**. A client user other than the original poster.
- **Method and path** — `POST /api/client/match-requests/{requestId}/responses`.
- **Request** — `requestId` is a UUID path parameter. No body. The server uses the signed-in user as the responder.
- **Behavior** — An open, active `OPPONENT` request accepts responses before its scheduled start. A new response creates one unread in-app notification for the request owner. Repeating a successful response returns the existing record and preserves the existing notification history. Each responder has at most one response per request.
- **Response** — HTTP 200.

  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "10000000-0000-4000-8000-000000000001",
      "matchRequestId": "10000000-0000-4000-8000-000000000002",
      "responderId": "10000000-0000-4000-8000-000000000003",
      "responderName": "Aarav",
      "createdOn": "2026-11-27T09:00:00"
    },
    "time": "2026-11-27T09:00:00"
  }
  ```

- **Errors** — HTTP 400 for an invalid UUID, a request type other than `OPPONENT`, or a closed or expired request. HTTP 403 when attempting to respond to your own request. HTTP 404 when the request is missing or deleted.

### 5.7 List Challenge Responses

- **Authority / Permission** — **AUTHENTICATED**. Only the original poster.
- **Method and path** — `POST /api/client/match-requests/{requestId}/responses/search`.
- **Request** — `requestId` is a UUID path parameter. The body accepts integer `pageNumber` (default 1) and `pageSize` (default 10). Results are sorted newest first.

  ```json
  {"pageNumber": 1, "pageSize": 10}
  ```

- **Response** — HTTP 200. Each item has the same fields as the response from section 5.6.

  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "totalRecords": 1,
      "limit": 10,
      "currentPage": 1,
      "data": [
        {
          "id": "10000000-0000-4000-8000-000000000001",
          "matchRequestId": "10000000-0000-4000-8000-000000000002",
          "responderId": "10000000-0000-4000-8000-000000000003",
          "responderName": "Aarav",
          "createdOn": "2026-11-27T09:00:00"
        }
      ]
    },
    "time": "2026-11-27T09:05:00"
  }
  ```

- **Errors** — HTTP 400 for an invalid JSON body, an invalid UUID, or a request type other than `OPPONENT`. HTTP 403 for anyone other than the poster. HTTP 404 when the request is missing or deleted.

### 5.8 Accept a Challenge Response

- **Authority / Permission** — **AUTHENTICATED**. Only the original poster.
- **Method and path** — `POST /api/client/match-requests/{requestId}/responses/{responseId}/accept`.
- **Request** — `requestId` and `responseId` are UUID path parameters. No body.
- **Behavior** — The server marks the open opponent request `MATCHED` and creates a confirmed match with the poster and selected responder in one transaction. Other responses stay in the history. Retrying acceptance of the same response returns the same confirmed match.
- **Response** — HTTP 200.

  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "10000000-0000-4000-8000-000000000004",
      "matchRequestId": "10000000-0000-4000-8000-000000000002",
      "acceptedResponseId": "10000000-0000-4000-8000-000000000001",
      "requesterId": "10000000-0000-4000-8000-000000000005",
      "opponentId": "10000000-0000-4000-8000-000000000003",
      "createdOn": "2026-11-27T09:06:00"
    },
    "time": "2026-11-27T09:06:00"
  }
  ```

- **Errors** — HTTP 400 for an invalid UUID, a request type other than `OPPONENT`, a closed or expired request, or a different response already accepted. HTTP 403 for anyone other than the poster. HTTP 404 when the request or specified response is missing, deleted, or the response belongs to a different request.

### 5.9 Get the Confirmed Match

- **Authority / Permission** — **AUTHENTICATED**. Either confirmed participant.
- **Method and path** — `GET /api/client/match-requests/{requestId}/match`.
- **Request** — `requestId` is a UUID path parameter. No body.
- **Response** — HTTP 200 with the same confirmed match envelope and fields as the example in section 5.8.
- **Errors** — HTTP 400 for an invalid UUID, HTTP 403 for anyone outside the match, or HTTP 404 if no confirmed match exists.

### 5.10 Open a Confirmed Opponent Chat on WhatsApp

- **Authority** — `AUTHENTICATED`. Only the creator of the confirmed opponent match can use these endpoints.
- **Availability** — `GET /api/client/match-requests/{requestId}/match/whatsapp`. No request body. HTTP 200 with `data.available` as a boolean, with no contact information in this response.
- **Open draft** — `POST /api/client/match-requests/{requestId}/match/whatsapp`. No request body. Checks both players' current sharing consent again and uses only the selected opponent recorded on the confirmed match. The recipient's profile number must include a country code in international format.
- **Response example** — HTTP 200:

  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "available": true,
      "url": "https://wa.me/9779800000000?text=Hi%21%20I%20accepted%20your%20request%20to%20play%20on%20Rivo.%20Our%20match%20is%20confirmed.%20See%20you%20there%21"
    },
    "time": "2026-11-27T09:06:00"
  }
  ```

- When unavailable, the POST returns `{"available": false, "url": null}` in `data`. Both responses use `Cache-Control: no-store`. The URL contains the opponent's phone number. Open it only on the creator's explicit action and keep it out of logs, analytics, and persistent storage.
- WhatsApp opens with a draft. The creator sends it in WhatsApp.
- HTTP 400 indicates an invalid UUID, HTTP 403 means the authenticated user is outside the permitted creator role for that match, and HTTP 404 means there is no confirmed match.

## 6. Categories (`/api/client/categories`)

Provides predefined sports, gaming, and activity categories for categorizing match requests and events, linking directly to master data items (games/activities).

### 6.1 List All Categories (`GET /api/client/categories`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/categories`
- **Query Parameters**:
  - `includeItems` (boolean, optional, default: `false`): If `true`, returns all items (games/activities) nested inside each category.
- **Description**: Returns available categories. The built-in categories are `E_SPORTS` and `SPORTS`.
- Existing Travel match records retain their category. Travel is unavailable for new matches.
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": [
      {
        "code": "E_SPORTS",
        "name": "E-Sports",
        "slug": "e-sports",
        "description": "Electronic sports and competitive video gaming",
        "masterDataCode": "ESPORTS_GAMES"
      },
      {
        "code": "SPORTS",
        "name": "Sports",
        "slug": "sports",
        "description": "Physical outdoor and indoor sports",
        "masterDataCode": "SPORTS_GAMES"
      }
    ],
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

### 6.2 Get Category Tree with Items (`GET /api/client/categories/tree` or `?includeItems=true`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/categories/tree`
- **Description**: Returns full category tree with all games/activities nested under each category in a single request.
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": [
      {
        "code": "E_SPORTS",
        "name": "E-Sports",
        "slug": "e-sports",
        "description": "Electronic sports and competitive video gaming",
        "masterDataCode": "ESPORTS_GAMES",
        "items": [
          {
            "id": "c3000000-0000-0000-0000-000000000002",
            "masterDataId": "b1000000-0000-0000-0000-000000000003",
            "title": "Counter-Strike 2",
            "code": "CS2",
            "description": "Competitive FPS shooter",
            "active": true
          },
          {
            "id": "c3000000-0000-0000-0000-000000000003",
            "masterDataId": "b1000000-0000-0000-0000-000000000003",
            "title": "Dota 2",
            "code": "DOTA2",
            "description": "MOBA team strategy game",
            "active": true
          },
          {
            "id": "c3000000-0000-0000-0000-000000000005",
            "masterDataId": "b1000000-0000-0000-0000-000000000003",
            "title": "Mobile Legends",
            "code": "MLBB",
            "description": "5v5 mobile MOBA",
            "active": true
          },
          {
            "id": "c3000000-0000-0000-0000-000000000004",
            "masterDataId": "b1000000-0000-0000-0000-000000000003",
            "title": "PUBG Mobile",
            "code": "PUBG_MOBILE",
            "description": "Battle royale survival shooter",
            "active": true
          },
          {
            "id": "c3000000-0000-0000-0000-000000000001",
            "masterDataId": "b1000000-0000-0000-0000-000000000003",
            "title": "Valorant",
            "code": "VALORANT",
            "description": "5v5 tactical character-based shooter",
            "active": true
          }
        ]
      },
      {
        "code": "SPORTS",
        "name": "Sports",
        "slug": "sports",
        "description": "Physical outdoor and indoor sports",
        "masterDataCode": "SPORTS_GAMES",
        "items": [
          {
            "id": "c2000000-0000-0000-0000-000000000005",
            "masterDataId": "b1000000-0000-0000-0000-000000000002",
            "title": "Badminton",
            "code": "BADMINTON",
            "description": "Singles and doubles badminton",
            "active": true
          },
          {
            "id": "c2000000-0000-0000-0000-000000000003",
            "masterDataId": "b1000000-0000-0000-0000-000000000002",
            "title": "Basketball",
            "code": "BASKETBALL",
            "description": "Full-court or 3v3 basketball",
            "active": true
          },
          {
            "id": "c2000000-0000-0000-0000-000000000004",
            "masterDataId": "b1000000-0000-0000-0000-000000000002",
            "title": "Cricket",
            "code": "CRICKET",
            "description": "Box cricket, T20, and outdoor cricket",
            "active": true
          },
          {
            "id": "c2000000-0000-0000-0000-000000000002",
            "masterDataId": "b1000000-0000-0000-0000-000000000002",
            "title": "Football",
            "code": "FOOTBALL",
            "description": "Standard 11v11 association football",
            "active": true
          },
          {
            "id": "c2000000-0000-0000-0000-000000000001",
            "masterDataId": "b1000000-0000-0000-0000-000000000002",
            "title": "Futsal",
            "code": "FUTSAL",
            "description": "5v5 or 6v6 indoor/outdoor futsal",
            "active": true
          }
        ]
      }
    ],
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

### 6.3 Get Category by Code or Slug (`GET /api/client/categories/{code}`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/categories/{code}`
- **Path Parameters**: `code` (string, case-insensitive match by code e.g. `SPORTS`, `sports`, `e-sports`)
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "code": "SPORTS",
      "name": "Sports",
      "slug": "sports",
      "description": "Physical outdoor and indoor sports",
      "masterDataCode": "SPORTS_GAMES"
    },
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

### 6.4 Get Items / Games for a Category (`GET /api/client/categories/{code}/items`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/categories/{code}/items`
- **Path Parameters**: `code` (string, category code or slug e.g. `SPORTS`, `sports`, `e-sports`)
- **Description**: Returns all games or activities under that category.
- The Sports catalog includes Futsal (`FUTSAL`).
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": [
      {
        "id": "c2000000-0000-0000-0000-000000000005",
        "masterDataId": "b1000000-0000-0000-0000-000000000002",
        "title": "Badminton",
        "code": "BADMINTON",
        "description": "Singles and doubles badminton",
        "active": true
      },
      {
        "id": "c2000000-0000-0000-0000-000000000003",
        "masterDataId": "b1000000-0000-0000-0000-000000000002",
        "title": "Basketball",
        "code": "BASKETBALL",
        "description": "Full-court or 3v3 basketball",
        "active": true
      },
      {
        "id": "c2000000-0000-0000-0000-000000000004",
        "masterDataId": "b1000000-0000-0000-0000-000000000002",
        "title": "Cricket",
        "code": "CRICKET",
        "description": "Box cricket, T20, and outdoor cricket",
        "active": true
      },
      {
        "id": "c2000000-0000-0000-0000-000000000002",
        "masterDataId": "b1000000-0000-0000-0000-000000000002",
        "title": "Football",
        "code": "FOOTBALL",
        "description": "Standard 11v11 association football",
        "active": true
      },
      {
        "id": "c2000000-0000-0000-0000-000000000001",
        "masterDataId": "b1000000-0000-0000-0000-000000000002",
        "title": "Futsal",
        "code": "FUTSAL",
        "description": "5v5 or 6v6 indoor/outdoor futsal",
        "active": true
      }
    ],
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

---

## 7. Master Data (`/api/client/master-data`)

Read-only reference endpoints for retrieving system master data headers and their corresponding items.

### 7.1 Get Master Data by ID (`GET /api/client/master-data/{id}`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/master-data/{id}`
- **Path Parameters**: `id` (UUID string)
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "b1000000-0000-0000-0000-000000000002",
      "title": "Sports Games",
      "code": "SPORTS_GAMES",
      "createdOn": "2026-11-07T10:00:00",
      "modifiedOn": "2026-11-07T10:00:00",
      "active": true
    },
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

### 7.2 Get Items by Master Data ID (`GET /api/client/master-data/{id}/items`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/master-data/{id}/items`
- **Path Parameters**: `id` (UUID string)
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": [
      {
        "id": "c2000000-0000-0000-0000-000000000001",
        "masterDataId": "b1000000-0000-0000-0000-000000000002",
        "title": "Futsal",
        "code": "FUTSAL",
        "description": "5v5 or 6v6 indoor/outdoor futsal",
        "active": true
      }
    ],
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

### 7.3 Get Master Data by Code (`GET /api/client/master-data/code/{code}`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/master-data/code/{code}`
- **Path Parameters**: `code` (string e.g. `CATEGORY`, `SPORTS_GAMES`, `ESPORTS_GAMES`)
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": [
      {
        "id": "b1000000-0000-0000-0000-000000000002",
        "title": "Sports Games",
        "code": "SPORTS_GAMES",
        "active": true
      }
    ],
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

### 7.4 Get Items directly by Master Data Code (`GET /api/client/master-data/code/{code}/items`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/master-data/code/{code}/items`
- **Path Parameters**: `code` (string e.g. `SPORTS_GAMES`, `ESPORTS_GAMES`, `CATEGORY`)
- **Description**: Directly fetches all active items belonging to the given master data code without needing the UUID.
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": [
      {
        "id": "c2000000-0000-0000-0000-000000000005",
        "masterDataId": "b1000000-0000-0000-0000-000000000002",
        "title": "Badminton",
        "code": "BADMINTON",
        "description": "Singles and doubles badminton",
        "active": true
      },
      {
        "id": "c2000000-0000-0000-0000-000000000001",
        "masterDataId": "b1000000-0000-0000-0000-000000000002",
        "title": "Futsal",
        "code": "FUTSAL",
        "description": "5v5 or 6v6 indoor/outdoor futsal",
        "active": true
      }
    ],
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

### 7.5 Search Master Data (`POST /api/client/master-data/search`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `POST`
- **Path**: `/api/client/master-data/search`
- **Request Body**:
  ```json
  {
    "pageNumber": 1,
    "pageSize": 10,
    "searchParameter": "Sports",
    "active": true
  }
  ```
- **Response**: `200 OK` (Standard `Page<MasterDataResponseDto>` envelope)

---

## 8. Master Data Items (`/api/client/master-data-items`)

### 8.1 Get Master Data Item by ID (`GET /api/client/master-data-items/{id}`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `GET`
- **Path**: `/api/client/master-data-items/{id}`
- **Path Parameters**: `id` (UUID string)
- **Response**: `200 OK`
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "c2000000-0000-0000-0000-000000000001",
      "masterDataId": "b1000000-0000-0000-0000-000000000002",
      "title": "Futsal",
      "code": "FUTSAL",
      "description": "5v5 or 6v6 indoor/outdoor futsal",
      "active": true
    },
    "time": "2026-11-07T10:55:00.123456"
  }
  ```

### 8.2 Search Master Data Items (`POST /api/client/master-data-items/search`)
- **Authority / Permission**: Public (🌐 **PUBLIC**)
- **Method**: `POST`
- **Path**: `/api/client/master-data-items/search`
- **Request Body**:
  ```json
  {
    "pageNumber": 1,
    "pageSize": 10,
    "masterDataId": "b1000000-0000-0000-0000-000000000002",
    "searchParameter": "Futsal",
    "active": true
  }
  ```
- **Response**: `200 OK` (Standard `Page<MasterDataItemResponseDto>` envelope)

---

## 9. Frontend Integration Flow: How FE Retrieves & Uses This Data

When building match creation and filtering interfaces (e.g. Create Match / Challenge Request, Filter Feed):

1. **Option 1: Bootstrap Everything in 1 Call (Recommended for SPAs and Mobile Apps)**:
   - Call `GET /api/client/categories/tree` (or `GET /api/client/categories?includeItems=true`).
   - The backend dynamically queries `system.master_data` and `system.master_data_items` in the database, returning every active category and all its configured games/activities.
   - Store the response in global state (Redux, Pinia, Zustand, React Context).
   - Use `data[i].name` for category tabs/dropdowns (`Sports`, `E-Sports`, or newly created categories).
   - When a category is selected, instantly display its `data[i].items` (`Futsal`, `Valorant`, etc.) without an extra network call!

2. **Option 2: Dependent Dropdown Dynamic Fetching**:
   - Call `GET /api/client/categories` on mount to populate the Category selector.
   - When user selects `SPORTS`, trigger `GET /api/client/categories/SPORTS/items` (or `GET /api/client/master-data/code/SPORTS_GAMES/items`) to populate the Game selector.

3. **Submitting to Create Match Request (`POST /api/client/match-requests`)**:
   - Send `category`: e.g. `"SPORTS"` (or `"E_SPORTS"` or any custom category code).
   - Send `game`: Selected item's title or code (e.g. `"Futsal"` or `"FUTSAL"`).
   - Send `location`: e.g. `"Dhanyenthar Futsal, Kathmandu"`.
   - Send `playersNeeded`: integer e.g. `2` (when searching for teammates).
   - Send `time` as an ISO 8601 local date-time. For `OPPONENT` challenges, choose a time at least six hours ahead of the server's current local time.

4. **Handling Backend Master Data Validation**:
   - The backend validates that:
     1. The `category` exists as an active entry in the master data database. If not, it responds with `400 Bad Request`:
        `{"code": "400", "message": "Invalid category: '...'. Category must be an active category defined in master data."}`
     2. The `game` exists as an active item under that specific `category`. If not, or if a user submits a game from a different category, it responds with `400 Bad Request`:
        `{"code": "400", "message": "Invalid game: '...'. Game must be a valid active game/activity under category '...' from master data."}`
   - The frontend should map these `400` messages directly to UI field errors or toast notifications.

## 10. In-App Notifications (`/api/client/notifications`)

### 10.1 Search Notifications (`POST /api/client/notifications/search`)

- **Permission** — **AUTHENTICATED**. Results belong to the signed-in client and are sorted newest first.
- **Request** — JSON body with integer `pageNumber` (default 1), integer `pageSize` (default 10), and boolean `unreadOnly` (default `false`). Use `unreadOnly: true` and read `data.totalRecords` for the unread count.
- **Response** — HTTP 200. Each item contains a UUID `id`, string `title`, string `body`, `status` of `UNREAD` or `READ`, UUID `referenceId`, string `referenceType` of `MATCH_REQUEST`, and ISO 8601 local date-time string `createdOn`. For join requests, `referenceId` is the match request ID.
- **Errors** — HTTP 400 for an invalid body and HTTP 401 for missing authentication.

  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "totalRecords": 1,
      "limit": 10,
      "currentPage": 1,
      "data": [
        {
          "id": "10000000-0000-4000-8000-000000000011",
          "title": "New match join request",
          "body": "Aarav requested to join your match.",
          "status": "UNREAD",
          "referenceId": "10000000-0000-4000-8000-000000000002",
          "referenceType": "MATCH_REQUEST",
          "createdOn": "2026-11-27T09:00:00"
        }
      ]
    },
    "time": "2026-11-27T09:00:00"
  }
  ```

### 10.2 Mark a Notification as Read (`PATCH /api/client/notifications/{notificationId}/read`)

- **Permission** — **AUTHENTICATED**. Only the recipient can mark the notification as read.
- **Request** — UUID `notificationId` path parameter. No body.
- **Response** — HTTP 200, including when the notification is already read.
- **Errors** — HTTP 400 for an invalid UUID, HTTP 401 for missing authentication, and HTTP 404 when the notification is missing or belongs to a different client.

  ```json
  {
    "code": "0",
    "message": "Success",
    "time": "2026-11-27T09:02:00"
  }
  ```



## Player safety

All endpoints below require client authentication and return the standard response envelope.

- `POST /api/client/player-safety/reports` accepts `{"target":{"matchRequestId":"<uuid>","responseId":"<optional uuid>"},"reason":"HARASSMENT","details":"<optional text>"}`. Reasons are `HARASSMENT`, `SPAM_OR_SCAM`, `INAPPROPRIATE_CONTENT`, and `OTHER`. Details are limited to 500 characters. Retry is safe. Reports are private and submitting one does not notify the reported player.
- `POST /api/client/player-safety/blocks` accepts `{"matchRequestId":"<uuid>","responseId":"<optional uuid>"}`. With no response ID, the target is the post organizer. With a response ID, only the organizer may act and the target is that responder. A player cannot target their own account.
- `GET /api/client/player-safety/blocks` returns an array of `{"id":"<uuid>","displayName":"Player name"}` entries representing blocks made by the signed-in player.
- `DELETE /api/client/player-safety/blocks/{blockedId}` reverses the signed-in player's block. Either direction of an active block hides posts, responses and prior notifications between the players and disables new joins, acceptances and WhatsApp handoffs. Confirmed records are retained and return to view when both sides are unblocked. WhatsApp conversations are managed separately.

### Moderation operations before launch

Configure SMTP and set `RIVO_MODERATION_EMAIL` to a monitored team inbox. It defaults to `RIVO_PRIVACY_EMAIL`. An alert includes the report reference and reason. Reports remain in the review queue if email is unavailable. A reviewer with authorized database access can read the queue and mark a reviewed report by reference after documenting the decision.

```sql
SELECT id, reporter_id, reported_id, match_request_id, reason, details, post_snapshot, created_on
FROM client.player_reports
WHERE reviewed_on IS NULL
ORDER BY created_on;
```

Assign a reviewer to check the queue even when there are no alerts and follow up on reports. Apply the V12 migration before releasing mobile builds that expose these actions.
