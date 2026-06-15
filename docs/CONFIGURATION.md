# Configuration

Credentials are entered in the Android app Settings screen.

## iFlytek

For standard recording transcription, configure:

- App ID
- Secret Key

The API Key and API Secret fields are kept for faster transcription products that use HMAC-SHA256 authorization.

## MiniMax

Configure:

- API Key
- Model, default `MiniMax-M3`

The app calls:

```text
POST https://api.minimaxi.com/v1/chat/completions
Authorization: Bearer <MINIMAX_API_KEY>
```

## Repository rules

Do not place real keys in source files, README examples, screenshots, issues, or commits.
