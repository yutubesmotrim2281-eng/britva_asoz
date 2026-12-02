package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.GhastModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GhastRenderer extends MobRenderer<Ghast, GhastRenderState, GhastModel> {
   private static final ResourceLocation GHAST_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/ghast/ghast.png");
   private static final ResourceLocation GHAST_SHOOTING_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/ghast/ghast_shooting.png");

   public ResourceLocation getTextureLocation(GhastRenderState arg0_mfc8a3cf38e7b10c4) {
      return arg0_mfc8a3cf38e7b10c4.isCharging ? GHAST_SHOOTING_LOCATION : GHAST_LOCATION;
   }

   public void extractRenderState(Ghast arg0_m1747c594fe6f9427, GhastRenderState arg1_m1747c594fe6f9427, float arg2_m1747c594fe6f9427) {
      super.extractRenderState(arg0_m1747c594fe6f9427, arg1_m1747c594fe6f9427, arg2_m1747c594fe6f9427);
      arg1_m1747c594fe6f9427.isCharging = arg0_m1747c594fe6f9427.isCharging();
   }

   public GhastRenderState createRenderState() {
      return new GhastRenderState();
   }

   public GhastRenderer(EntityRendererProvider.Context arg0_m5fa6177c1c9afbbd) {
      super(arg0_m5fa6177c1c9afbbd, new GhastModel(arg0_m5fa6177c1c9afbbd.bakeLayer(ModelLayers.GHAST)), 1.5F);
   }
}
