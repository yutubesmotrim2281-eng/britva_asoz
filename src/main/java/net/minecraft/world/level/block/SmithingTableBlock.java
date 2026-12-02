package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SmithingTableBlock extends CraftingTableBlock {
   public static final MapCodec<SmithingTableBlock> CODEC = simpleCodec(SmithingTableBlock::new);
   private static final Component CONTAINER_TITLE = Component.translatable("container.upgrade");

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_me8ec1f9db61722e3,
      Level arg1_me8ec1f9db61722e3,
      BlockPos arg2_me8ec1f9db61722e3,
      Player arg3_me8ec1f9db61722e3,
      BlockHitResult arg4_me8ec1f9db61722e3
   ) {
      if (!arg1_me8ec1f9db61722e3.isClientSide) {
         arg3_me8ec1f9db61722e3.openMenu(arg0_me8ec1f9db61722e3.getMenuProvider(arg1_me8ec1f9db61722e3, arg2_me8ec1f9db61722e3));
         arg3_me8ec1f9db61722e3.awardStat(Stats.INTERACT_WITH_SMITHING_TABLE);
      }

      return InteractionResult.SUCCESS;
   }

   protected SmithingTableBlock(BlockBehaviour.Properties arg0_mc666b62d9dea69fc) {
      super(arg0_mc666b62d9dea69fc);
   }

   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_m9f22567b48c8bdfb, Level arg1_m9f22567b48c8bdfb, BlockPos arg2_m9f22567b48c8bdfb) {
      return new SimpleMenuProvider(
         (arg2_m5eca7793938c624a, arg3_m5eca7793938c624a, arg4_m5eca7793938c624a) -> new SmithingMenu(
            arg2_m5eca7793938c624a, arg3_m5eca7793938c624a, ContainerLevelAccess.create(arg1_m9f22567b48c8bdfb, arg2_m9f22567b48c8bdfb)
         ),
         CONTAINER_TITLE
      );
   }

   @Override
   public MapCodec<SmithingTableBlock> codec() {
      return CODEC;
   }
}
