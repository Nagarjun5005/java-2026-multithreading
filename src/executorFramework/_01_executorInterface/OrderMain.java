package executorFramework._01_executorInterface;

import java.util.concurrent.Executor;

public class OrderMain {

    public static void main(String[] args) {

        // Strategy 1: direct executor - runs the task on the calling thread (main).
        Executor directExecutor = Runnable::run;
        directExecutor.execute(new OrderTask(101));

        // Strategy 2: a new thread for every task.
        Executor threadPerTaskExecutor = new ThreadPerTaskExecutor();
        threadPerTaskExecutor.execute(new OrderTask(102));

        // Same declared type (Executor), same execute() call, different thread.
        // No shutdown() here: Executor has no lifecycle methods.
    }
}
