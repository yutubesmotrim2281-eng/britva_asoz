package net.minecraft.client;

import com.google.common.collect.ImmutableMap;
import com.google.common.math.LongMath;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2BooleanFunction;
import java.io.Reader;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class PeriodicNotificationManager
   extends SimplePreparableReloadListener<Map<String, List<PeriodicNotificationManager.Notification>>>
   implements AutoCloseable {
   private static final Codec<Map<String, List<PeriodicNotificationManager.Notification>>> CODEC = Codec.unboundedMap(
      Codec.STRING,
      RecordCodecBuilder.<PeriodicNotificationManager.Notification>create(
            arg0_mce2d8181fe108a2c -> arg0_mce2d8181fe108a2c.group(
                  Codec.LONG.optionalFieldOf("delay", 0L).forGetter(PeriodicNotificationManager.Notification::delay),
                  Codec.LONG.fieldOf("period").forGetter(PeriodicNotificationManager.Notification::period),
                  Codec.STRING.fieldOf("title").forGetter(PeriodicNotificationManager.Notification::title),
                  Codec.STRING.fieldOf("message").forGetter(PeriodicNotificationManager.Notification::message)
               )
               .apply(arg0_mce2d8181fe108a2c, PeriodicNotificationManager.Notification::new)
         )
         .listOf()
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ResourceLocation notifications;
   private final Object2BooleanFunction<String> selector;
   @Nullable
   private Timer timer;
   @Nullable
   private PeriodicNotificationManager.NotificationTask notificationTask;

   private long calculateOptimalPeriod(List<PeriodicNotificationManager.Notification> arg0_m1072c685f30f6e61, long arg1_m1072c685f30f6e61) {
      return arg0_m1072c685f30f6e61.stream().mapToLong(arg1_mdc16f629959b7d71 -> {
         long local3_1_mdc16f629959b7d71 = arg1_mdc16f629959b7d71.delay - arg1_m1072c685f30f6e61;
         return LongMath.gcd(local3_1_mdc16f629959b7d71, arg1_mdc16f629959b7d71.period);
      }).reduce(LongMath::gcd).orElseThrow(() -> new IllegalStateException("Empty notifications from: " + this.notifications));
   }

   public PeriodicNotificationManager(ResourceLocation arg0_m842084bcc854f07b, Object2BooleanFunction<String> arg1_m842084bcc854f07b) {
      this.notifications = arg0_m842084bcc854f07b;
      this.selector = arg1_m842084bcc854f07b;
   }

   protected Map<String, List<PeriodicNotificationManager.Notification>> prepare(ResourceManager arg0_md950dc105a0c36c1, ProfilerFiller arg1_md950dc105a0c36c1) {
      try (Reader local4_1_md950dc105a0c36c1 = arg0_md950dc105a0c36c1.openAsReader(this.notifications)) {
         return CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(local4_1_md950dc105a0c36c1)).result().orElseThrow();
      } catch (Exception local3_11_md950dc105a0c36c1) {
         LOGGER.warn("Failed to load {}", this.notifications, local3_11_md950dc105a0c36c1);
         return ImmutableMap.of();
      }
   }

   private long calculateInitialDelay(List<PeriodicNotificationManager.Notification> arg0_m5989d423e3774459) {
      return arg0_m5989d423e3774459.stream().mapToLong(arg0_me64de21bebeef98a -> arg0_me64de21bebeef98a.delay).min().orElse(0L);
   }

   protected void apply(
      Map<String, List<PeriodicNotificationManager.Notification>> arg0_me36322c786696bf0,
      ResourceManager arg1_me36322c786696bf0,
      ProfilerFiller arg2_me36322c786696bf0
   ) {
      List<PeriodicNotificationManager.Notification> local4_1_me36322c786696bf0 = arg0_me36322c786696bf0.entrySet()
         .stream()
         .filter(arg0_m4f61b0330fc034b5 -> this.selector.apply(arg0_m4f61b0330fc034b5.getKey()))
         .map(Entry::getValue)
         .flatMap(Collection::stream)
         .collect(Collectors.toList());
      if (local4_1_me36322c786696bf0.isEmpty()) {
         this.stopTimer();
      } else if (local4_1_me36322c786696bf0.stream().anyMatch(arg0_m04cfcc4b4df5f08e -> arg0_m04cfcc4b4df5f08e.period == 0L)) {
         Util.logAndPauseIfInIde("A periodic notification in " + this.notifications + " has a period of zero minutes");
         this.stopTimer();
      } else {
         long local5_4_me36322c786696bf0 = this.calculateInitialDelay(local4_1_me36322c786696bf0);
         long local7_5_me36322c786696bf0 = this.calculateOptimalPeriod(local4_1_me36322c786696bf0, local5_4_me36322c786696bf0);
         if (this.timer == null) {
            this.timer = new Timer();
         }

         if (this.notificationTask == null) {
            this.notificationTask = new PeriodicNotificationManager.NotificationTask(
               local4_1_me36322c786696bf0, local5_4_me36322c786696bf0, local7_5_me36322c786696bf0
            );
         } else {
            this.notificationTask = this.notificationTask.reset(local4_1_me36322c786696bf0, local7_5_me36322c786696bf0);
         }

         this.timer
            .scheduleAtFixedRate(
               this.notificationTask, TimeUnit.MINUTES.toMillis(local5_4_me36322c786696bf0), TimeUnit.MINUTES.toMillis(local7_5_me36322c786696bf0)
            );
      }
   }

   @Override
   public void close() {
      this.stopTimer();
   }

   private void stopTimer() {
      if (this.timer != null) {
         this.timer.cancel();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Notification(long delay, long period, String title, String message) {
   }

   @OnlyIn(Dist.CLIENT)
   static class NotificationTask extends TimerTask {
      private final Minecraft minecraft = Minecraft.getInstance();
      private final List<PeriodicNotificationManager.Notification> notifications;
      private final long period;
      private final AtomicLong elapsed;

      public NotificationTask(List<PeriodicNotificationManager.Notification> arg0_mb35a364b564acbb7, long arg1_mb35a364b564acbb7, long arg2_mb35a364b564acbb7) {
         this.notifications = arg0_mb35a364b564acbb7;
         this.period = arg2_mb35a364b564acbb7;
         this.elapsed = new AtomicLong(arg1_mb35a364b564acbb7);
      }

      @Override
      public void run() {
         long local1_1_mb6028bd6755e9614 = this.elapsed.getAndAdd(this.period);
         long local3_2_mb6028bd6755e9614 = this.elapsed.get();

         for (PeriodicNotificationManager.Notification local6_4_mb6028bd6755e9614 : this.notifications) {
            if (local1_1_mb6028bd6755e9614 >= local6_4_mb6028bd6755e9614.delay) {
               long local7_5_mb6028bd6755e9614 = local1_1_mb6028bd6755e9614 / local6_4_mb6028bd6755e9614.period;
               long local9_6_mb6028bd6755e9614 = local3_2_mb6028bd6755e9614 / local6_4_mb6028bd6755e9614.period;
               if (local7_5_mb6028bd6755e9614 != local9_6_mb6028bd6755e9614) {
                  this.minecraft
                     .execute(
                        () -> SystemToast.add(
                           Minecraft.getInstance().getToastManager(),
                           SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                           Component.translatable(local6_4_mb6028bd6755e9614.title, local7_5_mb6028bd6755e9614),
                           Component.translatable(local6_4_mb6028bd6755e9614.message, local7_5_mb6028bd6755e9614)
                        )
                     );
                  return;
               }
            }
         }
      }

      public PeriodicNotificationManager.NotificationTask reset(
         List<PeriodicNotificationManager.Notification> arg0_md1d7b62c0a0fe12a, long arg1_md1d7b62c0a0fe12a
      ) {
         this.cancel();
         return new PeriodicNotificationManager.NotificationTask(arg0_md1d7b62c0a0fe12a, this.elapsed.get(), arg1_md1d7b62c0a0fe12a);
      }
   }
}
