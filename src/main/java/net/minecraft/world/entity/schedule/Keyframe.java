package net.minecraft.world.entity.schedule;

public class Keyframe {
   private final int timeStamp;
   private final float value;

   public float getValue() {
      return this.value;
   }

   public Keyframe(int arg0_m4e58f60416aa5439, float arg1_m4e58f60416aa5439) {
      this.timeStamp = arg0_m4e58f60416aa5439;
      this.value = arg1_m4e58f60416aa5439;
   }

   public int getTimeStamp() {
      return this.timeStamp;
   }
}
