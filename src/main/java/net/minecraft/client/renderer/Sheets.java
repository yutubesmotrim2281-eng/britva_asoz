package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Sheets {
   public static final ResourceLocation SHULKER_SHEET = ResourceLocation.withDefaultNamespace("textures/atlas/shulker_boxes.png");
   public static final ResourceLocation BED_SHEET = ResourceLocation.withDefaultNamespace("textures/atlas/beds.png");
   public static final ResourceLocation BANNER_SHEET = ResourceLocation.withDefaultNamespace("textures/atlas/banner_patterns.png");
   public static final ResourceLocation SHIELD_SHEET = ResourceLocation.withDefaultNamespace("textures/atlas/shield_patterns.png");
   public static final ResourceLocation SIGN_SHEET = ResourceLocation.withDefaultNamespace("textures/atlas/signs.png");
   public static final ResourceLocation CHEST_SHEET = ResourceLocation.withDefaultNamespace("textures/atlas/chest.png");
   public static final ResourceLocation ARMOR_TRIMS_SHEET = ResourceLocation.withDefaultNamespace("textures/atlas/armor_trims.png");
   public static final ResourceLocation DECORATED_POT_SHEET = ResourceLocation.withDefaultNamespace("textures/atlas/decorated_pot.png");
   private static final RenderType SHULKER_BOX_SHEET_TYPE = RenderType.entityCutoutNoCull(SHULKER_SHEET);
   private static final RenderType BED_SHEET_TYPE = RenderType.entitySolid(BED_SHEET);
   private static final RenderType BANNER_SHEET_TYPE = RenderType.entityNoOutline(BANNER_SHEET);
   private static final RenderType SHIELD_SHEET_TYPE = RenderType.entityNoOutline(SHIELD_SHEET);
   private static final RenderType SIGN_SHEET_TYPE = RenderType.entityCutoutNoCull(SIGN_SHEET);
   private static final RenderType CHEST_SHEET_TYPE = RenderType.entityCutout(CHEST_SHEET);
   private static final RenderType ARMOR_TRIMS_SHEET_TYPE = RenderType.armorCutoutNoCull(ARMOR_TRIMS_SHEET);
   private static final RenderType ARMOR_TRIMS_DECAL_SHEET_TYPE = RenderType.createArmorDecalCutoutNoCull(ARMOR_TRIMS_SHEET);
   private static final RenderType SOLID_BLOCK_SHEET = RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS);
   private static final RenderType CUTOUT_BLOCK_SHEET = RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS);
   private static final RenderType TRANSLUCENT_ITEM_CULL_BLOCK_SHEET = RenderType.itemEntityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);
   public static final Material DEFAULT_SHULKER_TEXTURE_LOCATION = createShulkerMaterial(ResourceLocation.withDefaultNamespace("shulker"));
   public static final List<Material> SHULKER_TEXTURE_LOCATION = Arrays.stream(DyeColor.values())
      .sorted(Comparator.comparingInt(DyeColor::getId))
      .map(Sheets::createShulkerMaterial)
      .collect(ImmutableList.toImmutableList());
   public static final Map<WoodType, Material> SIGN_MATERIALS = WoodType.values().collect(Collectors.toMap(Function.identity(), Sheets::createSignMaterial));
   public static final Map<WoodType, Material> HANGING_SIGN_MATERIALS = WoodType.values()
      .collect(Collectors.toMap(Function.identity(), Sheets::createHangingSignMaterial));
   public static final Material BANNER_BASE = new Material(BANNER_SHEET, ResourceLocation.withDefaultNamespace("entity/banner/base"));
   public static final Material SHIELD_BASE = new Material(SHIELD_SHEET, ResourceLocation.withDefaultNamespace("entity/shield/base"));
   private static final Map<ResourceLocation, Material> BANNER_MATERIALS = new HashMap<>();
   private static final Map<ResourceLocation, Material> SHIELD_MATERIALS = new HashMap<>();
   public static final Map<ResourceKey<DecoratedPotPattern>, Material> DECORATED_POT_MATERIALS = BuiltInRegistries.DECORATED_POT_PATTERN
      .listElements()
      .collect(Collectors.toMap(Holder.Reference::key, arg0_m29c197eb09d2887f -> createDecoratedPotMaterial(arg0_m29c197eb09d2887f.value().assetId())));
   public static final Material DECORATED_POT_BASE = createDecoratedPotMaterial(ResourceLocation.withDefaultNamespace("decorated_pot_base"));
   public static final Material DECORATED_POT_SIDE = createDecoratedPotMaterial(ResourceLocation.withDefaultNamespace("decorated_pot_side"));
   private static final Material[] BED_TEXTURES = Arrays.stream(DyeColor.values())
      .sorted(Comparator.comparingInt(DyeColor::getId))
      .map(Sheets::createBedMaterial)
      .toArray(Material[]::new);
   public static final Material CHEST_TRAP_LOCATION = chestMaterial("trapped");
   public static final Material CHEST_TRAP_LOCATION_LEFT = chestMaterial("trapped_left");
   public static final Material CHEST_TRAP_LOCATION_RIGHT = chestMaterial("trapped_right");
   public static final Material CHEST_XMAS_LOCATION = chestMaterial("christmas");
   public static final Material CHEST_XMAS_LOCATION_LEFT = chestMaterial("christmas_left");
   public static final Material CHEST_XMAS_LOCATION_RIGHT = chestMaterial("christmas_right");
   public static final Material CHEST_LOCATION = chestMaterial("normal");
   public static final Material CHEST_LOCATION_LEFT = chestMaterial("normal_left");
   public static final Material CHEST_LOCATION_RIGHT = chestMaterial("normal_right");
   public static final Material ENDER_CHEST_LOCATION = chestMaterial("ender");

   public static RenderType bedSheet() {
      return BED_SHEET_TYPE;
   }

   public static Material getShulkerBoxMaterial(DyeColor arg0_mc9adb2df226e97a1) {
      return SHULKER_TEXTURE_LOCATION.get(arg0_mc9adb2df226e97a1.getId());
   }

   public static RenderType translucentItemSheet() {
      return TRANSLUCENT_ITEM_CULL_BLOCK_SHEET;
   }

   public static Material createBedMaterial(DyeColor arg0_m7e046b4a0861389b) {
      return createBedMaterial(colorToResourceMaterial(arg0_m7e046b4a0861389b));
   }

   public static RenderType signSheet() {
      return SIGN_SHEET_TYPE;
   }

   public static RenderType shieldSheet() {
      return SHIELD_SHEET_TYPE;
   }

   private static Material chooseMaterial(
      ChestType arg0_m743bbc122c25e048, Material arg1_m743bbc122c25e048, Material arg2_m743bbc122c25e048, Material arg3_m743bbc122c25e048
   ) {
      switch (arg0_m743bbc122c25e048) {
         case LEFT:
            return arg2_m743bbc122c25e048;
         case RIGHT:
            return arg3_m743bbc122c25e048;
         case SINGLE:
         default:
            return arg1_m743bbc122c25e048;
      }
   }

   public static ResourceLocation colorToShulkerMaterial(DyeColor arg0_m7655f79bfe513a7c) {
      return ResourceLocation.withDefaultNamespace("shulker_" + arg0_m7655f79bfe513a7c.getName());
   }

   public static Material getBedMaterial(DyeColor arg0_mc08fadd6747b6512) {
      return BED_TEXTURES[arg0_mc08fadd6747b6512.getId()];
   }

   public static Material getBannerMaterial(Holder<BannerPattern> arg0_ma4e8b42befa97900) {
      return BANNER_MATERIALS.computeIfAbsent(arg0_ma4e8b42befa97900.value().assetId(), arg0_m6b015c745f807200 -> {
         ResourceLocation local1_1_m6b015c745f807200 = arg0_m6b015c745f807200.withPrefix("entity/banner/");
         return new Material(BANNER_SHEET, local1_1_m6b015c745f807200);
      });
   }

   public static Material chooseMaterial(BlockEntity arg0_mee7c0be5ff88755d, ChestType arg1_mee7c0be5ff88755d, boolean arg2_mee7c0be5ff88755d) {
      if (arg0_mee7c0be5ff88755d instanceof EnderChestBlockEntity) {
         return ENDER_CHEST_LOCATION;
      } else if (arg2_mee7c0be5ff88755d) {
         return chooseMaterial(arg1_mee7c0be5ff88755d, CHEST_XMAS_LOCATION, CHEST_XMAS_LOCATION_LEFT, CHEST_XMAS_LOCATION_RIGHT);
      } else {
         return arg0_mee7c0be5ff88755d instanceof TrappedChestBlockEntity
            ? chooseMaterial(arg1_mee7c0be5ff88755d, CHEST_TRAP_LOCATION, CHEST_TRAP_LOCATION_LEFT, CHEST_TRAP_LOCATION_RIGHT)
            : chooseMaterial(arg1_mee7c0be5ff88755d, CHEST_LOCATION, CHEST_LOCATION_LEFT, CHEST_LOCATION_RIGHT);
      }
   }

   private static Material createHangingSignMaterial(WoodType arg0_mc1c9532b830da524) {
      return createHangingSignMaterial(ResourceLocation.withDefaultNamespace(arg0_mc1c9532b830da524.name()));
   }

   private static Material createSignMaterial(WoodType arg0_ma53598697dc70b5f) {
      return createSignMaterial(ResourceLocation.withDefaultNamespace(arg0_ma53598697dc70b5f.name()));
   }

   public static RenderType cutoutBlockSheet() {
      return CUTOUT_BLOCK_SHEET;
   }

   public static Material createShulkerMaterial(ResourceLocation arg0_m6890e21ba9073c0c) {
      return new Material(SHULKER_SHEET, arg0_m6890e21ba9073c0c.withPrefix("entity/shulker/"));
   }

   public static RenderType hangingSignSheet() {
      return SIGN_SHEET_TYPE;
   }

   public static Material createBedMaterial(ResourceLocation arg0_m9e7295b87c58365a) {
      return new Material(BED_SHEET, arg0_m9e7295b87c58365a.withPrefix("entity/bed/"));
   }

   public static Material createSignMaterial(ResourceLocation arg0_mda90533040231658) {
      return new Material(SIGN_SHEET, arg0_mda90533040231658.withPrefix("entity/signs/"));
   }

   public static RenderType shulkerBoxSheet() {
      return SHULKER_BOX_SHEET_TYPE;
   }

   public static Material getSignMaterial(WoodType arg0_m33ea5e23915b90e9) {
      return SIGN_MATERIALS.get(arg0_m33ea5e23915b90e9);
   }

   public static Material chestMaterial(ResourceLocation arg0_m977f009fe4c2856f) {
      return new Material(CHEST_SHEET, arg0_m977f009fe4c2856f.withPrefix("entity/chest/"));
   }

   public static RenderType armorTrimsSheet(boolean arg0_me087383ab6e808e8) {
      return arg0_me087383ab6e808e8 ? ARMOR_TRIMS_DECAL_SHEET_TYPE : ARMOR_TRIMS_SHEET_TYPE;
   }

   private static Material createDecoratedPotMaterial(ResourceLocation arg0_m8a4fba3344e03b36) {
      return new Material(DECORATED_POT_SHEET, arg0_m8a4fba3344e03b36.withPrefix("entity/decorated_pot/"));
   }

   public static RenderType bannerSheet() {
      return BANNER_SHEET_TYPE;
   }

   public static Material getShieldMaterial(Holder<BannerPattern> arg0_me854624891ea5032) {
      return SHIELD_MATERIALS.computeIfAbsent(arg0_me854624891ea5032.value().assetId(), arg0_md94052fb874fac0f -> {
         ResourceLocation local1_1_md94052fb874fac0f = arg0_md94052fb874fac0f.withPrefix("entity/shield/");
         return new Material(SHIELD_SHEET, local1_1_md94052fb874fac0f);
      });
   }

   public static Material getHangingSignMaterial(WoodType arg0_mfae52cf59c7b7b3c) {
      return HANGING_SIGN_MATERIALS.get(arg0_mfae52cf59c7b7b3c);
   }

   public static ResourceLocation colorToResourceMaterial(DyeColor arg0_m95257acc232ad088) {
      return ResourceLocation.withDefaultNamespace(arg0_m95257acc232ad088.getName());
   }

   public static RenderType chestSheet() {
      return CHEST_SHEET_TYPE;
   }

   @Nullable
   public static Material getDecoratedPotMaterial(@Nullable ResourceKey<DecoratedPotPattern> arg0_maeda352869801607) {
      return arg0_maeda352869801607 == null ? null : DECORATED_POT_MATERIALS.get(arg0_maeda352869801607);
   }

   private static Material chestMaterial(String arg0_m648c31616c99c0cf) {
      return new Material(CHEST_SHEET, ResourceLocation.withDefaultNamespace("entity/chest/" + arg0_m648c31616c99c0cf));
   }

   public static Material createShulkerMaterial(DyeColor arg0_mc61b017e84159611) {
      return createShulkerMaterial(colorToShulkerMaterial(arg0_mc61b017e84159611));
   }

   public static Material createHangingSignMaterial(ResourceLocation arg0_m211842fb02112e54) {
      return new Material(SIGN_SHEET, arg0_m211842fb02112e54.withPrefix("entity/signs/hanging/"));
   }

   public static RenderType solidBlockSheet() {
      return SOLID_BLOCK_SHEET;
   }
}
