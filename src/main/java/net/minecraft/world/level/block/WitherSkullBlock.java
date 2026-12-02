package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;

public class WitherSkullBlock extends SkullBlock {
   public static final MapCodec<WitherSkullBlock> CODEC = simpleCodec(WitherSkullBlock::new);
   @Nullable
   private static BlockPattern witherPatternFull;
   @Nullable
   private static BlockPattern witherPatternBase;

   public static boolean canSpawnMob(Level arg0_m3e09d7ed5dee4877, BlockPos arg1_m3e09d7ed5dee4877, ItemStack arg2_m3e09d7ed5dee4877) {
      return arg2_m3e09d7ed5dee4877.is(Items.WITHER_SKELETON_SKULL)
            && arg1_m3e09d7ed5dee4877.getY() >= arg0_m3e09d7ed5dee4877.getMinY() + 2
            && arg0_m3e09d7ed5dee4877.getDifficulty() != Difficulty.PEACEFUL
            && !arg0_m3e09d7ed5dee4877.isClientSide
         ? getOrCreateWitherBase().find(arg0_m3e09d7ed5dee4877, arg1_m3e09d7ed5dee4877) != null
         : false;
   }

   @Override
   public void setPlacedBy(
      Level arg0_m6922fee22994f4f1,
      BlockPos arg1_m6922fee22994f4f1,
      BlockState arg2_m6922fee22994f4f1,
      @Nullable LivingEntity arg3_m6922fee22994f4f1,
      ItemStack arg4_m6922fee22994f4f1
   ) {
      checkSpawn(arg0_m6922fee22994f4f1, arg1_m6922fee22994f4f1);
   }

   private static BlockPattern getOrCreateWitherBase() {
      if (witherPatternBase == null) {
         witherPatternBase = BlockPatternBuilder.start()
            .aisle("   ", "###", "~#~")
            .where('#', arg0_m2d629ed30c8ad155 -> arg0_m2d629ed30c8ad155.getState().is(BlockTags.WITHER_SUMMON_BASE_BLOCKS))
            .where('~', arg0_mb24e08a33dd1ea05 -> arg0_mb24e08a33dd1ea05.getState().isAir())
            .build();
      }

      return witherPatternBase;
   }

   public static void checkSpawn(Level arg0_ma03b76f35cef2844, BlockPos arg1_ma03b76f35cef2844, SkullBlockEntity arg2_ma03b76f35cef2844) {
      if (!arg0_ma03b76f35cef2844.isClientSide) {
         BlockState local3_1_ma03b76f35cef2844 = arg2_ma03b76f35cef2844.getBlockState();
         boolean local4_5_ma03b76f35cef2844 = local3_1_ma03b76f35cef2844.is(Blocks.WITHER_SKELETON_SKULL)
            || local3_1_ma03b76f35cef2844.is(Blocks.WITHER_SKELETON_WALL_SKULL);
         if (local4_5_ma03b76f35cef2844
            && arg1_ma03b76f35cef2844.getY() >= arg0_ma03b76f35cef2844.getMinY()
            && arg0_ma03b76f35cef2844.getDifficulty() != Difficulty.PEACEFUL) {
            BlockPattern.BlockPatternMatch local5_6_ma03b76f35cef2844 = getOrCreateWitherFull().find(arg0_ma03b76f35cef2844, arg1_ma03b76f35cef2844);
            if (local5_6_ma03b76f35cef2844 != null) {
               WitherBoss local6_7_ma03b76f35cef2844 = EntityType.WITHER.create(arg0_ma03b76f35cef2844, EntitySpawnReason.TRIGGERED);
               if (local6_7_ma03b76f35cef2844 != null) {
                  CarvedPumpkinBlock.clearPatternBlocks(arg0_ma03b76f35cef2844, local5_6_ma03b76f35cef2844);
                  BlockPos local7_8_ma03b76f35cef2844 = local5_6_ma03b76f35cef2844.getBlock(1, 2, 0).getPos();
                  local6_7_ma03b76f35cef2844.moveTo(
                     local7_8_ma03b76f35cef2844.getX() + 0.5,
                     local7_8_ma03b76f35cef2844.getY() + 0.55,
                     local7_8_ma03b76f35cef2844.getZ() + 0.5,
                     local5_6_ma03b76f35cef2844.getForwards().getAxis() == Direction.Axis.X ? 0.0F : 90.0F,
                     0.0F
                  );
                  local6_7_ma03b76f35cef2844.yBodyRot = local5_6_ma03b76f35cef2844.getForwards().getAxis() == Direction.Axis.X ? 0.0F : 90.0F;
                  local6_7_ma03b76f35cef2844.makeInvulnerable();

                  for (ServerPlayer local9_14_ma03b76f35cef2844 : arg0_ma03b76f35cef2844.getEntitiesOfClass(
                     ServerPlayer.class, local6_7_ma03b76f35cef2844.getBoundingBox().inflate(50.0)
                  )) {
                     CriteriaTriggers.SUMMONED_ENTITY.trigger(local9_14_ma03b76f35cef2844, local6_7_ma03b76f35cef2844);
                  }

                  arg0_ma03b76f35cef2844.addFreshEntity(local6_7_ma03b76f35cef2844);
                  CarvedPumpkinBlock.updatePatternBlocks(arg0_ma03b76f35cef2844, local5_6_ma03b76f35cef2844);
               }
            }
         }
      }
   }

   public static void checkSpawn(Level arg0_m8b55816e78cd92b4, BlockPos arg1_m8b55816e78cd92b4) {
      if (arg0_m8b55816e78cd92b4.getBlockEntity(arg1_m8b55816e78cd92b4) instanceof SkullBlockEntity local2_1_m8b55816e78cd92b4) {
         checkSpawn(arg0_m8b55816e78cd92b4, arg1_m8b55816e78cd92b4, local2_1_m8b55816e78cd92b4);
      }
   }

   private static BlockPattern getOrCreateWitherFull() {
      if (witherPatternFull == null) {
         witherPatternFull = BlockPatternBuilder.start()
            .aisle("^^^", "###", "~#~")
            .where('#', arg0_m20f35675a3d9a944 -> arg0_m20f35675a3d9a944.getState().is(BlockTags.WITHER_SUMMON_BASE_BLOCKS))
            .where(
               '^',
               BlockInWorld.hasState(
                  BlockStatePredicate.forBlock(Blocks.WITHER_SKELETON_SKULL).or(BlockStatePredicate.forBlock(Blocks.WITHER_SKELETON_WALL_SKULL))
               )
            )
            .where('~', arg0_m7f6c493b62245b3f -> arg0_m7f6c493b62245b3f.getState().isAir())
            .build();
      }

      return witherPatternFull;
   }

   @Override
   public MapCodec<WitherSkullBlock> codec() {
      return CODEC;
   }

   protected WitherSkullBlock(BlockBehaviour.Properties arg0_mc228ba401fb554e0) {
      super(SkullBlock.Types.WITHER_SKELETON, arg0_mc228ba401fb554e0);
   }
}
