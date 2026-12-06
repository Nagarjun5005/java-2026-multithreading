# Java Executor Framework — Complete Hands-on Roadmap

**Language:** Java 21  
**Goal:** Understand the Executor Framework by implementing focused exercises.  
**Rule:** These are problem statements only. No solution code is included.

## Our learning workflow

For each exercise:
1. Read the problem statement and clarify the requirements.
2. Ask for a hint only if you need one.
3. Implement it yourself.
4. Share your code for review.
5. Understand any corrections before moving on.

We will work strictly one exercise at a time. We will not jump ahead or turn this into theory-only learning.

## Roadmap

| # | Topic | Exercise | Status |
|---:|---|---|---|
| 01 | `Executor` abstraction | Run the same task using different Executor strategies | Completed |
| 02 | Basic thread pool | Build a fixed worker pool with a task queue | Completed |
| 03 | `ThreadPoolExecutor` configuration | Experiment with core size, max size, queue capacity and keep-alive | Next |
| 04 | Work queues | Compare `ArrayBlockingQueue`, `LinkedBlockingQueue`, `SynchronousQueue` | Planned |
| 05 | `ThreadFactory` | Create named worker threads | Planned |
| 06 | Rejection handling | Experiment with all four built-in rejection policies | Planned |
| 07 | Executor lifecycle | Graceful shutdown, forced shutdown and termination waiting | Planned |
| 08 | `execute()` vs `submit()` | Compare task submission and exception behaviour | Planned |
| 09 | `Callable` and `Future` | Run tasks that return results | Planned |
| 10 | Future timeout and cancellation | Use timed `get()`, cancellation and state checks | Planned |
| 11 | `invokeAll()` and `invokeAny()` | Execute groups of Callable tasks | Planned |
| 12 | Scheduled execution | Schedule a one-time delayed task | Planned |
| 13 | Fixed rate vs fixed delay | Build and compare recurring jobs | Planned |
| 14 | Fork/Join | Divide a large calculation into smaller tasks | Planned |
| 15 | Work stealing | Observe task distribution in `ForkJoinPool` | Planned |
| 16 | CompletableFuture basics | Create and process asynchronous results | Planned |
| 17 | Combining CompletableFutures | Combine independent and dependent backend calls | Planned |
| 18 | Async error handling | Handle failures and timeouts in async workflows | Planned |
| 19 | Executor selection and sizing | Compare CPU-bound and I/O-bound workloads | Planned |
| 20 | Final integration project | Build a small asynchronous order-processing application | Planned |

---

# Detailed problem statements

## 01 — The Executor abstraction

**Status: Completed**

### Scenario
An order application processes order-confirmation tasks. The application should not need to know whether a task runs on the calling thread or a newly created thread.

### Requirements
- Create a `Runnable` task representing order confirmation.
- Create an Executor implementation that runs the task directly on the calling thread.
- Create another Executor implementation that starts a new thread for each task.
- Submit tasks through the `Executor` interface, not through concrete implementation types.
- Print the order identifier and executing thread name.

### Learning goals
Understand the purpose of `Executor`, separation of task from execution strategy, and how different implementations can sit behind the same interface.

---

## 02 — Build a simple thread pool

**Status: Completed**

### Scenario
The order application receives many confirmation tasks. Creating a new thread for every order is undesirable, so build a small pool that reuses a fixed number of workers.

### Requirements
- Create a custom class implementing `Executor`.
- Accept the pool size through its constructor.
- Start a fixed number of worker threads when the pool is created.
- Maintain a thread-safe queue of submitted tasks.
- Make `execute()` add tasks to the queue.
- Make workers wait when the queue is empty.
- Make workers repeatedly take and execute tasks.
- Demonstrate that the same workers process multiple tasks.
- Add a basic shutdown mechanism so workers finish queued work and then exit.
- Allow the main thread to wait until all workers terminate.

### Learning goals
Understand worker reuse, blocking queues, producer-consumer behaviour, worker loops and basic graceful shutdown.

---

## 03 — Configure a ThreadPoolExecutor

**Topic:** `corePoolSize`, `maximumPoolSize`, `keepAliveTime`, queue capacity

### Scenario
The order service now uses Java's built-in `ThreadPoolExecutor`. You need to observe how it responds as workload increases.

