# Exercise 03 — Configure a ThreadPoolExecutor

**Module:** Java Executor Framework  
**Language:** Java 21  
**Type:** Hands-on problem statement  
**Status:** Not started

## Scenario: Order Processing System

Imagine your e-commerce application receives multiple orders simultaneously. You need to configure a Java thread pool to process these orders and observe how the executor manages workers, queued tasks and overload.

## 1. Thread pool configuration

Create a `ThreadPoolExecutor` with the following configuration:

| Parameter | Value |
|---|---:|
| Core pool size | 2 |
| Maximum pool size | 4 |
| Keep-alive time | 10 seconds |
| Work queue | `ArrayBlockingQueue` |
| Queue capacity | 3 |
| Task execution time | 5 seconds |
| Rejection policy | Default (`AbortPolicy`) |

## 2. Requirements

### Task 1 — Create the order-processing task

Create an `OrderTask` that:

- Implements `Runnable`.
- Accepts an order ID through its constructor.
- Simulates order processing for 5 seconds.
- Prints the order ID.
- Prints the executing thread name.
- Prints task start and completion messages.

### Task 2 — Configure the executor

- Create a `ThreadPoolExecutor` using the configuration above.
- Use an `ArrayBlockingQueue` with capacity 3.
- Use the default rejection policy.
- Keep the executor configuration separate from the task implementation.

### Task 3 — Submit orders

Submit 10 orders almost simultaneously.

Example order IDs:

```text
101, 102, 103, 104, 105, 106, 107, 108, 109, 110
```

Handle task rejection so the application can report which submissions were rejected.

### Task 4 — Observe thread-pool behaviour

Print useful executor metrics while tasks are being processed:

- Current pool size.
- Number of active threads.
- Number of tasks waiting in the queue.
- Number of completed tasks.

You may print these metrics after submissions and periodically while tasks are running.

### Task 5 — Observe worker termination

After submitting all orders:

- Initiate graceful shutdown.
- Observe what happens to extra worker threads after they become idle.
- Wait for the executor to terminate.
- Print a final message after termination.

## 3. Questions to answer from your observations

1. Why are the first two tasks assigned to workers immediately?
2. Why do the next three tasks enter the queue?
3. Why does the executor create additional workers after the queue becomes full?
4. What happens when all four workers are busy and the queue is full?
5. What happens to extra workers after they become idle?
6. Does graceful shutdown interrupt currently executing tasks?
7. Can the order in which tasks start or finish be guaranteed?

## 4. Suggested project structure

```text
executorFramework/
└── _03_threadPoolExecutor/
    ├── OrderTask.java
    └── OrderMain.java
```

You may add helper classes if you find them useful.

## 5. Completion criteria

Your implementation should demonstrate:

- Core worker creation.
- Task queueing.
- Pool expansion up to the maximum size.
- Task rejection when the executor is saturated.
- Worker thread reuse.
- Keep-alive behaviour for extra workers.
- Graceful shutdown and termination.

## Notes

- Do not assume a fixed task execution order. Thread scheduling is nondeterministic.
- The first tasks may start before all ten submissions are complete. Use task duration and suitable observation points to make the pool behaviour visible.
- Do not use `Executors.newFixedThreadPool()` for this exercise. The objective is to configure `ThreadPoolExecutor` directly.
- This file contains requirements only. Implement the solution independently and share your code for review.
