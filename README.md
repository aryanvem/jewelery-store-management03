# StockGuard

A Java inventory reservation engine that allocates, releases and fulfills stock while maintaining a non-negative inventory balance.

[Interactive demo](https://stockguard-portfolio.vercel.app/) · [Java implementation](portfolio-stockguard/StockGuard.java) · [Test harness](portfolio-stockguard/StockGuardTest.java)

## Implementation

Java 17 · Data structures and algorithms · Object-oriented programming · Concurrency

- HashMap tracks available inventory; LinkedHashMap maintains a reservation ledger.
- Average O(1) stock lookup, request-ID lookup and reservation updates.
- Repeated reservation IDs return the existing result for an identical request; conflicting payloads are rejected.
- Models HELD, RELEASED and FULFILLED states with synchronized inventory updates.

## Tests

The test harness checks insufficient inventory, invalid quantities, duplicate requests, release and fulfillment. It submits 50 competing tasks against 20 stock units and asserts that exactly 20 succeed and the final available balance is zero.

## Run locally

Requires JDK 17 or later. No external dependencies.

```sh
cd portfolio-stockguard
javac StockGuard.java StockGuardTest.java
java StockGuardTest
```

## Project structure

```text
README.md
.gitignore
portfolio-stockguard/
  StockGuard.java
  StockGuardTest.java
```

## Design boundaries

The Java engine stores data in memory and synchronizes operations within one JVM. Shared persistence, payments and distributed transactions are not implemented. The interactive Vercel demo is a separate Node.js implementation with browser-local state, not a deployment of the Java engine. The portfolio implementation was developed with AI assistance and is intended for learning and further development.
