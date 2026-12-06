package executorFramework._03_practice;

import java.util.concurrent.*;

/**
 * THE EXECUTION STRATEGY: configures a JDK ThreadPoolExecutor and submits 10 orders to it.
 *
 * <h2>How ThreadPoolExecutor decides what to do with each new task</h2>
 * Every call to execute() goes through these checks, in this order:
 * <ol>
 *   <li>Fewer than CORE (2) workers exist? -> create a new worker and give it the task.</li>
 *   <li>Otherwise, is there room in the QUEUE (3)? -> put the task in the queue.</li>
 *   <li>Queue full, but fewer than MAX (4) workers? -> create an EXTRA worker for the task.</li>
 *   <li>Queue full AND max workers reached? -> REJECT the task (AbortPolicy throws
 *       RejectedExecutionException).</li>
 * </ol>
 * The surprise for most people: extra workers are created only when the queue is FULL,
 * not as soon as the core workers are busy.
 *
 * <h2>What happens to the 10 orders (each takes 5 s, all submitted within milliseconds)</h2>
 * <pre>
 *  Order  | Pool workers | Queue | Result
 *  -------+--------------+-------+---------------------------------------------
 *  101    | 1            | 0     | rule 1: new core worker thread-1 runs it
 *  102    | 2            | 0     | rule 1: new core worker thread-2 runs it
 *  103    | 2            | 1     | rule 2: core full -> queued
 *  104    | 2            | 2     | rule 2: queued
 *  105    | 2            | 3     | rule 2: queued (queue now FULL)
 *  106    | 3            | 3     | rule 3: queue full -> extra worker thread-3
 *  107    | 4            | 3     | rule 3: extra worker thread-4 (pool now at MAX)
 *  108    | 4            | 3     | rule 4: REJECTED
 *  109    | 4            | 3     | rule 4: REJECTED
 *  110    | 4            | 3     | rule 4: REJECTED
 * </pre>
 * Capacity = max workers (4) + queue slots (3) = 7 accepted tasks; the other 3 are rejected.
 *
 * <p>Note: orders 106 and 107 START before 103-105, even though they were submitted later.
 * They went straight to brand-new workers, while 103-105 wait in the queue until any worker
 * finishes its first task. A thread pool does not guarantee first-come, first-served.
 */
public class OrderMain {
    public static void main(String[] args) {

        // ---------------------------------------------------------------------------------
        // 1. CONFIGURE THE POOL
        // ---------------------------------------------------------------------------------
        // No ThreadFactory is passed, so the default one names workers "pool-1-thread-N".
        // No RejectedExecutionHandler is passed, so the default AbortPolicy is used:
        // execute() throws RejectedExecutionException when the pool is saturated.
        //
        // Workers are NOT created here. A ThreadPoolExecutor starts with 0 threads and
        // creates them lazily, one per execute() call, until it reaches the core size.
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2,                              // Core pool size: workers kept alive even when idle
                4,                              // Maximum pool size: hard upper limit on workers
                10,                             // Keep-alive time: how long an EXTRA (non-core)
                TimeUnit.SECONDS,               //   worker may sit idle before it is removed
                new ArrayBlockingQueue<>(3)     // Bounded work queue: at most 3 waiting tasks.
                // Queue capacity: 3            //   Bounded = the pool can grow past core size
        );                                      //   and can reject. With an UNBOUNDED queue it
                                                //   would never fill, so the pool would never
                                                //   grow beyond 2 workers and never reject.

        // ---------------------------------------------------------------------------------
        // 2. SUBMIT 10 ORDERS "ALMOST SIMULTANEOUSLY"
        // ---------------------------------------------------------------------------------
        // This loop finishes in a few milliseconds; every task takes 5 seconds. So when
        // order 110 is submitted, orders 101/102 are still running. That is what lets us
        // see the queue fill up, the pool grow and the rejections (see the table above).
        //
        // execute() never waits for a task to finish. It either hands the task over
        // (to a new worker or the queue) and returns at once, or throws if rejected.
       for(int orderId = 101; orderId <=110; orderId++){

           try {
               executor.execute(new OrderTask(orderId));
               // "submitted" = accepted by the pool. It does NOT mean it has started
               // running: orders 103-105 are only sitting in the queue at this point.
               System.out.println("Order " + orderId + " submitted successfully");

           } catch (RejectedExecutionException e) {
               // AbortPolicy: 4 workers busy + queue holding 3 = no room left.
               // Catching it here keeps main alive, so we can report the rejection and
               // continue with the remaining orders instead of crashing.
               // In a real system you might retry, save the order for later, or return
               // "server busy, try again" to the customer.
               System.out.println("Order " + orderId + " rejected!");

           }



       }

