package com.mojang.realmsclient.gui.task;

import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.util.TimeSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.gui.task.RepeatedDelayStrategy;

@OnlyIn(Dist.CLIENT)
public class DataFetcher {
   static final Logger LOGGER = LogUtils.getLogger();
   final Executor executor;
   final TimeUnit resolution;
   final TimeSource timeSource;

   public <T> DataFetcher.Task<T> createTask(
      String arg0_m0e568aba854dc20d, Callable<T> arg1_m0e568aba854dc20d, Duration arg2_m0e568aba854dc20d, com.mojang.realmsclient.gui.task.RepeatedDelayStrategy arg3_m0e568aba854dc20d
   ) {
      long local5_1_m0e568aba854dc20d = this.resolution.convert(arg2_m0e568aba854dc20d);
      if (local5_1_m0e568aba854dc20d == 0L) {
         throw new IllegalArgumentException("Period of " + arg2_m0e568aba854dc20d + " too short for selected resolution of " + this.resolution);
      } else {
         return new DataFetcher.Task<>(arg0_m0e568aba854dc20d, arg1_m0e568aba854dc20d, local5_1_m0e568aba854dc20d, arg3_m0e568aba854dc20d);
      }
   }

   public DataFetcher.Subscription createSubscription() {
      return new DataFetcher.Subscription();
   }

   public DataFetcher(Executor arg0_mbad9612c8761dc47, TimeUnit arg1_mbad9612c8761dc47, TimeSource arg2_mbad9612c8761dc47) {
      this.executor = arg0_mbad9612c8761dc47;
      this.resolution = arg1_mbad9612c8761dc47;
      this.timeSource = arg2_mbad9612c8761dc47;
   }

   @OnlyIn(Dist.CLIENT)
   record ComputationResult<T>(Either<T, Exception> value, long time) {
   }

   @OnlyIn(Dist.CLIENT)
   class SubscribedTask<T> {
      private final DataFetcher.Task<T> task;
      private final Consumer<T> output;
      private long lastCheckTime = -1L;

      void reset() {
         this.task.reset();
         this.lastCheckTime = -1L;
      }

      SubscribedTask(DataFetcher.Task<T> arg1_mbea7b8a3c5fa6048, Consumer<T> arg2_mbea7b8a3c5fa6048) {
         this.task = arg1_mbea7b8a3c5fa6048;
         this.output = arg2_mbea7b8a3c5fa6048;
      }

      void runCallback() {
         DataFetcher.SuccessfulComputationResult<T> local1_1_mfb02caefc470d880 = this.task.lastResult;
         if (local1_1_mfb02caefc470d880 != null) {
            this.output.accept(local1_1_mfb02caefc470d880.value);
            this.lastCheckTime = local1_1_mfb02caefc470d880.time;
         }
      }

      void runCallbackIfNeeded() {
         DataFetcher.SuccessfulComputationResult<T> local1_1_mf1ad42e3c08f0870 = this.task.lastResult;
         if (local1_1_mf1ad42e3c08f0870 != null && this.lastCheckTime < local1_1_mf1ad42e3c08f0870.time) {
            this.output.accept(local1_1_mf1ad42e3c08f0870.value);
            this.lastCheckTime = local1_1_mf1ad42e3c08f0870.time;
         }
      }

