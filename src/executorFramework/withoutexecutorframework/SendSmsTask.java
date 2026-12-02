package executorFramework.withoutexecutorframework;

/**
 * Task: Send an SMS.
 *
 * Runnable → WHAT should be done.
 * The Thread that runs it is decided elsewhere.
 */
public class SendSmsTask implements Runnable {

    @Override
    public void run() {
        System.out.println("Task: SendSms executed by "
                + Thread.currentThread().getName());
    }
}
