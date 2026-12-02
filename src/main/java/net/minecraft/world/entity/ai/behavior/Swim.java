package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;

public class Swim<T extends Mob> extends Behavior<T> {
   private final float chance;

   public Swim(float arg0_mad0469cddf21ef7e) {
      super(ImmutableMap.of());
      this.chance = arg0_mad0469cddf21ef7e;
   }

   protected void tick(ServerLevel arg0_mcf5a6e389a38cdc9, Mob arg1_mcf5a6e389a38cdc9, long arg2_mcf5a6e389a38cdc9) {
      if (arg1_mcf5a6e389a38cdc9.getRandom().nextFloat() < this.chance) {
         arg1_mcf5a6e389a38cdc9.getJumpControl().jump();
      }
   }

   protected boolean canStillUse(ServerLevel arg0_md24f1138b71d7d9b, Mob arg1_md24f1138b71d7d9b, long arg2_md24f1138b71d7d9b) {
      return this.checkExtraStartConditions(arg0_md24f1138b71d7d9b, arg1_md24f1138b71d7d9b);
   }

   public static <T extends Mob> boolean shouldSwim(T arg0_m62335e5ac88a9fb8) {
      return arg0_m62335e5ac88a9fb8.isInWater() && arg0_m62335e5ac88a9fb8.getFluidHeight(FluidTags.WATER) > arg0_m62335e5ac88a9fb8.getFluidJumpThreshold()
         || arg0_m62335e5ac88a9fb8.isInLava();
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m53813d1029da6075, Mob arg1_m53813d1029da6075) {
      return shouldSwim(arg1_m53813d1029da6075);
   }
}
