package net.minecraft.world.effect;

import com.google.common.collect.Sets;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;

class WeavingMobEffect extends MobEffect {
   private final ToIntFunction<RandomSource> maxCobwebs;

   protected WeavingMobEffect(MobEffectCategory arg0_m6e5d2f81c40bf4c4, int arg1_m6e5d2f81c40bf4c4, ToIntFunction<RandomSource> arg2_m6e5d2f81c40bf4c4) {
      super(arg0_m6e5d2f81c40bf4c4, arg1_m6e5d2f81c40bf4c4, ParticleTypes.ITEM_COBWEB);
      this.maxCobwebs = arg2_m6e5d2f81c40bf4c4;
   }

   @Override
   public void onMobRemoved(
      ServerLevel arg0_m477de9bdd4c24632, LivingEntity arg1_m477de9bdd4c24632, int arg2_m477de9bdd4c24632, Entity.RemovalReason arg3_m477de9bdd4c24632
   ) {
      if (arg3_m477de9bdd4c24632 == Entity.RemovalReason.KILLED
         && (arg1_m477de9bdd4c24632 instanceof Player || arg0_m477de9bdd4c24632.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) {
         this.spawnCobwebsRandomlyAround(arg0_m477de9bdd4c24632, arg1_m477de9bdd4c24632.getRandom(), arg1_m477de9bdd4c24632.blockPosition());
      }
   }

   private void spawnCobwebsRandomlyAround(ServerLevel arg0_m3f275f6c30e68cc5, RandomSource arg1_m3f275f6c30e68cc5, BlockPos arg2_m3f275f6c30e68cc5) {
      Set<BlockPos> local4_1_m3f275f6c30e68cc5 = Sets.newHashSet();
      int local5_2_m3f275f6c30e68cc5 = this.maxCobwebs.applyAsInt(arg1_m3f275f6c30e68cc5);

      for (BlockPos local7_4_m3f275f6c30e68cc5 : BlockPos.randomInCube(arg1_m3f275f6c30e68cc5, 15, arg2_m3f275f6c30e68cc5, 1)) {
         BlockPos local8_5_m3f275f6c30e68cc5 = local7_4_m3f275f6c30e68cc5.below();
         if (!local4_1_m3f275f6c30e68cc5.contains(local7_4_m3f275f6c30e68cc5)
            && arg0_m3f275f6c30e68cc5.getBlockState(local7_4_m3f275f6c30e68cc5).canBeReplaced()
            && arg0_m3f275f6c30e68cc5.getBlockState(local8_5_m3f275f6c30e68cc5).isFaceSturdy(arg0_m3f275f6c30e68cc5, local8_5_m3f275f6c30e68cc5, Direction.UP)) {
            local4_1_m3f275f6c30e68cc5.add(local7_4_m3f275f6c30e68cc5.immutable());
            if (local4_1_m3f275f6c30e68cc5.size() >= local5_2_m3f275f6c30e68cc5) {
               break;
            }
         }
      }

      for (BlockPos local7_9_m3f275f6c30e68cc5 : local4_1_m3f275f6c30e68cc5) {
         arg0_m3f275f6c30e68cc5.setBlock(local7_9_m3f275f6c30e68cc5, Blocks.COBWEB.defaultBlockState(), 3);
         arg0_m3f275f6c30e68cc5.levelEvent(3018, local7_9_m3f275f6c30e68cc5, 0);
      }
   }
}
