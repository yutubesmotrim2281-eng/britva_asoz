package net.minecraft.world.item;

import com.mojang.datafixers.util.Pair;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SuspiciousEffectHolder;

public class CreativeModeTabs {
   private static final ResourceLocation INVENTORY_BACKGROUND = CreativeModeTab.createTextureLocation("inventory");
   private static final ResourceLocation SEARCH_BACKGROUND = CreativeModeTab.createTextureLocation("item_search");
   private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS = createKey("building_blocks");
   private static final ResourceKey<CreativeModeTab> COLORED_BLOCKS = createKey("colored_blocks");
   private static final ResourceKey<CreativeModeTab> NATURAL_BLOCKS = createKey("natural_blocks");
   private static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS = createKey("functional_blocks");
   private static final ResourceKey<CreativeModeTab> REDSTONE_BLOCKS = createKey("redstone_blocks");
   private static final ResourceKey<CreativeModeTab> HOTBAR = createKey("hotbar");
   private static final ResourceKey<CreativeModeTab> SEARCH = createKey("search");
   private static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES = createKey("tools_and_utilities");
   private static final ResourceKey<CreativeModeTab> COMBAT = createKey("combat");
   private static final ResourceKey<CreativeModeTab> FOOD_AND_DRINKS = createKey("food_and_drinks");
   private static final ResourceKey<CreativeModeTab> INGREDIENTS = createKey("ingredients");
   private static final ResourceKey<CreativeModeTab> SPAWN_EGGS = createKey("spawn_eggs");
   private static final ResourceKey<CreativeModeTab> OP_BLOCKS = createKey("op_blocks");
   private static final ResourceKey<CreativeModeTab> INVENTORY = createKey("inventory");
   private static final Comparator<Holder<PaintingVariant>> PAINTING_COMPARATOR = Comparator.comparing(
      Holder::value, Comparator.comparingInt(PaintingVariant::area).thenComparing(PaintingVariant::width)
   );
   @Nullable
   private static CreativeModeTab.ItemDisplayParameters CACHED_PARAMETERS;

   private static void generateInstrumentTypes(
      CreativeModeTab.Output arg0_m82e8b418a7806fa2,
      HolderLookup<Instrument> arg1_m82e8b418a7806fa2,
      Item arg2_m82e8b418a7806fa2,
      TagKey<Instrument> arg3_m82e8b418a7806fa2,
      CreativeModeTab.TabVisibility arg4_m82e8b418a7806fa2
   ) {
      arg1_m82e8b418a7806fa2.get(arg3_m82e8b418a7806fa2)
         .ifPresent(
            arg3_m84d6e26fac013c9c -> arg3_m84d6e26fac013c9c.stream()
               .map(arg1_m57468b3f8017b07c -> InstrumentItem.create(arg2_m82e8b418a7806fa2, (Holder<Instrument>)arg1_m57468b3f8017b07c))
               .forEach(arg2_mbf1a1c5fea9b9edd -> arg0_m82e8b418a7806fa2.accept(arg2_mbf1a1c5fea9b9edd, arg4_m82e8b418a7806fa2))
         );
   }

