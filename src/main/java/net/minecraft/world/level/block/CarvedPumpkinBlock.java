package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class CarvedPumpkinBlock extends HorizontalDirectionalBlock {
   public static final MapCodec<CarvedPumpkinBlock> CODEC = simpleCodec(CarvedPumpkinBlock::new);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   @Nullable
   private BlockPattern snowGolemBase;
   @Nullable
   private BlockPattern snowGolemFull;
   @Nullable
   private BlockPattern ironGolemBase;
   @Nullable
   private BlockPattern ironGolemFull;
   private static final Predicate<BlockState> PUMPKINS_PREDICATE = arg0_m54933a157c8b922c -> arg0_m54933a157c8b922c != null
      && (arg0_m54933a157c8b922c.is(Blocks.CARVED_PUMPKIN) || arg0_m54933a157c8b922c.is(Blocks.JACK_O_LANTERN));

   protected CarvedPumpkinBlock(BlockBehaviour.Properties arg0_md5d297cd62daad67) {
      super(arg0_md5d297cd62daad67);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mda8241642635ee94) {
      return this.defaultBlockState().setValue(FACING, arg0_mda8241642635ee94.getHorizontalDirection().getOpposite());
   }

   private void trySpawnGolem(Level arg0_me90e896ce06aa0e6, BlockPos arg1_me90e896ce06aa0e6) {
      BlockPattern.BlockPatternMatch local3_1_me90e896ce06aa0e6 = this.getOrCreateSnowGolemFull().find(arg0_me90e896ce06aa0e6, arg1_me90e896ce06aa0e6);
      if (local3_1_me90e896ce06aa0e6 != null) {
         SnowGolem local4_2_me90e896ce06aa0e6 = EntityType.SNOW_GOLEM.create(arg0_me90e896ce06aa0e6, EntitySpawnReason.TRIGGERED);
         if (local4_2_me90e896ce06aa0e6 != null) {
            spawnGolemInWorld(
               arg0_me90e896ce06aa0e6, local3_1_me90e896ce06aa0e6, local4_2_me90e896ce06aa0e6, local3_1_me90e896ce06aa0e6.getBlock(0, 2, 0).getPos()
            );
         }
      } else {
         BlockPattern.BlockPatternMatch local4_5_me90e896ce06aa0e6 = this.getOrCreateIronGolemFull().find(arg0_me90e896ce06aa0e6, arg1_me90e896ce06aa0e6);
         if (local4_5_me90e896ce06aa0e6 != null) {
            IronGolem local5_6_me90e896ce06aa0e6 = EntityType.IRON_GOLEM.create(arg0_me90e896ce06aa0e6, EntitySpawnReason.TRIGGERED);
            if (local5_6_me90e896ce06aa0e6 != null) {
               local5_6_me90e896ce06aa0e6.setPlayerCreated(true);
               spawnGolemInWorld(
                  arg0_me90e896ce06aa0e6, local4_5_me90e896ce06aa0e6, local5_6_me90e896ce06aa0e6, local4_5_me90e896ce06aa0e6.getBlock(1, 2, 0).getPos()
               );
            }
         }
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m795da5c72168bd6a) {
      arg0_m795da5c72168bd6a.add(FACING);
   }

   private static void spawnGolemInWorld(
      Level arg0_mbc4599615af55372, BlockPattern.BlockPatternMatch arg1_mbc4599615af55372, Entity arg2_mbc4599615af55372, BlockPos arg3_mbc4599615af55372
   ) {
      clearPatternBlocks(arg0_mbc4599615af55372, arg1_mbc4599615af55372);
      arg2_mbc4599615af55372.moveTo(arg3_mbc4599615af55372.getX() + 0.5, arg3_mbc4599615af55372.getY() + 0.05, arg3_mbc4599615af55372.getZ() + 0.5, 0.0F, 0.0F);
      arg0_mbc4599615af55372.addFreshEntity(arg2_mbc4599615af55372);

      for (ServerPlayer local5_2_mbc4599615af55372 : arg0_mbc4599615af55372.getEntitiesOfClass(
         ServerPlayer.class, arg2_mbc4599615af55372.getBoundingBox().inflate(5.0)
      )) {
         CriteriaTriggers.SUMMONED_ENTITY.trigger(local5_2_mbc4599615af55372, arg2_mbc4599615af55372);
      }

      updatePatternBlocks(arg0_mbc4599615af55372, arg1_mbc4599615af55372);
   }

   public static void clearPatternBlocks(Level arg0_m3429d1997504a44d, BlockPattern.BlockPatternMatch arg1_m3429d1997504a44d) {
      for (int local2_1_m3429d1997504a44d = 0; local2_1_m3429d1997504a44d < arg1_m3429d1997504a44d.getWidth(); local2_1_m3429d1997504a44d++) {
         for (int local3_2_m3429d1997504a44d = 0; local3_2_m3429d1997504a44d < arg1_m3429d1997504a44d.getHeight(); local3_2_m3429d1997504a44d++) {
            BlockInWorld local4_3_m3429d1997504a44d = arg1_m3429d1997504a44d.getBlock(local2_1_m3429d1997504a44d, local3_2_m3429d1997504a44d, 0);
            arg0_m3429d1997504a44d.setBlock(local4_3_m3429d1997504a44d.getPos(), Blocks.AIR.defaultBlockState(), 2);
            arg0_m3429d1997504a44d.levelEvent(2001, local4_3_m3429d1997504a44d.getPos(), Block.getId(local4_3_m3429d1997504a44d.getState()));
         }
      }
   }

   public boolean canSpawnGolem(LevelReader arg0_m1f7d2de5868e0ee2, BlockPos arg1_m1f7d2de5868e0ee2) {
      return this.getOrCreateSnowGolemBase().find(arg0_m1f7d2de5868e0ee2, arg1_m1f7d2de5868e0ee2) != null
         || this.getOrCreateIronGolemBase().find(arg0_m1f7d2de5868e0ee2, arg1_m1f7d2de5868e0ee2) != null;
   }

   @Override
   public MapCodec<? extends CarvedPumpkinBlock> codec() {
      return CODEC;
   }

   private BlockPattern getOrCreateIronGolemBase() {
      if (this.ironGolemBase == null) {
         this.ironGolemBase = BlockPatternBuilder.start()
            .aisle("~ ~", "###", "~#~")
            .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK)))
            .where('~', arg0_m432530f15bffe4cb -> arg0_m432530f15bffe4cb.getState().isAir())
            .build();
      }

      return this.ironGolemBase;
   }

   private BlockPattern getOrCreateSnowGolemFull() {
      if (this.snowGolemFull == null) {
         this.snowGolemFull = BlockPatternBuilder.start()
            .aisle("^", "#", "#")
            .where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE))
            .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK)))
            .build();
      }

      return this.snowGolemFull;
   }

   private BlockPattern getOrCreateSnowGolemBase() {
      if (this.snowGolemBase == null) {
         this.snowGolemBase = BlockPatternBuilder.start()
            .aisle(" ", "#", "#")
            .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK)))
            .build();
      }

      return this.snowGolemBase;
   }

   private BlockPattern getOrCreateIronGolemFull() {
      if (this.ironGolemFull == null) {
         this.ironGolemFull = BlockPatternBuilder.start()
            .aisle("~^~", "###", "~#~")
            .where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE))
            .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK)))
            .where('~', arg0_m76ee0cd4c874d9bb -> arg0_m76ee0cd4c874d9bb.getState().isAir())
            .build();
      }

      return this.ironGolemFull;
   }

   public static void updatePatternBlocks(Level arg0_m6cd7a36068cd2494, BlockPattern.BlockPatternMatch arg1_m6cd7a36068cd2494) {
      for (int local2_1_m6cd7a36068cd2494 = 0; local2_1_m6cd7a36068cd2494 < arg1_m6cd7a36068cd2494.getWidth(); local2_1_m6cd7a36068cd2494++) {
         for (int local3_2_m6cd7a36068cd2494 = 0; local3_2_m6cd7a36068cd2494 < arg1_m6cd7a36068cd2494.getHeight(); local3_2_m6cd7a36068cd2494++) {
            BlockInWorld local4_3_m6cd7a36068cd2494 = arg1_m6cd7a36068cd2494.getBlock(local2_1_m6cd7a36068cd2494, local3_2_m6cd7a36068cd2494, 0);
            arg0_m6cd7a36068cd2494.blockUpdated(local4_3_m6cd7a36068cd2494.getPos(), Blocks.AIR);
         }
      }
   }

   @Override
   protected void onPlace(
      BlockState arg0_mc902042379b3ecd0,
      Level arg1_mc902042379b3ecd0,
      BlockPos arg2_mc902042379b3ecd0,
      BlockState arg3_mc902042379b3ecd0,
      boolean arg4_mc902042379b3ecd0
   ) {
      if (!arg3_mc902042379b3ecd0.is(arg0_mc902042379b3ecd0.getBlock())) {
         this.trySpawnGolem(arg1_mc902042379b3ecd0, arg2_mc902042379b3ecd0);
      }
   }
}
