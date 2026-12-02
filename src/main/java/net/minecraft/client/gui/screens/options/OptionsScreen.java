package net.minecraft.client.gui.screens.options;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.EqualSpacingLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.telemetry.TelemetryInfoScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.Difficulty;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OptionsScreen extends Screen {
   private static final Component TITLE = Component.translatable("options.title");
   private static final Component SKIN_CUSTOMIZATION = Component.translatable("options.skinCustomisation");
   private static final Component SOUNDS = Component.translatable("options.sounds");
   private static final Component VIDEO = Component.translatable("options.video");
   private static final Component CONTROLS = Component.translatable("options.controls");
   private static final Component LANGUAGE = Component.translatable("options.language");
   private static final Component CHAT = Component.translatable("options.chat");
   private static final Component RESOURCEPACK = Component.translatable("options.resourcepack");
   private static final Component ACCESSIBILITY = Component.translatable("options.accessibility");
   private static final Component TELEMETRY = Component.translatable("options.telemetry");
   private static final Tooltip TELEMETRY_DISABLED_TOOLTIP = Tooltip.create(Component.translatable("options.telemetry.disabled"));
   private static final Component CREDITS_AND_ATTRIBUTION = Component.translatable("options.credits_and_attribution");
   private static final int COLUMNS = 2;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 61, 33);
   private final Screen lastScreen;
   private final Options options;
   @Nullable
   private CycleButton<Difficulty> difficultyButton;
   @Nullable
   private LockIconButton lockButton;

   public static CycleButton<Difficulty> createDifficultyButton(
      int arg0_m62460b75e76c33e8, int arg1_m62460b75e76c33e8, String arg2_m62460b75e76c33e8, Minecraft arg3_m62460b75e76c33e8
   ) {
      return CycleButton.builder(Difficulty::getDisplayName)
         .withValues(Difficulty.values())
         .withInitialValue(arg3_m62460b75e76c33e8.level.getDifficulty())
         .create(
            arg0_m62460b75e76c33e8,
            arg1_m62460b75e76c33e8,
            150,
            20,
            Component.translatable(arg2_m62460b75e76c33e8),
            (arg1_m5eff806bc883ab69, arg2_m5eff806bc883ab69) -> arg3_m62460b75e76c33e8.getConnection()
               .send(new ServerboundChangeDifficultyPacket(arg2_m5eff806bc883ab69))
         );
   }

   private void lockCallback(boolean arg0_m160200947878bd9e) {
      this.minecraft.setScreen(this);
      if (arg0_m160200947878bd9e && this.minecraft.level != null && this.lockButton != null && this.difficultyButton != null) {
         this.minecraft.getConnection().send(new ServerboundLockDifficultyPacket(true));
         this.lockButton.setLocked(true);
         this.lockButton.active = false;
         this.difficultyButton.active = false;
      }
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
   }

   @Override
   protected void init() {
      LinearLayout local1_1_mecdabb0fb1c16f6a = this.layout.addToHeader(LinearLayout.vertical().spacing(8));
      local1_1_mecdabb0fb1c16f6a.addChild(new StringWidget(TITLE, this.font), LayoutSettings::alignHorizontallyCenter);
      LinearLayout local2_2_mecdabb0fb1c16f6a = local1_1_mecdabb0fb1c16f6a.addChild(LinearLayout.horizontal()).spacing(8);
      local2_2_mecdabb0fb1c16f6a.addChild(this.options.fov().createButton(this.minecraft.options));
      local2_2_mecdabb0fb1c16f6a.addChild(this.createOnlineButton());
      GridLayout local3_3_mecdabb0fb1c16f6a = new GridLayout();
      local3_3_mecdabb0fb1c16f6a.defaultCellSetting().paddingHorizontal(4).paddingBottom(4).alignHorizontallyCenter();
      GridLayout.RowHelper local4_4_mecdabb0fb1c16f6a = local3_3_mecdabb0fb1c16f6a.createRowHelper(2);
      local4_4_mecdabb0fb1c16f6a.addChild(this.openScreenButton(SKIN_CUSTOMIZATION, () -> new SkinCustomizationScreen(this, this.options)));
      local4_4_mecdabb0fb1c16f6a.addChild(this.openScreenButton(SOUNDS, () -> new SoundOptionsScreen(this, this.options)));
      local4_4_mecdabb0fb1c16f6a.addChild(this.openScreenButton(VIDEO, () -> new VideoSettingsScreen(this, this.minecraft, this.options)));
      local4_4_mecdabb0fb1c16f6a.addChild(this.openScreenButton(CONTROLS, () -> new ControlsScreen(this, this.options)));
      local4_4_mecdabb0fb1c16f6a.addChild(
         this.openScreenButton(LANGUAGE, () -> new LanguageSelectScreen(this, this.options, this.minecraft.getLanguageManager()))
      );
      local4_4_mecdabb0fb1c16f6a.addChild(this.openScreenButton(CHAT, () -> new ChatOptionsScreen(this, this.options)));
      local4_4_mecdabb0fb1c16f6a.addChild(
         this.openScreenButton(
            RESOURCEPACK,
            () -> new PackSelectionScreen(
               this.minecraft.getResourcePackRepository(),
               this::applyPacks,
               this.minecraft.getResourcePackDirectory(),
               Component.translatable("resourcePack.title")
            )
         )
      );
      local4_4_mecdabb0fb1c16f6a.addChild(this.openScreenButton(ACCESSIBILITY, () -> new AccessibilityOptionsScreen(this, this.options)));
      Button local5_5_mecdabb0fb1c16f6a = local4_4_mecdabb0fb1c16f6a.addChild(
         this.openScreenButton(TELEMETRY, () -> new TelemetryInfoScreen(this, this.options))
      );
      if (!this.minecraft.allowsTelemetry()) {
         local5_5_mecdabb0fb1c16f6a.active = false;
         local5_5_mecdabb0fb1c16f6a.setTooltip(TELEMETRY_DISABLED_TOOLTIP);
      }

      local4_4_mecdabb0fb1c16f6a.addChild(this.openScreenButton(CREDITS_AND_ATTRIBUTION, () -> new CreditsAndAttributionScreen(this)));
      this.layout.addToContents(local3_3_mecdabb0fb1c16f6a);
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, arg0_m6db6e5066582da13 -> this.onClose()).width(200).build());
      this.layout.visitWidgets(arg0_mdc329b4265f21928 -> {
         AbstractWidget local2_1_mdc329b4265f21928 = this.addRenderableWidget(arg0_mdc329b4265f21928);
      });
      this.repositionElements();
   }

   public OptionsScreen(Screen arg0_m0af6386ecfa3703b, Options arg1_m0af6386ecfa3703b) {
      super(TITLE);
      this.lastScreen = arg0_m0af6386ecfa3703b;
      this.options = arg1_m0af6386ecfa3703b;
   }

   private LayoutElement createOnlineButton() {
      if (this.minecraft.level != null && this.minecraft.hasSingleplayerServer()) {
         this.difficultyButton = createDifficultyButton(0, 0, "options.difficulty", this.minecraft);
         if (!this.minecraft.level.getLevelData().isHardcore()) {
            this.lockButton = new LockIconButton(
               0,
               0,
               arg0_m88bb9b7f7c0ae3e0 -> this.minecraft
                  .setScreen(
                     new ConfirmScreen(
                        this::lockCallback,
                        Component.translatable("difficulty.lock.title"),
                        Component.translatable("difficulty.lock.question", this.minecraft.level.getLevelData().getDifficulty().getDisplayName())
                     )
                  )
            );
            this.difficultyButton.setWidth(this.difficultyButton.getWidth() - this.lockButton.getWidth());
            this.lockButton.setLocked(this.minecraft.level.getLevelData().isDifficultyLocked());
            this.lockButton.active = !this.lockButton.isLocked();
            this.difficultyButton.active = !this.lockButton.isLocked();
            EqualSpacingLayout local1_5_m9250df224617b393 = new EqualSpacingLayout(150, 0, EqualSpacingLayout.Orientation.HORIZONTAL);
            local1_5_m9250df224617b393.addChild(this.difficultyButton);
            local1_5_m9250df224617b393.addChild(this.lockButton);
            return local1_5_m9250df224617b393;
         } else {
            this.difficultyButton.active = false;
            return this.difficultyButton;
         }
      } else {
         return Button.builder(
               Component.translatable("options.online"), arg0_mb8f40ec88801e8b1 -> this.minecraft.setScreen(new OnlineOptionsScreen(this, this.options))
            )
            .bounds(this.width / 2 + 5, this.height / 6 - 12 + 24, 150, 20)
            .build();
      }
   }

   @Override
   public void removed() {
      this.options.save();
   }

   private void applyPacks(PackRepository arg0_m8fc47ed42eab5afa) {
      this.options.updateResourcePacks(arg0_m8fc47ed42eab5afa);
      this.minecraft.setScreen(this);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private Button openScreenButton(Component arg0_m157c680b4a5bdc08, Supplier<Screen> arg1_m157c680b4a5bdc08) {
      return Button.builder(arg0_m157c680b4a5bdc08, arg1_m9cad0a64851391d3 -> this.minecraft.setScreen(arg1_m157c680b4a5bdc08.get())).build();
   }
}
