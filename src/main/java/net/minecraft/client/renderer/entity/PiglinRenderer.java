package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.PiglinRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.item.CrossbowItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PiglinRenderer extends HumanoidMobRenderer<AbstractPiglin, PiglinRenderState, PiglinModel> {
   private static final ResourceLocation PIGLIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/piglin/piglin.png");
   private static final ResourceLocation PIGLIN_BRUTE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/piglin/piglin_brute.png");
   public static final CustomHeadLayer.Transforms PIGLIN_CUSTOM_HEAD_TRANSFORMS = new CustomHeadLayer.Transforms(0.0F, 0.0F, 1.0019531F);

   public void extractRenderState(AbstractPiglin arg0_m3a2f6575cb4ed95d, PiglinRenderState arg1_m3a2f6575cb4ed95d, float arg2_m3a2f6575cb4ed95d) {
      super.extractRenderState(arg0_m3a2f6575cb4ed95d, arg1_m3a2f6575cb4ed95d, arg2_m3a2f6575cb4ed95d);
      arg1_m3a2f6575cb4ed95d.isBrute = arg0_m3a2f6575cb4ed95d.getType() == EntityType.PIGLIN_BRUTE;
      arg1_m3a2f6575cb4ed95d.armPose = arg0_m3a2f6575cb4ed95d.getArmPose();
      arg1_m3a2f6575cb4ed95d.maxCrossbowChageDuration = CrossbowItem.getChargeDuration(arg0_m3a2f6575cb4ed95d.getUseItem(), arg0_m3a2f6575cb4ed95d);
      arg1_m3a2f6575cb4ed95d.isConverting = arg0_m3a2f6575cb4ed95d.isConverting();
   }

   public PiglinRenderer(
      EntityRendererProvider.Context arg0_mda908d0b811d55b4,
      ModelLayerLocation arg1_mda908d0b811d55b4,
      ModelLayerLocation arg2_mda908d0b811d55b4,
      ModelLayerLocation arg3_mda908d0b811d55b4,
      ModelLayerLocation arg4_mda908d0b811d55b4,
      ModelLayerLocation arg5_mda908d0b811d55b4,
      ModelLayerLocation arg6_mda908d0b811d55b4
   ) {
      super(
         arg0_mda908d0b811d55b4,
         new PiglinModel(arg0_mda908d0b811d55b4.bakeLayer(arg1_mda908d0b811d55b4)),
         new PiglinModel(arg0_mda908d0b811d55b4.bakeLayer(arg2_mda908d0b811d55b4)),
         0.5F,
         PIGLIN_CUSTOM_HEAD_TRANSFORMS
      );
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            new HumanoidArmorModel(arg0_mda908d0b811d55b4.bakeLayer(arg3_mda908d0b811d55b4)),
            new HumanoidArmorModel(arg0_mda908d0b811d55b4.bakeLayer(arg4_mda908d0b811d55b4)),
            new HumanoidArmorModel(arg0_mda908d0b811d55b4.bakeLayer(arg5_mda908d0b811d55b4)),
            new HumanoidArmorModel(arg0_mda908d0b811d55b4.bakeLayer(arg6_mda908d0b811d55b4)),
            arg0_mda908d0b811d55b4.getEquipmentRenderer()
         )
      );
   }

   public ResourceLocation getTextureLocation(PiglinRenderState arg0_m01fa3ce248386bc5) {
      return arg0_m01fa3ce248386bc5.isBrute ? PIGLIN_BRUTE_LOCATION : PIGLIN_LOCATION;
   }

   public PiglinRenderState createRenderState() {
      return new PiglinRenderState();
   }

   protected boolean isShaking(PiglinRenderState arg0_m052b8a8aac6282c4) {
      return super.isShaking(arg0_m052b8a8aac6282c4) || arg0_m052b8a8aac6282c4.isConverting;
   }
}
