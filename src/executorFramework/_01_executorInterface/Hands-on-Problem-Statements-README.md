# Executor Framework – Hands-on Problem Statements

Implement each problem yourself. These statements describe the required behaviour, not the solution. Use the topic README as your reference, write the code independently, run it, and inspect the output.

---

# Problem 01 – Separate the Task from Its Execution

## Objective
Practise the distinction between defining a task and choosing how it is executed through the `Executor` interface.

## Scenario
You are building a small order application. When an order is placed, the application must perform an order-confirmation task.

## Requirements

1. Create a class representing an order-confirmation task.
2. Represent the task using `Runnable`.
3. When executed, print:
   - A message indicating that the order confirmation is being processed.
   - The current thread's name.
4. In the application entry point, create an `Executor` reference.
5. Submit the task using `execute()`.
6. Run the application and record which thread executes the task.

## Constraints

- Use `Executor` as the variable's declared type.
- Do not call `new Thread(...)` in the application entry point.
- Do not use `ExecutorService` or `Executors` for this exercise.
- Do not use `submit()`.

## Expected learning

After completing the exercise, explain:

1. Where the task is defined.
2. Where the task is submitted.
3. What `execute()` does.
4. Whether the `Executor` interface guarantees a separate worker thread.
5. Why the declared interface type alone does not tell you the execution strategy.

## Completion checklist

- [ ] Task is represented independently from its execution.
- [ ] The task implements `Runnable`.
- [ ] The application submits it through `Executor.execute()`.
- [ ] The current thread name is printed.
- [ ] You can explain which implementation determines how the task runs.
