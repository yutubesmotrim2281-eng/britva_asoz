package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Giant;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.model.GiantZombieModel;

@OnlyIn(Dist.CLIENT)
public class GiantMobRenderer extends MobRenderer<Giant, ZombieRenderState, HumanoidModel<ZombieRenderState>> {
   private static final ResourceLocation ZOMBIE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");

   public void extractRenderState(Giant arg0_ma554f62d866fc73b, ZombieRenderState arg1_ma554f62d866fc73b, float arg2_ma554f62d866fc73b) {
      super.extractRenderState(arg0_ma554f62d866fc73b, arg1_ma554f62d866fc73b, arg2_ma554f62d866fc73b);
      HumanoidMobRenderer.extractHumanoidRenderState(arg0_ma554f62d866fc73b, arg1_ma554f62d866fc73b, arg2_ma554f62d866fc73b, this.itemModelResolver);
   }

   public GiantMobRenderer(EntityRendererProvider.Context arg0_mcc08ac6b4d26a528, float arg1_mcc08ac6b4d26a528) {
      super(arg0_mcc08ac6b4d26a528, new net.minecraft.client.model.GiantZombieModel(arg0_mcc08ac6b4d26a528.bakeLayer(ModelLayers.GIANT)), 0.5F * arg1_mcc08ac6b4d26a528);
      this.addLayer(new ItemInHandLayer<>(this));
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            new net.minecraft.client.model.GiantZombieModel(arg0_mcc08ac6b4d26a528.bakeLayer(ModelLayers.GIANT_INNER_ARMOR)),
            new net.minecraft.client.model.GiantZombieModel(arg0_mcc08ac6b4d26a528.bakeLayer(ModelLayers.GIANT_OUTER_ARMOR)),
            arg0_mcc08ac6b4d26a528.getEquipmentRenderer()
         )
      );
   }

   public ResourceLocation getTextureLocation(ZombieRenderState arg0_mf75a501664feecf8) {
      return ZOMBIE_LOCATION;
   }

   public ZombieRenderState createRenderState() {
      return new ZombieRenderState();
   }
}
