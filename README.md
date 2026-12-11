# Android Challenge

Android client for the `Greeter.SayHello` gRPC service, built with MVVM.

## Stack

- Java 17, Material 3, AppCompat
- gRPC lite (OkHttp) + Protocol Buffers
- Lifecycle ViewModel / LiveData
- Gradle 8.14.5, AGP 8.12.3
- compileSdk 36, targetSdk 35, minSdk 33

## Run

1. Use JDK 17–21.
2. Start the server: `./gradlew :server:run` (plaintext, port `50051`).
3. Forward the port to the emulator: `adb reverse tcp:50051 tcp:50051`
4. Run the `app` module on an emulator or device.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```
