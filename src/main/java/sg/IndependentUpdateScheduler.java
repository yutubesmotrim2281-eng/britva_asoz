package sg;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class IndependentUpdateScheduler {
   private static sg.IndependentUpdateScheduler instance;
   private final ConcurrentHashMap<String, sg.IndependentUpdateScheduler.UpdateTask> tasks = new ConcurrentHashMap<>();
   private final AtomicBoolean running = new AtomicBoolean(false);
   private Thread worker;
   public static final long POLL_INTERVAL_MS = 5L;
   private static final String WORKER_NAME = "Fipies-Independent-Updait";
   private static final long JOIN_TIMEOUT_MS = 100L;
   private static final long INITIAL_NEXT_DELAY = Long.MAX_VALUE;
   private static final long NO_PENDING_DELAY = Long.MAX_VALUE;
   private static final long MAX_SLEEP_MS = 5L;

   public void schedule(String key, Runnable action, long intervalMillis) {
      this.tasks.put(key, new sg.IndependentUpdateScheduler.UpdateTask(action, intervalMillis));
      this.startWorker();
   }

   private void startWorker() {
      if (this.running.compareAndSet(false, true)) {
         this.worker = new Thread(this::runWorker, WORKER_NAME);
         this.worker.setDaemon(true);
         this.worker.start();
      }
   }

   public static synchronized sg.IndependentUpdateScheduler getInstance() {
      if (instance == null) {
         instance = new sg.IndependentUpdateScheduler();
      }

      return instance;
   }

   private void stopWorker() {
      if (this.running.compareAndSet(true, false) && this.worker != null) {
         this.worker.interrupt();

         try {
            this.worker.join(JOIN_TIMEOUT_MS);
         } catch (InterruptedException joinInterrupted) {
            Thread.currentThread().interrupt();
         }
      }
   }

   private void runWorker() {
      while (this.running.get() && !Thread.currentThread().isInterrupted()) {
         try {
            long nowMillis = System.currentTimeMillis();
            long nextDelay = INITIAL_NEXT_DELAY;

            for (sg.IndependentUpdateScheduler.UpdateTask task : this.tasks.values()) {
               long elapsedMillis = nowMillis - task.lastRunMillis;
               if (elapsedMillis >= task.intervalMillis) {
                  try {
                     task.action.run();
                     task.lastRunMillis = nowMillis;
                  } catch (Exception taskFailure) {
                     System.err.println("Error: " + taskFailure.getMessage());
                     taskFailure.printStackTrace();
                  }
               }

               long remainingMillis = task.intervalMillis - elapsedMillis;
               if (remainingMillis > 0L) {
                  nextDelay = Math.min(nextDelay, remainingMillis);
               }
            }

            if (nextDelay == NO_PENDING_DELAY) {
               nextDelay = 1L;
            }

            Thread.sleep(Math.min(nextDelay, MAX_SLEEP_MS));
         } catch (InterruptedException workerInterrupted) {
            break;
         } catch (Exception schedulerFailure) {
            System.err.println("Error: " + schedulerFailure.getMessage());
            schedulerFailure.printStackTrace();
         }
      }
   }

   public void remove(String key) {
      this.tasks.remove(key);
      if (this.tasks.isEmpty()) {
         this.stopWorker();
      }
   }

   public void clear() {
      this.tasks.clear();
      this.stopWorker();
   }

   private static class UpdateTask {
      final Runnable action;
      volatile long intervalMillis;
      volatile long lastRunMillis;

      UpdateTask(Runnable action, long intervalMillis) {
         this.action = action;
         this.intervalMillis = intervalMillis;
         this.lastRunMillis = System.currentTimeMillis();
      }
   }
}
