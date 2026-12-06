# Java Executor Framework — ThreadPoolExecutor Configuration

**Topic:** ThreadPoolExecutor configuration and execution behaviour  
**Java version:** Java 21  
**Related practice:** Exercise 03 — Configure a ThreadPoolExecutor

## 1. What is ThreadPoolExecutor?

`ThreadPoolExecutor` is a concrete implementation of `ExecutorService`. It manages reusable worker threads and a queue of tasks waiting to be executed.

It manages worker creation and reuse, task queueing, pool expansion, rejection, idle worker timeout, and executor shutdown.

## 2. Constructor parameters

```java
ThreadPoolExecutor executor = new ThreadPoolExecutor(
        corePoolSize,
        maximumPoolSize,
        keepAliveTime,
        timeUnit,
        workQueue
);
```

| Parameter | Meaning |
|---|---|
| `corePoolSize` | Number of core workers the pool aims to keep available |
| `maximumPoolSize` | Maximum number of workers the pool can have |
| `keepAliveTime` | How long an eligible idle worker waits for another task before terminating |
| `timeUnit` | Unit for the keep-alive duration |
| `workQueue` | Queue holding tasks waiting for a worker |

This five-argument constructor uses the default rejection handler, `AbortPolicy`.

## 3. Task acceptance algorithm

When `execute(task)` is called, `ThreadPoolExecutor` follows this order:

```text
                    New task submitted
                            |
                            v
             Are workers fewer than core?
                     /             \
                   Yes              No
                    |                |
                    v                v
             Create a worker     Try to add task
             for this task        to the queue
                                      |
                              Was task queued?
                                /       \
                              Yes        No
                               |          |
                               v          v
                           Accepted   Are workers fewer
                                      than maximum?
                                       /       \
                                     Yes        No
                                      |          |
                                      v          v
                               Create another  Reject task
                                  worker
```

In simple terms:
1. If the number of workers is below the core size, create a worker for the task.
2. Otherwise, try to put the task in the queue.
3. If the queue is full, create another worker if the pool is below its maximum size.
4. If the queue is full and the pool is already at maximum size, invoke the rejection handler.
5. A worker that finishes its current task can take another task from the queue.

## 4. Exercise 03 configuration

```java
ThreadPoolExecutor executor = new ThreadPoolExecutor(
        2,                          // Core pool size
        4,                          // Maximum pool size
        10,                         // Keep-alive time
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(3) // Queue capacity
);
```

| Setting | Value |
|---|---:|
| Core pool size | 2 |
| Maximum pool size | 4 |
| Keep-alive time | 10 seconds |
| Queue type | `ArrayBlockingQueue` |
| Queue capacity | 3 |
| Rejection handler | Default `AbortPolicy` |

### Expected saturation sequence

Assuming workers remain busy while submissions happen:

| Submission | Expected action |
|---|---|
| Task 1 | Starts on core worker 1 |
| Task 2 | Starts on core worker 2 |
| Task 3 | Added to queue |
| Task 4 | Added to queue |
| Task 5 | Added to queue |
| Task 6 | Creates worker 3 |
| Task 7 | Creates worker 4 |
| Task 8 onward | Rejected while all workers are busy and queue is full |

In this saturated state, up to **7 tasks can be accepted at once**: 4 executing and 3 waiting.

This does not guarantee that exactly the first seven submissions are accepted in every run. If a worker finishes while submissions are still happening, it can take a queued task and free capacity. Thread scheduling and timing affect the observed result.

## 5. Core pool size vs maximum pool size

### `corePoolSize`
- The executor creates core workers as tasks arrive, until it reaches the core size.
- Core workers normally remain alive when idle.
- By default, core workers do not time out.

### `maximumPoolSize`
- Sets the upper limit on the number of worker threads.
- The executor grows beyond the core size only when the work queue cannot accept another task.
- It does not immediately create the maximum number of workers.

For core size 2 and maximum size 4:
- The first two tasks can cause two workers to be created.
- Further tasks are queued while the queue has room.
- If the queue is full, workers 3 and 4 may be created.
- If the queue is full and all four workers exist, another task is rejected.

## 6. Keep-alive time

`keepAliveTime` controls how long an eligible idle worker waits for another task before terminating.

By default:
- Extra workers above `corePoolSize` can time out.
- Core workers remain alive while idle.
- The timeout is a continuous idle wait. If a worker takes another task, its idle wait starts again after that task finishes.

For this exercise, the core size is 2, maximum size is 4 and keep-alive is 10 seconds. If the pool has four workers and the workload finishes, the two extra workers can terminate after being idle for the configured period. The two core workers normally remain.

Core workers can also be allowed to time out using `allowCoreThreadTimeOut(true)`, provided the keep-alive time is positive.

