package net.minecraft.world.item;

import com.google.common.base.Suppliers;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class HoneycombItem extends Item implements SignApplicator {
   public static final Supplier<BiMap<Block, Block>> WAXABLES = Suppliers.memoize(
      () -> ImmutableBiMap.<Block, Block>builder()
         .put(Blocks.COPPER_BLOCK, Blocks.WAXED_COPPER_BLOCK)
         .put(Blocks.EXPOSED_COPPER, Blocks.WAXED_EXPOSED_COPPER)
         .put(Blocks.WEATHERED_COPPER, Blocks.WAXED_WEATHERED_COPPER)
         .put(Blocks.OXIDIZED_COPPER, Blocks.WAXED_OXIDIZED_COPPER)
         .put(Blocks.CUT_COPPER, Blocks.WAXED_CUT_COPPER)
         .put(Blocks.EXPOSED_CUT_COPPER, Blocks.WAXED_EXPOSED_CUT_COPPER)
         .put(Blocks.WEATHERED_CUT_COPPER, Blocks.WAXED_WEATHERED_CUT_COPPER)
         .put(Blocks.OXIDIZED_CUT_COPPER, Blocks.WAXED_OXIDIZED_CUT_COPPER)
         .put(Blocks.CUT_COPPER_SLAB, Blocks.WAXED_CUT_COPPER_SLAB)
         .put(Blocks.EXPOSED_CUT_COPPER_SLAB, Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB)
         .put(Blocks.WEATHERED_CUT_COPPER_SLAB, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB)
         .put(Blocks.OXIDIZED_CUT_COPPER_SLAB, Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB)
         .put(Blocks.CUT_COPPER_STAIRS, Blocks.WAXED_CUT_COPPER_STAIRS)
         .put(Blocks.EXPOSED_CUT_COPPER_STAIRS, Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS)
         .put(Blocks.WEATHERED_CUT_COPPER_STAIRS, Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS)
         .put(Blocks.OXIDIZED_CUT_COPPER_STAIRS, Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS)
         .put(Blocks.CHISELED_COPPER, Blocks.WAXED_CHISELED_COPPER)
         .put(Blocks.EXPOSED_CHISELED_COPPER, Blocks.WAXED_EXPOSED_CHISELED_COPPER)
         .put(Blocks.WEATHERED_CHISELED_COPPER, Blocks.WAXED_WEATHERED_CHISELED_COPPER)
         .put(Blocks.OXIDIZED_CHISELED_COPPER, Blocks.WAXED_OXIDIZED_CHISELED_COPPER)
         .put(Blocks.COPPER_DOOR, Blocks.WAXED_COPPER_DOOR)
         .put(Blocks.EXPOSED_COPPER_DOOR, Blocks.WAXED_EXPOSED_COPPER_DOOR)
         .put(Blocks.WEATHERED_COPPER_DOOR, Blocks.WAXED_WEATHERED_COPPER_DOOR)
         .put(Blocks.OXIDIZED_COPPER_DOOR, Blocks.WAXED_OXIDIZED_COPPER_DOOR)
         .put(Blocks.COPPER_TRAPDOOR, Blocks.WAXED_COPPER_TRAPDOOR)
         .put(Blocks.EXPOSED_COPPER_TRAPDOOR, Blocks.WAXED_EXPOSED_COPPER_TRAPDOOR)
         .put(Blocks.WEATHERED_COPPER_TRAPDOOR, Blocks.WAXED_WEATHERED_COPPER_TRAPDOOR)
         .put(Blocks.OXIDIZED_COPPER_TRAPDOOR, Blocks.WAXED_OXIDIZED_COPPER_TRAPDOOR)
         .put(Blocks.COPPER_GRATE, Blocks.WAXED_COPPER_GRATE)
         .put(Blocks.EXPOSED_COPPER_GRATE, Blocks.WAXED_EXPOSED_COPPER_GRATE)
         .put(Blocks.WEATHERED_COPPER_GRATE, Blocks.WAXED_WEATHERED_COPPER_GRATE)
         .put(Blocks.OXIDIZED_COPPER_GRATE, Blocks.WAXED_OXIDIZED_COPPER_GRATE)
         .put(Blocks.COPPER_BULB, Blocks.WAXED_COPPER_BULB)
         .put(Blocks.EXPOSED_COPPER_BULB, Blocks.WAXED_EXPOSED_COPPER_BULB)
         .put(Blocks.WEATHERED_COPPER_BULB, Blocks.WAXED_WEATHERED_COPPER_BULB)
         .put(Blocks.OXIDIZED_COPPER_BULB, Blocks.WAXED_OXIDIZED_COPPER_BULB)
         .build()
   );
   public static final Supplier<BiMap<Block, Block>> WAX_OFF_BY_BLOCK = Suppliers.memoize(() -> WAXABLES.get().inverse());

   public HoneycombItem(Item.Properties arg0_mbc50c07dfe07bc57) {
      super(arg0_mbc50c07dfe07bc57);
   }

   @Override
   public boolean canApplyToSign(SignText arg0_mc254015257468b18, Player arg1_mc254015257468b18) {
      return true;
   }

   @Override
   public boolean tryApplyToSign(
      Level arg0_m99ba2a8ad57e9162, SignBlockEntity arg1_m99ba2a8ad57e9162, boolean arg2_m99ba2a8ad57e9162, Player arg3_m99ba2a8ad57e9162
   ) {
      if (arg1_m99ba2a8ad57e9162.setWaxed(true)) {
         arg0_m99ba2a8ad57e9162.levelEvent(null, 3003, arg1_m99ba2a8ad57e9162.getBlockPos(), 0);
         return true;
      } else {
         return false;
      }
   }

   public static Optional<BlockState> getWaxed(BlockState arg0_m16801a92c945f830) {
      return Optional.ofNullable(WAXABLES.get().get(arg0_m16801a92c945f830.getBlock()))
         .map(arg1_mb7fcb9cdbe4d6428 -> arg1_mb7fcb9cdbe4d6428.withPropertiesOf(arg0_m16801a92c945f830));
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_me7895f2ac1915ada) {
      Level local2_1_me7895f2ac1915ada = arg0_me7895f2ac1915ada.getLevel();
      BlockPos local3_2_me7895f2ac1915ada = arg0_me7895f2ac1915ada.getClickedPos();
      BlockState local4_3_me7895f2ac1915ada = local2_1_me7895f2ac1915ada.getBlockState(local3_2_me7895f2ac1915ada);
      return getWaxed(local4_3_me7895f2ac1915ada)
         .<InteractionResult>map(
            arg3_md146f53f6fb011f6 -> {
               Player local4_1_md146f53f6fb011f6 = arg0_me7895f2ac1915ada.getPlayer();
               ItemStack local5_2_md146f53f6fb011f6 = arg0_me7895f2ac1915ada.getItemInHand();
               if (local4_1_md146f53f6fb011f6 instanceof ServerPlayer local6_3_md146f53f6fb011f6) {
                  CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(local6_3_md146f53f6fb011f6, local3_2_me7895f2ac1915ada, local5_2_md146f53f6fb011f6);
               }

               local5_2_md146f53f6fb011f6.shrink(1);
               local2_1_me7895f2ac1915ada.setBlock(local3_2_me7895f2ac1915ada, arg3_md146f53f6fb011f6, 11);
               local2_1_me7895f2ac1915ada.gameEvent(
                  GameEvent.BLOCK_CHANGE, local3_2_me7895f2ac1915ada, GameEvent.Context.of(local4_1_md146f53f6fb011f6, arg3_md146f53f6fb011f6)
               );
               local2_1_me7895f2ac1915ada.levelEvent(local4_1_md146f53f6fb011f6, 3003, local3_2_me7895f2ac1915ada, 0);
               return InteractionResult.SUCCESS;
            }
         )
         .orElse(InteractionResult.PASS);
   }
}
