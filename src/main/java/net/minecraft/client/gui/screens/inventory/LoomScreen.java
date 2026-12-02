package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.platform.Lighting;

@OnlyIn(Dist.CLIENT)
public class LoomScreen extends AbstractContainerScreen<LoomMenu> {
   private static final ResourceLocation BANNER_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/banner");
   private static final ResourceLocation DYE_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/dye");
   private static final ResourceLocation PATTERN_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/banner_pattern");
   private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/scroller");
   private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/scroller_disabled");
   private static final ResourceLocation PATTERN_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/pattern_selected");
   private static final ResourceLocation PATTERN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/pattern_highlighted");
   private static final ResourceLocation PATTERN_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/pattern");
   private static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/error");
   private static final ResourceLocation BG_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/loom.png");
   private static final int PATTERN_COLUMNS = 4;
   private static final int PATTERN_ROWS = 4;
   private static final int SCROLLER_WIDTH = 12;
   private static final int SCROLLER_HEIGHT = 15;
   private static final int PATTERN_IMAGE_SIZE = 14;
   private static final int SCROLLER_FULL_HEIGHT = 56;
   private static final int PATTERNS_X = 60;
   private static final int PATTERNS_Y = 13;
   private ModelPart flag;
   @Nullable
   private BannerPatternLayers resultBannerPatterns;
   private ItemStack bannerStack = ItemStack.EMPTY;
   private ItemStack dyeStack = ItemStack.EMPTY;
   private ItemStack patternStack = ItemStack.EMPTY;
   private boolean displayPatterns;
   private boolean hasMaxPatterns;
   private float scrollOffs;
   private boolean scrolling;
   private int startRow;

   private void containerChanged() {
      ItemStack local1_1_m1e40106f7c0e0f4d = this.menu.getResultSlot().getItem();
      if (local1_1_m1e40106f7c0e0f4d.isEmpty()) {
         this.resultBannerPatterns = null;
      } else {
         this.resultBannerPatterns = local1_1_m1e40106f7c0e0f4d.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
      }

      ItemStack local2_4_m1e40106f7c0e0f4d = this.menu.getBannerSlot().getItem();
      ItemStack local3_5_m1e40106f7c0e0f4d = this.menu.getDyeSlot().getItem();
      ItemStack local4_6_m1e40106f7c0e0f4d = this.menu.getPatternSlot().getItem();
      BannerPatternLayers local5_7_m1e40106f7c0e0f4d = local2_4_m1e40106f7c0e0f4d.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
      this.hasMaxPatterns = local5_7_m1e40106f7c0e0f4d.layers().size() >= 6;
      if (this.hasMaxPatterns) {
         this.resultBannerPatterns = null;
      }

      if (!ItemStack.matches(local2_4_m1e40106f7c0e0f4d, this.bannerStack)
         || !ItemStack.matches(local3_5_m1e40106f7c0e0f4d, this.dyeStack)
         || !ItemStack.matches(local4_6_m1e40106f7c0e0f4d, this.patternStack)) {
         this.displayPatterns = !local2_4_m1e40106f7c0e0f4d.isEmpty()
            && !local3_5_m1e40106f7c0e0f4d.isEmpty()
            && !this.hasMaxPatterns
            && !this.menu.getSelectablePatterns().isEmpty();
      }

      if (this.startRow >= this.totalRowCount()) {
         this.startRow = 0;
         this.scrollOffs = 0.0F;
      }

      this.bannerStack = local2_4_m1e40106f7c0e0f4d.copy();
      this.dyeStack = local3_5_m1e40106f7c0e0f4d.copy();
      this.patternStack = local4_6_m1e40106f7c0e0f4d.copy();
   }

