package executorFramework._04_work_queue_implementation.implementation.queues.priority;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * QUEUE 4 OF 4: PriorityBlockingQueue (UNBOUNDED, ordered by priority instead of FIFO).
 *
 * <h2>What this queue is</h2>
 * An unbounded queue that always hands out the "smallest" element first, according to
 * the elements' compareTo() (or a Comparator). Insertion order does not matter, only
 * priority does. Here we use PriorityOrderTask, where priority 1 is the most urgent.
 *
 * <h2>Why it matters for ThreadPoolExecutor</h2>
 * <ul>
 *   <li>Like the unbounded LinkedBlockingQueue, it never fills up. So the pool never
 *       grows beyond the CORE size, max pool size and keep-alive are ignored, and
 *       nothing is rejected.</li>
 *   <li>Priority applies only to tasks WAITING in the queue. The first 2 orders go
 *       straight to new core workers (step 1 of the pool's rules) without ever entering
 *       the queue, so they run first whatever their priority.</li>
 * </ul>
 *
 * <h2>Configuration: core 2, max 4 (ignored), unbounded priority queue, 5 s per task</h2>
 * Orders are submitted with mixed priorities:
 * <pre>
 *  Submitted : 101(p3) 102(p3) 103(p3) 104(p2) 105(p1) 106(p3) 107(p1) 108(p2) 109(p3) 110(p1)
 *
 *  Round 1   : 101, 102           go straight to the 2 core workers, never queued
 *  Round 2   : 105, 107           priority 1
 *  Round 3   : 110 (p1), then one of 104/108 (p2)
 *  Round 4   : the other p2, then one p3
 *  Round 5   : the remaining p3 orders
 * </pre>
 * Accepted = 10, rejected = 0. About 5 rounds x 5 s = 25 s in total.
 *
 * <h2>Things to notice in the output</h2>
 * <ul>
 *   <li>Low-priority orders 101 and 102 start FIRST, because they never waited in the queue.</li>
 *   <li>After that, every priority 1 order starts before any priority 2 order, and every
 *       priority 2 order before any priority 3 order, even though 110 was submitted last.</li>
 *   <li>Among tasks with the SAME priority the order is not guaranteed. A
 *       PriorityBlockingQueue is not stable (it does not keep insertion order for ties).
 *       Add a sequence number as a tie-breaker in compareTo() if you need FIFO within a
 *       priority level.</li>
 * </ul>
 *
 * <h2>Two traps</h2>
 * <ul>
 *   <li>Use execute(), not submit(). submit() wraps the task in a FutureTask, which is NOT
 *       Comparable, so the queue throws ClassCastException when it tries to order them.</li>
 *   <li>Starvation: if high-priority orders keep arriving, low-priority ones may wait forever.
 *       Being unbounded, the queue also has the same memory risk as LinkedBlockingQueue.</li>
 * </ul>
 */
public class PriorityBlockingQueueDemo {

    public static void main(String[] args) {

        /*
         * The queue's element type is Runnable, because that is what ThreadPoolExecutor
         * requires. At runtime every element is a PriorityOrderTask, so the queue can
         * compare them through PriorityOrderTask.compareTo().
         */
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2,                                  /* core pool size */
                4,                                  /* max pool size: NEVER used, queue is unbounded */
                10, TimeUnit.SECONDS,               /* keep-alive: NEVER used */
                new PriorityBlockingQueue<Runnable>()  /* unbounded, ordered by compareTo() */
        );

        /*
         * Priorities indexed by order: element 0 belongs to order 101, element 9 to 110.
         * 1 = express (most urgent), 2 = priority, 3 = standard.
         */
        int[] priorities = {3, 3, 3, 2, 1, 3, 1, 2, 3, 1};

        for (int i = 0; i < priorities.length; i++) {
            int orderId = 101 + i;
            int priority = priorities[i];
            try {
                /*
                 * execute(), NOT submit(): see the "Two traps" section above.
                 */
                executor.execute(new PriorityOrderTask(orderId, priority));
                System.out.println("Order " + orderId + " (priority " + priority + ") submitted");
            } catch (RejectedExecutionException e) {
                /*
                 * Never reached with an unbounded queue, unless the pool was shut down.
                 */
                System.out.println("Order " + orderId + " REJECTED");
            }
        }

        /*
         * Expected snapshot: pool size 2, active 2, queue 8, completed 0.
         */
        printMetrics("After all submissions", executor);

        /*
         * About 25 s of work, so allow 60 s before forcing a shutdown.
         */
        shutdownAndWait(executor, 60);

        /*
         * Expected: completed 10.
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
