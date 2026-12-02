package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.StriderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SaddleLayer;
import net.minecraft.client.renderer.entity.state.StriderRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Strider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StriderRenderer extends AgeableMobRenderer<Strider, StriderRenderState, StriderModel> {
   private static final ResourceLocation STRIDER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/strider/strider.png");
   private static final ResourceLocation COLD_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/strider/strider_cold.png");
   private static final float SHADOW_RADIUS = 0.5F;

   public StriderRenderState createRenderState() {
      return new StriderRenderState();
   }

   protected float getShadowRadius(StriderRenderState arg0_meaedc63431cc0c13) {
      float local2_1_meaedc63431cc0c13 = super.getShadowRadius(arg0_meaedc63431cc0c13);
      return arg0_meaedc63431cc0c13.isBaby ? local2_1_meaedc63431cc0c13 * 0.5F : local2_1_meaedc63431cc0c13;
   }

   public void extractRenderState(Strider arg0_m8b38bf95becbc2fe, StriderRenderState arg1_m8b38bf95becbc2fe, float arg2_m8b38bf95becbc2fe) {
      super.extractRenderState(arg0_m8b38bf95becbc2fe, arg1_m8b38bf95becbc2fe, arg2_m8b38bf95becbc2fe);
      arg1_m8b38bf95becbc2fe.isSaddled = arg0_m8b38bf95becbc2fe.isSaddled();
      arg1_m8b38bf95becbc2fe.isSuffocating = arg0_m8b38bf95becbc2fe.isSuffocating();
      arg1_m8b38bf95becbc2fe.isRidden = arg0_m8b38bf95becbc2fe.isVehicle();
   }

   protected boolean isShaking(StriderRenderState arg0_me86c5faa2dd96ba0) {
      return super.isShaking(arg0_me86c5faa2dd96ba0) || arg0_me86c5faa2dd96ba0.isSuffocating;
   }

   public ResourceLocation getTextureLocation(StriderRenderState arg0_m386bae35a1ab0cf5) {
      return arg0_m386bae35a1ab0cf5.isSuffocating ? COLD_LOCATION : STRIDER_LOCATION;
   }

   public StriderRenderer(EntityRendererProvider.Context arg0_m60495132a20bfeab) {
      super(
         arg0_m60495132a20bfeab,
         new StriderModel(arg0_m60495132a20bfeab.bakeLayer(ModelLayers.STRIDER)),
         new StriderModel(arg0_m60495132a20bfeab.bakeLayer(ModelLayers.STRIDER_BABY)),
         0.5F
      );
      this.addLayer(
         new SaddleLayer<>(
            this,
            new StriderModel(arg0_m60495132a20bfeab.bakeLayer(ModelLayers.STRIDER_SADDLE)),
            new StriderModel(arg0_m60495132a20bfeab.bakeLayer(ModelLayers.STRIDER_BABY_SADDLE)),
            ResourceLocation.withDefaultNamespace("textures/entity/strider/strider_saddle.png")
         )
      );
   }
}
