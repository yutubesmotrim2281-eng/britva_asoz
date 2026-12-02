package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class PressurePlateBlock extends BasePressurePlateBlock {
   public static final MapCodec<PressurePlateBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m86bfceac4437bfa5 -> arg0_m86bfceac4437bfa5.group(
            BlockSetType.CODEC.fieldOf("block_set_type").forGetter(arg0_mb4473b0182cd2a66 -> arg0_mb4473b0182cd2a66.type), propertiesCodec()
         )
         .apply(arg0_m86bfceac4437bfa5, PressurePlateBlock::new)
   );
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m6bf162b0925bfea9) {
      arg0_m6bf162b0925bfea9.add(POWERED);
   }

   @Override
   public MapCodec<PressurePlateBlock> codec() {
      return CODEC;
   }

   protected PressurePlateBlock(BlockSetType arg0_m6de2ec8fd96698be, BlockBehaviour.Properties arg1_m6de2ec8fd96698be) {
      super(arg1_m6de2ec8fd96698be, arg0_m6de2ec8fd96698be);
      this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
   }

   @Override
   protected int getSignalForState(BlockState arg0_m0bfb9b1a84a2d50c) {
      return arg0_m0bfb9b1a84a2d50c.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected BlockState setSignalForState(BlockState arg0_me98289146e034b70, int arg1_me98289146e034b70) {
      return arg0_me98289146e034b70.setValue(POWERED, arg1_me98289146e034b70 > 0);
   }

   @Override
   protected int getSignalStrength(Level arg0_m9a741e5e72520136, BlockPos arg1_m9a741e5e72520136) {
      Class<? extends Entity> local3_5_m9a741e5e72520136 = switch (this.type.pressurePlateSensitivity()) {
         case EVERYTHING -> Entity.class;
         case MOBS -> LivingEntity.class;
      };
      return getEntityCount(arg0_m9a741e5e72520136, TOUCH_AABB.move(arg1_m9a741e5e72520136), local3_5_m9a741e5e72520136) > 0 ? 15 : 0;
   }
}