### Requirements
- Create a `ThreadPoolExecutor` with core size 2, maximum size 4, keep-alive 10 seconds and a bounded queue of capacity 3.
- Submit tasks that take a few seconds to complete.
- Print each task's start time, finish time and thread name.
- Submit enough tasks to make the pool grow beyond its core size.
- Observe when tasks are queued and when extra workers are created.
- After the workload completes, observe what happens to extra idle workers.
- Print pool size, active count and queue size at useful points.

### Learning goals
Understand the task acceptance algorithm, core versus maximum size, how queue capacity affects pool growth, and when keep-alive applies.

---

## 04 — Compare work queue implementations

**Topic:** `ArrayBlockingQueue`, `LinkedBlockingQueue`, `SynchronousQueue`

### Scenario
Different order-service workloads may need different queue behaviour. Compare how queue choice changes the behaviour of an otherwise similar pool.

### Requirements
- Create separate demonstrations using each of the three queue types.
- Use comparable `ThreadPoolExecutor` configurations and the same task type.
- Submit tasks while workers are busy.
- Observe whether tasks wait in a queue or cause additional workers to be created.
- Record queue size and pool size during execution.
- Observe what happens when the pool reaches its maximum size.
- Summarise the differences you observe.

### Learning goals
Understand bounded versus unbounded queues, direct handoff, and how queue choice affects thread creation and task acceptance.

---

## 05 — Custom ThreadFactory

**Topic:** Creating and configuring worker threads

### Scenario
Your backend has multiple background executors. Generic thread names make it difficult to identify which executor is processing a task in logs.

### Requirements
- Create a class implementing `ThreadFactory`.
- Give each created thread a meaningful name with a unique sequence number.
- Configure a `ThreadPoolExecutor` to use this factory.
- Submit multiple tasks and print the executing thread name.
- Demonstrate worker reuse.
- Optionally experiment with daemon status and an uncaught-exception handler.

### Learning goals
Understand the responsibility of `ThreadFactory` and why thread naming helps debugging.

---

## 06 — Rejection policies

**Topic:** `RejectedExecutionHandler`

### Scenario
The order service has limited capacity. When all workers are busy and the queue is full, the application needs a defined response to new tasks.

### Requirements
- Create a small pool with a bounded queue.
- Use tasks that take long enough to make saturation observable.
- Run separate demonstrations with `AbortPolicy`, `CallerRunsPolicy`, `DiscardPolicy` and `DiscardOldestPolicy`.
- Print which thread executes each task.
- Record which tasks are processed, rejected, discarded or run by the submitting thread.
- Handle rejection exceptions where applicable.

### Learning goals
Understand when rejection happens, how each policy behaves, and the trade-offs of each approach.

---

## 07 — Executor lifecycle

**Topic:** `shutdown()`, `shutdownNow()`, `awaitTermination()`, `isShutdown()`, `isTerminated()`

### Scenario
Your application is shutting down while background order-processing tasks are running. You want to avoid losing already accepted work where possible.

### Requirements
- Submit multiple tasks to an executor.
- Demonstrate graceful shutdown using `shutdown()`.
- Verify that new tasks are not accepted after shutdown begins.
- Wait for completion using `awaitTermination()`.
- Create a second demonstration using `shutdownNow()`.
- Make some tasks respond to interruption and observe the result.
- Print `isShutdown()` and `isTerminated()` at different stages.
- Handle `InterruptedException` correctly.

### Learning goals
Understand shutdown initiation versus termination, graceful versus forced shutdown, and cooperative interruption.

---

## 08 — execute() vs submit()

**Topic:** Task submission and exception behaviour

### Scenario
Some background order tasks may fail. You need to understand how failures are surfaced when tasks are submitted in different ways.

### Requirements
- Submit a `Runnable` using `execute()`.
- Submit a `Runnable` using `submit()`.
- Make one task complete successfully and another throw a runtime exception.
- Observe how each failure is reported.
- Store and inspect the `Future` returned by `submit()`.
- Compare the return values and behaviour of the two submission methods.

### Learning goals
Understand the difference between `execute()` and `submit()`, why `submit()` returns a `Future`, and how task exceptions can be observed.

---

## 09 — Callable and Future

**Topic:** Returning results from background tasks

### Scenario
An order-summary service needs to calculate an order total in the background and return the result to the caller.

### Requirements
- Create a task using `Callable` that returns a value.
- Submit it to an `ExecutorService`.
- Capture the returned `Future`.
- Check whether the task has completed.
- Retrieve the result using `get()`.
- Demonstrate a task that takes time to complete.
- Show that `get()` can make the calling thread wait.
- Handle exceptions raised while retrieving the result.