   @Override
   protected boolean hasClickedOutside(
      double arg0_m0bedc0214da263c9, double arg1_m0bedc0214da263c9, int arg2_m0bedc0214da263c9, int arg3_m0bedc0214da263c9, int arg4_m0bedc0214da263c9
   ) {
      return arg0_m0bedc0214da263c9 < arg2_m0bedc0214da263c9
         || arg1_m0bedc0214da263c9 < arg3_m0bedc0214da263c9
         || arg0_m0bedc0214da263c9 >= arg2_m0bedc0214da263c9 + this.imageWidth
         || arg1_m0bedc0214da263c9 >= arg3_m0bedc0214da263c9 + this.imageHeight;
   }

   @Override
   protected void init() {
      super.init();
      this.flag = this.minecraft.getEntityModels().bakeLayer(ModelLayers.STANDING_BANNER_FLAG).getChild("flag");
   }

   @Override
   public void render(GuiGraphics arg0_ma4c29425a0366a2c, int arg1_ma4c29425a0366a2c, int arg2_ma4c29425a0366a2c, float arg3_ma4c29425a0366a2c) {
      super.render(arg0_ma4c29425a0366a2c, arg1_ma4c29425a0366a2c, arg2_ma4c29425a0366a2c, arg3_ma4c29425a0366a2c);
      this.renderTooltip(arg0_ma4c29425a0366a2c, arg1_ma4c29425a0366a2c, arg2_ma4c29425a0366a2c);
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m964718bd23348810, float arg1_m964718bd23348810, int arg2_m964718bd23348810, int arg3_m964718bd23348810) {
      int local5_1_m964718bd23348810 = this.leftPos;
      int local6_2_m964718bd23348810 = this.topPos;
      arg0_m964718bd23348810.blit(
         RenderType::guiTextured, BG_LOCATION, local5_1_m964718bd23348810, local6_2_m964718bd23348810, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256
      );
      Slot local7_3_m964718bd23348810 = this.menu.getBannerSlot();
      Slot local8_4_m964718bd23348810 = this.menu.getDyeSlot();
      Slot local9_5_m964718bd23348810 = this.menu.getPatternSlot();
      Slot local10_6_m964718bd23348810 = this.menu.getResultSlot();
      if (!local7_3_m964718bd23348810.hasItem()) {
         arg0_m964718bd23348810.blitSprite(
            RenderType::guiTextured,
            BANNER_SLOT_SPRITE,
            local5_1_m964718bd23348810 + local7_3_m964718bd23348810.x,
            local6_2_m964718bd23348810 + local7_3_m964718bd23348810.y,
            16,
            16
         );
      }

      if (!local8_4_m964718bd23348810.hasItem()) {
         arg0_m964718bd23348810.blitSprite(
            RenderType::guiTextured,
            DYE_SLOT_SPRITE,
            local5_1_m964718bd23348810 + local8_4_m964718bd23348810.x,
            local6_2_m964718bd23348810 + local8_4_m964718bd23348810.y,
            16,
            16
         );
      }

      if (!local9_5_m964718bd23348810.hasItem()) {
         arg0_m964718bd23348810.blitSprite(
            RenderType::guiTextured,
            PATTERN_SLOT_SPRITE,
            local5_1_m964718bd23348810 + local9_5_m964718bd23348810.x,
            local6_2_m964718bd23348810 + local9_5_m964718bd23348810.y,
            16,
            16
         );
      }

      int local11_10_m964718bd23348810 = (int)(41.0F * this.scrollOffs);
      ResourceLocation local12_13_m964718bd23348810 = this.displayPatterns ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
      arg0_m964718bd23348810.blitSprite(
         RenderType::guiTextured,
         local12_13_m964718bd23348810,
         local5_1_m964718bd23348810 + 119,
         local6_2_m964718bd23348810 + 13 + local11_10_m964718bd23348810,
         12,
         15
      );
      arg0_m964718bd23348810.flush();
      com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
      if (this.resultBannerPatterns != null && !this.hasMaxPatterns) {
         arg0_m964718bd23348810.pose().pushPose();
         arg0_m964718bd23348810.pose().translate(local5_1_m964718bd23348810 + 139, local6_2_m964718bd23348810 + 52, 0.0F);
         arg0_m964718bd23348810.pose().scale(24.0F, 24.0F, 1.0F);
         arg0_m964718bd23348810.pose().translate(0.5F, 0.0F, 0.5F);
         float local13_14_m964718bd23348810 = 0.6666667F;
         arg0_m964718bd23348810.pose().scale(0.6666667F, 0.6666667F, -0.6666667F);
         DyeColor local14_15_m964718bd23348810 = ((BannerItem)local10_6_m964718bd23348810.getItem().getItem()).getColor();
         arg0_m964718bd23348810.drawSpecial(
            arg2_m0f8918be3456b668 -> BannerRenderer.renderPatterns(
               arg0_m964718bd23348810.pose(),
               arg2_m0f8918be3456b668,
               15728880,
               OverlayTexture.NO_OVERLAY,
               this.flag,
               ModelBakery.BANNER_BASE,
               true,
               local14_15_m964718bd23348810,
               this.resultBannerPatterns
            )
         );
         arg0_m964718bd23348810.pose().popPose();
      } else if (this.hasMaxPatterns) {
         arg0_m964718bd23348810.blitSprite(
            RenderType::guiTextured,
            ERROR_SPRITE,
            local5_1_m964718bd23348810 + local10_6_m964718bd23348810.x - 5,
            local6_2_m964718bd23348810 + local10_6_m964718bd23348810.y - 5,
            26,
            26
         );
      }

      if (this.displayPatterns) {
         int local13_19_m964718bd23348810 = local5_1_m964718bd23348810 + 60;
         int local14_20_m964718bd23348810 = local6_2_m964718bd23348810 + 13;
         List<Holder<BannerPattern>> local15_21_m964718bd23348810 = this.menu.getSelectablePatterns();

         label64:
         for (int local16_22_m964718bd23348810 = 0; local16_22_m964718bd23348810 < 4; local16_22_m964718bd23348810++) {
            for (int local17_23_m964718bd23348810 = 0; local17_23_m964718bd23348810 < 4; local17_23_m964718bd23348810++) {
               int local18_24_m964718bd23348810 = local16_22_m964718bd23348810 + this.startRow;
               int local19_25_m964718bd23348810 = local18_24_m964718bd23348810 * 4 + local17_23_m964718bd23348810;
               if (local19_25_m964718bd23348810 >= local15_21_m964718bd23348810.size()) {
                  break label64;
               }

               int local20_27_m964718bd23348810 = local13_19_m964718bd23348810 + local17_23_m964718bd23348810 * 14;
               int local21_28_m964718bd23348810 = local14_20_m964718bd23348810 + local16_22_m964718bd23348810 * 14;
               boolean local22_31_m964718bd23348810 = arg2_m964718bd23348810 >= local20_27_m964718bd23348810
                  && arg3_m964718bd23348810 >= local21_28_m964718bd23348810
                  && arg2_m964718bd23348810 < local20_27_m964718bd23348810 + 14
                  && arg3_m964718bd23348810 < local21_28_m964718bd23348810 + 14;
               ResourceLocation local23_32_m964718bd23348810;
               if (local19_25_m964718bd23348810 == this.menu.getSelectedBannerPatternIndex()) {
                  local23_32_m964718bd23348810 = PATTERN_SELECTED_SPRITE;
               } else if (local22_31_m964718bd23348810) {
                  local23_32_m964718bd23348810 = PATTERN_HIGHLIGHTED_SPRITE;
               } else {
                  local23_32_m964718bd23348810 = PATTERN_SPRITE;
               }

               arg0_m964718bd23348810.blitSprite(
                  RenderType::guiTextured, local23_32_m964718bd23348810, local20_27_m964718bd23348810, local21_28_m964718bd23348810, 14, 14
               );
               this.renderPattern(
                  arg0_m964718bd23348810,
                  local15_21_m964718bd23348810.get(local19_25_m964718bd23348810),
                  local20_27_m964718bd23348810,
                  local21_28_m964718bd23348810
               );
            }
         }
      }

      arg0_m964718bd23348810.flush();
      com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
   }