        // ---------------------------------------------------------------------------------
        // 3. SNAPSHOT OF THE POOL RIGHT AFTER ALL SUBMISSIONS
        // ---------------------------------------------------------------------------------
        // Expected: pool size 4, active 4, queue 3, completed 0.
        // All of these numbers are approximate "live" snapshots: worker threads keep running
        // while we read them, and the workers' STARTED lines can interleave with these
        // printouts (you can see that in the console output).
        System.out.println("\n----- Executor Metrics -----");
        System.out.println("Pool Size       : " + executor.getPoolSize());          // workers that exist (busy or idle)
        System.out.println("Active Threads  : " + executor.getActiveCount());       // workers running a task right now
        System.out.println("Queue Size      : " + executor.getQueue().size());      // tasks accepted but still waiting
        System.out.println("Completed Tasks : " + executor.getCompletedTaskCount()); // tasks finished so far


        // ---------------------------------------------------------------------------------
        // 4. GRACEFUL SHUTDOWN
        // ---------------------------------------------------------------------------------
        // shutdown():
        //   - stops accepting NEW tasks (a later execute() would be rejected)
        //   - does NOT interrupt running tasks
        //   - still runs everything already in the queue (orders 103, 104, 105)
        //   - returns immediately; it does not wait for anything
        //
        // What happens next, roughly:
        //   t = 0 s  : 101, 102, 106, 107 running; 103, 104, 105 queued
        //   t ~ 5 s  : those 4 finish; 3 of the free workers take 103, 104, 105 from the
        //              queue; the 4th finds the queue empty and, because we are shutting
        //              down, exits at once
        //   t ~ 10 s : 103-105 finish, the queue is empty, the remaining workers exit
        //              -> executor TERMINATED
        //
        // Keep-alive note: an idle EXTRA worker normally waits up to 10 s before it is
        // removed. Here that wait never happens, because shutdown() makes every idle worker
        // (core ones included) exit as soon as the queue is empty. To actually SEE keep-alive,
        // you would have to print getPoolSize() a few times over ~25 s BEFORE calling
        // shutdown(): it would stay at 4 while busy, then drop back to 2 about 10 s after
        // the extra workers go idle.
        executor.shutdown();

        try {
            // awaitTermination() BLOCKS main until one of these happens:
            //   - all tasks have finished and all workers have exited -> returns true
            //   - 30 seconds pass first                               -> returns false
            // Our work needs about 10 s (two "rounds" of 5 s), so 30 s is a safe margin.
            if (executor.awaitTermination(30, TimeUnit.SECONDS)) {
                System.out.println("\nAll orders processed. Executor terminated.");
            } else {
                // Something is taking too long. shutdownNow() interrupts the running
                // workers (OrderTask's sleep throws InterruptedException), removes the
                // tasks still waiting in the queue and returns them as a List<Runnable>.
                System.out.println("\nTimeout reached. Forcing shutdown.");
                executor.shutdownNow();
            }

        } catch (InterruptedException e) {
            // main itself was interrupted while waiting. Force-stop the pool, and set
            // main's interrupt flag again so code further up can see what happened.
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }


        // ---------------------------------------------------------------------------------
        // 5. FINAL STATE
        // ---------------------------------------------------------------------------------
        // Completed = 7: the 7 accepted orders. The 3 rejected orders never entered the
        // pool, so they are not counted anywhere.
        // Terminated = true: shutdown was called, the queue is empty and all workers exited.
        System.out.println("\n----- Final Metrics -----");
        System.out.println("Completed Tasks : " + executor.getCompletedTaskCount());
        System.out.println("Terminated      : " + executor.isTerminated());





    }
}
