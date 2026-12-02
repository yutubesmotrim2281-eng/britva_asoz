package net.minecraft.client.gui.components.toasts;

import britva.client.bot.BotSessionManager;
import com.google.common.collect.Queues;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ToastManager {
   private static final int SLOT_COUNT = 5;
   private static final int ALL_SLOTS_OCCUPIED = -1;
   final Minecraft minecraft;
   private final List<ToastManager.ToastInstance<?>> visibleToasts = new ArrayList<>();
   private final BitSet occupiedSlots = new BitSet(5);
   private final Deque<Toast> queued = Queues.newArrayDeque();

   private int freeSlotCount() {
      return 5 - this.occupiedSlots.cardinality();
   }

   public void clear() {
      this.occupiedSlots.clear();
      this.visibleToasts.clear();
      this.queued.clear();
   }

   public void render(GuiGraphics arg0_m071fcbf1d646e66b) {
      if (!this.minecraft.options.hideGui) {
         int local2_1_m071fcbf1d646e66b = arg0_m071fcbf1d646e66b.guiWidth();

         for (ToastManager.ToastInstance<?> local4_3_m071fcbf1d646e66b : this.visibleToasts) {
            local4_3_m071fcbf1d646e66b.render(arg0_m071fcbf1d646e66b, local2_1_m071fcbf1d646e66b);
         }
      }
   }

   private int findFreeSlotsIndex(int arg0_m922269dc0c6c1356) {
      if (this.freeSlotCount() >= arg0_m922269dc0c6c1356) {
         int local2_1_m922269dc0c6c1356 = 0;

         for (int local3_2_m922269dc0c6c1356 = 0; local3_2_m922269dc0c6c1356 < 5; local3_2_m922269dc0c6c1356++) {
            if (this.occupiedSlots.get(local3_2_m922269dc0c6c1356)) {
               local2_1_m922269dc0c6c1356 = 0;
            } else if (++local2_1_m922269dc0c6c1356 == arg0_m922269dc0c6c1356) {
               return local3_2_m922269dc0c6c1356 + 1 - local2_1_m922269dc0c6c1356;
            }
         }
      }

      return -1;
   }

   public void update() {
      this.visibleToasts.removeIf(arg0_m9f408496f55fa2d4 -> {
         arg0_m9f408496f55fa2d4.update();
         if (arg0_m9f408496f55fa2d4.hasFinishedRendering()) {
            this.occupiedSlots.clear(arg0_m9f408496f55fa2d4.firstSlotIndex, arg0_m9f408496f55fa2d4.firstSlotIndex + arg0_m9f408496f55fa2d4.occupiedSlotCount);
            return true;
         } else {
            return false;
         }
      });
      if (!this.queued.isEmpty() && this.freeSlotCount() > 0) {
         this.queued.removeIf(arg0_ma5f8c8df7643088d -> {
            int local2_1_ma5f8c8df7643088d = arg0_ma5f8c8df7643088d.occcupiedSlotCount();
            int local3_2_ma5f8c8df7643088d = this.findFreeSlotsIndex(local2_1_ma5f8c8df7643088d);
            if (local3_2_ma5f8c8df7643088d == -1) {
               return false;
            }

            this.visibleToasts.add(new ToastManager.ToastInstance<>(arg0_ma5f8c8df7643088d, local3_2_ma5f8c8df7643088d, local2_1_ma5f8c8df7643088d));
            this.occupiedSlots.set(local3_2_ma5f8c8df7643088d, local3_2_ma5f8c8df7643088d + local2_1_ma5f8c8df7643088d);
            return true;
         });
      }
   }

   public ToastManager(Minecraft arg0_mbb7a6ebc1342d767) {
      this.minecraft = arg0_mbb7a6ebc1342d767;
   }

   @Nullable
   public <T extends Toast> T getToast(Class<? extends T> arg0_m778878c720c077b8, Object arg1_m778878c720c077b8) {
      for (ToastManager.ToastInstance<?> local4_2_m778878c720c077b8 : this.visibleToasts) {
         if (local4_2_m778878c720c077b8 != null
            && arg0_m778878c720c077b8.isAssignableFrom(local4_2_m778878c720c077b8.getToast().getClass())
            && local4_2_m778878c720c077b8.getToast().getToken().equals(arg1_m778878c720c077b8)) {
            return (T)local4_2_m778878c720c077b8.getToast();
         }
      }

      for (Toast local4_6_m778878c720c077b8 : this.queued) {
         if (arg0_m778878c720c077b8.isAssignableFrom(local4_6_m778878c720c077b8.getClass())
            && local4_6_m778878c720c077b8.getToken().equals(arg1_m778878c720c077b8)) {
            return (T)local4_6_m778878c720c077b8;
         }
      }

      return null;
   }

   public Minecraft getMinecraft() {
      return this.minecraft;
   }

   public double getNotificationDisplayTimeMultiplier() {
      return this.minecraft.options.notificationDisplayTime().get();
   }

   public void addToast(Toast arg0_mede2a4202b911056) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         this.queued.add(arg0_mede2a4202b911056);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class ToastInstance<T extends Toast> {
      private static final long SLIDE_ANIMATION_DURATION_MS = 600L;
      private final T toast;
      final int firstSlotIndex;
      final int occupiedSlotCount;
      private long animationStartTime = -1L;
      private long becameFullyVisibleAt = -1L;
      private Toast.Visibility visibility = Toast.Visibility.SHOW;
      private long fullyVisibleFor;
      private float visiblePortion;
      private boolean hasFinishedRendering;

      public boolean hasFinishedRendering() {
         return this.hasFinishedRendering;
      }

      private void calculateVisiblePortion(long arg0_mc067fac2580e4d14) {
         float local3_1_mc067fac2580e4d14 = Mth.clamp((float)(arg0_mc067fac2580e4d14 - this.animationStartTime) / 600.0F, 0.0F, 1.0F);
         local3_1_mc067fac2580e4d14 *= local3_1_mc067fac2580e4d14;
         if (this.visibility == Toast.Visibility.HIDE) {
            this.visiblePortion = 1.0F - local3_1_mc067fac2580e4d14;
         } else {
            this.visiblePortion = local3_1_mc067fac2580e4d14;
         }
      }

      public T getToast() {
         return this.toast;
      }

      ToastInstance(T arg1_m5cb72a3fb05b9067, int arg2_m5cb72a3fb05b9067, int arg3_m5cb72a3fb05b9067) {
         this.toast = arg1_m5cb72a3fb05b9067;
         this.firstSlotIndex = arg2_m5cb72a3fb05b9067;
         this.occupiedSlotCount = arg3_m5cb72a3fb05b9067;
      }

      public void update() {
         long local1_1_m134c204f3aaef562 = Util.getMillis();
         if (this.animationStartTime == -1L) {
            this.animationStartTime = local1_1_m134c204f3aaef562;
            this.visibility.playSound(ToastManager.this.minecraft.getSoundManager());
         }

         if (this.visibility == Toast.Visibility.SHOW && local1_1_m134c204f3aaef562 - this.animationStartTime <= 600L) {
            this.becameFullyVisibleAt = local1_1_m134c204f3aaef562;
         }

         this.fullyVisibleFor = local1_1_m134c204f3aaef562 - this.becameFullyVisibleAt;
         this.calculateVisiblePortion(local1_1_m134c204f3aaef562);
         this.toast.update(ToastManager.this, this.fullyVisibleFor);
         Toast.Visibility local3_4_m134c204f3aaef562 = this.toast.getWantedVisibility();
         if (local3_4_m134c204f3aaef562 != this.visibility) {
            this.animationStartTime = local1_1_m134c204f3aaef562 - (int)((1.0F - this.visiblePortion) * 600.0F);
            this.visibility = local3_4_m134c204f3aaef562;
            this.visibility.playSound(ToastManager.this.minecraft.getSoundManager());
         }

         this.hasFinishedRendering = this.visibility == Toast.Visibility.HIDE && local1_1_m134c204f3aaef562 - this.animationStartTime > 600L;
      }

      public void render(GuiGraphics arg0_m092fa0336e345e5a, int arg1_m092fa0336e345e5a) {
         arg0_m092fa0336e345e5a.pose().pushPose();
         arg0_m092fa0336e345e5a.pose().translate(arg1_m092fa0336e345e5a - this.toast.width() * this.visiblePortion, this.firstSlotIndex * 32, 800.0F);
         this.toast.render(arg0_m092fa0336e345e5a, ToastManager.this.minecraft.font, this.fullyVisibleFor);
         arg0_m092fa0336e345e5a.pose().popPose();
      }
   }
}
