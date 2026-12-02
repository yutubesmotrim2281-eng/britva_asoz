package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PhantomModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.PhantomEyesLayer;
import net.minecraft.client.renderer.entity.state.PhantomRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class PhantomRenderer extends MobRenderer<Phantom, PhantomRenderState, PhantomModel> {
   private static final ResourceLocation PHANTOM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/phantom.png");

   public PhantomRenderState createRenderState() {
      return new PhantomRenderState();
   }

   public void extractRenderState(Phantom arg0_m2ade3c9b004397c7, PhantomRenderState arg1_m2ade3c9b004397c7, float arg2_m2ade3c9b004397c7) {
      super.extractRenderState(arg0_m2ade3c9b004397c7, arg1_m2ade3c9b004397c7, arg2_m2ade3c9b004397c7);
      arg1_m2ade3c9b004397c7.flapTime = arg0_m2ade3c9b004397c7.getUniqueFlapTickOffset() + arg1_m2ade3c9b004397c7.ageInTicks;
      arg1_m2ade3c9b004397c7.size = arg0_m2ade3c9b004397c7.getPhantomSize();
   }

   public ResourceLocation getTextureLocation(PhantomRenderState arg0_m8b44a8d3a53bd978) {
      return PHANTOM_LOCATION;
   }

   public PhantomRenderer(EntityRendererProvider.Context arg0_mad6e31f36d7e60bd) {
      super(arg0_mad6e31f36d7e60bd, new PhantomModel(arg0_mad6e31f36d7e60bd.bakeLayer(ModelLayers.PHANTOM)), 0.75F);
      this.addLayer(new PhantomEyesLayer(this));
   }

   protected void scale(PhantomRenderState arg0_m3fe5fb59c991ff14, PoseStack arg1_m3fe5fb59c991ff14) {
      float local3_1_m3fe5fb59c991ff14 = 1.0F + 0.15F * arg0_m3fe5fb59c991ff14.size;
      arg1_m3fe5fb59c991ff14.scale(local3_1_m3fe5fb59c991ff14, local3_1_m3fe5fb59c991ff14, local3_1_m3fe5fb59c991ff14);
      arg1_m3fe5fb59c991ff14.translate(0.0F, 1.3125F, 0.1875F);
   }

   protected void setupRotations(
      PhantomRenderState arg0_mddfb686d67815aa0, PoseStack arg1_mddfb686d67815aa0, float arg2_mddfb686d67815aa0, float arg3_mddfb686d67815aa0
   ) {
      super.setupRotations(arg0_mddfb686d67815aa0, arg1_mddfb686d67815aa0, arg2_mddfb686d67815aa0, arg3_mddfb686d67815aa0);
      arg1_mddfb686d67815aa0.mulPose(com.mojang.math.Axis.XP.rotationDegrees(arg0_mddfb686d67815aa0.xRot));
   }
}