### Learning goals
Understand `Runnable` versus `Callable`, a Future as a pending result, blocking `get()`, and task failure reporting.

---

## 10 — Future timeout and cancellation

**Topic:** Timed `get()`, `cancel()` and Future state

### Scenario
A backend operation depends on a slow calculation. The application should not wait indefinitely.

### Requirements
- Submit a long-running `Callable`.
- Attempt to retrieve its result with a timeout.
- Handle the timeout case.
- Cancel a task that is no longer needed.
- Demonstrate cancellation with interruption requested.
- Make a task respond to interruption.
- Observe `isCancelled()` and `isDone()` before and after cancellation.
- Demonstrate what happens when a task does not cooperate with interruption.

### Learning goals
Understand timeout versus cancellation, what `cancel(true)` requests, and why cancellation does not guarantee immediate termination.

---

## 11 — invokeAll() and invokeAny()

**Topic:** Bulk execution of Callable tasks

### Scenario
An order dashboard needs results from multiple independent calculations. Submit a collection of tasks together.

### Requirements
- Create multiple `Callable` tasks returning different results.
- Execute them using `invokeAll()` and retrieve each result.
- Create another group of tasks with different execution durations.
- Execute them using `invokeAny()` and observe the returned result.
- Demonstrate a timed bulk invocation.
- Handle interruption and execution failures.

### Learning goals
Understand bulk submission, `invokeAll()` versus `invokeAny()`, and timeout behaviour.

---

## 12 — Scheduled executor: one-time delayed task

**Topic:** `ScheduledExecutorService.schedule()`

### Scenario
After an order is placed, the system should trigger a reminder after a configured delay.

### Requirements
- Create a `ScheduledExecutorService`.
- Schedule a task to run once after a delay.
- Print submission time and actual execution time.
- Schedule multiple tasks with different delays.
- Observe their execution order.
- Shut down the scheduler cleanly after tasks complete.

### Learning goals
Understand delayed execution and how scheduling differs from sleeping the main thread.

---

## 13 — Fixed rate vs fixed delay

**Topic:** `scheduleAtFixedRate()` and `scheduleWithFixedDelay()`

### Scenario
Your backend runs recurring jobs, such as refreshing a cache or checking pending orders.

### Requirements
- Create a recurring task that takes a known amount of time.
- Run it using `scheduleAtFixedRate()` and record start and finish times.
- Run an equivalent task using `scheduleWithFixedDelay()`.
- Compare the intervals between executions.
- Make one periodic task throw an exception and observe subsequent executions.
- Cancel the periodic task and shut down the scheduler.

### Learning goals
Understand fixed-rate versus fixed-delay scheduling, long-running task behaviour, non-overlapping executions of the same periodic task, and exception effects.

---

## 14 — Fork/Join: divide and conquer

**Topic:** `ForkJoinPool`, `RecursiveTask` and `RecursiveAction`

### Scenario
A reporting service needs to calculate the sum of a large collection. Divide the work into smaller tasks and combine the partial results.

### Requirements
- Create a large array of numbers.
- Calculate its sum sequentially.
- Implement the same calculation using `RecursiveTask<Long>`.
- Divide the input into smaller ranges until a chosen threshold is reached.
- Combine partial results.
- Run the task using a `ForkJoinPool`.
- Compare the sequential and parallel results and record execution times.

### Learning goals
Understand divide-and-conquer, `RecursiveTask`, forking subtasks, joining results and choosing a threshold.

---

## 15 — Work stealing

**Topic:** `ForkJoinPool` work-stealing behaviour

### Scenario
A batch-processing application has many subtasks with different processing durations. Some workers may become idle while others still have work.

### Requirements
- Create a set of tasks with different processing durations.
- Execute them using a `ForkJoinPool`.
- Print task identifiers and worker thread names.
- Create enough subtasks to allow work distribution.
- Observe task processing across workers.
- Print useful pool metrics.
- Compare the behaviour at a high level with a simple fixed thread pool.

### Learning goals
Understand why work stealing exists, how idle workers can help process other workers' tasks, and suitable ForkJoinPool use cases.

---

## 16 — CompletableFuture basics

**Topic:** Asynchronous computation and result processing

### Scenario
An order-details workflow needs to perform a background calculation and process its result without manually calling `Future.get()`.

### Requirements
- Create an asynchronous task using `CompletableFuture`.
- Return a result from the task.
- Process the result using `thenApply()`.
- Consume a result using `thenAccept()`.
- Run an action after completion using `thenRun()`.
- Print thread names at each stage.
- Demonstrate default asynchronous execution and execution with a custom executor.

