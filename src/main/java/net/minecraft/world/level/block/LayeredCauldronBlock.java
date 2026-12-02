package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class LayeredCauldronBlock extends AbstractCauldronBlock {
   public static final MapCodec<LayeredCauldronBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_md347189091e43a1e -> arg0_md347189091e43a1e.group(
            Biome.Precipitation.CODEC.fieldOf("precipitation").forGetter(arg0_m56d0518ec5669bf3 -> arg0_m56d0518ec5669bf3.precipitationType),
            CauldronInteraction.CODEC.fieldOf("interactions").forGetter(arg0_m0e3950e7768d8a52 -> arg0_m0e3950e7768d8a52.interactions),
            propertiesCodec()
         )
         .apply(arg0_md347189091e43a1e, LayeredCauldronBlock::new)
   );
   public static final int MIN_FILL_LEVEL = 1;
   public static final int MAX_FILL_LEVEL = 3;
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_CAULDRON;
   private static final int BASE_CONTENT_HEIGHT = 6;
   private static final double HEIGHT_PER_LEVEL = 3.0;
   private final Biome.Precipitation precipitationType;

   @Override
   protected boolean canReceiveStalactiteDrip(Fluid arg0_m86deb9798747784a) {
      return arg0_m86deb9798747784a == Fluids.WATER && this.precipitationType == Biome.Precipitation.RAIN;
   }

   @Override
   protected void receiveStalactiteDrip(
      BlockState arg0_m8e9b423c5b98669c, Level arg1_m8e9b423c5b98669c, BlockPos arg2_m8e9b423c5b98669c, Fluid arg3_m8e9b423c5b98669c
   ) {
      if (!this.isFull(arg0_m8e9b423c5b98669c)) {
         BlockState local5_1_m8e9b423c5b98669c = arg0_m8e9b423c5b98669c.setValue(LEVEL, arg0_m8e9b423c5b98669c.getValue(LEVEL) + 1);
         arg1_m8e9b423c5b98669c.setBlockAndUpdate(arg2_m8e9b423c5b98669c, local5_1_m8e9b423c5b98669c);
         arg1_m8e9b423c5b98669c.gameEvent(GameEvent.BLOCK_CHANGE, arg2_m8e9b423c5b98669c, GameEvent.Context.of(local5_1_m8e9b423c5b98669c));
         arg1_m8e9b423c5b98669c.levelEvent(1047, arg2_m8e9b423c5b98669c, 0);
      }
   }

   @Override
   protected double getContentHeight(BlockState arg0_mf71647ade0a7a68d) {
      return (6.0 + arg0_mf71647ade0a7a68d.getValue(LEVEL).intValue() * 3.0) / 16.0;
   }

   private void handleEntityOnFireInside(BlockState arg0_m83752337acdcf21c, Level arg1_m83752337acdcf21c, BlockPos arg2_m83752337acdcf21c) {
      if (this.precipitationType == Biome.Precipitation.SNOW) {
         lowerFillLevel(
            Blocks.WATER_CAULDRON.defaultBlockState().setValue(LEVEL, arg0_m83752337acdcf21c.getValue(LEVEL)), arg1_m83752337acdcf21c, arg2_m83752337acdcf21c
         );
      } else {
         lowerFillLevel(arg0_m83752337acdcf21c, arg1_m83752337acdcf21c, arg2_m83752337acdcf21c);
      }
   }

   public LayeredCauldronBlock(
      Biome.Precipitation arg0_maec7abffd8c3f7b0, CauldronInteraction.InteractionMap arg1_maec7abffd8c3f7b0, BlockBehaviour.Properties arg2_maec7abffd8c3f7b0
   ) {
      super(arg2_maec7abffd8c3f7b0, arg1_maec7abffd8c3f7b0);
      this.precipitationType = arg0_maec7abffd8c3f7b0;
      this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 1));
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m12900fc5c65aec62, Level arg1_m12900fc5c65aec62, BlockPos arg2_m12900fc5c65aec62) {
      return arg0_m12900fc5c65aec62.getValue(LEVEL);
   }

   @Override
   protected void entityInside(BlockState arg0_m6731113affc6b419, Level arg1_m6731113affc6b419, BlockPos arg2_m6731113affc6b419, Entity arg3_m6731113affc6b419) {
      if (arg1_m6731113affc6b419 instanceof ServerLevel local5_1_m6731113affc6b419
         && arg3_m6731113affc6b419.isOnFire()
         && this.isEntityInsideContent(arg0_m6731113affc6b419, arg2_m6731113affc6b419, arg3_m6731113affc6b419)) {
         arg3_m6731113affc6b419.clearFire();
         if (arg3_m6731113affc6b419.mayInteract(local5_1_m6731113affc6b419, arg2_m6731113affc6b419)) {
            this.handleEntityOnFireInside(arg0_m6731113affc6b419, arg1_m6731113affc6b419, arg2_m6731113affc6b419);
         }
      }
   }

   public static void lowerFillLevel(BlockState arg0_mdab1ab482b2a24be, Level arg1_mdab1ab482b2a24be, BlockPos arg2_mdab1ab482b2a24be) {
      int local3_1_mdab1ab482b2a24be = arg0_mdab1ab482b2a24be.getValue(LEVEL) - 1;
      BlockState local4_4_mdab1ab482b2a24be = local3_1_mdab1ab482b2a24be == 0
         ? Blocks.CAULDRON.defaultBlockState()
         : arg0_mdab1ab482b2a24be.setValue(LEVEL, local3_1_mdab1ab482b2a24be);
      arg1_mdab1ab482b2a24be.setBlockAndUpdate(arg2_mdab1ab482b2a24be, local4_4_mdab1ab482b2a24be);
      arg1_mdab1ab482b2a24be.gameEvent(GameEvent.BLOCK_CHANGE, arg2_mdab1ab482b2a24be, GameEvent.Context.of(local4_4_mdab1ab482b2a24be));
   }

   @Override
   public void handlePrecipitation(
      BlockState arg0_m73f602cafc115fe9, Level arg1_m73f602cafc115fe9, BlockPos arg2_m73f602cafc115fe9, Biome.Precipitation arg3_m73f602cafc115fe9
   ) {
      if (CauldronBlock.shouldHandlePrecipitation(arg1_m73f602cafc115fe9, arg3_m73f602cafc115fe9)
         && arg0_m73f602cafc115fe9.getValue(LEVEL) != 3
         && arg3_m73f602cafc115fe9 == this.precipitationType) {
         BlockState local5_1_m73f602cafc115fe9 = arg0_m73f602cafc115fe9.cycle(LEVEL);
         arg1_m73f602cafc115fe9.setBlockAndUpdate(arg2_m73f602cafc115fe9, local5_1_m73f602cafc115fe9);
         arg1_m73f602cafc115fe9.gameEvent(GameEvent.BLOCK_CHANGE, arg2_m73f602cafc115fe9, GameEvent.Context.of(local5_1_m73f602cafc115fe9));
      }
   }

   @Override
   public MapCodec<LayeredCauldronBlock> codec() {
      return CODEC;
   }

   @Override
   public boolean isFull(BlockState arg0_mb1215961b41aa3d6) {
      return arg0_mb1215961b41aa3d6.getValue(LEVEL) == 3;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m620fe3b50531c963) {
      arg0_m620fe3b50531c963.add(LEVEL);
   }
}
