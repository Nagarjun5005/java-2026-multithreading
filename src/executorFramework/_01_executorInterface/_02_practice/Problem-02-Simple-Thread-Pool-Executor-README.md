# Problem 02 – Build a Simple Thread Pool Executor

## Objective

Build a basic executor that reuses a fixed number of worker threads to execute multiple submitted tasks.

In the previous exercise, you implemented two execution strategies:

1. A direct executor, which runs a task on the calling thread.
2. A thread-per-task executor, which creates a new thread for every submitted task.

Now implement a third strategy: a simple fixed-size thread pool.

## Scenario

You are extending the order-processing application. The application receives several order-confirmation tasks. Instead of creating a new thread for every order, it should maintain a fixed number of worker threads and reuse them to process submitted tasks.

## Requirements

1. Create a class named `ThreadPoolExecutorStrategy`.
2. The class must implement the `Executor` interface.
3. Internally maintain a fixed number of worker threads.
4. When a task is submitted, make it available for a worker to execute.
5. Worker threads must be reusable: after finishing one task, a worker should be able to execute another submitted task.
6. Create five order tasks using your existing `OrderTask` class.
7. Submit all five tasks to the custom executor.
8. Each task must print its order ID and the name of the thread executing it.
9. Demonstrate that the number of worker threads remains fixed, even though five tasks are submitted.

## Constraints

- Do not use Java's built-in `Executors` factory methods.
- Do not use Java's built-in `ThreadPoolExecutor`.
- Do not create a new thread for every submitted task.
- You may use Java concurrency utilities where appropriate, but build the worker-pool behaviour yourself.
- Keep the task definition (`OrderTask`) separate from the execution strategy.

## Expected behaviour

For example, configure the executor with **2 worker threads** and submit **5 order tasks**.

Your output should demonstrate that:

- Only two worker threads are created.
- All five tasks are eventually executed.
- The same worker threads are reused for multiple tasks.
- Each task prints the worker thread name and its order ID.

The exact order in which tasks are executed or printed may vary.

Example shape of output (thread names and task order are illustrative):

```text
Order confirmation for order #101 is being processed by thread: order-worker-1
Order confirmation for order #102 is being processed by thread: order-worker-2
Order confirmation for order #103 is being processed by thread: order-worker-1
Order confirmation for order #104 is being processed by thread: order-worker-2
Order confirmation for order #105 is being processed by thread: order-worker-1
```

## Questions to answer after implementation

1. How many worker threads did your executor create?
2. How can you tell from the output that threads are being reused?
3. What happens when five tasks are submitted to a pool containing two workers?
4. How is this approach different from `ThreadPerTaskExecutor`?
5. What would happen if tasks arrive faster than the workers can process them?
6. What additional lifecycle behaviour would a production-ready executor need, such as graceful shutdown?

## Completion checklist

- [ ] `ThreadPoolExecutorStrategy` implements `Executor`.
- [ ] A fixed number of worker threads is maintained.
- [ ] Five tasks are submitted.
- [ ] Every task is eventually executed.
- [ ] Worker threads are reused.
- [ ] No new thread is created for each task.
- [ ] You can explain how submitted tasks wait until a worker is available.

## Scope note

This is a learning exercise to understand the basic idea of worker reuse and task distribution. It is not intended to be a production-ready replacement for Java's `ThreadPoolExecutor`. We will study the built-in implementation and its queueing, lifecycle, rejection, and configuration behaviour in the upcoming topics.
