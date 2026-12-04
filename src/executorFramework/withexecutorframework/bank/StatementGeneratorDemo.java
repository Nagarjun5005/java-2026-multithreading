package executorFramework.withexecutorframework.bank;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Bank statement generator: 5 statements, ~1s each, on a pool of 2 threads.
 */
public class StatementGeneratorDemo {

    public static void main(String[] args) throws InterruptedException {

        long start = System.currentTimeMillis();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        executorService.execute(new GenerateStatementTask("Nagarjun"));
        executorService.execute(new GenerateStatementTask("Nag"));
        executorService.execute(new GenerateStatementTask("arjun"));
        executorService.execute(new GenerateStatementTask("Subbi"));
        executorService.execute(new GenerateStatementTask("Surabhi"));

        // Stop accepting new tasks; already submitted tasks keep running.
        executorService.shutdown();

        /*
         * shutdown() does NOT wait. awaitTermination() blocks main until
         * every task has finished, or the timeout expires.
         *
         * Returns true  → all tasks finished in time
         *         false → timeout hit, some tasks are still running
         */
        boolean finished = executorService.awaitTermination(10, TimeUnit.SECONDS);

        long elapsed = System.currentTimeMillis() - start;

        if (finished) {
            System.out.println("All statements generated in " + elapsed + " ms");
        } else {
            System.out.println("Timed out after " + elapsed + " ms, some statements are still running");
        }
    }
}