   private void renderPattern(
      GuiGraphics arg0_m9088e405cf8f49f6, Holder<BannerPattern> arg1_m9088e405cf8f49f6, int arg2_m9088e405cf8f49f6, int arg3_m9088e405cf8f49f6
   ) {
      PoseStack local5_1_m9088e405cf8f49f6 = new PoseStack();
      local5_1_m9088e405cf8f49f6.pushPose();
      local5_1_m9088e405cf8f49f6.translate(arg2_m9088e405cf8f49f6 + 0.5F, arg3_m9088e405cf8f49f6 + 16, 0.0F);
      local5_1_m9088e405cf8f49f6.scale(6.0F, -6.0F, 1.0F);
      local5_1_m9088e405cf8f49f6.translate(0.5F, 0.0F, 0.0F);
      local5_1_m9088e405cf8f49f6.translate(0.5F, 0.5F, 0.5F);
      float local6_2_m9088e405cf8f49f6 = 0.6666667F;
      local5_1_m9088e405cf8f49f6.scale(0.6666667F, -0.6666667F, -0.6666667F);
      BannerPatternLayers local7_3_m9088e405cf8f49f6 = new BannerPatternLayers.Builder().add(arg1_m9088e405cf8f49f6, DyeColor.WHITE).build();
      arg0_m9088e405cf8f49f6.drawSpecial(
         arg2_m97a8517c41fd6670 -> BannerRenderer.renderPatterns(
            local5_1_m9088e405cf8f49f6,
            arg2_m97a8517c41fd6670,
            15728880,
            OverlayTexture.NO_OVERLAY,
            this.flag,
            ModelBakery.BANNER_BASE,
            true,
            DyeColor.GRAY,
            local7_3_m9088e405cf8f49f6
         )
      );
      local5_1_m9088e405cf8f49f6.popPose();
      arg0_m9088e405cf8f49f6.flush();
   }

