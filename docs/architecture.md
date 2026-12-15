# Architecture

## Components

### Vela watch app

The Xiaomi Smart Band 10 runs the Vela Quick App. It owns the compact UI, problem ID input, request status, result navigation and local reading cache.

The watch does not call Luogu or LiteLLM directly. It sends structured messages to the paired Android companion app through system.interconnect.

### Android companion app

The Android app is the network and orchestration layer. Planned responsibilities:

- Receive a problem ID from the watch.
- Fetch the problem statement and optional public solutions.
- Load the user's selected prompt template.
- Call the configured LiteLLM OpenAI-compatible endpoint.
- Return result sections to the watch.
- Cache completed results locally and retry interrupted transfers.

### External services

- Luogu: problem statement and optional public solution sources.
- LiteLLM: model routing through the user's existing gateway.

## Message flow

Initial communication proof:

1. Watch sends the UTF-8 string HELLO.
2. Android receives HELLO and replies WORLD.
3. Watch displays WORLD and marks the round trip successful.

Planned application protocol (JSON objects, versioned):

- problem.request: requestId, problemId, mode.
- problem.progress: requestId, stage, message.
- problem.result.header: requestId, title, sectionCount, totalBytes.
- problem.result.chunk: requestId, sectionId, sequence, text.
- problem.result.complete: requestId, checksum.
- problem.error: requestId, code, message.

Large answers must be chunked. The watch should acknowledge chunks and the phone should retry missing chunks. The first milestone deliberately uses tiny HELLO / WORLD messages only.

## Data and credential flow

The Android app makes HTTPS requests. The watch receives only rendered problem/result data and never receives LiteLLM credentials. The Android app should store user settings locally and avoid logging API keys or full authorization headers.
