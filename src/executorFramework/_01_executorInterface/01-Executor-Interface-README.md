# 01 – Executor Interface

## 1. Why does Executor exist?

With manual thread creation, application code creates and starts threads directly:

```java
Thread thread = new Thread(task);
thread.start();
```

This works, but the application becomes responsible for thread creation and execution details. As the number of tasks grows, managing threads manually becomes harder.

The Executor Framework separates two concerns:

- **Task:** what work needs to be done.
- **Execution strategy:** how and where that work runs.

## 2. What is Executor?

`Executor` is an interface in `java.util.concurrent`. Its core method is:

```java
void execute(Runnable command);
```

It accepts a `Runnable` and arranges for it to execute. The caller submits the task without needing to know the exact execution strategy.

## 3. Execution flow

Manual thread creation:

```text
Application -> creates Thread -> starts Thread -> Runnable task
```

Executor abstraction:

```text
Application -> execute(task) -> Executor implementation -> execution -> Runnable task
```

The application submits work; the implementation determines how that work runs.

## 4. Does Executor always create a new thread?

No. The interface does not prescribe a particular execution strategy. An implementation could:

- Run the task on a newly created thread.
- Run it on a reusable worker from a pool.
- Run it directly on the calling thread.

For example, a direct executor can be written as:

```java
Executor executor = Runnable::run;
executor.execute(() -> System.out.println("Runs on the calling thread"));
```

No new thread is created in this example. The task runs on the thread that calls `execute()`.

**Key point:** `Executor` is an abstraction for task execution. It does not guarantee a new thread or a thread pool.

## 5. Important related types

| Type | Responsibility |
|---|---|
| `Runnable` | Defines a unit of work |
| `Executor` | Defines task submission for execution |
| `ExecutorService` | Extends Executor with lifecycle and additional submission capabilities |
| `ThreadPoolExecutor` | Concrete implementation that manages worker threads |
| `Executors` | Utility factory class for common executor configurations |

`Executor` itself does not provide shutdown methods, result retrieval, or core/max pool-size configuration.

## 6. Manual threads vs Executor

| Manual thread creation | Executor abstraction |
|---|---|
| Application creates a `Thread` | Application submits a task |
| Application calls `start()` | Application calls `execute()` |
| Thread creation is directly controlled by application code | Execution strategy is delegated to an implementation |
| Thread reuse must be managed separately | A pool-based implementation can reuse workers |

Manual thread creation is still valid. Executor provides a higher-level abstraction that is often easier to manage in larger applications.

## 7. Backend example

An order service may need to send a confirmation email after an order is placed.

The work can be represented as a `Runnable`:

```java
Runnable emailTask = () -> {
    System.out.println("Sending order confirmation email");
};
```

The task is submitted through an Executor:

```java
executor.execute(emailTask);
```

The order service does not need to know whether the configured implementation uses a new thread, a pool, or another execution strategy.

## 8. Key points

1. `Executor` is an interface in `java.util.concurrent`.
2. Its core method is `execute(Runnable command)`.
3. It separates task submission from execution strategy.
4. It does not guarantee creation of a new thread.
5. The implementation determines how the task runs.
6. `ThreadPoolExecutor` is one implementation that manages reusable worker threads.
7. `Executors` is a utility class, not the same thing as `Executor`.

## 9. What comes next?

`ExecutorService` extends `Executor` and adds capabilities such as:

- Submitting tasks and receiving `Future` handles.
- Graceful and immediate shutdown.
- Waiting for executor termination.
- Bulk task execution methods.
