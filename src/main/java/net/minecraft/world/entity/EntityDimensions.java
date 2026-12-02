package net.minecraft.world.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record EntityDimensions(float width, float height, float eyeHeight, EntityAttachments attachments, boolean fixed) {
   public AABB makeBoundingBox(Vec3 arg0_md0d49d74f853adf0) {
      return this.makeBoundingBox(arg0_md0d49d74f853adf0.x, arg0_md0d49d74f853adf0.y, arg0_md0d49d74f853adf0.z);
   }

   public static EntityDimensions scalable(float arg0_m6efa591dfb4a517c, float arg1_m6efa591dfb4a517c) {
      return new EntityDimensions(arg0_m6efa591dfb4a517c, arg1_m6efa591dfb4a517c, false);
   }

   private static float defaultEyeHeight(float arg0_m052d9eb69d21bfb3) {
      return arg0_m052d9eb69d21bfb3 * 0.85F;
   }

   private EntityDimensions(float arg0_m5819dd5abc1452d1, float arg1_m5819dd5abc1452d1, boolean arg2_m5819dd5abc1452d1) {
      this(
         arg0_m5819dd5abc1452d1,
         arg1_m5819dd5abc1452d1,
         defaultEyeHeight(arg1_m5819dd5abc1452d1),
         EntityAttachments.createDefault(arg0_m5819dd5abc1452d1, arg1_m5819dd5abc1452d1),
         arg2_m5819dd5abc1452d1
      );
   }

   public EntityDimensions withAttachments(EntityAttachments.Builder arg0_m0bd74d0602a5665e) {
      return new EntityDimensions(this.width, this.height, this.eyeHeight, arg0_m0bd74d0602a5665e.build(this.width, this.height), this.fixed);
   }

   public EntityDimensions withEyeHeight(float arg0_m05f85a49504a5910) {
      return new EntityDimensions(this.width, this.height, arg0_m05f85a49504a5910, this.attachments, this.fixed);
   }

   public static EntityDimensions fixed(float arg0_mbc76dd3f08507ca1, float arg1_mbc76dd3f08507ca1) {
      return new EntityDimensions(arg0_mbc76dd3f08507ca1, arg1_mbc76dd3f08507ca1, true);
   }

   public EntityDimensions scale(float arg0_m45e2923a814aebd1) {
      return this.scale(arg0_m45e2923a814aebd1, arg0_m45e2923a814aebd1);
   }

   public EntityDimensions scale(float arg0_m811f20a759d970f8, float arg1_m811f20a759d970f8) {
      return this.fixed || arg0_m811f20a759d970f8 == 1.0F && arg1_m811f20a759d970f8 == 1.0F
         ? this
         : new EntityDimensions(
            this.width * arg0_m811f20a759d970f8,
            this.height * arg1_m811f20a759d970f8,
            this.eyeHeight * arg1_m811f20a759d970f8,
            this.attachments.scale(arg0_m811f20a759d970f8, arg1_m811f20a759d970f8, arg0_m811f20a759d970f8),
            false
         );
   }

   public AABB makeBoundingBox(double arg0_m9716e5cb25e4246f, double arg1_m9716e5cb25e4246f, double arg2_m9716e5cb25e4246f) {
      float local7_1_m9716e5cb25e4246f = this.width / 2.0F;
      float local8_2_m9716e5cb25e4246f = this.height;
      return new AABB(
         arg0_m9716e5cb25e4246f - local7_1_m9716e5cb25e4246f,
         arg1_m9716e5cb25e4246f,
         arg2_m9716e5cb25e4246f - local7_1_m9716e5cb25e4246f,
         arg0_m9716e5cb25e4246f + local7_1_m9716e5cb25e4246f,
         arg1_m9716e5cb25e4246f + local8_2_m9716e5cb25e4246f,
         arg2_m9716e5cb25e4246f + local7_1_m9716e5cb25e4246f
      );
   }
}
