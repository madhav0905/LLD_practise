# Stock Matching Engine — Java 18

In-memory interview-practice implementation: per-stock order books, price-time priority, partial fills, trades, cancellation, +/-20% reference-price band, and per-stock locking.

Assumptions: limit orders only; execution at resting order price; reference price is configured and static; repositories are in-memory. Wallet, portfolio, settlement, market orders, distributed processing, and TreeMap variant are intentionally left as follow-up exercises.

Run tests with `mvn test`. Run demo with `mvn -q -DskipTests package` then `java -cp target/classes com.example.matching.Demo`. Requires JDK 18+ and Maven.
