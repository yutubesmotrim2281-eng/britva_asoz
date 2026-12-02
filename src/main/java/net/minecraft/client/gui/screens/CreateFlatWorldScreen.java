package net.minecraft.client.gui.screens;

import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreateFlatWorldScreen extends Screen {
   private static final Component TITLE = Component.translatable("createWorld.customize.flat.title");
   static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
   private static final int SLOT_BG_SIZE = 18;
   private static final int SLOT_STAT_HEIGHT = 20;
   private static final int SLOT_BG_X = 1;
   private static final int SLOT_BG_Y = 1;
   private static final int SLOT_FG_X = 2;
   private static final int SLOT_FG_Y = 2;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 64);
   protected final CreateWorldScreen parent;
   private final Consumer<FlatLevelGeneratorSettings> applySettings;
   FlatLevelGeneratorSettings generator;
   @Nullable
   private CreateFlatWorldScreen.DetailsList list;
   @Nullable
   private Button deleteLayerButton;

   private boolean hasValidSelection() {
      return this.list != null && this.list.getSelected() != null;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(this.title, this.font);
      this.list = this.layout.addToContents(new CreateFlatWorldScreen.DetailsList());
      LinearLayout local1_1_m0ffc8a38fa338a01 = this.layout.addToFooter(LinearLayout.vertical().spacing(4));
      local1_1_m0ffc8a38fa338a01.defaultCellSetting().alignVerticallyMiddle();
      LinearLayout local2_2_m0ffc8a38fa338a01 = local1_1_m0ffc8a38fa338a01.addChild(LinearLayout.horizontal().spacing(8));
      LinearLayout local3_3_m0ffc8a38fa338a01 = local1_1_m0ffc8a38fa338a01.addChild(LinearLayout.horizontal().spacing(8));
      this.deleteLayerButton = local2_2_m0ffc8a38fa338a01.addChild(
         Button.builder(
               Component.translatable("createWorld.customize.flat.removeLayer"),
               arg0_ma28c1b7587d134b1 -> {
                  if (this.hasValidSelection()) {
                     List<FlatLayerInfo> local2_1_ma28c1b7587d134b1 = this.generator.getLayersInfo();
                     int local3_2_ma28c1b7587d134b1 = this.list.children().indexOf(this.list.getSelected());
                     int local4_3_ma28c1b7587d134b1 = local2_1_ma28c1b7587d134b1.size() - local3_2_ma28c1b7587d134b1 - 1;
                     local2_1_ma28c1b7587d134b1.remove(local4_3_ma28c1b7587d134b1);
                     this.list
                        .setSelected(
                           local2_1_ma28c1b7587d134b1.isEmpty()
                              ? null
                              : this.list.children().get(Math.min(local3_2_ma28c1b7587d134b1, local2_1_ma28c1b7587d134b1.size() - 1))
                        );
                     this.generator.updateLayers();
                     this.list.resetRows();
                     this.updateButtonValidity();
                  }
               }
            )
            .build()
      );
      local2_2_m0ffc8a38fa338a01.addChild(Button.builder(Component.translatable("createWorld.customize.presets"), arg0_m432e554e2213fd68 -> {
         this.minecraft.setScreen(new PresetFlatWorldScreen(this));
         this.generator.updateLayers();
         this.updateButtonValidity();
      }).build());
      local3_3_m0ffc8a38fa338a01.addChild(Button.builder(CommonComponents.GUI_DONE, arg0_m98ce7236b27093ba -> {
         this.applySettings.accept(this.generator);
         this.onClose();
         this.generator.updateLayers();
      }).build());
      local3_3_m0ffc8a38fa338a01.addChild(Button.builder(CommonComponents.GUI_CANCEL, arg0_m2d66af82ac44da62 -> {
         this.onClose();
         this.generator.updateLayers();
      }).build());
      this.generator.updateLayers();
      this.updateButtonValidity();
      this.layout.visitWidgets(this::addRenderableWidget);
      this.repositionElements();
   }

   public void setConfig(FlatLevelGeneratorSettings arg0_mf771993c30245930) {
      this.generator = arg0_mf771993c30245930;
      if (this.list != null) {
         this.list.resetRows();
         this.updateButtonValidity();
      }
   }

   public CreateFlatWorldScreen(
      CreateWorldScreen arg0_m3871eae821469dbd, Consumer<FlatLevelGeneratorSettings> arg1_m3871eae821469dbd, FlatLevelGeneratorSettings arg2_m3871eae821469dbd
   ) {
      super(TITLE);
      this.parent = arg0_m3871eae821469dbd;
      this.applySettings = arg1_m3871eae821469dbd;
      this.generator = arg2_m3871eae821469dbd;
   }

   void updateButtonValidity() {
      if (this.deleteLayerButton != null) {
         this.deleteLayerButton.active = this.hasValidSelection();
      }
   }

   @Override
   protected void repositionElements() {
      if (this.list != null) {
         this.list.updateSize(this.width, this.layout);
      }

      this.layout.arrangeElements();
   }

   public FlatLevelGeneratorSettings settings() {
      return this.generator;
   }

   @OnlyIn(Dist.CLIENT)
   class DetailsList extends ObjectSelectionList<CreateFlatWorldScreen.DetailsList.Entry> {
      private static final Component LAYER_MATERIAL_TITLE = Component.translatable("createWorld.customize.flat.tile").withStyle(ChatFormatting.UNDERLINE);
      private static final Component HEIGHT_TITLE = Component.translatable("createWorld.customize.flat.height").withStyle(ChatFormatting.UNDERLINE);

      public DetailsList() {
         super(CreateFlatWorldScreen.this.minecraft, CreateFlatWorldScreen.this.width, CreateFlatWorldScreen.this.height - 103, 43, 24, 13);

         for (int local2_1_md5bf79cffca4a676 = 0;
            local2_1_md5bf79cffca4a676 < CreateFlatWorldScreen.this.generator.getLayersInfo().size();
            local2_1_md5bf79cffca4a676++
         ) {
            this.addEntry(new CreateFlatWorldScreen.DetailsList.Entry());
         }
      }

      public void setSelected(@Nullable CreateFlatWorldScreen.DetailsList.Entry arg0_m4633e0e8b03d92bf) {
         super.setSelected(arg0_m4633e0e8b03d92bf);
         CreateFlatWorldScreen.this.updateButtonValidity();
      }

      public void resetRows() {
         int local1_1_m923d1569742ce029 = this.children().indexOf(this.getSelected());
         this.clearEntries();

         for (int local2_2_m923d1569742ce029 = 0;
            local2_2_m923d1569742ce029 < CreateFlatWorldScreen.this.generator.getLayersInfo().size();
            local2_2_m923d1569742ce029++
         ) {
            this.addEntry(new CreateFlatWorldScreen.DetailsList.Entry());
         }

         List<CreateFlatWorldScreen.DetailsList.Entry> local2_4_m923d1569742ce029 = this.children();
         if (local1_1_m923d1569742ce029 >= 0 && local1_1_m923d1569742ce029 < local2_4_m923d1569742ce029.size()) {
            this.setSelected(local2_4_m923d1569742ce029.get(local1_1_m923d1569742ce029));
         }
      }

      @Override
      protected void renderHeader(GuiGraphics arg0_m191b5cce69d565cc, int arg1_m191b5cce69d565cc, int arg2_m191b5cce69d565cc) {
         arg0_m191b5cce69d565cc.drawString(CreateFlatWorldScreen.this.font, LAYER_MATERIAL_TITLE, arg1_m191b5cce69d565cc, arg2_m191b5cce69d565cc, -1);
         arg0_m191b5cce69d565cc.drawString(
            CreateFlatWorldScreen.this.font,
            HEIGHT_TITLE,
            arg1_m191b5cce69d565cc + this.getRowWidth() - CreateFlatWorldScreen.this.font.width(HEIGHT_TITLE) - 8,
            arg2_m191b5cce69d565cc,
            -1
         );
      }

      @OnlyIn(Dist.CLIENT)
      class Entry extends ObjectSelectionList.Entry<CreateFlatWorldScreen.DetailsList.Entry> {
         private ItemStack getDisplayItem(BlockState arg0_m68188e88315225b9) {
            Item local2_1_m68188e88315225b9 = arg0_m68188e88315225b9.getBlock().asItem();
            if (local2_1_m68188e88315225b9 == Items.AIR) {
               if (arg0_m68188e88315225b9.is(Blocks.WATER)) {
                  local2_1_m68188e88315225b9 = Items.WATER_BUCKET;
               } else if (arg0_m68188e88315225b9.is(Blocks.LAVA)) {
                  local2_1_m68188e88315225b9 = Items.LAVA_BUCKET;
               }
            }

            return new ItemStack(local2_1_m68188e88315225b9);
         }

         private void blitSlotBg(GuiGraphics arg0_m2c98eee27d13e16e, int arg1_m2c98eee27d13e16e, int arg2_m2c98eee27d13e16e) {
            arg0_m2c98eee27d13e16e.blitSprite(
               RenderType::guiTextured, CreateFlatWorldScreen.SLOT_SPRITE, arg1_m2c98eee27d13e16e, arg2_m2c98eee27d13e16e, 18, 18
            );
         }

         @Override
         public Component getNarration() {
            FlatLayerInfo local1_1_mb4ee49683a53587c = CreateFlatWorldScreen.this.generator
               .getLayersInfo()
               .get(CreateFlatWorldScreen.this.generator.getLayersInfo().size() - DetailsList.this.children().indexOf(this) - 1);
            ItemStack local2_2_mb4ee49683a53587c = this.getDisplayItem(local1_1_mb4ee49683a53587c.getBlockState());
            return !local2_2_mb4ee49683a53587c.isEmpty()
               ? Component.translatable("narrator.select", local2_2_mb4ee49683a53587c.getHoverName())
               : CommonComponents.EMPTY;
         }

         @Override
         public void render(
            GuiGraphics arg0_m6430f3ec2170fa5b,
            int arg1_m6430f3ec2170fa5b,
            int arg2_m6430f3ec2170fa5b,
            int arg3_m6430f3ec2170fa5b,
            int arg4_m6430f3ec2170fa5b,
            int arg5_m6430f3ec2170fa5b,
            int arg6_m6430f3ec2170fa5b,
            int arg7_m6430f3ec2170fa5b,
            boolean arg8_m6430f3ec2170fa5b,
            float arg9_m6430f3ec2170fa5b
         ) {
            FlatLayerInfo local11_1_m6430f3ec2170fa5b = CreateFlatWorldScreen.this.generator
               .getLayersInfo()
               .get(CreateFlatWorldScreen.this.generator.getLayersInfo().size() - arg1_m6430f3ec2170fa5b - 1);
            BlockState local12_2_m6430f3ec2170fa5b = local11_1_m6430f3ec2170fa5b.getBlockState();
            ItemStack local13_3_m6430f3ec2170fa5b = this.getDisplayItem(local12_2_m6430f3ec2170fa5b);
            this.blitSlot(arg0_m6430f3ec2170fa5b, arg3_m6430f3ec2170fa5b, arg2_m6430f3ec2170fa5b, local13_3_m6430f3ec2170fa5b);
            int local14_4_m6430f3ec2170fa5b = arg2_m6430f3ec2170fa5b + arg5_m6430f3ec2170fa5b / 2 - 4;
            arg0_m6430f3ec2170fa5b.drawString(
               CreateFlatWorldScreen.this.font, local13_3_m6430f3ec2170fa5b.getHoverName(), arg3_m6430f3ec2170fa5b + 18 + 5, local14_4_m6430f3ec2170fa5b, -1
            );
            Component local15_5_m6430f3ec2170fa5b;
            if (arg1_m6430f3ec2170fa5b == 0) {
               local15_5_m6430f3ec2170fa5b = Component.translatable("createWorld.customize.flat.layer.top", local11_1_m6430f3ec2170fa5b.getHeight());
            } else if (arg1_m6430f3ec2170fa5b == CreateFlatWorldScreen.this.generator.getLayersInfo().size() - 1) {
               local15_5_m6430f3ec2170fa5b = Component.translatable("createWorld.customize.flat.layer.bottom", local11_1_m6430f3ec2170fa5b.getHeight());
            } else {
               local15_5_m6430f3ec2170fa5b = Component.translatable("createWorld.customize.flat.layer", local11_1_m6430f3ec2170fa5b.getHeight());
            }

            arg0_m6430f3ec2170fa5b.drawString(
               CreateFlatWorldScreen.this.font,
               local15_5_m6430f3ec2170fa5b,
               arg3_m6430f3ec2170fa5b + arg4_m6430f3ec2170fa5b - CreateFlatWorldScreen.this.font.width(local15_5_m6430f3ec2170fa5b) - 8,
               local14_4_m6430f3ec2170fa5b,
               -1
            );
         }

         private void blitSlot(GuiGraphics arg0_m0a31b81500260bd5, int arg1_m0a31b81500260bd5, int arg2_m0a31b81500260bd5, ItemStack arg3_m0a31b81500260bd5) {
            this.blitSlotBg(arg0_m0a31b81500260bd5, arg1_m0a31b81500260bd5 + 1, arg2_m0a31b81500260bd5 + 1);
            if (!arg3_m0a31b81500260bd5.isEmpty()) {
               arg0_m0a31b81500260bd5.renderFakeItem(arg3_m0a31b81500260bd5, arg1_m0a31b81500260bd5 + 2, arg2_m0a31b81500260bd5 + 2);
            }
         }

         @Override
         public boolean mouseClicked(double arg0_m9a8ba0e5e755a25e, double arg1_m9a8ba0e5e755a25e, int arg2_m9a8ba0e5e755a25e) {
            DetailsList.this.setSelected(this);
            return super.mouseClicked(arg0_m9a8ba0e5e755a25e, arg1_m9a8ba0e5e755a25e, arg2_m9a8ba0e5e755a25e);
         }
      }
   }
}
