# Contributing

Thanks for helping improve GentleMinutes.

## Development

1. Do not commit secrets, recordings, transcripts, keystores, or local config.
2. Run unit tests before submitting changes:

```bash
./gradlew.bat testDebugUnitTest --no-daemon
```

3. Build the debug APK:

```bash
./gradlew.bat assembleDebug --no-daemon
```

## Code style

- Prefer small focused Kotlin files.
- Keep UI state immutable.
- Handle provider and storage errors explicitly.
- Do not log API keys, request signatures, audio content, transcripts, or LLM prompts in release builds.
