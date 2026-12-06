package executorFramework._04_work_queue_implementation.implementation;

public class OrderTask implements Runnable{


    private final int orderId;

    public OrderTask(int orderId) {
        this.orderId = orderId;
    }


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
