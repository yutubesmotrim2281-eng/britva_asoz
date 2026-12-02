package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

public class StructureBlock extends BaseEntityBlock implements GameMasterBlock {
   public static final MapCodec<StructureBlock> CODEC = simpleCodec(StructureBlock::new);
   public static final EnumProperty<StructureMode> MODE = BlockStateProperties.STRUCTUREBLOCK_MODE;

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m6a6562b53323330c, BlockState arg1_m6a6562b53323330c) {
      return new StructureBlockEntity(arg0_m6a6562b53323330c, arg1_m6a6562b53323330c);
   }

   @Override
   public MapCodec<StructureBlock> codec() {
      return CODEC;
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_md4d657a01a495030,
      Level arg1_md4d657a01a495030,
      BlockPos arg2_md4d657a01a495030,
      Block arg3_md4d657a01a495030,
      @Nullable Orientation arg4_md4d657a01a495030,
      boolean arg5_md4d657a01a495030
   ) {
      if (arg1_md4d657a01a495030 instanceof ServerLevel
         && arg1_md4d657a01a495030.getBlockEntity(arg2_md4d657a01a495030) instanceof StructureBlockEntity local7_1_md4d657a01a495030) {
         boolean local8_2_md4d657a01a495030 = arg1_md4d657a01a495030.hasNeighborSignal(arg2_md4d657a01a495030);
         boolean local9_3_md4d657a01a495030 = local7_1_md4d657a01a495030.isPowered();
         if (local8_2_md4d657a01a495030 && !local9_3_md4d657a01a495030) {
            local7_1_md4d657a01a495030.setPowered(true);
            this.trigger((ServerLevel)arg1_md4d657a01a495030, local7_1_md4d657a01a495030);
         } else if (!local8_2_md4d657a01a495030 && local9_3_md4d657a01a495030) {
            local7_1_md4d657a01a495030.setPowered(false);
         }
      }
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m36217e5e755c68c1,
      Level arg1_m36217e5e755c68c1,
      BlockPos arg2_m36217e5e755c68c1,
      Player arg3_m36217e5e755c68c1,
      BlockHitResult arg4_m36217e5e755c68c1
   ) {
      BlockEntity local6_1_m36217e5e755c68c1 = arg1_m36217e5e755c68c1.getBlockEntity(arg2_m36217e5e755c68c1);
      return local6_1_m36217e5e755c68c1 instanceof StructureBlockEntity
         ? (InteractionResult)(
            ((StructureBlockEntity)local6_1_m36217e5e755c68c1).usedBy(arg3_m36217e5e755c68c1) ? InteractionResult.SUCCESS : InteractionResult.PASS
         )
         : InteractionResult.PASS;
   }

   @Override
   public void setPlacedBy(
      Level arg0_m8f9581f603fe5abc,
      BlockPos arg1_m8f9581f603fe5abc,
      BlockState arg2_m8f9581f603fe5abc,
      @Nullable LivingEntity arg3_m8f9581f603fe5abc,
      ItemStack arg4_m8f9581f603fe5abc
   ) {
      if (!arg0_m8f9581f603fe5abc.isClientSide && arg3_m8f9581f603fe5abc != null) {
         BlockEntity local6_1_m8f9581f603fe5abc = arg0_m8f9581f603fe5abc.getBlockEntity(arg1_m8f9581f603fe5abc);
         if (local6_1_m8f9581f603fe5abc instanceof StructureBlockEntity) {
            ((StructureBlockEntity)local6_1_m8f9581f603fe5abc).createdBy(arg3_m8f9581f603fe5abc);
         }
      }
   }

   protected StructureBlock(BlockBehaviour.Properties arg0_mbec279a059efe913) {
      super(arg0_mbec279a059efe913);
      this.registerDefaultState(this.stateDefinition.any().setValue(MODE, StructureMode.LOAD));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m4b1ad9c11ac0ac53) {
      arg0_m4b1ad9c11ac0ac53.add(MODE);
   }

   private void trigger(ServerLevel arg0_m1f7da5b5e454be90, StructureBlockEntity arg1_m1f7da5b5e454be90) {
      switch (arg1_m1f7da5b5e454be90.getMode()) {
         case SAVE:
            arg1_m1f7da5b5e454be90.saveStructure(false);
            break;
         case LOAD:
            arg1_m1f7da5b5e454be90.placeStructure(arg0_m1f7da5b5e454be90);
            break;
         case CORNER:
            arg1_m1f7da5b5e454be90.unloadStructure();
         case DATA:
      }
   }
}
