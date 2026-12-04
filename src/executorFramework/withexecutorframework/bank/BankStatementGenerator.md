# Bank Statement Generator — Fixed Thread Pool

## Problem statement

At month end, a bank must produce PDF statements for 5 customers. Each statement takes about **1 second** to generate. Producing them one after another takes about 5 seconds.

Use the **Executor Framework** to generate the statements in parallel on a **fixed pool of 2 threads**. `main` must report when **all** statements are done and how long the whole run took.

## What we solved

| Goal | How it is achieved |
|---|---|
| Run the work in parallel without creating threads by hand | `Executors.newFixedThreadPool(2)` creates and manages the threads |
| One task class for every customer | `GenerateStatementTask` takes the customer name in its constructor |
| Reuse threads instead of one thread per task | 5 tasks run on only 2 pool threads; waiting tasks sit in the pool's queue |
| Clean shutdown so the JVM can exit | `shutdown()` after all tasks are submitted |
| Report completion only when everything has finished | `awaitTermination(...)` blocks `main` until the pool is done |
| Measure the speed-up | `System.currentTimeMillis()` before and after; about 3 s instead of about 5 s |
| Handle cancellation correctly | `InterruptedException` sets the interrupted flag again and stops the task |

## Files

| File | Role |
|---|---|
| `GenerateStatementTask.java` | `Runnable`: **WHAT** to do (generate one customer's statement) |
| `StatementGeneratorDemo.java` | `main`: creates the pool, submits 5 tasks, shuts down, waits, prints the total time |

## How it works

1. **Create the pool:** a fixed pool with 2 worker threads (`pool-1-thread-1`, `pool-1-thread-2`).
2. **Submit tasks:** `execute()` is called 5 times. Two tasks start at once and the other three wait in the pool's internal queue.
3. **Thread reuse:** when a worker finishes a task, it takes the next one from the queue.
4. **`shutdown()`:** the pool stops accepting new tasks. Tasks already submitted still run. This call does **not** wait.
5. **`awaitTermination(10, SECONDS)`:** `main` waits here. It returns `true` if every task finished, or `false` if the timeout ran out first.
6. **Report:** `main` prints "All statements generated in N ms" (or a timeout message).

```
time →   0s          1s          2s          3s
thread-1 [ stmt A   ][ stmt C   ][ stmt E   ]
thread-2 [ stmt B   ][ stmt D   ]
main     ── submit ─ shutdown ─ awaitTermination ............ print total
```

## Sample output

```
started--Nag--pool-1-thread-2
started--Nagarjun--pool-1-thread-1
finished--Nagarjun--pool-1-thread-1
started--arjun--pool-1-thread-1
finished--Nag--pool-1-thread-2
started--Subbi--pool-1-thread-2
finished--Subbi--pool-1-thread-2
finished--arjun--pool-1-thread-1
started--Surabhi--pool-1-thread-2
finished--Surabhi--pool-1-thread-2
All statements generated in 3079 ms
```

The order of the task lines changes from run to run. The final line always comes last.

## Key concepts

- **Runnable vs Thread vs ExecutorService:** the Runnable describes *what* to do, and the ExecutorService decides *which* pooled thread does it.
- **Fixed thread pool:** a set number of reusable threads plus a queue for tasks that are waiting.
- **`shutdown()` vs `awaitTermination()`:** `shutdown()` only stops new submissions. `awaitTermination()` is what makes `main` wait, playing the role `join()` played with manual threads.
- **Interrupt handling:** catching `InterruptedException` clears the thread's interrupted flag. Call `Thread.currentThread().interrupt()` to set it again, then stop the task. Don't hide the interrupt by wrapping it in a `RuntimeException`.
- **`final` fields:** the customer name never changes after construction, so making it `final` makes the task safe to share between threads.

## Experiments and answers

| Question | Answer |
|---|---|
| How many thread names appear? | **2.** The pool has exactly 2 threads, and they're reused for all 5 tasks. |
| Why about 3 s and not 5 s or 1 s? | 5 tasks ÷ 2 threads = 3 rounds of about 1 s each (2 + 2 + 1). It would take 5 s with 1 thread, and 1 s only if every task had its own thread. |
| Pool size 1? | All tasks run one after another on `thread-1`, taking about **5000 ms**. |
| Pool size 5? | All tasks start together on threads 1–5, taking about **1000 ms**. |
| Remove `awaitTermination`? | The final line prints almost immediately, with a near-zero time, while the statements are still being generated. |

## Mistakes fixed during review

1. The final message printed before the tasks finished → added `awaitTermination`.
2. The total time wasn't measured → added timing around submit and wait.
3. `InterruptedException` was wrapped in a `RuntimeException` → the code now sets the interrupt flag again and returns.
4. The class name `Customer` described data, not a task → renamed it to `GenerateStatementTask`, and the main class to `StatementGeneratorDemo`.
5. Removed an unused `ThreadPoolExecutor` import, and made `name` `private final`.

## How to run

From the project root:

```
javac -d out src/executorFramework/*/*.java
java -cp out executorFramework.withexecutorframework.bank.StatementGeneratorDemo
```
