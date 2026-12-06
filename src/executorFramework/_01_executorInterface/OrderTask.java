package executorFramework._01_executorInterface;

// The TASK: describes WHAT to do. It knows nothing about which thread runs it.
public class OrderTask implements Runnable {

    private final int orderId;

    public OrderTask(int orderId) {
        this.orderId = orderId;
    }

    @Override
    public void run() {
        System.out.println("Order confirmation for order #" + orderId
                + " is being processed by thread: " + Thread.currentThread().getName());
    }
}
