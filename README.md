# Producer–Consumer Problem — Java

A Java implementation of the classic producer–consumer synchronization problem using a bounded queue, intrinsic locks, `wait()`, and `notifyAll()`.

## Concepts demonstrated

- Shared mutable state and race-condition prevention
- Bounded-buffer coordination
- Synchronized methods
- Waiting while a condition is not satisfied
- Waking waiting threads with `notifyAll()`
- Multiple producer and consumer threads
- Coordinated shutdown using one stop signal per consumer

## Requirements

- Java Development Kit (JDK 8 or later)

Verify your installation:

```bash
java -version
javac -version
```

## Compile and run

From the repository root:

```bash
javac -d out src/ProducerConsumer.java
java -cp out ProducerConsumer
```

The example starts two producers and two consumers. Each producer publishes a fixed number of items. After both producers finish, the main thread adds one stop signal per consumer and waits for all threads to finish.

## How synchronization works

1. Producers wait while the bounded queue is full.
2. A producer adds an item and calls `notifyAll()`.
3. Consumers wait while the queue is empty.
4. A consumer removes an item and calls `notifyAll()`.
5. After producers finish, the main thread adds a stop signal for each consumer.
6. Each consumer exits when it receives a stop signal.

The condition checks use `while` loops so a thread always rechecks the condition after waking.

## Project structure

```text
ProducerConsumerProblem/
├── src/
│   └── ProducerConsumer.java
└── README.md
```

## Future improvements

- Make buffer capacity and producer/consumer counts configurable.
- Add deterministic tests for full and empty buffer conditions.
- Compare this intrinsic-lock implementation with Java's `BlockingQueue`.

## License

No license has been specified yet. Contact the repository owner before reusing this code.
