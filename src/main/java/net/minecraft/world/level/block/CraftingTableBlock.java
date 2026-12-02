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
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CraftingTableBlock extends Block {
   public static final MapCodec<CraftingTableBlock> CODEC = simpleCodec(CraftingTableBlock::new);
   private static final Component CONTAINER_TITLE = Component.translatable("container.crafting");

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m82f40ee088279394,
      Level arg1_m82f40ee088279394,
      BlockPos arg2_m82f40ee088279394,
      Player arg3_m82f40ee088279394,
      BlockHitResult arg4_m82f40ee088279394
   ) {
      if (!arg1_m82f40ee088279394.isClientSide) {
         arg3_m82f40ee088279394.openMenu(arg0_m82f40ee088279394.getMenuProvider(arg1_m82f40ee088279394, arg2_m82f40ee088279394));
         arg3_m82f40ee088279394.awardStat(Stats.INTERACT_WITH_CRAFTING_TABLE);
      }

      return InteractionResult.SUCCESS;
   }

   protected CraftingTableBlock(BlockBehaviour.Properties arg0_mc679a3acedcbead2) {
      super(arg0_mc679a3acedcbead2);
   }

   @Override
   public MapCodec<? extends CraftingTableBlock> codec() {
      return CODEC;
   }

   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_m84e2593c2b46c307, Level arg1_m84e2593c2b46c307, BlockPos arg2_m84e2593c2b46c307) {
      return new SimpleMenuProvider(
         (arg2_m8864c84411642a5f, arg3_m8864c84411642a5f, arg4_m8864c84411642a5f) -> new CraftingMenu(
            arg2_m8864c84411642a5f, arg3_m8864c84411642a5f, ContainerLevelAccess.create(arg1_m84e2593c2b46c307, arg2_m84e2593c2b46c307)
         ),
         CONTAINER_TITLE
      );
   }
}
