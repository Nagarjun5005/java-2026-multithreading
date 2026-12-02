package executorFramework.withoutexecutorframework;

/**
 * Executor Framework - Introduction
 *
 * STEP 1: The "old way" - creating threads MANUALLY.
 *
 * We have three independent tasks:
 *
 *     1. Send Email
 *     2. Send SMS
 *     3. Generate Invoice
 *
 * Each task is a Runnable (WHAT should be done), defined in its own file:
 *
 *     SendEmailTask.java
 *     SendSmsTask.java
 *     GenerateInvoiceTask.java
 *
 * and each is executed by a Thread we create ourselves (WHO does it).
 *
 *     Runnable → WHAT should be done?
 *     Thread   → WHICH thread will execute it?
 */
public class ExecutorFrameworkIntroduction {

    public static void main(String[] args) throws InterruptedException {

        /*
         * Manually create ONE Thread per task.
         *
         *     new Thread(task, "thread-name")
         *
         * The name helps us see which thread ran which task.
         */
        Thread emailThread   = new Thread(new SendEmailTask(), "email-thread");
        Thread smsThread     = new Thread(new SendSmsTask(), "sms-thread");
        Thread invoiceThread = new Thread(new GenerateInvoiceTask(), "invoice-thread");

        /*
         * start() creates the new thread, which then calls run().
         * The three tasks run concurrently, so the print order may
         * differ between runs.
         */
        emailThread.start();
        smsThread.start();
        invoiceThread.start();

        /*
         * join() makes the main thread wait until each thread finishes.
         */
        emailThread.join();
        smsThread.join();
        invoiceThread.join();

        System.out.println("All tasks completed");

        /*
         * PROBLEMS with creating threads manually:
         *
         *   1. One new thread per task → 1000 tasks = 1000 threads (expensive).
         *   2. No reuse → each thread dies after its task finishes.
         *   3. We manage the lifecycle ourselves (create, start, join).
         *   4. No easy way to limit how many threads run at once.
         *
         * The Executor Framework solves these with a THREAD POOL:
         * a fixed set of reusable threads that pick up submitted tasks.
         */
    }
}
