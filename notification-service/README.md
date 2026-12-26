# Notification Service — Java 18 / Maven

A small in-memory machine-coding practice project. It demonstrates subscriptions, per-client notification preferences, idempotency, one delivery per eligible channel, channel-specific message rendering, sender selection, and basic retry handling.

## Run in IntelliJ IDEA
1. Unzip the project.
2. IntelliJ IDEA → **File → Open** → select the `notification-service` folder (the one containing `pom.xml`).
3. Choose JDK 18 (JDK 17+ also works for this code) and allow Maven to import the project.
4. Open `src/main/java/com/example/notification/Main.java`.
5. Click the green Run icon beside `main()`.

Or run from the project directory:

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass=com.example.notification.Main
```

If `mvn exec:java` is not configured in your local Maven setup, use IntelliJ's Run button, or run:

```bash
mvn clean package
java -cp target/classes com.example.notification.Main
```

## Notes / intentional limitations
- All repositories and user data are in memory; restarting the program clears them.
- Provider senders are simulated with console output; no real email/SMS/push is sent.
- The sample senders always succeed. Retry logic is present, but to observe retries, temporarily make a sender return `SendResult.failure("temporary provider error")`.
- Preferences are explicit: no configured preference means no eligible channels.
- A duplicate idempotency key is detected before a second notification is created.
- This is a learning implementation, not production-ready distributed notification infrastructure.
