package executorFramework._04_work_queue_implementation.implementation;

import executorFramework._03_practice.OrderTask;

import java.util.concurrent.*;

public class OrderArrayBlockingQueue {

    public static void main(String[] args) {


//        ThreadPoolExecutor executor = new ThreadPoolExecutor(2,
//                4,
//                10,
//                TimeUnit.SECONDS,
//                new ArrayBlockingQueue<>(3));

//        ThreadPoolExecutor executor = new ThreadPoolExecutor(2,
//                4,
//                10,
//                TimeUnit.SECONDS,
//new LinkedBlockingQueue<>(3)


        ThreadPoolExecutor executor = new ThreadPoolExecutor(2,
                4,
                10,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>()
        );

//        ThreadPoolExecutor executor = new ThreadPoolExecutor(2,
//                4,
//                10,
//                TimeUnit.SECONDS,
//                new SynchronousQueue<>()
//        );


        for (int orderId = 101; orderId <= 110; orderId++) {

            try {
                executor.execute(new OrderTask(orderId));

                System.out.println("Order " + orderId + " submitted successfully");

            } catch (RejectedExecutionException e) {

                System.out.println("Order " + orderId + " rejected!");

            }
        }

        System.out.println("\n----- Executor Metrics -----");
        System.out.println("Pool Size       : " + executor.getPoolSize());          // workers that exist (busy or idle)
        System.out.println("Active Threads  : " + executor.getActiveCount());       // workers running a task right now
        System.out.println("Queue Size      : " + executor.getQueue().size());      // tasks accepted but still waiting
        System.out.println("Completed Tasks : " + executor.getCompletedTaskCount()); // tasks finished so far



        executor.shutdown();

        try {

            if (executor.awaitTermination(30, TimeUnit.SECONDS)) {
                System.out.println("\nAll orders processed. Executor terminated.");
            } else {

                System.out.println("\nTimeout reached. Forcing shutdown.");
                executor.shutdownNow();
            }

        } catch (InterruptedException e) {

            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }



        System.out.println("\n----- Final Metrics -----");
        System.out.println("Completed Tasks : " + executor.getCompletedTaskCount());
        System.out.println("Terminated      : " + executor.isTerminated());
    }
}
