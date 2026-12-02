package net.minecraft.client.gui.screens.worldselection;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WorldCreationUiState {
   private static final Component DEFAULT_WORLD_NAME = Component.translatable("selectWorld.newWorld");
   private final List<Consumer<WorldCreationUiState>> listeners = new ArrayList<>();
   private String name = DEFAULT_WORLD_NAME.getString();
   private WorldCreationUiState.SelectedGameMode gameMode = WorldCreationUiState.SelectedGameMode.SURVIVAL;
   private Difficulty difficulty = Difficulty.NORMAL;
   @Nullable
   private Boolean allowCommands;
   private String seed;
   private boolean generateStructures;
   private boolean bonusChest;
   private final Path savesFolder;
   private String targetFolder;
   private WorldCreationContext settings;
   private WorldCreationUiState.WorldTypeEntry worldType;
   private final List<WorldCreationUiState.WorldTypeEntry> normalPresetList = new ArrayList<>();
   private final List<WorldCreationUiState.WorldTypeEntry> altPresetList = new ArrayList<>();
   private GameRules gameRules;

   public void onChanged() {
      boolean local1_1_m1f6fc0f6ed1e0355 = this.isBonusChest();
      if (local1_1_m1f6fc0f6ed1e0355 != this.settings.options().generateBonusChest()) {
         this.settings = this.settings.withOptions(arg1_m08f42fd349ee3fb1 -> arg1_m08f42fd349ee3fb1.withBonusChest(local1_1_m1f6fc0f6ed1e0355));
      }

      boolean local2_3_m1f6fc0f6ed1e0355 = this.isGenerateStructures();
      if (local2_3_m1f6fc0f6ed1e0355 != this.settings.options().generateStructures()) {
         this.settings = this.settings.withOptions(arg1_md8e92a6d33ae74b1 -> arg1_md8e92a6d33ae74b1.withStructures(local2_3_m1f6fc0f6ed1e0355));
      }

      for (Consumer<WorldCreationUiState> local4_6_m1f6fc0f6ed1e0355 : this.listeners) {
         local4_6_m1f6fc0f6ed1e0355.accept(this);
      }
   }

   private String findResultFolder(String arg0_m755e414c1036cd94) {
      String local2_1_m755e414c1036cd94 = arg0_m755e414c1036cd94.trim();

      try {
         return FileUtil.findAvailableName(
            this.savesFolder, !local2_1_m755e414c1036cd94.isEmpty() ? local2_1_m755e414c1036cd94 : DEFAULT_WORLD_NAME.getString(), ""
         );
      } catch (Exception local3_6_m755e414c1036cd94) {
         try {
            return FileUtil.findAvailableName(this.savesFolder, "World", "");
         } catch (IOException local4_9_m755e414c1036cd94) {
            throw new RuntimeException("Could not create save folder", local4_9_m755e414c1036cd94);
         }
      }
   }

   public void setWorldType(WorldCreationUiState.WorldTypeEntry arg0_ma95306dda7b36de3) {
      this.worldType = arg0_ma95306dda7b36de3;
      Holder<WorldPreset> local2_1_ma95306dda7b36de3 = arg0_ma95306dda7b36de3.preset();
      if (local2_1_ma95306dda7b36de3 != null) {
         this.updateDimensions((arg1_m590df07a29550675, arg2_m590df07a29550675) -> local2_1_ma95306dda7b36de3.value().createWorldDimensions());
      }
   }

   public void setGameRules(GameRules arg0_mfa15ca5a9ed556de) {
      this.gameRules = arg0_mfa15ca5a9ed556de;
      this.onChanged();
   }

   public boolean isBonusChest() {
      return !this.isDebug() && !this.isHardcore() ? this.bonusChest : false;
   }

   @Nullable
   public PresetEditor getPresetEditor() {
      Holder<WorldPreset> local1_1_m633f367197a2b50a = this.getWorldType().preset();
      return local1_1_m633f367197a2b50a != null ? PresetEditor.EDITORS.get(local1_1_m633f367197a2b50a.unwrapKey()) : null;
   }

   private static Optional<List<WorldCreationUiState.WorldTypeEntry>> getNonEmptyList(
      Registry<WorldPreset> arg0_m99e26290878e2d38, TagKey<WorldPreset> arg1_m99e26290878e2d38
   ) {
      return arg0_m99e26290878e2d38.get(arg1_m99e26290878e2d38)
         .map(arg0_m17e8a06ba4010f5c -> arg0_m17e8a06ba4010f5c.stream().map(WorldCreationUiState.WorldTypeEntry::new).toList())
         .filter(arg0_mf1695c0f9bd7f60f -> !arg0_mf1695c0f9bd7f60f.isEmpty());
   }

   public Difficulty getDifficulty() {
      return this.isHardcore() ? Difficulty.HARD : this.difficulty;
   }

   public void updateDimensions(WorldCreationContext.DimensionsUpdater arg0_m8ec7b84f3cf36e6c) {
      this.settings = this.settings.withDimensions(arg0_m8ec7b84f3cf36e6c);
      this.onChanged();
   }

   public List<WorldCreationUiState.WorldTypeEntry> getAltPresetList() {
      return this.altPresetList;
   }

   public void setGenerateStructures(boolean arg0_m7caa48c00d843254) {
      this.generateStructures = arg0_m7caa48c00d843254;
      this.onChanged();
   }

   public void setDifficulty(Difficulty arg0_m06d5ed1eaca1b96b) {
      this.difficulty = arg0_m06d5ed1eaca1b96b;
      this.onChanged();
   }

   public WorldCreationUiState.SelectedGameMode getGameMode() {
      return this.isDebug() ? WorldCreationUiState.SelectedGameMode.DEBUG : this.gameMode;
   }

   public boolean isAllowCommands() {
      if (this.isDebug()) {
         return true;
      } else if (this.isHardcore()) {
         return false;
      } else {
         return this.allowCommands == null ? this.getGameMode() == WorldCreationUiState.SelectedGameMode.CREATIVE : this.allowCommands;
      }
   }

   public GameRules getGameRules() {
      return this.gameRules;
   }

   public void setGameMode(WorldCreationUiState.SelectedGameMode arg0_ma5a0a7112e3ec2a3) {
      this.gameMode = arg0_ma5a0a7112e3ec2a3;
      this.onChanged();
   }

   public String getName() {
      return this.name;
   }

   public WorldCreationUiState(
      Path arg0_mfa1aa2105362e609,
      WorldCreationContext arg1_mfa1aa2105362e609,
      Optional<ResourceKey<WorldPreset>> arg2_mfa1aa2105362e609,
      OptionalLong arg3_mfa1aa2105362e609
   ) {
      this.savesFolder = arg0_mfa1aa2105362e609;
      this.settings = arg1_mfa1aa2105362e609;
      this.worldType = new WorldCreationUiState.WorldTypeEntry(findPreset(arg1_mfa1aa2105362e609, arg2_mfa1aa2105362e609).orElse(null));
      this.updatePresetLists();
      this.seed = arg3_mfa1aa2105362e609.isPresent() ? Long.toString(arg3_mfa1aa2105362e609.getAsLong()) : "";
      this.generateStructures = arg1_mfa1aa2105362e609.options().generateStructures();
      this.bonusChest = arg1_mfa1aa2105362e609.options().generateBonusChest();
      this.targetFolder = this.findResultFolder(this.name);
      this.gameMode = arg1_mfa1aa2105362e609.initialWorldCreationOptions().selectedGameMode();
      this.gameRules = new GameRules(arg1_mfa1aa2105362e609.dataConfiguration().enabledFeatures());
      arg1_mfa1aa2105362e609.initialWorldCreationOptions()
         .disabledGameRules()
         .forEach(arg0_m465cb82b3fd4d159 -> this.gameRules.getRule((GameRules.Key<GameRules.BooleanValue>)arg0_m465cb82b3fd4d159).set(false, null));
      Optional.ofNullable(arg1_mfa1aa2105362e609.initialWorldCreationOptions().flatLevelPreset())
         .flatMap(
            arg1_m5e06ab8c1a6650aa -> arg1_mfa1aa2105362e609.worldgenLoadContext()
               .lookup(Registries.FLAT_LEVEL_GENERATOR_PRESET)
               .flatMap(arg1_m032586fd65528f5f -> arg1_m032586fd65528f5f.get(arg1_m5e06ab8c1a6650aa))
         )
         .map(arg0_mc2a4304989997d24 -> arg0_mc2a4304989997d24.value().settings())
         .ifPresent(arg0_m4458fadb2981b55d -> this.updateDimensions(PresetEditor.flatWorldConfigurator(arg0_m4458fadb2981b55d)));
   }

   public void setName(String arg0_m63cc0e5485602fd5) {
      this.name = arg0_m63cc0e5485602fd5;
      this.targetFolder = this.findResultFolder(arg0_m63cc0e5485602fd5);
      this.onChanged();
   }

   public WorldCreationUiState.WorldTypeEntry getWorldType() {
      return this.worldType;
   }

   public boolean isDebug() {
      return this.settings.selectedDimensions().isDebug();
   }

   public WorldCreationContext getSettings() {
      return this.settings;
   }

   public List<WorldCreationUiState.WorldTypeEntry> getNormalPresetList() {
      return this.normalPresetList;
   }

   private static Optional<Holder<WorldPreset>> findPreset(
      WorldCreationContext arg0_m747cf7d8a0d1dbe2, Optional<ResourceKey<WorldPreset>> arg1_m747cf7d8a0d1dbe2
   ) {
      return arg1_m747cf7d8a0d1dbe2.flatMap(
         arg1_m22e5b35dfe4e0fe4 -> arg0_m747cf7d8a0d1dbe2.worldgenLoadContext()
            .lookupOrThrow(Registries.WORLD_PRESET)
            .get((ResourceKey<WorldPreset>)arg1_m22e5b35dfe4e0fe4)
      );
   }

   public void setSeed(String arg0_md6be471a38e0ddb3) {
      this.seed = arg0_md6be471a38e0ddb3;
      this.settings = this.settings.withOptions(arg0_m2096268198d07e72 -> arg0_m2096268198d07e72.withSeed(WorldOptions.parseSeed(this.getSeed())));
      this.onChanged();
   }

   private void updatePresetLists() {
      Registry<WorldPreset> local1_1_m4197d1b969fe1b3d = this.getSettings().worldgenLoadContext().lookupOrThrow(Registries.WORLD_PRESET);
      this.normalPresetList.clear();
      this.normalPresetList
         .addAll(
            getNonEmptyList(local1_1_m4197d1b969fe1b3d, WorldPresetTags.NORMAL)
               .orElseGet(() -> local1_1_m4197d1b969fe1b3d.listElements().map(WorldCreationUiState.WorldTypeEntry::new).toList())
         );
      this.altPresetList.clear();
      this.altPresetList.addAll(getNonEmptyList(local1_1_m4197d1b969fe1b3d, WorldPresetTags.EXTENDED).orElse(this.normalPresetList));
      Holder<WorldPreset> local2_2_m4197d1b969fe1b3d = this.worldType.preset();
      if (local2_2_m4197d1b969fe1b3d != null) {
         WorldCreationUiState.WorldTypeEntry local3_3_m4197d1b969fe1b3d = findPreset(this.getSettings(), local2_2_m4197d1b969fe1b3d.unwrapKey())
            .map(WorldCreationUiState.WorldTypeEntry::new)
            .orElse(this.normalPresetList.getFirst());
         boolean local4_6_m4197d1b969fe1b3d = PresetEditor.EDITORS.get(local2_2_m4197d1b969fe1b3d.unwrapKey()) != null;
         if (local4_6_m4197d1b969fe1b3d) {
            this.worldType = local3_3_m4197d1b969fe1b3d;
         } else {
            this.setWorldType(local3_3_m4197d1b969fe1b3d);
         }
      }
   }

   protected boolean tryUpdateDataConfiguration(WorldDataConfiguration arg0_mb86ee051f7194cb1) {
      WorldDataConfiguration local2_1_mb86ee051f7194cb1 = this.settings.dataConfiguration();
      if (local2_1_mb86ee051f7194cb1.dataPacks().getEnabled().equals(arg0_mb86ee051f7194cb1.dataPacks().getEnabled())
         && local2_1_mb86ee051f7194cb1.enabledFeatures().equals(arg0_mb86ee051f7194cb1.enabledFeatures())) {
         this.settings = new WorldCreationContext(
            this.settings.options(),
            this.settings.datapackDimensions(),
            this.settings.selectedDimensions(),
            this.settings.worldgenRegistries(),
            this.settings.dataPackResources(),
            arg0_mb86ee051f7194cb1,
            this.settings.initialWorldCreationOptions()
         );
         return true;
      } else {
         return false;
      }
   }

   public String getSeed() {
      return this.seed;
   }

   public void setSettings(WorldCreationContext arg0_m684a283bcd655c3e) {
      this.settings = arg0_m684a283bcd655c3e;
      this.updatePresetLists();
      this.onChanged();
   }

   public boolean isHardcore() {
      return this.getGameMode() == WorldCreationUiState.SelectedGameMode.HARDCORE;
   }

   public void addListener(Consumer<WorldCreationUiState> arg0_m4075259191b457a4) {
      this.listeners.add(arg0_m4075259191b457a4);
   }

   public void setBonusChest(boolean arg0_m18e729a350979191) {
      this.bonusChest = arg0_m18e729a350979191;
      this.onChanged();
   }

   public String getTargetFolder() {
      return this.targetFolder;
   }

   public boolean isGenerateStructures() {
      return this.isDebug() ? false : this.generateStructures;
   }

   public void setAllowCommands(boolean arg0_m8bbe48f5ee5a6396) {
      this.allowCommands = arg0_m8bbe48f5ee5a6396;
      this.onChanged();
   }

   @OnlyIn(Dist.CLIENT)
   public enum SelectedGameMode {
      SURVIVAL("survival", GameType.SURVIVAL),
      HARDCORE("hardcore", GameType.SURVIVAL),
      CREATIVE("creative", GameType.CREATIVE),
      DEBUG("spectator", GameType.SPECTATOR);

      public final GameType gameType;
      public final Component displayName;
      private final Component info;

      SelectedGameMode(String var3, GameType var4) {
         this.gameType = var4;
         this.displayName = Component.translatable("selectWorld.gameMode." + var3);
         this.info = Component.translatable("selectWorld.gameMode." + var3 + ".info");
      }

      public Component getInfo() {
         return this.info;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record WorldTypeEntry(@Nullable Holder<WorldPreset> preset) {
      private static final Component CUSTOM_WORLD_DESCRIPTION = Component.translatable("generator.custom");

      public Component describePreset() {
         return Optional.ofNullable(this.preset)
            .flatMap(Holder::unwrapKey)
            .<Component>map(var0 -> Component.translatable(var0.location().toLanguageKey("generator")))
            .orElse(CUSTOM_WORLD_DESCRIPTION);
      }

      public boolean isAmplified() {
         return Optional.ofNullable(this.preset).flatMap(Holder::unwrapKey).filter(var0 -> var0.equals(WorldPresets.AMPLIFIED)).isPresent();
      }
   }
}
