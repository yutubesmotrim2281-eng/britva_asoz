package net.minecraft.client.gui.screens.inventory;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.mojang.blaze3d.platform.Lighting;

@OnlyIn(Dist.CLIENT)
public class InventoryScreen extends AbstractRecipeBookScreen<InventoryMenu> {
   private float xMouse;
   private float yMouse;
   private boolean buttonClicked;
   private final EffectsInInventory effects;

   @Override
   public void containerTick() {
      super.containerTick();
      if (this.minecraft.gameMode.hasInfiniteItems()) {
         this.minecraft
            .setScreen(
               new CreativeModeInventoryScreen(
                  this.minecraft.player, this.minecraft.player.connection.enabledFeatures(), this.minecraft.options.operatorItemsTab().get()
               )
            );
      }
   }

   @Override
   protected boolean isBiggerResultSlot() {
      return false;
   }

   public InventoryScreen(Player arg0_me793241c0026ad40) {
      super(
         arg0_me793241c0026ad40.inventoryMenu,
         new CraftingRecipeBookComponent(arg0_me793241c0026ad40.inventoryMenu),
         arg0_me793241c0026ad40.getInventory(),
         Component.translatable("container.crafting")
      );
      this.titleLabelX = 97;
      this.effects = new EffectsInInventory(this);
   }

   public static void renderEntityInInventoryFollowsMouse(
      GuiGraphics arg0_m4e4a6c9bf4fd8e3c,
      int arg1_m4e4a6c9bf4fd8e3c,
      int arg2_m4e4a6c9bf4fd8e3c,
      int arg3_m4e4a6c9bf4fd8e3c,
      int arg4_m4e4a6c9bf4fd8e3c,
      int arg5_m4e4a6c9bf4fd8e3c,
      float arg6_m4e4a6c9bf4fd8e3c,
      float arg7_m4e4a6c9bf4fd8e3c,
      float arg8_m4e4a6c9bf4fd8e3c,
      LivingEntity arg9_m4e4a6c9bf4fd8e3c
   ) {
      float local10_1_m4e4a6c9bf4fd8e3c = (arg1_m4e4a6c9bf4fd8e3c + arg3_m4e4a6c9bf4fd8e3c) / 2.0F;
      float local11_2_m4e4a6c9bf4fd8e3c = (arg2_m4e4a6c9bf4fd8e3c + arg4_m4e4a6c9bf4fd8e3c) / 2.0F;
      arg0_m4e4a6c9bf4fd8e3c.enableScissor(arg1_m4e4a6c9bf4fd8e3c, arg2_m4e4a6c9bf4fd8e3c, arg3_m4e4a6c9bf4fd8e3c, arg4_m4e4a6c9bf4fd8e3c);
      float local12_3_m4e4a6c9bf4fd8e3c = (float)Math.atan((local10_1_m4e4a6c9bf4fd8e3c - arg7_m4e4a6c9bf4fd8e3c) / 40.0F);
      float local13_4_m4e4a6c9bf4fd8e3c = (float)Math.atan((local11_2_m4e4a6c9bf4fd8e3c - arg8_m4e4a6c9bf4fd8e3c) / 40.0F);
      Quaternionf local14_5_m4e4a6c9bf4fd8e3c = new Quaternionf().rotateZ((float) Math.PI);
      Quaternionf local15_6_m4e4a6c9bf4fd8e3c = new Quaternionf().rotateX(local13_4_m4e4a6c9bf4fd8e3c * 20.0F * (float) (Math.PI / 180.0));
      local14_5_m4e4a6c9bf4fd8e3c.mul(local15_6_m4e4a6c9bf4fd8e3c);
      float local16_7_m4e4a6c9bf4fd8e3c = arg9_m4e4a6c9bf4fd8e3c.yBodyRot;
      float local17_8_m4e4a6c9bf4fd8e3c = arg9_m4e4a6c9bf4fd8e3c.getYRot();
      float local18_9_m4e4a6c9bf4fd8e3c = arg9_m4e4a6c9bf4fd8e3c.getXRot();
      float local19_10_m4e4a6c9bf4fd8e3c = arg9_m4e4a6c9bf4fd8e3c.yHeadRotO;
      float local20_11_m4e4a6c9bf4fd8e3c = arg9_m4e4a6c9bf4fd8e3c.yHeadRot;
      arg9_m4e4a6c9bf4fd8e3c.yBodyRot = 180.0F + local12_3_m4e4a6c9bf4fd8e3c * 20.0F;
      arg9_m4e4a6c9bf4fd8e3c.setYRot(180.0F + local12_3_m4e4a6c9bf4fd8e3c * 40.0F);
      arg9_m4e4a6c9bf4fd8e3c.setXRot(-local13_4_m4e4a6c9bf4fd8e3c * 20.0F);
      arg9_m4e4a6c9bf4fd8e3c.yHeadRot = arg9_m4e4a6c9bf4fd8e3c.getYRot();
      arg9_m4e4a6c9bf4fd8e3c.yHeadRotO = arg9_m4e4a6c9bf4fd8e3c.getYRot();
      float local21_12_m4e4a6c9bf4fd8e3c = arg9_m4e4a6c9bf4fd8e3c.getScale();
      Vector3f local22_13_m4e4a6c9bf4fd8e3c = new Vector3f(
         0.0F, arg9_m4e4a6c9bf4fd8e3c.getBbHeight() / 2.0F + arg6_m4e4a6c9bf4fd8e3c * local21_12_m4e4a6c9bf4fd8e3c, 0.0F
      );
      float local23_14_m4e4a6c9bf4fd8e3c = arg5_m4e4a6c9bf4fd8e3c / local21_12_m4e4a6c9bf4fd8e3c;
      renderEntityInInventory(
         arg0_m4e4a6c9bf4fd8e3c,
         local10_1_m4e4a6c9bf4fd8e3c,
         local11_2_m4e4a6c9bf4fd8e3c,
         local23_14_m4e4a6c9bf4fd8e3c,
         local22_13_m4e4a6c9bf4fd8e3c,
         local14_5_m4e4a6c9bf4fd8e3c,
         local15_6_m4e4a6c9bf4fd8e3c,
         arg9_m4e4a6c9bf4fd8e3c
      );
      arg9_m4e4a6c9bf4fd8e3c.yBodyRot = local16_7_m4e4a6c9bf4fd8e3c;
      arg9_m4e4a6c9bf4fd8e3c.setYRot(local17_8_m4e4a6c9bf4fd8e3c);
      arg9_m4e4a6c9bf4fd8e3c.setXRot(local18_9_m4e4a6c9bf4fd8e3c);
      arg9_m4e4a6c9bf4fd8e3c.yHeadRotO = local19_10_m4e4a6c9bf4fd8e3c;
      arg9_m4e4a6c9bf4fd8e3c.yHeadRot = local20_11_m4e4a6c9bf4fd8e3c;
      arg0_m4e4a6c9bf4fd8e3c.disableScissor();
   }

