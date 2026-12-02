package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreeperRenderer extends MobRenderer<Creeper, CreeperRenderState, CreeperModel> {
   private static final ResourceLocation CREEPER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png");

   public void extractRenderState(Creeper arg0_meb3da1a24f5ee9ad, CreeperRenderState arg1_meb3da1a24f5ee9ad, float arg2_meb3da1a24f5ee9ad) {
      super.extractRenderState(arg0_meb3da1a24f5ee9ad, arg1_meb3da1a24f5ee9ad, arg2_meb3da1a24f5ee9ad);
      arg1_meb3da1a24f5ee9ad.swelling = arg0_meb3da1a24f5ee9ad.getSwelling(arg2_meb3da1a24f5ee9ad);
      arg1_meb3da1a24f5ee9ad.isPowered = arg0_meb3da1a24f5ee9ad.isPowered();
   }

   public ResourceLocation getTextureLocation(CreeperRenderState arg0_maa5278404a71e61c) {
      return CREEPER_LOCATION;
   }

   protected void scale(CreeperRenderState arg0_mb1d76e92527f5586, PoseStack arg1_mb1d76e92527f5586) {
      float local3_1_mb1d76e92527f5586 = arg0_mb1d76e92527f5586.swelling;
      float local4_2_mb1d76e92527f5586 = 1.0F + Mth.sin(local3_1_mb1d76e92527f5586 * 100.0F) * local3_1_mb1d76e92527f5586 * 0.01F;
      local3_1_mb1d76e92527f5586 = Mth.clamp(local3_1_mb1d76e92527f5586, 0.0F, 1.0F);
      local3_1_mb1d76e92527f5586 *= local3_1_mb1d76e92527f5586;
      local3_1_mb1d76e92527f5586 *= local3_1_mb1d76e92527f5586;
      float local5_3_mb1d76e92527f5586 = (1.0F + local3_1_mb1d76e92527f5586 * 0.4F) * local4_2_mb1d76e92527f5586;
      float local6_4_mb1d76e92527f5586 = (1.0F + local3_1_mb1d76e92527f5586 * 0.1F) / local4_2_mb1d76e92527f5586;
      arg1_mb1d76e92527f5586.scale(local5_3_mb1d76e92527f5586, local6_4_mb1d76e92527f5586, local5_3_mb1d76e92527f5586);
   }

   public CreeperRenderer(EntityRendererProvider.Context arg0_ma3fd43f0a7b2cd93) {
      super(arg0_ma3fd43f0a7b2cd93, new CreeperModel(arg0_ma3fd43f0a7b2cd93.bakeLayer(ModelLayers.CREEPER)), 0.5F);
      this.addLayer(new CreeperPowerLayer(this, arg0_ma3fd43f0a7b2cd93.getModelSet()));
   }

   protected float getWhiteOverlayProgress(CreeperRenderState arg0_me087e24df4f7aa4d) {
      float local2_1_me087e24df4f7aa4d = arg0_me087e24df4f7aa4d.swelling;
      return (int)(local2_1_me087e24df4f7aa4d * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(local2_1_me087e24df4f7aa4d, 0.5F, 1.0F);
   }

   public CreeperRenderState createRenderState() {
      return new CreeperRenderState();
   }
}
