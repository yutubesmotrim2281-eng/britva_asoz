package net.minecraft.server.packs.resources;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.Util;
import net.minecraft.util.Unit;

public class SimpleReloadInstance<S> implements ReloadInstance {
   private static final int PREPARATION_PROGRESS_WEIGHT = 2;
   private static final int EXTRA_RELOAD_PROGRESS_WEIGHT = 2;
   private static final int LISTENER_PROGRESS_WEIGHT = 1;
   protected final CompletableFuture<Unit> allPreparations = new CompletableFuture<>();
   protected CompletableFuture<List<S>> allDone;
   final Set<PreparableReloadListener> preparingListeners;
   private final int listenerCount;
   private int startedReloads;
   private int finishedReloads;
   private final AtomicInteger startedTaskCounter = new AtomicInteger();
   private final AtomicInteger doneTaskCounter = new AtomicInteger();

   @Override
   public CompletableFuture<?> done() {
      return this.allDone;
   }

   protected SimpleReloadInstance(
      Executor arg0_mb218a617d95495d3,
      final Executor arg1_mb218a617d95495d3,
      ResourceManager arg2_mb218a617d95495d3,
      List<PreparableReloadListener> arg3_mb218a617d95495d3,
      SimpleReloadInstance.StateFactory<S> arg4_mb218a617d95495d3,
      CompletableFuture<Unit> arg5_mb218a617d95495d3
   ) {
      this.listenerCount = arg3_mb218a617d95495d3.size();
      this.startedTaskCounter.incrementAndGet();
      arg5_mb218a617d95495d3.thenRun(this.doneTaskCounter::incrementAndGet);
      List<CompletableFuture<S>> local7_1_mb218a617d95495d3 = Lists.newArrayList();
      CompletableFuture<?> local8_2_mb218a617d95495d3 = arg5_mb218a617d95495d3;
      this.preparingListeners = Sets.newHashSet(arg3_mb218a617d95495d3);

      for (final PreparableReloadListener local10_4_mb218a617d95495d3 : arg3_mb218a617d95495d3) {
         final CompletableFuture<?> local11_5_mb218a617d95495d3 = local8_2_mb218a617d95495d3;
         CompletableFuture<S> local12_6_mb218a617d95495d3 = arg4_mb218a617d95495d3.create(
            new PreparableReloadListener.PreparationBarrier() {
               @Override
               public <T> CompletableFuture<T> wait(T var1) {
                  arg1_mb218a617d95495d3.execute(() -> {
                     SimpleReloadInstance.this.preparingListeners.remove(local10_4_mb218a617d95495d3);
                     if (SimpleReloadInstance.this.preparingListeners.isEmpty()) {
                        SimpleReloadInstance.this.allPreparations.complete(Unit.INSTANCE);
                     }
                  });
                  return SimpleReloadInstance.this.allPreparations
                     .thenCombine((CompletionStage<? extends T>)local11_5_mb218a617d95495d3, (var1x, var2) -> (T)var1);
               }
            },
            arg2_mb218a617d95495d3,
            local10_4_mb218a617d95495d3,
            arg1_m322e4db102f12198 -> {
               this.startedTaskCounter.incrementAndGet();
               arg0_mb218a617d95495d3.execute(() -> {
                  arg1_m322e4db102f12198.run();
                  this.doneTaskCounter.incrementAndGet();
               });
            },
            arg1_m8d7569c0db283668 -> {
               this.startedReloads++;
               arg1_mb218a617d95495d3.execute(() -> {
                  arg1_m8d7569c0db283668.run();
                  this.finishedReloads++;
               });
            }
         );
         local7_1_mb218a617d95495d3.add(local12_6_mb218a617d95495d3);
         local8_2_mb218a617d95495d3 = local12_6_mb218a617d95495d3;
      }

      this.allDone = Util.sequenceFailFast(local7_1_mb218a617d95495d3);
   }

   public static SimpleReloadInstance<Void> of(
      ResourceManager arg0_m8d6bd0684a6224e2,
      List<PreparableReloadListener> arg1_m8d6bd0684a6224e2,
      Executor arg2_m8d6bd0684a6224e2,
      Executor arg3_m8d6bd0684a6224e2,
      CompletableFuture<Unit> arg4_m8d6bd0684a6224e2
   ) {
      return new SimpleReloadInstance<>(
         arg2_m8d6bd0684a6224e2,
         arg3_m8d6bd0684a6224e2,
         arg0_m8d6bd0684a6224e2,
         arg1_m8d6bd0684a6224e2,
         (arg1_m6e3c3995f8cae042, arg2_m6e3c3995f8cae042, arg3_m6e3c3995f8cae042, arg4_m6e3c3995f8cae042, arg5_m6e3c3995f8cae042) -> arg3_m6e3c3995f8cae042.reload(
            arg1_m6e3c3995f8cae042, arg2_m6e3c3995f8cae042, arg2_m8d6bd0684a6224e2, arg5_m6e3c3995f8cae042
         ),
         arg4_m8d6bd0684a6224e2
      );
   }

   @Override
   public float getActualProgress() {
      int local1_1_mfc8090e8693929e3 = this.listenerCount - this.preparingListeners.size();
      float local2_2_mfc8090e8693929e3 = this.doneTaskCounter.get() * 2 + this.finishedReloads * 2 + local1_1_mfc8090e8693929e3 * 1;
      float local3_3_mfc8090e8693929e3 = this.startedTaskCounter.get() * 2 + this.startedReloads * 2 + this.listenerCount * 1;
      return local2_2_mfc8090e8693929e3 / local3_3_mfc8090e8693929e3;
   }

   public static ReloadInstance create(
      ResourceManager arg0_md3c949de2005c19b,
      List<PreparableReloadListener> arg1_md3c949de2005c19b,
      Executor arg2_md3c949de2005c19b,
      Executor arg3_md3c949de2005c19b,
      CompletableFuture<Unit> arg4_md3c949de2005c19b,
      boolean arg5_md3c949de2005c19b
   ) {
      return arg5_md3c949de2005c19b
         ? new ProfiledReloadInstance(arg0_md3c949de2005c19b, arg1_md3c949de2005c19b, arg2_md3c949de2005c19b, arg3_md3c949de2005c19b, arg4_md3c949de2005c19b)
         : of(arg0_md3c949de2005c19b, arg1_md3c949de2005c19b, arg2_md3c949de2005c19b, arg3_md3c949de2005c19b, arg4_md3c949de2005c19b);
   }

   protected interface StateFactory<S> {
      CompletableFuture<S> create(
         PreparableReloadListener.PreparationBarrier var1, ResourceManager var2, PreparableReloadListener var3, Executor var4, Executor var5
      );
   }
}
