package net.minecraft.client.gui.screens.worldselection;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class SelectWorldScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final WorldOptions TEST_OPTIONS = new WorldOptions("test1".hashCode(), true, false);
   protected final Screen lastScreen;
   private Button deleteButton;
   private Button selectButton;
   private Button renameButton;
   private Button copyButton;
   protected EditBox searchBox;
   private WorldSelectionList list;

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.searchBox);
   }

   @Override
   public void render(GuiGraphics arg0_mdddaa89d232c0183, int arg1_mdddaa89d232c0183, int arg2_mdddaa89d232c0183, float arg3_mdddaa89d232c0183) {
      super.render(arg0_mdddaa89d232c0183, arg1_mdddaa89d232c0183, arg2_mdddaa89d232c0183, arg3_mdddaa89d232c0183);
      this.searchBox.render(arg0_mdddaa89d232c0183, arg1_mdddaa89d232c0183, arg2_mdddaa89d232c0183, arg3_mdddaa89d232c0183);
      arg0_mdddaa89d232c0183.drawCenteredString(this.font, this.title, this.width / 2, 8, 16777215);
   }

   public SelectWorldScreen(Screen arg0_m2c9fb3a9ccb0a429) {
      super(Component.translatable("selectWorld.title"));
      this.lastScreen = arg0_m2c9fb3a9ccb0a429;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   protected void init() {
      this.searchBox = new EditBox(this.font, this.width / 2 - 100, 22, 200, 20, this.searchBox, Component.translatable("selectWorld.search"));
      this.searchBox.setResponder(arg0_m30cc1da583410eb1 -> this.list.updateFilter(arg0_m30cc1da583410eb1));
      this.addWidget(this.searchBox);
      this.list = this.addRenderableWidget(
         new WorldSelectionList(this, this.minecraft, this.width, this.height - 112, 48, 36, this.searchBox.getValue(), this.list)
      );
      this.selectButton = this.addRenderableWidget(
         Button.builder(LevelSummary.PLAY_WORLD, arg0_m136dc3a885f0c0cc -> this.list.getSelectedOpt().ifPresent(WorldSelectionList.WorldListEntry::joinWorld))
            .bounds(this.width / 2 - 154, this.height - 52, 150, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("selectWorld.create"), arg0_me0052dd28e162a37 -> CreateWorldScreen.openFresh(this.minecraft, this))
            .bounds(this.width / 2 + 4, this.height - 52, 150, 20)
            .build()
      );
      this.renameButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("selectWorld.edit"),
               arg0_m9b8cd650ee61b21d -> this.list.getSelectedOpt().ifPresent(WorldSelectionList.WorldListEntry::editWorld)
            )
            .bounds(this.width / 2 - 154, this.height - 28, 72, 20)
            .build()
      );
      this.deleteButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("selectWorld.delete"),
               arg0_m42ed4579e42aea85 -> this.list.getSelectedOpt().ifPresent(WorldSelectionList.WorldListEntry::deleteWorld)
            )
            .bounds(this.width / 2 - 76, this.height - 28, 72, 20)
            .build()
      );
      this.copyButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("selectWorld.recreate"),
               arg0_mc58f9125945f6348 -> this.list.getSelectedOpt().ifPresent(WorldSelectionList.WorldListEntry::recreateWorld)
            )
            .bounds(this.width / 2 + 4, this.height - 28, 72, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_m18a13970c17df2df -> this.minecraft.setScreen(this.lastScreen))
            .bounds(this.width / 2 + 82, this.height - 28, 72, 20)
            .build()
      );
      this.updateButtonStatus(null);
   }

   @Override
   public void removed() {
      if (this.list != null) {
         this.list.children().forEach(WorldSelectionList.Entry::close);
      }
   }

   public void updateButtonStatus(@Nullable LevelSummary arg0_m2639de097bd130e4) {
      if (arg0_m2639de097bd130e4 == null) {
         this.selectButton.setMessage(LevelSummary.PLAY_WORLD);
         this.selectButton.active = false;
         this.renameButton.active = false;
         this.copyButton.active = false;
         this.deleteButton.active = false;
      } else {
         this.selectButton.setMessage(arg0_m2639de097bd130e4.primaryActionMessage());
         this.selectButton.active = arg0_m2639de097bd130e4.primaryActionActive();
         this.renameButton.active = arg0_m2639de097bd130e4.canEdit();
         this.copyButton.active = arg0_m2639de097bd130e4.canRecreate();
         this.deleteButton.active = arg0_m2639de097bd130e4.canDelete();
      }
   }
}
