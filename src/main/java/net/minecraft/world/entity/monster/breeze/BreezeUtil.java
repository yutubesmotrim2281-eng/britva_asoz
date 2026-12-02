package net.minecraft.world.entity.monster.breeze;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BreezeUtil {
   private static final double MAX_LINE_OF_SIGHT_TEST_RANGE = 50.0;

   public static boolean hasLineOfSight(Breeze arg0_me0b8c94c358b9c8e, Vec3 arg1_me0b8c94c358b9c8e) {
      Vec3 local2_1_me0b8c94c358b9c8e = new Vec3(arg0_me0b8c94c358b9c8e.getX(), arg0_me0b8c94c358b9c8e.getY(), arg0_me0b8c94c358b9c8e.getZ());
      return arg1_me0b8c94c358b9c8e.distanceTo(local2_1_me0b8c94c358b9c8e) > getMaxLineOfSightTestRange(arg0_me0b8c94c358b9c8e)
         ? false
         : arg0_me0b8c94c358b9c8e.level()
               .clip(
                  new ClipContext(
                     local2_1_me0b8c94c358b9c8e, arg1_me0b8c94c358b9c8e, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, arg0_me0b8c94c358b9c8e
                  )
               )
               .getType()
            == HitResult.Type.MISS;
   }

   private static double getMaxLineOfSightTestRange(Breeze arg0_md4ccf2ac2bebe264) {
      return Math.max(50.0, arg0_md4ccf2ac2bebe264.getAttributeValue(Attributes.FOLLOW_RANGE));
   }

   public static Vec3 randomPointBehindTarget(LivingEntity arg0_m510fd100dc413332, RandomSource arg1_m510fd100dc413332) {
      int local2_1_m510fd100dc413332 = 90;
      float local3_2_m510fd100dc413332 = arg0_m510fd100dc413332.yHeadRot + 180.0F + (float)arg1_m510fd100dc413332.nextGaussian() * 90.0F / 2.0F;
      float local4_3_m510fd100dc413332 = Mth.lerp(arg1_m510fd100dc413332.nextFloat(), 4.0F, 8.0F);
      Vec3 local5_4_m510fd100dc413332 = Vec3.directionFromRotation(0.0F, local3_2_m510fd100dc413332).scale(local4_3_m510fd100dc413332);
      return arg0_m510fd100dc413332.position().add(local5_4_m510fd100dc413332);
   }
}
