package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.IronGolemCrackinessLayer;
import net.minecraft.client.renderer.entity.layers.IronGolemFlowerLayer;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class IronGolemRenderer extends MobRenderer<IronGolem, IronGolemRenderState, IronGolemModel> {
   private static final ResourceLocation GOLEM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/iron_golem/iron_golem.png");

   public ResourceLocation getTextureLocation(IronGolemRenderState arg0_m2ed65d8439a136ad) {
      return GOLEM_LOCATION;
   }

   public IronGolemRenderer(EntityRendererProvider.Context arg0_m8163f40f329ba154) {
      super(arg0_m8163f40f329ba154, new IronGolemModel(arg0_m8163f40f329ba154.bakeLayer(ModelLayers.IRON_GOLEM)), 0.7F);
      this.addLayer(new IronGolemCrackinessLayer(this));
      this.addLayer(new IronGolemFlowerLayer(this, arg0_m8163f40f329ba154.getBlockRenderDispatcher()));
   }

   protected void setupRotations(
      IronGolemRenderState arg0_maec98018f7d9fcb9, PoseStack arg1_maec98018f7d9fcb9, float arg2_maec98018f7d9fcb9, float arg3_maec98018f7d9fcb9
   ) {
      super.setupRotations(arg0_maec98018f7d9fcb9, arg1_maec98018f7d9fcb9, arg2_maec98018f7d9fcb9, arg3_maec98018f7d9fcb9);
      if (!(arg0_maec98018f7d9fcb9.walkAnimationSpeed < 0.01)) {
         float local5_1_maec98018f7d9fcb9 = 13.0F;
         float local6_2_maec98018f7d9fcb9 = arg0_maec98018f7d9fcb9.walkAnimationPos + 6.0F;
         float local7_3_maec98018f7d9fcb9 = (Math.abs(local6_2_maec98018f7d9fcb9 % 13.0F - 6.5F) - 3.25F) / 3.25F;
         arg1_maec98018f7d9fcb9.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(6.5F * local7_3_maec98018f7d9fcb9));
      }
   }

   public void extractRenderState(IronGolem arg0_m6bca16567b30b8e6, IronGolemRenderState arg1_m6bca16567b30b8e6, float arg2_m6bca16567b30b8e6) {
      super.extractRenderState(arg0_m6bca16567b30b8e6, arg1_m6bca16567b30b8e6, arg2_m6bca16567b30b8e6);
      arg1_m6bca16567b30b8e6.attackTicksRemaining = arg0_m6bca16567b30b8e6.getAttackAnimationTick() > 0.0F
         ? arg0_m6bca16567b30b8e6.getAttackAnimationTick() - arg2_m6bca16567b30b8e6
         : 0.0F;
      arg1_m6bca16567b30b8e6.offerFlowerTick = arg0_m6bca16567b30b8e6.getOfferFlowerTick();
      arg1_m6bca16567b30b8e6.crackiness = arg0_m6bca16567b30b8e6.getCrackiness();
   }

   public IronGolemRenderState createRenderState() {
      return new IronGolemRenderState();
   }
}
