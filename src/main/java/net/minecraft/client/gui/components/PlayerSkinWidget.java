package net.minecraft.client.gui.components;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class PlayerSkinWidget extends AbstractWidget {
   private static final float MODEL_OFFSET = 0.0625F;
   private static final float MODEL_HEIGHT = 2.125F;
   private static final float Z_OFFSET = 100.0F;
   private static final float ROTATION_SENSITIVITY = 2.5F;
   private static final float DEFAULT_ROTATION_X = -5.0F;
   private static final float DEFAULT_ROTATION_Y = 30.0F;
   private static final float ROTATION_X_LIMIT = 50.0F;
   private final PlayerSkinWidget.Model model;
   private final Supplier<PlayerSkin> skin;
   private float rotationX = -5.0F;
   private float rotationY = 30.0F;

   @Override
   public boolean isActive() {
      return false;
   }

   @Override
   protected void onDrag(double arg0_m6e84574cf021ce63, double arg1_m6e84574cf021ce63, double arg2_m6e84574cf021ce63, double arg3_m6e84574cf021ce63) {
      this.rotationX = Mth.clamp(this.rotationX - (float)arg3_m6e84574cf021ce63 * 2.5F, -50.0F, 50.0F);
      this.rotationY += (float)arg2_m6e84574cf021ce63 * 2.5F;
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent arg0_m306b49e5af9e5be8) {
      return null;
   }

   public PlayerSkinWidget(
      int arg0_m21f8971604124009, int arg1_m21f8971604124009, EntityModelSet arg2_m21f8971604124009, Supplier<PlayerSkin> arg3_m21f8971604124009
   ) {
      super(0, 0, arg0_m21f8971604124009, arg1_m21f8971604124009, CommonComponents.EMPTY);
      this.model = PlayerSkinWidget.Model.bake(arg2_m21f8971604124009);
      this.skin = arg3_m21f8971604124009;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput arg0_m70d054ce60888773) {
   }

   @Override
   public void playDownSound(SoundManager arg0_mf09e0a9e198f0691) {
   }

   @Override
   protected void renderWidget(GuiGraphics arg0_m2801fe44f9b444a3, int arg1_m2801fe44f9b444a3, int arg2_m2801fe44f9b444a3, float arg3_m2801fe44f9b444a3) {
      arg0_m2801fe44f9b444a3.pose().pushPose();
      arg0_m2801fe44f9b444a3.pose().translate(this.getX() + this.getWidth() / 2.0F, this.getY() + this.getHeight(), 100.0F);
      float local5_1_m2801fe44f9b444a3 = this.getHeight() / 2.125F;
      arg0_m2801fe44f9b444a3.pose().scale(local5_1_m2801fe44f9b444a3, local5_1_m2801fe44f9b444a3, local5_1_m2801fe44f9b444a3);
      arg0_m2801fe44f9b444a3.pose().translate(0.0F, -0.0625F, 0.0F);
      arg0_m2801fe44f9b444a3.pose().rotateAround(com.mojang.math.Axis.XP.rotationDegrees(this.rotationX), 0.0F, -1.0625F, 0.0F);
      arg0_m2801fe44f9b444a3.pose().mulPose(com.mojang.math.Axis.YP.rotationDegrees(this.rotationY));
      arg0_m2801fe44f9b444a3.flush();
      com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory(com.mojang.math.Axis.XP.rotationDegrees(this.rotationX));
      this.model.render(arg0_m2801fe44f9b444a3, this.skin.get());
      arg0_m2801fe44f9b444a3.flush();
      com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
      arg0_m2801fe44f9b444a3.pose().popPose();
   }

   @OnlyIn(Dist.CLIENT)
   record Model(PlayerModel wideModel, PlayerModel slimModel) {
      public static PlayerSkinWidget.Model bake(EntityModelSet var0) {
         PlayerModel var1 = new PlayerModel(var0.bakeLayer(ModelLayers.PLAYER), false);
         PlayerModel var2 = new PlayerModel(var0.bakeLayer(ModelLayers.PLAYER_SLIM), true);
         return new PlayerSkinWidget.Model(var1, var2);
      }

      public void render(GuiGraphics var1, PlayerSkin var2) {
         var1.pose().pushPose();
         var1.pose().scale(1.0F, 1.0F, -1.0F);
         var1.pose().translate(0.0F, -1.501F, 0.0F);
         PlayerModel var3 = var2.model() == PlayerSkin.Model.SLIM ? this.slimModel : this.wideModel;
         RenderType var4 = var3.renderType(var2.texture());
         var1.drawSpecial(var3x -> var3.renderToBuffer(var1.pose(), var3x.getBuffer(var4), 15728880, OverlayTexture.NO_OVERLAY));
         var1.pose().popPose();
      }
   }
}
