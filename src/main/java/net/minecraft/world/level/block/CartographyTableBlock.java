package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CartographyTableBlock extends Block {
   public static final MapCodec<CartographyTableBlock> CODEC = simpleCodec(CartographyTableBlock::new);
   private static final Component CONTAINER_TITLE = Component.translatable("container.cartography_table");

   @Nullable
   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_m1bfd35b00050dcac, Level arg1_m1bfd35b00050dcac, BlockPos arg2_m1bfd35b00050dcac) {
      return new SimpleMenuProvider(
         (arg2_med474237674c9099, arg3_med474237674c9099, arg4_med474237674c9099) -> new CartographyTableMenu(
            arg2_med474237674c9099, arg3_med474237674c9099, ContainerLevelAccess.create(arg1_m1bfd35b00050dcac, arg2_m1bfd35b00050dcac)
         ),
         CONTAINER_TITLE
      );
   }

   @Override
   public MapCodec<CartographyTableBlock> codec() {
      return CODEC;
   }

   protected CartographyTableBlock(BlockBehaviour.Properties arg0_mb4cafd119458a981) {
      super(arg0_mb4cafd119458a981);
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m29159167e41625f5,
      Level arg1_m29159167e41625f5,
      BlockPos arg2_m29159167e41625f5,
      Player arg3_m29159167e41625f5,
      BlockHitResult arg4_m29159167e41625f5
   ) {
      if (!arg1_m29159167e41625f5.isClientSide) {
         arg3_m29159167e41625f5.openMenu(arg0_m29159167e41625f5.getMenuProvider(arg1_m29159167e41625f5, arg2_m29159167e41625f5));
         arg3_m29159167e41625f5.awardStat(Stats.INTERACT_WITH_CARTOGRAPHY_TABLE);
      }

      return InteractionResult.SUCCESS;
   }
}
