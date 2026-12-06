# Exercise 04 — Hands-on: Work Queue Implementations

## Objective

Build three experiments using Java 21 and `ThreadPoolExecutor`. Observe how different work queues affect task waiting, thread creation, and rejection.

## Scenario

You are building an order-processing service. Each order takes a few seconds to process. You want to understand how the executor behaves when many orders arrive while worker threads are busy.

Create a reusable `OrderTask` that:

- Implements `Runnable`.
- Accepts an `orderId` in its constructor.
- Prints when processing starts, including the order ID and thread name.
- Sleeps for 5 seconds to simulate processing.
- Prints when processing completes, including the order ID and thread name.
- Handles `InterruptedException` correctly by restoring the interrupt flag.

You may reuse your `OrderTask` from Exercise 03.

## Common executor configuration

Use these settings for all three experiments:

| Setting | Value |
|---|---:|
| Core pool size | 2 |
| Maximum pool size | 4 |
| Keep-alive time | 10 seconds |
| Task count | 10 |
| Task duration | 5 seconds |
| Rejection policy | Default (`AbortPolicy`) |

Submit tasks quickly in a loop. Catch `RejectedExecutionException` so a rejected task does not stop the remaining submissions.

For each experiment:

1. Create a `ThreadPoolExecutor` using the specified queue.
2. Submit 10 order tasks.
3. Print whether each order was accepted or rejected.
4. Print executor metrics after submission.
5. Call `shutdown()`.
6. Wait for termination using `awaitTermination()`.
7. Print the final completed-task count and termination status.

## Part A — `ArrayBlockingQueue`

Create the executor with:

```java
new ArrayBlockingQueue<>(3)
```

### What to observe

- How many tasks begin execution immediately?
- How many tasks wait in the queue?
- What happens when the queue becomes full?
- Does the pool grow beyond its core size?
- At what point are tasks rejected?

Record these metrics:

- Pool size
- Active thread count
- Queue size
- Completed task count
- Largest pool size

## Part B — Bounded `LinkedBlockingQueue`

Create the executor with:

```java
new LinkedBlockingQueue<>(3)
```

Use exactly the same executor settings and task workload as Part A.

### What to observe

- Does its task-acceptance behaviour resemble `ArrayBlockingQueue` when both queues have capacity 3?
- Does the pool grow beyond its core size after the queue becomes full?
- Are tasks rejected when both the queue and maximum pool capacity are exhausted?

Record the same executor metrics.

Compare Part A and Part B. Focus on their executor behaviour when both queues have the same capacity. Do not assume their different internal data structures produce different thread-pool behaviour.

## Part C — `SynchronousQueue`

Create the executor with:

```java
new SynchronousQueue<>()
```

Keep all other settings unchanged.

### What to observe

- Does the queue hold any waiting tasks?
- What happens when both core workers are busy?
- Does the executor create additional workers?
- What happens after the pool reaches four workers?
- How does rejection differ from Parts A and B?

Record the same executor metrics. In particular, observe the queue size.

## Suggested project structure

```text
_04_practice/
    OrderTask.java
    ArrayBlockingQueueDemo.java
    LinkedBlockingQueueDemo.java
    SynchronousQueueDemo.java
```

You may instead use one main class with three separate experiment methods. Keep the task implementation reusable.

## Final comparison

After completing all three parts, fill in your observations:

| Observation | ArrayBlockingQueue (capacity 3) | LinkedBlockingQueue (capacity 3) | SynchronousQueue |
|---|---|---|---|
| Tasks stored while workers are busy | | | |
| Queue capacity | | | |
| Pool grows beyond core size? | | | |
| Tasks rejected? | | | |
| Largest pool size observed | | | |

Answer these questions in your own words:

1. Why can a bounded queue cause the executor to create threads beyond `corePoolSize`?
2. Why does an unbounded `LinkedBlockingQueue` usually prevent the pool from growing beyond `corePoolSize`? You do not need to implement this variant yet.
3. Why can `SynchronousQueue` cause the pool to grow more quickly?
4. If the queue cannot accept a task and the pool is already at `maximumPoolSize`, what happens with the default rejection policy?

## Important notes

- Do not expect the exact same order IDs to be accepted or rejected on every run. Tasks may finish while the submission loop is running.
- Metrics such as active thread count and queue size are snapshots and can change immediately.
- Keep the pool settings and task duration the same to make the comparison meaningful.
- Do not change the rejection policy for this exercise.
- Do not add `Thread.sleep()` to the main submission loop to force a particular result. First observe the natural behaviour.

## Completion checklist

- [ ] Part A: ArrayBlockingQueue
- [ ] Part B: bounded LinkedBlockingQueue
- [ ] Part C: SynchronousQueue
- [ ] Recorded executor metrics for each part
- [ ] Completed the final comparison questions

**When finished:** Share your implementation and observations. We will review each part before moving to the next executor topic.
