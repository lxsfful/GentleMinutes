# Privacy

GentleMinutes is designed around explicit user action.

## Local data

- Audio recordings are stored in app-private internal storage.
- Recording metadata, transcripts, and generated minutes are stored in the app database.
- Android backups are disabled in the manifest for the MVP.

## Remote processing

GentleMinutes does not upload automatically.

- **Transcribe** uploads the selected audio file to iFlytek.
- **Minutes** sends transcript text to MiniMax.
- Audio is not sent to MiniMax by this app.

Provider processing is governed by the provider account and terms you use.

## Consent

Meetings may include private or regulated information. You are responsible for getting consent and complying with local recording laws before using the app.

## Deletion

Deleting a recording removes local metadata, transcript, generated minutes, and the app-private audio file.
