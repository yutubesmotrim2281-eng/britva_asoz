package net.minecraft.world.level.block;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class DropperBlock extends DispenserBlock {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<DropperBlock> CODEC = simpleCodec(DropperBlock::new);
   private static final DispenseItemBehavior DISPENSE_BEHAVIOUR = new DefaultDispenseItemBehavior();

   @Override
   protected void dispenseFrom(ServerLevel arg0_m4ed3efa667b218de, BlockState arg1_m4ed3efa667b218de, BlockPos arg2_m4ed3efa667b218de) {
      DispenserBlockEntity local4_1_m4ed3efa667b218de = arg0_m4ed3efa667b218de.getBlockEntity(arg2_m4ed3efa667b218de, BlockEntityType.DROPPER).orElse(null);
      if (local4_1_m4ed3efa667b218de == null) {
         LOGGER.warn("Ignoring dispensing attempt for Dropper without matching block entity at {}", arg2_m4ed3efa667b218de);
      } else {
         BlockSource local5_3_m4ed3efa667b218de = new BlockSource(
            arg0_m4ed3efa667b218de, arg2_m4ed3efa667b218de, arg1_m4ed3efa667b218de, local4_1_m4ed3efa667b218de
         );
         int local6_4_m4ed3efa667b218de = local4_1_m4ed3efa667b218de.getRandomSlot(arg0_m4ed3efa667b218de.random);
         if (local6_4_m4ed3efa667b218de < 0) {
            arg0_m4ed3efa667b218de.levelEvent(1001, arg2_m4ed3efa667b218de, 0);
         } else {
            ItemStack local7_6_m4ed3efa667b218de = local4_1_m4ed3efa667b218de.getItem(local6_4_m4ed3efa667b218de);
            if (!local7_6_m4ed3efa667b218de.isEmpty()) {
               Direction local8_7_m4ed3efa667b218de = arg0_m4ed3efa667b218de.getBlockState(arg2_m4ed3efa667b218de).getValue(FACING);
               Container local9_8_m4ed3efa667b218de = HopperBlockEntity.getContainerAt(
                  arg0_m4ed3efa667b218de, arg2_m4ed3efa667b218de.relative(local8_7_m4ed3efa667b218de)
               );
               ItemStack local10_9_m4ed3efa667b218de;
               if (local9_8_m4ed3efa667b218de == null) {
                  local10_9_m4ed3efa667b218de = DISPENSE_BEHAVIOUR.dispense(local5_3_m4ed3efa667b218de, local7_6_m4ed3efa667b218de);
               } else {
                  local10_9_m4ed3efa667b218de = HopperBlockEntity.addItem(
                     local4_1_m4ed3efa667b218de,
                     local9_8_m4ed3efa667b218de,
                     local7_6_m4ed3efa667b218de.copyWithCount(1),
                     local8_7_m4ed3efa667b218de.getOpposite()
                  );
                  if (local10_9_m4ed3efa667b218de.isEmpty()) {
                     local10_9_m4ed3efa667b218de = local7_6_m4ed3efa667b218de.copy();
                     local10_9_m4ed3efa667b218de.shrink(1);
                  } else {
                     local10_9_m4ed3efa667b218de = local7_6_m4ed3efa667b218de.copy();
                  }
               }

               local4_1_m4ed3efa667b218de.setItem(local6_4_m4ed3efa667b218de, local10_9_m4ed3efa667b218de);
            }
         }
      }
   }

   @Override
   protected DispenseItemBehavior getDispenseMethod(Level arg0_m48c3055787903818, ItemStack arg1_m48c3055787903818) {
      return DISPENSE_BEHAVIOUR;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m6dd984db12ef53b2, BlockState arg1_m6dd984db12ef53b2) {
      return new DropperBlockEntity(arg0_m6dd984db12ef53b2, arg1_m6dd984db12ef53b2);
   }

   @Override
   public MapCodec<DropperBlock> codec() {
      return CODEC;
   }

   public DropperBlock(BlockBehaviour.Properties arg0_m1db3686b0598d7be) {
      super(arg0_m1db3686b0598d7be);
   }
}