   @Override
   protected ScreenPosition getRecipeBookButtonPosition() {
      return new ScreenPosition(this.leftPos + 104, this.height / 2 - 22);
   }

   public static void renderEntityInInventory(
      GuiGraphics arg0_mabcc3305f2124de1,
      float arg1_mabcc3305f2124de1,
      float arg2_mabcc3305f2124de1,
      float arg3_mabcc3305f2124de1,
      Vector3f arg4_mabcc3305f2124de1,
      Quaternionf arg5_mabcc3305f2124de1,
      @Nullable Quaternionf arg6_mabcc3305f2124de1,
      LivingEntity arg7_mabcc3305f2124de1
   ) {
      arg0_mabcc3305f2124de1.pose().pushPose();
      arg0_mabcc3305f2124de1.pose().translate(arg1_mabcc3305f2124de1, arg2_mabcc3305f2124de1, 50.0);
      arg0_mabcc3305f2124de1.pose().scale(arg3_mabcc3305f2124de1, arg3_mabcc3305f2124de1, -arg3_mabcc3305f2124de1);
      arg0_mabcc3305f2124de1.pose().translate(arg4_mabcc3305f2124de1.x, arg4_mabcc3305f2124de1.y, arg4_mabcc3305f2124de1.z);
      arg0_mabcc3305f2124de1.pose().mulPose(arg5_mabcc3305f2124de1);
      arg0_mabcc3305f2124de1.flush();
      com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
      EntityRenderDispatcher local8_1_mabcc3305f2124de1 = Minecraft.getInstance().getEntityRenderDispatcher();
      if (arg6_mabcc3305f2124de1 != null) {
         local8_1_mabcc3305f2124de1.overrideCameraOrientation(arg6_mabcc3305f2124de1.conjugate(new Quaternionf()).rotateY((float) Math.PI));
      }

      local8_1_mabcc3305f2124de1.setRenderShadow(false);
      arg0_mabcc3305f2124de1.drawSpecial(
         arg3_md680a819e8081532 -> local8_1_mabcc3305f2124de1.render(
            arg7_mabcc3305f2124de1, 0.0, 0.0, 0.0, 1.0F, arg0_mabcc3305f2124de1.pose(), arg3_md680a819e8081532, 15728880
         )
      );
      arg0_mabcc3305f2124de1.flush();
      local8_1_mabcc3305f2124de1.setRenderShadow(true);
      arg0_mabcc3305f2124de1.pose().popPose();
      com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
   }

