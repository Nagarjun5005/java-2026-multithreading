package executorFramework._04_work_queue_implementation.implementation.queues;

import executorFramework._03_practice.OrderTask;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * QUEUE 2 OF 4: LinkedBlockingQueue with NO capacity (effectively UNBOUNDED).
 *
 * <h2>What this queue is</h2>
 * A linked-list queue. Created without a capacity, its limit is Integer.MAX_VALUE,
 * which in practice means "never full". Every offer() succeeds.
 *
 * <h2>Why it matters for ThreadPoolExecutor</h2>
 * Recall the four steps the pool runs for every new task:
 * <ol>
 *   <li>Fewer than CORE workers? Create a new worker.</li>
 *   <li>Otherwise, put the task in the QUEUE.</li>
 *   <li>Queue full and fewer than MAX workers? Create an extra worker.</li>
 *   <li>Queue full and at MAX? Reject.</li>
 * </ol>
 * With an unbounded queue, step 2 ALWAYS succeeds, so steps 3 and 4 are never reached.
 * Consequences:
 * <ul>
 *   <li>The pool NEVER grows beyond the core size. Max pool size (4) is ignored.</li>
 *   <li>Keep-alive has no effect, because extra workers are never created.</li>
 *   <li>Nothing is ever rejected. Every order is accepted, however many arrive.</li>
 * </ul>
 * This is exactly how Executors.newFixedThreadPool(n) is built:
 * core = max = n with an unbounded LinkedBlockingQueue.
 *
 * <h2>Configuration: core 2, max 4 (ignored), unbounded queue, each task takes 5 s</h2>
 * <pre>
 *  Order     | Workers | Queue | What happens
 *  ----------+---------+-------+-----------------------------------
 *  101       | 1       | 0     | step 1: new core worker
 *  102       | 2       | 0     | step 1: new core worker
 *  103..110  | 2       | 1..8  | step 2: queued, queue never fills
 * </pre>
 * Accepted = 10, rejected = 0. Only 2 workers do all the work, 2 orders at a time,
 * so it takes 5 rounds x 5 s = about 25 s in total.
 *
 * <h2>Things to notice in the output</h2>
 * <ul>
 *   <li>Only "pool-1-thread-1" and "pool-1-thread-2" ever appear.</li>
 *   <li>Orders start strictly in submission order (FIFO): 101, 102, then 103, 104, ...</li>
 *   <li>The run is much slower than the ArrayBlockingQueue demo, because no extra
 *       workers help out.</li>
 * </ul>
 *
 * <h2>Trade-offs</h2>
 * <ul>
 *   <li>Good: simple, no rejections to handle, predictable number of threads.</li>
 *   <li>Danger: if orders arrive faster than 2 workers can process them, the queue
 *       grows without limit. Each waiting task uses memory, so a long overload can end
 *       in OutOfMemoryError. Latency also grows silently: a new order waits behind
 *       every order already in the queue, and nothing warns you.</li>
 * </ul>
 */
public class LinkedBlockingQueueDemo {

    public static void main(String[] args) {

        /*
         * Same core and max as the ArrayBlockingQueue demo. Only the queue is different,
         * and that alone changes the whole behaviour of the pool.
         */
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2,                                  /* core pool size */
                4,                                  /* max pool size: NEVER used with this queue */
                10, TimeUnit.SECONDS,               /* keep-alive: NEVER used with this queue */
                new LinkedBlockingQueue<>()         /* no capacity given = unbounded */
        );

        for (int orderId = 101; orderId <= 110; orderId++) {
            try {
                executor.execute(new OrderTask(orderId));
                System.out.println("Order " + orderId + " submitted successfully");
            } catch (RejectedExecutionException e) {
                /*
                 * Never reached with an unbounded queue. It would only happen after
                 * shutdown() had been called.
                 */
                System.out.println("Order " + orderId + " REJECTED");
            }
        }

        /*
         * Expected snapshot: pool size 2 (not 4), active 2, queue 8, completed 0.
         */
        printMetrics("After all submissions", executor);

        /*
         * About 25 s of work, so allow 60 s before forcing a shutdown.
         */
        shutdownAndWait(executor, 60);

        /*
         * Expected: completed 10. Nothing was rejected.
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
