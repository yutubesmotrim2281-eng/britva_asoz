package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.BreezeEyesLayer;
import net.minecraft.client.renderer.entity.layers.BreezeWindLayer;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BreezeRenderer extends MobRenderer<Breeze, BreezeRenderState, BreezeModel> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/breeze/breeze.png");

   public BreezeRenderer(EntityRendererProvider.Context arg0_m364274a35df2b7be) {
      super(arg0_m364274a35df2b7be, new BreezeModel(arg0_m364274a35df2b7be.bakeLayer(ModelLayers.BREEZE)), 0.5F);
      this.addLayer(new BreezeWindLayer(arg0_m364274a35df2b7be, this));
      this.addLayer(new BreezeEyesLayer(this));
   }

   public ResourceLocation getTextureLocation(BreezeRenderState arg0_m46ce8e6dd56b3183) {
      return TEXTURE_LOCATION;
   }

   public static BreezeModel enable(BreezeModel arg0_m15aea916a836770e, ModelPart... arg1_m15aea916a836770e) {
      arg0_m15aea916a836770e.head().visible = false;
      arg0_m15aea916a836770e.eyes().visible = false;
      arg0_m15aea916a836770e.rods().visible = false;
      arg0_m15aea916a836770e.wind().visible = false;

      for (ModelPart local5_2_m15aea916a836770e : arg1_m15aea916a836770e) {
         local5_2_m15aea916a836770e.visible = true;
      }

      return arg0_m15aea916a836770e;
   }

   public BreezeRenderState createRenderState() {
      return new BreezeRenderState();
   }

   public void render(
      BreezeRenderState arg0_m5bc013b06d2f20bb, PoseStack arg1_m5bc013b06d2f20bb, MultiBufferSource arg2_m5bc013b06d2f20bb, int arg3_m5bc013b06d2f20bb
   ) {
      BreezeModel local5_1_m5bc013b06d2f20bb = this.getModel();
      enable(local5_1_m5bc013b06d2f20bb, local5_1_m5bc013b06d2f20bb.head(), local5_1_m5bc013b06d2f20bb.rods());
      super.render(arg0_m5bc013b06d2f20bb, arg1_m5bc013b06d2f20bb, arg2_m5bc013b06d2f20bb, arg3_m5bc013b06d2f20bb);
   }

   public void extractRenderState(Breeze arg0_m2c365b2143d40771, BreezeRenderState arg1_m2c365b2143d40771, float arg2_m2c365b2143d40771) {
      super.extractRenderState(arg0_m2c365b2143d40771, arg1_m2c365b2143d40771, arg2_m2c365b2143d40771);
      arg1_m2c365b2143d40771.idle.copyFrom(arg0_m2c365b2143d40771.idle);
      arg1_m2c365b2143d40771.shoot.copyFrom(arg0_m2c365b2143d40771.shoot);
      arg1_m2c365b2143d40771.slide.copyFrom(arg0_m2c365b2143d40771.slide);
      arg1_m2c365b2143d40771.slideBack.copyFrom(arg0_m2c365b2143d40771.slideBack);
      arg1_m2c365b2143d40771.inhale.copyFrom(arg0_m2c365b2143d40771.inhale);
      arg1_m2c365b2143d40771.longJump.copyFrom(arg0_m2c365b2143d40771.longJump);
   }
}
