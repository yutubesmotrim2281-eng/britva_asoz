package net.minecraft.world.entity.npc;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.item.enchantment.providers.TradeRebalanceEnchantmentProviders;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.apache.commons.lang3.tuple.Pair;

public class VillagerTrades {
   private static final int DEFAULT_SUPPLY = 12;
   private static final int COMMON_ITEMS_SUPPLY = 16;
   private static final int UNCOMMON_ITEMS_SUPPLY = 3;
   private static final int XP_LEVEL_1_SELL = 1;
   private static final int XP_LEVEL_1_BUY = 2;
   private static final int XP_LEVEL_2_SELL = 5;
   private static final int XP_LEVEL_2_BUY = 10;
   private static final int XP_LEVEL_3_SELL = 10;
   private static final int XP_LEVEL_3_BUY = 20;
   private static final int XP_LEVEL_4_SELL = 15;
   private static final int XP_LEVEL_4_BUY = 30;
   private static final int XP_LEVEL_5_TRADE = 30;
   private static final float LOW_TIER_PRICE_MULTIPLIER = 0.05F;
   private static final float HIGH_TIER_PRICE_MULTIPLIER = 0.2F;
   public static final Map<VillagerProfession, Int2ObjectMap<VillagerTrades.ItemListing[]>> TRADES = Util.make(
      Maps.newHashMap(),
      arg0_m691f710851c79e2e -> {
         arg0_m691f710851c79e2e.put(
            VillagerProfession.FARMER,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.WHEAT, 20, 16, 2),
                     new VillagerTrades.EmeraldForItems(Items.POTATO, 26, 16, 2),
                     new VillagerTrades.EmeraldForItems(Items.CARROT, 22, 16, 2),
                     new VillagerTrades.EmeraldForItems(Items.BEETROOT, 15, 16, 2),
                     new VillagerTrades.ItemsForEmeralds(Items.BREAD, 1, 6, 16, 1)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Blocks.PUMPKIN, 6, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Items.PUMPKIN_PIE, 1, 4, 5),
                     new VillagerTrades.ItemsForEmeralds(Items.APPLE, 1, 4, 16, 5)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.ItemsForEmeralds(Items.COOKIE, 3, 18, 10), new VillagerTrades.EmeraldForItems(Blocks.MELON, 4, 12, 20)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.ItemsForEmeralds(Blocks.CAKE, 1, 1, 12, 15),
                     new VillagerTrades.SuspiciousStewForEmerald(MobEffects.NIGHT_VISION, 100, 15),
                     new VillagerTrades.SuspiciousStewForEmerald(MobEffects.JUMP, 160, 15),
                     new VillagerTrades.SuspiciousStewForEmerald(MobEffects.WEAKNESS, 140, 15),
                     new VillagerTrades.SuspiciousStewForEmerald(MobEffects.BLINDNESS, 120, 15),
                     new VillagerTrades.SuspiciousStewForEmerald(MobEffects.POISON, 280, 15),
                     new VillagerTrades.SuspiciousStewForEmerald(MobEffects.SATURATION, 7, 15)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.ItemsForEmeralds(Items.GOLDEN_CARROT, 3, 3, 30),
                     new VillagerTrades.ItemsForEmeralds(Items.GLISTERING_MELON_SLICE, 4, 3, 30)
                  }
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.FISHERMAN,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.STRING, 20, 16, 2),
                     new VillagerTrades.EmeraldForItems(Items.COAL, 10, 16, 2),
                     new VillagerTrades.ItemsAndEmeraldsToItems(Items.COD, 6, 1, Items.COOKED_COD, 6, 16, 1, 0.05F),
                     new VillagerTrades.ItemsForEmeralds(Items.COD_BUCKET, 3, 1, 16, 1)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.COD, 15, 16, 10),
                     new VillagerTrades.ItemsAndEmeraldsToItems(Items.SALMON, 6, 1, Items.COOKED_SALMON, 6, 16, 5, 0.05F),
                     new VillagerTrades.ItemsForEmeralds(Items.CAMPFIRE, 2, 1, 5)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.SALMON, 13, 16, 20),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.FISHING_ROD, 3, 3, 10, 0.2F)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{new VillagerTrades.EmeraldForItems(Items.TROPICAL_FISH, 6, 12, 30)},
                  5,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.PUFFERFISH, 4, 12, 30),
                     new VillagerTrades.EmeraldsForVillagerTypeItem(
                        1,
                        12,
                        30,
                        ImmutableMap.<VillagerType, Item>builder()
                           .put(VillagerType.PLAINS, Items.OAK_BOAT)
                           .put(VillagerType.TAIGA, Items.SPRUCE_BOAT)
                           .put(VillagerType.SNOW, Items.SPRUCE_BOAT)
                           .put(VillagerType.DESERT, Items.JUNGLE_BOAT)
                           .put(VillagerType.JUNGLE, Items.JUNGLE_BOAT)
                           .put(VillagerType.SAVANNA, Items.ACACIA_BOAT)
                           .put(VillagerType.SWAMP, Items.DARK_OAK_BOAT)
                           .build()
                     )
                  }
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.SHEPHERD,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Blocks.WHITE_WOOL, 18, 16, 2),
                     new VillagerTrades.EmeraldForItems(Blocks.BROWN_WOOL, 18, 16, 2),
                     new VillagerTrades.EmeraldForItems(Blocks.BLACK_WOOL, 18, 16, 2),
                     new VillagerTrades.EmeraldForItems(Blocks.GRAY_WOOL, 18, 16, 2),
                     new VillagerTrades.ItemsForEmeralds(Items.SHEARS, 2, 1, 1)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.WHITE_DYE, 12, 16, 10),
                     new VillagerTrades.EmeraldForItems(Items.GRAY_DYE, 12, 16, 10),
                     new VillagerTrades.EmeraldForItems(Items.BLACK_DYE, 12, 16, 10),
                     new VillagerTrades.EmeraldForItems(Items.LIGHT_BLUE_DYE, 12, 16, 10),
                     new VillagerTrades.EmeraldForItems(Items.LIME_DYE, 12, 16, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.WHITE_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.ORANGE_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.MAGENTA_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_BLUE_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.YELLOW_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIME_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PINK_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GRAY_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_GRAY_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.CYAN_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PURPLE_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLUE_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BROWN_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GREEN_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.RED_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLACK_WOOL, 1, 1, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.WHITE_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.ORANGE_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.MAGENTA_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_BLUE_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.YELLOW_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIME_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PINK_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GRAY_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_GRAY_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.CYAN_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PURPLE_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLUE_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BROWN_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GREEN_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.RED_CARPET, 1, 4, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLACK_CARPET, 1, 4, 16, 5)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.YELLOW_DYE, 12, 16, 20),
                     new VillagerTrades.EmeraldForItems(Items.LIGHT_GRAY_DYE, 12, 16, 20),
                     new VillagerTrades.EmeraldForItems(Items.ORANGE_DYE, 12, 16, 20),
                     new VillagerTrades.EmeraldForItems(Items.RED_DYE, 12, 16, 20),
                     new VillagerTrades.EmeraldForItems(Items.PINK_DYE, 12, 16, 20),
                     new VillagerTrades.ItemsForEmeralds(Blocks.WHITE_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.YELLOW_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.RED_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLACK_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLUE_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BROWN_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.CYAN_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GRAY_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GREEN_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_BLUE_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_GRAY_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIME_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.MAGENTA_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.ORANGE_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PINK_BED, 3, 1, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PURPLE_BED, 3, 1, 12, 10)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.BROWN_DYE, 12, 16, 30),
                     new VillagerTrades.EmeraldForItems(Items.PURPLE_DYE, 12, 16, 30),
                     new VillagerTrades.EmeraldForItems(Items.BLUE_DYE, 12, 16, 30),
                     new VillagerTrades.EmeraldForItems(Items.GREEN_DYE, 12, 16, 30),
                     new VillagerTrades.EmeraldForItems(Items.MAGENTA_DYE, 12, 16, 30),
                     new VillagerTrades.EmeraldForItems(Items.CYAN_DYE, 12, 16, 30),
                     new VillagerTrades.ItemsForEmeralds(Items.WHITE_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.BLUE_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.LIGHT_BLUE_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.RED_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.PINK_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.GREEN_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.LIME_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.GRAY_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.BLACK_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.PURPLE_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.MAGENTA_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.CYAN_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.BROWN_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.YELLOW_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.ORANGE_BANNER, 3, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.LIGHT_GRAY_BANNER, 3, 1, 12, 15)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{new VillagerTrades.ItemsForEmeralds(Items.PAINTING, 2, 3, 30)}
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.FLETCHER,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.STICK, 32, 16, 2),
                     new VillagerTrades.ItemsForEmeralds(Items.ARROW, 1, 16, 1),
                     new VillagerTrades.ItemsAndEmeraldsToItems(Blocks.GRAVEL, 10, 1, Items.FLINT, 10, 12, 1, 0.05F)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.FLINT, 26, 12, 10), new VillagerTrades.ItemsForEmeralds(Items.BOW, 2, 1, 5)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.STRING, 14, 16, 20), new VillagerTrades.ItemsForEmeralds(Items.CROSSBOW, 3, 1, 10)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.FEATHER, 24, 16, 30), new VillagerTrades.EnchantedItemForEmeralds(Items.BOW, 2, 3, 15)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.TRIPWIRE_HOOK, 8, 12, 30),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.CROSSBOW, 3, 3, 15),
                     new VillagerTrades.TippedArrowForItemsAndEmeralds(Items.ARROW, 5, Items.TIPPED_ARROW, 5, 2, 12, 30)
                  }
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.LIBRARIAN,
            toIntMap(
               ImmutableMap.<Integer, VillagerTrades.ItemListing[]>builder()
                  .put(
                     1,
                     new VillagerTrades.ItemListing[]{
                        new VillagerTrades.EmeraldForItems(Items.PAPER, 24, 16, 2),
                        new VillagerTrades.EnchantBookForEmeralds(1, EnchantmentTags.TRADEABLE),
                        new VillagerTrades.ItemsForEmeralds(Blocks.BOOKSHELF, 9, 1, 12, 1)
                     }
                  )
                  .put(
                     2,
                     new VillagerTrades.ItemListing[]{
                        new VillagerTrades.EmeraldForItems(Items.BOOK, 4, 12, 10),
                        new VillagerTrades.EnchantBookForEmeralds(5, EnchantmentTags.TRADEABLE),
                        new VillagerTrades.ItemsForEmeralds(Items.LANTERN, 1, 1, 5)
                     }
                  )
                  .put(
                     3,
                     new VillagerTrades.ItemListing[]{
                        new VillagerTrades.EmeraldForItems(Items.INK_SAC, 5, 12, 20),
                        new VillagerTrades.EnchantBookForEmeralds(10, EnchantmentTags.TRADEABLE),
                        new VillagerTrades.ItemsForEmeralds(Items.GLASS, 1, 4, 10)
                     }
                  )
                  .put(
                     4,
                     new VillagerTrades.ItemListing[]{
                        new VillagerTrades.EmeraldForItems(Items.WRITABLE_BOOK, 2, 12, 30),
                        new VillagerTrades.EnchantBookForEmeralds(15, EnchantmentTags.TRADEABLE),
                        new VillagerTrades.ItemsForEmeralds(Items.CLOCK, 5, 1, 15),
                        new VillagerTrades.ItemsForEmeralds(Items.COMPASS, 4, 1, 15)
                     }
                  )
                  .put(5, new VillagerTrades.ItemListing[]{new VillagerTrades.ItemsForEmeralds(Items.NAME_TAG, 20, 1, 30)})
                  .build()
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.CARTOGRAPHER,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.PAPER, 24, 16, 2), new VillagerTrades.ItemsForEmeralds(Items.MAP, 7, 1, 1)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.GLASS_PANE, 11, 16, 10),
                     new VillagerTrades.TreasureMapForEmeralds(
                        13, StructureTags.ON_OCEAN_EXPLORER_MAPS, "filled_map.monument", MapDecorationTypes.OCEAN_MONUMENT, 12, 5
                     )
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.COMPASS, 1, 12, 20),
                     new VillagerTrades.TreasureMapForEmeralds(
                        14, StructureTags.ON_WOODLAND_EXPLORER_MAPS, "filled_map.mansion", MapDecorationTypes.WOODLAND_MANSION, 12, 10
                     ),
                     new VillagerTrades.TreasureMapForEmeralds(
                        12, StructureTags.ON_TRIAL_CHAMBERS_MAPS, "filled_map.trial_chambers", MapDecorationTypes.TRIAL_CHAMBERS, 12, 10
                     )
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.ItemsForEmeralds(Items.ITEM_FRAME, 7, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.WHITE_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.BLUE_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.LIGHT_BLUE_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.RED_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.PINK_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.GREEN_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.LIME_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.GRAY_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.BLACK_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.PURPLE_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.MAGENTA_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.CYAN_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.BROWN_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.YELLOW_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.ORANGE_BANNER, 3, 1, 15),
                     new VillagerTrades.ItemsForEmeralds(Items.LIGHT_GRAY_BANNER, 3, 1, 15)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{new VillagerTrades.ItemsForEmeralds(Items.GLOBE_BANNER_PATTERN, 8, 1, 30)}
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.CLERIC,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.ROTTEN_FLESH, 32, 16, 2), new VillagerTrades.ItemsForEmeralds(Items.REDSTONE, 1, 2, 1)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.GOLD_INGOT, 3, 12, 10), new VillagerTrades.ItemsForEmeralds(Items.LAPIS_LAZULI, 1, 1, 5)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.RABBIT_FOOT, 2, 12, 20), new VillagerTrades.ItemsForEmeralds(Blocks.GLOWSTONE, 4, 1, 12, 10)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.TURTLE_SCUTE, 4, 12, 30),
                     new VillagerTrades.EmeraldForItems(Items.GLASS_BOTTLE, 9, 12, 30),
                     new VillagerTrades.ItemsForEmeralds(Items.ENDER_PEARL, 5, 1, 15)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.NETHER_WART, 22, 12, 30), new VillagerTrades.ItemsForEmeralds(Items.EXPERIENCE_BOTTLE, 3, 1, 30)
                  }
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.ARMORER,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.COAL, 15, 16, 2),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.IRON_LEGGINGS), 7, 1, 12, 1, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.IRON_BOOTS), 4, 1, 12, 1, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.IRON_HELMET), 5, 1, 12, 1, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.IRON_CHESTPLATE), 9, 1, 12, 1, 0.2F)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.IRON_INGOT, 4, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.CHAINMAIL_BOOTS), 1, 1, 12, 5, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.CHAINMAIL_LEGGINGS), 3, 1, 12, 5, 0.2F)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.LAVA_BUCKET, 1, 12, 20),
                     new VillagerTrades.EmeraldForItems(Items.DIAMOND, 1, 12, 20),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.CHAINMAIL_HELMET), 1, 1, 12, 10, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.CHAINMAIL_CHESTPLATE), 4, 1, 12, 10, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.SHIELD), 5, 1, 12, 10, 0.2F)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_LEGGINGS, 14, 3, 15, 0.2F),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_BOOTS, 8, 3, 15, 0.2F)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_HELMET, 8, 3, 30, 0.2F),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_CHESTPLATE, 16, 3, 30, 0.2F)
                  }
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.WEAPONSMITH,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.COAL, 15, 16, 2),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.IRON_AXE), 3, 1, 12, 1, 0.2F),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.IRON_SWORD, 2, 3, 1)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.IRON_INGOT, 4, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{new VillagerTrades.EmeraldForItems(Items.FLINT, 24, 12, 20)},
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.DIAMOND, 1, 12, 30),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_AXE, 12, 3, 15, 0.2F)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_SWORD, 8, 3, 30, 0.2F)}
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.TOOLSMITH,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.COAL, 15, 16, 2),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.STONE_AXE), 1, 1, 12, 1, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.STONE_SHOVEL), 1, 1, 12, 1, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.STONE_PICKAXE), 1, 1, 12, 1, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.STONE_HOE), 1, 1, 12, 1, 0.2F)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.IRON_INGOT, 4, 12, 10),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.FLINT, 30, 12, 20),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.IRON_AXE, 1, 3, 10, 0.2F),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.IRON_SHOVEL, 2, 3, 10, 0.2F),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.IRON_PICKAXE, 3, 3, 10, 0.2F),
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.DIAMOND_HOE), 4, 1, 3, 10, 0.2F)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.DIAMOND, 1, 12, 30),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_AXE, 12, 3, 15, 0.2F),
                     new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_SHOVEL, 5, 3, 15, 0.2F)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_PICKAXE, 13, 3, 30, 0.2F)}
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.BUTCHER,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.CHICKEN, 14, 16, 2),
                     new VillagerTrades.EmeraldForItems(Items.PORKCHOP, 7, 16, 2),
                     new VillagerTrades.EmeraldForItems(Items.RABBIT, 4, 16, 2),
                     new VillagerTrades.ItemsForEmeralds(Items.RABBIT_STEW, 1, 1, 1)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.COAL, 15, 16, 2),
                     new VillagerTrades.ItemsForEmeralds(Items.COOKED_PORKCHOP, 1, 5, 16, 5),
                     new VillagerTrades.ItemsForEmeralds(Items.COOKED_CHICKEN, 1, 8, 16, 5)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.MUTTON, 7, 16, 20), new VillagerTrades.EmeraldForItems(Items.BEEF, 10, 16, 20)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{new VillagerTrades.EmeraldForItems(Items.DRIED_KELP_BLOCK, 10, 12, 30)},
                  5,
                  new VillagerTrades.ItemListing[]{new VillagerTrades.EmeraldForItems(Items.SWEET_BERRIES, 10, 12, 30)}
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.LEATHERWORKER,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.LEATHER, 6, 16, 2),
                     new VillagerTrades.DyedArmorForEmeralds(Items.LEATHER_LEGGINGS, 3),
                     new VillagerTrades.DyedArmorForEmeralds(Items.LEATHER_CHESTPLATE, 7)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.FLINT, 26, 12, 10),
                     new VillagerTrades.DyedArmorForEmeralds(Items.LEATHER_HELMET, 5, 12, 5),
                     new VillagerTrades.DyedArmorForEmeralds(Items.LEATHER_BOOTS, 4, 12, 5)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.RABBIT_HIDE, 9, 12, 20), new VillagerTrades.DyedArmorForEmeralds(Items.LEATHER_CHESTPLATE, 7)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.TURTLE_SCUTE, 4, 12, 30),
                     new VillagerTrades.DyedArmorForEmeralds(Items.LEATHER_HORSE_ARMOR, 6, 12, 15)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.ItemsForEmeralds(new ItemStack(Items.SADDLE), 6, 1, 12, 30, 0.2F),
                     new VillagerTrades.DyedArmorForEmeralds(Items.LEATHER_HELMET, 5, 12, 30)
                  }
               )
            )
         );
         arg0_m691f710851c79e2e.put(
            VillagerProfession.MASON,
            toIntMap(
               ImmutableMap.of(
                  1,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.CLAY_BALL, 10, 16, 2), new VillagerTrades.ItemsForEmeralds(Items.BRICK, 1, 10, 16, 1)
                  },
                  2,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Blocks.STONE, 20, 16, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.CHISELED_STONE_BRICKS, 1, 4, 16, 5)
                  },
                  3,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Blocks.GRANITE, 16, 16, 20),
                     new VillagerTrades.EmeraldForItems(Blocks.ANDESITE, 16, 16, 20),
                     new VillagerTrades.EmeraldForItems(Blocks.DIORITE, 16, 16, 20),
                     new VillagerTrades.ItemsForEmeralds(Blocks.DRIPSTONE_BLOCK, 1, 4, 16, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.POLISHED_ANDESITE, 1, 4, 16, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.POLISHED_DIORITE, 1, 4, 16, 10),
                     new VillagerTrades.ItemsForEmeralds(Blocks.POLISHED_GRANITE, 1, 4, 16, 10)
                  },
                  4,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.EmeraldForItems(Items.QUARTZ, 12, 12, 30),
                     new VillagerTrades.ItemsForEmeralds(Blocks.ORANGE_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.WHITE_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLUE_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_BLUE_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GRAY_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_GRAY_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLACK_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.RED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PINK_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.MAGENTA_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIME_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GREEN_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.CYAN_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PURPLE_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.YELLOW_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BROWN_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.ORANGE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.WHITE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLUE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GRAY_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIGHT_GRAY_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BLACK_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.RED_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PINK_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.MAGENTA_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.LIME_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.GREEN_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.CYAN_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.PURPLE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.YELLOW_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                     new VillagerTrades.ItemsForEmeralds(Blocks.BROWN_GLAZED_TERRACOTTA, 1, 1, 12, 15)
                  },
                  5,
                  new VillagerTrades.ItemListing[]{
                     new VillagerTrades.ItemsForEmeralds(Blocks.QUARTZ_PILLAR, 1, 1, 12, 30),
                     new VillagerTrades.ItemsForEmeralds(Blocks.QUARTZ_BLOCK, 1, 1, 12, 30)
                  }
               )
            )
         );
      }
   );
   public static final Int2ObjectMap<VillagerTrades.ItemListing[]> WANDERING_TRADER_TRADES = toIntMap(
      ImmutableMap.of(
         1,
         new VillagerTrades.ItemListing[]{
            new VillagerTrades.ItemsForEmeralds(Items.SEA_PICKLE, 2, 1, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.SLIME_BALL, 4, 1, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.GLOWSTONE, 2, 1, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.NAUTILUS_SHELL, 5, 1, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.FERN, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.SUGAR_CANE, 1, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PUMPKIN, 1, 1, 4, 1),
            new VillagerTrades.ItemsForEmeralds(Items.KELP, 3, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.CACTUS, 3, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.DANDELION, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.POPPY, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BLUE_ORCHID, 1, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.ALLIUM, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.AZURE_BLUET, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.RED_TULIP, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.ORANGE_TULIP, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.WHITE_TULIP, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PINK_TULIP, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.OXEYE_DAISY, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.CORNFLOWER, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.LILY_OF_THE_VALLEY, 1, 1, 7, 1),
            new VillagerTrades.ItemsForEmeralds(Items.OPEN_EYEBLOSSOM, 1, 1, 7, 1),
            new VillagerTrades.ItemsForEmeralds(Items.WHEAT_SEEDS, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BEETROOT_SEEDS, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PUMPKIN_SEEDS, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.MELON_SEEDS, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.ACACIA_SAPLING, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BIRCH_SAPLING, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.DARK_OAK_SAPLING, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.JUNGLE_SAPLING, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.OAK_SAPLING, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.SPRUCE_SAPLING, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.CHERRY_SAPLING, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PALE_OAK_SAPLING, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.MANGROVE_PROPAGULE, 5, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.RED_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.WHITE_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BLUE_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PINK_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BLACK_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.GREEN_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.LIGHT_GRAY_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.MAGENTA_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.YELLOW_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.GRAY_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PURPLE_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.LIGHT_BLUE_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.LIME_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.ORANGE_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BROWN_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.CYAN_DYE, 1, 3, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BRAIN_CORAL_BLOCK, 3, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BUBBLE_CORAL_BLOCK, 3, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.FIRE_CORAL_BLOCK, 3, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.HORN_CORAL_BLOCK, 3, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.TUBE_CORAL_BLOCK, 3, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.VINE, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PALE_HANGING_MOSS, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BROWN_MUSHROOM, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.RED_MUSHROOM, 1, 1, 12, 1),
            new VillagerTrades.ItemsForEmeralds(Items.LILY_PAD, 1, 2, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.SMALL_DRIPLEAF, 1, 2, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.SAND, 1, 8, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.RED_SAND, 1, 4, 6, 1),
            new VillagerTrades.ItemsForEmeralds(Items.POINTED_DRIPSTONE, 1, 2, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.ROOTED_DIRT, 1, 2, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.MOSS_BLOCK, 1, 2, 5, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PALE_MOSS_BLOCK, 1, 2, 5, 1)
         },
         2,
         new VillagerTrades.ItemListing[]{
            new VillagerTrades.ItemsForEmeralds(Items.TROPICAL_FISH_BUCKET, 5, 1, 4, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PUFFERFISH_BUCKET, 5, 1, 4, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PACKED_ICE, 3, 1, 6, 1),
            new VillagerTrades.ItemsForEmeralds(Items.BLUE_ICE, 6, 1, 6, 1),
            new VillagerTrades.ItemsForEmeralds(Items.GUNPOWDER, 1, 1, 8, 1),
            new VillagerTrades.ItemsForEmeralds(Items.PODZOL, 3, 3, 6, 1)
         }
      )
   );
   private static final VillagerTrades.TreasureMapForEmeralds DESERT_MAP = new VillagerTrades.TreasureMapForEmeralds(
      8, StructureTags.ON_DESERT_VILLAGE_MAPS, "filled_map.village_desert", MapDecorationTypes.DESERT_VILLAGE, 12, 5
   );
   private static final VillagerTrades.TreasureMapForEmeralds SAVANNA_MAP = new VillagerTrades.TreasureMapForEmeralds(
      8, StructureTags.ON_SAVANNA_VILLAGE_MAPS, "filled_map.village_savanna", MapDecorationTypes.SAVANNA_VILLAGE, 12, 5
   );
   private static final VillagerTrades.TreasureMapForEmeralds PLAINS_MAP = new VillagerTrades.TreasureMapForEmeralds(
      8, StructureTags.ON_PLAINS_VILLAGE_MAPS, "filled_map.village_plains", MapDecorationTypes.PLAINS_VILLAGE, 12, 5
   );
   private static final VillagerTrades.TreasureMapForEmeralds TAIGA_MAP = new VillagerTrades.TreasureMapForEmeralds(
      8, StructureTags.ON_TAIGA_VILLAGE_MAPS, "filled_map.village_taiga", MapDecorationTypes.TAIGA_VILLAGE, 12, 5
   );
   private static final VillagerTrades.TreasureMapForEmeralds SNOWY_MAP = new VillagerTrades.TreasureMapForEmeralds(
      8, StructureTags.ON_SNOWY_VILLAGE_MAPS, "filled_map.village_snowy", MapDecorationTypes.SNOWY_VILLAGE, 12, 5
   );
   private static final VillagerTrades.TreasureMapForEmeralds JUNGLE_MAP = new VillagerTrades.TreasureMapForEmeralds(
      8, StructureTags.ON_JUNGLE_EXPLORER_MAPS, "filled_map.explorer_jungle", MapDecorationTypes.JUNGLE_TEMPLE, 12, 5
   );
   private static final VillagerTrades.TreasureMapForEmeralds SWAMP_MAP = new VillagerTrades.TreasureMapForEmeralds(
      8, StructureTags.ON_SWAMP_EXPLORER_MAPS, "filled_map.explorer_swamp", MapDecorationTypes.SWAMP_HUT, 12, 5
   );
   public static final Map<VillagerProfession, Int2ObjectMap<VillagerTrades.ItemListing[]>> EXPERIMENTAL_TRADES = Map.of(
      VillagerProfession.LIBRARIAN,
      toIntMap(
         ImmutableMap.<Integer, VillagerTrades.ItemListing[]>builder()
            .put(
               1,
               new VillagerTrades.ItemListing[]{
                  new VillagerTrades.EmeraldForItems(Items.PAPER, 24, 16, 2),
                  commonBooks(1),
                  new VillagerTrades.ItemsForEmeralds(Blocks.BOOKSHELF, 9, 1, 12, 1)
               }
            )
            .put(
               2,
               new VillagerTrades.ItemListing[]{
                  new VillagerTrades.EmeraldForItems(Items.BOOK, 4, 12, 10), commonBooks(5), new VillagerTrades.ItemsForEmeralds(Items.LANTERN, 1, 1, 5)
               }
            )
            .put(
               3,
               new VillagerTrades.ItemListing[]{
                  new VillagerTrades.EmeraldForItems(Items.INK_SAC, 5, 12, 20), commonBooks(10), new VillagerTrades.ItemsForEmeralds(Items.GLASS, 1, 4, 10)
               }
            )
            .put(
               4,
               new VillagerTrades.ItemListing[]{
                  new VillagerTrades.EmeraldForItems(Items.WRITABLE_BOOK, 2, 12, 30),
                  new VillagerTrades.ItemsForEmeralds(Items.CLOCK, 5, 1, 15),
                  new VillagerTrades.ItemsForEmeralds(Items.COMPASS, 4, 1, 15)
               }
            )
            .put(5, new VillagerTrades.ItemListing[]{specialBooks(), new VillagerTrades.ItemsForEmeralds(Items.NAME_TAG, 20, 1, 30)})
            .build()
      ),
      VillagerProfession.ARMORER,
      toIntMap(
         ImmutableMap.<Integer, VillagerTrades.ItemListing[]>builder()
            .put(
               1,
               new VillagerTrades.ItemListing[]{
                  new VillagerTrades.EmeraldForItems(Items.COAL, 15, 12, 2), new VillagerTrades.EmeraldForItems(Items.IRON_INGOT, 5, 12, 2)
               }
            )
            .put(
               2,
               new VillagerTrades.ItemListing[]{
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.IRON_BOOTS, 4, 1, 12, 5, 0.05F),
                     VillagerType.DESERT,
                     VillagerType.PLAINS,
                     VillagerType.SAVANNA,
                     VillagerType.SNOW,
                     VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.CHAINMAIL_BOOTS, 4, 1, 12, 5, 0.05F), VillagerType.JUNGLE, VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.IRON_HELMET, 5, 1, 12, 5, 0.05F),
                     VillagerType.DESERT,
                     VillagerType.PLAINS,
                     VillagerType.SAVANNA,
                     VillagerType.SNOW,
                     VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.CHAINMAIL_HELMET, 5, 1, 12, 5, 0.05F), VillagerType.JUNGLE, VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.IRON_LEGGINGS, 7, 1, 12, 5, 0.05F),
                     VillagerType.DESERT,
                     VillagerType.PLAINS,
                     VillagerType.SAVANNA,
                     VillagerType.SNOW,
                     VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.CHAINMAIL_LEGGINGS, 7, 1, 12, 5, 0.05F), VillagerType.JUNGLE, VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.IRON_CHESTPLATE, 9, 1, 12, 5, 0.05F),
                     VillagerType.DESERT,
                     VillagerType.PLAINS,
                     VillagerType.SAVANNA,
                     VillagerType.SNOW,
                     VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.CHAINMAIL_CHESTPLATE, 9, 1, 12, 5, 0.05F), VillagerType.JUNGLE, VillagerType.SWAMP
                  )
               }
            )
            .put(
               3,
               new VillagerTrades.ItemListing[]{
                  new VillagerTrades.EmeraldForItems(Items.LAVA_BUCKET, 1, 12, 20),
                  new VillagerTrades.ItemsForEmeralds(Items.SHIELD, 5, 1, 12, 10, 0.05F),
                  new VillagerTrades.ItemsForEmeralds(Items.BELL, 36, 1, 12, 10, 0.2F)
               }
            )
            .put(
               4,
               new VillagerTrades.ItemListing[]{
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.IRON_BOOTS, 8, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_DESERT_ARMORER_BOOTS_4),
                     VillagerType.DESERT
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_HELMET, 9, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_DESERT_ARMORER_HELMET_4
                     ),
                     VillagerType.DESERT
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_LEGGINGS, 11, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_DESERT_ARMORER_LEGGINGS_4
                     ),
                     VillagerType.DESERT
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_CHESTPLATE, 13, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_DESERT_ARMORER_CHESTPLATE_4
                     ),
                     VillagerType.DESERT
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.IRON_BOOTS, 8, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_PLAINS_ARMORER_BOOTS_4),
                     VillagerType.PLAINS
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_HELMET, 9, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_PLAINS_ARMORER_HELMET_4
                     ),
                     VillagerType.PLAINS
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_LEGGINGS, 11, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_PLAINS_ARMORER_LEGGINGS_4
                     ),
                     VillagerType.PLAINS
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_CHESTPLATE, 13, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_PLAINS_ARMORER_CHESTPLATE_4
                     ),
                     VillagerType.PLAINS
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_BOOTS, 2, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SAVANNA_ARMORER_BOOTS_4
                     ),
                     VillagerType.SAVANNA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_HELMET, 3, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SAVANNA_ARMORER_HELMET_4
                     ),
                     VillagerType.SAVANNA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_LEGGINGS, 5, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SAVANNA_ARMORER_LEGGINGS_4
                     ),
                     VillagerType.SAVANNA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.IRON_CHESTPLATE, 7, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SAVANNA_ARMORER_CHESTPLATE_4
                     ),
                     VillagerType.SAVANNA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.IRON_BOOTS, 8, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SNOW_ARMORER_BOOTS_4),
                     VillagerType.SNOW
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(Items.IRON_HELMET, 9, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SNOW_ARMORER_HELMET_4),
                     VillagerType.SNOW
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_BOOTS, 8, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_JUNGLE_ARMORER_BOOTS_4
                     ),
                     VillagerType.JUNGLE
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_HELMET, 9, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_JUNGLE_ARMORER_HELMET_4
                     ),
                     VillagerType.JUNGLE
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_LEGGINGS, 11, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_JUNGLE_ARMORER_LEGGINGS_4
                     ),
                     VillagerType.JUNGLE
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_CHESTPLATE, 13, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_JUNGLE_ARMORER_CHESTPLATE_4
                     ),
                     VillagerType.JUNGLE
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_BOOTS, 8, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SWAMP_ARMORER_BOOTS_4
                     ),
                     VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_HELMET, 9, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SWAMP_ARMORER_HELMET_4
                     ),
                     VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_LEGGINGS, 11, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SWAMP_ARMORER_LEGGINGS_4
                     ),
                     VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_CHESTPLATE, 13, 1, 3, 15, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SWAMP_ARMORER_CHESTPLATE_4
                     ),
                     VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(Items.DIAMOND_BOOTS, 1, 4, Items.DIAMOND_LEGGINGS, 1, 3, 15, 0.05F), VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(Items.DIAMOND_LEGGINGS, 1, 4, Items.DIAMOND_CHESTPLATE, 1, 3, 15, 0.05F), VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(Items.DIAMOND_HELMET, 1, 4, Items.DIAMOND_BOOTS, 1, 3, 15, 0.05F), VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(Items.DIAMOND_CHESTPLATE, 1, 2, Items.DIAMOND_HELMET, 1, 3, 15, 0.05F), VillagerType.TAIGA
                  )
               }
            )
            .put(
               5,
               new VillagerTrades.ItemListing[]{
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 4, 16, Items.DIAMOND_CHESTPLATE, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_DESERT_ARMORER_CHESTPLATE_5
                     ),
                     VillagerType.DESERT
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 3, 16, Items.DIAMOND_LEGGINGS, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_DESERT_ARMORER_LEGGINGS_5
                     ),
                     VillagerType.DESERT
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 3, 16, Items.DIAMOND_LEGGINGS, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_PLAINS_ARMORER_LEGGINGS_5
                     ),
                     VillagerType.PLAINS
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 2, 12, Items.DIAMOND_BOOTS, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_PLAINS_ARMORER_BOOTS_5
                     ),
                     VillagerType.PLAINS
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 2, 6, Items.DIAMOND_HELMET, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SAVANNA_ARMORER_HELMET_5
                     ),
                     VillagerType.SAVANNA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 3, 8, Items.DIAMOND_CHESTPLATE, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SAVANNA_ARMORER_CHESTPLATE_5
                     ),
                     VillagerType.SAVANNA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 2, 12, Items.DIAMOND_BOOTS, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SNOW_ARMORER_BOOTS_5
                     ),
                     VillagerType.SNOW
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 3, 12, Items.DIAMOND_HELMET, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SNOW_ARMORER_HELMET_5
                     ),
                     VillagerType.SNOW
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_HELMET, 9, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_JUNGLE_ARMORER_HELMET_5
                     ),
                     VillagerType.JUNGLE
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_BOOTS, 8, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_JUNGLE_ARMORER_BOOTS_5
                     ),
                     VillagerType.JUNGLE
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_HELMET, 9, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SWAMP_ARMORER_HELMET_5
                     ),
                     VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsForEmeralds(
                        Items.CHAINMAIL_BOOTS, 8, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_SWAMP_ARMORER_BOOTS_5
                     ),
                     VillagerType.SWAMP
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 4, 18, Items.DIAMOND_CHESTPLATE, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_TAIGA_ARMORER_CHESTPLATE_5
                     ),
                     VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.ItemsAndEmeraldsToItems(
                        Items.DIAMOND, 3, 18, Items.DIAMOND_LEGGINGS, 1, 3, 30, 0.05F, TradeRebalanceEnchantmentProviders.TRADES_TAIGA_ARMORER_LEGGINGS_5
                     ),
                     VillagerType.TAIGA
                  ),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(new VillagerTrades.EmeraldForItems(Items.DIAMOND_BLOCK, 1, 12, 30, 42), VillagerType.TAIGA),
                  VillagerTrades.TypeSpecificTrade.oneTradeInBiomes(
                     new VillagerTrades.EmeraldForItems(Items.IRON_BLOCK, 1, 12, 30, 4),
                     VillagerType.DESERT,
                     VillagerType.JUNGLE,
                     VillagerType.PLAINS,
                     VillagerType.SAVANNA,
                     VillagerType.SNOW,
                     VillagerType.SWAMP
                  )
               }
            )
            .build()
      ),
      VillagerProfession.CARTOGRAPHER,
      toIntMap(
         ImmutableMap.of(
            1,
            new VillagerTrades.ItemListing[]{
               new VillagerTrades.EmeraldForItems(Items.PAPER, 24, 16, 2), new VillagerTrades.ItemsForEmeralds(Items.MAP, 7, 1, 1)
            },
            2,
            new VillagerTrades.ItemListing[]{
               new VillagerTrades.EmeraldForItems(Items.GLASS_PANE, 11, 16, 10),
               new VillagerTrades.TypeSpecificTrade(
                  ImmutableMap.<VillagerType, VillagerTrades.ItemListing>builder()
                     .put(VillagerType.DESERT, SAVANNA_MAP)
                     .put(VillagerType.SAVANNA, PLAINS_MAP)
                     .put(VillagerType.PLAINS, TAIGA_MAP)
                     .put(VillagerType.TAIGA, SNOWY_MAP)
                     .put(VillagerType.SNOW, PLAINS_MAP)
                     .put(VillagerType.JUNGLE, SAVANNA_MAP)
                     .put(VillagerType.SWAMP, SNOWY_MAP)
                     .build()
               ),
               new VillagerTrades.TypeSpecificTrade(
                  ImmutableMap.<VillagerType, VillagerTrades.ItemListing>builder()
                     .put(VillagerType.DESERT, PLAINS_MAP)
                     .put(VillagerType.SAVANNA, DESERT_MAP)
                     .put(VillagerType.PLAINS, SAVANNA_MAP)
                     .put(VillagerType.TAIGA, PLAINS_MAP)
                     .put(VillagerType.SNOW, TAIGA_MAP)
                     .put(VillagerType.JUNGLE, DESERT_MAP)
                     .put(VillagerType.SWAMP, TAIGA_MAP)
                     .build()
               ),
               new VillagerTrades.TypeSpecificTrade(
                  ImmutableMap.<VillagerType, VillagerTrades.ItemListing>builder()
                     .put(VillagerType.DESERT, JUNGLE_MAP)
                     .put(VillagerType.SAVANNA, JUNGLE_MAP)
                     .put(VillagerType.PLAINS, new VillagerTrades.FailureItemListing())
                     .put(VillagerType.TAIGA, SWAMP_MAP)
                     .put(VillagerType.SNOW, SWAMP_MAP)
                     .put(VillagerType.JUNGLE, SWAMP_MAP)
                     .put(VillagerType.SWAMP, JUNGLE_MAP)
                     .build()
               )
            },
            3,
            new VillagerTrades.ItemListing[]{
               new VillagerTrades.EmeraldForItems(Items.COMPASS, 1, 12, 20),
               new VillagerTrades.TreasureMapForEmeralds(
                  13, StructureTags.ON_OCEAN_EXPLORER_MAPS, "filled_map.monument", MapDecorationTypes.OCEAN_MONUMENT, 12, 10
               ),
               new VillagerTrades.TreasureMapForEmeralds(
                  12, StructureTags.ON_TRIAL_CHAMBERS_MAPS, "filled_map.trial_chambers", MapDecorationTypes.TRIAL_CHAMBERS, 12, 10
               )
            },
            4,
            new VillagerTrades.ItemListing[]{
               new VillagerTrades.ItemsForEmeralds(Items.ITEM_FRAME, 7, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.WHITE_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.BLUE_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.LIGHT_BLUE_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.RED_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.PINK_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.GREEN_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.LIME_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.GRAY_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.BLACK_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.PURPLE_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.MAGENTA_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.CYAN_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.BROWN_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.YELLOW_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.ORANGE_BANNER, 3, 1, 15),
               new VillagerTrades.ItemsForEmeralds(Items.LIGHT_GRAY_BANNER, 3, 1, 15)
            },
            5,
            new VillagerTrades.ItemListing[]{
               new VillagerTrades.ItemsForEmeralds(Items.GLOBE_BANNER_PATTERN, 8, 1, 30),
               new VillagerTrades.TreasureMapForEmeralds(
                  14, StructureTags.ON_WOODLAND_EXPLORER_MAPS, "filled_map.mansion", MapDecorationTypes.WOODLAND_MANSION, 1, 30
               )
            }
         )
      )
   );
   public static final List<Pair<VillagerTrades.ItemListing[], Integer>> EXPERIMENTAL_WANDERING_TRADER_TRADES = ImmutableList.<Pair<VillagerTrades.ItemListing[], Integer>>builder()
      .add(
         Pair.of(
            new VillagerTrades.ItemListing[]{
               new VillagerTrades.EmeraldForItems(potionCost(Potions.WATER), 1, 1, 1),
               new VillagerTrades.EmeraldForItems(Items.WATER_BUCKET, 1, 1, 1, 2),
               new VillagerTrades.EmeraldForItems(Items.MILK_BUCKET, 1, 1, 1, 2),
               new VillagerTrades.EmeraldForItems(Items.FERMENTED_SPIDER_EYE, 1, 1, 1, 3),
               new VillagerTrades.EmeraldForItems(Items.BAKED_POTATO, 4, 1, 1),
               new VillagerTrades.EmeraldForItems(Items.HAY_BLOCK, 1, 1, 1)
            },
            2
         )
      )
      .add(
         Pair.of(
            new VillagerTrades.ItemListing[]{
               new VillagerTrades.ItemsForEmeralds(Items.PACKED_ICE, 1, 1, 6, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BLUE_ICE, 6, 1, 6, 1),
               new VillagerTrades.ItemsForEmeralds(Items.GUNPOWDER, 1, 4, 2, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PODZOL, 3, 3, 6, 1),
               new VillagerTrades.ItemsForEmeralds(Blocks.ACACIA_LOG, 1, 8, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Blocks.BIRCH_LOG, 1, 8, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Blocks.DARK_OAK_LOG, 1, 8, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Blocks.JUNGLE_LOG, 1, 8, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Blocks.OAK_LOG, 1, 8, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Blocks.SPRUCE_LOG, 1, 8, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Blocks.CHERRY_LOG, 1, 8, 4, 1),
               new VillagerTrades.EnchantedItemForEmeralds(Items.IRON_PICKAXE, 1, 1, 1, 0.2F),
               new VillagerTrades.ItemsForEmeralds(potion(Potions.LONG_INVISIBILITY), 5, 1, 1, 1)
            },
            2
         )
      )
      .add(
         Pair.of(
            new VillagerTrades.ItemListing[]{
               new VillagerTrades.ItemsForEmeralds(Items.TROPICAL_FISH_BUCKET, 3, 1, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PUFFERFISH_BUCKET, 3, 1, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Items.SEA_PICKLE, 2, 1, 5, 1),
               new VillagerTrades.ItemsForEmeralds(Items.SLIME_BALL, 4, 1, 5, 1),
               new VillagerTrades.ItemsForEmeralds(Items.GLOWSTONE, 2, 1, 5, 1),
               new VillagerTrades.ItemsForEmeralds(Items.NAUTILUS_SHELL, 5, 1, 5, 1),
               new VillagerTrades.ItemsForEmeralds(Items.FERN, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.SUGAR_CANE, 1, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PUMPKIN, 1, 1, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Items.KELP, 3, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.CACTUS, 3, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.DANDELION, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.POPPY, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BLUE_ORCHID, 1, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.ALLIUM, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.AZURE_BLUET, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.RED_TULIP, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.ORANGE_TULIP, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.WHITE_TULIP, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PINK_TULIP, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.OXEYE_DAISY, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.CORNFLOWER, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.LILY_OF_THE_VALLEY, 1, 1, 7, 1),
               new VillagerTrades.ItemsForEmeralds(Items.OPEN_EYEBLOSSOM, 1, 1, 7, 1),
               new VillagerTrades.ItemsForEmeralds(Items.WHEAT_SEEDS, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BEETROOT_SEEDS, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PUMPKIN_SEEDS, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.MELON_SEEDS, 1, 1, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.ACACIA_SAPLING, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BIRCH_SAPLING, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.DARK_OAK_SAPLING, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.JUNGLE_SAPLING, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.OAK_SAPLING, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.SPRUCE_SAPLING, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.CHERRY_SAPLING, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PALE_OAK_SAPLING, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.MANGROVE_PROPAGULE, 5, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.RED_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.WHITE_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BLUE_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PINK_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BLACK_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.GREEN_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.LIGHT_GRAY_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.MAGENTA_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.YELLOW_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.GRAY_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PURPLE_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.LIGHT_BLUE_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.LIME_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.ORANGE_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BROWN_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.CYAN_DYE, 1, 3, 12, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BRAIN_CORAL_BLOCK, 3, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BUBBLE_CORAL_BLOCK, 3, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.FIRE_CORAL_BLOCK, 3, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.HORN_CORAL_BLOCK, 3, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.TUBE_CORAL_BLOCK, 3, 1, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.VINE, 1, 3, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PALE_HANGING_MOSS, 1, 3, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Items.BROWN_MUSHROOM, 1, 3, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Items.RED_MUSHROOM, 1, 3, 4, 1),
               new VillagerTrades.ItemsForEmeralds(Items.LILY_PAD, 1, 5, 2, 1),
               new VillagerTrades.ItemsForEmeralds(Items.SMALL_DRIPLEAF, 1, 2, 5, 1),
               new VillagerTrades.ItemsForEmeralds(Items.SAND, 1, 8, 8, 1),
               new VillagerTrades.ItemsForEmeralds(Items.RED_SAND, 1, 4, 6, 1),
               new VillagerTrades.ItemsForEmeralds(Items.POINTED_DRIPSTONE, 1, 2, 5, 1),
               new VillagerTrades.ItemsForEmeralds(Items.ROOTED_DIRT, 1, 2, 5, 1),
               new VillagerTrades.ItemsForEmeralds(Items.MOSS_BLOCK, 1, 2, 5, 1),
               new VillagerTrades.ItemsForEmeralds(Items.PALE_MOSS_BLOCK, 1, 2, 5, 1)
            },
            5
         )
      )
      .build();

   private static ItemStack potion(Holder<Potion> arg0_mb9042e3507979410) {
      return PotionContents.createItemStack(Items.POTION, arg0_mb9042e3507979410);
   }

   private static VillagerTrades.ItemListing commonBooks(int arg0_m59575ff782c171ad) {
      return new VillagerTrades.TypeSpecificTrade(
         ImmutableMap.<VillagerType, VillagerTrades.ItemListing>builder()
            .put(VillagerType.DESERT, new VillagerTrades.EnchantBookForEmeralds(arg0_m59575ff782c171ad, EnchantmentTags.TRADES_DESERT_COMMON))
            .put(VillagerType.JUNGLE, new VillagerTrades.EnchantBookForEmeralds(arg0_m59575ff782c171ad, EnchantmentTags.TRADES_JUNGLE_COMMON))
            .put(VillagerType.PLAINS, new VillagerTrades.EnchantBookForEmeralds(arg0_m59575ff782c171ad, EnchantmentTags.TRADES_PLAINS_COMMON))
            .put(VillagerType.SAVANNA, new VillagerTrades.EnchantBookForEmeralds(arg0_m59575ff782c171ad, EnchantmentTags.TRADES_SAVANNA_COMMON))
            .put(VillagerType.SNOW, new VillagerTrades.EnchantBookForEmeralds(arg0_m59575ff782c171ad, EnchantmentTags.TRADES_SNOW_COMMON))
            .put(VillagerType.SWAMP, new VillagerTrades.EnchantBookForEmeralds(arg0_m59575ff782c171ad, EnchantmentTags.TRADES_SWAMP_COMMON))
            .put(VillagerType.TAIGA, new VillagerTrades.EnchantBookForEmeralds(arg0_m59575ff782c171ad, EnchantmentTags.TRADES_TAIGA_COMMON))
            .build()
      );
   }

   private static Int2ObjectMap<VillagerTrades.ItemListing[]> toIntMap(ImmutableMap<Integer, VillagerTrades.ItemListing[]> arg0_m839c42c2808e1e72) {
      return new Int2ObjectOpenHashMap<>(arg0_m839c42c2808e1e72);
   }

   private static ItemCost potionCost(Holder<Potion> arg0_m49485cbec8ab0ff2) {
      return new ItemCost(Items.POTION)
         .withComponents(arg1_m2c430993aa98f7ba -> arg1_m2c430993aa98f7ba.expect(DataComponents.POTION_CONTENTS, new PotionContents(arg0_m49485cbec8ab0ff2)));
   }

   private static VillagerTrades.ItemListing specialBooks() {
      return new VillagerTrades.TypeSpecificTrade(
         ImmutableMap.<VillagerType, VillagerTrades.ItemListing>builder()
            .put(VillagerType.DESERT, new VillagerTrades.EnchantBookForEmeralds(30, 3, 3, EnchantmentTags.TRADES_DESERT_SPECIAL))
            .put(VillagerType.JUNGLE, new VillagerTrades.EnchantBookForEmeralds(30, 2, 2, EnchantmentTags.TRADES_JUNGLE_SPECIAL))
            .put(VillagerType.PLAINS, new VillagerTrades.EnchantBookForEmeralds(30, 3, 3, EnchantmentTags.TRADES_PLAINS_SPECIAL))
            .put(VillagerType.SAVANNA, new VillagerTrades.EnchantBookForEmeralds(30, 3, 3, EnchantmentTags.TRADES_SAVANNA_SPECIAL))
            .put(VillagerType.SNOW, new VillagerTrades.EnchantBookForEmeralds(30, EnchantmentTags.TRADES_SNOW_SPECIAL))
            .put(VillagerType.SWAMP, new VillagerTrades.EnchantBookForEmeralds(30, EnchantmentTags.TRADES_SWAMP_SPECIAL))
            .put(VillagerType.TAIGA, new VillagerTrades.EnchantBookForEmeralds(30, 2, 2, EnchantmentTags.TRADES_TAIGA_SPECIAL))
            .build()
      );
   }

   static class DyedArmorForEmeralds implements VillagerTrades.ItemListing {
      private final Item item;
      private final int value;
      private final int maxUses;
      private final int villagerXp;

      private static DyeItem getRandomDye(RandomSource arg0_m9ec12d3bbf61c598) {
         return DyeItem.byColor(DyeColor.byId(arg0_m9ec12d3bbf61c598.nextInt(16)));
      }

      public DyedArmorForEmeralds(Item arg0_m37455f5187ed8376, int arg1_m37455f5187ed8376) {
         this(arg0_m37455f5187ed8376, arg1_m37455f5187ed8376, 12, 1);
      }

      public DyedArmorForEmeralds(Item arg0_mf932cb6252ce2b07, int arg1_mf932cb6252ce2b07, int arg2_mf932cb6252ce2b07, int arg3_mf932cb6252ce2b07) {
         this.item = arg0_mf932cb6252ce2b07;
         this.value = arg1_mf932cb6252ce2b07;
         this.maxUses = arg2_mf932cb6252ce2b07;
         this.villagerXp = arg3_mf932cb6252ce2b07;
      }

      @Override
      public MerchantOffer getOffer(Entity arg0_m60d00ea5012fdc75, RandomSource arg1_m60d00ea5012fdc75) {
         ItemCost local3_1_m60d00ea5012fdc75 = new ItemCost(Items.EMERALD, this.value);
         ItemStack local4_2_m60d00ea5012fdc75 = new ItemStack(this.item);
         if (local4_2_m60d00ea5012fdc75.is(ItemTags.DYEABLE)) {
            List<DyeItem> local5_3_m60d00ea5012fdc75 = Lists.newArrayList();
            local5_3_m60d00ea5012fdc75.add(getRandomDye(arg1_m60d00ea5012fdc75));
            if (arg1_m60d00ea5012fdc75.nextFloat() > 0.7F) {
               local5_3_m60d00ea5012fdc75.add(getRandomDye(arg1_m60d00ea5012fdc75));
            }

            if (arg1_m60d00ea5012fdc75.nextFloat() > 0.8F) {
               local5_3_m60d00ea5012fdc75.add(getRandomDye(arg1_m60d00ea5012fdc75));
            }

            local4_2_m60d00ea5012fdc75 = DyedItemColor.applyDyes(local4_2_m60d00ea5012fdc75, local5_3_m60d00ea5012fdc75);
         }

         return new MerchantOffer(local3_1_m60d00ea5012fdc75, local4_2_m60d00ea5012fdc75, this.maxUses, this.villagerXp, 0.2F);
      }
   }

   static class EmeraldForItems implements VillagerTrades.ItemListing {
      private final ItemCost itemStack;
      private final int maxUses;
      private final int villagerXp;
      private final int emeraldAmount;
      private final float priceMultiplier;

      public EmeraldForItems(
         ItemLike arg0_mbb45f435537afbbc, int arg1_mbb45f435537afbbc, int arg2_mbb45f435537afbbc, int arg3_mbb45f435537afbbc, int arg4_mbb45f435537afbbc
      ) {
         this(new ItemCost(arg0_mbb45f435537afbbc.asItem(), arg1_mbb45f435537afbbc), arg2_mbb45f435537afbbc, arg3_mbb45f435537afbbc, arg4_mbb45f435537afbbc);
      }

      public EmeraldForItems(ItemCost arg0_m792412c90b50f4e9, int arg1_m792412c90b50f4e9, int arg2_m792412c90b50f4e9, int arg3_m792412c90b50f4e9) {
         this.itemStack = arg0_m792412c90b50f4e9;
         this.maxUses = arg1_m792412c90b50f4e9;
         this.villagerXp = arg2_m792412c90b50f4e9;
         this.emeraldAmount = arg3_m792412c90b50f4e9;
         this.priceMultiplier = 0.05F;
      }

      @Override
      public MerchantOffer getOffer(Entity arg0_m13276fa3826d8074, RandomSource arg1_m13276fa3826d8074) {
         return new MerchantOffer(this.itemStack, new ItemStack(Items.EMERALD, this.emeraldAmount), this.maxUses, this.villagerXp, this.priceMultiplier);
      }

      public EmeraldForItems(ItemLike arg0_m4d0aeb3d45526ea4, int arg1_m4d0aeb3d45526ea4, int arg2_m4d0aeb3d45526ea4, int arg3_m4d0aeb3d45526ea4) {
         this(arg0_m4d0aeb3d45526ea4, arg1_m4d0aeb3d45526ea4, arg2_m4d0aeb3d45526ea4, arg3_m4d0aeb3d45526ea4, 1);
      }
   }

   static class EmeraldsForVillagerTypeItem implements VillagerTrades.ItemListing {
      private final Map<VillagerType, Item> trades;
      private final int cost;
      private final int maxUses;
      private final int villagerXp;

      public EmeraldsForVillagerTypeItem(
         int arg0_m70730b11ed76ca0d, int arg1_m70730b11ed76ca0d, int arg2_m70730b11ed76ca0d, Map<VillagerType, Item> arg3_m70730b11ed76ca0d
      ) {
         BuiltInRegistries.VILLAGER_TYPE
            .stream()
            .filter(arg1_m7e7654ffa12a08f9 -> !arg3_m70730b11ed76ca0d.containsKey(arg1_m7e7654ffa12a08f9))
            .findAny()
            .ifPresent(arg0_mcb41c2b29f057c3f -> {
               throw new IllegalStateException("Missing trade for villager type: " + BuiltInRegistries.VILLAGER_TYPE.getKey(arg0_mcb41c2b29f057c3f));
            });
         this.trades = arg3_m70730b11ed76ca0d;
         this.cost = arg0_m70730b11ed76ca0d;
         this.maxUses = arg1_m70730b11ed76ca0d;
         this.villagerXp = arg2_m70730b11ed76ca0d;
      }

      @Nullable
      @Override
      public MerchantOffer getOffer(Entity arg0_md6b312f425c7832a, RandomSource arg1_md6b312f425c7832a) {
         if (arg0_md6b312f425c7832a instanceof VillagerDataHolder local3_1_md6b312f425c7832a) {
            ItemCost local4_2_md6b312f425c7832a = new ItemCost(this.trades.get(local3_1_md6b312f425c7832a.getVillagerData().getType()), this.cost);
            return new MerchantOffer(local4_2_md6b312f425c7832a, new ItemStack(Items.EMERALD), this.maxUses, this.villagerXp, 0.05F);
         } else {
            return null;
         }
      }
   }

   static class EnchantBookForEmeralds implements VillagerTrades.ItemListing {
      private final int villagerXp;
      private final TagKey<Enchantment> tradeableEnchantments;
      private final int minLevel;
      private final int maxLevel;

      public EnchantBookForEmeralds(int arg0_m35ebda1928d13819, TagKey<Enchantment> arg1_m35ebda1928d13819) {
         this(arg0_m35ebda1928d13819, 0, Integer.MAX_VALUE, arg1_m35ebda1928d13819);
      }

      public EnchantBookForEmeralds(
         int arg0_m9f10c14182086f12, int arg1_m9f10c14182086f12, int arg2_m9f10c14182086f12, TagKey<Enchantment> arg3_m9f10c14182086f12
      ) {
         this.minLevel = arg1_m9f10c14182086f12;
         this.maxLevel = arg2_m9f10c14182086f12;
         this.villagerXp = arg0_m9f10c14182086f12;
         this.tradeableEnchantments = arg3_m9f10c14182086f12;
      }

      @Override
      public MerchantOffer getOffer(Entity arg0_m95dee34c950f87ea, RandomSource arg1_m95dee34c950f87ea) {
         Optional<Holder<Enchantment>> local3_1_m95dee34c950f87ea = arg0_m95dee34c950f87ea.level()
            .registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getRandomElementOf(this.tradeableEnchantments, arg1_m95dee34c950f87ea);
         int local4_8_m95dee34c950f87ea;
         ItemStack local5_7_m95dee34c950f87ea;
         if (!local3_1_m95dee34c950f87ea.isEmpty()) {
            Holder<Enchantment> local6_2_m95dee34c950f87ea = local3_1_m95dee34c950f87ea.get();
            Enchantment local7_3_m95dee34c950f87ea = local6_2_m95dee34c950f87ea.value();
            int local8_4_m95dee34c950f87ea = Math.max(local7_3_m95dee34c950f87ea.getMinLevel(), this.minLevel);
            int local9_5_m95dee34c950f87ea = Math.min(local7_3_m95dee34c950f87ea.getMaxLevel(), this.maxLevel);
            int local10_6_m95dee34c950f87ea = Mth.nextInt(arg1_m95dee34c950f87ea, local8_4_m95dee34c950f87ea, local9_5_m95dee34c950f87ea);
            local5_7_m95dee34c950f87ea = EnchantmentHelper.createBook(new EnchantmentInstance(local6_2_m95dee34c950f87ea, local10_6_m95dee34c950f87ea));
            local4_8_m95dee34c950f87ea = 2 + arg1_m95dee34c950f87ea.nextInt(5 + local10_6_m95dee34c950f87ea * 10) + 3 * local10_6_m95dee34c950f87ea;
            if (local6_2_m95dee34c950f87ea.is(EnchantmentTags.DOUBLE_TRADE_PRICE)) {
               local4_8_m95dee34c950f87ea *= 2;
            }

            if (local4_8_m95dee34c950f87ea > 64) {
               local4_8_m95dee34c950f87ea = 64;
            }
         } else {
            local4_8_m95dee34c950f87ea = 1;
            local5_7_m95dee34c950f87ea = new ItemStack(Items.BOOK);
         }

         return new MerchantOffer(
            new ItemCost(Items.EMERALD, local4_8_m95dee34c950f87ea),
            Optional.of(new ItemCost(Items.BOOK)),
            local5_7_m95dee34c950f87ea,
            12,
            this.villagerXp,
            0.2F
         );
      }
   }

   static class EnchantedItemForEmeralds implements VillagerTrades.ItemListing {
      private final ItemStack itemStack;
      private final int baseEmeraldCost;
      private final int maxUses;
      private final int villagerXp;
      private final float priceMultiplier;

      @Override
      public MerchantOffer getOffer(Entity arg0_mf6474ff916d097ae, RandomSource arg1_mf6474ff916d097ae) {
         int local3_1_mf6474ff916d097ae = 5 + arg1_mf6474ff916d097ae.nextInt(15);
         RegistryAccess local4_2_mf6474ff916d097ae = arg0_mf6474ff916d097ae.level().registryAccess();
         Optional<HolderSet.Named<Enchantment>> local5_3_mf6474ff916d097ae = local4_2_mf6474ff916d097ae.lookupOrThrow(Registries.ENCHANTMENT)
            .get(EnchantmentTags.ON_TRADED_EQUIPMENT);
         ItemStack local6_4_mf6474ff916d097ae = EnchantmentHelper.enchantItem(
            arg1_mf6474ff916d097ae, new ItemStack(this.itemStack.getItem()), local3_1_mf6474ff916d097ae, local4_2_mf6474ff916d097ae, local5_3_mf6474ff916d097ae
         );
         int local7_5_mf6474ff916d097ae = Math.min(this.baseEmeraldCost + local3_1_mf6474ff916d097ae, 64);
         ItemCost local8_6_mf6474ff916d097ae = new ItemCost(Items.EMERALD, local7_5_mf6474ff916d097ae);
         return new MerchantOffer(local8_6_mf6474ff916d097ae, local6_4_mf6474ff916d097ae, this.maxUses, this.villagerXp, this.priceMultiplier);
      }

      public EnchantedItemForEmeralds(Item arg0_m04f7564b67df89b0, int arg1_m04f7564b67df89b0, int arg2_m04f7564b67df89b0, int arg3_m04f7564b67df89b0) {
         this(arg0_m04f7564b67df89b0, arg1_m04f7564b67df89b0, arg2_m04f7564b67df89b0, arg3_m04f7564b67df89b0, 0.05F);
      }

      public EnchantedItemForEmeralds(
         Item arg0_m499b601dd32fff9c, int arg1_m499b601dd32fff9c, int arg2_m499b601dd32fff9c, int arg3_m499b601dd32fff9c, float arg4_m499b601dd32fff9c
      ) {
         this.itemStack = new ItemStack(arg0_m499b601dd32fff9c);
         this.baseEmeraldCost = arg1_m499b601dd32fff9c;
         this.maxUses = arg2_m499b601dd32fff9c;
         this.villagerXp = arg3_m499b601dd32fff9c;
         this.priceMultiplier = arg4_m499b601dd32fff9c;
      }
   }

   static class FailureItemListing implements VillagerTrades.ItemListing {
      @Override
      public MerchantOffer getOffer(Entity var1, RandomSource var2) {
         return null;
      }
   }

   public interface ItemListing {
      @Nullable
      MerchantOffer getOffer(Entity var1, RandomSource var2);
   }

   static class ItemsAndEmeraldsToItems implements VillagerTrades.ItemListing {
      private final ItemCost fromItem;
      private final int emeraldCost;
      private final ItemStack toItem;
      private final int maxUses;
      private final int villagerXp;
      private final float priceMultiplier;
      private final Optional<ResourceKey<EnchantmentProvider>> enchantmentProvider;

      @Nullable
      @Override
      public MerchantOffer getOffer(Entity arg0_ma4af2b3980e3bfe0, RandomSource arg1_ma4af2b3980e3bfe0) {
         ItemStack local3_1_ma4af2b3980e3bfe0 = this.toItem.copy();
         Level local4_2_ma4af2b3980e3bfe0 = arg0_ma4af2b3980e3bfe0.level();
         this.enchantmentProvider
            .ifPresent(
               arg4_md8a4f4e4d335f3d9 -> EnchantmentHelper.enchantItemFromProvider(
                  local3_1_ma4af2b3980e3bfe0,
                  local4_2_ma4af2b3980e3bfe0.registryAccess(),
                  (ResourceKey<EnchantmentProvider>)arg4_md8a4f4e4d335f3d9,
                  local4_2_ma4af2b3980e3bfe0.getCurrentDifficultyAt(arg0_ma4af2b3980e3bfe0.blockPosition()),
                  arg1_ma4af2b3980e3bfe0
               )
            );
         return new MerchantOffer(
            new ItemCost(Items.EMERALD, this.emeraldCost),
            Optional.of(this.fromItem),
            local3_1_ma4af2b3980e3bfe0,
            0,
            this.maxUses,
            this.villagerXp,
            this.priceMultiplier
         );
      }

      ItemsAndEmeraldsToItems(
         ItemLike arg0_m85588fb8286796aa,
         int arg1_m85588fb8286796aa,
         int arg2_m85588fb8286796aa,
         ItemLike arg3_m85588fb8286796aa,
         int arg4_m85588fb8286796aa,
         int arg5_m85588fb8286796aa,
         int arg6_m85588fb8286796aa,
         float arg7_m85588fb8286796aa,
         ResourceKey<EnchantmentProvider> arg8_m85588fb8286796aa
      ) {
         this(
            new ItemCost(arg0_m85588fb8286796aa, arg1_m85588fb8286796aa),
            arg2_m85588fb8286796aa,
            new ItemStack(arg3_m85588fb8286796aa, arg4_m85588fb8286796aa),
            arg5_m85588fb8286796aa,
            arg6_m85588fb8286796aa,
            arg7_m85588fb8286796aa,
            Optional.of(arg8_m85588fb8286796aa)
         );
      }

      private ItemsAndEmeraldsToItems(
         ItemLike arg0_m34db66daec67a3d5,
         int arg1_m34db66daec67a3d5,
         int arg2_m34db66daec67a3d5,
         ItemStack arg3_m34db66daec67a3d5,
         int arg4_m34db66daec67a3d5,
         int arg5_m34db66daec67a3d5,
         int arg6_m34db66daec67a3d5,
         float arg7_m34db66daec67a3d5
      ) {
         this(
            new ItemCost(arg0_m34db66daec67a3d5, arg1_m34db66daec67a3d5),
            arg2_m34db66daec67a3d5,
            arg3_m34db66daec67a3d5.copyWithCount(arg4_m34db66daec67a3d5),
            arg5_m34db66daec67a3d5,
            arg6_m34db66daec67a3d5,
            arg7_m34db66daec67a3d5,
            Optional.empty()
         );
      }

      public ItemsAndEmeraldsToItems(
         ItemCost arg0_m09c1a38869f5116f,
         int arg1_m09c1a38869f5116f,
         ItemStack arg2_m09c1a38869f5116f,
         int arg3_m09c1a38869f5116f,
         int arg4_m09c1a38869f5116f,
         float arg5_m09c1a38869f5116f,
         Optional<ResourceKey<EnchantmentProvider>> arg6_m09c1a38869f5116f
      ) {
         this.fromItem = arg0_m09c1a38869f5116f;
         this.emeraldCost = arg1_m09c1a38869f5116f;
         this.toItem = arg2_m09c1a38869f5116f;
         this.maxUses = arg3_m09c1a38869f5116f;
         this.villagerXp = arg4_m09c1a38869f5116f;
         this.priceMultiplier = arg5_m09c1a38869f5116f;
         this.enchantmentProvider = arg6_m09c1a38869f5116f;
      }

      public ItemsAndEmeraldsToItems(
         ItemLike arg0_m3ecb6fca30bdddf8,
         int arg1_m3ecb6fca30bdddf8,
         int arg2_m3ecb6fca30bdddf8,
         Item arg3_m3ecb6fca30bdddf8,
         int arg4_m3ecb6fca30bdddf8,
         int arg5_m3ecb6fca30bdddf8,
         int arg6_m3ecb6fca30bdddf8,
         float arg7_m3ecb6fca30bdddf8
      ) {
         this(
            arg0_m3ecb6fca30bdddf8,
            arg1_m3ecb6fca30bdddf8,
            arg2_m3ecb6fca30bdddf8,
            new ItemStack(arg3_m3ecb6fca30bdddf8),
            arg4_m3ecb6fca30bdddf8,
            arg5_m3ecb6fca30bdddf8,
            arg6_m3ecb6fca30bdddf8,
            arg7_m3ecb6fca30bdddf8
         );
      }
   }

   static class ItemsForEmeralds implements VillagerTrades.ItemListing {
      private final ItemStack itemStack;
      private final int emeraldCost;
      private final int maxUses;
      private final int villagerXp;
      private final float priceMultiplier;
      private final Optional<ResourceKey<EnchantmentProvider>> enchantmentProvider;

      public ItemsForEmeralds(
         Item arg0_m24ee42b56525fde1,
         int arg1_m24ee42b56525fde1,
         int arg2_m24ee42b56525fde1,
         int arg3_m24ee42b56525fde1,
         int arg4_m24ee42b56525fde1,
         float arg5_m24ee42b56525fde1
      ) {
         this(
            new ItemStack(arg0_m24ee42b56525fde1),
            arg1_m24ee42b56525fde1,
            arg2_m24ee42b56525fde1,
            arg3_m24ee42b56525fde1,
            arg4_m24ee42b56525fde1,
            arg5_m24ee42b56525fde1
         );
      }

      @Override
      public MerchantOffer getOffer(Entity arg0_mc723c6929dd8c960, RandomSource arg1_mc723c6929dd8c960) {
         ItemStack local3_1_mc723c6929dd8c960 = this.itemStack.copy();
         Level local4_2_mc723c6929dd8c960 = arg0_mc723c6929dd8c960.level();
         this.enchantmentProvider
            .ifPresent(
               arg4_m6eb7c6426b7de5d4 -> EnchantmentHelper.enchantItemFromProvider(
                  local3_1_mc723c6929dd8c960,
                  local4_2_mc723c6929dd8c960.registryAccess(),
                  (ResourceKey<EnchantmentProvider>)arg4_m6eb7c6426b7de5d4,
                  local4_2_mc723c6929dd8c960.getCurrentDifficultyAt(arg0_mc723c6929dd8c960.blockPosition()),
                  arg1_mc723c6929dd8c960
               )
            );
         return new MerchantOffer(
            new ItemCost(Items.EMERALD, this.emeraldCost), local3_1_mc723c6929dd8c960, this.maxUses, this.villagerXp, this.priceMultiplier
         );
      }

      public ItemsForEmeralds(
         ItemStack arg0_m6df5797bca9d25b0,
         int arg1_m6df5797bca9d25b0,
         int arg2_m6df5797bca9d25b0,
         int arg3_m6df5797bca9d25b0,
         int arg4_m6df5797bca9d25b0,
         float arg5_m6df5797bca9d25b0
      ) {
         this(
            arg0_m6df5797bca9d25b0,
            arg1_m6df5797bca9d25b0,
            arg2_m6df5797bca9d25b0,
            arg3_m6df5797bca9d25b0,
            arg4_m6df5797bca9d25b0,
            arg5_m6df5797bca9d25b0,
            Optional.empty()
         );
      }

      public ItemsForEmeralds(
         ItemStack arg0_m4e49f890f2593242, int arg1_m4e49f890f2593242, int arg2_m4e49f890f2593242, int arg3_m4e49f890f2593242, int arg4_m4e49f890f2593242
      ) {
         this(arg0_m4e49f890f2593242, arg1_m4e49f890f2593242, arg2_m4e49f890f2593242, arg3_m4e49f890f2593242, arg4_m4e49f890f2593242, 0.05F);
      }

      public ItemsForEmeralds(
         Block arg0_m6d3887bdbee7765b, int arg1_m6d3887bdbee7765b, int arg2_m6d3887bdbee7765b, int arg3_m6d3887bdbee7765b, int arg4_m6d3887bdbee7765b
      ) {
         this(new ItemStack(arg0_m6d3887bdbee7765b), arg1_m6d3887bdbee7765b, arg2_m6d3887bdbee7765b, arg3_m6d3887bdbee7765b, arg4_m6d3887bdbee7765b);
      }

      public ItemsForEmeralds(
         ItemStack arg0_m4b58c339a414e47e,
         int arg1_m4b58c339a414e47e,
         int arg2_m4b58c339a414e47e,
         int arg3_m4b58c339a414e47e,
         int arg4_m4b58c339a414e47e,
         float arg5_m4b58c339a414e47e,
         Optional<ResourceKey<EnchantmentProvider>> arg6_m4b58c339a414e47e
      ) {
         this.itemStack = arg0_m4b58c339a414e47e;
         this.emeraldCost = arg1_m4b58c339a414e47e;
         this.itemStack.setCount(arg2_m4b58c339a414e47e);
         this.maxUses = arg3_m4b58c339a414e47e;
         this.villagerXp = arg4_m4b58c339a414e47e;
         this.priceMultiplier = arg5_m4b58c339a414e47e;
         this.enchantmentProvider = arg6_m4b58c339a414e47e;
      }

      public ItemsForEmeralds(Item arg0_m2faf8f98c4841de5, int arg1_m2faf8f98c4841de5, int arg2_m2faf8f98c4841de5, int arg3_m2faf8f98c4841de5) {
         this(new ItemStack(arg0_m2faf8f98c4841de5), arg1_m2faf8f98c4841de5, arg2_m2faf8f98c4841de5, 12, arg3_m2faf8f98c4841de5);
      }

      public ItemsForEmeralds(
         Item arg0_m9723cb9bf2c65619, int arg1_m9723cb9bf2c65619, int arg2_m9723cb9bf2c65619, int arg3_m9723cb9bf2c65619, int arg4_m9723cb9bf2c65619
      ) {
         this(new ItemStack(arg0_m9723cb9bf2c65619), arg1_m9723cb9bf2c65619, arg2_m9723cb9bf2c65619, arg3_m9723cb9bf2c65619, arg4_m9723cb9bf2c65619);
      }

      public ItemsForEmeralds(
         Item arg0_ma704390a0c15cb4f,
         int arg1_ma704390a0c15cb4f,
         int arg2_ma704390a0c15cb4f,
         int arg3_ma704390a0c15cb4f,
         int arg4_ma704390a0c15cb4f,
         float arg5_ma704390a0c15cb4f,
         ResourceKey<EnchantmentProvider> arg6_ma704390a0c15cb4f
      ) {
         this(
            new ItemStack(arg0_ma704390a0c15cb4f),
            arg1_ma704390a0c15cb4f,
            arg2_ma704390a0c15cb4f,
            arg3_ma704390a0c15cb4f,
            arg4_ma704390a0c15cb4f,
            arg5_ma704390a0c15cb4f,
            Optional.of(arg6_ma704390a0c15cb4f)
         );
      }
   }

   static class SuspiciousStewForEmerald implements VillagerTrades.ItemListing {
      private final SuspiciousStewEffects effects;
      private final int xp;
      private final float priceMultiplier;

      public SuspiciousStewForEmerald(Holder<MobEffect> arg0_mbb077555f343056c, int arg1_mbb077555f343056c, int arg2_mbb077555f343056c) {
         this(
            new SuspiciousStewEffects(List.of(new SuspiciousStewEffects.Entry(arg0_mbb077555f343056c, arg1_mbb077555f343056c))), arg2_mbb077555f343056c, 0.05F
         );
      }

      public SuspiciousStewForEmerald(SuspiciousStewEffects arg0_m32c534dc31a0738a, int arg1_m32c534dc31a0738a, float arg2_m32c534dc31a0738a) {
         this.effects = arg0_m32c534dc31a0738a;
         this.xp = arg1_m32c534dc31a0738a;
         this.priceMultiplier = arg2_m32c534dc31a0738a;
      }

      @Nullable
      @Override
      public MerchantOffer getOffer(Entity arg0_ma48bbeb720931327, RandomSource arg1_ma48bbeb720931327) {
         ItemStack local3_1_ma48bbeb720931327 = new ItemStack(Items.SUSPICIOUS_STEW, 1);
         local3_1_ma48bbeb720931327.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, this.effects);
         return new MerchantOffer(new ItemCost(Items.EMERALD), local3_1_ma48bbeb720931327, 12, this.xp, this.priceMultiplier);
      }
   }

   static class TippedArrowForItemsAndEmeralds implements VillagerTrades.ItemListing {
      private final ItemStack toItem;
      private final int toCount;
      private final int emeraldCost;
      private final int maxUses;
      private final int villagerXp;
      private final Item fromItem;
      private final int fromCount;
      private final float priceMultiplier;

      @Override
      public MerchantOffer getOffer(Entity arg0_m6ba6df49dbce51d0, RandomSource arg1_m6ba6df49dbce51d0) {
         ItemCost local3_1_m6ba6df49dbce51d0 = new ItemCost(Items.EMERALD, this.emeraldCost);
         List<Holder<Potion>> local4_2_m6ba6df49dbce51d0 = BuiltInRegistries.POTION
            .listElements()
            .filter(
               arg1_m9ad338060f5ddf7f -> !arg1_m9ad338060f5ddf7f.value().getEffects().isEmpty()
                  && arg0_m6ba6df49dbce51d0.level().potionBrewing().isBrewablePotion(arg1_m9ad338060f5ddf7f)
            )
            .collect(Collectors.toList());
         Holder<Potion> local5_3_m6ba6df49dbce51d0 = Util.getRandom(local4_2_m6ba6df49dbce51d0, arg1_m6ba6df49dbce51d0);
         ItemStack local6_4_m6ba6df49dbce51d0 = new ItemStack(this.toItem.getItem(), this.toCount);
         local6_4_m6ba6df49dbce51d0.set(DataComponents.POTION_CONTENTS, new PotionContents(local5_3_m6ba6df49dbce51d0));
         return new MerchantOffer(
            local3_1_m6ba6df49dbce51d0,
            Optional.of(new ItemCost(this.fromItem, this.fromCount)),
            local6_4_m6ba6df49dbce51d0,
            this.maxUses,
            this.villagerXp,
            this.priceMultiplier
         );
      }

      public TippedArrowForItemsAndEmeralds(
         Item arg0_mcfafe2d92271e7cc,
         int arg1_mcfafe2d92271e7cc,
         Item arg2_mcfafe2d92271e7cc,
         int arg3_mcfafe2d92271e7cc,
         int arg4_mcfafe2d92271e7cc,
         int arg5_mcfafe2d92271e7cc,
         int arg6_mcfafe2d92271e7cc
      ) {
         this.toItem = new ItemStack(arg2_mcfafe2d92271e7cc);
         this.emeraldCost = arg4_mcfafe2d92271e7cc;
         this.maxUses = arg5_mcfafe2d92271e7cc;
         this.villagerXp = arg6_mcfafe2d92271e7cc;
         this.fromItem = arg0_mcfafe2d92271e7cc;
         this.fromCount = arg1_mcfafe2d92271e7cc;
         this.toCount = arg3_mcfafe2d92271e7cc;
         this.priceMultiplier = 0.05F;
      }
   }

   static class TreasureMapForEmeralds implements VillagerTrades.ItemListing {
      private final int emeraldCost;
      private final TagKey<Structure> destination;
      private final String displayName;
      private final Holder<MapDecorationType> destinationType;
      private final int maxUses;
      private final int villagerXp;

      public TreasureMapForEmeralds(
         int arg0_m9604a04ddb8013fe,
         TagKey<Structure> arg1_m9604a04ddb8013fe,
         String arg2_m9604a04ddb8013fe,
         Holder<MapDecorationType> arg3_m9604a04ddb8013fe,
         int arg4_m9604a04ddb8013fe,
         int arg5_m9604a04ddb8013fe
      ) {
         this.emeraldCost = arg0_m9604a04ddb8013fe;
         this.destination = arg1_m9604a04ddb8013fe;
         this.displayName = arg2_m9604a04ddb8013fe;
         this.destinationType = arg3_m9604a04ddb8013fe;
         this.maxUses = arg4_m9604a04ddb8013fe;
         this.villagerXp = arg5_m9604a04ddb8013fe;
      }

      @Nullable
      @Override
      public MerchantOffer getOffer(Entity arg0_mfa356ab5253fbb23, RandomSource arg1_mfa356ab5253fbb23) {
         if (!(arg0_mfa356ab5253fbb23.level() instanceof ServerLevel)) {
            return null;
         } else {
            ServerLevel local3_2_mfa356ab5253fbb23 = (ServerLevel)arg0_mfa356ab5253fbb23.level();
            BlockPos local4_3_mfa356ab5253fbb23 = local3_2_mfa356ab5253fbb23.findNearestMapStructure(
               this.destination, arg0_mfa356ab5253fbb23.blockPosition(), 100, true
            );
            if (local4_3_mfa356ab5253fbb23 != null) {
               ItemStack local5_4_mfa356ab5253fbb23 = MapItem.create(
                  local3_2_mfa356ab5253fbb23, local4_3_mfa356ab5253fbb23.getX(), local4_3_mfa356ab5253fbb23.getZ(), (byte)2, true, true
               );
               MapItem.renderBiomePreviewMap(local3_2_mfa356ab5253fbb23, local5_4_mfa356ab5253fbb23);
               MapItemSavedData.addTargetDecoration(local5_4_mfa356ab5253fbb23, local4_3_mfa356ab5253fbb23, "+", this.destinationType);
               local5_4_mfa356ab5253fbb23.set(DataComponents.ITEM_NAME, Component.translatable(this.displayName));
               return new MerchantOffer(
                  new ItemCost(Items.EMERALD, this.emeraldCost),
                  Optional.of(new ItemCost(Items.COMPASS)),
                  local5_4_mfa356ab5253fbb23,
                  this.maxUses,
                  this.villagerXp,
                  0.2F
               );
            } else {
               return null;
            }
         }
      }
   }

   record TypeSpecificTrade(Map<VillagerType, VillagerTrades.ItemListing> trades) implements VillagerTrades.ItemListing {
      public static VillagerTrades.TypeSpecificTrade oneTradeInBiomes(VillagerTrades.ItemListing var0, VillagerType... var1) {
         return new VillagerTrades.TypeSpecificTrade(Arrays.stream(var1).collect(Collectors.toMap(var0x -> (VillagerType)var0x, var1x -> var0)));
      }

      @Nullable
      @Override
      public MerchantOffer getOffer(Entity var1, RandomSource var2) {
         if (var1 instanceof VillagerDataHolder var3) {
            VillagerType var4 = var3.getVillagerData().getType();
            VillagerTrades.ItemListing var5 = this.trades.get(var4);
            return var5 == null ? null : var5.getOffer(var1, var2);
         } else {
            return null;
         }
      }
   }
}
