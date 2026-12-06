package executorFramework._03_practice;

/**
 * THE TASK: describes WHAT one unit of work is (processing one order).
 *
 * <p>This class knows nothing about thread pools, queues or how many workers exist.
 * That decision belongs to the executor configured in {@link OrderMain}. Keeping the two
 * apart means the same task could run on a direct executor, a thread-per-task executor,
 * our hand-made pool from exercise 02, or the JDK's ThreadPoolExecutor, without changes.
 *
 * <p>The 5-second sleep is deliberate. It keeps each worker busy long enough for all
 * 10 submissions to happen while the first tasks are still running, so the pool is
 * forced through every stage: core workers, then queue, then extra workers, then rejection.
 */
public class OrderTask implements Runnable {

    // final: set once in the constructor and never changed, so it is safe to read from
    // whichever worker thread ends up running this task.
    private final int orderId;

    public OrderTask(int orderId) {
        this.orderId = orderId;
    }

    /**
     * Called by a pool WORKER thread, never by main. The executor's worker calls run()
     * directly; it does not start a new thread for this task.
     */
    @Override
    public void run() {
        try {
            // The worker's name (e.g. "pool-1-thread-3") shows which worker picked up
            // this order. The same name appearing for several orders proves reuse.
            String threadName = Thread.currentThread().getName();

            System.out.println("Order " + orderId
                    + " | Processing STARTED | Thread: " + threadName);

            // Simulates 5 seconds of real work (payment, stock check, email...).
            // While sleeping, this worker counts as "active" in getActiveCount().
            Thread.sleep(5000);

            System.out.println("Order " + orderId
                    + " | Processing COMPLETED | Thread: " + threadName);

        } catch (InterruptedException e) {
            // An interrupt means "please stop", e.g. someone called shutdownNow().
            // Catching the exception clears the interrupt flag, so we set it again.
            // That way the worker thread (the code that called run()) can still see
            // that it was interrupted and react to it.
            Thread.currentThread().interrupt();
        }
    }
}
