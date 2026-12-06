# Java Executor Framework — Work Queue Implementations

## 1. What is a work queue?

A work queue is where a `ThreadPoolExecutor` temporarily stores submitted tasks when its core worker threads are busy.

The queue influences how the executor handles incoming tasks:

- Keep tasks waiting until a worker becomes available.
- Create additional worker threads when the queue cannot accept a task.
- Reject tasks when the queue is full and the maximum pool size has been reached.

The queue is therefore an important part of thread-pool behaviour.

## 2. Where the queue fits in `ThreadPoolExecutor`

When a task is submitted using `execute()` or `submit()`, the executor broadly follows this order:

1. If the number of workers is below `corePoolSize`, try to create a core worker for the task.
2. Otherwise, try to place the task in the work queue.
3. If the queue cannot accept the task, try to create another worker, up to `maximumPoolSize`.
4. If no worker can be created, apply the configured rejection policy.

**Important:** The executor generally tries to queue a task before expanding beyond the core pool size. This is why queue choice affects whether and when the pool grows.

## 3. `ArrayBlockingQueue`

`ArrayBlockingQueue` is a bounded, array-backed blocking queue.

```java
new ArrayBlockingQueue<>(3)
```

- Has a fixed capacity.
- Uses an array internally.
- Tasks wait in the queue when all core workers are busy.
- Once the queue is full, the executor can create workers beyond the core size, up to the maximum.
- If the queue is full and the pool is already at its maximum size, the task is rejected (with the default `AbortPolicy`).

### Example

Suppose the executor is configured with:

- Core pool size: `2`
- Maximum pool size: `4`
- Queue capacity: `3`

If the first two workers are busy:

- The next three tasks can wait in the queue.
- A further task cannot be queued, so the executor may create a third worker.
- Another task may cause it to create a fourth worker.
- If the queue is full and all four workers are busy, additional submissions are rejected.

The exact task IDs accepted or rejected can vary depending on how quickly workers finish while submissions are happening.

## 4. `LinkedBlockingQueue`

`LinkedBlockingQueue` is a linked-node-based blocking queue.

It can be created with a capacity:

```java
new LinkedBlockingQueue<>(3)
```

Or without an explicit capacity:

```java
new LinkedBlockingQueue<>()
```

### Bounded `LinkedBlockingQueue`

When created with a capacity, it behaves similarly to a bounded `ArrayBlockingQueue` from the executor's perspective:

- Tasks can wait in the queue up to the configured capacity.
- Once full, the executor can expand beyond the core pool size.
- If the maximum pool size is reached and the queue remains full, new tasks are rejected.

For a fair comparison with `ArrayBlockingQueue`, use the same capacity in both experiments.

### Default `LinkedBlockingQueue`

When created without a capacity, its capacity is effectively very large (`Integer.MAX_VALUE`).

Consequences:

- Tasks are normally queued after the core workers become busy.
- The queue is unlikely to become full under ordinary workloads.
- The executor therefore usually has little reason to grow beyond `corePoolSize`.
- A large backlog can consume substantial memory.

**Key point:** An unbounded queue can make `maximumPoolSize` largely ineffective during normal task submission, because tasks keep entering the queue instead of triggering additional worker creation.

## 5. `SynchronousQueue`

`SynchronousQueue` is a special queue with **zero storage capacity**.

```java
new SynchronousQueue<>()
```

It does not hold tasks for later processing. A submitted task must be handed directly to a worker that is ready to receive it.

With a `ThreadPoolExecutor`:

- If a worker can immediately receive the task, the handoff succeeds.
- If no worker is available, the executor may create another worker, up to `maximumPoolSize`.
- If the pool is already at its maximum and no worker can accept the task, the task is rejected under `AbortPolicy`.

This queue can cause the pool to grow quickly because tasks cannot accumulate in a waiting queue.

## 6. Comparison

| Feature | `ArrayBlockingQueue` | Bounded `LinkedBlockingQueue` | `SynchronousQueue` |
|---|---|---|---|
| Internal structure | Array | Linked nodes | Direct handoff |
| Stores waiting tasks | Yes | Yes | No |
| Capacity | Fixed | Fixed when specified | Zero |
| Tasks can wait in queue | Yes | Yes | No |
| Can trigger growth beyond core pool size | When full | When full | When no worker can accept the task |
| Main consideration | Fixed capacity | Capacity can be bounded or effectively unbounded | No task backlog is stored |

## 7. How queue choice changes pool behaviour

Use the same pool settings and workload, then change only the queue:

```text
corePoolSize = 2
maximumPoolSize = 4
keepAliveTime = 10 seconds
```

- With a bounded queue of capacity 3, two tasks can run, three can wait, and later tasks can trigger extra workers.
- With an unbounded `LinkedBlockingQueue`, tasks generally keep waiting in the queue rather than causing the pool to grow beyond two core workers.
- With a `SynchronousQueue`, tasks cannot wait in the queue, so the executor tries to hand them off or create additional workers.

The queue is not just a storage choice. It affects concurrency, pool growth, waiting time, and rejection.

## 8. Practical guidelines

- Use a bounded queue when you want to limit how many tasks can wait and help protect the application from an unlimited backlog.
- Consider an unbounded queue only when its backlog and memory implications are understood and acceptable.
- Consider `SynchronousQueue` when direct handoff is desired and tasks should not accumulate in a waiting queue.
- Choose queue capacity based on workload, acceptable waiting time, memory limits, and the consequences of rejecting tasks.

There is no universally best queue. The right choice depends on the workload and the application's requirements.

## 9. Important observations for the hands-on exercise

When comparing queues, keep these settings the same:

- `corePoolSize`
- `maximumPoolSize`
- `keepAliveTime`
- Task implementation and task duration
- Number and speed of task submissions
- Rejection policy

Change only the queue implementation so that the effect is easier to observe.

Useful metrics:

- `getPoolSize()` — current number of worker threads.
- `getActiveCount()` — approximate number of threads actively executing tasks.
- `getQueue().size()` — number of tasks currently waiting in the queue.
- `getCompletedTaskCount()` — approximate number of completed tasks.
- `getLargestPoolSize()` — largest number of workers that have existed simultaneously.

Metrics are snapshots and can change while tasks are running. Exact values and the task IDs accepted or rejected may vary between runs because thread scheduling and task completion are concurrent.

## 10. Quick recap

- `ArrayBlockingQueue`: bounded, array-backed queue.
- `LinkedBlockingQueue`: linked queue; can be bounded or effectively unbounded.
- `SynchronousQueue`: zero-capacity queue that performs direct handoff.
- A bounded queue fills before the executor normally expands beyond its core pool size.
- An unbounded queue can prevent normal pool expansion beyond the core size.
- A `SynchronousQueue` does not store tasks; it encourages handoff or worker creation.
- If the queue cannot accept a task and the pool cannot grow further, the rejection policy is applied.

**Next hands-on topic:** Compare these queue implementations using the same `ThreadPoolExecutor` configuration and workload.
