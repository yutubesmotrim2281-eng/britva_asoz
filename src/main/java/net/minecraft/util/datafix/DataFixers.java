package net.minecraft.util.datafix;

import com.google.common.collect.ImmutableMap;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.DataFixerBuilder.Result;
import com.mojang.datafixers.schemas.Schema;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.util.datafix.fixes.AbstractArrowPickupFix;
import net.minecraft.util.datafix.fixes.AddFlagIfNotPresentFix;
import net.minecraft.util.datafix.fixes.AddNewChoices;
import net.minecraft.util.datafix.fixes.AdvancementsFix;
import net.minecraft.util.datafix.fixes.AdvancementsRenameFix;
import net.minecraft.util.datafix.fixes.AreaEffectCloudPotionFix;
import net.minecraft.util.datafix.fixes.AttributeIdPrefixFix;
import net.minecraft.util.datafix.fixes.AttributeModifierIdFix;
import net.minecraft.util.datafix.fixes.AttributesRenameLegacy;
import net.minecraft.util.datafix.fixes.BannerEntityCustomNameToOverrideComponentFix;
import net.minecraft.util.datafix.fixes.BannerPatternFormatFix;
import net.minecraft.util.datafix.fixes.BedItemColorFix;
import net.minecraft.util.datafix.fixes.BeehiveFieldRenameFix;
import net.minecraft.util.datafix.fixes.BiomeFix;
import net.minecraft.util.datafix.fixes.BitStorageAlignFix;
import net.minecraft.util.datafix.fixes.BlendingDataFix;
import net.minecraft.util.datafix.fixes.BlendingDataRemoveFromNetherEndFix;
import net.minecraft.util.datafix.fixes.BlockEntityBannerColorFix;
import net.minecraft.util.datafix.fixes.BlockEntityBlockStateFix;
import net.minecraft.util.datafix.fixes.BlockEntityCustomNameToComponentFix;
import net.minecraft.util.datafix.fixes.BlockEntityFurnaceBurnTimeFix;
import net.minecraft.util.datafix.fixes.BlockEntityIdFix;
import net.minecraft.util.datafix.fixes.BlockEntityJukeboxFix;
import net.minecraft.util.datafix.fixes.BlockEntityKeepPacked;
import net.minecraft.util.datafix.fixes.BlockEntityRenameFix;
import net.minecraft.util.datafix.fixes.BlockEntitySignDoubleSidedEditableTextFix;
import net.minecraft.util.datafix.fixes.BlockEntitySignTextStrictJsonFix;
import net.minecraft.util.datafix.fixes.BlockEntityUUIDFix;
import net.minecraft.util.datafix.fixes.BlockNameFlatteningFix;
import net.minecraft.util.datafix.fixes.BlockPosFormatAndRenamesFix;
import net.minecraft.util.datafix.fixes.BlockRenameFix;
import net.minecraft.util.datafix.fixes.BlockStateStructureTemplateFix;
import net.minecraft.util.datafix.fixes.BoatSplitFix;
import net.minecraft.util.datafix.fixes.CarvingStepRemoveFix;
import net.minecraft.util.datafix.fixes.CauldronRenameFix;
import net.minecraft.util.datafix.fixes.CavesAndCliffsRenames;
import net.minecraft.util.datafix.fixes.ChestedHorsesInventoryZeroIndexingFix;
import net.minecraft.util.datafix.fixes.ChunkBedBlockEntityInjecterFix;
import net.minecraft.util.datafix.fixes.ChunkBiomeFix;
import net.minecraft.util.datafix.fixes.ChunkDeleteIgnoredLightDataFix;
import net.minecraft.util.datafix.fixes.ChunkDeleteLightFix;
import net.minecraft.util.datafix.fixes.ChunkHeightAndBiomeFix;
import net.minecraft.util.datafix.fixes.ChunkLightRemoveFix;
import net.minecraft.util.datafix.fixes.ChunkPalettedStorageFix;
import net.minecraft.util.datafix.fixes.ChunkProtoTickListFix;
import net.minecraft.util.datafix.fixes.ChunkRenamesFix;
import net.minecraft.util.datafix.fixes.ChunkStatusFix;
import net.minecraft.util.datafix.fixes.ChunkStatusFix2;
import net.minecraft.util.datafix.fixes.ChunkStructuresTemplateRenameFix;
import net.minecraft.util.datafix.fixes.ChunkToProtochunkFix;
import net.minecraft.util.datafix.fixes.ContainerBlockEntityLockPredicateFix;
import net.minecraft.util.datafix.fixes.CriteriaRenameFix;
import net.minecraft.util.datafix.fixes.CustomModelDataExpandFix;
import net.minecraft.util.datafix.fixes.DecoratedPotFieldRenameFix;
import net.minecraft.util.datafix.fixes.DropInvalidSignDataFix;
import net.minecraft.util.datafix.fixes.DyeItemRenameFix;
import net.minecraft.util.datafix.fixes.EffectDurationFix;
import net.minecraft.util.datafix.fixes.EmptyItemInHotbarFix;
import net.minecraft.util.datafix.fixes.EmptyItemInVillagerTradeFix;
import net.minecraft.util.datafix.fixes.EntityAttributeBaseValueFix;
import net.minecraft.util.datafix.fixes.EntityBlockStateFix;
import net.minecraft.util.datafix.fixes.EntityBrushableBlockFieldsRenameFix;
import net.minecraft.util.datafix.fixes.EntityCatSplitFix;
import net.minecraft.util.datafix.fixes.EntityCodSalmonFix;
import net.minecraft.util.datafix.fixes.EntityCustomNameToComponentFix;
import net.minecraft.util.datafix.fixes.EntityElderGuardianSplitFix;
import net.minecraft.util.datafix.fixes.EntityEquipmentToArmorAndHandFix;
import net.minecraft.util.datafix.fixes.EntityFieldsRenameFix;
import net.minecraft.util.datafix.fixes.EntityHealthFix;
import net.minecraft.util.datafix.fixes.EntityHorseSaddleFix;
import net.minecraft.util.datafix.fixes.EntityHorseSplitFix;
import net.minecraft.util.datafix.fixes.EntityIdFix;
import net.minecraft.util.datafix.fixes.EntityItemFrameDirectionFix;
import net.minecraft.util.datafix.fixes.EntityMinecartIdentifiersFix;
import net.minecraft.util.datafix.fixes.EntityPaintingItemFrameDirectionFix;
import net.minecraft.util.datafix.fixes.EntityPaintingMotiveFix;
import net.minecraft.util.datafix.fixes.EntityProjectileOwnerFix;
import net.minecraft.util.datafix.fixes.EntityPufferfishRenameFix;
import net.minecraft.util.datafix.fixes.EntityRavagerRenameFix;
import net.minecraft.util.datafix.fixes.EntityRedundantChanceTagsFix;
import net.minecraft.util.datafix.fixes.EntityRidingToPassengersFix;
import net.minecraft.util.datafix.fixes.EntityShulkerRotationFix;
import net.minecraft.util.datafix.fixes.EntitySkeletonSplitFix;
import net.minecraft.util.datafix.fixes.EntityStringUuidFix;
import net.minecraft.util.datafix.fixes.EntityTheRenameningFix;
import net.minecraft.util.datafix.fixes.EntityTippedArrowFix;
import net.minecraft.util.datafix.fixes.EntityUUIDFix;
import net.minecraft.util.datafix.fixes.EntityVariantFix;
import net.minecraft.util.datafix.fixes.EntityWolfColorFix;
import net.minecraft.util.datafix.fixes.EntityZombieSplitFix;
import net.minecraft.util.datafix.fixes.EntityZombieVillagerTypeFix;
import net.minecraft.util.datafix.fixes.EntityZombifiedPiglinRenameFix;
import net.minecraft.util.datafix.fixes.EquippableAssetRenameFix;
import net.minecraft.util.datafix.fixes.FeatureFlagRemoveFix;
import net.minecraft.util.datafix.fixes.FilteredBooksFix;
import net.minecraft.util.datafix.fixes.FireResistantToDamageResistantComponentFix;
import net.minecraft.util.datafix.fixes.FixProjectileStoredItem;
import net.minecraft.util.datafix.fixes.FoodToConsumableFix;
import net.minecraft.util.datafix.fixes.ForcePoiRebuild;
import net.minecraft.util.datafix.fixes.FurnaceRecipeFix;
import net.minecraft.util.datafix.fixes.GoatHornIdFix;
import net.minecraft.util.datafix.fixes.GossipUUIDFix;
import net.minecraft.util.datafix.fixes.HeightmapRenamingFix;
import net.minecraft.util.datafix.fixes.HorseBodyArmorItemFix;
import net.minecraft.util.datafix.fixes.IglooMetadataRemovalFix;
import net.minecraft.util.datafix.fixes.InvalidBlockEntityLockFix;
import net.minecraft.util.datafix.fixes.InvalidLockComponentFix;
import net.minecraft.util.datafix.fixes.ItemBannerColorFix;
import net.minecraft.util.datafix.fixes.ItemCustomNameToComponentFix;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.ItemLoreFix;
import net.minecraft.util.datafix.fixes.ItemPotionFix;
import net.minecraft.util.datafix.fixes.ItemRemoveBlockEntityTagFix;
import net.minecraft.util.datafix.fixes.ItemRenameFix;
import net.minecraft.util.datafix.fixes.ItemShulkerBoxColorFix;
import net.minecraft.util.datafix.fixes.ItemSpawnEggFix;
import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix;
import net.minecraft.util.datafix.fixes.ItemStackCustomNameToOverrideComponentFix;
import net.minecraft.util.datafix.fixes.ItemStackEnchantmentNamesFix;
import net.minecraft.util.datafix.fixes.ItemStackMapIdFix;
import net.minecraft.util.datafix.fixes.ItemStackSpawnEggFix;
import net.minecraft.util.datafix.fixes.ItemStackTheFlatteningFix;
import net.minecraft.util.datafix.fixes.ItemStackUUIDFix;
import net.minecraft.util.datafix.fixes.ItemWaterPotionFix;
import net.minecraft.util.datafix.fixes.ItemWrittenBookPagesStrictJsonFix;
import net.minecraft.util.datafix.fixes.JigsawPropertiesFix;
import net.minecraft.util.datafix.fixes.JigsawRotationFix;
import net.minecraft.util.datafix.fixes.JukeboxTicksSinceSongStartedFix;
import net.minecraft.util.datafix.fixes.LeavesFix;
import net.minecraft.util.datafix.fixes.LegacyDragonFightFix;
import net.minecraft.util.datafix.fixes.LevelDataGeneratorOptionsFix;
import net.minecraft.util.datafix.fixes.LevelFlatGeneratorInfoFix;
import net.minecraft.util.datafix.fixes.LevelLegacyWorldGenSettingsFix;
import net.minecraft.util.datafix.fixes.LevelUUIDFix;
import net.minecraft.util.datafix.fixes.LockComponentPredicateFix;
import net.minecraft.util.datafix.fixes.LodestoneCompassComponentFix;
import net.minecraft.util.datafix.fixes.MapBannerBlockPosFormatFix;
import net.minecraft.util.datafix.fixes.MapIdFix;
import net.minecraft.util.datafix.fixes.MemoryExpiryDataFix;
import net.minecraft.util.datafix.fixes.MissingDimensionFix;
import net.minecraft.util.datafix.fixes.MobEffectIdFix;
import net.minecraft.util.datafix.fixes.MobSpawnerEntityIdentifiersFix;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.NamespacedTypeRenameFix;
import net.minecraft.util.datafix.fixes.NewVillageFix;
import net.minecraft.util.datafix.fixes.ObjectiveDisplayNameFix;
import net.minecraft.util.datafix.fixes.ObjectiveRenderTypeFix;
import net.minecraft.util.datafix.fixes.OminousBannerBlockEntityRenameFix;
import net.minecraft.util.datafix.fixes.OminousBannerRarityFix;
import net.minecraft.util.datafix.fixes.OminousBannerRenameFix;
import net.minecraft.util.datafix.fixes.OptionsAccessibilityOnboardFix;
import net.minecraft.util.datafix.fixes.OptionsAddTextBackgroundFix;
import net.minecraft.util.datafix.fixes.OptionsAmbientOcclusionFix;
import net.minecraft.util.datafix.fixes.OptionsForceVBOFix;
import net.minecraft.util.datafix.fixes.OptionsKeyLwjgl3Fix;
import net.minecraft.util.datafix.fixes.OptionsKeyTranslationFix;
import net.minecraft.util.datafix.fixes.OptionsLowerCaseLanguageFix;
import net.minecraft.util.datafix.fixes.OptionsMenuBlurrinessFix;
import net.minecraft.util.datafix.fixes.OptionsProgrammerArtFix;
import net.minecraft.util.datafix.fixes.OptionsRenameFieldFix;
import net.minecraft.util.datafix.fixes.OverreachingTickFix;
import net.minecraft.util.datafix.fixes.ParticleUnflatteningFix;
import net.minecraft.util.datafix.fixes.PlayerHeadBlockProfileFix;
import net.minecraft.util.datafix.fixes.PlayerUUIDFix;
import net.minecraft.util.datafix.fixes.PoiTypeRemoveFix;
import net.minecraft.util.datafix.fixes.PoiTypeRenameFix;
import net.minecraft.util.datafix.fixes.PrimedTntBlockStateFixer;
import net.minecraft.util.datafix.fixes.ProjectileStoredWeaponFix;
import net.minecraft.util.datafix.fixes.RandomSequenceSettingsFix;
import net.minecraft.util.datafix.fixes.RecipesFix;
import net.minecraft.util.datafix.fixes.RecipesRenameningFix;
import net.minecraft.util.datafix.fixes.RedstoneWireConnectionsFix;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.fixes.RemapChunkStatusFix;
import net.minecraft.util.datafix.fixes.RemoveEmptyItemInBrushableBlockFix;
import net.minecraft.util.datafix.fixes.RemoveGolemGossipFix;
import net.minecraft.util.datafix.fixes.RenameEnchantmentsFix;
import net.minecraft.util.datafix.fixes.RenamedCoralFansFix;
import net.minecraft.util.datafix.fixes.RenamedCoralFix;
import net.minecraft.util.datafix.fixes.ReorganizePoi;
import net.minecraft.util.datafix.fixes.SavedDataFeaturePoolElementFix;
import net.minecraft.util.datafix.fixes.SavedDataUUIDFix;
import net.minecraft.util.datafix.fixes.ScoreboardDisplaySlotFix;
import net.minecraft.util.datafix.fixes.SpawnerDataFix;
import net.minecraft.util.datafix.fixes.StatsCounterFix;
import net.minecraft.util.datafix.fixes.StatsRenameFix;
import net.minecraft.util.datafix.fixes.StructureReferenceCountFix;
import net.minecraft.util.datafix.fixes.StructureSettingsFlattenFix;
import net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix;
import net.minecraft.util.datafix.fixes.TeamDisplayNameFix;
import net.minecraft.util.datafix.fixes.TippedArrowPotionToItemFix;
import net.minecraft.util.datafix.fixes.TrappedChestBlockEntityFix;
import net.minecraft.util.datafix.fixes.TrialSpawnerConfigFix;
import net.minecraft.util.datafix.fixes.TrialSpawnerConfigInRegistryFix;
import net.minecraft.util.datafix.fixes.VariantRenameFix;
import net.minecraft.util.datafix.fixes.VillagerDataFix;
import net.minecraft.util.datafix.fixes.VillagerFollowRangeFix;
import net.minecraft.util.datafix.fixes.VillagerRebuildLevelAndXpFix;
import net.minecraft.util.datafix.fixes.VillagerSetCanPickUpLootFix;
import net.minecraft.util.datafix.fixes.VillagerTradeFix;
import net.minecraft.util.datafix.fixes.WallPropertyFix;
import net.minecraft.util.datafix.fixes.WeaponSmithChestLootTableFix;
import net.minecraft.util.datafix.fixes.WorldGenSettingsDisallowOldCustomWorldsFix;
import net.minecraft.util.datafix.fixes.WorldGenSettingsFix;
import net.minecraft.util.datafix.fixes.WorldGenSettingsHeightAndBiomeFix;
import net.minecraft.util.datafix.fixes.WriteAndReadFix;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.datafix.schemas.V100;
import net.minecraft.util.datafix.schemas.V102;
import net.minecraft.util.datafix.schemas.V1022;
import net.minecraft.util.datafix.schemas.V106;
import net.minecraft.util.datafix.schemas.V107;
import net.minecraft.util.datafix.schemas.V1125;
import net.minecraft.util.datafix.schemas.V135;
import net.minecraft.util.datafix.schemas.V143;
import net.minecraft.util.datafix.schemas.V1451;
import net.minecraft.util.datafix.schemas.V1451_2;
import net.minecraft.util.datafix.schemas.V1451_3;
import net.minecraft.util.datafix.schemas.V1451_4;
import net.minecraft.util.datafix.schemas.V1451_5;
import net.minecraft.util.datafix.schemas.V1451_6;
import net.minecraft.util.datafix.schemas.V1460;
import net.minecraft.util.datafix.schemas.V1466;
import net.minecraft.util.datafix.schemas.V1470;
import net.minecraft.util.datafix.schemas.V1481;
import net.minecraft.util.datafix.schemas.V1483;
import net.minecraft.util.datafix.schemas.V1486;
import net.minecraft.util.datafix.schemas.V1510;
import net.minecraft.util.datafix.schemas.V1800;
import net.minecraft.util.datafix.schemas.V1801;
import net.minecraft.util.datafix.schemas.V1904;
import net.minecraft.util.datafix.schemas.V1906;
import net.minecraft.util.datafix.schemas.V1909;
import net.minecraft.util.datafix.schemas.V1920;
import net.minecraft.util.datafix.schemas.V1928;
import net.minecraft.util.datafix.schemas.V1929;
import net.minecraft.util.datafix.schemas.V1931;
import net.minecraft.util.datafix.schemas.V2100;
import net.minecraft.util.datafix.schemas.V2501;
import net.minecraft.util.datafix.schemas.V2502;
import net.minecraft.util.datafix.schemas.V2505;
import net.minecraft.util.datafix.schemas.V2509;
import net.minecraft.util.datafix.schemas.V2519;
import net.minecraft.util.datafix.schemas.V2522;
import net.minecraft.util.datafix.schemas.V2551;
import net.minecraft.util.datafix.schemas.V2568;
import net.minecraft.util.datafix.schemas.V2684;
import net.minecraft.util.datafix.schemas.V2686;
import net.minecraft.util.datafix.schemas.V2688;
import net.minecraft.util.datafix.schemas.V2707;
import net.minecraft.util.datafix.schemas.V2831;
import net.minecraft.util.datafix.schemas.V2832;
import net.minecraft.util.datafix.schemas.V3076;
import net.minecraft.util.datafix.schemas.V3078;
import net.minecraft.util.datafix.schemas.V3081;
import net.minecraft.util.datafix.schemas.V3082;
import net.minecraft.util.datafix.schemas.V3083;
import net.minecraft.util.datafix.schemas.V3202;
import net.minecraft.util.datafix.schemas.V3203;
import net.minecraft.util.datafix.schemas.V3204;
import net.minecraft.util.datafix.schemas.V3325;
import net.minecraft.util.datafix.schemas.V3326;
import net.minecraft.util.datafix.schemas.V3327;
import net.minecraft.util.datafix.schemas.V3328;
import net.minecraft.util.datafix.schemas.V3438;
import net.minecraft.util.datafix.schemas.V3448;
import net.minecraft.util.datafix.schemas.V3682;
import net.minecraft.util.datafix.schemas.V3683;
import net.minecraft.util.datafix.schemas.V3685;
import net.minecraft.util.datafix.schemas.V3689;
import net.minecraft.util.datafix.schemas.V3799;
import net.minecraft.util.datafix.schemas.V3807;
import net.minecraft.util.datafix.schemas.V3808;
import net.minecraft.util.datafix.schemas.V3808_1;
import net.minecraft.util.datafix.schemas.V3808_2;
import net.minecraft.util.datafix.schemas.V3816;
import net.minecraft.util.datafix.schemas.V3818;
import net.minecraft.util.datafix.schemas.V3818_3;
import net.minecraft.util.datafix.schemas.V3818_4;
import net.minecraft.util.datafix.schemas.V3818_5;
import net.minecraft.util.datafix.schemas.V3825;
import net.minecraft.util.datafix.schemas.V3938;
import net.minecraft.util.datafix.schemas.V4059;
import net.minecraft.util.datafix.schemas.V4067;
import net.minecraft.util.datafix.schemas.V4070;
import net.minecraft.util.datafix.schemas.V4071;
import net.minecraft.util.datafix.schemas.V501;
import net.minecraft.util.datafix.schemas.V700;
import net.minecraft.util.datafix.schemas.V701;
import net.minecraft.util.datafix.schemas.V702;
import net.minecraft.util.datafix.schemas.V703;
import net.minecraft.util.datafix.schemas.V704;
import net.minecraft.util.datafix.schemas.V705;
import net.minecraft.util.datafix.schemas.V808;
import net.minecraft.util.datafix.schemas.V99;
import net.minecraft.util.datafix.schemas.V2571;
import net.minecraft.util.datafix.fixes.EntitySalmonSizeFix;
import net.minecraft.util.datafix.schemas.V2704;
import net.minecraft.util.datafix.fixes.ZombieVillagerRebuildXpFix;
import net.minecraft.util.datafix.fixes.BlockEntityShulkerBoxColorFix;
import net.minecraft.util.datafix.fixes.EntityShulkerColorFix;
import net.minecraft.util.datafix.fixes.CatTypeFix;
import net.minecraft.util.datafix.schemas.V1451_1;
import net.minecraft.util.datafix.fixes.ColorlessShulkerEntityFix;
import net.minecraft.util.datafix.fixes.StriderGravityFix;
import net.minecraft.util.datafix.fixes.EntityGoatMissingStateFix;
import net.minecraft.util.datafix.schemas.V2842;
import net.minecraft.util.datafix.fixes.EntityArmorStandSilentFix;
import net.minecraft.util.datafix.fixes.FilteredSignsFix;