### Learning goals
Understand what `CompletableFuture` adds beyond `Future`, continuation stages, and the difference between transforming, consuming and running an action.

---

## 17 — Combining CompletableFutures

**Topic:** Dependent and independent asynchronous tasks

### Scenario
An order-details screen needs order, customer and product information. Some calls are independent; another operation depends on an earlier result.

### Requirements
- Create separate asynchronous tasks simulating order, customer and product lookups.
- Execute independent tasks concurrently.
- Combine two results using `thenCombine()`.
- Chain a dependent task using `thenCompose()`.
- Wait for a group of tasks using `allOf()`.
- Use `anyOf()` in a separate demonstration.
- Print the final combined response.

### Learning goals
Understand independent versus dependent operations, result composition, and `thenCombine()` versus `thenCompose()`.

---

## 18 — CompletableFuture error handling and timeout

**Topic:** Exception recovery, completion handling and timeouts

### Scenario
An external service used by the order application may fail or respond slowly. Handle these cases without losing control of the asynchronous workflow.

### Requirements
- Create an asynchronous task that may throw an exception.
- Handle failure using `exceptionally()`.
- Demonstrate recovery or transformation using `handle()`.
- Observe completion using `whenComplete()`.
- Add a timeout to a future.
- Demonstrate a fallback result.
- Print whether the final result succeeded or was recovered.

### Learning goals
Understand exception propagation, recovery versus observation, and timeout handling.

---

## 19 — Choose an executor for the workload

**Topic:** CPU-bound versus I/O-bound tasks and pool sizing

### Scenario
Your backend performs CPU-heavy report calculations and I/O-heavy operations that wait for simulated external service responses. One executor configuration may not suit both workloads.

### Requirements
- Create a CPU-intensive task.
- Create an I/O-style task using a simulated wait.
- Run each workload separately using a fixed-size pool.
- Repeat with different pool sizes.
- Observe active workers, completion time and throughput.
- Record the behaviour and recommend a reasonable configuration for each workload.

### Learning goals
Understand CPU-bound versus I/O-bound work, why more threads do not always improve performance, and why pool sizing should be measured.

---

## 20 — Final integration project: order-processing system

**Topic:** Applying the Executor Framework in a backend-style workflow

### Scenario
Build a console-based order-processing application. When orders arrive, the application performs background operations such as validation, inventory checking, payment simulation, notification and periodic status reporting.

### Requirements
- Accept or create multiple sample orders.
- Use a configured `ThreadPoolExecutor` for order-processing tasks.
- Use a custom `ThreadFactory` to give workers meaningful names.
- Configure a bounded queue and a rejection policy.
- Use `Callable` and `Future` for at least one operation that returns a result.
- Use a `ScheduledExecutorService` for a periodic status or cleanup job.
- Use `CompletableFuture` to combine at least two independent operations.
- Handle task failures.
- Implement graceful application shutdown.
- Log task identifiers, processing stages, thread names and outcomes.
- Keep task logic separate from executor configuration and application orchestration.

### Expected outcome
A working application demonstrating how the Executor Framework features fit together in a realistic backend workflow.

You should be able to explain why each executor type was selected, how tasks and results are managed, what happens under overload, how failures are handled, and how the application shuts down safely.

---

## Scope boundaries

This roadmap focuses on the Java Executor Framework and practical asynchronous task execution. Virtual threads, structured concurrency and advanced concurrent collections can be studied separately after this roadmap.

## Progress tracker

- [x] 01 — Executor abstraction
- [x] 02 — Build a simple thread pool
- [ ] 03 — Configure ThreadPoolExecutor
- [ ] 04 — Compare work queue implementations
- [ ] 05 — Custom ThreadFactory
- [ ] 06 — Rejection policies
- [ ] 07 — Executor lifecycle
- [ ] 08 — execute() vs submit()
- [ ] 09 — Callable and Future
- [ ] 10 — Future timeout and cancellation
- [ ] 11 — invokeAll() and invokeAny()
- [ ] 12 — Scheduled one-time task
- [ ] 13 — Fixed rate vs fixed delay
- [ ] 14 — Fork/Join divide and conquer
- [ ] 15 — Work stealing
- [ ] 16 — CompletableFuture basics
- [ ] 17 — Combining CompletableFutures
- [ ] 18 — CompletableFuture error handling and timeout
- [ ] 19 — Executor selection and pool sizing
- [ ] 20 — Final order-processing integration project
