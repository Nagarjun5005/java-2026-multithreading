package executorFramework.withexecutorframework;

import executorFramework.withoutexecutorframework.GenerateInvoiceTask;
import executorFramework.withoutexecutorframework.SendEmailTask;
import executorFramework.withoutexecutorframework.SendSmsTask;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Executor Framework - STEP 2: Using a Thread Pool
 *
 * Same three Runnable tasks as before:
 *
 *     SendEmailTask, SendSmsTask, GenerateInvoiceTask
 *
 * But this time we DON'T create Thread objects ourselves.
 * We hand the tasks to an ExecutorService, which owns a pool of threads.
 *
 *     Runnable        → WHAT should be done?
 *     ExecutorService → decides WHICH pooled thread runs it
 */
public class FixedThreadPoolDemo {

    public static void main(String[] args) {

        /*
         * Create a pool with exactly 2 worker threads.
         *
         * Thread names look like: pool-1-thread-1, pool-1-thread-2
         */
        ExecutorService executor = Executors.newFixedThreadPool(2);

        /*
         * execute(Runnable) submits a task to the pool.
         *
         * We have 3 tasks but only 2 threads:
         *
         *     - Two tasks start immediately (one per thread).
         *     - The third waits in the pool's internal queue.
         *     - Whichever thread finishes first picks it up.
         *
         * So one thread name will appear TWICE in the output.
         * This is thread REUSE, which manual threads could not do.
         */
        executor.execute(new SendEmailTask());
        executor.execute(new SendSmsTask());
        executor.execute(new GenerateInvoiceTask());

        /*
         * shutdown():
         *
         *     - Stops accepting NEW tasks.
         *     - Already submitted tasks still run to completion.
         *     - Does NOT block. main continues right away.
         *
         * Without shutdown(), the pool threads stay alive waiting
         * for more work, and the JVM never exits.
         */
        executor.shutdown();

        System.out.println("All tasks submitted, executor shut down (main: "
                + Thread.currentThread().getName() + ")");
    }
}
