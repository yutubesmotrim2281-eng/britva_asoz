package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.WardenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.WardenRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WardenRenderer extends MobRenderer<Warden, WardenRenderState, WardenModel> {
   private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/warden/warden.png");
   private static final ResourceLocation BIOLUMINESCENT_LAYER_TEXTURE = ResourceLocation.withDefaultNamespace(
      "textures/entity/warden/warden_bioluminescent_layer.png"
   );
   private static final ResourceLocation HEART_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/warden/warden_heart.png");
   private static final ResourceLocation PULSATING_SPOTS_TEXTURE_1 = ResourceLocation.withDefaultNamespace(
      "textures/entity/warden/warden_pulsating_spots_1.png"
   );
   private static final ResourceLocation PULSATING_SPOTS_TEXTURE_2 = ResourceLocation.withDefaultNamespace(
      "textures/entity/warden/warden_pulsating_spots_2.png"
   );

   public ResourceLocation getTextureLocation(WardenRenderState arg0_md1b4ec3e1aecbd35) {
      return TEXTURE;
   }

   public WardenRenderer(EntityRendererProvider.Context arg0_m3f46a40822db8d7e) {
      super(arg0_m3f46a40822db8d7e, new WardenModel(arg0_m3f46a40822db8d7e.bakeLayer(ModelLayers.WARDEN)), 0.9F);
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this,
            BIOLUMINESCENT_LAYER_TEXTURE,
            (arg0_m92c4292f1a98bee7, arg1_m92c4292f1a98bee7) -> 1.0F,
            WardenModel::getBioluminescentLayerModelParts,
            RenderType::entityTranslucentEmissive,
            false
         )
      );
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this,
            PULSATING_SPOTS_TEXTURE_1,
            (arg0_m5511d292698e396a, arg1_m5511d292698e396a) -> Math.max(0.0F, Mth.cos(arg1_m5511d292698e396a * 0.045F) * 0.25F),
            WardenModel::getPulsatingSpotsLayerModelParts,
            RenderType::entityTranslucentEmissive,
            false
         )
      );
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this,
            PULSATING_SPOTS_TEXTURE_2,
            (arg0_m92dd06b5de84d9f5, arg1_m92dd06b5de84d9f5) -> Math.max(0.0F, Mth.cos(arg1_m92dd06b5de84d9f5 * 0.045F + (float) Math.PI) * 0.25F),
            WardenModel::getPulsatingSpotsLayerModelParts,
            RenderType::entityTranslucentEmissive,
            false
         )
      );
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this,
            TEXTURE,
            (arg0_m56f83b6c5ea48852, arg1_m56f83b6c5ea48852) -> arg0_m56f83b6c5ea48852.tendrilAnimation,
            WardenModel::getTendrilsLayerModelParts,
            RenderType::entityTranslucentEmissive,
            false
         )
      );
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this,
            HEART_TEXTURE,
            (arg0_m3d2213527fe9bea0, arg1_m3d2213527fe9bea0) -> arg0_m3d2213527fe9bea0.heartAnimation,
            WardenModel::getHeartLayerModelParts,
            RenderType::entityTranslucentEmissive,
            false
         )
      );
   }

   public WardenRenderState createRenderState() {
      return new WardenRenderState();
   }

   public void extractRenderState(Warden arg0_m8c71aa4c43f51674, WardenRenderState arg1_m8c71aa4c43f51674, float arg2_m8c71aa4c43f51674) {
      super.extractRenderState(arg0_m8c71aa4c43f51674, arg1_m8c71aa4c43f51674, arg2_m8c71aa4c43f51674);
      arg1_m8c71aa4c43f51674.tendrilAnimation = arg0_m8c71aa4c43f51674.getTendrilAnimation(arg2_m8c71aa4c43f51674);
      arg1_m8c71aa4c43f51674.heartAnimation = arg0_m8c71aa4c43f51674.getHeartAnimation(arg2_m8c71aa4c43f51674);
      arg1_m8c71aa4c43f51674.roarAnimationState.copyFrom(arg0_m8c71aa4c43f51674.roarAnimationState);
      arg1_m8c71aa4c43f51674.sniffAnimationState.copyFrom(arg0_m8c71aa4c43f51674.sniffAnimationState);
      arg1_m8c71aa4c43f51674.emergeAnimationState.copyFrom(arg0_m8c71aa4c43f51674.emergeAnimationState);
      arg1_m8c71aa4c43f51674.diggingAnimationState.copyFrom(arg0_m8c71aa4c43f51674.diggingAnimationState);
      arg1_m8c71aa4c43f51674.attackAnimationState.copyFrom(arg0_m8c71aa4c43f51674.attackAnimationState);
      arg1_m8c71aa4c43f51674.sonicBoomAnimationState.copyFrom(arg0_m8c71aa4c43f51674.sonicBoomAnimationState);
   }
}
