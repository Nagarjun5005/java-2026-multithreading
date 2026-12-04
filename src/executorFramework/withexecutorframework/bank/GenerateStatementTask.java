package executorFramework.withexecutorframework.bank;

/**
 * Task: generate the monthly statement for ONE customer.
 *
 * The customer name comes in through the constructor,
 * so this one class covers every customer.
 */
public class GenerateStatementTask implements Runnable {

    // final: set once in the constructor, then only read (safe to share across threads)
    private final String name;

    public GenerateStatementTask(String name) {
        this.name = name;
    }

    @Override
    public void run() {
        System.out.println("started--" + name + "--" + Thread.currentThread().getName());
        try {
            Thread.sleep(1000); // simulate ~1s of work
        } catch (InterruptedException e) {
            /*
             * Catching InterruptedException CLEARS the thread's interrupted flag.
             * Set it again so the pool (or whoever interrupted us) can still see it,
             * then stop this task.
             */
            Thread.currentThread().interrupt();
            System.out.println("cancelled--" + name + "--" + Thread.currentThread().getName());
            return;
        }

        System.out.println("finished--" + name + "--" + Thread.currentThread().getName());
    }
}
