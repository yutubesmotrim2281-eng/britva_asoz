package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.ZombifiedPiglinModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.ZombifiedPiglinRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ZombifiedPiglinRenderer extends HumanoidMobRenderer<ZombifiedPiglin, ZombifiedPiglinRenderState, ZombifiedPiglinModel> {
   private static final ResourceLocation ZOMBIFIED_PIGLIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/piglin/zombified_piglin.png");

   public ResourceLocation getTextureLocation(ZombifiedPiglinRenderState arg0_mdb4cccd2ccff2fce) {
      return ZOMBIFIED_PIGLIN_LOCATION;
   }

   public void extractRenderState(ZombifiedPiglin arg0_m2c8491487b23868d, ZombifiedPiglinRenderState arg1_m2c8491487b23868d, float arg2_m2c8491487b23868d) {
      super.extractRenderState(arg0_m2c8491487b23868d, arg1_m2c8491487b23868d, arg2_m2c8491487b23868d);
      arg1_m2c8491487b23868d.isAggressive = arg0_m2c8491487b23868d.isAggressive();
   }

   public ZombifiedPiglinRenderState createRenderState() {
      return new ZombifiedPiglinRenderState();
   }

   public ZombifiedPiglinRenderer(
      EntityRendererProvider.Context arg0_m6aa0bd4a7b1332a8,
      ModelLayerLocation arg1_m6aa0bd4a7b1332a8,
      ModelLayerLocation arg2_m6aa0bd4a7b1332a8,
      ModelLayerLocation arg3_m6aa0bd4a7b1332a8,
      ModelLayerLocation arg4_m6aa0bd4a7b1332a8,
      ModelLayerLocation arg5_m6aa0bd4a7b1332a8,
      ModelLayerLocation arg6_m6aa0bd4a7b1332a8
   ) {
      super(
         arg0_m6aa0bd4a7b1332a8,
         new ZombifiedPiglinModel(arg0_m6aa0bd4a7b1332a8.bakeLayer(arg1_m6aa0bd4a7b1332a8)),
         new ZombifiedPiglinModel(arg0_m6aa0bd4a7b1332a8.bakeLayer(arg2_m6aa0bd4a7b1332a8)),
         0.5F,
         PiglinRenderer.PIGLIN_CUSTOM_HEAD_TRANSFORMS
      );
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            new HumanoidArmorModel(arg0_m6aa0bd4a7b1332a8.bakeLayer(arg3_m6aa0bd4a7b1332a8)),
            new HumanoidArmorModel(arg0_m6aa0bd4a7b1332a8.bakeLayer(arg4_m6aa0bd4a7b1332a8)),
            new HumanoidArmorModel(arg0_m6aa0bd4a7b1332a8.bakeLayer(arg5_m6aa0bd4a7b1332a8)),
            new HumanoidArmorModel(arg0_m6aa0bd4a7b1332a8.bakeLayer(arg5_m6aa0bd4a7b1332a8)),
            arg0_m6aa0bd4a7b1332a8.getEquipmentRenderer()
         )
      );
   }
}