public class DataFixers {
   private static final BiFunction<Integer, Schema, Schema> SAME = Schema::new;
   private static final BiFunction<Integer, Schema, Schema> SAME_NAMESPACED = NamespacedSchema::new;
   private static final Result DATA_FIXER = createFixerUpper();
   public static final int BLENDING_VERSION = 4185;

   private static UnaryOperator<String> createRenamerNoNamespace(Map<String, String> arg0_mbbc5322953fe9586) {
      return arg1_m082420558e74d32c -> arg0_mbbc5322953fe9586.getOrDefault(arg1_m082420558e74d32c, arg1_m082420558e74d32c);
   }

   public static DataFixer getDataFixer() {
      return DATA_FIXER.fixer();
   }

   private DataFixers() {
   }

   private static Result createFixerUpper() {
      DataFixerBuilder local0_0_md083879ac3d4543b = new DataFixerBuilder(SharedConstants.getCurrentVersion().getDataVersion().getVersion());
      addFixers(local0_0_md083879ac3d4543b);
      return local0_0_md083879ac3d4543b.build();
   }

   private static UnaryOperator<String> createRenamer(Map<String, String> arg0_m5f40e43b8436059f) {
      return arg1_mff8dd8c6c9054d51 -> arg0_m5f40e43b8436059f.getOrDefault(NamespacedSchema.ensureNamespaced(arg1_mff8dd8c6c9054d51), arg1_mff8dd8c6c9054d51);
   }

