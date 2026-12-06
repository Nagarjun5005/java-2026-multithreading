package executorFramework._04_work_queue_implementation.implementation.queues;

import executorFramework._04_work_queue_implementation.implementation.OrderTask;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * QUEUE 1 OF 4: ArrayBlockingQueue (BOUNDED, fixed capacity).
 *
 * <h2>What this queue is</h2>
 * A queue backed by a fixed-size array. Its capacity is chosen once, in the constructor,
 * and can never grow. When it is full, offer() simply returns false.
 *
 * <h2>Why it matters for ThreadPoolExecutor</h2>
 * ThreadPoolExecutor decides what to do with every new task in this order:
 * <ol>
 *   <li>Fewer than CORE workers? Create a new worker for the task.</li>
 *   <li>Otherwise, try to put the task in the QUEUE.</li>
 *   <li>Queue refused it (full) and fewer than MAX workers? Create an EXTRA worker.</li>
 *   <li>Queue full AND max workers reached? REJECT the task.</li>
 * </ol>
 * Because this queue CAN become full, steps 3 and 4 are reachable. So this is the only
 * kind of queue where all four pool settings (core, max, keep-alive, rejection policy)
 * actually do something. That is why it is the usual choice in production.
 *
 * <h2>Configuration: core 2, max 4, queue capacity 3, each task takes 5 s</h2>
 * <pre>
 *  Order | Workers | Queue | What happens
 *  ------+---------+-------+---------------------------------------------
 *  101   | 1       | 0     | step 1: new core worker
 *  102   | 2       | 0     | step 1: new core worker
 *  103   | 2       | 1     | step 2: queued
 *  104   | 2       | 2     | step 2: queued
 *  105   | 2       | 3     | step 2: queued, queue is now FULL
 *  106   | 3       | 3     | step 3: extra worker created
 *  107   | 4       | 3     | step 3: extra worker created, pool at MAX
 *  108   | 4       | 3     | step 4: REJECTED
 *  109   | 4       | 3     | step 4: REJECTED
 *  110   | 4       | 3     | step 4: REJECTED
 * </pre>
 * Accepted = max workers + queue capacity = 4 + 3 = 7. Rejected = 3.
 * Total time is about 10 s: round one runs 4 tasks, round two runs the 3 queued ones.
 *
 * <h2>Things to notice in the output</h2>
 * <ul>
 *   <li>Orders 106 and 107 START before 103 to 105, even though they were submitted later.
 *       They went straight to new workers while 103 to 105 waited in the queue.</li>
 *   <li>Only 4 thread names ever appear, and some of them run two orders (reuse).</li>
 * </ul>
 *
 * <h2>Trade-offs</h2>
 * <ul>
 *   <li>Good: memory use is capped, and overload becomes visible (rejection) instead
 *       of silently growing a queue.</li>
 *   <li>Cost: you must pick a sensible capacity and handle rejections.</li>
 *   <li>A LinkedBlockingQueue created WITH a capacity, e.g. new LinkedBlockingQueue(3),
 *       behaves the same way from the pool's point of view. The difference is internal:
 *       the array version pre-allocates its slots and uses one lock, the linked version
 *       allocates a node per task and uses separate locks for adding and removing.</li>
 * </ul>
 */
public class ArrayBlockingQueueDemo {

    public static void main(String[] args) {

        /*
         * Build the pool. No ThreadFactory and no rejection handler are passed, so the
         * defaults are used: threads are named "pool-1-thread-N", and the AbortPolicy
         * makes execute() throw RejectedExecutionException when the pool is saturated.
         * No worker exists yet; they are created lazily by execute().
         */
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2,                                  /* core pool size */
                4,                                  /* maximum pool size */
                10, TimeUnit.SECONDS,               /* keep-alive for idle EXTRA workers */
                new ArrayBlockingQueue<>(3)         /* bounded queue: at most 3 waiting tasks */
        );

        /*
         * Submit 10 orders. The loop takes a few milliseconds while each task takes 5 s,
         * so all submissions happen while the first tasks are still running.
         */
        for (int orderId = 101; orderId <= 110; orderId++) {
            try {
                executor.execute(new OrderTask(orderId));
                System.out.println("Order " + orderId + " submitted successfully");
            } catch (RejectedExecutionException e) {
                /*
                 * 4 workers busy and 3 tasks queued: there is no room left anywhere.
                 * Catching the exception lets main report it and carry on.
                 */
                System.out.println("Order " + orderId + " REJECTED");
            }
        }

        /*
         * Expected snapshot: pool size 4, active 4, queue 3, completed 0.
         */
        printMetrics("After all submissions", executor);

        /*
         * Graceful shutdown: accept no new tasks, but finish running and queued ones.
         * Then block main until the pool has terminated, or give up after 30 s.
         */
        shutdownAndWait(executor, 30);

        /*
         * Expected: completed 7. The 3 rejected orders never entered the pool.
         */
        printMetrics("After termination", executor);
    }

    /*
     * Prints a snapshot of the pool. The values are approximate, because the workers
     * keep running while they are read.
     */
    private static void printMetrics(String label, ThreadPoolExecutor executor) {
        System.out.println("\n----- " + label + " -----");
        System.out.println("Pool size       : " + executor.getPoolSize());
        System.out.println("Active threads  : " + executor.getActiveCount());
        System.out.println("Queue size      : " + executor.getQueue().size());
        System.out.println("Completed tasks : " + executor.getCompletedTaskCount());
        System.out.println("Terminated      : " + executor.isTerminated() + "\n");
    }

    /*
     * shutdown() stops new submissions without interrupting running tasks.
     * awaitTermination() waits for everything to finish. If the timeout passes first,
     * shutdownNow() interrupts the workers and drops the tasks still in the queue.
     */
    private static void shutdownAndWait(ThreadPoolExecutor executor, int timeoutSeconds) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(timeoutSeconds, TimeUnit.SECONDS)) {
                System.out.println("Timeout reached. Forcing shutdown.");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