   public static CreativeModeTab bootstrap(Registry<CreativeModeTab> arg0_mb05d291f87a7e569) {
      Registry.register(
         arg0_mb05d291f87a7e569,
         BUILDING_BLOCKS,
         CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup.buildingBlocks"))
            .icon(() -> new ItemStack(Blocks.BRICKS))
            .displayItems((arg0_m1c6c122d2caffafe, arg1_m1c6c122d2caffafe) -> {
               arg1_m1c6c122d2caffafe.accept(Items.OAK_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_OAK_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_OAK_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.OAK_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_SPRUCE_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_SPRUCE_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.SPRUCE_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_BIRCH_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_BIRCH_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.BIRCH_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_JUNGLE_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_JUNGLE_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.JUNGLE_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_ACACIA_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_ACACIA_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.ACACIA_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_DARK_OAK_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_DARK_OAK_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_OAK_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_MANGROVE_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_MANGROVE_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.MANGROVE_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_CHERRY_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_CHERRY_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.CHERRY_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_PALE_OAK_LOG);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_PALE_OAK_WOOD);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.PALE_OAK_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_BAMBOO_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_MOSAIC);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_MOSAIC_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_MOSAIC_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.BAMBOO_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_STEM);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_HYPHAE);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_CRIMSON_STEM);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_CRIMSON_HYPHAE);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.CRIMSON_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_STEM);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_HYPHAE);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_WARPED_STEM);
               arg1_m1c6c122d2caffafe.accept(Items.STRIPPED_WARPED_HYPHAE);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_PLANKS);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_FENCE_GATE);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.WARPED_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.STONE);
               arg1_m1c6c122d2caffafe.accept(Items.STONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.STONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.STONE_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.STONE_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.COBBLESTONE);
               arg1_m1c6c122d2caffafe.accept(Items.COBBLESTONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.COBBLESTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.COBBLESTONE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.MOSSY_COBBLESTONE);
               arg1_m1c6c122d2caffafe.accept(Items.MOSSY_COBBLESTONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.MOSSY_COBBLESTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.MOSSY_COBBLESTONE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_STONE);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_STONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.STONE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.CRACKED_STONE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.STONE_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.STONE_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.STONE_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_STONE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.MOSSY_STONE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.MOSSY_STONE_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.MOSSY_STONE_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.MOSSY_STONE_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.GRANITE);
               arg1_m1c6c122d2caffafe.accept(Items.GRANITE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.GRANITE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.GRANITE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_GRANITE);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_GRANITE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_GRANITE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.DIORITE);
               arg1_m1c6c122d2caffafe.accept(Items.DIORITE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.DIORITE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.DIORITE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_DIORITE);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_DIORITE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_DIORITE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.ANDESITE);
               arg1_m1c6c122d2caffafe.accept(Items.ANDESITE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.ANDESITE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.ANDESITE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_ANDESITE);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_ANDESITE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_ANDESITE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE);
               arg1_m1c6c122d2caffafe.accept(Items.COBBLED_DEEPSLATE);
               arg1_m1c6c122d2caffafe.accept(Items.COBBLED_DEEPSLATE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.COBBLED_DEEPSLATE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.COBBLED_DEEPSLATE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_DEEPSLATE);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_DEEPSLATE);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_DEEPSLATE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_DEEPSLATE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_DEEPSLATE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.CRACKED_DEEPSLATE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE_TILES);
               arg1_m1c6c122d2caffafe.accept(Items.CRACKED_DEEPSLATE_TILES);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE_TILE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE_TILE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.DEEPSLATE_TILE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.REINFORCED_DEEPSLATE);
               arg1_m1c6c122d2caffafe.accept(Items.TUFF);
               arg1_m1c6c122d2caffafe.accept(Items.TUFF_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.TUFF_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.TUFF_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_TUFF);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_TUFF);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_TUFF_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_TUFF_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_TUFF_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.TUFF_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.TUFF_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.TUFF_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.TUFF_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_TUFF_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.PACKED_MUD);
               arg1_m1c6c122d2caffafe.accept(Items.MUD_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.MUD_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.MUD_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.MUD_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.RESIN_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.RESIN_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.RESIN_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.RESIN_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_RESIN_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.SANDSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.SANDSTONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.SANDSTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.SANDSTONE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_SANDSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_SANDSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_SANDSTONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_SANDSTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.CUT_SANDSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.CUT_STANDSTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.RED_SANDSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.RED_SANDSTONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.RED_SANDSTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.RED_SANDSTONE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_RED_SANDSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_RED_SANDSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_RED_SANDSTONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_RED_SANDSTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.CUT_RED_SANDSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.CUT_RED_SANDSTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.SEA_LANTERN);
               arg1_m1c6c122d2caffafe.accept(Items.PRISMARINE);
               arg1_m1c6c122d2caffafe.accept(Items.PRISMARINE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.PRISMARINE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.PRISMARINE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.PRISMARINE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.PRISMARINE_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.PRISMARINE_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_PRISMARINE);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_PRISMARINE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.DARK_PRISMARINE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.NETHERRACK);
               arg1_m1c6c122d2caffafe.accept(Items.NETHER_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.CRACKED_NETHER_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.NETHER_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.NETHER_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.NETHER_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.NETHER_BRICK_FENCE);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_NETHER_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.RED_NETHER_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.RED_NETHER_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.RED_NETHER_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.RED_NETHER_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.BASALT);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_BASALT);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BASALT);
               arg1_m1c6c122d2caffafe.accept(Items.BLACKSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.GILDED_BLACKSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.BLACKSTONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.BLACKSTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.BLACKSTONE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_POLISHED_BLACKSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_BUTTON);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.CRACKED_POLISHED_BLACKSTONE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.POLISHED_BLACKSTONE_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.END_STONE);
               arg1_m1c6c122d2caffafe.accept(Items.END_STONE_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.END_STONE_BRICK_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.END_STONE_BRICK_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.END_STONE_BRICK_WALL);
               arg1_m1c6c122d2caffafe.accept(Items.PURPUR_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.PURPUR_PILLAR);
               arg1_m1c6c122d2caffafe.accept(Items.PURPUR_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.PURPUR_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.COAL_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.IRON_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.IRON_BARS);
               arg1_m1c6c122d2caffafe.accept(Items.IRON_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.IRON_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.HEAVY_WEIGHTED_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.CHAIN);
               arg1_m1c6c122d2caffafe.accept(Items.GOLD_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.LIGHT_WEIGHTED_PRESSURE_PLATE);
               arg1_m1c6c122d2caffafe.accept(Items.REDSTONE_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.EMERALD_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.LAPIS_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.DIAMOND_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.NETHERITE_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.QUARTZ_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.QUARTZ_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.QUARTZ_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_QUARTZ_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.QUARTZ_BRICKS);
               arg1_m1c6c122d2caffafe.accept(Items.QUARTZ_PILLAR);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_QUARTZ);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_QUARTZ_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.SMOOTH_QUARTZ_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.AMETHYST_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.COPPER_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.CHISELED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.COPPER_GRATE);
               arg1_m1c6c122d2caffafe.accept(Items.CUT_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.CUT_COPPER_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.CUT_COPPER_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.COPPER_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.COPPER_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.COPPER_BULB);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_CHISELED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_COPPER_GRATE);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_CUT_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_CUT_COPPER_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_CUT_COPPER_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_COPPER_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_COPPER_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.EXPOSED_COPPER_BULB);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_CHISELED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_COPPER_GRATE);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_CUT_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_CUT_COPPER_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_CUT_COPPER_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_COPPER_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_COPPER_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WEATHERED_COPPER_BULB);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_CHISELED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_COPPER_GRATE);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_CUT_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_CUT_COPPER_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_CUT_COPPER_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_COPPER_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_COPPER_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.OXIDIZED_COPPER_BULB);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_COPPER_BLOCK);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_CHISELED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_COPPER_GRATE);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_CUT_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_CUT_COPPER_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_CUT_COPPER_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_COPPER_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_COPPER_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_COPPER_BULB);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_CHISELED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_COPPER_GRATE);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_CUT_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_CUT_COPPER_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_CUT_COPPER_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_COPPER_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_COPPER_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_EXPOSED_COPPER_BULB);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_CHISELED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_COPPER_GRATE);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_CUT_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_CUT_COPPER_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_CUT_COPPER_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_COPPER_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_COPPER_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_WEATHERED_COPPER_BULB);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_CHISELED_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_COPPER_GRATE);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_CUT_COPPER);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_CUT_COPPER_STAIRS);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_CUT_COPPER_SLAB);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_COPPER_DOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_COPPER_TRAPDOOR);
               arg1_m1c6c122d2caffafe.accept(Items.WAXED_OXIDIZED_COPPER_BULB);
            })
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         COLORED_BLOCKS,
         CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1)
            .title(Component.translatable("itemGroup.coloredBlocks"))
            .icon(() -> new ItemStack(Blocks.CYAN_WOOL))
            .displayItems((arg0_m3cec81533318f5fc, arg1_m3cec81533318f5fc) -> {
               arg1_m3cec81533318f5fc.accept(Items.WHITE_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.RED_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.LIME_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.PINK_WOOL);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.RED_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.LIME_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.PINK_CARPET);
               arg1_m3cec81533318f5fc.accept(Items.TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.RED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.LIME_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.PINK_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.RED_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.LIME_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.PINK_CONCRETE);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.RED_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.LIME_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.PINK_CONCRETE_POWDER);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.RED_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.LIME_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.PINK_GLAZED_TERRACOTTA);
               arg1_m3cec81533318f5fc.accept(Items.GLASS);
               arg1_m3cec81533318f5fc.accept(Items.TINTED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.RED_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.LIME_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.PINK_STAINED_GLASS);
               arg1_m3cec81533318f5fc.accept(Items.GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.RED_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.LIME_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.PINK_STAINED_GLASS_PANE);
               arg1_m3cec81533318f5fc.accept(Items.SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.RED_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.LIME_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.PINK_SHULKER_BOX);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_BED);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_BED);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_BED);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_BED);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_BED);
               arg1_m3cec81533318f5fc.accept(Items.RED_BED);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_BED);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_BED);
               arg1_m3cec81533318f5fc.accept(Items.LIME_BED);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_BED);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_BED);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_BED);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_BED);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_BED);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_BED);
               arg1_m3cec81533318f5fc.accept(Items.PINK_BED);
               arg1_m3cec81533318f5fc.accept(Items.CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.RED_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.LIME_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.PINK_CANDLE);
               arg1_m3cec81533318f5fc.accept(Items.WHITE_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_GRAY_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.GRAY_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.BLACK_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.BROWN_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.RED_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.ORANGE_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.YELLOW_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.LIME_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.GREEN_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.CYAN_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.LIGHT_BLUE_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.BLUE_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.PURPLE_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.MAGENTA_BANNER);
               arg1_m3cec81533318f5fc.accept(Items.PINK_BANNER);
            })
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         NATURAL_BLOCKS,
         CreativeModeTab.builder(CreativeModeTab.Row.TOP, 2)
            .title(Component.translatable("itemGroup.natural"))
            .icon(() -> new ItemStack(Blocks.GRASS_BLOCK))
            .displayItems((arg0_m676a2d95f9da05cd, arg1_m676a2d95f9da05cd) -> {
               arg1_m676a2d95f9da05cd.accept(Items.GRASS_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.PODZOL);
               arg1_m676a2d95f9da05cd.accept(Items.MYCELIUM);
               arg1_m676a2d95f9da05cd.accept(Items.DIRT_PATH);
               arg1_m676a2d95f9da05cd.accept(Items.DIRT);
               arg1_m676a2d95f9da05cd.accept(Items.COARSE_DIRT);
               arg1_m676a2d95f9da05cd.accept(Items.ROOTED_DIRT);
               arg1_m676a2d95f9da05cd.accept(Items.FARMLAND);
               arg1_m676a2d95f9da05cd.accept(Items.MUD);
               arg1_m676a2d95f9da05cd.accept(Items.CLAY);
               arg1_m676a2d95f9da05cd.accept(Items.GRAVEL);
               arg1_m676a2d95f9da05cd.accept(Items.SAND);
               arg1_m676a2d95f9da05cd.accept(Items.SANDSTONE);
               arg1_m676a2d95f9da05cd.accept(Items.RED_SAND);
               arg1_m676a2d95f9da05cd.accept(Items.RED_SANDSTONE);
               arg1_m676a2d95f9da05cd.accept(Items.ICE);
               arg1_m676a2d95f9da05cd.accept(Items.PACKED_ICE);
               arg1_m676a2d95f9da05cd.accept(Items.BLUE_ICE);
               arg1_m676a2d95f9da05cd.accept(Items.SNOW_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.SNOW);
               arg1_m676a2d95f9da05cd.accept(Items.MOSS_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.MOSS_CARPET);
               arg1_m676a2d95f9da05cd.accept(Items.PALE_MOSS_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.PALE_MOSS_CARPET);
               arg1_m676a2d95f9da05cd.accept(Items.PALE_HANGING_MOSS);
               arg1_m676a2d95f9da05cd.accept(Items.STONE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE);
               arg1_m676a2d95f9da05cd.accept(Items.GRANITE);
               arg1_m676a2d95f9da05cd.accept(Items.DIORITE);
               arg1_m676a2d95f9da05cd.accept(Items.ANDESITE);
               arg1_m676a2d95f9da05cd.accept(Items.CALCITE);
               arg1_m676a2d95f9da05cd.accept(Items.TUFF);
               arg1_m676a2d95f9da05cd.accept(Items.DRIPSTONE_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.POINTED_DRIPSTONE);
               arg1_m676a2d95f9da05cd.accept(Items.PRISMARINE);
               arg1_m676a2d95f9da05cd.accept(Items.MAGMA_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.OBSIDIAN);
               arg1_m676a2d95f9da05cd.accept(Items.CRYING_OBSIDIAN);
               arg1_m676a2d95f9da05cd.accept(Items.NETHERRACK);
               arg1_m676a2d95f9da05cd.accept(Items.CRIMSON_NYLIUM);
               arg1_m676a2d95f9da05cd.accept(Items.WARPED_NYLIUM);
               arg1_m676a2d95f9da05cd.accept(Items.SOUL_SAND);
               arg1_m676a2d95f9da05cd.accept(Items.SOUL_SOIL);
               arg1_m676a2d95f9da05cd.accept(Items.BONE_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.BLACKSTONE);
               arg1_m676a2d95f9da05cd.accept(Items.BASALT);
               arg1_m676a2d95f9da05cd.accept(Items.SMOOTH_BASALT);
               arg1_m676a2d95f9da05cd.accept(Items.END_STONE);
               arg1_m676a2d95f9da05cd.accept(Items.COAL_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE_COAL_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.IRON_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE_IRON_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.COPPER_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE_COPPER_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.GOLD_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE_GOLD_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.REDSTONE_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE_REDSTONE_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.EMERALD_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE_EMERALD_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.LAPIS_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE_LAPIS_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DIAMOND_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.DEEPSLATE_DIAMOND_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.NETHER_GOLD_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.NETHER_QUARTZ_ORE);
               arg1_m676a2d95f9da05cd.accept(Items.ANCIENT_DEBRIS);
               arg1_m676a2d95f9da05cd.accept(Items.RAW_IRON_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.RAW_COPPER_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.RAW_GOLD_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.GLOWSTONE);
               arg1_m676a2d95f9da05cd.accept(Items.AMETHYST_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.BUDDING_AMETHYST);
               arg1_m676a2d95f9da05cd.accept(Items.SMALL_AMETHYST_BUD);
               arg1_m676a2d95f9da05cd.accept(Items.MEDIUM_AMETHYST_BUD);
               arg1_m676a2d95f9da05cd.accept(Items.LARGE_AMETHYST_BUD);
               arg1_m676a2d95f9da05cd.accept(Items.AMETHYST_CLUSTER);
               arg1_m676a2d95f9da05cd.accept(Items.OAK_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.SPRUCE_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.BIRCH_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.JUNGLE_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.ACACIA_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.DARK_OAK_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.MANGROVE_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.MANGROVE_ROOTS);
               arg1_m676a2d95f9da05cd.accept(Items.MUDDY_MANGROVE_ROOTS);
               arg1_m676a2d95f9da05cd.accept(Items.CHERRY_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.PALE_OAK_LOG);
               arg1_m676a2d95f9da05cd.accept(Items.MUSHROOM_STEM);
               arg1_m676a2d95f9da05cd.accept(Items.CRIMSON_STEM);
               arg1_m676a2d95f9da05cd.accept(Items.WARPED_STEM);
               arg1_m676a2d95f9da05cd.accept(Items.OAK_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.SPRUCE_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.BIRCH_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.JUNGLE_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.ACACIA_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.DARK_OAK_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.MANGROVE_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.CHERRY_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.PALE_OAK_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.AZALEA_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.FLOWERING_AZALEA_LEAVES);
               arg1_m676a2d95f9da05cd.accept(Items.BROWN_MUSHROOM_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.RED_MUSHROOM_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.NETHER_WART_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.WARPED_WART_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.SHROOMLIGHT);
               arg1_m676a2d95f9da05cd.accept(Items.OAK_SAPLING);
               arg1_m676a2d95f9da05cd.accept(Items.SPRUCE_SAPLING);
               arg1_m676a2d95f9da05cd.accept(Items.BIRCH_SAPLING);
               arg1_m676a2d95f9da05cd.accept(Items.JUNGLE_SAPLING);
               arg1_m676a2d95f9da05cd.accept(Items.ACACIA_SAPLING);
               arg1_m676a2d95f9da05cd.accept(Items.DARK_OAK_SAPLING);
               arg1_m676a2d95f9da05cd.accept(Items.MANGROVE_PROPAGULE);
               arg1_m676a2d95f9da05cd.accept(Items.CHERRY_SAPLING);
               arg1_m676a2d95f9da05cd.accept(Items.PALE_OAK_SAPLING);
               arg1_m676a2d95f9da05cd.accept(Items.AZALEA);
               arg1_m676a2d95f9da05cd.accept(Items.FLOWERING_AZALEA);
               arg1_m676a2d95f9da05cd.accept(Items.BROWN_MUSHROOM);
               arg1_m676a2d95f9da05cd.accept(Items.RED_MUSHROOM);
               arg1_m676a2d95f9da05cd.accept(Items.CRIMSON_FUNGUS);
               arg1_m676a2d95f9da05cd.accept(Items.WARPED_FUNGUS);
               arg1_m676a2d95f9da05cd.accept(Items.SHORT_GRASS);
               arg1_m676a2d95f9da05cd.accept(Items.FERN);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_BUSH);
               arg1_m676a2d95f9da05cd.accept(Items.DANDELION);
               arg1_m676a2d95f9da05cd.accept(Items.POPPY);
               arg1_m676a2d95f9da05cd.accept(Items.BLUE_ORCHID);
               arg1_m676a2d95f9da05cd.accept(Items.ALLIUM);
               arg1_m676a2d95f9da05cd.accept(Items.AZURE_BLUET);
               arg1_m676a2d95f9da05cd.accept(Items.RED_TULIP);
               arg1_m676a2d95f9da05cd.accept(Items.ORANGE_TULIP);
               arg1_m676a2d95f9da05cd.accept(Items.WHITE_TULIP);
               arg1_m676a2d95f9da05cd.accept(Items.PINK_TULIP);
               arg1_m676a2d95f9da05cd.accept(Items.OXEYE_DAISY);
               arg1_m676a2d95f9da05cd.accept(Items.CORNFLOWER);
               arg1_m676a2d95f9da05cd.accept(Items.LILY_OF_THE_VALLEY);
               arg1_m676a2d95f9da05cd.accept(Items.TORCHFLOWER);
               arg1_m676a2d95f9da05cd.accept(Items.CLOSED_EYEBLOSSOM);
               arg1_m676a2d95f9da05cd.accept(Items.OPEN_EYEBLOSSOM);
               arg1_m676a2d95f9da05cd.accept(Items.WITHER_ROSE);
               arg1_m676a2d95f9da05cd.accept(Items.PINK_PETALS);
               arg1_m676a2d95f9da05cd.accept(Items.SPORE_BLOSSOM);
               arg1_m676a2d95f9da05cd.accept(Items.BAMBOO);
               arg1_m676a2d95f9da05cd.accept(Items.SUGAR_CANE);
               arg1_m676a2d95f9da05cd.accept(Items.CACTUS);
               arg1_m676a2d95f9da05cd.accept(Items.CRIMSON_ROOTS);
               arg1_m676a2d95f9da05cd.accept(Items.WARPED_ROOTS);
               arg1_m676a2d95f9da05cd.accept(Items.NETHER_SPROUTS);
               arg1_m676a2d95f9da05cd.accept(Items.WEEPING_VINES);
               arg1_m676a2d95f9da05cd.accept(Items.TWISTING_VINES);
               arg1_m676a2d95f9da05cd.accept(Items.VINE);
               arg1_m676a2d95f9da05cd.accept(Items.TALL_GRASS);
               arg1_m676a2d95f9da05cd.accept(Items.LARGE_FERN);
               arg1_m676a2d95f9da05cd.accept(Items.SUNFLOWER);
               arg1_m676a2d95f9da05cd.accept(Items.LILAC);
               arg1_m676a2d95f9da05cd.accept(Items.ROSE_BUSH);
               arg1_m676a2d95f9da05cd.accept(Items.PEONY);
               arg1_m676a2d95f9da05cd.accept(Items.PITCHER_PLANT);
               arg1_m676a2d95f9da05cd.accept(Items.BIG_DRIPLEAF);
               arg1_m676a2d95f9da05cd.accept(Items.SMALL_DRIPLEAF);
               arg1_m676a2d95f9da05cd.accept(Items.CHORUS_PLANT);
               arg1_m676a2d95f9da05cd.accept(Items.CHORUS_FLOWER);
               arg1_m676a2d95f9da05cd.accept(Items.GLOW_LICHEN);
               arg1_m676a2d95f9da05cd.accept(Items.HANGING_ROOTS);
               arg1_m676a2d95f9da05cd.accept(Items.FROGSPAWN);
               arg1_m676a2d95f9da05cd.accept(Items.TURTLE_EGG);
               arg1_m676a2d95f9da05cd.accept(Items.SNIFFER_EGG);
               arg1_m676a2d95f9da05cd.accept(Items.WHEAT_SEEDS);
               arg1_m676a2d95f9da05cd.accept(Items.COCOA_BEANS);
               arg1_m676a2d95f9da05cd.accept(Items.PUMPKIN_SEEDS);
               arg1_m676a2d95f9da05cd.accept(Items.MELON_SEEDS);
               arg1_m676a2d95f9da05cd.accept(Items.BEETROOT_SEEDS);
               arg1_m676a2d95f9da05cd.accept(Items.TORCHFLOWER_SEEDS);
               arg1_m676a2d95f9da05cd.accept(Items.PITCHER_POD);
               arg1_m676a2d95f9da05cd.accept(Items.GLOW_BERRIES);
               arg1_m676a2d95f9da05cd.accept(Items.SWEET_BERRIES);
               arg1_m676a2d95f9da05cd.accept(Items.NETHER_WART);
               arg1_m676a2d95f9da05cd.accept(Items.LILY_PAD);
               arg1_m676a2d95f9da05cd.accept(Items.SEAGRASS);
               arg1_m676a2d95f9da05cd.accept(Items.SEA_PICKLE);
               arg1_m676a2d95f9da05cd.accept(Items.KELP);
               arg1_m676a2d95f9da05cd.accept(Items.DRIED_KELP_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.TUBE_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.BRAIN_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.BUBBLE_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.FIRE_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.HORN_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_TUBE_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_BRAIN_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_BUBBLE_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_FIRE_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_HORN_CORAL_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.TUBE_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.BRAIN_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.BUBBLE_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.FIRE_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.HORN_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_TUBE_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_BRAIN_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_BUBBLE_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_FIRE_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_HORN_CORAL);
               arg1_m676a2d95f9da05cd.accept(Items.TUBE_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.BRAIN_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.BUBBLE_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.FIRE_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.HORN_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_TUBE_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_BRAIN_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_BUBBLE_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_FIRE_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.DEAD_HORN_CORAL_FAN);
               arg1_m676a2d95f9da05cd.accept(Items.SPONGE);
               arg1_m676a2d95f9da05cd.accept(Items.WET_SPONGE);
               arg1_m676a2d95f9da05cd.accept(Items.MELON);
               arg1_m676a2d95f9da05cd.accept(Items.PUMPKIN);
               arg1_m676a2d95f9da05cd.accept(Items.CARVED_PUMPKIN);
               arg1_m676a2d95f9da05cd.accept(Items.JACK_O_LANTERN);
               arg1_m676a2d95f9da05cd.accept(Items.HAY_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.BEE_NEST);
               arg1_m676a2d95f9da05cd.accept(Items.HONEYCOMB_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.SLIME_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.HONEY_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.RESIN_BLOCK);
               arg1_m676a2d95f9da05cd.accept(Items.OCHRE_FROGLIGHT);
               arg1_m676a2d95f9da05cd.accept(Items.VERDANT_FROGLIGHT);
               arg1_m676a2d95f9da05cd.accept(Items.PEARLESCENT_FROGLIGHT);
               arg1_m676a2d95f9da05cd.accept(Items.SCULK);
               arg1_m676a2d95f9da05cd.accept(Items.SCULK_VEIN);
               arg1_m676a2d95f9da05cd.accept(Items.SCULK_CATALYST);
               arg1_m676a2d95f9da05cd.accept(Items.SCULK_SHRIEKER);
               arg1_m676a2d95f9da05cd.accept(Items.SCULK_SENSOR);
               arg1_m676a2d95f9da05cd.accept(Items.COBWEB);
               arg1_m676a2d95f9da05cd.accept(Items.BEDROCK);
            })
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         FUNCTIONAL_BLOCKS,
         CreativeModeTab.builder(CreativeModeTab.Row.TOP, 3)
            .title(Component.translatable("itemGroup.functional"))
            .icon(() -> new ItemStack(Items.OAK_SIGN))
            .displayItems(
               (arg0_me8dae88d7fb4234d, arg1_me8dae88d7fb4234d) -> {
                  arg1_me8dae88d7fb4234d.accept(Items.TORCH);
                  arg1_me8dae88d7fb4234d.accept(Items.SOUL_TORCH);
                  arg1_me8dae88d7fb4234d.accept(Items.REDSTONE_TORCH);
                  arg1_me8dae88d7fb4234d.accept(Items.LANTERN);
                  arg1_me8dae88d7fb4234d.accept(Items.SOUL_LANTERN);
                  arg1_me8dae88d7fb4234d.accept(Items.CHAIN);
                  arg1_me8dae88d7fb4234d.accept(Items.END_ROD);
                  arg1_me8dae88d7fb4234d.accept(Items.SEA_LANTERN);
                  arg1_me8dae88d7fb4234d.accept(Items.REDSTONE_LAMP);
                  arg1_me8dae88d7fb4234d.accept(Items.COPPER_BULB);
                  arg1_me8dae88d7fb4234d.accept(Items.EXPOSED_COPPER_BULB);
                  arg1_me8dae88d7fb4234d.accept(Items.WEATHERED_COPPER_BULB);
                  arg1_me8dae88d7fb4234d.accept(Items.OXIDIZED_COPPER_BULB);
                  arg1_me8dae88d7fb4234d.accept(Items.WAXED_COPPER_BULB);
                  arg1_me8dae88d7fb4234d.accept(Items.WAXED_EXPOSED_COPPER_BULB);
                  arg1_me8dae88d7fb4234d.accept(Items.WAXED_WEATHERED_COPPER_BULB);
                  arg1_me8dae88d7fb4234d.accept(Items.WAXED_OXIDIZED_COPPER_BULB);
                  arg1_me8dae88d7fb4234d.accept(Items.GLOWSTONE);
                  arg1_me8dae88d7fb4234d.accept(Items.SHROOMLIGHT);
                  arg1_me8dae88d7fb4234d.accept(Items.OCHRE_FROGLIGHT);
                  arg1_me8dae88d7fb4234d.accept(Items.VERDANT_FROGLIGHT);
                  arg1_me8dae88d7fb4234d.accept(Items.PEARLESCENT_FROGLIGHT);
                  arg1_me8dae88d7fb4234d.accept(Items.CRYING_OBSIDIAN);
                  arg1_me8dae88d7fb4234d.accept(Items.GLOW_LICHEN);
                  arg1_me8dae88d7fb4234d.accept(Items.MAGMA_BLOCK);
                  arg1_me8dae88d7fb4234d.accept(Items.CRAFTING_TABLE);
                  arg1_me8dae88d7fb4234d.accept(Items.STONECUTTER);
                  arg1_me8dae88d7fb4234d.accept(Items.CARTOGRAPHY_TABLE);
                  arg1_me8dae88d7fb4234d.accept(Items.FLETCHING_TABLE);
                  arg1_me8dae88d7fb4234d.accept(Items.SMITHING_TABLE);
                  arg1_me8dae88d7fb4234d.accept(Items.GRINDSTONE);
                  arg1_me8dae88d7fb4234d.accept(Items.LOOM);
                  arg1_me8dae88d7fb4234d.accept(Items.FURNACE);
                  arg1_me8dae88d7fb4234d.accept(Items.SMOKER);
                  arg1_me8dae88d7fb4234d.accept(Items.BLAST_FURNACE);
                  arg1_me8dae88d7fb4234d.accept(Items.CAMPFIRE);
                  arg1_me8dae88d7fb4234d.accept(Items.SOUL_CAMPFIRE);
                  arg1_me8dae88d7fb4234d.accept(Items.ANVIL);
                  arg1_me8dae88d7fb4234d.accept(Items.CHIPPED_ANVIL);
                  arg1_me8dae88d7fb4234d.accept(Items.DAMAGED_ANVIL);
                  arg1_me8dae88d7fb4234d.accept(Items.COMPOSTER);
                  arg1_me8dae88d7fb4234d.accept(Items.NOTE_BLOCK);
                  arg1_me8dae88d7fb4234d.accept(Items.JUKEBOX);
                  arg1_me8dae88d7fb4234d.accept(Items.ENCHANTING_TABLE);
                  arg1_me8dae88d7fb4234d.accept(Items.END_CRYSTAL);
                  arg1_me8dae88d7fb4234d.accept(Items.BREWING_STAND);
                  arg1_me8dae88d7fb4234d.accept(Items.CAULDRON);
                  arg1_me8dae88d7fb4234d.accept(Items.BELL);
                  arg1_me8dae88d7fb4234d.accept(Items.BEACON);
                  arg1_me8dae88d7fb4234d.accept(Items.CONDUIT);
                  arg1_me8dae88d7fb4234d.accept(Items.LODESTONE);
                  arg1_me8dae88d7fb4234d.accept(Items.LADDER);
                  arg1_me8dae88d7fb4234d.accept(Items.SCAFFOLDING);
                  arg1_me8dae88d7fb4234d.accept(Items.BEE_NEST);
                  arg1_me8dae88d7fb4234d.accept(Items.BEEHIVE);
                  arg1_me8dae88d7fb4234d.accept(Items.SUSPICIOUS_SAND);
                  arg1_me8dae88d7fb4234d.accept(Items.SUSPICIOUS_GRAVEL);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHTNING_ROD);
                  arg1_me8dae88d7fb4234d.accept(Items.FLOWER_POT);
                  arg1_me8dae88d7fb4234d.accept(Items.DECORATED_POT);
                  arg1_me8dae88d7fb4234d.accept(Items.ARMOR_STAND);
                  arg1_me8dae88d7fb4234d.accept(Items.ITEM_FRAME);
                  arg1_me8dae88d7fb4234d.accept(Items.GLOW_ITEM_FRAME);
                  arg1_me8dae88d7fb4234d.accept(Items.PAINTING);
                  arg0_me8dae88d7fb4234d.holders()
                     .lookup(Registries.PAINTING_VARIANT)
                     .ifPresent(
                        arg2_m36b1871bdff40ee7 -> generatePresetPaintings(
                           arg1_me8dae88d7fb4234d,
                           arg0_me8dae88d7fb4234d.holders(),
                           (HolderLookup.RegistryLookup<PaintingVariant>)arg2_m36b1871bdff40ee7,
                           arg0_m024430609fb2b916 -> arg0_m024430609fb2b916.is(PaintingVariantTags.PLACEABLE),
                           CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
                        )
                     );
                  arg1_me8dae88d7fb4234d.accept(Items.BOOKSHELF);
                  arg1_me8dae88d7fb4234d.accept(Items.CHISELED_BOOKSHELF);
                  arg1_me8dae88d7fb4234d.accept(Items.LECTERN);
                  arg1_me8dae88d7fb4234d.accept(Items.TINTED_GLASS);
                  arg1_me8dae88d7fb4234d.accept(Items.OAK_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.OAK_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.SPRUCE_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.SPRUCE_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.BIRCH_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.BIRCH_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.JUNGLE_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.JUNGLE_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.ACACIA_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.ACACIA_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.DARK_OAK_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.DARK_OAK_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.MANGROVE_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.MANGROVE_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.CHERRY_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.CHERRY_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.PALE_OAK_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.PALE_OAK_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.BAMBOO_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.BAMBOO_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.CRIMSON_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.CRIMSON_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.WARPED_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.WARPED_HANGING_SIGN);
                  arg1_me8dae88d7fb4234d.accept(Items.CHEST);
                  arg1_me8dae88d7fb4234d.accept(Items.BARREL);
                  arg1_me8dae88d7fb4234d.accept(Items.ENDER_CHEST);
                  arg1_me8dae88d7fb4234d.accept(Items.SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.WHITE_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHT_GRAY_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.GRAY_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.BLACK_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.BROWN_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.RED_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.ORANGE_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.YELLOW_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.LIME_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.GREEN_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.CYAN_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHT_BLUE_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.BLUE_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.PURPLE_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.MAGENTA_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.PINK_SHULKER_BOX);
                  arg1_me8dae88d7fb4234d.accept(Items.RESPAWN_ANCHOR);
                  arg1_me8dae88d7fb4234d.accept(Items.WHITE_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHT_GRAY_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.GRAY_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.BLACK_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.BROWN_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.RED_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.ORANGE_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.YELLOW_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.LIME_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.GREEN_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.CYAN_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHT_BLUE_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.BLUE_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.PURPLE_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.MAGENTA_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.PINK_BED);
                  arg1_me8dae88d7fb4234d.accept(Items.CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.WHITE_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHT_GRAY_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.GRAY_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.BLACK_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.BROWN_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.RED_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.ORANGE_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.YELLOW_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.LIME_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.GREEN_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.CYAN_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHT_BLUE_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.BLUE_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.PURPLE_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.MAGENTA_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.PINK_CANDLE);
                  arg1_me8dae88d7fb4234d.accept(Items.WHITE_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHT_GRAY_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.GRAY_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.BLACK_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.BROWN_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.RED_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.ORANGE_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.YELLOW_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.LIME_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.GREEN_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.CYAN_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.LIGHT_BLUE_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.BLUE_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.PURPLE_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.MAGENTA_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Items.PINK_BANNER);
                  arg1_me8dae88d7fb4234d.accept(Raid.getOminousBannerInstance(arg0_me8dae88d7fb4234d.holders().lookupOrThrow(Registries.BANNER_PATTERN)));
                  arg1_me8dae88d7fb4234d.accept(Items.SKELETON_SKULL);
                  arg1_me8dae88d7fb4234d.accept(Items.WITHER_SKELETON_SKULL);
                  arg1_me8dae88d7fb4234d.accept(Items.PLAYER_HEAD);
                  arg1_me8dae88d7fb4234d.accept(Items.ZOMBIE_HEAD);
                  arg1_me8dae88d7fb4234d.accept(Items.CREEPER_HEAD);
                  arg1_me8dae88d7fb4234d.accept(Items.PIGLIN_HEAD);
                  arg1_me8dae88d7fb4234d.accept(Items.DRAGON_HEAD);
                  arg1_me8dae88d7fb4234d.accept(Items.DRAGON_EGG);
                  arg1_me8dae88d7fb4234d.accept(Items.END_PORTAL_FRAME);
                  arg1_me8dae88d7fb4234d.accept(Items.ENDER_EYE);
                  arg1_me8dae88d7fb4234d.accept(Items.VAULT);
                  arg1_me8dae88d7fb4234d.accept(Items.INFESTED_STONE);
                  arg1_me8dae88d7fb4234d.accept(Items.INFESTED_COBBLESTONE);
                  arg1_me8dae88d7fb4234d.accept(Items.INFESTED_STONE_BRICKS);
                  arg1_me8dae88d7fb4234d.accept(Items.INFESTED_MOSSY_STONE_BRICKS);
                  arg1_me8dae88d7fb4234d.accept(Items.INFESTED_CRACKED_STONE_BRICKS);
                  arg1_me8dae88d7fb4234d.accept(Items.INFESTED_CHISELED_STONE_BRICKS);
                  arg1_me8dae88d7fb4234d.accept(Items.INFESTED_DEEPSLATE);
               }
            )
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         REDSTONE_BLOCKS,
         CreativeModeTab.builder(CreativeModeTab.Row.TOP, 4)
            .title(Component.translatable("itemGroup.redstone"))
            .icon(() -> new ItemStack(Items.REDSTONE))
            .displayItems((arg0_ma335da68019271b0, arg1_ma335da68019271b0) -> {
               arg1_ma335da68019271b0.accept(Items.REDSTONE);
               arg1_ma335da68019271b0.accept(Items.REDSTONE_TORCH);
               arg1_ma335da68019271b0.accept(Items.REDSTONE_BLOCK);
               arg1_ma335da68019271b0.accept(Items.REPEATER);
               arg1_ma335da68019271b0.accept(Items.COMPARATOR);
               arg1_ma335da68019271b0.accept(Items.TARGET);
               arg1_ma335da68019271b0.accept(Items.WAXED_COPPER_BULB);
               arg1_ma335da68019271b0.accept(Items.WAXED_EXPOSED_COPPER_BULB);
               arg1_ma335da68019271b0.accept(Items.WAXED_WEATHERED_COPPER_BULB);
               arg1_ma335da68019271b0.accept(Items.WAXED_OXIDIZED_COPPER_BULB);
               arg1_ma335da68019271b0.accept(Items.LEVER);
               arg1_ma335da68019271b0.accept(Items.OAK_BUTTON);
               arg1_ma335da68019271b0.accept(Items.STONE_BUTTON);
               arg1_ma335da68019271b0.accept(Items.OAK_PRESSURE_PLATE);
               arg1_ma335da68019271b0.accept(Items.STONE_PRESSURE_PLATE);
               arg1_ma335da68019271b0.accept(Items.LIGHT_WEIGHTED_PRESSURE_PLATE);
               arg1_ma335da68019271b0.accept(Items.HEAVY_WEIGHTED_PRESSURE_PLATE);
               arg1_ma335da68019271b0.accept(Items.SCULK_SENSOR);
               arg1_ma335da68019271b0.accept(Items.CALIBRATED_SCULK_SENSOR);
               arg1_ma335da68019271b0.accept(Items.SCULK_SHRIEKER);
               arg1_ma335da68019271b0.accept(Items.AMETHYST_BLOCK);
               arg1_ma335da68019271b0.accept(Items.WHITE_WOOL);
               arg1_ma335da68019271b0.accept(Items.TRIPWIRE_HOOK);
               arg1_ma335da68019271b0.accept(Items.STRING);
               arg1_ma335da68019271b0.accept(Items.LECTERN);
               arg1_ma335da68019271b0.accept(Items.DAYLIGHT_DETECTOR);
               arg1_ma335da68019271b0.accept(Items.LIGHTNING_ROD);
               arg1_ma335da68019271b0.accept(Items.PISTON);
               arg1_ma335da68019271b0.accept(Items.STICKY_PISTON);
               arg1_ma335da68019271b0.accept(Items.SLIME_BLOCK);
               arg1_ma335da68019271b0.accept(Items.HONEY_BLOCK);
               arg1_ma335da68019271b0.accept(Items.DISPENSER);
               arg1_ma335da68019271b0.accept(Items.DROPPER);
               arg1_ma335da68019271b0.accept(Items.CRAFTER);
               arg1_ma335da68019271b0.accept(Items.HOPPER);
               arg1_ma335da68019271b0.accept(Items.CHEST);
               arg1_ma335da68019271b0.accept(Items.BARREL);
               arg1_ma335da68019271b0.accept(Items.CHISELED_BOOKSHELF);
               arg1_ma335da68019271b0.accept(Items.FURNACE);
               arg1_ma335da68019271b0.accept(Items.TRAPPED_CHEST);
               arg1_ma335da68019271b0.accept(Items.JUKEBOX);
               arg1_ma335da68019271b0.accept(Items.DECORATED_POT);
               arg1_ma335da68019271b0.accept(Items.OBSERVER);
               arg1_ma335da68019271b0.accept(Items.NOTE_BLOCK);
               arg1_ma335da68019271b0.accept(Items.COMPOSTER);
               arg1_ma335da68019271b0.accept(Items.CAULDRON);
               arg1_ma335da68019271b0.accept(Items.RAIL);
               arg1_ma335da68019271b0.accept(Items.POWERED_RAIL);
               arg1_ma335da68019271b0.accept(Items.DETECTOR_RAIL);
               arg1_ma335da68019271b0.accept(Items.ACTIVATOR_RAIL);
               arg1_ma335da68019271b0.accept(Items.MINECART);
               arg1_ma335da68019271b0.accept(Items.HOPPER_MINECART);
               arg1_ma335da68019271b0.accept(Items.CHEST_MINECART);
               arg1_ma335da68019271b0.accept(Items.FURNACE_MINECART);
               arg1_ma335da68019271b0.accept(Items.TNT_MINECART);
               arg1_ma335da68019271b0.accept(Items.OAK_CHEST_BOAT);
               arg1_ma335da68019271b0.accept(Items.BAMBOO_CHEST_RAFT);
               arg1_ma335da68019271b0.accept(Items.OAK_DOOR);
               arg1_ma335da68019271b0.accept(Items.IRON_DOOR);
               arg1_ma335da68019271b0.accept(Items.OAK_FENCE_GATE);
               arg1_ma335da68019271b0.accept(Items.OAK_TRAPDOOR);
               arg1_ma335da68019271b0.accept(Items.IRON_TRAPDOOR);
               arg1_ma335da68019271b0.accept(Items.TNT);
               arg1_ma335da68019271b0.accept(Items.REDSTONE_LAMP);
               arg1_ma335da68019271b0.accept(Items.BELL);
               arg1_ma335da68019271b0.accept(Items.BIG_DRIPLEAF);
               arg1_ma335da68019271b0.accept(Items.ARMOR_STAND);
               arg1_ma335da68019271b0.accept(Items.REDSTONE_ORE);
            })
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         HOTBAR,
         CreativeModeTab.builder(CreativeModeTab.Row.TOP, 5)
            .title(Component.translatable("itemGroup.hotbar"))
            .icon(() -> new ItemStack(Blocks.BOOKSHELF))
            .alignedRight()
            .type(CreativeModeTab.Type.HOTBAR)
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         SEARCH,
         CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6)
            .title(Component.translatable("itemGroup.search"))
            .icon(() -> new ItemStack(Items.COMPASS))
            .displayItems((arg1_m2a60f73237501e18, arg2_m2a60f73237501e18) -> {
               Set<ItemStack> local3_1_m2a60f73237501e18 = ItemStackLinkedSet.createTypeAndComponentsSet();

               for (CreativeModeTab local5_3_m2a60f73237501e18 : arg0_mb05d291f87a7e569) {
                  if (local5_3_m2a60f73237501e18.getType() != CreativeModeTab.Type.SEARCH) {
                     local3_1_m2a60f73237501e18.addAll(local5_3_m2a60f73237501e18.getSearchTabDisplayItems());
                  }
               }

               arg2_m2a60f73237501e18.acceptAll(local3_1_m2a60f73237501e18);
            })
            .backgroundTexture(SEARCH_BACKGROUND)
            .alignedRight()
            .type(CreativeModeTab.Type.SEARCH)
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         TOOLS_AND_UTILITIES,
         CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 0)
            .title(Component.translatable("itemGroup.tools"))
            .icon(() -> new ItemStack(Items.DIAMOND_PICKAXE))
            .displayItems(
               (arg0_mef15240dd676b917, arg1_mef15240dd676b917) -> {
                  arg1_mef15240dd676b917.accept(Items.WOODEN_SHOVEL);
                  arg1_mef15240dd676b917.accept(Items.WOODEN_PICKAXE);
                  arg1_mef15240dd676b917.accept(Items.WOODEN_AXE);
                  arg1_mef15240dd676b917.accept(Items.WOODEN_HOE);
                  arg1_mef15240dd676b917.accept(Items.STONE_SHOVEL);
                  arg1_mef15240dd676b917.accept(Items.STONE_PICKAXE);
                  arg1_mef15240dd676b917.accept(Items.STONE_AXE);
                  arg1_mef15240dd676b917.accept(Items.STONE_HOE);
                  arg1_mef15240dd676b917.accept(Items.IRON_SHOVEL);
                  arg1_mef15240dd676b917.accept(Items.IRON_PICKAXE);
                  arg1_mef15240dd676b917.accept(Items.IRON_AXE);
                  arg1_mef15240dd676b917.accept(Items.IRON_HOE);
                  arg1_mef15240dd676b917.accept(Items.GOLDEN_SHOVEL);
                  arg1_mef15240dd676b917.accept(Items.GOLDEN_PICKAXE);
                  arg1_mef15240dd676b917.accept(Items.GOLDEN_AXE);
                  arg1_mef15240dd676b917.accept(Items.GOLDEN_HOE);
                  arg1_mef15240dd676b917.accept(Items.DIAMOND_SHOVEL);
                  arg1_mef15240dd676b917.accept(Items.DIAMOND_PICKAXE);
                  arg1_mef15240dd676b917.accept(Items.DIAMOND_AXE);
                  arg1_mef15240dd676b917.accept(Items.DIAMOND_HOE);
                  arg1_mef15240dd676b917.accept(Items.NETHERITE_SHOVEL);
                  arg1_mef15240dd676b917.accept(Items.NETHERITE_PICKAXE);
                  arg1_mef15240dd676b917.accept(Items.NETHERITE_AXE);
                  arg1_mef15240dd676b917.accept(Items.NETHERITE_HOE);
                  arg1_mef15240dd676b917.accept(Items.BUCKET);
                  arg1_mef15240dd676b917.accept(Items.WATER_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.COD_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.SALMON_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.TROPICAL_FISH_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.PUFFERFISH_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.AXOLOTL_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.TADPOLE_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.LAVA_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.POWDER_SNOW_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.MILK_BUCKET);
                  arg1_mef15240dd676b917.accept(Items.FISHING_ROD);
                  arg1_mef15240dd676b917.accept(Items.FLINT_AND_STEEL);
                  arg1_mef15240dd676b917.accept(Items.FIRE_CHARGE);
                  arg1_mef15240dd676b917.accept(Items.BONE_MEAL);
                  arg1_mef15240dd676b917.accept(Items.SHEARS);
                  arg1_mef15240dd676b917.accept(Items.BRUSH);
                  arg1_mef15240dd676b917.accept(Items.NAME_TAG);
                  arg1_mef15240dd676b917.accept(Items.LEAD);
                  arg1_mef15240dd676b917.accept(Items.BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.WHITE_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.LIGHT_GRAY_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.GRAY_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.BLACK_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.BROWN_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.RED_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.ORANGE_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.YELLOW_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.LIME_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.GREEN_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.CYAN_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.LIGHT_BLUE_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.BLUE_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.PURPLE_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.MAGENTA_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.PINK_BUNDLE);
                  arg1_mef15240dd676b917.accept(Items.COMPASS);
                  arg1_mef15240dd676b917.accept(Items.RECOVERY_COMPASS);
                  arg1_mef15240dd676b917.accept(Items.CLOCK);
                  arg1_mef15240dd676b917.accept(Items.SPYGLASS);
                  arg1_mef15240dd676b917.accept(Items.MAP);
                  arg1_mef15240dd676b917.accept(Items.WRITABLE_BOOK);
                  arg1_mef15240dd676b917.accept(Items.WIND_CHARGE);
                  arg1_mef15240dd676b917.accept(Items.ENDER_PEARL);
                  arg1_mef15240dd676b917.accept(Items.ENDER_EYE);
                  arg1_mef15240dd676b917.accept(Items.ELYTRA);
                  generateFireworksAllDurations(arg1_mef15240dd676b917, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                  arg1_mef15240dd676b917.accept(Items.SADDLE);
                  arg1_mef15240dd676b917.accept(Items.CARROT_ON_A_STICK);
                  arg1_mef15240dd676b917.accept(Items.WARPED_FUNGUS_ON_A_STICK);
                  arg1_mef15240dd676b917.accept(Items.OAK_BOAT);
                  arg1_mef15240dd676b917.accept(Items.OAK_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.SPRUCE_BOAT);
                  arg1_mef15240dd676b917.accept(Items.SPRUCE_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.BIRCH_BOAT);
                  arg1_mef15240dd676b917.accept(Items.BIRCH_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.JUNGLE_BOAT);
                  arg1_mef15240dd676b917.accept(Items.JUNGLE_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.ACACIA_BOAT);
                  arg1_mef15240dd676b917.accept(Items.ACACIA_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.DARK_OAK_BOAT);
                  arg1_mef15240dd676b917.accept(Items.DARK_OAK_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.MANGROVE_BOAT);
                  arg1_mef15240dd676b917.accept(Items.MANGROVE_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.CHERRY_BOAT);
                  arg1_mef15240dd676b917.accept(Items.CHERRY_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.PALE_OAK_BOAT);
                  arg1_mef15240dd676b917.accept(Items.PALE_OAK_CHEST_BOAT);
                  arg1_mef15240dd676b917.accept(Items.BAMBOO_RAFT);
                  arg1_mef15240dd676b917.accept(Items.BAMBOO_CHEST_RAFT);
                  arg1_mef15240dd676b917.accept(Items.RAIL);
                  arg1_mef15240dd676b917.accept(Items.POWERED_RAIL);
                  arg1_mef15240dd676b917.accept(Items.DETECTOR_RAIL);
                  arg1_mef15240dd676b917.accept(Items.ACTIVATOR_RAIL);
                  arg1_mef15240dd676b917.accept(Items.MINECART);
                  arg1_mef15240dd676b917.accept(Items.HOPPER_MINECART);
                  arg1_mef15240dd676b917.accept(Items.CHEST_MINECART);
                  arg1_mef15240dd676b917.accept(Items.FURNACE_MINECART);
                  arg1_mef15240dd676b917.accept(Items.TNT_MINECART);
                  arg0_mef15240dd676b917.holders()
                     .lookup(Registries.INSTRUMENT)
                     .ifPresent(
                        arg1_mbd12e0e53dfb0944 -> generateInstrumentTypes(
                           arg1_mef15240dd676b917,
                           arg1_mbd12e0e53dfb0944,
                           Items.GOAT_HORN,
                           InstrumentTags.GOAT_HORNS,
                           CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
                        )
                     );
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_13);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_CAT);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_BLOCKS);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_CHIRP);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_FAR);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_MALL);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_MELLOHI);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_STAL);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_STRAD);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_WARD);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_11);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_CREATOR_MUSIC_BOX);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_WAIT);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_CREATOR);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_PRECIPICE);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_OTHERSIDE);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_RELIC);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_5);
                  arg1_mef15240dd676b917.accept(Items.MUSIC_DISC_PIGSTEP);
               }
            )
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         COMBAT,
         CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 1)
            .title(Component.translatable("itemGroup.combat"))
            .icon(() -> new ItemStack(Items.NETHERITE_SWORD))
            .displayItems(
               (arg0_mc7be53e95fb79ede, arg1_mc7be53e95fb79ede) -> {
                  arg1_mc7be53e95fb79ede.accept(Items.WOODEN_SWORD);
                  arg1_mc7be53e95fb79ede.accept(Items.STONE_SWORD);
                  arg1_mc7be53e95fb79ede.accept(Items.IRON_SWORD);
                  arg1_mc7be53e95fb79ede.accept(Items.GOLDEN_SWORD);
                  arg1_mc7be53e95fb79ede.accept(Items.DIAMOND_SWORD);
                  arg1_mc7be53e95fb79ede.accept(Items.NETHERITE_SWORD);
                  arg1_mc7be53e95fb79ede.accept(Items.WOODEN_AXE);
                  arg1_mc7be53e95fb79ede.accept(Items.STONE_AXE);
                  arg1_mc7be53e95fb79ede.accept(Items.IRON_AXE);
                  arg1_mc7be53e95fb79ede.accept(Items.GOLDEN_AXE);
                  arg1_mc7be53e95fb79ede.accept(Items.DIAMOND_AXE);
                  arg1_mc7be53e95fb79ede.accept(Items.NETHERITE_AXE);
                  arg1_mc7be53e95fb79ede.accept(Items.TRIDENT);
                  arg1_mc7be53e95fb79ede.accept(Items.MACE);
                  arg1_mc7be53e95fb79ede.accept(Items.SHIELD);
                  arg1_mc7be53e95fb79ede.accept(Items.LEATHER_HELMET);
                  arg1_mc7be53e95fb79ede.accept(Items.LEATHER_CHESTPLATE);
                  arg1_mc7be53e95fb79ede.accept(Items.LEATHER_LEGGINGS);
                  arg1_mc7be53e95fb79ede.accept(Items.LEATHER_BOOTS);
                  arg1_mc7be53e95fb79ede.accept(Items.CHAINMAIL_HELMET);
                  arg1_mc7be53e95fb79ede.accept(Items.CHAINMAIL_CHESTPLATE);
                  arg1_mc7be53e95fb79ede.accept(Items.CHAINMAIL_LEGGINGS);
                  arg1_mc7be53e95fb79ede.accept(Items.CHAINMAIL_BOOTS);
                  arg1_mc7be53e95fb79ede.accept(Items.IRON_HELMET);
                  arg1_mc7be53e95fb79ede.accept(Items.IRON_CHESTPLATE);
                  arg1_mc7be53e95fb79ede.accept(Items.IRON_LEGGINGS);
                  arg1_mc7be53e95fb79ede.accept(Items.IRON_BOOTS);
                  arg1_mc7be53e95fb79ede.accept(Items.GOLDEN_HELMET);
                  arg1_mc7be53e95fb79ede.accept(Items.GOLDEN_CHESTPLATE);
                  arg1_mc7be53e95fb79ede.accept(Items.GOLDEN_LEGGINGS);
                  arg1_mc7be53e95fb79ede.accept(Items.GOLDEN_BOOTS);
                  arg1_mc7be53e95fb79ede.accept(Items.DIAMOND_HELMET);
                  arg1_mc7be53e95fb79ede.accept(Items.DIAMOND_CHESTPLATE);
                  arg1_mc7be53e95fb79ede.accept(Items.DIAMOND_LEGGINGS);
                  arg1_mc7be53e95fb79ede.accept(Items.DIAMOND_BOOTS);
                  arg1_mc7be53e95fb79ede.accept(Items.NETHERITE_HELMET);
                  arg1_mc7be53e95fb79ede.accept(Items.NETHERITE_CHESTPLATE);
                  arg1_mc7be53e95fb79ede.accept(Items.NETHERITE_LEGGINGS);
                  arg1_mc7be53e95fb79ede.accept(Items.NETHERITE_BOOTS);
                  arg1_mc7be53e95fb79ede.accept(Items.TURTLE_HELMET);
                  arg1_mc7be53e95fb79ede.accept(Items.LEATHER_HORSE_ARMOR);
                  arg1_mc7be53e95fb79ede.accept(Items.IRON_HORSE_ARMOR);
                  arg1_mc7be53e95fb79ede.accept(Items.GOLDEN_HORSE_ARMOR);
                  arg1_mc7be53e95fb79ede.accept(Items.DIAMOND_HORSE_ARMOR);
                  arg1_mc7be53e95fb79ede.accept(Items.WOLF_ARMOR);
                  arg1_mc7be53e95fb79ede.accept(Items.TOTEM_OF_UNDYING);
                  arg1_mc7be53e95fb79ede.accept(Items.TNT);
                  arg1_mc7be53e95fb79ede.accept(Items.END_CRYSTAL);
                  arg1_mc7be53e95fb79ede.accept(Items.SNOWBALL);
                  arg1_mc7be53e95fb79ede.accept(Items.EGG);
                  arg1_mc7be53e95fb79ede.accept(Items.WIND_CHARGE);
                  arg1_mc7be53e95fb79ede.accept(Items.BOW);
                  arg1_mc7be53e95fb79ede.accept(Items.CROSSBOW);
                  generateFireworksAllDurations(arg1_mc7be53e95fb79ede, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                  arg1_mc7be53e95fb79ede.accept(Items.ARROW);
                  arg1_mc7be53e95fb79ede.accept(Items.SPECTRAL_ARROW);
                  arg0_mc7be53e95fb79ede.holders()
                     .lookup(Registries.POTION)
                     .ifPresent(
                        arg2_m41ee485d25f07af2 -> generatePotionEffectTypes(
                           arg1_mc7be53e95fb79ede,
                           arg2_m41ee485d25f07af2,
                           Items.TIPPED_ARROW,
                           CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS,
                           arg0_mc7be53e95fb79ede.enabledFeatures()
                        )
                     );
               }
            )
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         FOOD_AND_DRINKS,
         CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 2)
            .title(Component.translatable("itemGroup.foodAndDrink"))
            .icon(() -> new ItemStack(Items.GOLDEN_APPLE))
            .displayItems(
               (arg0_maabdbc02ec87eca4, arg1_maabdbc02ec87eca4) -> {
                  arg1_maabdbc02ec87eca4.accept(Items.APPLE);
                  arg1_maabdbc02ec87eca4.accept(Items.GOLDEN_APPLE);
                  arg1_maabdbc02ec87eca4.accept(Items.ENCHANTED_GOLDEN_APPLE);
                  arg1_maabdbc02ec87eca4.accept(Items.MELON_SLICE);
                  arg1_maabdbc02ec87eca4.accept(Items.SWEET_BERRIES);
                  arg1_maabdbc02ec87eca4.accept(Items.GLOW_BERRIES);
                  arg1_maabdbc02ec87eca4.accept(Items.CHORUS_FRUIT);
                  arg1_maabdbc02ec87eca4.accept(Items.CARROT);
                  arg1_maabdbc02ec87eca4.accept(Items.GOLDEN_CARROT);
                  arg1_maabdbc02ec87eca4.accept(Items.POTATO);
                  arg1_maabdbc02ec87eca4.accept(Items.BAKED_POTATO);
                  arg1_maabdbc02ec87eca4.accept(Items.POISONOUS_POTATO);
                  arg1_maabdbc02ec87eca4.accept(Items.BEETROOT);
                  arg1_maabdbc02ec87eca4.accept(Items.DRIED_KELP);
                  arg1_maabdbc02ec87eca4.accept(Items.BEEF);
                  arg1_maabdbc02ec87eca4.accept(Items.COOKED_BEEF);
                  arg1_maabdbc02ec87eca4.accept(Items.PORKCHOP);
                  arg1_maabdbc02ec87eca4.accept(Items.COOKED_PORKCHOP);
                  arg1_maabdbc02ec87eca4.accept(Items.MUTTON);
                  arg1_maabdbc02ec87eca4.accept(Items.COOKED_MUTTON);
                  arg1_maabdbc02ec87eca4.accept(Items.CHICKEN);
                  arg1_maabdbc02ec87eca4.accept(Items.COOKED_CHICKEN);
                  arg1_maabdbc02ec87eca4.accept(Items.RABBIT);
                  arg1_maabdbc02ec87eca4.accept(Items.COOKED_RABBIT);
                  arg1_maabdbc02ec87eca4.accept(Items.COD);
                  arg1_maabdbc02ec87eca4.accept(Items.COOKED_COD);
                  arg1_maabdbc02ec87eca4.accept(Items.SALMON);
                  arg1_maabdbc02ec87eca4.accept(Items.COOKED_SALMON);
                  arg1_maabdbc02ec87eca4.accept(Items.TROPICAL_FISH);
                  arg1_maabdbc02ec87eca4.accept(Items.PUFFERFISH);
                  arg1_maabdbc02ec87eca4.accept(Items.BREAD);
                  arg1_maabdbc02ec87eca4.accept(Items.COOKIE);
                  arg1_maabdbc02ec87eca4.accept(Items.CAKE);
                  arg1_maabdbc02ec87eca4.accept(Items.PUMPKIN_PIE);
                  arg1_maabdbc02ec87eca4.accept(Items.ROTTEN_FLESH);
                  arg1_maabdbc02ec87eca4.accept(Items.SPIDER_EYE);
                  arg1_maabdbc02ec87eca4.accept(Items.MUSHROOM_STEW);
                  arg1_maabdbc02ec87eca4.accept(Items.BEETROOT_SOUP);
                  arg1_maabdbc02ec87eca4.accept(Items.RABBIT_STEW);
                  generateSuspiciousStews(arg1_maabdbc02ec87eca4, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                  arg1_maabdbc02ec87eca4.accept(Items.MILK_BUCKET);
                  arg1_maabdbc02ec87eca4.accept(Items.HONEY_BOTTLE);
                  generateOminousBottles(arg1_maabdbc02ec87eca4, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                  arg0_maabdbc02ec87eca4.holders()
                     .lookup(Registries.POTION)
                     .ifPresent(
                        arg2_mc77c5d0decf0c43b -> {
                           generatePotionEffectTypes(
                              arg1_maabdbc02ec87eca4,
                              arg2_mc77c5d0decf0c43b,
                              Items.POTION,
                              CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS,
                              arg0_maabdbc02ec87eca4.enabledFeatures()
                           );
                           generatePotionEffectTypes(
                              arg1_maabdbc02ec87eca4,
                              arg2_mc77c5d0decf0c43b,
                              Items.SPLASH_POTION,
                              CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS,
                              arg0_maabdbc02ec87eca4.enabledFeatures()
                           );
                           generatePotionEffectTypes(
                              arg1_maabdbc02ec87eca4,
                              arg2_mc77c5d0decf0c43b,
                              Items.LINGERING_POTION,
                              CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS,
                              arg0_maabdbc02ec87eca4.enabledFeatures()
                           );
                        }
                     );
               }
            )
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         INGREDIENTS,
         CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 3)
            .title(Component.translatable("itemGroup.ingredients"))
            .icon(() -> new ItemStack(Items.IRON_INGOT))
            .displayItems((arg0_m94799f2d92e6a150, arg1_m94799f2d92e6a150) -> {
               arg1_m94799f2d92e6a150.accept(Items.COAL);
               arg1_m94799f2d92e6a150.accept(Items.CHARCOAL);
               arg1_m94799f2d92e6a150.accept(Items.RAW_IRON);
               arg1_m94799f2d92e6a150.accept(Items.RAW_COPPER);
               arg1_m94799f2d92e6a150.accept(Items.RAW_GOLD);
               arg1_m94799f2d92e6a150.accept(Items.EMERALD);
               arg1_m94799f2d92e6a150.accept(Items.LAPIS_LAZULI);
               arg1_m94799f2d92e6a150.accept(Items.DIAMOND);
               arg1_m94799f2d92e6a150.accept(Items.ANCIENT_DEBRIS);
               arg1_m94799f2d92e6a150.accept(Items.QUARTZ);
               arg1_m94799f2d92e6a150.accept(Items.AMETHYST_SHARD);
               arg1_m94799f2d92e6a150.accept(Items.IRON_NUGGET);
               arg1_m94799f2d92e6a150.accept(Items.GOLD_NUGGET);
               arg1_m94799f2d92e6a150.accept(Items.IRON_INGOT);
               arg1_m94799f2d92e6a150.accept(Items.COPPER_INGOT);
               arg1_m94799f2d92e6a150.accept(Items.GOLD_INGOT);
               arg1_m94799f2d92e6a150.accept(Items.NETHERITE_SCRAP);
               arg1_m94799f2d92e6a150.accept(Items.NETHERITE_INGOT);
               arg1_m94799f2d92e6a150.accept(Items.STICK);
               arg1_m94799f2d92e6a150.accept(Items.FLINT);
               arg1_m94799f2d92e6a150.accept(Items.WHEAT);
               arg1_m94799f2d92e6a150.accept(Items.BONE);
               arg1_m94799f2d92e6a150.accept(Items.BONE_MEAL);
               arg1_m94799f2d92e6a150.accept(Items.STRING);
               arg1_m94799f2d92e6a150.accept(Items.FEATHER);
               arg1_m94799f2d92e6a150.accept(Items.SNOWBALL);
               arg1_m94799f2d92e6a150.accept(Items.EGG);
               arg1_m94799f2d92e6a150.accept(Items.LEATHER);
               arg1_m94799f2d92e6a150.accept(Items.RABBIT_HIDE);
               arg1_m94799f2d92e6a150.accept(Items.HONEYCOMB);
               arg1_m94799f2d92e6a150.accept(Items.RESIN_CLUMP);
               arg1_m94799f2d92e6a150.accept(Items.INK_SAC);
               arg1_m94799f2d92e6a150.accept(Items.GLOW_INK_SAC);
               arg1_m94799f2d92e6a150.accept(Items.TURTLE_SCUTE);
               arg1_m94799f2d92e6a150.accept(Items.ARMADILLO_SCUTE);
               arg1_m94799f2d92e6a150.accept(Items.SLIME_BALL);
               arg1_m94799f2d92e6a150.accept(Items.CLAY_BALL);
               arg1_m94799f2d92e6a150.accept(Items.PRISMARINE_SHARD);
               arg1_m94799f2d92e6a150.accept(Items.PRISMARINE_CRYSTALS);
               arg1_m94799f2d92e6a150.accept(Items.NAUTILUS_SHELL);
               arg1_m94799f2d92e6a150.accept(Items.HEART_OF_THE_SEA);
               arg1_m94799f2d92e6a150.accept(Items.FIRE_CHARGE);
               arg1_m94799f2d92e6a150.accept(Items.BLAZE_ROD);
               arg1_m94799f2d92e6a150.accept(Items.BREEZE_ROD);
               arg1_m94799f2d92e6a150.accept(Items.HEAVY_CORE);
               arg1_m94799f2d92e6a150.accept(Items.NETHER_STAR);
               arg1_m94799f2d92e6a150.accept(Items.ENDER_PEARL);
               arg1_m94799f2d92e6a150.accept(Items.ENDER_EYE);
               arg1_m94799f2d92e6a150.accept(Items.SHULKER_SHELL);
               arg1_m94799f2d92e6a150.accept(Items.POPPED_CHORUS_FRUIT);
               arg1_m94799f2d92e6a150.accept(Items.ECHO_SHARD);
               arg1_m94799f2d92e6a150.accept(Items.DISC_FRAGMENT_5);
               arg1_m94799f2d92e6a150.accept(Items.WHITE_DYE);
               arg1_m94799f2d92e6a150.accept(Items.LIGHT_GRAY_DYE);
               arg1_m94799f2d92e6a150.accept(Items.GRAY_DYE);
               arg1_m94799f2d92e6a150.accept(Items.BLACK_DYE);
               arg1_m94799f2d92e6a150.accept(Items.BROWN_DYE);
               arg1_m94799f2d92e6a150.accept(Items.RED_DYE);
               arg1_m94799f2d92e6a150.accept(Items.ORANGE_DYE);
               arg1_m94799f2d92e6a150.accept(Items.YELLOW_DYE);
               arg1_m94799f2d92e6a150.accept(Items.LIME_DYE);
               arg1_m94799f2d92e6a150.accept(Items.GREEN_DYE);
               arg1_m94799f2d92e6a150.accept(Items.CYAN_DYE);
               arg1_m94799f2d92e6a150.accept(Items.LIGHT_BLUE_DYE);
               arg1_m94799f2d92e6a150.accept(Items.BLUE_DYE);
               arg1_m94799f2d92e6a150.accept(Items.PURPLE_DYE);
               arg1_m94799f2d92e6a150.accept(Items.MAGENTA_DYE);
               arg1_m94799f2d92e6a150.accept(Items.PINK_DYE);
               arg1_m94799f2d92e6a150.accept(Items.BOWL);
               arg1_m94799f2d92e6a150.accept(Items.BRICK);
               arg1_m94799f2d92e6a150.accept(Items.NETHER_BRICK);
               arg1_m94799f2d92e6a150.accept(Items.RESIN_BRICK);
               arg1_m94799f2d92e6a150.accept(Items.PAPER);
               arg1_m94799f2d92e6a150.accept(Items.BOOK);
               arg1_m94799f2d92e6a150.accept(Items.FIREWORK_STAR);
               arg1_m94799f2d92e6a150.accept(Items.GLASS_BOTTLE);
               arg1_m94799f2d92e6a150.accept(Items.NETHER_WART);
               arg1_m94799f2d92e6a150.accept(Items.REDSTONE);
               arg1_m94799f2d92e6a150.accept(Items.GLOWSTONE_DUST);
               arg1_m94799f2d92e6a150.accept(Items.GUNPOWDER);
               arg1_m94799f2d92e6a150.accept(Items.DRAGON_BREATH);
               arg1_m94799f2d92e6a150.accept(Items.FERMENTED_SPIDER_EYE);
               arg1_m94799f2d92e6a150.accept(Items.BLAZE_POWDER);
               arg1_m94799f2d92e6a150.accept(Items.SUGAR);
               arg1_m94799f2d92e6a150.accept(Items.RABBIT_FOOT);
               arg1_m94799f2d92e6a150.accept(Items.GLISTERING_MELON_SLICE);
               arg1_m94799f2d92e6a150.accept(Items.SPIDER_EYE);
               arg1_m94799f2d92e6a150.accept(Items.PUFFERFISH);
               arg1_m94799f2d92e6a150.accept(Items.MAGMA_CREAM);
               arg1_m94799f2d92e6a150.accept(Items.GOLDEN_CARROT);
               arg1_m94799f2d92e6a150.accept(Items.GHAST_TEAR);
               arg1_m94799f2d92e6a150.accept(Items.TURTLE_HELMET);
               arg1_m94799f2d92e6a150.accept(Items.PHANTOM_MEMBRANE);
               arg1_m94799f2d92e6a150.accept(Items.FIELD_MASONED_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.BORDURE_INDENTED_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.FLOWER_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.CREEPER_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.SKULL_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.MOJANG_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.GLOBE_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.PIGLIN_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.FLOW_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.GUSTER_BANNER_PATTERN);
               arg1_m94799f2d92e6a150.accept(Items.ANGLER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.ARCHER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.ARMS_UP_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.BLADE_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.BREWER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.BURN_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.DANGER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.FLOW_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.EXPLORER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.FRIEND_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.GUSTER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.HEART_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.HEARTBREAK_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.HOWL_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.MINER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.MOURNER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.PLENTY_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.PRIZE_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.SCRAPE_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.SHEAF_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.SHELTER_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.SKULL_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.SNORT_POTTERY_SHERD);
               arg1_m94799f2d92e6a150.accept(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.WILD_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.WARD_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.RIB_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE);
               arg1_m94799f2d92e6a150.accept(Items.EXPERIENCE_BOTTLE);
               arg1_m94799f2d92e6a150.accept(Items.TRIAL_KEY);
               arg1_m94799f2d92e6a150.accept(Items.OMINOUS_TRIAL_KEY);
               arg0_m94799f2d92e6a150.holders().lookup(Registries.ENCHANTMENT).ifPresent(arg1_m3348255cd159c78f -> {
                  generateEnchantmentBookTypesOnlyMaxLevel(arg1_m94799f2d92e6a150, arg1_m3348255cd159c78f, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                  generateEnchantmentBookTypesAllLevels(arg1_m94799f2d92e6a150, arg1_m3348255cd159c78f, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
               });
            })
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         SPAWN_EGGS,
         CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 4)
            .title(Component.translatable("itemGroup.spawnEggs"))
            .icon(() -> new ItemStack(Items.PIG_SPAWN_EGG))
            .displayItems((arg0_mbba0a15900dbc6bb, arg1_mbba0a15900dbc6bb) -> {
               arg1_mbba0a15900dbc6bb.accept(Items.SPAWNER);
               arg1_mbba0a15900dbc6bb.accept(Items.TRIAL_SPAWNER);
               arg1_mbba0a15900dbc6bb.accept(Items.CREAKING_HEART);
               arg1_mbba0a15900dbc6bb.accept(Items.ALLAY_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ARMADILLO_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.AXOLOTL_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.BAT_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.BEE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.BLAZE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.BOGGED_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.BREEZE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.CAMEL_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.CAT_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.CAVE_SPIDER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.CHICKEN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.COD_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.COW_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.CREAKING_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.CREEPER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.DOLPHIN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.DONKEY_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.DROWNED_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ELDER_GUARDIAN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ENDERMAN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ENDERMITE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.EVOKER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.FOX_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.FROG_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.GHAST_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.GLOW_SQUID_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.GOAT_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.GUARDIAN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.HOGLIN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.HORSE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.HUSK_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.IRON_GOLEM_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.LLAMA_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.MAGMA_CUBE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.MOOSHROOM_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.MULE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.OCELOT_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.PANDA_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.PARROT_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.PHANTOM_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.PIG_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.PIGLIN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.PIGLIN_BRUTE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.PILLAGER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.POLAR_BEAR_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.PUFFERFISH_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.RABBIT_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.RAVAGER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SALMON_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SHEEP_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SHULKER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SILVERFISH_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SKELETON_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SKELETON_HORSE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SLIME_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SNIFFER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SNOW_GOLEM_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SPIDER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.SQUID_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.STRAY_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.STRIDER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.TADPOLE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.TRADER_LLAMA_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.TROPICAL_FISH_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.TURTLE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.VEX_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.VILLAGER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.VINDICATOR_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.WANDERING_TRADER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.WARDEN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.WITCH_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.WITHER_SKELETON_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.WOLF_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ZOGLIN_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ZOMBIE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ZOMBIE_HORSE_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ZOMBIE_VILLAGER_SPAWN_EGG);
               arg1_mbba0a15900dbc6bb.accept(Items.ZOMBIFIED_PIGLIN_SPAWN_EGG);
            })
            .build()
      );
      Registry.register(
         arg0_mb05d291f87a7e569,
         OP_BLOCKS,
         CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 5)
            .title(Component.translatable("itemGroup.op"))
            .icon(() -> new ItemStack(Items.COMMAND_BLOCK))
            .alignedRight()
            .displayItems(
               (arg0_mb9c85fe267054999, arg1_mb9c85fe267054999) -> {
                  if (arg0_mb9c85fe267054999.hasPermissions()) {
                     arg1_mb9c85fe267054999.accept(Items.COMMAND_BLOCK);
                     arg1_mb9c85fe267054999.accept(Items.CHAIN_COMMAND_BLOCK);
                     arg1_mb9c85fe267054999.accept(Items.REPEATING_COMMAND_BLOCK);
                     arg1_mb9c85fe267054999.accept(Items.COMMAND_BLOCK_MINECART);
                     arg1_mb9c85fe267054999.accept(Items.JIGSAW);
                     arg1_mb9c85fe267054999.accept(Items.STRUCTURE_BLOCK);
                     arg1_mb9c85fe267054999.accept(Items.STRUCTURE_VOID);
                     arg1_mb9c85fe267054999.accept(Items.BARRIER);
                     arg1_mb9c85fe267054999.accept(Items.DEBUG_STICK);

                     for (int local2_1_mb9c85fe267054999 = 15; local2_1_mb9c85fe267054999 >= 0; local2_1_mb9c85fe267054999--) {
                        arg1_mb9c85fe267054999.accept(LightBlock.setLightOnStack(new ItemStack(Items.LIGHT), local2_1_mb9c85fe267054999));
                     }

                     arg0_mb9c85fe267054999.holders()
                        .lookup(Registries.PAINTING_VARIANT)
                        .ifPresent(
                           arg2_mb3a2208e1e17dd02 -> generatePresetPaintings(
                              arg1_mb9c85fe267054999,
                              arg0_mb9c85fe267054999.holders(),
                              (HolderLookup.RegistryLookup<PaintingVariant>)arg2_mb3a2208e1e17dd02,
                              arg0_m82e04d68abeb383d -> !arg0_m82e04d68abeb383d.is(PaintingVariantTags.PLACEABLE),
                              CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
                           )
                        );
                  }
               }
            )
            .build()
      );
      return Registry.register(
         arg0_mb05d291f87a7e569,
         INVENTORY,
         CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 6)
            .title(Component.translatable("itemGroup.inventory"))
            .icon(() -> new ItemStack(Blocks.CHEST))
            .backgroundTexture(INVENTORY_BACKGROUND)
            .hideTitle()
            .alignedRight()
            .type(CreativeModeTab.Type.INVENTORY)
            .noScrollBar()
            .build()
      );
   }

   private static void buildAllTabContents(CreativeModeTab.ItemDisplayParameters arg0_m1fb08a8fd2c55f27) {
      streamAllTabs()
         .filter(arg0_me9f315ab8cc75d22 -> arg0_me9f315ab8cc75d22.getType() == CreativeModeTab.Type.CATEGORY)
         .forEach(arg1_mec05c48fd7cd4f28 -> arg1_mec05c48fd7cd4f28.buildContents(arg0_m1fb08a8fd2c55f27));
      streamAllTabs()
         .filter(arg0_m85e4c064938dd152 -> arg0_m85e4c064938dd152.getType() != CreativeModeTab.Type.CATEGORY)
         .forEach(arg1_m93864f5c5b5a1c77 -> arg1_m93864f5c5b5a1c77.buildContents(arg0_m1fb08a8fd2c55f27));
   }

   public static List<CreativeModeTab> allTabs() {
      return streamAllTabs().toList();
   }

   public static CreativeModeTab getDefaultTab() {
      return BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(BUILDING_BLOCKS);
   }

   public static boolean tryRebuildTabContents(
      FeatureFlagSet arg0_mbf8029f9d5ed6d14, boolean arg1_mbf8029f9d5ed6d14, HolderLookup.Provider arg2_mbf8029f9d5ed6d14
   ) {
      if (CACHED_PARAMETERS != null && !CACHED_PARAMETERS.needsUpdate(arg0_mbf8029f9d5ed6d14, arg1_mbf8029f9d5ed6d14, arg2_mbf8029f9d5ed6d14)) {
         return false;
      }

      CACHED_PARAMETERS = new CreativeModeTab.ItemDisplayParameters(arg0_mbf8029f9d5ed6d14, arg1_mbf8029f9d5ed6d14, arg2_mbf8029f9d5ed6d14);
      buildAllTabContents(CACHED_PARAMETERS);
      return true;
   }

   public static void validate() {
      Map<Pair<CreativeModeTab.Row, Integer>, String> local0_0_mf1d1b674ed6e4fe0 = new HashMap<>();

      for (ResourceKey<CreativeModeTab> local2_2_mf1d1b674ed6e4fe0 : BuiltInRegistries.CREATIVE_MODE_TAB.registryKeySet()) {
         CreativeModeTab local3_3_mf1d1b674ed6e4fe0 = BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(local2_2_mf1d1b674ed6e4fe0);
         String local4_4_mf1d1b674ed6e4fe0 = local3_3_mf1d1b674ed6e4fe0.getDisplayName().getString();
         String local5_5_mf1d1b674ed6e4fe0 = local0_0_mf1d1b674ed6e4fe0.put(
            Pair.of(local3_3_mf1d1b674ed6e4fe0.row(), local3_3_mf1d1b674ed6e4fe0.column()), local4_4_mf1d1b674ed6e4fe0
         );
         if (local5_5_mf1d1b674ed6e4fe0 != null) {
            throw new IllegalArgumentException("Duplicate position: " + local4_4_mf1d1b674ed6e4fe0 + " vs. " + local5_5_mf1d1b674ed6e4fe0);
         }
      }
   }

   public static List<CreativeModeTab> tabs() {
      return streamAllTabs().filter(CreativeModeTab::shouldDisplay).toList();
   }

   private static void generatePotionEffectTypes(
      CreativeModeTab.Output arg0_mcd8d923d1b808088,
      HolderLookup<Potion> arg1_mcd8d923d1b808088,
      Item arg2_mcd8d923d1b808088,
      CreativeModeTab.TabVisibility arg3_mcd8d923d1b808088,
      FeatureFlagSet arg4_mcd8d923d1b808088
   ) {
      arg1_mcd8d923d1b808088.listElements()
         .filter(arg1_m134fa98a07894d93 -> arg1_m134fa98a07894d93.value().isEnabled(arg4_mcd8d923d1b808088))
         .map(arg1_mb930990f8f1f48a4 -> PotionContents.createItemStack(arg2_mcd8d923d1b808088, arg1_mb930990f8f1f48a4))
         .forEach(arg2_m707de26c74091f1c -> arg0_mcd8d923d1b808088.accept(arg2_m707de26c74091f1c, arg3_mcd8d923d1b808088));
   }

   private static void generateFireworksAllDurations(CreativeModeTab.Output arg0_mfe3e5c55dcb01cf4, CreativeModeTab.TabVisibility arg1_mfe3e5c55dcb01cf4) {
      for (byte local5_2_mfe3e5c55dcb01cf4 : FireworkRocketItem.CRAFTABLE_DURATIONS) {
         ItemStack local6_3_mfe3e5c55dcb01cf4 = new ItemStack(Items.FIREWORK_ROCKET);
         local6_3_mfe3e5c55dcb01cf4.set(DataComponents.FIREWORKS, new Fireworks(local5_2_mfe3e5c55dcb01cf4, List.of()));
         arg0_mfe3e5c55dcb01cf4.accept(local6_3_mfe3e5c55dcb01cf4, arg1_mfe3e5c55dcb01cf4);
      }
   }

   private static ResourceKey<CreativeModeTab> createKey(String arg0_m8416c3b1e0716e8d) {
      return ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace(arg0_m8416c3b1e0716e8d));
   }

   private static void generateSuspiciousStews(CreativeModeTab.Output arg0_mf234f8bbf5771bc6, CreativeModeTab.TabVisibility arg1_mf234f8bbf5771bc6) {
      List<SuspiciousEffectHolder> local2_1_mf234f8bbf5771bc6 = SuspiciousEffectHolder.getAllEffectHolders();
      Set<ItemStack> local3_2_mf234f8bbf5771bc6 = ItemStackLinkedSet.createTypeAndComponentsSet();

      for (SuspiciousEffectHolder local5_4_mf234f8bbf5771bc6 : local2_1_mf234f8bbf5771bc6) {
         ItemStack local6_5_mf234f8bbf5771bc6 = new ItemStack(Items.SUSPICIOUS_STEW);
         local6_5_mf234f8bbf5771bc6.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, local5_4_mf234f8bbf5771bc6.getSuspiciousEffects());
         local3_2_mf234f8bbf5771bc6.add(local6_5_mf234f8bbf5771bc6);
      }

      arg0_mf234f8bbf5771bc6.acceptAll(local3_2_mf234f8bbf5771bc6, arg1_mf234f8bbf5771bc6);
   }

   private static void generatePresetPaintings(
      CreativeModeTab.Output arg0_m2c818893e33fe2be,
      HolderLookup.Provider arg1_m2c818893e33fe2be,
      HolderLookup.RegistryLookup<PaintingVariant> arg2_m2c818893e33fe2be,
      Predicate<Holder<PaintingVariant>> arg3_m2c818893e33fe2be,
      CreativeModeTab.TabVisibility arg4_m2c818893e33fe2be
   ) {
      RegistryOps<Tag> local5_1_m2c818893e33fe2be = arg1_m2c818893e33fe2be.createSerializationContext(NbtOps.INSTANCE);
      arg2_m2c818893e33fe2be.listElements()
         .filter(arg3_m2c818893e33fe2be)
         .sorted(PAINTING_COMPARATOR)
         .forEach(
            arg3_m9c5b627be4771ef6 -> {
               CustomData local4_1_m9c5b627be4771ef6 = CustomData.EMPTY
                  .update(local5_1_m2c818893e33fe2be, Painting.VARIANT_MAP_CODEC, arg3_m9c5b627be4771ef6)
                  .getOrThrow()
                  .update(arg0_m0738d64efbadc200 -> arg0_m0738d64efbadc200.putString("id", "minecraft:painting"));
               ItemStack local5_2_m9c5b627be4771ef6 = new ItemStack(Items.PAINTING);
               local5_2_m9c5b627be4771ef6.set(DataComponents.ENTITY_DATA, local4_1_m9c5b627be4771ef6);
               arg0_m2c818893e33fe2be.accept(local5_2_m9c5b627be4771ef6, arg4_m2c818893e33fe2be);
            }
         );
   }

   private static Stream<CreativeModeTab> streamAllTabs() {
      return BuiltInRegistries.CREATIVE_MODE_TAB.stream();
   }

   public static CreativeModeTab searchTab() {
      return BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(SEARCH);
   }

   private static void generateEnchantmentBookTypesAllLevels(
      CreativeModeTab.Output arg0_m5f083113def256de, HolderLookup<Enchantment> arg1_m5f083113def256de, CreativeModeTab.TabVisibility arg2_m5f083113def256de
   ) {
      arg1_m5f083113def256de.listElements()
         .flatMap(
            arg0_m8504346e1aea6645 -> IntStream.rangeClosed(arg0_m8504346e1aea6645.value().getMinLevel(), arg0_m8504346e1aea6645.value().getMaxLevel())
               .mapToObj(arg1_m35587bac0ca3c8b6 -> EnchantmentHelper.createBook(new EnchantmentInstance(arg0_m8504346e1aea6645, arg1_m35587bac0ca3c8b6)))
         )
         .forEach(arg2_mf1be1da7e8f3d5c3 -> arg0_m5f083113def256de.accept(arg2_mf1be1da7e8f3d5c3, arg2_m5f083113def256de));
   }

   private static void generateEnchantmentBookTypesOnlyMaxLevel(
      CreativeModeTab.Output arg0_m65925a7bfe7a668a, HolderLookup<Enchantment> arg1_m65925a7bfe7a668a, CreativeModeTab.TabVisibility arg2_m65925a7bfe7a668a
   ) {
      arg1_m65925a7bfe7a668a.listElements()
         .map(
            arg0_m90d37112e2396241 -> EnchantmentHelper.createBook(
               new EnchantmentInstance(arg0_m90d37112e2396241, arg0_m90d37112e2396241.value().getMaxLevel())
            )
         )
         .forEach(arg2_m8cc88412d58f6edd -> arg0_m65925a7bfe7a668a.accept(arg2_m8cc88412d58f6edd, arg2_m65925a7bfe7a668a));
   }

   private static void generateOminousBottles(CreativeModeTab.Output arg0_m8b59af7f911c099b, CreativeModeTab.TabVisibility arg1_m8b59af7f911c099b) {
      for (int local2_1_m8b59af7f911c099b = 0; local2_1_m8b59af7f911c099b <= 4; local2_1_m8b59af7f911c099b++) {
         ItemStack local3_2_m8b59af7f911c099b = new ItemStack(Items.OMINOUS_BOTTLE);
         local3_2_m8b59af7f911c099b.set(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, new OminousBottleAmplifier(local2_1_m8b59af7f911c099b));
         arg0_m8b59af7f911c099b.accept(local3_2_m8b59af7f911c099b, arg1_m8b59af7f911c099b);
      }
   }
}
