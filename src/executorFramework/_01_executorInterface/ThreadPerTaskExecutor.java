package executorFramework._01_executorInterface;

import java.util.concurrent.Executor;

// An EXECUTION STRATEGY: every submitted task gets its own brand-new thread.
// Creating the thread here (not in main) keeps main free of thread-management details.
public class ThreadPerTaskExecutor implements Executor {

    @Override
    public void execute(Runnable command) {
        new Thread(command).start();
    }
}
