package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.BeeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.BeeRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Bee;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BeeRenderer extends AgeableMobRenderer<Bee, BeeRenderState, BeeModel> {
   private static final ResourceLocation ANGRY_BEE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/bee/bee_angry.png");
   private static final ResourceLocation ANGRY_NECTAR_BEE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/bee/bee_angry_nectar.png");
   private static final ResourceLocation BEE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/bee/bee.png");
   private static final ResourceLocation NECTAR_BEE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/bee/bee_nectar.png");

   public BeeRenderState createRenderState() {
      return new BeeRenderState();
   }

   public BeeRenderer(EntityRendererProvider.Context arg0_m4a54b1127498af18) {
      super(
         arg0_m4a54b1127498af18,
         new BeeModel(arg0_m4a54b1127498af18.bakeLayer(ModelLayers.BEE)),
         new BeeModel(arg0_m4a54b1127498af18.bakeLayer(ModelLayers.BEE_BABY)),
         0.4F
      );
   }

   public void extractRenderState(Bee arg0_m4b302782b40e0499, BeeRenderState arg1_m4b302782b40e0499, float arg2_m4b302782b40e0499) {
      super.extractRenderState(arg0_m4b302782b40e0499, arg1_m4b302782b40e0499, arg2_m4b302782b40e0499);
      arg1_m4b302782b40e0499.rollAmount = arg0_m4b302782b40e0499.getRollAmount(arg2_m4b302782b40e0499);
      arg1_m4b302782b40e0499.hasStinger = !arg0_m4b302782b40e0499.hasStung();
      arg1_m4b302782b40e0499.isOnGround = arg0_m4b302782b40e0499.onGround() && arg0_m4b302782b40e0499.getDeltaMovement().lengthSqr() < 1.0E-7;
      arg1_m4b302782b40e0499.isAngry = arg0_m4b302782b40e0499.isAngry();
      arg1_m4b302782b40e0499.hasNectar = arg0_m4b302782b40e0499.hasNectar();
   }

   public ResourceLocation getTextureLocation(BeeRenderState arg0_m45046460a1f26c08) {
      if (arg0_m45046460a1f26c08.isAngry) {
         return arg0_m45046460a1f26c08.hasNectar ? ANGRY_NECTAR_BEE_TEXTURE : ANGRY_BEE_TEXTURE;
      } else {
         return arg0_m45046460a1f26c08.hasNectar ? NECTAR_BEE_TEXTURE : BEE_TEXTURE;
      }
   }
}
