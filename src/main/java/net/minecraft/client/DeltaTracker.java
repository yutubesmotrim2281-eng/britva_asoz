package net.minecraft.client;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface DeltaTracker {
   DeltaTracker ZERO = new DeltaTracker.DefaultValue(0.0F);
   DeltaTracker ONE = new DeltaTracker.DefaultValue(1.0F);

   float getGameTimeDeltaTicks();

   float getGameTimeDeltaPartialTick(boolean var1);

   float getRealtimeDeltaTicks();

   @OnlyIn(Dist.CLIENT)
   class DefaultValue implements DeltaTracker {
      private final float value;

      @Override
      public float getGameTimeDeltaPartialTick(boolean arg0_m351208b2defc5fca) {
         return this.value;
      }

      @Override
      public float getGameTimeDeltaTicks() {
         return this.value;
      }

      @Override
      public float getRealtimeDeltaTicks() {
         return this.value;
      }

      DefaultValue(float arg0_mbce3cea287b3dcb0) {
         this.value = arg0_mbce3cea287b3dcb0;
      }
   }

   @OnlyIn(Dist.CLIENT)
   class Timer implements DeltaTracker {
      private float deltaTicks;
      private float deltaTickResidual;
      private float realtimeDeltaTicks;
      private float pausedDeltaTickResidual;
      private long lastMs;
      private long lastUiMs;
      private final float msPerTick;
      private final FloatUnaryOperator targetMsptProvider;
      private boolean paused;
      private boolean frozen;

      public Timer(float arg0_md8b57e474849415f, long arg1_md8b57e474849415f, FloatUnaryOperator arg2_md8b57e474849415f) {
         this.msPerTick = 1000.0F / arg0_md8b57e474849415f;
         this.lastUiMs = this.lastMs = arg1_md8b57e474849415f;
         this.targetMsptProvider = arg2_md8b57e474849415f;
      }

      private int advanceGameTime(long arg0_m13230debc4d41ab0) {
         this.deltaTicks = (float)(arg0_m13230debc4d41ab0 - this.lastMs) / this.targetMsptProvider.apply(this.msPerTick);
         this.lastMs = arg0_m13230debc4d41ab0;
         this.deltaTickResidual = this.deltaTickResidual + this.deltaTicks;
         int local3_1_m13230debc4d41ab0 = (int)this.deltaTickResidual;
         this.deltaTickResidual -= local3_1_m13230debc4d41ab0;
         return local3_1_m13230debc4d41ab0;
      }

      public int advanceTime(long arg0_m822a040e200057dd, boolean arg1_m822a040e200057dd) {
         this.advanceRealTime(arg0_m822a040e200057dd);
         return arg1_m822a040e200057dd ? this.advanceGameTime(arg0_m822a040e200057dd) : 0;
      }

      private void pause() {
         if (!this.paused) {
            this.pausedDeltaTickResidual = this.deltaTickResidual;
         }

         this.paused = true;
      }

      @Override
      public float getRealtimeDeltaTicks() {
         return this.realtimeDeltaTicks > 7.0F ? 0.5F : this.realtimeDeltaTicks;
      }

      public void updatePauseState(boolean arg0_m39a245bf9bccc9e1) {
         if (arg0_m39a245bf9bccc9e1) {
            this.pause();
         } else {
            this.unPause();
         }
      }

      private void advanceRealTime(long arg0_ma9aaf731e5dd981c) {
         this.realtimeDeltaTicks = (float)(arg0_ma9aaf731e5dd981c - this.lastUiMs) / this.msPerTick;
         this.lastUiMs = arg0_ma9aaf731e5dd981c;
      }

      public void updateFrozenState(boolean arg0_m840e46b639cf1a30) {
         this.frozen = arg0_m840e46b639cf1a30;
      }

      private void unPause() {
         if (this.paused) {
            this.deltaTickResidual = this.pausedDeltaTickResidual;
         }

         this.paused = false;
      }

      @Override
      public float getGameTimeDeltaTicks() {
         return this.deltaTicks;
      }

      @Override
      public float getGameTimeDeltaPartialTick(boolean arg0_m4f2aa240d7009647) {
         if (!arg0_m4f2aa240d7009647 && this.frozen) {
            return 1.0F;
         } else {
            return this.paused ? this.pausedDeltaTickResidual : this.deltaTickResidual;
         }
      }
   }
}