   private static UnaryOperator<String> createRenamer(String arg0_m9f75a6bbbcdb236f, String arg1_m9f75a6bbbcdb236f) {
      return arg2_m67ce266922ef61ab -> Objects.equals(NamespacedSchema.ensureNamespaced(arg2_m67ce266922ef61ab), arg0_m9f75a6bbbcdb236f)
         ? arg1_m9f75a6bbbcdb236f
         : arg2_m67ce266922ef61ab;
   }

   public static CompletableFuture<?> optimize(Set<TypeReference> arg0_m1f5ab83ecadccffc) {
      if (arg0_m1f5ab83ecadccffc.isEmpty()) {
         return CompletableFuture.completedFuture(null);
      }

      Executor local1_2_m1f5ab83ecadccffc = Executors.newSingleThreadExecutor(
         new ThreadFactoryBuilder().setNameFormat("Datafixer Bootstrap").setDaemon(true).setPriority(1).build()
      );
      return DATA_FIXER.optimize(arg0_m1f5ab83ecadccffc, local1_2_m1f5ab83ecadccffc);
   }

   private static void addFixers(DataFixerBuilder arg0_mf7d0e56a4fef6e92) {
      arg0_mf7d0e56a4fef6e92.addSchema(99, V99::new);
      Schema local1_1_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(100, V100::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityEquipmentToArmorAndHandFix(local1_1_mf7d0e56a4fef6e92, true));
      Schema local2_2_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(101, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntitySignTextStrictJsonFix(local2_2_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new VillagerSetCanPickUpLootFix(local2_2_mf7d0e56a4fef6e92));
      Schema local3_3_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(102, V102::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemIdFix(local3_3_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemPotionFix(local3_3_mf7d0e56a4fef6e92, false));
      Schema local4_4_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(105, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemSpawnEggFix(local4_4_mf7d0e56a4fef6e92, true));
      Schema local5_5_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(106, V106::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new MobSpawnerEntityIdentifiersFix(local5_5_mf7d0e56a4fef6e92, true));
      Schema local6_6_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(107, V107::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityMinecartIdentifiersFix(local6_6_mf7d0e56a4fef6e92));
      Schema local7_7_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(108, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityStringUuidFix(local7_7_mf7d0e56a4fef6e92, true));
      Schema local8_8_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(109, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityHealthFix(local8_8_mf7d0e56a4fef6e92, true));
      Schema local9_9_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(110, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityHorseSaddleFix(local9_9_mf7d0e56a4fef6e92, true));
      Schema local10_10_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(111, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityPaintingItemFrameDirectionFix(local10_10_mf7d0e56a4fef6e92, true));
      Schema local11_11_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(113, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityRedundantChanceTagsFix(local11_11_mf7d0e56a4fef6e92, true));
      Schema local12_12_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(135, V135::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityRidingToPassengersFix(local12_12_mf7d0e56a4fef6e92, true));
      Schema local13_13_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(143, V143::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityTippedArrowFix(local13_13_mf7d0e56a4fef6e92, true));
      Schema local14_14_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(147, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.EntityArmorStandSilentFix(local14_14_mf7d0e56a4fef6e92, true));
      Schema local15_15_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(165, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemWrittenBookPagesStrictJsonFix(local15_15_mf7d0e56a4fef6e92, true));
      Schema local16_16_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(501, V501::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local16_16_mf7d0e56a4fef6e92, "Add 1.10 entities fix", References.ENTITY));
      Schema local17_17_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(502, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local17_17_mf7d0e56a4fef6e92,
            "cooked_fished item renamer",
            arg0_m63b69ff270953c15 -> Objects.equals(NamespacedSchema.ensureNamespaced(arg0_m63b69ff270953c15), "minecraft:cooked_fished")
               ? "minecraft:cooked_fish"
               : arg0_m63b69ff270953c15
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityZombieVillagerTypeFix(local17_17_mf7d0e56a4fef6e92, false));
      Schema local18_18_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(505, SAME);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsForceVBOFix(local18_18_mf7d0e56a4fef6e92, false));
      Schema local19_19_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(700, V700::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityElderGuardianSplitFix(local19_19_mf7d0e56a4fef6e92, true));
      Schema local20_20_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(701, V701::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntitySkeletonSplitFix(local20_20_mf7d0e56a4fef6e92, true));
      Schema local21_21_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(702, V702::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityZombieSplitFix(local21_21_mf7d0e56a4fef6e92));
      Schema local22_22_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(703, V703::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityHorseSplitFix(local22_22_mf7d0e56a4fef6e92, true));
      Schema local23_23_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(704, V704::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityIdFix(local23_23_mf7d0e56a4fef6e92, true));
      Schema local24_24_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(705, V705::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityIdFix(local24_24_mf7d0e56a4fef6e92, true));
      Schema local25_25_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(804, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemBannerColorFix(local25_25_mf7d0e56a4fef6e92, true));
      Schema local26_26_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(806, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemWaterPotionFix(local26_26_mf7d0e56a4fef6e92, false));
      Schema local27_27_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(808, V808::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local27_27_mf7d0e56a4fef6e92, "added shulker box", References.BLOCK_ENTITY));
      Schema local28_28_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(808, 1, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.EntityShulkerColorFix(local28_28_mf7d0e56a4fef6e92, false));
      Schema local29_29_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(813, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemShulkerBoxColorFix(local29_29_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.BlockEntityShulkerBoxColorFix(local29_29_mf7d0e56a4fef6e92, false));
      Schema local30_30_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(816, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsLowerCaseLanguageFix(local30_30_mf7d0e56a4fef6e92, false));
      Schema local31_31_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(820, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local31_31_mf7d0e56a4fef6e92, "totem item renamer", createRenamer("minecraft:totem", "minecraft:totem_of_undying"))
      );
      Schema local32_32_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1022, V1022::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new WriteAndReadFix(local32_32_mf7d0e56a4fef6e92, "added shoulder entities to players", References.PLAYER));
      Schema local33_33_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1125, V1125::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkBedBlockEntityInjecterFix(local33_33_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(new BedItemColorFix(local33_33_mf7d0e56a4fef6e92, false));
      Schema local34_34_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1344, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsKeyLwjgl3Fix(local34_34_mf7d0e56a4fef6e92, false));
      Schema local35_35_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1446, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsKeyTranslationFix(local35_35_mf7d0e56a4fef6e92, false));
      Schema local36_36_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1450, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockStateStructureTemplateFix(local36_36_mf7d0e56a4fef6e92, false));
      Schema local37_37_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1451, V1451::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local37_37_mf7d0e56a4fef6e92, "AddTrappedChestFix", References.BLOCK_ENTITY));
      Schema local38_38_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1451, 1, net.minecraft.util.datafix.schemas.V1451_1::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkPalettedStorageFix(local38_38_mf7d0e56a4fef6e92, true));
      Schema local39_39_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1451, 2, V1451_2::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityBlockStateFix(local39_39_mf7d0e56a4fef6e92, true));
      Schema local40_40_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1451, 3, V1451_3::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityBlockStateFix(local40_40_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemStackMapIdFix(local40_40_mf7d0e56a4fef6e92, false));
      Schema local41_41_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1451, 4, V1451_4::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockNameFlatteningFix(local41_41_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemStackTheFlatteningFix(local41_41_mf7d0e56a4fef6e92, false));
      Schema local42_42_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1451, 5, V1451_5::new);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new ItemRemoveBlockEntityTagFix(
            local42_42_mf7d0e56a4fef6e92,
            false,
            Set.of(
               "minecraft:noteblock",
               "minecraft:flower_pot",
               "minecraft:dandelion",
               "minecraft:poppy",
               "minecraft:blue_orchid",
               "minecraft:allium",
               "minecraft:azure_bluet",
               "minecraft:red_tulip",
               "minecraft:orange_tulip",
               "minecraft:white_tulip",
               "minecraft:pink_tulip",
               "minecraft:oxeye_daisy",
               "minecraft:cactus",
               "minecraft:brown_mushroom",
               "minecraft:red_mushroom",
               "minecraft:oak_sapling",
               "minecraft:spruce_sapling",
               "minecraft:birch_sapling",
               "minecraft:jungle_sapling",
               "minecraft:acacia_sapling",
               "minecraft:dark_oak_sapling",
               "minecraft:dead_bush",
               "minecraft:fern"
            )
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local42_42_mf7d0e56a4fef6e92, "RemoveNoteBlockFlowerPotFix", References.BLOCK_ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemStackSpawnEggFix(local42_42_mf7d0e56a4fef6e92, false, "minecraft:spawn_egg"));
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityWolfColorFix(local42_42_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityBannerColorFix(local42_42_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new LevelFlatGeneratorInfoFix(local42_42_mf7d0e56a4fef6e92, false));
      Schema local43_43_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1451, 6, V1451_6::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new StatsCounterFix(local43_43_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityJukeboxFix(local43_43_mf7d0e56a4fef6e92, false));
      Schema local44_44_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1451, 7, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new VillagerTradeFix(local44_44_mf7d0e56a4fef6e92));
      Schema local45_45_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1456, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityItemFrameDirectionFix(local45_45_mf7d0e56a4fef6e92, false));
      Schema local46_46_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1458, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityCustomNameToComponentFix(local46_46_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemCustomNameToComponentFix(local46_46_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityCustomNameToComponentFix(local46_46_mf7d0e56a4fef6e92, false));
      Schema local47_47_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1460, V1460::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityPaintingMotiveFix(local47_47_mf7d0e56a4fef6e92, false));
      Schema local48_48_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1466, V1466::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local48_48_mf7d0e56a4fef6e92, "Add DUMMY block entity", References.BLOCK_ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkToProtochunkFix(local48_48_mf7d0e56a4fef6e92, true));
      Schema local49_49_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1470, V1470::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local49_49_mf7d0e56a4fef6e92, "Add 1.13 entities fix", References.ENTITY));
      Schema local50_50_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1474, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.ColorlessShulkerEntityFix(local50_50_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local50_50_mf7d0e56a4fef6e92,
            "Colorless shulker block fixer",
            arg0_m960272c3ebbc04b1 -> Objects.equals(NamespacedSchema.ensureNamespaced(arg0_m960272c3ebbc04b1), "minecraft:purple_shulker_box")
               ? "minecraft:shulker_box"
               : arg0_m960272c3ebbc04b1
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local50_50_mf7d0e56a4fef6e92,
            "Colorless shulker item fixer",
            arg0_mede3e346afc4bba7 -> Objects.equals(NamespacedSchema.ensureNamespaced(arg0_mede3e346afc4bba7), "minecraft:purple_shulker_box")
               ? "minecraft:shulker_box"
               : arg0_mede3e346afc4bba7
         )
      );
      Schema local51_51_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1475, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local51_51_mf7d0e56a4fef6e92,
            "Flowing fixer",
            createRenamer(ImmutableMap.of("minecraft:flowing_water", "minecraft:water", "minecraft:flowing_lava", "minecraft:lava"))
         )
      );
      Schema local52_52_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1480, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(BlockRenameFix.create(local52_52_mf7d0e56a4fef6e92, "Rename coral blocks", createRenamer(RenamedCoralFix.RENAMED_IDS)));
      arg0_mf7d0e56a4fef6e92.addFixer(ItemRenameFix.create(local52_52_mf7d0e56a4fef6e92, "Rename coral items", createRenamer(RenamedCoralFix.RENAMED_IDS)));
      Schema local53_53_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1481, V1481::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local53_53_mf7d0e56a4fef6e92, "Add conduit", References.BLOCK_ENTITY));
      Schema local54_54_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1483, V1483::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityPufferfishRenameFix(local54_54_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local54_54_mf7d0e56a4fef6e92, "Rename pufferfish egg item", createRenamer(EntityPufferfishRenameFix.RENAMED_IDS))
      );
      Schema local55_55_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1484, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local55_55_mf7d0e56a4fef6e92,
            "Rename seagrass items",
            createRenamer(ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass"))
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local55_55_mf7d0e56a4fef6e92,
            "Rename seagrass blocks",
            createRenamer(ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass"))
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(new HeightmapRenamingFix(local55_55_mf7d0e56a4fef6e92, false));
      Schema local56_56_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1486, V1486::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityCodSalmonFix(local56_56_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local56_56_mf7d0e56a4fef6e92, "Rename cod/salmon egg items", createRenamer(EntityCodSalmonFix.RENAMED_EGG_IDS))
      );
      Schema local57_57_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1487, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local57_57_mf7d0e56a4fef6e92,
            "Rename prismarine_brick(s)_* blocks",
            createRenamer(
               ImmutableMap.of(
                  "minecraft:prismarine_bricks_slab",
                  "minecraft:prismarine_brick_slab",
                  "minecraft:prismarine_bricks_stairs",
                  "minecraft:prismarine_brick_stairs"
               )
            )
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local57_57_mf7d0e56a4fef6e92,
            "Rename prismarine_brick(s)_* items",
            createRenamer(
               ImmutableMap.of(
                  "minecraft:prismarine_bricks_slab",
                  "minecraft:prismarine_brick_slab",
                  "minecraft:prismarine_bricks_stairs",
                  "minecraft:prismarine_brick_stairs"
               )
            )
         )
      );
      Schema local58_58_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1488, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local58_58_mf7d0e56a4fef6e92,
            "Rename kelp/kelptop",
            createRenamer(ImmutableMap.of("minecraft:kelp_top", "minecraft:kelp", "minecraft:kelp", "minecraft:kelp_plant"))
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local58_58_mf7d0e56a4fef6e92, "Rename kelptop", createRenamer("minecraft:kelp_top", "minecraft:kelp"))
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamedEntityFix(
            local58_58_mf7d0e56a4fef6e92, false, "Command block block entity custom name fix", References.BLOCK_ENTITY, "minecraft:command_block"
         ) {
            @Override
            protected Typed<?> fix(Typed<?> arg0_ma2f50e83fad95b81) {
               return arg0_ma2f50e83fad95b81.update(DSL.remainderFinder(), EntityCustomNameToComponentFix::fixTagCustomName);
            }
         }
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamedEntityFix(local58_58_mf7d0e56a4fef6e92, false, "Command block minecart custom name fix", References.ENTITY, "minecraft:commandblock_minecart") {
            @Override
            protected Typed<?> fix(Typed<?> arg0_mf5c0e1adb2da1c66) {
               return arg0_mf5c0e1adb2da1c66.update(DSL.remainderFinder(), EntityCustomNameToComponentFix::fixTagCustomName);
            }
         }
      );
      arg0_mf7d0e56a4fef6e92.addFixer(new IglooMetadataRemovalFix(local58_58_mf7d0e56a4fef6e92, false));
      Schema local59_59_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1490, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(local59_59_mf7d0e56a4fef6e92, "Rename melon_block", createRenamer("minecraft:melon_block", "minecraft:melon"))
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local59_59_mf7d0e56a4fef6e92,
            "Rename melon_block/melon/speckled_melon",
            createRenamer(
               ImmutableMap.of(
                  "minecraft:melon_block",
                  "minecraft:melon",
                  "minecraft:melon",
                  "minecraft:melon_slice",
                  "minecraft:speckled_melon",
                  "minecraft:glistering_melon_slice"
               )
            )
         )
      );
      Schema local60_60_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1492, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkStructuresTemplateRenameFix(local60_60_mf7d0e56a4fef6e92, false));
      Schema local61_61_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1494, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemStackEnchantmentNamesFix(local61_61_mf7d0e56a4fef6e92, false));
      Schema local62_62_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1496, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new LeavesFix(local62_62_mf7d0e56a4fef6e92, false));
      Schema local63_63_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1500, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityKeepPacked(local63_63_mf7d0e56a4fef6e92, false));
      Schema local64_64_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1501, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new AdvancementsFix(local64_64_mf7d0e56a4fef6e92, false));
      Schema local65_65_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1502, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(local65_65_mf7d0e56a4fef6e92, "Recipes fix", References.RECIPE, createRenamer(RecipesFix.RECIPES))
      );
      Schema local66_66_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1506, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new LevelDataGeneratorOptionsFix(local66_66_mf7d0e56a4fef6e92, false));
      Schema local67_67_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1510, V1510::new);
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(local67_67_mf7d0e56a4fef6e92, "Block renamening fix", createRenamer(EntityTheRenameningFix.RENAMED_BLOCKS))
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local67_67_mf7d0e56a4fef6e92, "Item renamening fix", createRenamer(EntityTheRenameningFix.RENAMED_ITEMS))
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(local67_67_mf7d0e56a4fef6e92, "Recipes renamening fix", References.RECIPE, createRenamer(RecipesRenameningFix.RECIPES))
      );
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityTheRenameningFix(local67_67_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(
         new StatsRenameFix(
            local67_67_mf7d0e56a4fef6e92,
            "SwimStatsRenameFix",
            ImmutableMap.of("minecraft:swim_one_cm", "minecraft:walk_on_water_one_cm", "minecraft:dive_one_cm", "minecraft:walk_under_water_one_cm")
         )
      );
      Schema local68_68_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1514, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ObjectiveDisplayNameFix(local68_68_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new TeamDisplayNameFix(local68_68_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new ObjectiveRenderTypeFix(local68_68_mf7d0e56a4fef6e92, false));
      Schema local69_69_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1515, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(local69_69_mf7d0e56a4fef6e92, "Rename coral fan blocks", createRenamer(RenamedCoralFansFix.RENAMED_IDS))
      );
      Schema local70_70_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1624, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new TrappedChestBlockEntityFix(local70_70_mf7d0e56a4fef6e92, false));
      Schema local71_71_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1800, V1800::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local71_71_mf7d0e56a4fef6e92, "Added 1.14 mobs fix", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(ItemRenameFix.create(local71_71_mf7d0e56a4fef6e92, "Rename dye items", createRenamer(DyeItemRenameFix.RENAMED_IDS)));
      Schema local72_72_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1801, V1801::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local72_72_mf7d0e56a4fef6e92, "Added Illager Beast", References.ENTITY));
      Schema local73_73_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1802, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local73_73_mf7d0e56a4fef6e92,
            "Rename sign blocks & stone slabs",
            createRenamer(
               ImmutableMap.of(
                  "minecraft:stone_slab",
                  "minecraft:smooth_stone_slab",
                  "minecraft:sign",
                  "minecraft:oak_sign",
                  "minecraft:wall_sign",
                  "minecraft:oak_wall_sign"
               )
            )
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local73_73_mf7d0e56a4fef6e92,
            "Rename sign item & stone slabs",
            createRenamer(ImmutableMap.of("minecraft:stone_slab", "minecraft:smooth_stone_slab", "minecraft:sign", "minecraft:oak_sign"))
         )
      );
      Schema local74_74_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1803, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemLoreFix(local74_74_mf7d0e56a4fef6e92, false));
      Schema local75_75_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1904, V1904::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local75_75_mf7d0e56a4fef6e92, "Added Cats", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityCatSplitFix(local75_75_mf7d0e56a4fef6e92, false));
      Schema local76_76_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1905, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkStatusFix(local76_76_mf7d0e56a4fef6e92, false));
      Schema local77_77_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1906, V1906::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local77_77_mf7d0e56a4fef6e92, "Add POI Blocks", References.BLOCK_ENTITY));
      Schema local78_78_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1909, V1909::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local78_78_mf7d0e56a4fef6e92, "Add jigsaw", References.BLOCK_ENTITY));
      Schema local79_79_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1911, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkStatusFix2(local79_79_mf7d0e56a4fef6e92, false));
      Schema local80_80_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1914, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new WeaponSmithChestLootTableFix(local80_80_mf7d0e56a4fef6e92, false));
      Schema local81_81_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1917, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.CatTypeFix(local81_81_mf7d0e56a4fef6e92, false));
      Schema local82_82_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1918, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new VillagerDataFix(local82_82_mf7d0e56a4fef6e92, "minecraft:villager"));
      arg0_mf7d0e56a4fef6e92.addFixer(new VillagerDataFix(local82_82_mf7d0e56a4fef6e92, "minecraft:zombie_villager"));
      Schema local83_83_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1920, V1920::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new NewVillageFix(local83_83_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local83_83_mf7d0e56a4fef6e92, "Add campfire", References.BLOCK_ENTITY));
      Schema local84_84_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1925, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new MapIdFix(local84_84_mf7d0e56a4fef6e92, false));
      Schema local85_85_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1928, V1928::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityRavagerRenameFix(local85_85_mf7d0e56a4fef6e92, true));
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local85_85_mf7d0e56a4fef6e92, "Rename ravager egg item", createRenamer(EntityRavagerRenameFix.RENAMED_IDS))
      );
      Schema local86_86_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1929, V1929::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local86_86_mf7d0e56a4fef6e92, "Add Wandering Trader and Trader Llama", References.ENTITY));
      Schema local87_87_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1931, V1931::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local87_87_mf7d0e56a4fef6e92, "Added Fox", References.ENTITY));
      Schema local88_88_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1936, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsAddTextBackgroundFix(local88_88_mf7d0e56a4fef6e92, false));
      Schema local89_89_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1946, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ReorganizePoi(local89_89_mf7d0e56a4fef6e92, false));
      Schema local90_90_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1948, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OminousBannerRenameFix(local90_90_mf7d0e56a4fef6e92));
      Schema local91_91_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1953, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OminousBannerBlockEntityRenameFix(local91_91_mf7d0e56a4fef6e92, false));
      Schema local92_92_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1955, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new VillagerRebuildLevelAndXpFix(local92_92_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.ZombieVillagerRebuildXpFix(local92_92_mf7d0e56a4fef6e92, false));
      Schema local93_93_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1961, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkLightRemoveFix(local93_93_mf7d0e56a4fef6e92, false));
      Schema local94_94_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(1963, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new RemoveGolemGossipFix(local94_94_mf7d0e56a4fef6e92, false));
      Schema local95_95_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2100, V2100::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local95_95_mf7d0e56a4fef6e92, "Added Bee and Bee Stinger", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local95_95_mf7d0e56a4fef6e92, "Add beehive", References.BLOCK_ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(
            local95_95_mf7d0e56a4fef6e92, "Rename sugar recipe", References.RECIPE, createRenamer("minecraft:sugar", "minecraft:sugar_from_sugar_cane")
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new AdvancementsRenameFix(
            local95_95_mf7d0e56a4fef6e92,
            false,
            "Rename sugar recipe advancement",
            createRenamer("minecraft:recipes/misc/sugar", "minecraft:recipes/misc/sugar_from_sugar_cane")
         )
      );
      Schema local96_96_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2202, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkBiomeFix(local96_96_mf7d0e56a4fef6e92, false));
      Schema local97_97_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2209, SAME_NAMESPACED);
      UnaryOperator<String> local98_98_mf7d0e56a4fef6e92 = createRenamer("minecraft:bee_hive", "minecraft:beehive");
      arg0_mf7d0e56a4fef6e92.addFixer(ItemRenameFix.create(local97_97_mf7d0e56a4fef6e92, "Rename bee_hive item to beehive", local98_98_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new PoiTypeRenameFix(local97_97_mf7d0e56a4fef6e92, "Rename bee_hive poi to beehive", local98_98_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(BlockRenameFix.create(local97_97_mf7d0e56a4fef6e92, "Rename bee_hive block to beehive", local98_98_mf7d0e56a4fef6e92));
      Schema local99_99_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2211, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new StructureReferenceCountFix(local99_99_mf7d0e56a4fef6e92, false));
      Schema local100_100_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2218, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ForcePoiRebuild(local100_100_mf7d0e56a4fef6e92, false));
      Schema local101_101_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2501, V2501::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new FurnaceRecipeFix(local101_101_mf7d0e56a4fef6e92, true));
      Schema local102_102_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2502, V2502::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local102_102_mf7d0e56a4fef6e92, "Added Hoglin", References.ENTITY));
      Schema local103_103_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2503, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new WallPropertyFix(local103_103_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(
         new AdvancementsRenameFix(
            local103_103_mf7d0e56a4fef6e92,
            false,
            "Composter category change",
            createRenamer("minecraft:recipes/misc/composter", "minecraft:recipes/decorations/composter")
         )
      );
      Schema local104_104_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2505, V2505::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local104_104_mf7d0e56a4fef6e92, "Added Piglin", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new MemoryExpiryDataFix(local104_104_mf7d0e56a4fef6e92, "minecraft:villager"));
      Schema local105_105_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2508, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local105_105_mf7d0e56a4fef6e92,
            "Renamed fungi items to fungus",
            createRenamer(ImmutableMap.of("minecraft:warped_fungi", "minecraft:warped_fungus", "minecraft:crimson_fungi", "minecraft:crimson_fungus"))
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local105_105_mf7d0e56a4fef6e92,
            "Renamed fungi blocks to fungus",
            createRenamer(ImmutableMap.of("minecraft:warped_fungi", "minecraft:warped_fungus", "minecraft:crimson_fungi", "minecraft:crimson_fungus"))
         )
      );
      Schema local106_106_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2509, V2509::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityZombifiedPiglinRenameFix(local106_106_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local106_106_mf7d0e56a4fef6e92, "Rename zombie pigman egg item", createRenamer(EntityZombifiedPiglinRenameFix.RENAMED_IDS))
      );
      Schema local107_107_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2511, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityProjectileOwnerFix(local107_107_mf7d0e56a4fef6e92));
      Schema local108_108_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2514, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityUUIDFix(local108_108_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityUUIDFix(local108_108_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new PlayerUUIDFix(local108_108_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new LevelUUIDFix(local108_108_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new SavedDataUUIDFix(local108_108_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemStackUUIDFix(local108_108_mf7d0e56a4fef6e92));
      Schema local109_109_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2516, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new GossipUUIDFix(local109_109_mf7d0e56a4fef6e92, "minecraft:villager"));
      arg0_mf7d0e56a4fef6e92.addFixer(new GossipUUIDFix(local109_109_mf7d0e56a4fef6e92, "minecraft:zombie_villager"));
      Schema local110_110_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2518, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new JigsawPropertiesFix(local110_110_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(new JigsawRotationFix(local110_110_mf7d0e56a4fef6e92, false));
      Schema local111_111_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2519, V2519::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local111_111_mf7d0e56a4fef6e92, "Added Strider", References.ENTITY));
      Schema local112_112_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2522, V2522::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local112_112_mf7d0e56a4fef6e92, "Added Zoglin", References.ENTITY));
      Schema local113_113_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2523, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new AttributesRenameLegacy(
            local113_113_mf7d0e56a4fef6e92,
            "Attribute renames",
            createRenamerNoNamespace(
               ImmutableMap.<String, String>builder()
                  .put("generic.maxHealth", "minecraft:generic.max_health")
                  .put("Max Health", "minecraft:generic.max_health")
                  .put("zombie.spawnReinforcements", "minecraft:zombie.spawn_reinforcements")
                  .put("Spawn Reinforcements Chance", "minecraft:zombie.spawn_reinforcements")
                  .put("horse.jumpStrength", "minecraft:horse.jump_strength")
                  .put("Jump Strength", "minecraft:horse.jump_strength")
                  .put("generic.followRange", "minecraft:generic.follow_range")
                  .put("Follow Range", "minecraft:generic.follow_range")
                  .put("generic.knockbackResistance", "minecraft:generic.knockback_resistance")
                  .put("Knockback Resistance", "minecraft:generic.knockback_resistance")
                  .put("generic.movementSpeed", "minecraft:generic.movement_speed")
                  .put("Movement Speed", "minecraft:generic.movement_speed")
                  .put("generic.flyingSpeed", "minecraft:generic.flying_speed")
                  .put("Flying Speed", "minecraft:generic.flying_speed")
                  .put("generic.attackDamage", "minecraft:generic.attack_damage")
                  .put("generic.attackKnockback", "minecraft:generic.attack_knockback")
                  .put("generic.attackSpeed", "minecraft:generic.attack_speed")
                  .put("generic.armorToughness", "minecraft:generic.armor_toughness")
                  .build()
            )
         )
      );
      Schema local114_114_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2527, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new BitStorageAlignFix(local114_114_mf7d0e56a4fef6e92));
      Schema local115_115_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2528, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local115_115_mf7d0e56a4fef6e92,
            "Rename soul fire torch and soul fire lantern",
            createRenamer(ImmutableMap.of("minecraft:soul_fire_torch", "minecraft:soul_torch", "minecraft:soul_fire_lantern", "minecraft:soul_lantern"))
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local115_115_mf7d0e56a4fef6e92,
            "Rename soul fire torch and soul fire lantern",
            createRenamer(
               ImmutableMap.of(
                  "minecraft:soul_fire_torch",
                  "minecraft:soul_torch",
                  "minecraft:soul_fire_wall_torch",
                  "minecraft:soul_wall_torch",
                  "minecraft:soul_fire_lantern",
                  "minecraft:soul_lantern"
               )
            )
         )
      );
      Schema local116_116_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2529, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.StriderGravityFix(local116_116_mf7d0e56a4fef6e92, false));
      Schema local117_117_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2531, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new RedstoneWireConnectionsFix(local117_117_mf7d0e56a4fef6e92));
      Schema local118_118_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2533, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new VillagerFollowRangeFix(local118_118_mf7d0e56a4fef6e92));
      Schema local119_119_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2535, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityShulkerRotationFix(local119_119_mf7d0e56a4fef6e92));
      Schema local120_120_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2538, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new LevelLegacyWorldGenSettingsFix(local120_120_mf7d0e56a4fef6e92));
      Schema local121_121_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2550, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new WorldGenSettingsFix(local121_121_mf7d0e56a4fef6e92));
      Schema local122_122_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2551, V2551::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new WriteAndReadFix(local122_122_mf7d0e56a4fef6e92, "add types to WorldGenData", References.WORLD_GEN_SETTINGS));
      Schema local123_123_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2552, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(
            local123_123_mf7d0e56a4fef6e92, "Nether biome rename", References.BIOME, createRenamer("minecraft:nether", "minecraft:nether_wastes")
         )
      );
      Schema local124_124_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2553, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(local124_124_mf7d0e56a4fef6e92, "Biomes fix", References.BIOME, createRenamer(BiomeFix.BIOMES))
      );
      Schema local125_125_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2558, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new MissingDimensionFix(local125_125_mf7d0e56a4fef6e92, false));
      arg0_mf7d0e56a4fef6e92.addFixer(
         new OptionsRenameFieldFix(local125_125_mf7d0e56a4fef6e92, false, "Rename swapHands setting", "key_key.swapHands", "key_key.swapOffhand")
      );
      Schema local126_126_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2568, V2568::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local126_126_mf7d0e56a4fef6e92, "Added Piglin Brute", References.ENTITY));
      Schema local127_127_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2571, V2571::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local127_127_mf7d0e56a4fef6e92, "Added Goat", References.ENTITY));
      Schema local128_128_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2679, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new CauldronRenameFix(local128_128_mf7d0e56a4fef6e92, false));
      Schema local129_129_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2680, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local129_129_mf7d0e56a4fef6e92, "Renamed grass path item to dirt path", createRenamer("minecraft:grass_path", "minecraft:dirt_path")
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local129_129_mf7d0e56a4fef6e92, "Renamed grass path block to dirt path", createRenamer("minecraft:grass_path", "minecraft:dirt_path")
         )
      );
      Schema local130_130_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2684, V2684::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local130_130_mf7d0e56a4fef6e92, "Added Sculk Sensor", References.BLOCK_ENTITY));
      Schema local131_131_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2686, V2686::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local131_131_mf7d0e56a4fef6e92, "Added Axolotl", References.ENTITY));
      Schema local132_132_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2688, V2688::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local132_132_mf7d0e56a4fef6e92, "Added Glow Squid", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local132_132_mf7d0e56a4fef6e92, "Added Glow Item Frame", References.ENTITY));
      Schema local133_133_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2690, SAME_NAMESPACED);
      ImmutableMap<String, String> local134_134_mf7d0e56a4fef6e92 = ImmutableMap.<String, String>builder()
         .put("minecraft:weathered_copper_block", "minecraft:oxidized_copper_block")
         .put("minecraft:semi_weathered_copper_block", "minecraft:weathered_copper_block")
         .put("minecraft:lightly_weathered_copper_block", "minecraft:exposed_copper_block")
         .put("minecraft:weathered_cut_copper", "minecraft:oxidized_cut_copper")
         .put("minecraft:semi_weathered_cut_copper", "minecraft:weathered_cut_copper")
         .put("minecraft:lightly_weathered_cut_copper", "minecraft:exposed_cut_copper")
         .put("minecraft:weathered_cut_copper_stairs", "minecraft:oxidized_cut_copper_stairs")
         .put("minecraft:semi_weathered_cut_copper_stairs", "minecraft:weathered_cut_copper_stairs")
         .put("minecraft:lightly_weathered_cut_copper_stairs", "minecraft:exposed_cut_copper_stairs")
         .put("minecraft:weathered_cut_copper_slab", "minecraft:oxidized_cut_copper_slab")
         .put("minecraft:semi_weathered_cut_copper_slab", "minecraft:weathered_cut_copper_slab")
         .put("minecraft:lightly_weathered_cut_copper_slab", "minecraft:exposed_cut_copper_slab")
         .put("minecraft:waxed_semi_weathered_copper", "minecraft:waxed_weathered_copper")
         .put("minecraft:waxed_lightly_weathered_copper", "minecraft:waxed_exposed_copper")
         .put("minecraft:waxed_semi_weathered_cut_copper", "minecraft:waxed_weathered_cut_copper")
         .put("minecraft:waxed_lightly_weathered_cut_copper", "minecraft:waxed_exposed_cut_copper")
         .put("minecraft:waxed_semi_weathered_cut_copper_stairs", "minecraft:waxed_weathered_cut_copper_stairs")
         .put("minecraft:waxed_lightly_weathered_cut_copper_stairs", "minecraft:waxed_exposed_cut_copper_stairs")
         .put("minecraft:waxed_semi_weathered_cut_copper_slab", "minecraft:waxed_weathered_cut_copper_slab")
         .put("minecraft:waxed_lightly_weathered_cut_copper_slab", "minecraft:waxed_exposed_cut_copper_slab")
         .build();
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local133_133_mf7d0e56a4fef6e92, "Renamed copper block items to new oxidized terms", createRenamer(local134_134_mf7d0e56a4fef6e92))
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(local133_133_mf7d0e56a4fef6e92, "Renamed copper blocks to new oxidized terms", createRenamer(local134_134_mf7d0e56a4fef6e92))
      );
      Schema local135_135_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2691, SAME_NAMESPACED);
      ImmutableMap<String, String> local136_136_mf7d0e56a4fef6e92 = ImmutableMap.<String, String>builder()
         .put("minecraft:waxed_copper", "minecraft:waxed_copper_block")
         .put("minecraft:oxidized_copper_block", "minecraft:oxidized_copper")
         .put("minecraft:weathered_copper_block", "minecraft:weathered_copper")
         .put("minecraft:exposed_copper_block", "minecraft:exposed_copper")
         .build();
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local135_135_mf7d0e56a4fef6e92, "Rename copper item suffixes", createRenamer(local136_136_mf7d0e56a4fef6e92))
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(local135_135_mf7d0e56a4fef6e92, "Rename copper blocks suffixes", createRenamer(local136_136_mf7d0e56a4fef6e92))
      );
      Schema local137_137_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2693, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new AddFlagIfNotPresentFix(local137_137_mf7d0e56a4fef6e92, References.WORLD_GEN_SETTINGS, "has_increased_height_already", false)
      );
      Schema local138_138_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2696, SAME_NAMESPACED);
      ImmutableMap<String, String> local139_139_mf7d0e56a4fef6e92 = ImmutableMap.<String, String>builder()
         .put("minecraft:grimstone", "minecraft:deepslate")
         .put("minecraft:grimstone_slab", "minecraft:cobbled_deepslate_slab")
         .put("minecraft:grimstone_stairs", "minecraft:cobbled_deepslate_stairs")
         .put("minecraft:grimstone_wall", "minecraft:cobbled_deepslate_wall")
         .put("minecraft:polished_grimstone", "minecraft:polished_deepslate")
         .put("minecraft:polished_grimstone_slab", "minecraft:polished_deepslate_slab")
         .put("minecraft:polished_grimstone_stairs", "minecraft:polished_deepslate_stairs")
         .put("minecraft:polished_grimstone_wall", "minecraft:polished_deepslate_wall")
         .put("minecraft:grimstone_tiles", "minecraft:deepslate_tiles")
         .put("minecraft:grimstone_tile_slab", "minecraft:deepslate_tile_slab")
         .put("minecraft:grimstone_tile_stairs", "minecraft:deepslate_tile_stairs")
         .put("minecraft:grimstone_tile_wall", "minecraft:deepslate_tile_wall")
         .put("minecraft:grimstone_bricks", "minecraft:deepslate_bricks")
         .put("minecraft:grimstone_brick_slab", "minecraft:deepslate_brick_slab")
         .put("minecraft:grimstone_brick_stairs", "minecraft:deepslate_brick_stairs")
         .put("minecraft:grimstone_brick_wall", "minecraft:deepslate_brick_wall")
         .put("minecraft:chiseled_grimstone", "minecraft:chiseled_deepslate")
         .build();
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(local138_138_mf7d0e56a4fef6e92, "Renamed grimstone block items to deepslate", createRenamer(local139_139_mf7d0e56a4fef6e92))
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(local138_138_mf7d0e56a4fef6e92, "Renamed grimstone blocks to deepslate", createRenamer(local139_139_mf7d0e56a4fef6e92))
      );
      Schema local140_140_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2700, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local140_140_mf7d0e56a4fef6e92,
            "Renamed cave vines blocks",
            createRenamer(ImmutableMap.of("minecraft:cave_vines_head", "minecraft:cave_vines", "minecraft:cave_vines_body", "minecraft:cave_vines_plant"))
         )
      );
      Schema local141_141_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2701, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new SavedDataFeaturePoolElementFix(local141_141_mf7d0e56a4fef6e92));
      Schema local142_142_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2702, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new AbstractArrowPickupFix(local142_142_mf7d0e56a4fef6e92));
      Schema local143_143_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2704, V2704::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local143_143_mf7d0e56a4fef6e92, "Added Goat", References.ENTITY));
      Schema local144_144_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2707, V2707::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local144_144_mf7d0e56a4fef6e92, "Added Marker", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(
         new AddFlagIfNotPresentFix(local144_144_mf7d0e56a4fef6e92, References.WORLD_GEN_SETTINGS, "has_increased_height_already", true)
      );
      Schema local145_145_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2710, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new StatsRenameFix(
            local145_145_mf7d0e56a4fef6e92, "Renamed play_one_minute stat to play_time", ImmutableMap.of("minecraft:play_one_minute", "minecraft:play_time")
         )
      );
      Schema local146_146_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2717, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local146_146_mf7d0e56a4fef6e92,
            "Rename azalea_leaves_flowers",
            createRenamer(ImmutableMap.of("minecraft:azalea_leaves_flowers", "minecraft:flowering_azalea_leaves"))
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(
            local146_146_mf7d0e56a4fef6e92,
            "Rename azalea_leaves_flowers items",
            createRenamer(ImmutableMap.of("minecraft:azalea_leaves_flowers", "minecraft:flowering_azalea_leaves"))
         )
      );
      Schema local147_147_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2825, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new AddFlagIfNotPresentFix(local147_147_mf7d0e56a4fef6e92, References.WORLD_GEN_SETTINGS, "has_increased_height_already", false)
      );
      Schema local148_148_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2831, V2831::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new SpawnerDataFix(local148_148_mf7d0e56a4fef6e92));
      Schema local149_149_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2832, V2832::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new WorldGenSettingsHeightAndBiomeFix(local149_149_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkHeightAndBiomeFix(local149_149_mf7d0e56a4fef6e92));
      Schema local150_150_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2833, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new WorldGenSettingsDisallowOldCustomWorldsFix(local150_150_mf7d0e56a4fef6e92));
      Schema local151_151_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2838, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(
            local151_151_mf7d0e56a4fef6e92, "Caves and Cliffs biome renames", References.BIOME, createRenamer(CavesAndCliffsRenames.RENAMES)
         )
      );
      Schema local152_152_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2841, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkProtoTickListFix(local152_152_mf7d0e56a4fef6e92));
      Schema local153_153_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2842, net.minecraft.util.datafix.schemas.V2842::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkRenamesFix(local153_153_mf7d0e56a4fef6e92));
      Schema local154_154_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2843, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OverreachingTickFix(local154_154_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(
            local154_154_mf7d0e56a4fef6e92, "Remove Deep Warm Ocean", References.BIOME, createRenamer("minecraft:deep_warm_ocean", "minecraft:warm_ocean")
         )
      );
      Schema local155_155_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2846, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new AdvancementsRenameFix(
            local155_155_mf7d0e56a4fef6e92,
            false,
            "Rename some C&C part 2 advancements",
            createRenamer(
               ImmutableMap.of(
                  "minecraft:husbandry/play_jukebox_in_meadows",
                  "minecraft:adventure/play_jukebox_in_meadows",
                  "minecraft:adventure/caves_and_cliff",
                  "minecraft:adventure/fall_from_world_height",
                  "minecraft:adventure/ride_strider_in_overworld_lava",
                  "minecraft:nether/ride_strider_in_overworld_lava"
               )
            )
         )
      );
      Schema local156_156_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2852, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new WorldGenSettingsDisallowOldCustomWorldsFix(local156_156_mf7d0e56a4fef6e92));
      Schema local157_157_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2967, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new StructureSettingsFlattenFix(local157_157_mf7d0e56a4fef6e92));
      Schema local158_158_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(2970, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new StructuresBecomeConfiguredFix(local158_158_mf7d0e56a4fef6e92));
      Schema local159_159_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3076, V3076::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local159_159_mf7d0e56a4fef6e92, "Added Sculk Catalyst", References.BLOCK_ENTITY));
      Schema local160_160_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3077, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkDeleteIgnoredLightDataFix(local160_160_mf7d0e56a4fef6e92));
      Schema local161_161_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3078, V3078::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local161_161_mf7d0e56a4fef6e92, "Added Frog", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local161_161_mf7d0e56a4fef6e92, "Added Tadpole", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local161_161_mf7d0e56a4fef6e92, "Added Sculk Shrieker", References.BLOCK_ENTITY));
      Schema local162_162_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3081, V3081::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local162_162_mf7d0e56a4fef6e92, "Added Warden", References.ENTITY));
      Schema local163_163_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3082, V3082::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local163_163_mf7d0e56a4fef6e92, "Added Chest Boat", References.ENTITY));
      Schema local164_164_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3083, V3083::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local164_164_mf7d0e56a4fef6e92, "Added Allay", References.ENTITY));
      Schema local165_165_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3084, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(
            local165_165_mf7d0e56a4fef6e92,
            "game_event_renames_3084",
            References.GAME_EVENT_NAME,
            createRenamer(
               ImmutableMap.<String, String>builder()
                  .put("minecraft:block_press", "minecraft:block_activate")
                  .put("minecraft:block_switch", "minecraft:block_activate")
                  .put("minecraft:block_unpress", "minecraft:block_deactivate")
                  .put("minecraft:block_unswitch", "minecraft:block_deactivate")
                  .put("minecraft:drinking_finish", "minecraft:drink")
                  .put("minecraft:elytra_free_fall", "minecraft:elytra_glide")
                  .put("minecraft:entity_damaged", "minecraft:entity_damage")
                  .put("minecraft:entity_dying", "minecraft:entity_die")
                  .put("minecraft:entity_killed", "minecraft:entity_die")
                  .put("minecraft:mob_interact", "minecraft:entity_interact")
                  .put("minecraft:ravager_roar", "minecraft:entity_roar")
                  .put("minecraft:ring_bell", "minecraft:block_change")
                  .put("minecraft:shulker_close", "minecraft:container_close")
                  .put("minecraft:shulker_open", "minecraft:container_open")
                  .put("minecraft:wolf_shaking", "minecraft:entity_shake")
                  .build()
            )
         )
      );
      Schema local166_166_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3086, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityVariantFix(
            local166_166_mf7d0e56a4fef6e92,
            "Change cat variant type",
            References.ENTITY,
            "minecraft:cat",
            "CatType",
            Util.make(new Int2ObjectOpenHashMap<String>(), arg0_m8f089d287fd40c2f -> {
               arg0_m8f089d287fd40c2f.defaultReturnValue("minecraft:tabby");
               arg0_m8f089d287fd40c2f.put(0, "minecraft:tabby");
               arg0_m8f089d287fd40c2f.put(1, "minecraft:black");
               arg0_m8f089d287fd40c2f.put(2, "minecraft:red");
               arg0_m8f089d287fd40c2f.put(3, "minecraft:siamese");
               arg0_m8f089d287fd40c2f.put(4, "minecraft:british");
               arg0_m8f089d287fd40c2f.put(5, "minecraft:calico");
               arg0_m8f089d287fd40c2f.put(6, "minecraft:persian");
               arg0_m8f089d287fd40c2f.put(7, "minecraft:ragdoll");
               arg0_m8f089d287fd40c2f.put(8, "minecraft:white");
               arg0_m8f089d287fd40c2f.put(9, "minecraft:jellie");
               arg0_m8f089d287fd40c2f.put(10, "minecraft:all_black");
            })::get
         )
      );
      ImmutableMap<String, String> local167_167_mf7d0e56a4fef6e92 = ImmutableMap.<String, String>builder()
         .put("textures/entity/cat/tabby.png", "minecraft:tabby")
         .put("textures/entity/cat/black.png", "minecraft:black")
         .put("textures/entity/cat/red.png", "minecraft:red")
         .put("textures/entity/cat/siamese.png", "minecraft:siamese")
         .put("textures/entity/cat/british_shorthair.png", "minecraft:british")
         .put("textures/entity/cat/calico.png", "minecraft:calico")
         .put("textures/entity/cat/persian.png", "minecraft:persian")
         .put("textures/entity/cat/ragdoll.png", "minecraft:ragdoll")
         .put("textures/entity/cat/white.png", "minecraft:white")
         .put("textures/entity/cat/jellie.png", "minecraft:jellie")
         .put("textures/entity/cat/all_black.png", "minecraft:all_black")
         .build();
      arg0_mf7d0e56a4fef6e92.addFixer(
         new CriteriaRenameFix(
            local166_166_mf7d0e56a4fef6e92,
            "Migrate cat variant advancement",
            "minecraft:husbandry/complete_catalogue",
            arg1_m2286e682a34baf92 -> local167_167_mf7d0e56a4fef6e92.getOrDefault(arg1_m2286e682a34baf92, arg1_m2286e682a34baf92)
         )
      );
      Schema local168_168_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3087, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityVariantFix(
            local168_168_mf7d0e56a4fef6e92,
            "Change frog variant type",
            References.ENTITY,
            "minecraft:frog",
            "Variant",
            Util.make(new Int2ObjectOpenHashMap<String>(), arg0_mc51fb20caedfc294 -> {
               arg0_mc51fb20caedfc294.put(0, "minecraft:temperate");
               arg0_mc51fb20caedfc294.put(1, "minecraft:warm");
               arg0_mc51fb20caedfc294.put(2, "minecraft:cold");
            })::get
         )
      );
      Schema local169_169_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3090, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityFieldsRenameFix(
            local169_169_mf7d0e56a4fef6e92, "EntityPaintingFieldsRenameFix", "minecraft:painting", Map.of("Motive", "variant", "Facing", "facing")
         )
      );
      Schema local170_170_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3093, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.EntityGoatMissingStateFix(local170_170_mf7d0e56a4fef6e92));
      Schema local171_171_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3094, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new GoatHornIdFix(local171_171_mf7d0e56a4fef6e92));
      Schema local172_172_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3097, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new FilteredBooksFix(local172_172_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.FilteredSignsFix(local172_172_mf7d0e56a4fef6e92));
      Map<String, String> local173_173_mf7d0e56a4fef6e92 = Map.of("minecraft:british", "minecraft:british_shorthair");
      arg0_mf7d0e56a4fef6e92.addFixer(
         new VariantRenameFix(local172_172_mf7d0e56a4fef6e92, "Rename british shorthair", References.ENTITY, "minecraft:cat", local173_173_mf7d0e56a4fef6e92)
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new CriteriaRenameFix(
            local172_172_mf7d0e56a4fef6e92,
            "Migrate cat variant advancement for british shorthair",
            "minecraft:husbandry/complete_catalogue",
            arg1_md27c26d6968c7262 -> local173_173_mf7d0e56a4fef6e92.getOrDefault(arg1_md27c26d6968c7262, arg1_md27c26d6968c7262)
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new PoiTypeRemoveFix(
            local172_172_mf7d0e56a4fef6e92, "Remove unpopulated villager PoI types", Set.of("minecraft:unemployed", "minecraft:nitwit")::contains
         )
      );
      Schema local174_174_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3108, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlendingDataRemoveFromNetherEndFix(local174_174_mf7d0e56a4fef6e92));
      Schema local175_175_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3201, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsProgrammerArtFix(local175_175_mf7d0e56a4fef6e92));
      Schema local176_176_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3202, V3202::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local176_176_mf7d0e56a4fef6e92, "Added Hanging Sign", References.BLOCK_ENTITY));
      Schema local177_177_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3203, V3203::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local177_177_mf7d0e56a4fef6e92, "Added Camel", References.ENTITY));
      Schema local178_178_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3204, V3204::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local178_178_mf7d0e56a4fef6e92, "Added Chiseled Bookshelf", References.BLOCK_ENTITY));
      Schema local179_179_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3209, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemStackSpawnEggFix(local179_179_mf7d0e56a4fef6e92, false, "minecraft:pig_spawn_egg"));
      Schema local180_180_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3214, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsAmbientOcclusionFix(local180_180_mf7d0e56a4fef6e92));
      Schema local181_181_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3319, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsAccessibilityOnboardFix(local181_181_mf7d0e56a4fef6e92));
      Schema local182_182_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3322, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new EffectDurationFix(local182_182_mf7d0e56a4fef6e92));
      Schema local183_183_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3325, V3325::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local183_183_mf7d0e56a4fef6e92, "Added displays", References.ENTITY));
      Schema local184_184_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3326, V3326::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local184_184_mf7d0e56a4fef6e92, "Added Sniffer", References.ENTITY));
      Schema local185_185_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3327, V3327::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local185_185_mf7d0e56a4fef6e92, "Archaeology", References.BLOCK_ENTITY));
      Schema local186_186_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3328, V3328::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local186_186_mf7d0e56a4fef6e92, "Added interaction", References.ENTITY));
      Schema local187_187_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3438, V3438::new);
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockEntityRenameFix.create(
            local187_187_mf7d0e56a4fef6e92,
            "Rename Suspicious Sand to Brushable Block",
            createRenamer("minecraft:suspicious_sand", "minecraft:brushable_block")
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(new EntityBrushableBlockFieldsRenameFix(local187_187_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local187_187_mf7d0e56a4fef6e92,
            "Pottery shard renaming",
            createRenamer(
               ImmutableMap.of(
                  "minecraft:pottery_shard_archer",
                  "minecraft:archer_pottery_shard",
                  "minecraft:pottery_shard_prize",
                  "minecraft:prize_pottery_shard",
                  "minecraft:pottery_shard_arms_up",
                  "minecraft:arms_up_pottery_shard",
                  "minecraft:pottery_shard_skull",
                  "minecraft:skull_pottery_shard"
               )
            )
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local187_187_mf7d0e56a4fef6e92, "Added calibrated sculk sensor", References.BLOCK_ENTITY));
      Schema local188_188_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3439, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new BlockEntitySignDoubleSidedEditableTextFix(local188_188_mf7d0e56a4fef6e92, "Updated sign text format for Signs", "minecraft:sign")
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new BlockEntitySignDoubleSidedEditableTextFix(local188_188_mf7d0e56a4fef6e92, "Updated sign text format for Hanging Signs", "minecraft:hanging_sign")
      );
      Schema local189_189_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3440, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new NamespacedTypeRenameFix(
            local189_189_mf7d0e56a4fef6e92,
            "Replace experimental 1.20 overworld",
            References.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST,
            createRenamer("minecraft:overworld_update_1_20", "minecraft:overworld")
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(new FeatureFlagRemoveFix(local189_189_mf7d0e56a4fef6e92, "Remove 1.20 feature toggle", Set.of("minecraft:update_1_20")));
      Schema local190_190_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3447, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         ItemRenameFix.create(
            local190_190_mf7d0e56a4fef6e92,
            "Pottery shard item renaming to Pottery sherd",
            createRenamer(
               Stream.of(
                     "minecraft:angler_pottery_shard",
                     "minecraft:archer_pottery_shard",
                     "minecraft:arms_up_pottery_shard",
                     "minecraft:blade_pottery_shard",
                     "minecraft:brewer_pottery_shard",
                     "minecraft:burn_pottery_shard",
                     "minecraft:danger_pottery_shard",
                     "minecraft:explorer_pottery_shard",
                     "minecraft:friend_pottery_shard",
                     "minecraft:heart_pottery_shard",
                     "minecraft:heartbreak_pottery_shard",
                     "minecraft:howl_pottery_shard",
                     "minecraft:miner_pottery_shard",
                     "minecraft:mourner_pottery_shard",
                     "minecraft:plenty_pottery_shard",
                     "minecraft:prize_pottery_shard",
                     "minecraft:sheaf_pottery_shard",
                     "minecraft:shelter_pottery_shard",
                     "minecraft:skull_pottery_shard",
                     "minecraft:snort_pottery_shard"
                  )
                  .collect(Collectors.toMap(Function.identity(), arg0_mf1485c867e492efe -> arg0_mf1485c867e492efe.replace("_pottery_shard", "_pottery_sherd")))
            )
         )
      );
      Schema local191_191_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3448, V3448::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new DecoratedPotFieldRenameFix(local191_191_mf7d0e56a4fef6e92));
      Schema local192_192_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3450, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new RemapChunkStatusFix(
            local192_192_mf7d0e56a4fef6e92,
            "Remove liquid_carvers and heightmap chunk statuses",
            createRenamer(Map.of("minecraft:liquid_carvers", "minecraft:carvers", "minecraft:heightmaps", "minecraft:spawn"))
         )
      );
      Schema local193_193_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3451, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChunkDeleteLightFix(local193_193_mf7d0e56a4fef6e92));
      Schema local194_194_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3459, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new LegacyDragonFightFix(local194_194_mf7d0e56a4fef6e92));
      Schema local195_195_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3564, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new DropInvalidSignDataFix(local195_195_mf7d0e56a4fef6e92, "Drop invalid sign datafix data", "minecraft:sign"));
      arg0_mf7d0e56a4fef6e92.addFixer(
         new DropInvalidSignDataFix(local195_195_mf7d0e56a4fef6e92, "Drop invalid hanging sign datafix data", "minecraft:hanging_sign")
      );
      Schema local196_196_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3565, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new RandomSequenceSettingsFix(local196_196_mf7d0e56a4fef6e92));
      Schema local197_197_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3566, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ScoreboardDisplaySlotFix(local197_197_mf7d0e56a4fef6e92));
      Schema local198_198_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3568, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new MobEffectIdFix(local198_198_mf7d0e56a4fef6e92));
      Schema local199_199_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3682, V3682::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local199_199_mf7d0e56a4fef6e92, "Added Crafter", References.BLOCK_ENTITY));
      Schema local200_200_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3683, V3683::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new PrimedTntBlockStateFixer(local200_200_mf7d0e56a4fef6e92));
      Schema local201_201_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3685, V3685::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new FixProjectileStoredItem(local201_201_mf7d0e56a4fef6e92));
      Schema local202_202_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3689, V3689::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local202_202_mf7d0e56a4fef6e92, "Added Breeze", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local202_202_mf7d0e56a4fef6e92, "Added Trial Spawner", References.BLOCK_ENTITY));
      Schema local203_203_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3692, SAME_NAMESPACED);
      UnaryOperator<String> local204_204_mf7d0e56a4fef6e92 = createRenamer(Map.of("minecraft:grass", "minecraft:short_grass"));
      arg0_mf7d0e56a4fef6e92.addFixer(
         BlockRenameFix.create(local203_203_mf7d0e56a4fef6e92, "Rename grass block to short_grass", local204_204_mf7d0e56a4fef6e92)
      );
      arg0_mf7d0e56a4fef6e92.addFixer(ItemRenameFix.create(local203_203_mf7d0e56a4fef6e92, "Rename grass item to short_grass", local204_204_mf7d0e56a4fef6e92));
      Schema local205_205_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3799, V3799::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local205_205_mf7d0e56a4fef6e92, "Added Armadillo", References.ENTITY));
      Schema local206_206_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3800, SAME_NAMESPACED);
      UnaryOperator<String> local207_207_mf7d0e56a4fef6e92 = createRenamer(Map.of("minecraft:scute", "minecraft:turtle_scute"));
      arg0_mf7d0e56a4fef6e92.addFixer(ItemRenameFix.create(local206_206_mf7d0e56a4fef6e92, "Rename scute item to turtle_scute", local207_207_mf7d0e56a4fef6e92));
      Schema local208_208_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3803, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new RenameEnchantmentsFix(
            local208_208_mf7d0e56a4fef6e92, "Rename sweeping enchant to sweeping_edge", Map.of("minecraft:sweeping", "minecraft:sweeping_edge")
         )
      );
      Schema local209_209_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3807, V3807::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local209_209_mf7d0e56a4fef6e92, "Added Vault", References.BLOCK_ENTITY));
      Schema local210_210_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3807, 1, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new MapBannerBlockPosFormatFix(local210_210_mf7d0e56a4fef6e92));
      Schema local211_211_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3808, V3808::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new HorseBodyArmorItemFix(local211_211_mf7d0e56a4fef6e92, "minecraft:horse", "ArmorItem", true));
      Schema local212_212_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3808, 1, V3808_1::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new HorseBodyArmorItemFix(local212_212_mf7d0e56a4fef6e92, "minecraft:llama", "DecorItem", false));
      Schema local213_213_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3808, 2, V3808_2::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new HorseBodyArmorItemFix(local213_213_mf7d0e56a4fef6e92, "minecraft:trader_llama", "DecorItem", false));
      Schema local214_214_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3809, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new ChestedHorsesInventoryZeroIndexingFix(local214_214_mf7d0e56a4fef6e92));
      Schema local215_215_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3812, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new FixWolfHealth(local215_215_mf7d0e56a4fef6e92));
      Schema local216_216_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3813, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockPosFormatAndRenamesFix(local216_216_mf7d0e56a4fef6e92));
      Schema local217_217_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3814, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new AttributesRenameLegacy(
            local217_217_mf7d0e56a4fef6e92, "Rename jump strength attribute", createRenamer("minecraft:horse.jump_strength", "minecraft:generic.jump_strength")
         )
      );
      Schema local218_218_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3816, V3816::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local218_218_mf7d0e56a4fef6e92, "Added Bogged", References.ENTITY));
      Schema local219_219_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3818, V3818::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new BeehiveFieldRenameFix(local219_219_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new EmptyItemInHotbarFix(local219_219_mf7d0e56a4fef6e92));
      Schema local220_220_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3818, 1, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new BannerPatternFormatFix(local220_220_mf7d0e56a4fef6e92));
      Schema local221_221_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3818, 2, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new TippedArrowPotionToItemFix(local221_221_mf7d0e56a4fef6e92));
      Schema local222_222_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3818, 3, V3818_3::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new WriteAndReadFix(local222_222_mf7d0e56a4fef6e92, "Inject data component types", References.DATA_COMPONENTS));
      Schema local223_223_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3818, 4, V3818_4::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new ParticleUnflatteningFix(local223_223_mf7d0e56a4fef6e92));
      Schema local224_224_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3818, 5, V3818_5::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemStackComponentizationFix(local224_224_mf7d0e56a4fef6e92));
      Schema local225_225_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3818, 6, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new AreaEffectCloudPotionFix(local225_225_mf7d0e56a4fef6e92));
      Schema local226_226_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3820, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new PlayerHeadBlockProfileFix(local226_226_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new LodestoneCompassComponentFix(local226_226_mf7d0e56a4fef6e92));
      Schema local227_227_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3825, V3825::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new ItemStackCustomNameToOverrideComponentFix(local227_227_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new BannerEntityCustomNameToOverrideComponentFix(local227_227_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new TrialSpawnerConfigFix(local227_227_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local227_227_mf7d0e56a4fef6e92, "Added Ominous Item Spawner", References.ENTITY));
      Schema local228_228_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3828, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new EmptyItemInVillagerTradeFix(local228_228_mf7d0e56a4fef6e92));
      Schema local229_229_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3833, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new RemoveEmptyItemInBrushableBlockFix(local229_229_mf7d0e56a4fef6e92));
      Schema local230_230_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3938, V3938::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new ProjectileStoredWeaponFix(local230_230_mf7d0e56a4fef6e92));
      Schema local231_231_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3939, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new FeatureFlagRemoveFix(local231_231_mf7d0e56a4fef6e92, "Remove 1.21 feature toggle", Set.of("minecraft:update_1_21")));
      Schema local232_232_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3943, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OptionsMenuBlurrinessFix(local232_232_mf7d0e56a4fef6e92));
      Schema local233_233_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(3945, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new AttributeModifierIdFix(local233_233_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new JukeboxTicksSinceSongStartedFix(local233_233_mf7d0e56a4fef6e92));
      Schema local234_234_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4054, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new OminousBannerRarityFix(local234_234_mf7d0e56a4fef6e92));
      Schema local235_235_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4055, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new AttributeIdPrefixFix(local235_235_mf7d0e56a4fef6e92));
      Schema local236_236_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4057, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new CarvingStepRemoveFix(local236_236_mf7d0e56a4fef6e92));
      Schema local237_237_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4059, V4059::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new FoodToConsumableFix(local237_237_mf7d0e56a4fef6e92));
      Schema local238_238_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4061, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new TrialSpawnerConfigInRegistryFix(local238_238_mf7d0e56a4fef6e92));
      Schema local239_239_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4064, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new FireResistantToDamageResistantComponentFix(local239_239_mf7d0e56a4fef6e92));
      Schema local240_240_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4067, V4067::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new BoatSplitFix(local240_240_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(
         new FeatureFlagRemoveFix(local240_240_mf7d0e56a4fef6e92, "Remove Bundle experimental feature flag", Set.of("minecraft:bundle"))
      );
      Schema local241_241_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4068, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new LockComponentPredicateFix(local241_241_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new ContainerBlockEntityLockPredicateFix(local241_241_mf7d0e56a4fef6e92));
      Schema local242_242_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4070, V4070::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local242_242_mf7d0e56a4fef6e92, "Added Pale Oak Boat and Pale Oak Chest Boat", References.ENTITY));
      Schema local243_243_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4071, V4071::new);
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local243_243_mf7d0e56a4fef6e92, "Added Creaking", References.ENTITY));
      arg0_mf7d0e56a4fef6e92.addFixer(new AddNewChoices(local243_243_mf7d0e56a4fef6e92, "Added Creaking Heart", References.BLOCK_ENTITY));
      Schema local244_244_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4081, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new net.minecraft.util.datafix.fixes.EntitySalmonSizeFix(local244_244_mf7d0e56a4fef6e92));
      Schema local245_245_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4173, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityFieldsRenameFix(local245_245_mf7d0e56a4fef6e92, "Rename TNT Minecart fuse", "minecraft:tnt_minecart", Map.of("TNTFuse", "fuse"))
      );
      Schema local246_246_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4175, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new EquippableAssetRenameFix(local246_246_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new CustomModelDataExpandFix(local246_246_mf7d0e56a4fef6e92));
      Schema local247_247_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4176, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new InvalidBlockEntityLockFix(local247_247_mf7d0e56a4fef6e92));
      arg0_mf7d0e56a4fef6e92.addFixer(new InvalidLockComponentFix(local247_247_mf7d0e56a4fef6e92));
      Schema local248_248_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4180, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new FeatureFlagRemoveFix(local248_248_mf7d0e56a4fef6e92, "Remove Winter Drop toggle", Set.of("minecraft:winter_drop")));
      Schema local249_249_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4181, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityFurnaceBurnTimeFix(local249_249_mf7d0e56a4fef6e92, "minecraft:furnace"));
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityFurnaceBurnTimeFix(local249_249_mf7d0e56a4fef6e92, "minecraft:smoker"));
      arg0_mf7d0e56a4fef6e92.addFixer(new BlockEntityFurnaceBurnTimeFix(local249_249_mf7d0e56a4fef6e92, "minecraft:blast_furnace"));
      Schema local250_250_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4185, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(new BlendingDataFix(local250_250_mf7d0e56a4fef6e92));
      Schema local251_251_mf7d0e56a4fef6e92 = arg0_mf7d0e56a4fef6e92.addSchema(4187, SAME_NAMESPACED);
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityAttributeBaseValueFix(
            local251_251_mf7d0e56a4fef6e92,
            "Villager follow range fix undo",
            "minecraft:villager",
            "minecraft:follow_range",
            arg0_m6943d61f95438700 -> arg0_m6943d61f95438700 == 48.0 ? 16.0 : arg0_m6943d61f95438700
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityAttributeBaseValueFix(
            local251_251_mf7d0e56a4fef6e92,
            "Bee follow range fix",
            "minecraft:bee",
            "minecraft:follow_range",
            arg0_mb6b981af624e3cf0 -> arg0_mb6b981af624e3cf0 == 48.0 ? 16.0 : arg0_mb6b981af624e3cf0
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityAttributeBaseValueFix(
            local251_251_mf7d0e56a4fef6e92,
            "Allay follow range fix",
            "minecraft:allay",
            "minecraft:follow_range",
            arg0_maafb65a1344aa69e -> arg0_maafb65a1344aa69e == 48.0 ? 16.0 : arg0_maafb65a1344aa69e
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityAttributeBaseValueFix(
            local251_251_mf7d0e56a4fef6e92,
            "Llama follow range fix",
            "minecraft:llama",
            "minecraft:follow_range",
            arg0_m1742aa4be585ed5d -> arg0_m1742aa4be585ed5d == 40.0 ? 16.0 : arg0_m1742aa4be585ed5d
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityAttributeBaseValueFix(
            local251_251_mf7d0e56a4fef6e92,
            "Piglin Brute follow range fix",
            "minecraft:piglin_brute",
            "minecraft:follow_range",
            arg0_mde4bae3ad443380a -> arg0_mde4bae3ad443380a == 16.0 ? 12.0 : arg0_mde4bae3ad443380a
         )
      );
      arg0_mf7d0e56a4fef6e92.addFixer(
         new EntityAttributeBaseValueFix(
            local251_251_mf7d0e56a4fef6e92,
            "Warden follow range fix",
            "minecraft:warden",
            "minecraft:follow_range",
            arg0_mea980d85137183ee -> arg0_mea980d85137183ee == 16.0 ? 24.0 : arg0_mea980d85137183ee
         )
      );
   }
}
