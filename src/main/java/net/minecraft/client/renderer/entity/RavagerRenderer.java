package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.RavagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RavagerRenderer extends MobRenderer<Ravager, RavagerRenderState, RavagerModel> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/illager/ravager.png");

   public ResourceLocation getTextureLocation(RavagerRenderState arg0_mcc14bf471d6ee8b0) {
      return TEXTURE_LOCATION;
   }

   public void extractRenderState(Ravager arg0_m7bdbe58798066a97, RavagerRenderState arg1_m7bdbe58798066a97, float arg2_m7bdbe58798066a97) {
      super.extractRenderState(arg0_m7bdbe58798066a97, arg1_m7bdbe58798066a97, arg2_m7bdbe58798066a97);
      arg1_m7bdbe58798066a97.stunnedTicksRemaining = arg0_m7bdbe58798066a97.getStunnedTick() > 0.0F
         ? arg0_m7bdbe58798066a97.getStunnedTick() - arg2_m7bdbe58798066a97
         : 0.0F;
      arg1_m7bdbe58798066a97.attackTicksRemaining = arg0_m7bdbe58798066a97.getAttackTick() > 0.0F
         ? arg0_m7bdbe58798066a97.getAttackTick() - arg2_m7bdbe58798066a97
         : 0.0F;
      if (arg0_m7bdbe58798066a97.getRoarTick() > 0) {
         arg1_m7bdbe58798066a97.roarAnimation = (20 - arg0_m7bdbe58798066a97.getRoarTick() + arg2_m7bdbe58798066a97) / 20.0F;
      } else {
         arg1_m7bdbe58798066a97.roarAnimation = 0.0F;
      }
   }

   public RavagerRenderer(EntityRendererProvider.Context arg0_m374b941606eb523b) {
      super(arg0_m374b941606eb523b, new RavagerModel(arg0_m374b941606eb523b.bakeLayer(ModelLayers.RAVAGER)), 1.1F);
   }

   public RavagerRenderState createRenderState() {
      return new RavagerRenderState();
   }
}
