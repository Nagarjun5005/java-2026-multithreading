package executorFramework.withoutexecutorframework;

/**
 * Task: Send an email.
 *
 * Runnable → WHAT should be done.
 * The Thread that runs it is decided elsewhere.
 */
public class SendEmailTask implements Runnable {

    @Override
    public void run() {
        System.out.println("Task: SendEmail executed by "
                + Thread.currentThread().getName());
    }
}
