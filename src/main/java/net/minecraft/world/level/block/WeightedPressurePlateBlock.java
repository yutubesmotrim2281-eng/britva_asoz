package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class WeightedPressurePlateBlock extends BasePressurePlateBlock {
   public static final MapCodec<WeightedPressurePlateBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me8f87f103cc51b42 -> arg0_me8f87f103cc51b42.group(
            Codec.intRange(1, 1024).fieldOf("max_weight").forGetter(arg0_mfb21a8ff424646f5 -> arg0_mfb21a8ff424646f5.maxWeight),
            BlockSetType.CODEC.fieldOf("block_set_type").forGetter(arg0_mbaa3ba3f41e96f1e -> arg0_mbaa3ba3f41e96f1e.type),
            propertiesCodec()
         )
         .apply(arg0_me8f87f103cc51b42, WeightedPressurePlateBlock::new)
   );
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   private final int maxWeight;

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m27b8220fecce9560) {
      arg0_m27b8220fecce9560.add(POWER);
   }

   @Override
   protected int getSignalStrength(Level arg0_m7cb8001abb9402e0, BlockPos arg1_m7cb8001abb9402e0) {
      int local3_1_m7cb8001abb9402e0 = Math.min(getEntityCount(arg0_m7cb8001abb9402e0, TOUCH_AABB.move(arg1_m7cb8001abb9402e0), Entity.class), this.maxWeight);
      if (local3_1_m7cb8001abb9402e0 > 0) {
         float local4_2_m7cb8001abb9402e0 = (float)Math.min(this.maxWeight, local3_1_m7cb8001abb9402e0) / this.maxWeight;
         return Mth.ceil(local4_2_m7cb8001abb9402e0 * 15.0F);
      } else {
         return 0;
      }
   }

   @Override
   protected BlockState setSignalForState(BlockState arg0_mc54f294aed10b64c, int arg1_mc54f294aed10b64c) {
      return arg0_mc54f294aed10b64c.setValue(POWER, arg1_mc54f294aed10b64c);
   }

   @Override
   protected int getSignalForState(BlockState arg0_mdd5721bfd188b91c) {
      return arg0_mdd5721bfd188b91c.getValue(POWER);
   }

   @Override
   protected int getPressedTime() {
      return 10;
   }

   protected WeightedPressurePlateBlock(int arg0_m0ffd6f7cddc2d02f, BlockSetType arg1_m0ffd6f7cddc2d02f, BlockBehaviour.Properties arg2_m0ffd6f7cddc2d02f) {
      super(arg2_m0ffd6f7cddc2d02f, arg1_m0ffd6f7cddc2d02f);
      this.registerDefaultState(this.stateDefinition.any().setValue(POWER, 0));
      this.maxWeight = arg0_m0ffd6f7cddc2d02f;
   }

   @Override
   public MapCodec<WeightedPressurePlateBlock> codec() {
      return CODEC;
   }
}
