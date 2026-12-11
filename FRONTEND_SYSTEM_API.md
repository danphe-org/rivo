# Retired System API

The system portal and all routes under `/api/system` have been removed. This includes system sign-in and sessions, system user management, and the admin routes for master data, categories, and match requests.

Use the [Client API reference](FRONTEND_CLIENT_API.md) for player accounts, match requests, and read-only catalog endpoints. The client catalog is built into the app. The database retains the legacy catalog and audit tables in the `system` schema.

Stop any previously deployed system portal instance and remove its routing during deployment. The consolidated Flyway baseline initializes the database with legacy system accounts inactive.
