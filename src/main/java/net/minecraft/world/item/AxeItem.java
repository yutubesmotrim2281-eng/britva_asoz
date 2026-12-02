package net.minecraft.world.item;

import com.google.common.collect.ImmutableMap.Builder;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class AxeItem extends DiggerItem {
   protected static final Map<Block, Block> STRIPPABLES = new Builder<Block, Block>()
      .put(Blocks.OAK_WOOD, Blocks.STRIPPED_OAK_WOOD)
      .put(Blocks.OAK_LOG, Blocks.STRIPPED_OAK_LOG)
      .put(Blocks.DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_WOOD)
      .put(Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG)
      .put(Blocks.PALE_OAK_WOOD, Blocks.STRIPPED_PALE_OAK_WOOD)
      .put(Blocks.PALE_OAK_LOG, Blocks.STRIPPED_PALE_OAK_LOG)
      .put(Blocks.ACACIA_WOOD, Blocks.STRIPPED_ACACIA_WOOD)
      .put(Blocks.ACACIA_LOG, Blocks.STRIPPED_ACACIA_LOG)
      .put(Blocks.CHERRY_WOOD, Blocks.STRIPPED_CHERRY_WOOD)
      .put(Blocks.CHERRY_LOG, Blocks.STRIPPED_CHERRY_LOG)
      .put(Blocks.BIRCH_WOOD, Blocks.STRIPPED_BIRCH_WOOD)
      .put(Blocks.BIRCH_LOG, Blocks.STRIPPED_BIRCH_LOG)
      .put(Blocks.JUNGLE_WOOD, Blocks.STRIPPED_JUNGLE_WOOD)
      .put(Blocks.JUNGLE_LOG, Blocks.STRIPPED_JUNGLE_LOG)
      .put(Blocks.SPRUCE_WOOD, Blocks.STRIPPED_SPRUCE_WOOD)
      .put(Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG)
      .put(Blocks.WARPED_STEM, Blocks.STRIPPED_WARPED_STEM)
      .put(Blocks.WARPED_HYPHAE, Blocks.STRIPPED_WARPED_HYPHAE)
      .put(Blocks.CRIMSON_STEM, Blocks.STRIPPED_CRIMSON_STEM)
      .put(Blocks.CRIMSON_HYPHAE, Blocks.STRIPPED_CRIMSON_HYPHAE)
      .put(Blocks.MANGROVE_WOOD, Blocks.STRIPPED_MANGROVE_WOOD)
      .put(Blocks.MANGROVE_LOG, Blocks.STRIPPED_MANGROVE_LOG)
      .put(Blocks.BAMBOO_BLOCK, Blocks.STRIPPED_BAMBOO_BLOCK)
      .build();

   private Optional<BlockState> getStripped(BlockState arg0_mb867b36612eb8a09) {
      return Optional.ofNullable(STRIPPABLES.get(arg0_mb867b36612eb8a09.getBlock()))
         .map(
            arg1_mdbc75a8adcdf7f94 -> arg1_mdbc75a8adcdf7f94.defaultBlockState()
               .setValue(RotatedPillarBlock.AXIS, arg0_mb867b36612eb8a09.getValue(RotatedPillarBlock.AXIS))
         );
   }

   public AxeItem(ToolMaterial arg0_mb1353381ff6eb091, float arg1_mb1353381ff6eb091, float arg2_mb1353381ff6eb091, Item.Properties arg3_mb1353381ff6eb091) {
      super(arg0_mb1353381ff6eb091, BlockTags.MINEABLE_WITH_AXE, arg1_mb1353381ff6eb091, arg2_mb1353381ff6eb091, arg3_mb1353381ff6eb091);
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_mded50475c41517cd) {
      Level local2_1_mded50475c41517cd = arg0_mded50475c41517cd.getLevel();
      BlockPos local3_2_mded50475c41517cd = arg0_mded50475c41517cd.getClickedPos();
      Player local4_3_mded50475c41517cd = arg0_mded50475c41517cd.getPlayer();
      if (playerHasShieldUseIntent(arg0_mded50475c41517cd)) {
         return InteractionResult.PASS;
      }

      Optional<BlockState> local5_5_mded50475c41517cd = this.evaluateNewBlockState(
         local2_1_mded50475c41517cd,
         local3_2_mded50475c41517cd,
         local4_3_mded50475c41517cd,
         local2_1_mded50475c41517cd.getBlockState(local3_2_mded50475c41517cd)
      );
      if (local5_5_mded50475c41517cd.isEmpty()) {
         return InteractionResult.PASS;
      }

      ItemStack local6_7_mded50475c41517cd = arg0_mded50475c41517cd.getItemInHand();
      if (local4_3_mded50475c41517cd instanceof ServerPlayer) {
         CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)local4_3_mded50475c41517cd, local3_2_mded50475c41517cd, local6_7_mded50475c41517cd);
      }

      local2_1_mded50475c41517cd.setBlock(local3_2_mded50475c41517cd, local5_5_mded50475c41517cd.get(), 11);
      local2_1_mded50475c41517cd.gameEvent(
         GameEvent.BLOCK_CHANGE, local3_2_mded50475c41517cd, GameEvent.Context.of(local4_3_mded50475c41517cd, local5_5_mded50475c41517cd.get())
      );
      if (local4_3_mded50475c41517cd != null) {
         local6_7_mded50475c41517cd.hurtAndBreak(1, local4_3_mded50475c41517cd, LivingEntity.getSlotForHand(arg0_mded50475c41517cd.getHand()));
      }

      return InteractionResult.SUCCESS;
   }

   private static boolean playerHasShieldUseIntent(UseOnContext arg0_m0e551cd333de9097) {
      Player local1_1_m0e551cd333de9097 = arg0_m0e551cd333de9097.getPlayer();
      return arg0_m0e551cd333de9097.getHand().equals(InteractionHand.MAIN_HAND)
         && local1_1_m0e551cd333de9097.getOffhandItem().is(Items.SHIELD)
         && !local1_1_m0e551cd333de9097.isSecondaryUseActive();
   }

   private Optional<BlockState> evaluateNewBlockState(
      Level arg0_m3417f09c1732e09b, BlockPos arg1_m3417f09c1732e09b, @Nullable Player arg2_m3417f09c1732e09b, BlockState arg3_m3417f09c1732e09b
   ) {
      Optional<BlockState> local5_1_m3417f09c1732e09b = this.getStripped(arg3_m3417f09c1732e09b);
      if (local5_1_m3417f09c1732e09b.isPresent()) {
         arg0_m3417f09c1732e09b.playSound(arg2_m3417f09c1732e09b, arg1_m3417f09c1732e09b, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
         return local5_1_m3417f09c1732e09b;
      } else {
         Optional<BlockState> local6_3_m3417f09c1732e09b = WeatheringCopper.getPrevious(arg3_m3417f09c1732e09b);
         if (local6_3_m3417f09c1732e09b.isPresent()) {
            arg0_m3417f09c1732e09b.playSound(arg2_m3417f09c1732e09b, arg1_m3417f09c1732e09b, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
            arg0_m3417f09c1732e09b.levelEvent(arg2_m3417f09c1732e09b, 3005, arg1_m3417f09c1732e09b, 0);
            return local6_3_m3417f09c1732e09b;
         } else {
            Optional<BlockState> local7_5_m3417f09c1732e09b = Optional.ofNullable(HoneycombItem.WAX_OFF_BY_BLOCK.get().get(arg3_m3417f09c1732e09b.getBlock()))
               .map(arg1_m388a81df02d17951 -> arg1_m388a81df02d17951.withPropertiesOf(arg3_m3417f09c1732e09b));
            if (local7_5_m3417f09c1732e09b.isPresent()) {
               arg0_m3417f09c1732e09b.playSound(arg2_m3417f09c1732e09b, arg1_m3417f09c1732e09b, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
               arg0_m3417f09c1732e09b.levelEvent(arg2_m3417f09c1732e09b, 3004, arg1_m3417f09c1732e09b, 0);
               return local7_5_m3417f09c1732e09b;
            } else {
               return Optional.empty();
            }
         }
      }
   }
}
