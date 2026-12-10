# Bloom Filter Payment Service

## Overview

A Java Spring Boot payment processing application that uses a custom Bloom Filter to efficiently check whether a transaction ID may already exist.

The Bloom Filter reduces unnecessary database existence lookups while the database remains the final authority for duplicate prevention.

## Technology Stack

- Java 17
- Spring Boot
- Maven
- Spring Data JPA
- H2 Database
- JUnit 5
- REST APIs

## Features

- Custom Bloom Filter implementation from scratch.
- Configurable bit array size and hash function count.
- Add and check transaction IDs.
- Handles duplicate transaction IDs.
- Payment creation and retrieval REST APIs.
- Request validation and global exception handling.
- Database primary key for duplicate protection.
- Unit tests for Bloom Filter and payment service.
- Concurrent duplicate request testing.

## REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments` | Create a payment |
| GET | `/api/payments/{transactionId}` | Retrieve payment details |
| GET | `/api/bloom-filter/check/{transactionId}` | Check transaction in Bloom Filter |

## Sample Payment Request

```json
{
  "transactionId": "TXN1001",
  "amount": 1500.00,
  "currency": "INR"
}
```

## Sample Successful Response

```json
{
  "transactionId": "TXN1001",
  "status": "SUCCESS",
  "message": "Payment processed successfully",
  "amount": 1500.00,
  "currency": "INR"
}
```

## Bloom Filter Configuration

The application is configured for:

- Expected transactions: 1,000,000
- Desired false-positive probability: 1%
- Bit array size: 9,585,059 bits
- Number of hash functions: 7
- Approximate memory: 1.14 MiB

### Formulas

Optimal bit array size:

m = -(n × ln(p)) / (ln(2))²

Optimal number of hash functions:

k = (m / n) × ln(2)

Where:
- n = expected number of elements
- p = desired false-positive probability
- m = bit array size
- k = number of hash functions

## Hashing Strategy

The Bloom Filter uses double hashing based on two hash values.

The generated bit positions are calculated using:

index(i) = (h1 + i × h2) mod m

This avoids requiring multiple completely independent hash implementations.

## False Positives and False Negatives

- False positive: The Bloom Filter may indicate that a transaction exists when it does not. The database is checked to confirm.
- False negative: A correctly inserted transaction should never be reported as absent, provided the filter has not lost its state.

The Bloom Filter is not used as the final duplicate-payment authority.

## Thread Safety and Duplicate Protection

- Bloom Filter operations use synchronization.
- Payment processing is synchronized within a single application instance.
- The transaction ID is the database primary key.
- The database provides the final uniqueness guarantee, including across multiple application instances.

For distributed production deployments, a shared solution such as RedisBloom can be used, with filter synchronization or rebuilding from the database.

## Complexity

- Add operation: O(k)
- Might-contain operation: O(k)
- Space complexity: O(m)

Where k is the number of hash functions and m is the bit array size.

## Running the Application

### Requirements

- Java 17 or later
- Maven

### Run using Maven

```bash
./mvnw spring-boot:run
```

### Build the JAR

```bash
./mvnw clean package
```

### Run the JAR

```bash
java -jar target/payment-service-0.0.1-SNAPSHOT.jar
```

The application runs on:

http://localhost:8091

## H2 Database Console

URL:

http://localhost:8091/h2-console

JDBC URL:

jdbc:h2:mem:paymentdb

Username: `sa`

Password: Leave empty.

## Running Tests

```bash
./mvnw test
```

The project includes tests for Bloom Filter operations, payment processing, duplicate transactions, and concurrent requests.

## Future Improvements

- Use RedisBloom for a shared distributed Bloom Filter.
- Persist or rebuild Bloom Filter state after application restart.
- Add monitoring for false-positive rates and filter saturation.
- Integrate with a real payment gateway for actual payment processing.

