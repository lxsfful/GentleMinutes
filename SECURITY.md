# Security Policy

GentleMinutes handles sensitive audio, transcript, and provider credentials.

## Supported versions

The current MVP branch receives security fixes.

## Secret handling

- Never commit provider keys.
- Runtime credentials are encrypted with Android Keystore-backed AES-GCM.
- `local.properties`, `.env`, `secrets.properties`, keystores, and recording files are ignored by git.

## Reporting vulnerabilities

Open a private security advisory or contact the repository owner before publishing details.

## High-risk areas

- iFlytek request signing and upload handling
- MiniMax authorization headers and transcript submission
- local audio deletion and retention
- Android Keystore credential storage
