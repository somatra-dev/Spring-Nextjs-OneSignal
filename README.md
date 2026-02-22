# Spring + OneSignal Notification Demo

This repository contains:

- `onesignal-server-application-demo`: Spring Boot API for sending OneSignal web push notifications
- `front-app`: Next.js app for OneSignal web client initialization/testing
- `sent.http`: ready-to-run HTTP request for the notification API

## What This API Does

The backend exposes an endpoint to send a OneSignal web push notification:

- `POST /api/notifications/send`

It validates the incoming request, builds a OneSignal `Notification`, sends it through the OneSignal Java SDK, and returns a normalized API response.

## Project Structure

```text
.
├── onesignal-server-application-demo/   # Spring Boot backend API
├── front-app/                           # Next.js frontend (OneSignal web client demo)
└── sent.http                            # HTTP client request example
```

## Backend Requirements

- Java 21
- OneSignal App ID
- OneSignal REST API Key

## Environment Variables (Backend)

The backend reads these values from environment variables:

- `APP_ID`: OneSignal App ID
- `REST_API_KEY`: OneSignal REST API Key

Optional notes:

- If `REST_API_KEY` is missing, the app can still start, but sending notifications will return `503`.
- If `APP_ID` is missing, sending notifications will return `503`.

## Run The Backend

```bash
cd onesignal-server-application-demo
export APP_ID="your-onesignal-app-id"
export REST_API_KEY="your-onesignal-rest-api-key"
./gradlew bootRun
```

The API starts on:

- `http://localhost:8080`

## API Endpoint

### `POST /api/notifications/send`

### Request Body

```json
{
  "title": "Hello",
  "message": "This is a test push notification",
  "includedSegments": ["All"],
  "url": "https://example.com",
  "chromeIcon": "https://example.com/favicon.ico",
  "data": {
    "source": "readme"
  }
}
```

### Request Fields

- `title` (required, max 100 chars)
- `message` (required, max 1000 chars)
- `url` (optional, max 2048 chars)
- `chromeIcon` (optional, max 2048 chars)
- `includedSegments` (optional): defaults to `["All"]` when omitted/empty
- `data` (optional): custom key/value payload

### Success Response (`202 Accepted`)

```json
{
  "message": "Notification sent successfully",
  "providerResponse": "{...OneSignal SDK response...}"
}
```

### Error Response Format

All errors are returned in a consistent JSON structure:

```json
{
  "timestamp": "2026-02-22T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/notifications/send",
  "details": [
    "title: title is required"
  ]
}
```

### Common Status Codes

- `400` invalid JSON or validation errors
- `503` missing backend configuration (`APP_ID` or `REST_API_KEY`)
- `502` OneSignal upstream API error
- `500` unexpected server error

## Quick Test (Using `sent.http`)

At the repo root, `sent.http` contains a ready request for:

- `POST http://localhost:8080/api/notifications/send`

You can run it from VS Code REST Client / IntelliJ HTTP Client.

## Process Flow (Request Lifecycle)

This is the runtime flow for `POST /api/notifications/send`:

1. Client sends JSON request to `NotificationController`.
2. Spring deserializes JSON into `NotificationSendRequest`.
3. Bean validation runs (`@Valid` + DTO annotations).
4. If validation fails, `GlobalExceptionHandler` returns `400`.
5. Controller calls `NotificationService`.
6. Service checks backend config:
   - `APP_ID` must be present
   - OneSignal `DefaultApi` bean must be available (requires `REST_API_KEY`)
7. Service builds OneSignal `Notification` object:
   - web browser flags enabled
   - headings/contents from `title` + `message`
   - optional `url`, `chromeIcon`, `data`
   - `includedSegments` defaults to `["All"]`
8. Service calls OneSignal SDK: `api.createNotification(...)`.
9. If OneSignal returns an API error, a custom exception is thrown and mapped to `502`.
10. On success, controller returns `202 Accepted` with `NotificationSendResponse`.

## Key Backend Components

- Controller: `onesignal-server-application-demo/src/main/java/co/istad/onesignal/notification/NotificationController.java`
- Service: `onesignal-server-application-demo/src/main/java/co/istad/onesignal/notification/NotificationServiceImpl.java`
- Request DTO: `onesignal-server-application-demo/src/main/java/co/istad/onesignal/notification/dto/NotificationSendRequest.java`
- Exception handler: `onesignal-server-application-demo/src/main/java/co/istad/onesignal/common/GlobalExceptionHandler.java`
- OneSignal client config: `onesignal-server-application-demo/src/main/java/co/istad/onesignal/config/OneSignalClientConfig.java`



## Frontend

The `front-app` folder contains a Next.js app for web push client-side testing. It is not required to run the backend API.

If you use it, set:

- `NEXT_PUBLIC_ONESIGNAL_APP_ID`


Then run:

```bash
cd front-app
npm install
npm run dev
```
