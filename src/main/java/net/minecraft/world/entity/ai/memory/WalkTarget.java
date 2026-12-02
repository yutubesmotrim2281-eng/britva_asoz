package net.minecraft.world.entity.ai.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.phys.Vec3;

public class WalkTarget {
   private final PositionTracker target;
   private final float speedModifier;
   private final int closeEnoughDist;

   public int getCloseEnoughDist() {
      return this.closeEnoughDist;
   }

   public float getSpeedModifier() {
      return this.speedModifier;
   }

   public WalkTarget(Vec3 arg0_meea4f189a6482616, float arg1_meea4f189a6482616, int arg2_meea4f189a6482616) {
      this(new BlockPosTracker(BlockPos.containing(arg0_meea4f189a6482616)), arg1_meea4f189a6482616, arg2_meea4f189a6482616);
   }

   public WalkTarget(PositionTracker arg0_mde300e6ba8715a71, float arg1_mde300e6ba8715a71, int arg2_mde300e6ba8715a71) {
      this.target = arg0_mde300e6ba8715a71;
      this.speedModifier = arg1_mde300e6ba8715a71;
      this.closeEnoughDist = arg2_mde300e6ba8715a71;
   }

   public WalkTarget(BlockPos arg0_m782c4f7f46123759, float arg1_m782c4f7f46123759, int arg2_m782c4f7f46123759) {
      this(new BlockPosTracker(arg0_m782c4f7f46123759), arg1_m782c4f7f46123759, arg2_m782c4f7f46123759);
   }

   public PositionTracker getTarget() {
      return this.target;
   }

   public WalkTarget(Entity arg0_m9e5bf57a10d30dfa, float arg1_m9e5bf57a10d30dfa, int arg2_m9e5bf57a10d30dfa) {
      this(new EntityTracker(arg0_m9e5bf57a10d30dfa, false), arg1_m9e5bf57a10d30dfa, arg2_m9e5bf57a10d30dfa);
   }
}
