package net.minecraft.world.item;

import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapItem extends Item {
   public static final int IMAGE_WIDTH = 128;
   public static final int IMAGE_HEIGHT = 128;

   private BlockState getCorrectStateForFluidBlock(Level arg0_m2be12b10036b8389, BlockState arg1_m2be12b10036b8389, BlockPos arg2_m2be12b10036b8389) {
      FluidState local4_1_m2be12b10036b8389 = arg1_m2be12b10036b8389.getFluidState();
      return !local4_1_m2be12b10036b8389.isEmpty() && !arg1_m2be12b10036b8389.isFaceSturdy(arg0_m2be12b10036b8389, arg2_m2be12b10036b8389, Direction.UP)
         ? local4_1_m2be12b10036b8389.createLegacyBlock()
         : arg1_m2be12b10036b8389;
   }

   private static MapId createNewSavedData(
      Level arg0_me05bed1862f14fd5,
      int arg1_me05bed1862f14fd5,
      int arg2_me05bed1862f14fd5,
      int arg3_me05bed1862f14fd5,
      boolean arg4_me05bed1862f14fd5,
      boolean arg5_me05bed1862f14fd5,
      ResourceKey<Level> arg6_me05bed1862f14fd5
   ) {
      MapItemSavedData local7_1_me05bed1862f14fd5 = MapItemSavedData.createFresh(
         arg1_me05bed1862f14fd5, arg2_me05bed1862f14fd5, (byte)arg3_me05bed1862f14fd5, arg4_me05bed1862f14fd5, arg5_me05bed1862f14fd5, arg6_me05bed1862f14fd5
      );
      MapId local8_2_me05bed1862f14fd5 = arg0_me05bed1862f14fd5.getFreeMapId();
      arg0_me05bed1862f14fd5.setMapData(local8_2_me05bed1862f14fd5, local7_1_me05bed1862f14fd5);
      return local8_2_me05bed1862f14fd5;
   }

   public MapItem(Item.Properties arg0_mc43b1ddde8f547aa) {
      super(arg0_mc43b1ddde8f547aa);
   }

   @Override
   public void inventoryTick(
      ItemStack arg0_m1d2ef56e03725d4b, Level arg1_m1d2ef56e03725d4b, Entity arg2_m1d2ef56e03725d4b, int arg3_m1d2ef56e03725d4b, boolean arg4_m1d2ef56e03725d4b
   ) {
      if (!arg1_m1d2ef56e03725d4b.isClientSide) {
         MapItemSavedData local6_1_m1d2ef56e03725d4b = getSavedData(arg0_m1d2ef56e03725d4b, arg1_m1d2ef56e03725d4b);
         if (local6_1_m1d2ef56e03725d4b != null) {
            if (arg2_m1d2ef56e03725d4b instanceof Player local7_2_m1d2ef56e03725d4b) {
               local6_1_m1d2ef56e03725d4b.tickCarriedBy(local7_2_m1d2ef56e03725d4b, arg0_m1d2ef56e03725d4b);
            }

            if (!local6_1_m1d2ef56e03725d4b.locked
               && (
                  arg4_m1d2ef56e03725d4b
                     || arg2_m1d2ef56e03725d4b instanceof Player && ((Player)arg2_m1d2ef56e03725d4b).getOffhandItem() == arg0_m1d2ef56e03725d4b
               )) {
               this.update(arg1_m1d2ef56e03725d4b, arg2_m1d2ef56e03725d4b, local6_1_m1d2ef56e03725d4b);
            }
         }
      }
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_mda274dffe647cf38, Item.TooltipContext arg1_mda274dffe647cf38, List<Component> arg2_mda274dffe647cf38, TooltipFlag arg3_mda274dffe647cf38
   ) {
      MapId local5_1_mda274dffe647cf38 = arg0_mda274dffe647cf38.get(DataComponents.MAP_ID);
      MapItemSavedData local6_4_mda274dffe647cf38 = local5_1_mda274dffe647cf38 != null ? arg1_mda274dffe647cf38.mapData(local5_1_mda274dffe647cf38) : null;
      MapPostProcessing local7_5_mda274dffe647cf38 = arg0_mda274dffe647cf38.get(DataComponents.MAP_POST_PROCESSING);
      if (local6_4_mda274dffe647cf38 != null && (local6_4_mda274dffe647cf38.locked || local7_5_mda274dffe647cf38 == MapPostProcessing.LOCK)) {
         arg2_mda274dffe647cf38.add(Component.translatable("filled_map.locked", local5_1_mda274dffe647cf38.id()).withStyle(ChatFormatting.GRAY));
      }

      if (arg3_mda274dffe647cf38.isAdvanced()) {
         if (local6_4_mda274dffe647cf38 != null) {
            if (local7_5_mda274dffe647cf38 == null) {
               arg2_mda274dffe647cf38.add(getTooltipForId(local5_1_mda274dffe647cf38));
            }

            int local8_11_mda274dffe647cf38 = local7_5_mda274dffe647cf38 == MapPostProcessing.SCALE ? 1 : 0;
            int local9_12_mda274dffe647cf38 = Math.min(local6_4_mda274dffe647cf38.scale + local8_11_mda274dffe647cf38, 4);
            arg2_mda274dffe647cf38.add(Component.translatable("filled_map.scale", 1 << local9_12_mda274dffe647cf38).withStyle(ChatFormatting.GRAY));
            arg2_mda274dffe647cf38.add(Component.translatable("filled_map.level", local9_12_mda274dffe647cf38, 4).withStyle(ChatFormatting.GRAY));
         } else {
            arg2_mda274dffe647cf38.add(Component.translatable("filled_map.unknown").withStyle(ChatFormatting.GRAY));
         }
      }
   }

   public static void lockMap(Level arg0_md424f378f275a830, ItemStack arg1_md424f378f275a830) {
      MapItemSavedData local2_1_md424f378f275a830 = getSavedData(arg1_md424f378f275a830, arg0_md424f378f275a830);
      if (local2_1_md424f378f275a830 != null) {
         MapId local3_2_md424f378f275a830 = arg0_md424f378f275a830.getFreeMapId();
         MapItemSavedData local4_3_md424f378f275a830 = local2_1_md424f378f275a830.locked();
         arg0_md424f378f275a830.setMapData(local3_2_md424f378f275a830, local4_3_md424f378f275a830);
         arg1_md424f378f275a830.set(DataComponents.MAP_ID, local3_2_md424f378f275a830);
      }
   }

   public static void renderBiomePreviewMap(ServerLevel arg0_mbc3e006f3e73ff22, ItemStack arg1_mbc3e006f3e73ff22) {
      MapItemSavedData local2_1_mbc3e006f3e73ff22 = getSavedData(arg1_mbc3e006f3e73ff22, arg0_mbc3e006f3e73ff22);
      if (local2_1_mbc3e006f3e73ff22 != null && arg0_mbc3e006f3e73ff22.dimension() == local2_1_mbc3e006f3e73ff22.dimension) {
         int local3_2_mbc3e006f3e73ff22 = 1 << local2_1_mbc3e006f3e73ff22.scale;
         int local4_3_mbc3e006f3e73ff22 = local2_1_mbc3e006f3e73ff22.centerX;
         int local5_4_mbc3e006f3e73ff22 = local2_1_mbc3e006f3e73ff22.centerZ;
         boolean[] local6_5_mbc3e006f3e73ff22 = new boolean[16384];
         int local7_6_mbc3e006f3e73ff22 = local4_3_mbc3e006f3e73ff22 / local3_2_mbc3e006f3e73ff22 - 64;
         int local8_7_mbc3e006f3e73ff22 = local5_4_mbc3e006f3e73ff22 / local3_2_mbc3e006f3e73ff22 - 64;
         BlockPos.MutableBlockPos local9_8_mbc3e006f3e73ff22 = new BlockPos.MutableBlockPos();

         for (int local10_9_mbc3e006f3e73ff22 = 0; local10_9_mbc3e006f3e73ff22 < 128; local10_9_mbc3e006f3e73ff22++) {
            for (int local11_10_mbc3e006f3e73ff22 = 0; local11_10_mbc3e006f3e73ff22 < 128; local11_10_mbc3e006f3e73ff22++) {
               Holder<Biome> local12_11_mbc3e006f3e73ff22 = arg0_mbc3e006f3e73ff22.getBiome(
                  local9_8_mbc3e006f3e73ff22.set(
                     (local7_6_mbc3e006f3e73ff22 + local11_10_mbc3e006f3e73ff22) * local3_2_mbc3e006f3e73ff22,
                     0,
                     (local8_7_mbc3e006f3e73ff22 + local10_9_mbc3e006f3e73ff22) * local3_2_mbc3e006f3e73ff22
                  )
               );
               local6_5_mbc3e006f3e73ff22[local10_9_mbc3e006f3e73ff22 * 128 + local11_10_mbc3e006f3e73ff22] = local12_11_mbc3e006f3e73ff22.is(
                  BiomeTags.WATER_ON_MAP_OUTLINES
               );
            }
         }

         for (int local10_15_mbc3e006f3e73ff22 = 1; local10_15_mbc3e006f3e73ff22 < 127; local10_15_mbc3e006f3e73ff22++) {
            for (int local11_16_mbc3e006f3e73ff22 = 1; local11_16_mbc3e006f3e73ff22 < 127; local11_16_mbc3e006f3e73ff22++) {
               int local12_17_mbc3e006f3e73ff22 = 0;

               for (int local13_18_mbc3e006f3e73ff22 = -1; local13_18_mbc3e006f3e73ff22 < 2; local13_18_mbc3e006f3e73ff22++) {
                  for (int local14_19_mbc3e006f3e73ff22 = -1; local14_19_mbc3e006f3e73ff22 < 2; local14_19_mbc3e006f3e73ff22++) {
                     if ((local13_18_mbc3e006f3e73ff22 != 0 || local14_19_mbc3e006f3e73ff22 != 0)
                        && isBiomeWatery(
                           local6_5_mbc3e006f3e73ff22,
                           local10_15_mbc3e006f3e73ff22 + local13_18_mbc3e006f3e73ff22,
                           local11_16_mbc3e006f3e73ff22 + local14_19_mbc3e006f3e73ff22
                        )) {
                        local12_17_mbc3e006f3e73ff22++;
                     }
                  }
               }

               MapColor.Brightness local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.LOWEST;
               MapColor local14_25_mbc3e006f3e73ff22 = MapColor.NONE;
               if (isBiomeWatery(local6_5_mbc3e006f3e73ff22, local10_15_mbc3e006f3e73ff22, local11_16_mbc3e006f3e73ff22)) {
                  local14_25_mbc3e006f3e73ff22 = MapColor.COLOR_ORANGE;
                  if (local12_17_mbc3e006f3e73ff22 > 7 && local11_16_mbc3e006f3e73ff22 % 2 == 0) {
                     switch ((local10_15_mbc3e006f3e73ff22 + (int)(Mth.sin(local11_16_mbc3e006f3e73ff22 + 0.0F) * 7.0F)) / 8 % 5) {
                        case 0:
                        case 4:
                           local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.LOW;
                           break;
                        case 1:
                        case 3:
                           local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.NORMAL;
                           break;
                        case 2:
                           local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.HIGH;
                     }
                  } else if (local12_17_mbc3e006f3e73ff22 > 7) {
                     local14_25_mbc3e006f3e73ff22 = MapColor.NONE;
                  } else if (local12_17_mbc3e006f3e73ff22 > 5) {
                     local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.NORMAL;
                  } else if (local12_17_mbc3e006f3e73ff22 > 3) {
                     local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.LOW;
                  } else if (local12_17_mbc3e006f3e73ff22 > 1) {
                     local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.LOW;
                  }
               } else if (local12_17_mbc3e006f3e73ff22 > 0) {
                  local14_25_mbc3e006f3e73ff22 = MapColor.COLOR_BROWN;
                  if (local12_17_mbc3e006f3e73ff22 > 3) {
                     local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.NORMAL;
                  } else {
                     local13_24_mbc3e006f3e73ff22 = MapColor.Brightness.LOWEST;
                  }
               }

               if (local14_25_mbc3e006f3e73ff22 != MapColor.NONE) {
                  local2_1_mbc3e006f3e73ff22.setColor(
                     local10_15_mbc3e006f3e73ff22, local11_16_mbc3e006f3e73ff22, local14_25_mbc3e006f3e73ff22.getPackedId(local13_24_mbc3e006f3e73ff22)
                  );
               }
            }
         }
      }
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_mda028e997ead06ff) {
      BlockState local2_1_mda028e997ead06ff = arg0_mda028e997ead06ff.getLevel().getBlockState(arg0_mda028e997ead06ff.getClickedPos());
      if (local2_1_mda028e997ead06ff.is(BlockTags.BANNERS)) {
         if (!arg0_mda028e997ead06ff.getLevel().isClientSide) {
            MapItemSavedData local3_2_mda028e997ead06ff = getSavedData(arg0_mda028e997ead06ff.getItemInHand(), arg0_mda028e997ead06ff.getLevel());
            if (local3_2_mda028e997ead06ff != null
               && !local3_2_mda028e997ead06ff.toggleBanner(arg0_mda028e997ead06ff.getLevel(), arg0_mda028e997ead06ff.getClickedPos())) {
               return InteractionResult.FAIL;
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.useOn(arg0_mda028e997ead06ff);
      }
   }

   private static boolean isBiomeWatery(boolean[] arg0_m3e9622ef6913de71, int arg1_m3e9622ef6913de71, int arg2_m3e9622ef6913de71) {
      return arg0_m3e9622ef6913de71[arg2_m3e9622ef6913de71 * 128 + arg1_m3e9622ef6913de71];
   }

   @Nullable
   public static MapItemSavedData getSavedData(@Nullable MapId arg0_m126a545672b40fa2, Level arg1_m126a545672b40fa2) {
      return arg0_m126a545672b40fa2 == null ? null : arg1_m126a545672b40fa2.getMapData(arg0_m126a545672b40fa2);
   }

   @Override
   public void onCraftedPostProcess(ItemStack arg0_m44ac7c35f4ea0f96, Level arg1_m44ac7c35f4ea0f96) {
      MapPostProcessing local3_1_m44ac7c35f4ea0f96 = arg0_m44ac7c35f4ea0f96.remove(DataComponents.MAP_POST_PROCESSING);
      if (local3_1_m44ac7c35f4ea0f96 != null) {
         switch (local3_1_m44ac7c35f4ea0f96) {
            case LOCK:
               lockMap(arg1_m44ac7c35f4ea0f96, arg0_m44ac7c35f4ea0f96);
               break;
            case SCALE:
               scaleMap(arg0_m44ac7c35f4ea0f96, arg1_m44ac7c35f4ea0f96);
         }
      }
   }

   private static void scaleMap(ItemStack arg0_m9d69b9c27be311e5, Level arg1_m9d69b9c27be311e5) {
      MapItemSavedData local2_1_m9d69b9c27be311e5 = getSavedData(arg0_m9d69b9c27be311e5, arg1_m9d69b9c27be311e5);
      if (local2_1_m9d69b9c27be311e5 != null) {
         MapId local3_2_m9d69b9c27be311e5 = arg1_m9d69b9c27be311e5.getFreeMapId();
         arg1_m9d69b9c27be311e5.setMapData(local3_2_m9d69b9c27be311e5, local2_1_m9d69b9c27be311e5.scaled());
         arg0_m9d69b9c27be311e5.set(DataComponents.MAP_ID, local3_2_m9d69b9c27be311e5);
      }
   }

   public static Component getTooltipForId(MapId arg0_m5e7c5ecf1793fb22) {
      return Component.translatable("filled_map.id", arg0_m5e7c5ecf1793fb22.id()).withStyle(ChatFormatting.GRAY);
   }

   @Nullable
   public static MapItemSavedData getSavedData(ItemStack arg0_maffede451219d570, Level arg1_maffede451219d570) {
      MapId local2_1_maffede451219d570 = arg0_maffede451219d570.get(DataComponents.MAP_ID);
      return getSavedData(local2_1_maffede451219d570, arg1_maffede451219d570);
   }

   public static ItemStack create(
      Level arg0_mb09d8d6f0dc7e19b,
      int arg1_mb09d8d6f0dc7e19b,
      int arg2_mb09d8d6f0dc7e19b,
      byte arg3_mb09d8d6f0dc7e19b,
      boolean arg4_mb09d8d6f0dc7e19b,
      boolean arg5_mb09d8d6f0dc7e19b
   ) {
      ItemStack local6_1_mb09d8d6f0dc7e19b = new ItemStack(Items.FILLED_MAP);
      MapId local7_2_mb09d8d6f0dc7e19b = createNewSavedData(
         arg0_mb09d8d6f0dc7e19b,
         arg1_mb09d8d6f0dc7e19b,
         arg2_mb09d8d6f0dc7e19b,
         arg3_mb09d8d6f0dc7e19b,
         arg4_mb09d8d6f0dc7e19b,
         arg5_mb09d8d6f0dc7e19b,
         arg0_mb09d8d6f0dc7e19b.dimension()
      );
      local6_1_mb09d8d6f0dc7e19b.set(DataComponents.MAP_ID, local7_2_mb09d8d6f0dc7e19b);
      return local6_1_mb09d8d6f0dc7e19b;
   }

   public void update(Level arg0_m6035a0e4d27d35d1, Entity arg1_m6035a0e4d27d35d1, MapItemSavedData arg2_m6035a0e4d27d35d1) {
      if (arg0_m6035a0e4d27d35d1.dimension() == arg2_m6035a0e4d27d35d1.dimension && arg1_m6035a0e4d27d35d1 instanceof Player) {
         int local4_1_m6035a0e4d27d35d1 = 1 << arg2_m6035a0e4d27d35d1.scale;
         int local5_2_m6035a0e4d27d35d1 = arg2_m6035a0e4d27d35d1.centerX;
         int local6_3_m6035a0e4d27d35d1 = arg2_m6035a0e4d27d35d1.centerZ;
         int local7_4_m6035a0e4d27d35d1 = Mth.floor(arg1_m6035a0e4d27d35d1.getX() - local5_2_m6035a0e4d27d35d1) / local4_1_m6035a0e4d27d35d1 + 64;
         int local8_5_m6035a0e4d27d35d1 = Mth.floor(arg1_m6035a0e4d27d35d1.getZ() - local6_3_m6035a0e4d27d35d1) / local4_1_m6035a0e4d27d35d1 + 64;
         int local9_6_m6035a0e4d27d35d1 = 128 / local4_1_m6035a0e4d27d35d1;
         if (arg0_m6035a0e4d27d35d1.dimensionType().hasCeiling()) {
            local9_6_m6035a0e4d27d35d1 /= 2;
         }

         MapItemSavedData.HoldingPlayer local10_8_m6035a0e4d27d35d1 = arg2_m6035a0e4d27d35d1.getHoldingPlayer((Player)arg1_m6035a0e4d27d35d1);
         local10_8_m6035a0e4d27d35d1.step++;
         BlockPos.MutableBlockPos local11_9_m6035a0e4d27d35d1 = new BlockPos.MutableBlockPos();
         BlockPos.MutableBlockPos local12_10_m6035a0e4d27d35d1 = new BlockPos.MutableBlockPos();
         boolean local13_11_m6035a0e4d27d35d1 = false;

         for (int local14_12_m6035a0e4d27d35d1 = local7_4_m6035a0e4d27d35d1 - local9_6_m6035a0e4d27d35d1 + 1;
            local14_12_m6035a0e4d27d35d1 < local7_4_m6035a0e4d27d35d1 + local9_6_m6035a0e4d27d35d1;
            local14_12_m6035a0e4d27d35d1++
         ) {
            if ((local14_12_m6035a0e4d27d35d1 & 15) == (local10_8_m6035a0e4d27d35d1.step & 15) || local13_11_m6035a0e4d27d35d1) {
               local13_11_m6035a0e4d27d35d1 = false;
               double local15_14_m6035a0e4d27d35d1 = 0.0;

               for (int local17_15_m6035a0e4d27d35d1 = local8_5_m6035a0e4d27d35d1 - local9_6_m6035a0e4d27d35d1 - 1;
                  local17_15_m6035a0e4d27d35d1 < local8_5_m6035a0e4d27d35d1 + local9_6_m6035a0e4d27d35d1;
                  local17_15_m6035a0e4d27d35d1++
               ) {
                  if (local14_12_m6035a0e4d27d35d1 >= 0
                     && local17_15_m6035a0e4d27d35d1 >= -1
                     && local14_12_m6035a0e4d27d35d1 < 128
                     && local17_15_m6035a0e4d27d35d1 < 128) {
                     int local18_16_m6035a0e4d27d35d1 = Mth.square(local14_12_m6035a0e4d27d35d1 - local7_4_m6035a0e4d27d35d1)
                        + Mth.square(local17_15_m6035a0e4d27d35d1 - local8_5_m6035a0e4d27d35d1);
                     boolean local19_19_m6035a0e4d27d35d1 = local18_16_m6035a0e4d27d35d1 > (local9_6_m6035a0e4d27d35d1 - 2) * (local9_6_m6035a0e4d27d35d1 - 2);
                     int local20_20_m6035a0e4d27d35d1 = (local5_2_m6035a0e4d27d35d1 / local4_1_m6035a0e4d27d35d1 + local14_12_m6035a0e4d27d35d1 - 64)
                        * local4_1_m6035a0e4d27d35d1;
                     int local21_21_m6035a0e4d27d35d1 = (local6_3_m6035a0e4d27d35d1 / local4_1_m6035a0e4d27d35d1 + local17_15_m6035a0e4d27d35d1 - 64)
                        * local4_1_m6035a0e4d27d35d1;
                     Multiset<MapColor> local22_22_m6035a0e4d27d35d1 = LinkedHashMultiset.create();
                     LevelChunk local23_23_m6035a0e4d27d35d1 = arg0_m6035a0e4d27d35d1.getChunk(
                        SectionPos.blockToSectionCoord(local20_20_m6035a0e4d27d35d1), SectionPos.blockToSectionCoord(local21_21_m6035a0e4d27d35d1)
                     );
                     if (!local23_23_m6035a0e4d27d35d1.isEmpty()) {
                        int local24_24_m6035a0e4d27d35d1 = 0;
                        double local25_25_m6035a0e4d27d35d1 = 0.0;
                        if (arg0_m6035a0e4d27d35d1.dimensionType().hasCeiling()) {
                           int local27_26_m6035a0e4d27d35d1 = local20_20_m6035a0e4d27d35d1 + local21_21_m6035a0e4d27d35d1 * 231871;
                           local27_26_m6035a0e4d27d35d1 = local27_26_m6035a0e4d27d35d1 * local27_26_m6035a0e4d27d35d1 * 31287121
                              + local27_26_m6035a0e4d27d35d1 * 11;
                           if ((local27_26_m6035a0e4d27d35d1 >> 20 & 1) == 0) {
                              local22_22_m6035a0e4d27d35d1.add(Blocks.DIRT.defaultBlockState().getMapColor(arg0_m6035a0e4d27d35d1, BlockPos.ZERO), 10);
                           } else {
                              local22_22_m6035a0e4d27d35d1.add(Blocks.STONE.defaultBlockState().getMapColor(arg0_m6035a0e4d27d35d1, BlockPos.ZERO), 100);
                           }

                           local25_25_m6035a0e4d27d35d1 = 100.0;
                        } else {
                           for (int local27_31_m6035a0e4d27d35d1 = 0; local27_31_m6035a0e4d27d35d1 < local4_1_m6035a0e4d27d35d1; local27_31_m6035a0e4d27d35d1++) {
                              for (int local28_32_m6035a0e4d27d35d1 = 0;
                                 local28_32_m6035a0e4d27d35d1 < local4_1_m6035a0e4d27d35d1;
                                 local28_32_m6035a0e4d27d35d1++
                              ) {
                                 local11_9_m6035a0e4d27d35d1.set(
                                    local20_20_m6035a0e4d27d35d1 + local27_31_m6035a0e4d27d35d1, 0, local21_21_m6035a0e4d27d35d1 + local28_32_m6035a0e4d27d35d1
                                 );
                                 int local29_33_m6035a0e4d27d35d1 = local23_23_m6035a0e4d27d35d1.getHeight(
                                       Heightmap.Types.WORLD_SURFACE, local11_9_m6035a0e4d27d35d1.getX(), local11_9_m6035a0e4d27d35d1.getZ()
                                    )
                                    + 1;
                                 BlockState local30_34_m6035a0e4d27d35d1;
                                 if (local29_33_m6035a0e4d27d35d1 <= arg0_m6035a0e4d27d35d1.getMinY()) {
                                    local30_34_m6035a0e4d27d35d1 = Blocks.BEDROCK.defaultBlockState();
                                 } else {
                                    do {
                                       local11_9_m6035a0e4d27d35d1.setY(--local29_33_m6035a0e4d27d35d1);
                                       local30_34_m6035a0e4d27d35d1 = local23_23_m6035a0e4d27d35d1.getBlockState(local11_9_m6035a0e4d27d35d1);
                                    } while (
                                       local30_34_m6035a0e4d27d35d1.getMapColor(arg0_m6035a0e4d27d35d1, local11_9_m6035a0e4d27d35d1) == MapColor.NONE
                                          && local29_33_m6035a0e4d27d35d1 > arg0_m6035a0e4d27d35d1.getMinY()
                                    );

                                    if (local29_33_m6035a0e4d27d35d1 > arg0_m6035a0e4d27d35d1.getMinY()
                                       && !local30_34_m6035a0e4d27d35d1.getFluidState().isEmpty()) {
                                       int local31_38_m6035a0e4d27d35d1 = local29_33_m6035a0e4d27d35d1 - 1;
                                       local12_10_m6035a0e4d27d35d1.set(local11_9_m6035a0e4d27d35d1);

                                       BlockState local32_40_m6035a0e4d27d35d1;
                                       do {
                                          local12_10_m6035a0e4d27d35d1.setY(local31_38_m6035a0e4d27d35d1--);
                                          local32_40_m6035a0e4d27d35d1 = local23_23_m6035a0e4d27d35d1.getBlockState(local12_10_m6035a0e4d27d35d1);
                                          local24_24_m6035a0e4d27d35d1++;
                                       } while (
                                          local31_38_m6035a0e4d27d35d1 > arg0_m6035a0e4d27d35d1.getMinY()
                                             && !local32_40_m6035a0e4d27d35d1.getFluidState().isEmpty()
                                       );

                                       local30_34_m6035a0e4d27d35d1 = this.getCorrectStateForFluidBlock(
                                          arg0_m6035a0e4d27d35d1, local30_34_m6035a0e4d27d35d1, local11_9_m6035a0e4d27d35d1
                                       );
                                    }
                                 }

                                 arg2_m6035a0e4d27d35d1.checkBanners(
                                    arg0_m6035a0e4d27d35d1, local11_9_m6035a0e4d27d35d1.getX(), local11_9_m6035a0e4d27d35d1.getZ()
                                 );
                                 local25_25_m6035a0e4d27d35d1 += (double)local29_33_m6035a0e4d27d35d1
                                    / (local4_1_m6035a0e4d27d35d1 * local4_1_m6035a0e4d27d35d1);
                                 local22_22_m6035a0e4d27d35d1.add(local30_34_m6035a0e4d27d35d1.getMapColor(arg0_m6035a0e4d27d35d1, local11_9_m6035a0e4d27d35d1));
                              }
                           }
                        }

                        local24_24_m6035a0e4d27d35d1 /= local4_1_m6035a0e4d27d35d1 * local4_1_m6035a0e4d27d35d1;
                        MapColor local27_46_m6035a0e4d27d35d1 = Iterables.getFirst(Multisets.copyHighestCountFirst(local22_22_m6035a0e4d27d35d1), MapColor.NONE);
                        MapColor.Brightness local28_48_m6035a0e4d27d35d1;
                        if (local27_46_m6035a0e4d27d35d1 == MapColor.WATER) {
                           double local29_47_m6035a0e4d27d35d1 = local24_24_m6035a0e4d27d35d1 * 0.1
                              + (local14_12_m6035a0e4d27d35d1 + local17_15_m6035a0e4d27d35d1 & 1) * 0.2;
                           if (local29_47_m6035a0e4d27d35d1 < 0.5) {
                              local28_48_m6035a0e4d27d35d1 = MapColor.Brightness.HIGH;
                           } else if (local29_47_m6035a0e4d27d35d1 > 0.9) {
                              local28_48_m6035a0e4d27d35d1 = MapColor.Brightness.LOW;
                           } else {
                              local28_48_m6035a0e4d27d35d1 = MapColor.Brightness.NORMAL;
                           }
                        } else {
                           double local29_54_m6035a0e4d27d35d1 = (local25_25_m6035a0e4d27d35d1 - local15_14_m6035a0e4d27d35d1)
                                 * 4.0
                                 / (local4_1_m6035a0e4d27d35d1 + 4)
                              + ((local14_12_m6035a0e4d27d35d1 + local17_15_m6035a0e4d27d35d1 & 1) - 0.5) * 0.4;
                           if (local29_54_m6035a0e4d27d35d1 > 0.6) {
                              local28_48_m6035a0e4d27d35d1 = MapColor.Brightness.HIGH;
                           } else if (local29_54_m6035a0e4d27d35d1 < -0.6) {
                              local28_48_m6035a0e4d27d35d1 = MapColor.Brightness.LOW;
                           } else {
                              local28_48_m6035a0e4d27d35d1 = MapColor.Brightness.NORMAL;
                           }
                        }

                        local15_14_m6035a0e4d27d35d1 = local25_25_m6035a0e4d27d35d1;
                        if (local17_15_m6035a0e4d27d35d1 >= 0
                           && local18_16_m6035a0e4d27d35d1 < local9_6_m6035a0e4d27d35d1 * local9_6_m6035a0e4d27d35d1
                           && (!local19_19_m6035a0e4d27d35d1 || (local14_12_m6035a0e4d27d35d1 + local17_15_m6035a0e4d27d35d1 & 1) != 0)) {
                           local13_11_m6035a0e4d27d35d1 |= arg2_m6035a0e4d27d35d1.updateColor(
                              local14_12_m6035a0e4d27d35d1,
                              local17_15_m6035a0e4d27d35d1,
                              local27_46_m6035a0e4d27d35d1.getPackedId(local28_48_m6035a0e4d27d35d1)
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
