package executorFramework._01_executorInterface._02_practice;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;

// EXECUTION STRATEGY: a fixed number of worker threads, reused for every submitted task.
// It is producer-consumer: execute() is the producer, the workers are the consumers,
// and the task queue is the shared buffer between them.
public class ThreadPoolExecutorStrategy implements Executor {

    // Special marker task. When a worker takes it from the queue, the worker stops.
    private static final Runnable POISON_PILL = () -> { };

    private final BlockingQueue<Runnable> taskQueue = new LinkedBlockingQueue<>();
    private final Thread[] workers;
    private volatile boolean isShutdown = false;

    public ThreadPoolExecutorStrategy(int poolSize) {
        workers = new Thread[poolSize];

        // Workers are created ONCE, here, not in execute().
        for (int i = 0; i < poolSize; i++) {
            workers[i] = new Thread(this::workerLoop, "order-worker-" + (i + 1));
            workers[i].start();
        }
    }

    // Producer side: only puts the task in the queue and returns immediately.
    @Override
    public void execute(Runnable command) {
        if (command == null) {
            throw new NullPointerException("task must not be null");
        }
        if (isShutdown) {
            throw new IllegalStateException("executor is shut down; task rejected");
        }
        taskQueue.offer(command); // unbounded queue, so this always succeeds
    }

    // Consumer side: each worker runs this loop for its whole life.
    private void workerLoop() {
        try {
            while (true) {
                Runnable task = taskQueue.take(); // waits (no CPU) while the queue is empty

                if (task == POISON_PILL) {
                    return; // asked to stop
                }

                try {
                    task.run(); // run() directly; this worker IS the thread
                } catch (RuntimeException e) {
                    // One failing task must not kill the worker, or the pool would shrink.
                    System.err.println(Thread.currentThread().getName()
                            + " caught exception from task: " + e);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // restore the flag and let the worker end
        }
    }

    // Graceful shutdown: no new tasks are accepted, already queued tasks still run.
    // One poison pill per worker goes in BEHIND the queued tasks, so every worker
    // finishes the real work first, then gets a pill and exits.
    public void shutdown() {
        isShutdown = true;
        for (int i = 0; i < workers.length; i++) {
            taskQueue.offer(POISON_PILL);
        }
    }

    // Waits until every worker thread has finished.
    public void awaitTermination() throws InterruptedException {
        for (Thread worker : workers) {
            worker.join();
        }
    }
}
