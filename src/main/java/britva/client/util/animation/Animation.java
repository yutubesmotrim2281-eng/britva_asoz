package britva.client.util.animation;

import lombok.Generated;

public class Animation {
   private long duration;
   private long startTime = System.currentTimeMillis();
   private float value;
   private float startValue;
   private float targetValue;
   private Easing easing;
   private boolean paused;
   private boolean looping;
   private int remainingLoops;
   private Runnable onStart;
   private Runnable onUpdate;
   private Runnable onEnd;

   public Animation(Easing easing, long duration) {
      this.easing = easing;
      this.duration = Math.max(0L, duration);
   }

   public void pause() {
      this.paused = true;
   }

   @Generated
   public void setRemainingLoops(int remainingLoops) {
      this.remainingLoops = remainingLoops;
   }

   @Generated
   public float getTargetValue() {
      return this.targetValue;
   }

   @Generated
   public boolean isPaused() {
      return this.paused;
   }

   @Generated
   public float getValue() {
      return this.value;
   }

   @Generated
   public boolean isLooping() {
      return this.looping;
   }

   @Generated
   public void setOnUpdate(Runnable onUpdate) {
      this.onUpdate = onUpdate;
   }

   @Generated
   public void setEasing(Easing easing) {
      this.easing = easing;
   }

   @Generated
   public float getStartValue() {
      return this.startValue;
   }

   @Generated
   public void setOnEnd(Runnable onEnd) {
      this.onEnd = onEnd;
   }

   public boolean isFinished() {
      return this.getProgress() >= 1.0F;
   }

   @Generated
   public Runnable getOnUpdate() {
      return this.onUpdate;
   }

   @Generated
   public long getStartTime() {
      return this.startTime;
   }

   @Generated
   public void setOnStart(Runnable onStart) {
      this.onStart = onStart;
   }

   @Generated
   public Runnable getOnStart() {
      return this.onStart;
   }

   @Generated
   public void setStartTime(long startTime) {
      this.startTime = startTime;
   }

   @Generated
   public Runnable getOnEnd() {
      return this.onEnd;
   }

   public void snapTo(float value) {
      this.value = this.startValue = this.targetValue = value;
   }

   public void setDurationClamped(long duration) {
      this.duration = Math.max(0L, duration);
   }

   @Generated
   public Easing getEasing() {
      return this.easing;
   }

   @Generated
   public int getRemainingLoops() {
      return this.remainingLoops;
   }

   @Generated
   public void setDuration(long duration) {
      this.duration = duration;
   }

   @Generated
   public void setPaused(boolean paused) {
      this.paused = paused;
   }

   @Generated
   public void setStartValue(float startValue) {
      this.startValue = startValue;
   }

   public float getProgress() {
      return Math.min(1.0F, (float)(System.currentTimeMillis() - this.startTime) / (float)this.duration);
   }

   @Generated
   public void setTargetValue(float targetValue) {
      this.targetValue = targetValue;
   }

   @Generated
   public void setLooping(boolean looping) {
      this.looping = looping;
   }

   public void restart() {
      this.startTime = System.currentTimeMillis();
   }

   public void resume() {
      this.paused = false;
   }

   public void animateTo(float target) {
      if (!this.paused) {
         long nowMillis = System.currentTimeMillis();
         if (this.targetValue != target) {
            this.targetValue = target;
            this.startTime = nowMillis;
            this.startValue = this.value;
            if (this.onStart != null) {
               this.onStart.run();
            }
         }

         float progress = Math.min(1.0F, (float)(nowMillis - this.startTime) / (float)this.duration);
         this.value = this.startValue + (this.targetValue - this.startValue) * this.easing.ease(progress, 0.0F, 1.0F, 1.0F);
         if (this.onUpdate != null) {
            this.onUpdate.run();
         }

         if (progress >= 1.0F) {
            if (this.onEnd != null) {
               this.onEnd.run();
               this.onEnd = null;
            }

            if (this.looping && (this.remainingLoops > 0 || this.remainingLoops == -1)) {
               this.remainingLoops--;
               this.restart();
            }
         }
      }
   }

   @Generated
   public long getDuration() {
      return this.duration;
   }
}