## 7. Work queue: ArrayBlockingQueue

`ArrayBlockingQueue` is a bounded, array-backed blocking queue.

```java
BlockingQueue<Runnable> queue = new ArrayBlockingQueue<>(3);
```

This queue can hold at most three waiting tasks.

When it is full:
- A normal `offer()` returns `false`.
- `ThreadPoolExecutor` tries to create another worker if it has not reached its maximum size.
- If it cannot create another worker, it invokes the rejection handler.

The queue capacity counts waiting tasks. It does not include tasks already being executed by workers.

## 8. Rejection handling

The five-argument constructor used in the exercise installs the default rejection handler: `AbortPolicy`.

When the executor is shut down, or when it cannot accept another task because the pool and queue are saturated, `AbortPolicy` throws `RejectedExecutionException`.

```java
try {
    executor.execute(new OrderTask(orderId));
} catch (RejectedExecutionException e) {
    System.out.println("Order " + orderId + " was rejected");
}
```

Handling the exception lets the application continue submitting later tasks instead of allowing the exception to terminate the submission loop.

Other built-in handlers, covered in a later exercise:
- `CallerRunsPolicy`
- `DiscardPolicy`
- `DiscardOldestPolicy`

## 9. Monitoring executor metrics

| Method | Meaning |
|---|---|
| `getPoolSize()` | Approximate current number of worker threads |
| `getActiveCount()` | Approximate number of workers actively executing tasks |
| `getQueue().size()` | Number of tasks currently waiting in the queue |
| `getCompletedTaskCount()` | Approximate number of tasks that have completed |
| `getTaskCount()` | Approximate total number of tasks scheduled for execution |
| `getLargestPoolSize()` | Largest number of workers that have existed simultaneously |

Example:

```java
System.out.println("Pool Size       : " + executor.getPoolSize());
System.out.println("Active Threads  : " + executor.getActiveCount());
System.out.println("Queue Size      : " + executor.getQueue().size());
System.out.println("Completed Tasks : " + executor.getCompletedTaskCount());
```

These metrics are useful for observing and diagnosing pool behaviour. Some are approximate and change while tasks are running, so a single snapshot is not a complete history of the executor.

## 10. Graceful shutdown and termination

### `shutdown()`
- Initiates an orderly shutdown.
- Stops accepting new tasks.
- Allows previously accepted tasks to execute.
- Does not wait for tasks to finish.

### `awaitTermination(timeout, unit)`
- Makes the calling thread wait for the executor to terminate, up to the specified timeout.
- Returns `true` if the executor terminated within the timeout.
- Returns `false` if the timeout elapsed before termination.
- Does not initiate shutdown by itself.

### `shutdownNow()`
- Attempts to interrupt tasks that are currently executing.
- Returns tasks that were waiting in the queue and never started.
- Does not guarantee that running tasks stop; tasks need to respond to interruption.

### Common shutdown sequence

```java
executor.shutdown();

try {
    if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
        executor.shutdownNow();
    }
} catch (InterruptedException e) {
    executor.shutdownNow();
    Thread.currentThread().interrupt();
}
```

If `shutdownNow()` is called, termination may still be in progress. `isTerminated()` is not guaranteed to become `true` immediately.

## 11. Interruption in a task

A task using an interruptible operation such as `Thread.sleep()` may receive `InterruptedException`.

A common pattern when the task cannot meaningfully handle the interruption itself is to restore the interrupted status:

```java
try {
    Thread.sleep(5000);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

Restoring the flag preserves the interruption signal for code higher in the call stack. Interruption is cooperative; it does not forcibly kill a thread.

## 12. Key takeaways

- `ThreadPoolExecutor` manages reusable worker threads and a work queue.
- Core workers are created before tasks are queued.
- Once the core size is reached, new tasks are queued.
- If the queue is full, the pool can grow up to its maximum size.
- If the pool is at maximum size and the queue is full, the rejection handler is invoked.
- Queue capacity counts waiting tasks, not running tasks.
- By default, extra workers above the core size can terminate after the keep-alive period.
- `shutdown()` initiates graceful shutdown; `awaitTermination()` waits; `shutdownNow()` attempts interruption.
- Executor metrics are useful, but several are approximate snapshots.

## 13. Exercise 03 recap

In the order-processing application, you:
- Created a `ThreadPoolExecutor` directly.
- Configured two core workers and a maximum of four workers.
- Used an `ArrayBlockingQueue` with capacity three.
- Submitted ten order-processing tasks.
- Handled rejected submissions.
- Printed pool and queue metrics.
- Initiated graceful shutdown and waited for termination.

**Next topic:** Work queue implementations — compare `ArrayBlockingQueue`, `LinkedBlockingQueue` and `SynchronousQueue`.