      void update(long arg0_m172f5ac84c2117bd) {
         this.task.updateIfNeeded(arg0_m172f5ac84c2117bd);
         this.runCallbackIfNeeded();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class Subscription {
      private final List<DataFetcher.SubscribedTask<?>> subscriptions = new ArrayList<>();

      public void forceUpdate() {
         for (DataFetcher.SubscribedTask<?> local2_2_m372917f4740f9024 : this.subscriptions) {
            local2_2_m372917f4740f9024.runCallback();
         }
      }

      public void tick() {
         for (DataFetcher.SubscribedTask<?> local2_2_m76d2de8083ac88e7 : this.subscriptions) {
            local2_2_m76d2de8083ac88e7.update(DataFetcher.this.timeSource.get(DataFetcher.this.resolution));
         }
      }

      public void reset() {
         for (DataFetcher.SubscribedTask<?> local2_2_mc8f1c66a1cbd8216 : this.subscriptions) {
            local2_2_mc8f1c66a1cbd8216.reset();
         }
      }

      public <T> void subscribe(DataFetcher.Task<T> arg0_m49c463c6f5b2aa54, Consumer<T> arg1_m49c463c6f5b2aa54) {
         DataFetcher.SubscribedTask<T> local3_1_m49c463c6f5b2aa54 = DataFetcher.this.new SubscribedTask<>(arg0_m49c463c6f5b2aa54, arg1_m49c463c6f5b2aa54);
         this.subscriptions.add(local3_1_m49c463c6f5b2aa54);
         local3_1_m49c463c6f5b2aa54.runCallbackIfNeeded();
      }
   }

   @OnlyIn(Dist.CLIENT)
   record SuccessfulComputationResult<T>(T value, long time) {
   }

   @OnlyIn(Dist.CLIENT)
   public class Task<T> {
      private final String id;
      private final Callable<T> updater;
      private final long period;
      private final com.mojang.realmsclient.gui.task.RepeatedDelayStrategy repeatStrategy;
      @Nullable
      private CompletableFuture<DataFetcher.ComputationResult<T>> pendingTask;
      @Nullable
      DataFetcher.SuccessfulComputationResult<T> lastResult;
      private long nextUpdate = -1L;

      public void reset() {
         this.pendingTask = null;
         this.lastResult = null;
         this.nextUpdate = -1L;
      }

      void updateIfNeeded(long arg0_m8c73457faa966e9d) {
         if (this.pendingTask != null) {
            DataFetcher.ComputationResult<T> local3_1_m8c73457faa966e9d = this.pendingTask.getNow(null);
            if (local3_1_m8c73457faa966e9d == null) {
               return;
            }

            this.pendingTask = null;
            long local4_3_m8c73457faa966e9d = local3_1_m8c73457faa966e9d.time;
            local3_1_m8c73457faa966e9d.value().ifLeft(arg1_m5eaba975d1628462 -> {
               this.lastResult = new DataFetcher.SuccessfulComputationResult<>((T)arg1_m5eaba975d1628462, local4_3_m8c73457faa966e9d);
               this.nextUpdate = local4_3_m8c73457faa966e9d + this.period * this.repeatStrategy.delayCyclesAfterSuccess();
            }).ifRight(arg1_m29499511380c4f43 -> {
               long local4_1_m29499511380c4f43 = this.repeatStrategy.delayCyclesAfterFailure();
               DataFetcher.LOGGER.warn("Failed to process task {}, will repeat after {} cycles", this.id, local4_1_m29499511380c4f43, arg1_m29499511380c4f43);
               this.nextUpdate = local4_3_m8c73457faa966e9d + this.period * local4_1_m29499511380c4f43;
            });
         }

         if (this.nextUpdate <= arg0_m8c73457faa966e9d) {
            this.pendingTask = CompletableFuture.supplyAsync(() -> {
               try {
                  T local1_1_m96eb84b90dadbafa = this.updater.call();
                  long local2_2_m96eb84b90dadbafa = DataFetcher.this.timeSource.get(DataFetcher.this.resolution);
                  return new DataFetcher.ComputationResult<>(Either.left(local1_1_m96eb84b90dadbafa), local2_2_m96eb84b90dadbafa);
               } catch (Exception local1_5_m96eb84b90dadbafa) {
                  long local2_6_m96eb84b90dadbafa = DataFetcher.this.timeSource.get(DataFetcher.this.resolution);
                  return new DataFetcher.ComputationResult<>(Either.right(local1_5_m96eb84b90dadbafa), local2_6_m96eb84b90dadbafa);
               }
            }, DataFetcher.this.executor);
         }
      }

      Task(String arg1_md9061b231d1c76cd, Callable<T> arg2_md9061b231d1c76cd, long arg3_md9061b231d1c76cd, com.mojang.realmsclient.gui.task.RepeatedDelayStrategy arg4_md9061b231d1c76cd) {
         this.id = arg1_md9061b231d1c76cd;
         this.updater = arg2_md9061b231d1c76cd;
         this.period = arg3_md9061b231d1c76cd;
         this.repeatStrategy = arg4_md9061b231d1c76cd;
      }
   }
}
