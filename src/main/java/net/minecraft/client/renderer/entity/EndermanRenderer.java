package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CarriedBlockLayer;
import net.minecraft.client.renderer.entity.layers.EnderEyesLayer;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EndermanRenderer extends MobRenderer<EnderMan, EndermanRenderState, EndermanModel<EndermanRenderState>> {
   private static final ResourceLocation ENDERMAN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderman/enderman.png");
   private final RandomSource random = RandomSource.create();

   public EndermanRenderState createRenderState() {
      return new EndermanRenderState();
   }

   public EndermanRenderer(EntityRendererProvider.Context arg0_m0b190751390d5042) {
      super(arg0_m0b190751390d5042, new EndermanModel<>(arg0_m0b190751390d5042.bakeLayer(ModelLayers.ENDERMAN)), 0.5F);
      this.addLayer(new EnderEyesLayer(this));
      this.addLayer(new CarriedBlockLayer(this, arg0_m0b190751390d5042.getBlockRenderDispatcher()));
   }

   public ResourceLocation getTextureLocation(EndermanRenderState arg0_m1123b33e82c9c098) {
      return ENDERMAN_LOCATION;
   }

   public Vec3 getRenderOffset(EndermanRenderState arg0_m581a49355cdfcf3c) {
      Vec3 local2_1_m581a49355cdfcf3c = super.getRenderOffset(arg0_m581a49355cdfcf3c);
      if (arg0_m581a49355cdfcf3c.isCreepy) {
         double local3_2_m581a49355cdfcf3c = 0.02 * arg0_m581a49355cdfcf3c.scale;
         return local2_1_m581a49355cdfcf3c.add(
            this.random.nextGaussian() * local3_2_m581a49355cdfcf3c, 0.0, this.random.nextGaussian() * local3_2_m581a49355cdfcf3c
         );
      } else {
         return local2_1_m581a49355cdfcf3c;
      }
   }

   public void extractRenderState(EnderMan arg0_m3c515a07d1a9c901, EndermanRenderState arg1_m3c515a07d1a9c901, float arg2_m3c515a07d1a9c901) {
      super.extractRenderState(arg0_m3c515a07d1a9c901, arg1_m3c515a07d1a9c901, arg2_m3c515a07d1a9c901);
      HumanoidMobRenderer.extractHumanoidRenderState(arg0_m3c515a07d1a9c901, arg1_m3c515a07d1a9c901, arg2_m3c515a07d1a9c901, this.itemModelResolver);
      arg1_m3c515a07d1a9c901.isCreepy = arg0_m3c515a07d1a9c901.isCreepy();
      arg1_m3c515a07d1a9c901.carriedBlock = arg0_m3c515a07d1a9c901.getCarriedBlock();
   }
}
