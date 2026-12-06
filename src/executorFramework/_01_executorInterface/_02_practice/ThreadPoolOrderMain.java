package executorFramework._01_executorInterface._02_practice;

import executorFramework._01_executorInterface.OrderTask;

import java.util.concurrent.Executor;

public class ThreadPoolOrderMain {

    public static void main(String[] args) throws InterruptedException {

        ThreadPoolExecutorStrategy pool = new ThreadPoolExecutorStrategy(2);

        // main only sees the Executor interface when submitting work.
        Executor executor = pool;
        for (int orderId = 101; orderId <= 105; orderId++) {
            executor.execute(new OrderTask(orderId));
        }

        // Lifecycle is NOT part of Executor, so we call it on the concrete class.
        pool.shutdown();
        pool.awaitTermination();

        System.out.println("All orders processed. Program can exit.");
    }
}
