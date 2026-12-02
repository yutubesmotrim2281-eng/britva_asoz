package net.minecraft.client.gui.screens;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FlatLevelGeneratorPresetTags;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class PresetFlatWorldScreen extends Screen {
   static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int SLOT_BG_SIZE = 18;
   private static final int SLOT_STAT_HEIGHT = 20;
   private static final int SLOT_BG_X = 1;
   private static final int SLOT_BG_Y = 1;
   private static final int SLOT_FG_X = 2;
   private static final int SLOT_FG_Y = 2;
   private static final ResourceKey<Biome> DEFAULT_BIOME = Biomes.PLAINS;
   public static final Component UNKNOWN_PRESET = Component.translatable("flat_world_preset.unknown");
   private final CreateFlatWorldScreen parent;
   private Component shareText;
   private Component listText;
   private PresetFlatWorldScreen.PresetsList list;
   private Button selectButton;
   EditBox export;
   FlatLevelGeneratorSettings settings;

   @Override
   public void resize(Minecraft arg0_mf72efadeba77ce93, int arg1_mf72efadeba77ce93, int arg2_mf72efadeba77ce93) {
      String local4_1_mf72efadeba77ce93 = this.export.getValue();
      this.init(arg0_mf72efadeba77ce93, arg1_mf72efadeba77ce93, arg2_mf72efadeba77ce93);
      this.export.setValue(local4_1_mf72efadeba77ce93);
   }

   @Override
   public void render(GuiGraphics arg0_m6ced8cc1141b8a4f, int arg1_m6ced8cc1141b8a4f, int arg2_m6ced8cc1141b8a4f, float arg3_m6ced8cc1141b8a4f) {
      super.render(arg0_m6ced8cc1141b8a4f, arg1_m6ced8cc1141b8a4f, arg2_m6ced8cc1141b8a4f, arg3_m6ced8cc1141b8a4f);
      arg0_m6ced8cc1141b8a4f.pose().pushPose();
      arg0_m6ced8cc1141b8a4f.pose().translate(0.0F, 0.0F, 400.0F);
      arg0_m6ced8cc1141b8a4f.drawCenteredString(this.font, this.title, this.width / 2, 8, 16777215);
      arg0_m6ced8cc1141b8a4f.drawString(this.font, this.shareText, 51, 30, 10526880);
      arg0_m6ced8cc1141b8a4f.drawString(this.font, this.listText, 51, 68, 10526880);
      arg0_m6ced8cc1141b8a4f.pose().popPose();
      this.export.render(arg0_m6ced8cc1141b8a4f, arg1_m6ced8cc1141b8a4f, arg2_m6ced8cc1141b8a4f, arg3_m6ced8cc1141b8a4f);
   }

   public PresetFlatWorldScreen(CreateFlatWorldScreen arg0_m5b8eaf2d881f553e) {
      super(Component.translatable("createWorld.customize.presets.title"));
      this.parent = arg0_m5b8eaf2d881f553e;
   }

   public static FlatLevelGeneratorSettings fromString(
      HolderGetter<Block> arg0_mdbd3a06bbdd79536,
      HolderGetter<Biome> arg1_mdbd3a06bbdd79536,
      HolderGetter<StructureSet> arg2_mdbd3a06bbdd79536,
      HolderGetter<PlacedFeature> arg3_mdbd3a06bbdd79536,
      String arg4_mdbd3a06bbdd79536,
      FlatLevelGeneratorSettings arg5_mdbd3a06bbdd79536
   ) {
      Iterator<String> local6_1_mdbd3a06bbdd79536 = Splitter.on(';').split(arg4_mdbd3a06bbdd79536).iterator();
      if (!local6_1_mdbd3a06bbdd79536.hasNext()) {
         return FlatLevelGeneratorSettings.getDefault(arg1_mdbd3a06bbdd79536, arg2_mdbd3a06bbdd79536, arg3_mdbd3a06bbdd79536);
      }

      List<FlatLayerInfo> local7_3_mdbd3a06bbdd79536 = getLayersInfoFromString(arg0_mdbd3a06bbdd79536, local6_1_mdbd3a06bbdd79536.next());
      if (local7_3_mdbd3a06bbdd79536.isEmpty()) {
         return FlatLevelGeneratorSettings.getDefault(arg1_mdbd3a06bbdd79536, arg2_mdbd3a06bbdd79536, arg3_mdbd3a06bbdd79536);
      }

      Holder.Reference<Biome> local8_5_mdbd3a06bbdd79536 = arg1_mdbd3a06bbdd79536.getOrThrow(DEFAULT_BIOME);
      Holder<Biome> local9_6_mdbd3a06bbdd79536 = local8_5_mdbd3a06bbdd79536;
      if (local6_1_mdbd3a06bbdd79536.hasNext()) {
         String local10_7_mdbd3a06bbdd79536 = local6_1_mdbd3a06bbdd79536.next();
         local9_6_mdbd3a06bbdd79536 = Optional.ofNullable(ResourceLocation.tryParse(local10_7_mdbd3a06bbdd79536))
            .map(arg0_me17d9a91504e101d -> ResourceKey.create(Registries.BIOME, arg0_me17d9a91504e101d))
            .flatMap(arg1_mdbd3a06bbdd79536::get)
            .orElseGet(() -> {
               LOGGER.warn("Invalid biome: {}", local10_7_mdbd3a06bbdd79536);
               return local8_5_mdbd3a06bbdd79536;
            });
      }

      return arg5_mdbd3a06bbdd79536.withBiomeAndLayers(local7_3_mdbd3a06bbdd79536, arg5_mdbd3a06bbdd79536.structureOverrides(), local9_6_mdbd3a06bbdd79536);
   }

   @Override
   protected void init() {
      this.shareText = Component.translatable("createWorld.customize.presets.share");
      this.listText = Component.translatable("createWorld.customize.presets.list");
      this.export = new EditBox(this.font, 50, 40, this.width - 100, 20, this.shareText);
      this.export.setMaxLength(1230);
      WorldCreationContext local1_1_m55c44023a6061c86 = this.parent.parent.getUiState().getSettings();
      RegistryAccess local2_2_m55c44023a6061c86 = local1_1_m55c44023a6061c86.worldgenLoadContext();
      FeatureFlagSet local3_3_m55c44023a6061c86 = local1_1_m55c44023a6061c86.dataConfiguration().enabledFeatures();
      HolderGetter<Biome> local4_4_m55c44023a6061c86 = local2_2_m55c44023a6061c86.lookupOrThrow(Registries.BIOME);
      HolderGetter<StructureSet> local5_5_m55c44023a6061c86 = local2_2_m55c44023a6061c86.lookupOrThrow(Registries.STRUCTURE_SET);
      HolderGetter<PlacedFeature> local6_6_m55c44023a6061c86 = local2_2_m55c44023a6061c86.lookupOrThrow(Registries.PLACED_FEATURE);
      HolderGetter<Block> local7_7_m55c44023a6061c86 = local2_2_m55c44023a6061c86.lookupOrThrow(Registries.BLOCK).filterFeatures(local3_3_m55c44023a6061c86);
      this.export.setValue(save(this.parent.settings()));
      this.settings = this.parent.settings();
      this.addWidget(this.export);
      this.list = this.addRenderableWidget(new PresetFlatWorldScreen.PresetsList(local2_2_m55c44023a6061c86, local3_3_m55c44023a6061c86));
      this.selectButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("createWorld.customize.presets.select"),
               arg4_m844c9ebb389ac4bb -> {
                  FlatLevelGeneratorSettings local6_1_m844c9ebb389ac4bb = fromString(
                     local7_7_m55c44023a6061c86,
                     local4_4_m55c44023a6061c86,
                     local5_5_m55c44023a6061c86,
                     local6_6_m55c44023a6061c86,
                     this.export.getValue(),
                     this.settings
                  );
                  this.parent.setConfig(local6_1_m844c9ebb389ac4bb);
                  this.minecraft.setScreen(this.parent);
               }
            )
            .bounds(this.width / 2 - 155, this.height - 28, 150, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m5e26504dd9a78389 -> this.minecraft.setScreen(this.parent))
            .bounds(this.width / 2 + 5, this.height - 28, 150, 20)
            .build()
      );
      this.updateButtonValidity(this.list.getSelected() != null);
   }

   @Override
   public boolean mouseScrolled(double arg0_m4606cb10113224ac, double arg1_m4606cb10113224ac, double arg2_m4606cb10113224ac, double arg3_m4606cb10113224ac) {
      return this.list.mouseScrolled(arg0_m4606cb10113224ac, arg1_m4606cb10113224ac, arg2_m4606cb10113224ac, arg3_m4606cb10113224ac);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   private static List<FlatLayerInfo> getLayersInfoFromString(HolderGetter<Block> arg0_m826bca35c1301a6f, String arg1_m826bca35c1301a6f) {
      List<FlatLayerInfo> local2_1_m826bca35c1301a6f = Lists.newArrayList();
      String[] local3_2_m826bca35c1301a6f = arg1_m826bca35c1301a6f.split(",");
      int local4_3_m826bca35c1301a6f = 0;

      for (String local8_5_m826bca35c1301a6f : local3_2_m826bca35c1301a6f) {
         FlatLayerInfo local9_6_m826bca35c1301a6f = getLayerInfoFromString(arg0_m826bca35c1301a6f, local8_5_m826bca35c1301a6f, local4_3_m826bca35c1301a6f);
         if (local9_6_m826bca35c1301a6f == null) {
            return Collections.emptyList();
         }

         local2_1_m826bca35c1301a6f.add(local9_6_m826bca35c1301a6f);
         local4_3_m826bca35c1301a6f += local9_6_m826bca35c1301a6f.getHeight();
      }

      return local2_1_m826bca35c1301a6f;
   }

   public void updateButtonValidity(boolean arg0_mee422a8b37c2266f) {
      this.selectButton.active = arg0_mee422a8b37c2266f || this.export.getValue().length() > 1;
   }

   @Nullable
   private static FlatLayerInfo getLayerInfoFromString(HolderGetter<Block> arg0_mdc08bb265486f9db, String arg1_mdc08bb265486f9db, int arg2_mdc08bb265486f9db) {
      List<String> local3_1_mdc08bb265486f9db = Splitter.on('*').limit(2).splitToList(arg1_mdc08bb265486f9db);
      int local4_3_mdc08bb265486f9db;
      String local5_2_mdc08bb265486f9db;
      if (local3_1_mdc08bb265486f9db.size() == 2) {
         local5_2_mdc08bb265486f9db = local3_1_mdc08bb265486f9db.get(1);

         try {
            local4_3_mdc08bb265486f9db = Math.max(Integer.parseInt(local3_1_mdc08bb265486f9db.get(0)), 0);
         } catch (NumberFormatException local6_5_mdc08bb265486f9db) {
            LOGGER.error("Error while parsing flat world string", local6_5_mdc08bb265486f9db);
            return null;
         }
      } else {
         local5_2_mdc08bb265486f9db = local3_1_mdc08bb265486f9db.get(0);
         local4_3_mdc08bb265486f9db = 1;
      }

      int local6_9_mdc08bb265486f9db = Math.min(arg2_mdc08bb265486f9db + local4_3_mdc08bb265486f9db, DimensionType.Y_SIZE);
      int local7_10_mdc08bb265486f9db = local6_9_mdc08bb265486f9db - arg2_mdc08bb265486f9db;

      Optional<Holder.Reference<Block>> local8_11_mdc08bb265486f9db;
      try {
         local8_11_mdc08bb265486f9db = arg0_mdc08bb265486f9db.get(ResourceKey.create(Registries.BLOCK, ResourceLocation.parse(local5_2_mdc08bb265486f9db)));
      } catch (Exception local9_13_mdc08bb265486f9db) {
         LOGGER.error("Error while parsing flat world string", local9_13_mdc08bb265486f9db);
         return null;
      }

      if (local8_11_mdc08bb265486f9db.isEmpty()) {
         LOGGER.error("Error while parsing flat world string => Unknown block, {}", local5_2_mdc08bb265486f9db);
         return null;
      } else {
         return new FlatLayerInfo(local7_10_mdc08bb265486f9db, local8_11_mdc08bb265486f9db.get().value());
      }
   }

   static String save(FlatLevelGeneratorSettings arg0_md22f13bc45e3c845) {
      StringBuilder local1_1_md22f13bc45e3c845 = new StringBuilder();

      for (int local2_2_md22f13bc45e3c845 = 0; local2_2_md22f13bc45e3c845 < arg0_md22f13bc45e3c845.getLayersInfo().size(); local2_2_md22f13bc45e3c845++) {
         if (local2_2_md22f13bc45e3c845 > 0) {
            local1_1_md22f13bc45e3c845.append(",");
         }

         local1_1_md22f13bc45e3c845.append(arg0_md22f13bc45e3c845.getLayersInfo().get(local2_2_md22f13bc45e3c845));
      }

      local1_1_md22f13bc45e3c845.append(";");
      local1_1_md22f13bc45e3c845.append(
         arg0_md22f13bc45e3c845.getBiome().unwrapKey().map(ResourceKey::location).orElseThrow(() -> new IllegalStateException("Biome not registered"))
      );
      return local1_1_md22f13bc45e3c845.toString();
   }

   @OnlyIn(Dist.CLIENT)
   class PresetsList extends ObjectSelectionList<PresetFlatWorldScreen.PresetsList.Entry> {
      public void setSelected(@Nullable PresetFlatWorldScreen.PresetsList.Entry arg0_m36b6ba3e1e7236eb) {
         super.setSelected(arg0_m36b6ba3e1e7236eb);
         PresetFlatWorldScreen.this.updateButtonValidity(arg0_m36b6ba3e1e7236eb != null);
      }

      public PresetsList(RegistryAccess arg1_m8fb19864c01a5ee2, FeatureFlagSet arg2_m8fb19864c01a5ee2) {
         super(PresetFlatWorldScreen.this.minecraft, PresetFlatWorldScreen.this.width, PresetFlatWorldScreen.this.height - 117, 80, 24);

         for (Holder<FlatLevelGeneratorPreset> local5_2_m8fb19864c01a5ee2 : arg1_m8fb19864c01a5ee2.lookupOrThrow(Registries.FLAT_LEVEL_GENERATOR_PRESET)
            .getTagOrEmpty(FlatLevelGeneratorPresetTags.VISIBLE)) {
            Set<Block> local6_3_m8fb19864c01a5ee2 = local5_2_m8fb19864c01a5ee2.value()
               .settings()
               .getLayersInfo()
               .stream()
               .map(arg0_mb7c5970fc8d4ab88 -> arg0_mb7c5970fc8d4ab88.getBlockState().getBlock())
               .filter(arg1_mb9e7c556a45e268d -> !arg1_mb9e7c556a45e268d.isEnabled(arg2_m8fb19864c01a5ee2))
               .collect(Collectors.toSet());
            if (!local6_3_m8fb19864c01a5ee2.isEmpty()) {
               PresetFlatWorldScreen.LOGGER
                  .info(
                     "Discarding flat world preset {} since it contains experimental blocks {}",
                     local5_2_m8fb19864c01a5ee2.unwrapKey().map(arg0_m6222a5a3aed5fd24 -> arg0_m6222a5a3aed5fd24.location().toString()).orElse("<unknown>"),
                     local6_3_m8fb19864c01a5ee2
                  );
            } else {
               this.addEntry(new PresetFlatWorldScreen.PresetsList.Entry(local5_2_m8fb19864c01a5ee2));
            }
         }
      }

      @Override
      public boolean keyPressed(int arg0_m61880c112d6eda2c, int arg1_m61880c112d6eda2c, int arg2_m61880c112d6eda2c) {
         if (super.keyPressed(arg0_m61880c112d6eda2c, arg1_m61880c112d6eda2c, arg2_m61880c112d6eda2c)) {
            return true;
         }

         if (CommonInputs.selected(arg0_m61880c112d6eda2c) && this.getSelected() != null) {
            this.getSelected().select();
         }

         return false;
      }

      @OnlyIn(Dist.CLIENT)
      public class Entry extends ObjectSelectionList.Entry<PresetFlatWorldScreen.PresetsList.Entry> {
         private static final ResourceLocation STATS_ICON_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/stats_icons.png");
         private final FlatLevelGeneratorPreset preset;
         private final Component name;

         private void blitSlot(GuiGraphics arg0_m164608f9367005ce, int arg1_m164608f9367005ce, int arg2_m164608f9367005ce, Item arg3_m164608f9367005ce) {
            this.blitSlotBg(arg0_m164608f9367005ce, arg1_m164608f9367005ce + 1, arg2_m164608f9367005ce + 1);
            arg0_m164608f9367005ce.renderFakeItem(new ItemStack(arg3_m164608f9367005ce), arg1_m164608f9367005ce + 2, arg2_m164608f9367005ce + 2);
         }

         public Entry(Holder<FlatLevelGeneratorPreset> arg1_md1ed1fa25a2c7a45) {
            this.preset = arg1_md1ed1fa25a2c7a45.value();
            this.name = arg1_md1ed1fa25a2c7a45.unwrapKey()
               .<Component>map(arg0_m3bd4aad851ba8c8c -> Component.translatable(arg0_m3bd4aad851ba8c8c.location().toLanguageKey("flat_world_preset")))
               .orElse(PresetFlatWorldScreen.UNKNOWN_PRESET);
         }

         @Override
         public void render(
            GuiGraphics arg0_m728468b3841f54df,
            int arg1_m728468b3841f54df,
            int arg2_m728468b3841f54df,
            int arg3_m728468b3841f54df,
            int arg4_m728468b3841f54df,
            int arg5_m728468b3841f54df,
            int arg6_m728468b3841f54df,
            int arg7_m728468b3841f54df,
            boolean arg8_m728468b3841f54df,
            float arg9_m728468b3841f54df
         ) {
            this.blitSlot(arg0_m728468b3841f54df, arg3_m728468b3841f54df, arg2_m728468b3841f54df, this.preset.displayItem().value());
            arg0_m728468b3841f54df.drawString(PresetFlatWorldScreen.this.font, this.name, arg3_m728468b3841f54df + 18 + 5, arg2_m728468b3841f54df + 6, -1);
         }

         void select() {
            PresetsList.this.setSelected(this);
            PresetFlatWorldScreen.this.settings = this.preset.settings();
            PresetFlatWorldScreen.this.export.setValue(PresetFlatWorldScreen.save(PresetFlatWorldScreen.this.settings));
            PresetFlatWorldScreen.this.export.moveCursorToStart(false);
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", this.name);
         }

         private void blitSlotBg(GuiGraphics arg0_ma81cdcdaf348ea06, int arg1_ma81cdcdaf348ea06, int arg2_ma81cdcdaf348ea06) {
            arg0_ma81cdcdaf348ea06.blitSprite(
               RenderType::guiTextured, PresetFlatWorldScreen.SLOT_SPRITE, arg1_ma81cdcdaf348ea06, arg2_ma81cdcdaf348ea06, 18, 18
            );
         }

         @Override
         public boolean mouseClicked(double arg0_m00278eed1e592168, double arg1_m00278eed1e592168, int arg2_m00278eed1e592168) {
            this.select();
            return super.mouseClicked(arg0_m00278eed1e592168, arg1_m00278eed1e592168, arg2_m00278eed1e592168);
         }
      }
   }
}
