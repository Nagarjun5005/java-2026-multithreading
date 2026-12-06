package executorFramework._04_work_queue_implementation.implementation.queues.priority;

/**
 * An order task that also has a PRIORITY, for use with PriorityBlockingQueue.
 *
 * <h2>Why a separate task class is needed</h2>
 * A PriorityBlockingQueue must be able to compare its elements to decide which comes
 * out first. The plain OrderTask cannot be compared, so putting several of them into a
 * PriorityBlockingQueue fails with ClassCastException. This class implements Comparable
 * to provide that ordering.
 *
 * <h2>Ordering rule</h2>
 * A LOWER number means a HIGHER priority (1 = express, 3 = standard), the same way
 * "priority 1" is the most urgent in a ticket system. compareTo() returns a negative
 * number when this task should come out of the queue BEFORE the other task.
 */
public class PriorityOrderTask implements Runnable, Comparable<PriorityOrderTask> {

    private final int orderId;
    private final int priority;

    public PriorityOrderTask(int orderId, int priority) {
        this.orderId = orderId;
        this.priority = priority;
    }

    /*
     * Smaller priority value first. Integer.compare is used instead of subtracting the
     * two values, because subtraction can overflow for very large or very small numbers.
     */
    @Override
    public int compareTo(PriorityOrderTask other) {
        return Integer.compare(this.priority, other.priority);
    }

    @Override
    public void run() {
        try {
            String threadName = Thread.currentThread().getName();
            System.out.println("Order " + orderId + " (priority " + priority + ")"
                    + " | Processing STARTED   | Thread: " + threadName);

            /*
             * Simulate 5 seconds of work, the same as OrderTask.
             */
            Thread.sleep(5000);

            System.out.println("Order " + orderId + " (priority " + priority + ")"
                    + " | Processing COMPLETED | Thread: " + threadName);
        } catch (InterruptedException e) {
            /*
             * Restore the interrupt flag so the worker can see it was asked to stop.
             */
            Thread.currentThread().interrupt();
        }
    }
}
