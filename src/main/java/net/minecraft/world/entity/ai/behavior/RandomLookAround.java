package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.phys.Vec3;

public class RandomLookAround extends Behavior<Mob> {
   private final IntProvider interval;
   private final float maxYaw;
   private final float minPitch;
   private final float pitchRange;

   public RandomLookAround(IntProvider arg0_m5cf35c828ccc17ff, float arg1_m5cf35c828ccc17ff, float arg2_m5cf35c828ccc17ff, float arg3_m5cf35c828ccc17ff) {
      super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.GAZE_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT));
      if (arg2_m5cf35c828ccc17ff > arg3_m5cf35c828ccc17ff) {
         throw new IllegalArgumentException("Minimum pitch is larger than maximum pitch! " + arg2_m5cf35c828ccc17ff + " > " + arg3_m5cf35c828ccc17ff);
      }

      this.interval = arg0_m5cf35c828ccc17ff;
      this.maxYaw = arg1_m5cf35c828ccc17ff;
      this.minPitch = arg2_m5cf35c828ccc17ff;
      this.pitchRange = arg3_m5cf35c828ccc17ff - arg2_m5cf35c828ccc17ff;
   }

   protected void start(ServerLevel arg0_mde7dbc9e041f4527, Mob arg1_mde7dbc9e041f4527, long arg2_mde7dbc9e041f4527) {
      RandomSource local5_1_mde7dbc9e041f4527 = arg1_mde7dbc9e041f4527.getRandom();
      float local6_2_mde7dbc9e041f4527 = Mth.clamp(local5_1_mde7dbc9e041f4527.nextFloat() * this.pitchRange + this.minPitch, -90.0F, 90.0F);
      float local7_3_mde7dbc9e041f4527 = Mth.wrapDegrees(
         arg1_mde7dbc9e041f4527.getYRot() + 2.0F * local5_1_mde7dbc9e041f4527.nextFloat() * this.maxYaw - this.maxYaw
      );
      Vec3 local8_4_mde7dbc9e041f4527 = Vec3.directionFromRotation(local6_2_mde7dbc9e041f4527, local7_3_mde7dbc9e041f4527);
      arg1_mde7dbc9e041f4527.getBrain()
         .setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(arg1_mde7dbc9e041f4527.getEyePosition().add(local8_4_mde7dbc9e041f4527)));
      arg1_mde7dbc9e041f4527.getBrain().setMemory(MemoryModuleType.GAZE_COOLDOWN_TICKS, this.interval.sample(local5_1_mde7dbc9e041f4527));
   }
}
