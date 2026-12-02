package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.ImmutableList;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsSlotOptionsScreen extends RealmsScreen {
   private static final int DEFAULT_DIFFICULTY = 2;
   public static final List<Difficulty> DIFFICULTIES = ImmutableList.of(Difficulty.PEACEFUL, Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD);
   private static final int DEFAULT_GAME_MODE = 0;
   public static final List<GameType> GAME_MODES = ImmutableList.of(GameType.SURVIVAL, GameType.CREATIVE, GameType.ADVENTURE);
   private static final Component NAME_LABEL = Component.translatable("mco.configure.world.edit.slot.name");
   static final Component SPAWN_PROTECTION_TEXT = Component.translatable("mco.configure.world.spawnProtection");
   private EditBox nameEdit;
   protected final RealmsConfigureWorldScreen parentScreen;
   private int column1X;
   private int columnWidth;
   private final RealmsWorldOptions options;
   private final RealmsServer.WorldType worldType;
   private Difficulty difficulty;
   private GameType gameMode;
   private final String defaultSlotName;
   private String worldName;
   private boolean pvp;
   private boolean spawnMonsters;
   int spawnProtection;
   private boolean commandBlocks;
   private boolean forceGameMode;
   RealmsSlotOptionsScreen.SettingsSlider spawnProtectionButton;

   private static <T> T findByIndex(List<T> arg0_m6732c38db5c7495f, int arg1_m6732c38db5c7495f, int arg2_m6732c38db5c7495f) {
      try {
         return arg0_m6732c38db5c7495f.get(arg1_m6732c38db5c7495f);
      } catch (IndexOutOfBoundsException local3_3_m6732c38db5c7495f) {
         return arg0_m6732c38db5c7495f.get(arg2_m6732c38db5c7495f);
      }
   }

   private void saveSettings() {
      int local1_1_m3819dc43a1271e35 = findIndex(DIFFICULTIES, this.difficulty, 2);
      int local2_2_m3819dc43a1271e35 = findIndex(GAME_MODES, this.gameMode, 0);
      if (this.worldType != RealmsServer.WorldType.ADVENTUREMAP
         && this.worldType != RealmsServer.WorldType.EXPERIENCE
         && this.worldType != RealmsServer.WorldType.INSPIRATION) {
         boolean local3_5_m3819dc43a1271e35 = this.worldType == RealmsServer.WorldType.NORMAL && this.difficulty != Difficulty.PEACEFUL && this.spawnMonsters;
         this.parentScreen
            .saveSlotSettings(
               new RealmsWorldOptions(
                  this.pvp,
                  local3_5_m3819dc43a1271e35,
                  this.spawnProtection,
                  this.commandBlocks,
                  local1_1_m3819dc43a1271e35,
                  local2_2_m3819dc43a1271e35,
                  this.options.hardcore,
                  this.forceGameMode,
                  this.worldName,
                  this.options.version,
                  this.options.compatibility
               )
            );
      } else {
         this.parentScreen
            .saveSlotSettings(
               new RealmsWorldOptions(
                  this.options.pvp,
                  this.options.spawnMonsters,
                  this.options.spawnProtection,
                  this.options.commandBlocks,
                  local1_1_m3819dc43a1271e35,
                  local2_2_m3819dc43a1271e35,
                  this.options.hardcore,
                  this.options.forceGameMode,
                  this.worldName,
                  this.options.version,
                  this.options.compatibility
               )
            );
      }
   }

   public RealmsSlotOptionsScreen(
      RealmsConfigureWorldScreen arg0_mfe96ecae2a5378c9,
      RealmsWorldOptions arg1_mfe96ecae2a5378c9,
      RealmsServer.WorldType arg2_mfe96ecae2a5378c9,
      int arg3_mfe96ecae2a5378c9
   ) {
      super(Component.translatable("mco.configure.world.buttons.options"));
      this.parentScreen = arg0_mfe96ecae2a5378c9;
      this.options = arg1_mfe96ecae2a5378c9;
      this.worldType = arg2_mfe96ecae2a5378c9;
      this.difficulty = findByIndex(DIFFICULTIES, arg1_mfe96ecae2a5378c9.difficulty, 2);
      this.gameMode = findByIndex(GAME_MODES, arg1_mfe96ecae2a5378c9.gameMode, 0);
      this.defaultSlotName = arg1_mfe96ecae2a5378c9.getDefaultSlotName(arg3_mfe96ecae2a5378c9);
      this.setWorldName(arg1_mfe96ecae2a5378c9.getSlotName(arg3_mfe96ecae2a5378c9));
      if (arg2_mfe96ecae2a5378c9 == RealmsServer.WorldType.NORMAL) {
         this.pvp = arg1_mfe96ecae2a5378c9.pvp;
         this.spawnProtection = arg1_mfe96ecae2a5378c9.spawnProtection;
         this.forceGameMode = arg1_mfe96ecae2a5378c9.forceGameMode;
         this.spawnMonsters = arg1_mfe96ecae2a5378c9.spawnMonsters;
         this.commandBlocks = arg1_mfe96ecae2a5378c9.commandBlocks;
      } else {
         this.pvp = true;
         this.spawnProtection = 0;
         this.forceGameMode = false;
         this.spawnMonsters = true;
         this.commandBlocks = true;
      }
   }

   private CycleButton.OnValueChange<Boolean> confirmDangerousOption(Component arg0_m6f7581a8022d207e, Consumer<Boolean> arg1_m6f7581a8022d207e) {
      return (arg2_m011e26e1acbd9ed3, arg3_m011e26e1acbd9ed3) -> {
         if (arg3_m011e26e1acbd9ed3) {
            arg1_m6f7581a8022d207e.accept(true);
         } else {
            this.minecraft.setScreen(RealmsPopups.warningPopupScreen(this, arg0_m6f7581a8022d207e, arg1_mc226573c97892ff8 -> {
               arg1_m6f7581a8022d207e.accept(false);
               arg1_mc226573c97892ff8.onClose();
            }));
         }
      };
   }

   @Override
   public void render(GuiGraphics arg0_m3abeeba83f021693, int arg1_m3abeeba83f021693, int arg2_m3abeeba83f021693, float arg3_m3abeeba83f021693) {
      super.render(arg0_m3abeeba83f021693, arg1_m3abeeba83f021693, arg2_m3abeeba83f021693, arg3_m3abeeba83f021693);
      arg0_m3abeeba83f021693.drawCenteredString(this.font, this.title, this.width / 2, 17, -1);
      arg0_m3abeeba83f021693.drawString(this.font, NAME_LABEL, this.column1X + this.columnWidth / 2 - this.font.width(NAME_LABEL) / 2, row(0) - 5, -1);
      this.nameEdit.render(arg0_m3abeeba83f021693, arg1_m3abeeba83f021693, arg2_m3abeeba83f021693, arg3_m3abeeba83f021693);
   }

   private static <T> int findIndex(List<T> arg0_m5ab1ce2219dde5d6, T arg1_m5ab1ce2219dde5d6, int arg2_m5ab1ce2219dde5d6) {
      int local3_1_m5ab1ce2219dde5d6 = arg0_m5ab1ce2219dde5d6.indexOf(arg1_m5ab1ce2219dde5d6);
      return local3_1_m5ab1ce2219dde5d6 == -1 ? arg2_m5ab1ce2219dde5d6 : local3_1_m5ab1ce2219dde5d6;
   }

   private void setWorldName(String arg0_m3dacf7ce92bb6d94) {
      if (arg0_m3dacf7ce92bb6d94.equals(this.defaultSlotName)) {
         this.worldName = "";
      } else {
         this.worldName = arg0_m3dacf7ce92bb6d94;
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parentScreen);
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(this.getTitle(), this.createLabelNarration());
   }

   @Override
   public void init() {
      this.columnWidth = 170;
      this.column1X = this.width / 2 - this.columnWidth;
      int local1_1_m0c68aab084981481 = this.width / 2 + 10;
      if (this.worldType != RealmsServer.WorldType.NORMAL) {
         Component local2_2_m0c68aab084981481;
         if (this.worldType == RealmsServer.WorldType.ADVENTUREMAP) {
            local2_2_m0c68aab084981481 = Component.translatable("mco.configure.world.edit.subscreen.adventuremap");
         } else if (this.worldType == RealmsServer.WorldType.INSPIRATION) {
            local2_2_m0c68aab084981481 = Component.translatable("mco.configure.world.edit.subscreen.inspiration");
         } else {
            local2_2_m0c68aab084981481 = Component.translatable("mco.configure.world.edit.subscreen.experience");
         }

         this.addLabel(new RealmsLabel(local2_2_m0c68aab084981481, this.width / 2, 26, 16711680));
      }

      this.nameEdit = this.addWidget(
         new EditBox(this.minecraft.font, this.column1X, row(1), this.columnWidth, 20, null, Component.translatable("mco.configure.world.edit.slot.name"))
      );
      this.nameEdit.setMaxLength(10);
      this.nameEdit.setValue(this.worldName);
      this.nameEdit.setResponder(this::setWorldName);
      CycleButton<Boolean> local2_8_m0c68aab084981481 = this.addRenderableWidget(
         CycleButton.onOffBuilder(this.pvp)
            .create(
               local1_1_m0c68aab084981481,
               row(1),
               this.columnWidth,
               20,
               Component.translatable("mco.configure.world.pvp"),
               (arg0_mc02966e050e10e9d, arg1_mc02966e050e10e9d) -> this.pvp = arg1_mc02966e050e10e9d
            )
      );
      this.addRenderableWidget(
         CycleButton.builder(GameType::getShortDisplayName)
            .withValues(GAME_MODES)
            .withInitialValue(this.gameMode)
            .create(
               this.column1X,
               row(3),
               this.columnWidth,
               20,
               Component.translatable("selectWorld.gameMode"),
               (arg0_m2dbfdcda17b04e81, arg1_m2dbfdcda17b04e81) -> this.gameMode = arg1_m2dbfdcda17b04e81
            )
      );
      this.spawnProtectionButton = this.addRenderableWidget(
         new RealmsSlotOptionsScreen.SettingsSlider(local1_1_m0c68aab084981481, row(3), this.columnWidth, this.spawnProtection, 0.0F, 16.0F)
      );
      Component local3_9_m0c68aab084981481 = Component.translatable("mco.configure.world.spawn_toggle.message");
      CycleButton<Boolean> local4_12_m0c68aab084981481 = CycleButton.onOffBuilder(this.difficulty != Difficulty.PEACEFUL && this.spawnMonsters)
         .create(
            local1_1_m0c68aab084981481,
            row(5),
            this.columnWidth,
            20,
            Component.translatable("mco.configure.world.spawnMonsters"),
            this.confirmDangerousOption(local3_9_m0c68aab084981481, arg0_ma2b2473d13967438 -> this.spawnMonsters = arg0_ma2b2473d13967438)
         );
      this.addRenderableWidget(
         CycleButton.builder(Difficulty::getDisplayName)
            .withValues(DIFFICULTIES)
            .withInitialValue(this.difficulty)
            .create(
               this.column1X, row(5), this.columnWidth, 20, Component.translatable("options.difficulty"), (arg1_m728d2c3766ceea17, arg2_m728d2c3766ceea17) -> {
                  this.difficulty = arg2_m728d2c3766ceea17;
                  if (this.worldType == RealmsServer.WorldType.NORMAL) {
                     boolean local4_3_m728d2c3766ceea17 = this.difficulty != Difficulty.PEACEFUL;
                     local4_12_m0c68aab084981481.active = local4_3_m728d2c3766ceea17;
                     local4_12_m0c68aab084981481.setValue(local4_3_m728d2c3766ceea17 && this.spawnMonsters);
                  }
               }
            )
      );
      this.addRenderableWidget(local4_12_m0c68aab084981481);
      CycleButton<Boolean> local5_13_m0c68aab084981481 = this.addRenderableWidget(
         CycleButton.onOffBuilder(this.forceGameMode)
            .create(
               this.column1X,
               row(7),
               this.columnWidth,
               20,
               Component.translatable("mco.configure.world.forceGameMode"),
               (arg0_m2f599c2ab447a8c8, arg1_m2f599c2ab447a8c8) -> this.forceGameMode = arg1_m2f599c2ab447a8c8
            )
      );
      CycleButton<Boolean> local6_14_m0c68aab084981481 = this.addRenderableWidget(
         CycleButton.onOffBuilder(this.commandBlocks)
            .create(
               local1_1_m0c68aab084981481,
               row(7),
               this.columnWidth,
               20,
               Component.translatable("mco.configure.world.commandBlocks"),
               (arg0_medfc7ea7b4a670a5, arg1_medfc7ea7b4a670a5) -> this.commandBlocks = arg1_medfc7ea7b4a670a5
            )
      );
      if (this.worldType != RealmsServer.WorldType.NORMAL) {
         local2_8_m0c68aab084981481.active = false;
         local4_12_m0c68aab084981481.active = false;
         this.spawnProtectionButton.active = false;
         local6_14_m0c68aab084981481.active = false;
         local5_13_m0c68aab084981481.active = false;
      }

      if (this.difficulty == Difficulty.PEACEFUL) {
         local4_12_m0c68aab084981481.active = false;
      }

      this.addRenderableWidget(
         Button.builder(Component.translatable("mco.configure.world.buttons.done"), arg0_m2fbc8e3fb6c387e6 -> this.saveSettings())
            .bounds(this.column1X, row(13), this.columnWidth, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m8ee5fb978759751a -> this.onClose())
            .bounds(local1_1_m0c68aab084981481, row(13), this.columnWidth, 20)
            .build()
      );
   }

   @OnlyIn(Dist.CLIENT)
   class SettingsSlider extends AbstractSliderButton {
      private final double minValue;
      private final double maxValue;

      @Override
      public void applyValue() {
         if (RealmsSlotOptionsScreen.this.spawnProtectionButton.active) {
            RealmsSlotOptionsScreen.this.spawnProtection = (int)Mth.lerp(Mth.clamp(this.value, 0.0, 1.0), this.minValue, this.maxValue);
         }
      }

      @Override
      public void updateMessage() {
         this.setMessage(
            CommonComponents.optionNameValue(
               RealmsSlotOptionsScreen.SPAWN_PROTECTION_TEXT,
               RealmsSlotOptionsScreen.this.spawnProtection == 0
                  ? CommonComponents.OPTION_OFF
                  : Component.literal(String.valueOf(RealmsSlotOptionsScreen.this.spawnProtection))
            )
         );
      }

      public SettingsSlider(
         int arg1_mab9be2ded3591615,
         int arg2_mab9be2ded3591615,
         int arg3_mab9be2ded3591615,
         int arg4_mab9be2ded3591615,
         float arg5_mab9be2ded3591615,
         float arg6_mab9be2ded3591615
      ) {
         super(arg1_mab9be2ded3591615, arg2_mab9be2ded3591615, arg3_mab9be2ded3591615, 20, CommonComponents.EMPTY, 0.0);
         this.minValue = arg5_mab9be2ded3591615;
         this.maxValue = arg6_mab9be2ded3591615;
         this.value = (Mth.clamp(arg4_mab9be2ded3591615, arg5_mab9be2ded3591615, arg6_mab9be2ded3591615) - arg5_mab9be2ded3591615)
            / (arg6_mab9be2ded3591615 - arg5_mab9be2ded3591615);
         this.updateMessage();
      }
   }
}
