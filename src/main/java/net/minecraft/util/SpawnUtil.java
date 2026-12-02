package net.minecraft.util;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SpawnUtil {
   private static boolean moveToPossibleSpawnPosition(
      ServerLevel arg0_mb1a36102ca3a30d0,
      int arg1_mb1a36102ca3a30d0,
      BlockPos.MutableBlockPos arg2_mb1a36102ca3a30d0,
      SpawnUtil.Strategy arg3_mb1a36102ca3a30d0
   ) {
      BlockPos.MutableBlockPos local4_1_mb1a36102ca3a30d0 = new BlockPos.MutableBlockPos().set(arg2_mb1a36102ca3a30d0);
      BlockState local5_2_mb1a36102ca3a30d0 = arg0_mb1a36102ca3a30d0.getBlockState(local4_1_mb1a36102ca3a30d0);

      for (int local6_3_mb1a36102ca3a30d0 = arg1_mb1a36102ca3a30d0; local6_3_mb1a36102ca3a30d0 >= -arg1_mb1a36102ca3a30d0; local6_3_mb1a36102ca3a30d0--) {
         arg2_mb1a36102ca3a30d0.move(Direction.DOWN);
         local4_1_mb1a36102ca3a30d0.setWithOffset(arg2_mb1a36102ca3a30d0, Direction.UP);
         BlockState local7_4_mb1a36102ca3a30d0 = arg0_mb1a36102ca3a30d0.getBlockState(arg2_mb1a36102ca3a30d0);
         if (arg3_mb1a36102ca3a30d0.canSpawnOn(
            arg0_mb1a36102ca3a30d0, arg2_mb1a36102ca3a30d0, local7_4_mb1a36102ca3a30d0, local4_1_mb1a36102ca3a30d0, local5_2_mb1a36102ca3a30d0
         )) {
            arg2_mb1a36102ca3a30d0.move(Direction.UP);
            return true;
         }

         local5_2_mb1a36102ca3a30d0 = local7_4_mb1a36102ca3a30d0;
      }

      return false;
   }

   public static <T extends Mob> Optional<T> trySpawnMob(
      EntityType<T> arg0_m1571b89986796730,
      EntitySpawnReason arg1_m1571b89986796730,
      ServerLevel arg2_m1571b89986796730,
      BlockPos arg3_m1571b89986796730,
      int arg4_m1571b89986796730,
      int arg5_m1571b89986796730,
      int arg6_m1571b89986796730,
      SpawnUtil.Strategy arg7_m1571b89986796730,
      boolean arg8_m1571b89986796730
   ) {
      BlockPos.MutableBlockPos local9_1_m1571b89986796730 = arg3_m1571b89986796730.mutable();

      for (int local10_2_m1571b89986796730 = 0; local10_2_m1571b89986796730 < arg4_m1571b89986796730; local10_2_m1571b89986796730++) {
         int local11_3_m1571b89986796730 = Mth.randomBetweenInclusive(arg2_m1571b89986796730.random, -arg5_m1571b89986796730, arg5_m1571b89986796730);
         int local12_4_m1571b89986796730 = Mth.randomBetweenInclusive(arg2_m1571b89986796730.random, -arg5_m1571b89986796730, arg5_m1571b89986796730);
         local9_1_m1571b89986796730.setWithOffset(arg3_m1571b89986796730, local11_3_m1571b89986796730, arg6_m1571b89986796730, local12_4_m1571b89986796730);
         if (arg2_m1571b89986796730.getWorldBorder().isWithinBounds(local9_1_m1571b89986796730)
            && moveToPossibleSpawnPosition(arg2_m1571b89986796730, arg6_m1571b89986796730, local9_1_m1571b89986796730, arg7_m1571b89986796730)
            && (
               !arg8_m1571b89986796730
                  || arg2_m1571b89986796730.noCollision(
                     arg0_m1571b89986796730.getSpawnAABB(
                        local9_1_m1571b89986796730.getX() + 0.5, local9_1_m1571b89986796730.getY(), local9_1_m1571b89986796730.getZ() + 0.5
                     )
                  )
            )) {
            T local13_6_m1571b89986796730 = (T)arg0_m1571b89986796730.create(
               arg2_m1571b89986796730, null, local9_1_m1571b89986796730, arg1_m1571b89986796730, false, false
            );
            if (local13_6_m1571b89986796730 != null) {
               if (local13_6_m1571b89986796730.checkSpawnRules(arg2_m1571b89986796730, arg1_m1571b89986796730)
                  && local13_6_m1571b89986796730.checkSpawnObstruction(arg2_m1571b89986796730)) {
                  arg2_m1571b89986796730.addFreshEntityWithPassengers(local13_6_m1571b89986796730);
                  local13_6_m1571b89986796730.playAmbientSound();
                  return Optional.of(local13_6_m1571b89986796730);
               }

               local13_6_m1571b89986796730.discard();
            }
         }
      }

      return Optional.empty();
   }

   public interface Strategy {
      @Deprecated
      SpawnUtil.Strategy LEGACY_IRON_GOLEM = (var0, var1, var2, var3, var4) -> !var2.is(Blocks.COBWEB)
            && !var2.is(Blocks.CACTUS)
            && !var2.is(Blocks.GLASS_PANE)
            && !(var2.getBlock() instanceof StainedGlassPaneBlock)
            && !(var2.getBlock() instanceof StainedGlassBlock)
            && !(var2.getBlock() instanceof LeavesBlock)
            && !var2.is(Blocks.CONDUIT)
            && !var2.is(Blocks.ICE)
            && !var2.is(Blocks.TNT)
            && !var2.is(Blocks.GLOWSTONE)
            && !var2.is(Blocks.BEACON)
            && !var2.is(Blocks.SEA_LANTERN)
            && !var2.is(Blocks.FROSTED_ICE)
            && !var2.is(Blocks.TINTED_GLASS)
            && !var2.is(Blocks.GLASS)
         ? (var4.isAir() || var4.liquid()) && (var2.isSolid() || var2.is(Blocks.POWDER_SNOW))
         : false;
      SpawnUtil.Strategy ON_TOP_OF_COLLIDER = (var0, var1, var2, var3, var4) -> var4.getCollisionShape(var0, var3).isEmpty()
         && Block.isFaceFull(var2.getCollisionShape(var0, var1), Direction.UP);
      SpawnUtil.Strategy ON_TOP_OF_COLLIDER_NO_LEAVES = (var0, var1, var2, var3, var4) -> var4.getCollisionShape(var0, var3).isEmpty()
         && !var2.is(BlockTags.LEAVES)
         && Block.isFaceFull(var2.getCollisionShape(var0, var1), Direction.UP);

      boolean canSpawnOn(ServerLevel var1, BlockPos var2, BlockState var3, BlockPos var4, BlockState var5);
   }
}
