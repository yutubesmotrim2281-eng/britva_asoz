package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import org.slf4j.Logger;

public class ThreadingDetector {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final String name;
   private final Semaphore lock = new Semaphore(1);
   private final Lock stackTraceLock = new ReentrantLock();
   @Nullable
   private volatile Thread threadThatFailedToAcquire;
   @Nullable
   private volatile ReportedException fullException;

   public static ReportedException makeThreadingException(String arg0_m4c5164c2d0585d83, @Nullable Thread arg1_m4c5164c2d0585d83) {
      String local2_1_m4c5164c2d0585d83 = Stream.of(Thread.currentThread(), arg1_m4c5164c2d0585d83)
         .filter(Objects::nonNull)
         .map(ThreadingDetector::stackTrace)
         .collect(Collectors.joining("\n"));
      String local3_2_m4c5164c2d0585d83 = "Accessing " + arg0_m4c5164c2d0585d83 + " from multiple threads";
      CrashReport local4_3_m4c5164c2d0585d83 = new CrashReport(local3_2_m4c5164c2d0585d83, new IllegalStateException(local3_2_m4c5164c2d0585d83));
      CrashReportCategory local5_4_m4c5164c2d0585d83 = local4_3_m4c5164c2d0585d83.addCategory("Thread dumps");
      local5_4_m4c5164c2d0585d83.setDetail("Thread dumps", local2_1_m4c5164c2d0585d83);
      LOGGER.error("Thread dumps: \n" + local2_1_m4c5164c2d0585d83);
      return new ReportedException(local4_3_m4c5164c2d0585d83);
   }

   public void checkAndLock() {
      boolean local1_1_m92c766f143b7fa42 = false;

      try {
         this.stackTraceLock.lock();
         if (!this.lock.tryAcquire()) {
            this.threadThatFailedToAcquire = Thread.currentThread();
            local1_1_m92c766f143b7fa42 = true;
            this.stackTraceLock.unlock();

            try {
               this.lock.acquire();
            } catch (InterruptedException local2_5_m92c766f143b7fa42) {
               Thread.currentThread().interrupt();
            }

            throw this.fullException;
         }
      } finally {
         if (!local1_1_m92c766f143b7fa42) {
            this.stackTraceLock.unlock();
         }
      }
   }

   public void checkAndUnlock() {
      try {
         this.stackTraceLock.lock();
         Thread local1_1_me8aff1ea9144388a = this.threadThatFailedToAcquire;
         if (local1_1_me8aff1ea9144388a != null) {
            ReportedException local2_2_me8aff1ea9144388a = makeThreadingException(this.name, local1_1_me8aff1ea9144388a);
            this.fullException = local2_2_me8aff1ea9144388a;
            this.lock.release();
            throw local2_2_me8aff1ea9144388a;
         }

         this.lock.release();
      } finally {
         this.stackTraceLock.unlock();
      }
   }

   private static String stackTrace(Thread arg0_m0fdcd20b5d34ea3c) {
      return arg0_m0fdcd20b5d34ea3c.getName()
         + ": \n\tat "
         + Arrays.stream(arg0_m0fdcd20b5d34ea3c.getStackTrace()).map(Object::toString).collect(Collectors.joining("\n\tat "));
   }

   public ThreadingDetector(String arg0_m211c41e55663ce60) {
      this.name = arg0_m211c41e55663ce60;
   }
}