   @Override
   public boolean mouseReleased(double arg0_md8f77f3ccc50c9e5, double arg1_md8f77f3ccc50c9e5, int arg2_md8f77f3ccc50c9e5) {
      if (this.buttonClicked) {
         this.buttonClicked = false;
         return true;
      } else {
         return super.mouseReleased(arg0_md8f77f3ccc50c9e5, arg1_md8f77f3ccc50c9e5, arg2_md8f77f3ccc50c9e5);
      }
   }

   @Override
   protected void init() {
      if (this.minecraft.gameMode.hasInfiniteItems()) {
         this.minecraft
            .setScreen(
               new CreativeModeInventoryScreen(
                  this.minecraft.player, this.minecraft.player.connection.enabledFeatures(), this.minecraft.options.operatorItemsTab().get()
               )
            );
      } else {
         super.init();
      }
   }

   @Override
   public void render(GuiGraphics arg0_m6eb99d00e2198d39, int arg1_m6eb99d00e2198d39, int arg2_m6eb99d00e2198d39, float arg3_m6eb99d00e2198d39) {
      super.render(arg0_m6eb99d00e2198d39, arg1_m6eb99d00e2198d39, arg2_m6eb99d00e2198d39, arg3_m6eb99d00e2198d39);
      this.effects.render(arg0_m6eb99d00e2198d39, arg1_m6eb99d00e2198d39, arg2_m6eb99d00e2198d39, arg3_m6eb99d00e2198d39);
      this.xMouse = arg1_m6eb99d00e2198d39;
      this.yMouse = arg2_m6eb99d00e2198d39;
   }

   @Override
   protected void onRecipeBookButtonClick() {
      this.buttonClicked = true;
   }

   @Override
   public boolean showsActiveEffects() {
      return this.effects.canSeeEffects();
   }

   @Override
   protected void renderLabels(GuiGraphics arg0_mc365d3aa762fd633, int arg1_mc365d3aa762fd633, int arg2_mc365d3aa762fd633) {
      arg0_mc365d3aa762fd633.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m3958c9043827f9f4, float arg1_m3958c9043827f9f4, int arg2_m3958c9043827f9f4, int arg3_m3958c9043827f9f4) {
      int local5_1_m3958c9043827f9f4 = this.leftPos;
      int local6_2_m3958c9043827f9f4 = this.topPos;
      arg0_m3958c9043827f9f4.blit(
         RenderType::guiTextured,
         INVENTORY_LOCATION,
         local5_1_m3958c9043827f9f4,
         local6_2_m3958c9043827f9f4,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
      renderEntityInInventoryFollowsMouse(
         arg0_m3958c9043827f9f4,
         local5_1_m3958c9043827f9f4 + 26,
         local6_2_m3958c9043827f9f4 + 8,
         local5_1_m3958c9043827f9f4 + 75,
         local6_2_m3958c9043827f9f4 + 78,
         30,
         0.0625F,
         this.xMouse,
         this.yMouse,
         this.minecraft.player
      );
   }
}
