package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.BlockHitResult;

public class JigsawBlock extends Block implements GameMasterBlock, EntityBlock {
   public static final MapCodec<JigsawBlock> CODEC = simpleCodec(JigsawBlock::new);
   public static final EnumProperty<FrontAndTop> ORIENTATION = BlockStateProperties.ORIENTATION;

   public static boolean canAttach(StructureTemplate.JigsawBlockInfo arg0_mdc7510cc150e5e83, StructureTemplate.JigsawBlockInfo arg1_mdc7510cc150e5e83) {
      Direction local2_1_mdc7510cc150e5e83 = getFrontFacing(arg0_mdc7510cc150e5e83.info().state());
      Direction local3_2_mdc7510cc150e5e83 = getFrontFacing(arg1_mdc7510cc150e5e83.info().state());
      Direction local4_3_mdc7510cc150e5e83 = getTopFacing(arg0_mdc7510cc150e5e83.info().state());
      Direction local5_4_mdc7510cc150e5e83 = getTopFacing(arg1_mdc7510cc150e5e83.info().state());
      JigsawBlockEntity.JointType local6_5_mdc7510cc150e5e83 = arg0_mdc7510cc150e5e83.jointType();
      boolean local7_8_mdc7510cc150e5e83 = local6_5_mdc7510cc150e5e83 == JigsawBlockEntity.JointType.ROLLABLE;
      return local2_1_mdc7510cc150e5e83 == local3_2_mdc7510cc150e5e83.getOpposite()
         && (local7_8_mdc7510cc150e5e83 || local4_3_mdc7510cc150e5e83 == local5_4_mdc7510cc150e5e83)
         && arg0_mdc7510cc150e5e83.target().equals(arg1_mdc7510cc150e5e83.name());
   }

   @Override
   public MapCodec<JigsawBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m86bfff5c3b2fb547, Rotation arg1_m86bfff5c3b2fb547) {
      return arg0_m86bfff5c3b2fb547.setValue(ORIENTATION, arg1_m86bfff5c3b2fb547.rotation().rotate(arg0_m86bfff5c3b2fb547.getValue(ORIENTATION)));
   }

   public static Direction getFrontFacing(BlockState arg0_m3244c632c815f09c) {
      return arg0_m3244c632c815f09c.getValue(ORIENTATION).front();
   }

   public static Direction getTopFacing(BlockState arg0_m85b418674d183a44) {
      return arg0_m85b418674d183a44.getValue(ORIENTATION).top();
   }

   @Override
   protected BlockState mirror(BlockState arg0_m8393df332c982ebd, Mirror arg1_m8393df332c982ebd) {
      return arg0_m8393df332c982ebd.setValue(ORIENTATION, arg1_m8393df332c982ebd.rotation().rotate(arg0_m8393df332c982ebd.getValue(ORIENTATION)));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_md140e2f1f2fdf4c5) {
      arg0_md140e2f1f2fdf4c5.add(ORIENTATION);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mc0d45daedf1a5fcc, BlockState arg1_mc0d45daedf1a5fcc) {
      return new JigsawBlockEntity(arg0_mc0d45daedf1a5fcc, arg1_mc0d45daedf1a5fcc);
   }

   protected JigsawBlock(BlockBehaviour.Properties arg0_m903c40734815c79c) {
      super(arg0_m903c40734815c79c);
      this.registerDefaultState(this.stateDefinition.any().setValue(ORIENTATION, FrontAndTop.NORTH_UP));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m0786b2968c2c38f9) {
      Direction local2_1_m0786b2968c2c38f9 = arg0_m0786b2968c2c38f9.getClickedFace();
      Direction local3_2_m0786b2968c2c38f9;
      if (local2_1_m0786b2968c2c38f9.getAxis() == Direction.Axis.Y) {
         local3_2_m0786b2968c2c38f9 = arg0_m0786b2968c2c38f9.getHorizontalDirection().getOpposite();
      } else {
         local3_2_m0786b2968c2c38f9 = Direction.UP;
      }

      return this.defaultBlockState().setValue(ORIENTATION, FrontAndTop.fromFrontAndTop(local2_1_m0786b2968c2c38f9, local3_2_m0786b2968c2c38f9));
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mbefc53ff4496e590,
      Level arg1_mbefc53ff4496e590,
      BlockPos arg2_mbefc53ff4496e590,
      Player arg3_mbefc53ff4496e590,
      BlockHitResult arg4_mbefc53ff4496e590
   ) {
      BlockEntity local6_1_mbefc53ff4496e590 = arg1_mbefc53ff4496e590.getBlockEntity(arg2_mbefc53ff4496e590);
      if (local6_1_mbefc53ff4496e590 instanceof JigsawBlockEntity && arg3_mbefc53ff4496e590.canUseGameMasterBlocks()) {
         arg3_mbefc53ff4496e590.openJigsawBlock((JigsawBlockEntity)local6_1_mbefc53ff4496e590);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }
}
