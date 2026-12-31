# CouponPulse

CouponPulse is a smart coupon manager with a Flask REST backend, SQLite persistence,
native Android Java client, and Python Tkinter desktop client.

## Features

- Offline Android demo mode with bundled sample coupons
- Registration, login, logout, and bearer-token authentication
- Coupon CRUD, search, brand/category/expiry filters, sorting, favorites, and usage history
- Automatic active, expiring-soon, used, and expired statuses
- 7-day, 3-day, and expiry-date reminders
- Dashboard statistics and calendar-friendly expiry events

## Project Structure

```text
flask-backend/    Flask application, routes, reusable helpers, and tests
desktop-tkinter/  Python Tkinter desktop application
android-java/     Native Android Java/Gradle application
database/         SQLite schema
models/           Data model placeholders
api-routes/       API route organization
documentation/    Additional project documentation
apk/              Release APK output
```

## Prerequisites

- Python 3.12+
- Java 17
- Android SDK Platform 35 and Build Tools 35
- Android Gradle Plugin 8.7.3
- Windows with Tkinter available

## Flask Backend

Create and activate a virtual environment:

```powershell
python -m venv .venv
.venv\Scripts\Activate.ps1
python -m pip install -r flask-backend\requirements.txt
python flask-backend\app.py
```

The API runs at `http://127.0.0.1:5000`. Health check:

```text
GET /health
```

Set optional environment variables before starting:

- `COUPONPULSE_DATABASE_PATH`
- `COUPONPULSE_API_URL`
- `COUPONPULSE_DEBUG`
- `COUPONPULSE_SECRET_KEY`

Do not commit `.env`, local SDK configuration, keystores, or secrets.

## SQLite Database

The configured database is `database/couponpulse.db`. The Flask startup process creates
the database and tables from `database/schema.sql`. Tables include users, categories,
coupons, usage history, notification settings, and reminders.

## Tkinter Desktop

With the Flask backend running:

```powershell
python desktop-tkinter\app.py
```

The desktop app uses `desktop-tkinter/config.py`. Override the API URL with
`COUPONPULSE_API_URL`.

## Android

Open `android-java/` in Android Studio or build from its directory:

```powershell
cd android-java
.\gradlew.bat assembleRelease
```

For release signing, set:

- `COUPONPULSE_KEYSTORE_PATH`
- `COUPONPULSE_KEYSTORE_PASSWORD`
- `COUPONPULSE_KEY_ALIAS`
- `COUPONPULSE_KEY_PASSWORD`

The Android emulator API URL defaults to `http://10.0.2.2:5000`. Override
`COUPONPULSE_API_URL` in `local.properties` or Gradle properties.

## API Summary

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/coupons`
- `POST /api/coupons`
- `GET /api/coupons/<id>`
- `PUT /api/coupons/<id>`
- `DELETE /api/coupons/<id>`
- `POST /api/coupons/<id>/use`
- `PUT /api/coupons/<id>/favorite`
- `GET /api/coupons/favorites`
- `GET /api/coupons/dashboard`
- `GET /api/coupons/calendar`
- `GET /api/coupons/usage-history`
- `GET /api/reminders`
- `PUT /api/reminders/preferences`

All coupon operations require a bearer token.

## Release Status

- Android release build: **successful**
- Signed APK: `apk/CouponPulse.apk`
- APK size: approximately 5.73 MB
- APK signature: verified with APK Signature Scheme v2
- Android demo: works without Flask/backend access
- Tkinter startup: **verified on Windows**