   private int totalRowCount() {
      return Mth.positiveCeilDiv(this.menu.getSelectablePatterns().size(), 4);
   }

   @Override
   public boolean mouseClicked(double arg0_m4fd75c65c821543c, double arg1_m4fd75c65c821543c, int arg2_m4fd75c65c821543c) {
      this.scrolling = false;
      if (this.displayPatterns) {
         int local6_1_m4fd75c65c821543c = this.leftPos + 60;
         int local7_2_m4fd75c65c821543c = this.topPos + 13;

         for (int local8_3_m4fd75c65c821543c = 0; local8_3_m4fd75c65c821543c < 4; local8_3_m4fd75c65c821543c++) {
            for (int local9_4_m4fd75c65c821543c = 0; local9_4_m4fd75c65c821543c < 4; local9_4_m4fd75c65c821543c++) {
               double local10_5_m4fd75c65c821543c = arg0_m4fd75c65c821543c - (local6_1_m4fd75c65c821543c + local9_4_m4fd75c65c821543c * 14);
               double local12_6_m4fd75c65c821543c = arg1_m4fd75c65c821543c - (local7_2_m4fd75c65c821543c + local8_3_m4fd75c65c821543c * 14);
               int local14_7_m4fd75c65c821543c = local8_3_m4fd75c65c821543c + this.startRow;
               int local15_8_m4fd75c65c821543c = local14_7_m4fd75c65c821543c * 4 + local9_4_m4fd75c65c821543c;
               if (local10_5_m4fd75c65c821543c >= 0.0
                  && local12_6_m4fd75c65c821543c >= 0.0
                  && local10_5_m4fd75c65c821543c < 14.0
                  && local12_6_m4fd75c65c821543c < 14.0
                  && this.menu.clickMenuButton(this.minecraft.player, local15_8_m4fd75c65c821543c)) {
                  Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_LOOM_SELECT_PATTERN, 1.0F));
                  this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, local15_8_m4fd75c65c821543c);
                  return true;
               }
            }
         }

         local6_1_m4fd75c65c821543c = this.leftPos + 119;
         local7_2_m4fd75c65c821543c = this.topPos + 9;
         if (arg0_m4fd75c65c821543c >= local6_1_m4fd75c65c821543c
            && arg0_m4fd75c65c821543c < local6_1_m4fd75c65c821543c + 12
            && arg1_m4fd75c65c821543c >= local7_2_m4fd75c65c821543c
            && arg1_m4fd75c65c821543c < local7_2_m4fd75c65c821543c + 56) {
            this.scrolling = true;
         }
      }

      return super.mouseClicked(arg0_m4fd75c65c821543c, arg1_m4fd75c65c821543c, arg2_m4fd75c65c821543c);
   }

   public LoomScreen(LoomMenu arg0_m5eb35e791f36f54d, Inventory arg1_m5eb35e791f36f54d, Component arg2_m5eb35e791f36f54d) {
      super(arg0_m5eb35e791f36f54d, arg1_m5eb35e791f36f54d, arg2_m5eb35e791f36f54d);
      arg0_m5eb35e791f36f54d.registerUpdateListener(this::containerChanged);
      this.titleLabelY -= 2;
   }

   @Override
   public boolean mouseDragged(
      double arg0_m07c1a64b416b47a4, double arg1_m07c1a64b416b47a4, int arg2_m07c1a64b416b47a4, double arg3_m07c1a64b416b47a4, double arg4_m07c1a64b416b47a4
   ) {
      int local10_1_m07c1a64b416b47a4 = this.totalRowCount() - 4;
      if (this.scrolling && this.displayPatterns && local10_1_m07c1a64b416b47a4 > 0) {
         int local11_2_m07c1a64b416b47a4 = this.topPos + 13;
         int local12_3_m07c1a64b416b47a4 = local11_2_m07c1a64b416b47a4 + 56;
         this.scrollOffs = ((float)arg1_m07c1a64b416b47a4 - local11_2_m07c1a64b416b47a4 - 7.5F)
            / (local12_3_m07c1a64b416b47a4 - local11_2_m07c1a64b416b47a4 - 15.0F);
         this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
         this.startRow = Math.max((int)(this.scrollOffs * local10_1_m07c1a64b416b47a4 + 0.5), 0);
         return true;
      } else {
         return super.mouseDragged(arg0_m07c1a64b416b47a4, arg1_m07c1a64b416b47a4, arg2_m07c1a64b416b47a4, arg3_m07c1a64b416b47a4, arg4_m07c1a64b416b47a4);
      }
   }

   @Override
   public boolean mouseScrolled(double arg0_m9c1f1b5799c85e20, double arg1_m9c1f1b5799c85e20, double arg2_m9c1f1b5799c85e20, double arg3_m9c1f1b5799c85e20) {
      if (super.mouseScrolled(arg0_m9c1f1b5799c85e20, arg1_m9c1f1b5799c85e20, arg2_m9c1f1b5799c85e20, arg3_m9c1f1b5799c85e20)) {
         return true;
      }

      int local9_2_m9c1f1b5799c85e20 = this.totalRowCount() - 4;
      if (this.displayPatterns && local9_2_m9c1f1b5799c85e20 > 0) {
         float local10_3_m9c1f1b5799c85e20 = (float)arg3_m9c1f1b5799c85e20 / local9_2_m9c1f1b5799c85e20;
         this.scrollOffs = Mth.clamp(this.scrollOffs - local10_3_m9c1f1b5799c85e20, 0.0F, 1.0F);
         this.startRow = Math.max((int)(this.scrollOffs * local9_2_m9c1f1b5799c85e20 + 0.5F), 0);
      }

      return true;
   }
}
