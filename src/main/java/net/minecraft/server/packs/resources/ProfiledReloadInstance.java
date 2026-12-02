package net.minecraft.server.packs.resources;

import com.google.common.base.Stopwatch;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.Util;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public class ProfiledReloadInstance extends SimpleReloadInstance<ProfiledReloadInstance.State> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Stopwatch total = Stopwatch.createUnstarted();

   private List<ProfiledReloadInstance.State> finish(List<ProfiledReloadInstance.State> arg0_m5647e615b1272d67) {
      this.total.stop();
      long local2_1_m5647e615b1272d67 = 0L;
      LOGGER.info("Resource reload finished after {} ms", this.total.elapsed(TimeUnit.MILLISECONDS));

      for (ProfiledReloadInstance.State local5_3_m5647e615b1272d67 : arg0_m5647e615b1272d67) {
         long local6_4_m5647e615b1272d67 = TimeUnit.NANOSECONDS.toMillis(local5_3_m5647e615b1272d67.preparationNanos.get());
         long local8_5_m5647e615b1272d67 = TimeUnit.NANOSECONDS.toMillis(local5_3_m5647e615b1272d67.reloadNanos.get());
         long local10_6_m5647e615b1272d67 = local6_4_m5647e615b1272d67 + local8_5_m5647e615b1272d67;
         String local12_7_m5647e615b1272d67 = local5_3_m5647e615b1272d67.name;
         LOGGER.info(
            "{} took approximately {} ms ({} ms preparing, {} ms applying)",
            local12_7_m5647e615b1272d67,
            local10_6_m5647e615b1272d67,
            local6_4_m5647e615b1272d67,
            local8_5_m5647e615b1272d67
         );
         local2_1_m5647e615b1272d67 += local8_5_m5647e615b1272d67;
      }

      LOGGER.info("Total blocking time: {} ms", local2_1_m5647e615b1272d67);
      return arg0_m5647e615b1272d67;
   }

   public ProfiledReloadInstance(
      ResourceManager arg0_ma9211b32a173eee7,
      List<PreparableReloadListener> arg1_ma9211b32a173eee7,
      Executor arg2_ma9211b32a173eee7,
      Executor arg3_ma9211b32a173eee7,
      CompletableFuture<Unit> arg4_ma9211b32a173eee7
   ) {
      super(
         arg2_ma9211b32a173eee7,
         arg3_ma9211b32a173eee7,
         arg0_ma9211b32a173eee7,
         arg1_ma9211b32a173eee7,
         (arg1_m059cf49b4f81c42e, arg2_m059cf49b4f81c42e, arg3_m059cf49b4f81c42e, arg4_m059cf49b4f81c42e, arg5_m059cf49b4f81c42e) -> {
            AtomicLong local6_1_m059cf49b4f81c42e = new AtomicLong();
            AtomicLong local7_2_m059cf49b4f81c42e = new AtomicLong();
            CompletableFuture<Void> local8_3_m059cf49b4f81c42e = arg3_m059cf49b4f81c42e.reload(
               arg1_m059cf49b4f81c42e,
               arg2_m059cf49b4f81c42e,
               profiledExecutor(arg4_m059cf49b4f81c42e, local6_1_m059cf49b4f81c42e, arg3_m059cf49b4f81c42e.getName()),
               profiledExecutor(arg5_m059cf49b4f81c42e, local7_2_m059cf49b4f81c42e, arg3_m059cf49b4f81c42e.getName())
            );
            return local8_3_m059cf49b4f81c42e.thenApplyAsync(arg3_mb382b0651594cdcd -> {
               LOGGER.debug("Finished reloading {}", arg3_m059cf49b4f81c42e.getName());
               return new ProfiledReloadInstance.State(arg3_m059cf49b4f81c42e.getName(), local6_1_m059cf49b4f81c42e, local7_2_m059cf49b4f81c42e);
            }, arg3_ma9211b32a173eee7);
         },
         arg4_ma9211b32a173eee7
      );
      this.total.start();
      this.allDone = this.allDone.thenApplyAsync(this::finish, arg3_ma9211b32a173eee7);
   }

   private static Executor profiledExecutor(Executor arg0_m1c3a4f93c0142bf9, AtomicLong arg1_m1c3a4f93c0142bf9, String arg2_m1c3a4f93c0142bf9) {
      return arg3_me3069186a03bd429 -> arg0_m1c3a4f93c0142bf9.execute(() -> {
         ProfilerFiller local3_1_mcea619359406c194 = Profiler.get();
         local3_1_mcea619359406c194.push(arg2_m1c3a4f93c0142bf9);
         long local4_2_mcea619359406c194 = Util.getNanos();
         arg3_me3069186a03bd429.run();
         arg1_m1c3a4f93c0142bf9.addAndGet(Util.getNanos() - local4_2_mcea619359406c194);
         local3_1_mcea619359406c194.pop();
      });
   }

   public record State(String name, AtomicLong preparationNanos, AtomicLong reloadNanos) {
   }
}
