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
- **Interactive Swagger Documentation**: [`http://localhost:8022/swagger-ui.html`](http://localhost:8022/swagger-ui.html), available only when `SWAGGER_ENABLED=true` (disabled by default)
- **OpenAPI Schema (JSON)**: [`http://localhost:8022/v3/api-docs`](http://localhost:8022/v3/api-docs), available only when `SWAGGER_ENABLED=true` (disabled by default)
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

Paginated search requests use `AbstractFilter`. `pageNumber` defaults to 1 and is limited to 1–1,000. `pageSize` defaults to 10 and is limited to 1–100. `searchParameter` is limited to 200 characters and `ids` to 100 entries.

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
  - Configure `CORS_ALLOWED_ORIGINS` as a comma-separated list of exact origins. The development defaults are `http://localhost:3000`, `http://localhost:5173`, `http://localhost:8000`, and `http://localhost:8022`; production must use only the deployed HTTPS web origins.
- **Request limits and abuse controls**:
  - JSON request bodies require a known `Content-Length` and are limited to 64 KiB.
  - Client API traffic is limited to 1,200 requests per minute per client address by each backend instance. Login, registration, OTP, password, OAuth exchange, and account deletion additionally allow 5 requests per minute per address. Configure `TRUSTED_PROXY_ADDRESSES` only with exact reverse-proxy addresses; the proxy must replace or append `X-Forwarded-For` correctly. Tune the general limit with `API_REQUESTS_PER_MINUTE` for expected shared-network traffic.
  - These application limits do not replace a provider firewall, WAF, or DDoS mitigation service. Enforce edge rate limits and connection/request timeouts before traffic reaches the backend.
  - Docker publishes the API on loopback by default. Production traffic must pass through a reverse proxy/WAF on HTTPS; opening port 8022 directly bypasses those protections. Set `SERVER_BIND_ADDRESS=0.0.0.0` only for local LAN device testing.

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
  - On success, consumes the OTP, marks the account `verified: true`, and prepares JWT access and refresh cookies in one transaction. If verification or session preparation fails unexpectedly, the database changes are rolled back. Incorrect codes still count toward the attempt limit.
- **Cookies Set**:
  - `access_token`: HttpOnly; Path=/; Max-Age=86400 (24 hours); SameSite=Lax
  - `refresh_token`: HttpOnly; Path=/; Max-Age=604800 (7 days); SameSite=Lax
- **Errors**:
  - `400 Bad Request`: Invalid OTP (`{"code": "400", "message": "Invalid OTP. 4 attempt(s) remaining."}`), expired OTP (`{"code": "400", "message": "OTP has expired. Please request a new OTP."}`), maximum attempts exceeded (`{"code": "400", "message": "Maximum verification attempts exceeded. Please request a new OTP."}`), or already verified (`{"code": "400", "message": "Account is already verified"}`).
  - `404 Not Found`: User not found with email.
  - `500 Internal Server Error`: Verification or session preparation failed. Retry with the same code while it is still valid. If an earlier request already verified the account, sign in with the account password.
- **Response**: `200 OK` (`UserResponse` with tokens, `verified: true`).
  ```json
  {
    "code": "0",
    "message": "Success",
    "data": {
      "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "name": "Jane Doe",
      "email": "jane.doe@example.com",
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

### 3.9 Sign in or register with Google

- **Authority** — **PUBLIC**. Use the same Google button for sign-in and registration.
- **Web start** — Navigate the browser to `GET /api/client/auth/oauth/authorize/google`. The route takes no request body and redirects to Google's consent page.
- **Callback** — Google calls `GET /api/client/auth/oauth/callback/google` with an authorization `code` and `state` (strings). Spring Security validates the OAuth exchange and Google's ID token. A new account requires a Google-verified Gmail or Google Workspace email. A successful callback sets the usual Rivo access and refresh cookies and redirects to the configured frontend URL with `oauth=success`.
- **Frontend response** — After the success redirect, fetch `GET /api/client/auth/me` with cookies. For a cross-origin frontend, include credentials. The existing `UserResponse` includes the verified status.
- **Other outcomes** — The frontend receives `oauth=account_exists` if the email belongs to a Rivo account without the Google identity. Use the existing sign-in method. `oauth=email_unverified` means Google did not provide an eligible verified identity. `oauth=failed` means the exchange or sign-in could not complete.
- **Verification** — Google registration creates a verified Rivo account. Google registration and sign-in send no Rivo OTP. Password registration keeps its OTP verification flow. A Google-only account can use password reset to set a password for the password-based account-deletion flow.

#### Native mobile handoff

- Flutter opens the same authorization URL in the system browser with `mobile=true`, a 43-character random `app_state`, a SHA-256 PKCE `code_challenge`, and `code_challenge_method=S256`. The app creates and retains the PKCE verifier and state in secure storage.
- The configured mobile redirect is fixed by the backend (`GOOGLE_OAUTH_MOBILE_REDIRECT_URI`); clients cannot supply an arbitrary redirect URL. On success the backend redirects to that URI with `oauth=success`, the original `state`, and a random 256-bit, one-time `ticket`. Failure outcomes return `oauth` and `state`, without issuing a ticket.
- **Exchange** — `POST /api/client/auth/oauth/mobile/exchange` is public and accepts `{"ticket":"<43-character one-time ticket>","codeVerifier":"<43–128 character PKCE verifier>"}`. The backend validates the PKCE binding, expiry (two minutes), and single-use ticket atomically, then returns HTTP 200 with the normal response envelope and a `UserResponse` in `data`, including Rivo access and refresh tokens. Keep these tokens in platform secure storage. Invalid, expired, or replayed tickets return HTTP 401; malformed bodies return HTTP 400; throttled requests return HTTP 429.
- Tickets are stored as SHA-256 hashes and are deleted on use, expiry cleanup, or account deletion. The ticket is not a Rivo session token. Never put either session token in a callback URL or log.
- Configure the app callback scheme in Android and iOS. The current callback is `com.danphe.rivo.rivomobile://oauth/callback`; use verified HTTPS App Links / Universal Links for a production branded domain when one is available.

Example `GET /api/client/auth/me` response after the Google redirect. This excerpt shows the account and verification fields.

```json
{
  "code": "0",
  "message": "Success",
  "data": {
    "id": "10000000-0000-4000-8000-000000000005",
    "name": "Aarav Sharma",
    "email": "aarav.rivo@gmail.com",
    "role": "CLIENT",
    "verified": true
  },
  "time": "2026-12-11T09:06:00"
}
```

Enable the routes with `GOOGLE_OAUTH_ENABLED=true`, a Google Web OAuth client ID and secret in `GOOGLE_OAUTH_CLIENT_ID` and `GOOGLE_OAUTH_CLIENT_SECRET`, the frontend return URL in `GOOGLE_OAUTH_FRONTEND_URL`, and mobile callback URI in `GOOGLE_OAUTH_MOBILE_REDIRECT_URI`. Register the full backend callback URL in Google Cloud and set the same value in `GOOGLE_OAUTH_CALLBACK_URL`. Use HTTPS and `JWT_COOKIE_SECURE=true` in production. Flyway V2 stores the Google account subject separately from the account email; V3 stores short-lived mobile handoff ticket hashes.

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

## 5. Match Requests (`/api/client/match-requests`)

Used by customers/players to find opponents or teammates for sports and gaming sessions.

> [!IMPORTANT]
> **Built-in catalog validation**
> Match creation and category or game edits use the built-in Sports and Esports catalog.
> 1. **`category` validation**: Use `SPORTS` or `E_SPORTS`. The catalog also accepts the category name or slug.
> 2. **`game` validation**: Must match an activity listed under that category by code or title (e.g. `Futsal` under `SPORTS`; `Valorant` under `E_SPORTS`). Cross-category submissions (e.g. `category: "SPORTS"` with `game: "Valorant"`) will fail with an HTTP 400 error.
> 3. Frontend applications should always populate Category and Game selectors dynamically from the category API (`GET /api/client/categories/tree` or `GET /api/client/categories/{code}/items`).

The optional string field `costSharingRule` specifies who pays. Show the chosen rule on the match details and before a player responds to a challenge or the poster accepts a response.

| Value | Opponent challenge | Teammate request |
| --- | --- | --- |
| `SPLIT_EVENLY` | Split 50/50. Each side pays half. | Split evenly among players. |
| `LOSING_SIDE_PAYS` | Loser pays. On a draw, each side pays half. | Unavailable. |
| `FREE` | There is no cost. | There is no cost. |

Show **Not specified** when the response omits `costSharingRule`, including for existing requests without a rule.

### 5.1 Create Match Request (`POST /api/client/match-requests`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `POST`
- **Path**: `/api/client/match-requests`
- **Description**: Creates a new match request looking for opponents or teammates. Only logged-in users can create requests. `requestedBy` is automatically set to the authenticated user's ID. When looking for teammates (`requestType` = `TEAMMATE`), you can specify the number of players needed via `playersNeeded` (defaults to 1). For opponent challenges (`requestType` = `OPPONENT`), `playersNeeded` is automatically set to null.
- **Daily limit**: Each signed-in client can create one match request per calendar day in Nepal time (`Asia/Kathmandu`). The limit resets at midnight. Deleted requests still count for that day.
- **Request Body (`MatchRequestCreateDto`)**:
  ```json
  {
    "category": "SPORTS",
    "game": "Futsal",
    "requestType": "TEAMMATE",
    "message": "Looking for 2 players to join our futsal team tonight!",
    "time": "2026-11-08T19:00:00",
    "durationMinutes": 60,
    "costSharingRule": "SPLIT_EVENLY",
    "location": "Dillibazar Futsal Arena, Kathmandu",
    "playersNeeded": 2,
    "urgent": true
  }
  ```
- **Fields & Validations (`MatchRequestCreateDto`)**:
  - `category`: string, **required**, `@Size(max = 100)`. Use `"SPORTS"` or `"E_SPORTS"`.
  - `game`: string, **required**, `@NotBlank`, `@Size(max = 100)`. Must be listed under the selected `category`.
  - `requestType`: string, **required**, `@NotNull`, `@Pattern("OPPONENT|TEAMMATE")`
  - `message`: string, optional, `@Size(max = 2000)`
  - `time`: string (ISO 8601 local date-time). Required for `OPPONENT` and must be at least six hours ahead of the server's current local time. Optional for `TEAMMATE`.
  - `durationMinutes`: optional integer from 1 to 1440. Requires a start time. The estimated end is the start time plus this duration.
  - `costSharingRule`: optional string, one of `SPLIT_EVENLY`, `LOSING_SIDE_PAYS`, or `FREE`. An omitted or null value leaves the rule unspecified. Unknown values and `LOSING_SIDE_PAYS` on teammate requests return HTTP 400.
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
  - If `category` is unknown:
    ```json
    {
      "code": "400",
      "message": "Invalid category: '5v5 Casual'. Use SPORTS or E_SPORTS.",
      "data": null,
      "time": "2026-11-08T10:30:00.123456"
    }
    ```
  - If `game` belongs to a different category or is unknown:
    ```json
    {
      "code": "400",
      "message": "Invalid game: 'Valorant'. Game must be listed under category 'SPORTS'.",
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
      "costSharingRule": "SPLIT_EVENLY",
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
- **Visibility** — Players can view future and unscheduled posts, their own past posts, and past confirmed opponent posts they participated in. An unavailable past post returns HTTP 403. A post hidden by a block returns HTTP 404.
- **Response**: `200 OK` (`MatchRequestResponseDto`). Match responses, including search results, include `durationMinutes` and `costSharingRule` when set.

### 5.3 Update Match Request by ID (`PUT /api/client/match-requests/{id}`)
- **Authority / Permission**: Authenticated (🔑 **AUTHENTICATED**)
- **Method**: `PUT`
- **Path**: `/api/client/match-requests/{id}`
- **Path Parameters**: `id` (UUID string)
- **Authorization & Usecase Validation**:
  - Only the user who **created** the request can update it. Any other user attempting to update it receives `403 Forbidden` (`"Access denied: You can only update match requests you have created"`).
  - If `category` or `game` are updated, they are validated against the same built-in catalog used for creation. Submitting an unknown category or cross-category game returns `400 Bad Request`.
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
    "costSharingRule": "FREE",
    "location": "Dillibazar Futsal Arena, Kathmandu",
    "playersNeeded": 2,
    "urgent": false
  }
  ```
- **Fields & Validations (`MatchRequestUpdateDto`)**:
  - `category`: string, optional, `@Size(max = 100)`. If provided, must match `SPORTS` or `E_SPORTS`.
  - `game`: string, optional, `@Size(max = 100)`. If provided, must match an activity listed under the resolved category.
  - `requestType`: string, optional, `@Pattern("OPPONENT|TEAMMATE")`
  - `status`: string, optional, `@Pattern("OPEN|MATCHED|FILLED|CANCELLED|COMPLETED")`
  - `message`: string, optional, `@Size(max = 2000)`
  - `time`: string (ISO 8601 local date-time), optional. When rescheduling an `OPPONENT` challenge or switching a request to `OPPONENT`, the resulting time must be at least six hours ahead of the server's current local time. The API returns the same HTTP 400 error as creation if that requirement fails.
  - `durationMinutes`: optional integer from 1 to 1440 with an existing or supplied start time. Send 0 to clear it. Omitting it or sending null preserves the current duration, including when the start moves.
  - `costSharingRule`: optional string with the same values as creation. Omit it or send null to keep the current rule. The rule must be valid for the resulting request type. Changing it after a challenge response is accepted returns HTTP 400.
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
  - `confirmedOnly`: boolean, optional. When true, only active confirmed matches where the signed-in player is the organizer or accepted opponent are returned, including past matches. Blocks in either direction hide the match. Combine with `requestType: "OPPONENT"` and omit `upcomingOnly` to include past matches.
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
          "costSharingRule": "SPLIT_EVENLY",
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
- **Behavior** — The server marks the open opponent request `MATCHED`, creates a confirmed match with the poster and selected responder, and locks the cost sharing rule in one transaction. Other responses stay in the history. Retrying acceptance of the same response returns the same confirmed match.
- **Response** — HTTP 200. The confirmed match includes the optional string `costSharingRule` when the request has a rule.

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
      "costSharingRule": "LOSING_SIDE_PAYS",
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

### 5.10 Confirmed-Match Messages

Messages are available only to the two participants in an active, confirmed opponent match. Every request requires a signed-in client bearer token. The server checks match participation and blocking status for each request. Blocking either participant hides the conversation and prevents reads and sends. Messages are plain text, limited to 100 characters, and the first version does not support attachments or deletion.

#### List conversations

- **Method and path** — `POST /api/client/messages/conversations/search`
- **Permission** — Authenticated client.
- **Request body** — `limit` (1–50) and optional `before: { at, id }` cursor. Omit `before` to load the newest conversations.
- **Response** — `data.data` contains at most `limit` conversations, `data.hasMore` indicates whether older conversations remain, and `data.nextBefore` is the cursor for the next request. A conversation contains `matchId`, `matchRequestId`, `otherPlayerName`, `game`, `matchedOn`, `activityAt`, and nullable `lastMessage` / `lastMessageAt`. The optional string `otherPlayerAvatarId` identifies the other participant’s selected profile avatar. Display initials when this field is omitted.
- Conversations are sorted by most recent activity. Refresh the first page to update recent activity and append older pages using the returned cursor.

```json
{
  "code": "0",
  "message": "Success",
  "data": {
   "data": [
    {
      "matchId": "10000000-0000-4000-8000-000000000004",
      "matchRequestId": "10000000-0000-4000-8000-000000000002",
      "otherPlayerName": "Aarav",
      "otherPlayerAvatarId": "football",
      "game": "Futsal",
      "matchedOn": "2026-12-12T09:00:00",
      "activityAt": "2026-12-12T09:10:00",
      "lastMessage": "See you at the court!",
      "lastMessageAt": "2026-12-12T09:10:00"
    }
   ],
   "hasMore": false,
   "nextBefore": null
  },
  "time": "2026-12-12T09:10:01"
}
```

#### Search a conversation

- **Method and path** — `POST /api/client/messages/{matchId}/search`
- **Permission** — Either confirmed participant.
- **Request body** — `limit` (1–50) and at most one cursor: `before: { at, id }` for older messages or `after: { at, id }` for newer messages. Omit both cursors to load the newest page.

```json
{"limit": 50}
```

- **Response** — `data.data` contains the messages, `data.hasMore` indicates whether more messages exist in the requested direction, and `data.nextBefore` is the cursor for loading older messages. Each message contains `id`, `matchId`, `senderId`, `senderName`, `receiverId`, `receiverName`, `content`, and `createdOn`. The server derives the receiver from the other confirmed participant. Initial and older pages are newest first and can be reversed for display. Poll with `after` set to the newest message cursor to retrieve only new messages. Cursors use `(createdOn, id)` to keep same-timestamp ordering stable; the API does not calculate totals or use offsets.
- **Errors** — HTTP 404 when the match does not exist, is no longer active/confirmed, the caller is not a participant, or either participant has blocked the other.

#### Send a message

- **Method and path** — `POST /api/client/messages/{matchId}`
- **Permission** — Either confirmed participant.
- **Request body** — `content`, required nonblank text up to 100 characters.

```json
{"content": "See you at the court!"}
```

- **Response** — The created message in the standard envelope, including the server-derived `receiverId` and `receiverName`.
- **Errors** — HTTP 400 for blank or oversized text; HTTP 404 if the match is not available to the caller or either participant has blocked the other.

## 6. Categories and Activities

The catalog comes from the Sports and Esports enums used to validate match requests. All category routes are **PUBLIC** and use the standard response envelope.

| Method and path | Response `data` |
| --- | --- |
| `GET /api/client/categories` | Array of category objects. Pass the optional boolean query parameter `includeItems=true` to include activities. |
| `GET /api/client/categories/tree` | Array of category objects with their activities. |
| `GET /api/client/categories/{code}` | One category object. |
| `GET /api/client/categories/{code}/items` | Array of activity objects in the selected category. |

The `code` path parameter is a string. It accepts a category code, name, or slug such as `SPORTS`, `Sports`, or `e-sports`. An unknown category returns HTTP 404.

Each category contains string fields `code`, `name`, `slug`, and `description`. When requested, `items` is an array of activities. Each activity contains string fields `code`, `title`, and `description`.

Example for `GET /api/client/categories/SPORTS/items`, shortened to one activity.

```json
{
  "code": "0",
  "message": "Success",
  "data": [
    {
      "code": "FUTSAL",
      "title": "Futsal",
      "description": "5v5 or 6v6 indoor/outdoor futsal"
    }
  ],
  "time": "2026-12-11T09:06:00"
}
```

Example category with activities, shortened to one category and one activity.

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
      "items": [
        {
          "code": "VALORANT",
          "title": "Valorant",
          "description": "5v5 tactical character-based shooter"
        }
      ]
    }
  ],
  "time": "2026-12-11T09:06:00"
}
```

Use the category and activity `code` values as dropdown keys and submit them as `category` and `game` when creating a match request. The former `/api/client/master-data` and `/api/client/master-data-items` routes have been removed.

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
- `DELETE /api/client/player-safety/blocks/{blockedId}` reverses the signed-in player's block. Either direction of an active block hides posts, responses and prior notifications between the players and disables new joins and acceptances. Confirmed records are retained and return to view when both sides are unblocked.

### Moderation operations before launch

Configure SMTP and set `RIVO_MODERATION_EMAIL` to a monitored team inbox. It defaults to `RIVO_PRIVACY_EMAIL`. An alert includes the report reference and reason. Reports remain in the review queue if email is unavailable. A reviewer with authorized database access can read the queue and mark a reviewed report by reference after documenting the decision.

```sql
SELECT id, reporter_id, reported_id, match_request_id, reason, details, post_snapshot, created_on
FROM client.player_reports
WHERE reviewed_on IS NULL
ORDER BY created_on;
```

Assign a reviewer to check the queue even when there are no alerts and follow up on reports. Confirm the player safety tables are present before releasing mobile builds that expose these actions. They are included in the consolidated Flyway baseline for fresh databases.
