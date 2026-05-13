# `lipsync-conversion-api`

Quarkus 3 + Java 17 version of the lipsync conversion microservice. The service accepts WAV uploads, runs Rhubarb Lip Sync, exposes progress events over SSE, serves a small static frontend, and can proxy transcription requests to a Whisper-compatible ASR service.

## Local build

```sh
export JAVA_HOME=/Users/franskramer/Library/Java/JavaVirtualMachines/temurin-17.0.13/Contents/Home
./gradlew clean build
```

The service runs on `http://localhost:9280`.

## Local dev mode

Quarkus Gradle equivalent of `mvn quarkus:dev -Ddebug=5006 -Dquarkus.http.port=9180`:

```sh
export JAVA_HOME=/Users/franskramer/Library/Java/JavaVirtualMachines/temurin-17.0.13/Contents/Home
./gradlew --console=plain quarkusDev -Ddebug=5006 -Dquarkus.http.port=9180
```

## Local endpoints

- Frontend: `http://localhost:9280/`
- Swagger UI: `http://localhost:9280/swagger-ui`
- OpenAPI document: `http://localhost:9280/q/openapi`

## Docker image

Build the Quarkus app first, then build the image:

```sh
export JAVA_HOME=/Users/franskramer/Library/Java/JavaVirtualMachines/temurin-17.0.13/Contents/Home
./gradlew clean build
docker build --no-cache -t franzzle/lipsync-conversion-api:0.1.1 .
```

For ARM64:

```sh
export JAVA_HOME=/Users/franskramer/Library/Java/JavaVirtualMachines/temurin-17.0.13/Contents/Home
./gradlew clean build
docker buildx create --use
docker buildx build --platform linux/arm64 --load -t franzzle/lipsync-conversion-api:0.1.1 -f DockerfileM1 .
```

## Docker Compose

```sh
export JAVA_HOME=/Users/franskramer/Library/Java/JavaVirtualMachines/temurin-17.0.13/Contents/Home
./gradlew clean build
docker compose up --build lipsync
```

The compose file exposes the Quarkus service on port `9280` and the optional Whisper container on port `9000`.

## Whisper / ASR dependency

```sh
docker run -d -p 9000:9000 -e ASR_MODEL=base onerahmet/openai-whisper-asr-webservice:latest
```

Default ASR URL:

```properties
speech.recognition.api.url=http://localhost:9000/asr
```
