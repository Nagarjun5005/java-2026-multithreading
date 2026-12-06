package executorFramework._04_work_queue_implementation.implementation.queues;

import executorFramework._03_practice.OrderTask;

import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * QUEUE 3 OF 4: SynchronousQueue (ZERO capacity, a direct hand-off).
 *
 * <h2>What this queue is</h2>
 * A "queue" that cannot hold anything. It is a meeting point between two threads:
 * offer(task) succeeds only if another thread is ALREADY waiting in take() or poll()
 * at that exact moment, and the task is handed straight to it. If no thread is
 * waiting, offer() returns false at once. size() is always 0.
 *
 * <h2>Why it matters for ThreadPoolExecutor</h2>
 * Recall the four steps the pool runs for every new task:
 * <ol>
 *   <li>Fewer than CORE workers? Create a new worker.</li>
 *   <li>Otherwise, put the task in the QUEUE.</li>
 *   <li>Queue refused it and fewer than MAX workers? Create an extra worker.</li>
 *   <li>Queue refused it and at MAX? Reject.</li>
 * </ol>
 * In step 2, the "queue" accepts the task only if an IDLE worker is waiting for work.
 * If every worker is busy, the hand-off fails and the pool jumps straight to step 3:
 * new work either goes to an idle worker, or to a brand-new worker, or is rejected.
 * Tasks NEVER wait in line.
 *
 * <h2>Configuration: core 2, max 4, zero-capacity queue, each task takes 5 s</h2>
 * <pre>
 *  Order | Workers | Queue | What happens
 *  ------+---------+-------+--------------------------------------------------
 *  101   | 1       | 0     | step 1: new core worker
 *  102   | 2       | 0     | step 1: new core worker
 *  103   | 3       | 0     | both workers busy, hand-off fails: extra worker
 *  104   | 4       | 0     | hand-off fails: extra worker, pool at MAX
 *  105   | 4       | 0     | hand-off fails, at MAX: REJECTED
 *  ...   | 4       | 0     | REJECTED
 *  110   | 4       | 0     | REJECTED
 * </pre>
 * Accepted = max workers + 0 queue slots = 4. Rejected = 6.
 * All 4 accepted orders run at the same time, so the run takes about 5 s.
 *
 * <h2>Things to notice in the output</h2>
 * <ul>
 *   <li>The queue size is always 0, even while the pool is completely busy.</li>
 *   <li>Many more rejections than with ArrayBlockingQueue, because there is no buffer.</li>
 *   <li>Every accepted order starts immediately; none of them waits.</li>
 * </ul>
 *
 * <h2>Trade-offs</h2>
 * <ul>
 *   <li>Good: lowest latency. A task either starts right now or you know straight
 *       away that it cannot.</li>
 *   <li>Cost: with a small max size, bursts are rejected quickly.</li>
 *   <li>This is how Executors.newCachedThreadPool() is built: core 0, max
 *       Integer.MAX_VALUE, 60 s keep-alive, SynchronousQueue. It never rejects, because
 *       it creates a new thread whenever no idle one is waiting. Under a heavy burst
 *       that can mean thousands of threads, which is its own danger.</li>
 * </ul>
 */
public class SynchronousQueueDemo {

    public static void main(String[] args) {

        /*
         * Same core and max as before. The SynchronousQueue makes the pool create
         * extra workers immediately instead of buffering tasks.
         */
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2,                                  /* core pool size */
                4,                                  /* max pool size: reached after only 2 more orders */
                10, TimeUnit.SECONDS,               /* keep-alive for idle EXTRA workers */
                new SynchronousQueue<>()            /* zero capacity: direct hand-off only */
        );

        for (int orderId = 101; orderId <= 110; orderId++) {
            try {
                executor.execute(new OrderTask(orderId));
                System.out.println("Order " + orderId + " submitted successfully");
            } catch (RejectedExecutionException e) {
                /*
                 * All 4 workers are busy and there is nowhere to wait.
                 */
                System.out.println("Order " + orderId + " REJECTED");
            }
        }

        /*
         * Expected snapshot: pool size 4, active 4, queue 0, completed 0.
         */
        printMetrics("After all submissions", executor);

        shutdownAndWait(executor, 30);

        /*
         * Expected: completed 4. The other 6 orders were rejected.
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
