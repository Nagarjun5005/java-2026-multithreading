package executorFramework.withoutexecutorframework;

/**
 * Task: Generate an invoice.
 *
 * Runnable → WHAT should be done.
 * The Thread that runs it is decided elsewhere.
 */
public class GenerateInvoiceTask implements Runnable {

    @Override
    public void run() {
        System.out.println("Task: GenerateInvoice executed by "
                + Thread.currentThread().getName());
    }
}
