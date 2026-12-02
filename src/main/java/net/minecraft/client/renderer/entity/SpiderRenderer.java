package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Spider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpiderRenderer<T extends Spider> extends MobRenderer<T, LivingEntityRenderState, SpiderModel> {
   private static final ResourceLocation SPIDER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/spider/spider.png");

   public SpiderRenderer(EntityRendererProvider.Context arg0_m00bd5324e8d590b4) {
      this(arg0_m00bd5324e8d590b4, ModelLayers.SPIDER);
   }

   public LivingEntityRenderState createRenderState() {
      return new LivingEntityRenderState();
   }

   @Override
   public ResourceLocation getTextureLocation(LivingEntityRenderState arg0_m06530413f5dff968) {
      return SPIDER_LOCATION;
   }

   public void extractRenderState(T arg0_m3de186301d532853, LivingEntityRenderState arg1_m3de186301d532853, float arg2_m3de186301d532853) {
      super.extractRenderState(arg0_m3de186301d532853, arg1_m3de186301d532853, arg2_m3de186301d532853);
   }

   @Override
   protected float getFlipDegrees() {
      return 180.0F;
   }

   public SpiderRenderer(EntityRendererProvider.Context arg0_m1d9f7ac80412803e, ModelLayerLocation arg1_m1d9f7ac80412803e) {
      super(arg0_m1d9f7ac80412803e, new SpiderModel(arg0_m1d9f7ac80412803e.bakeLayer(arg1_m1d9f7ac80412803e)), 0.8F);
      this.addLayer(new SpiderEyesLayer<>(this));
   }
}
