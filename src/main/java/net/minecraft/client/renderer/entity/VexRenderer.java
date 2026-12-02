package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.VexModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.VexRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vex;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VexRenderer extends MobRenderer<Vex, VexRenderState, VexModel> {
   private static final ResourceLocation VEX_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/illager/vex.png");
   private static final ResourceLocation VEX_CHARGING_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/illager/vex_charging.png");

   public VexRenderer(EntityRendererProvider.Context arg0_mfce55df07669a5ef) {
      super(arg0_mfce55df07669a5ef, new VexModel(arg0_mfce55df07669a5ef.bakeLayer(ModelLayers.VEX)), 0.3F);
      this.addLayer(new ItemInHandLayer<>(this));
   }

   protected int getBlockLightLevel(Vex arg0_m0dec7a880215c3a4, BlockPos arg1_m0dec7a880215c3a4) {
      return 15;
   }

   public void extractRenderState(Vex arg0_m25159e142a21fa6a, VexRenderState arg1_m25159e142a21fa6a, float arg2_m25159e142a21fa6a) {
      super.extractRenderState(arg0_m25159e142a21fa6a, arg1_m25159e142a21fa6a, arg2_m25159e142a21fa6a);
      ArmedEntityRenderState.extractArmedEntityRenderState(arg0_m25159e142a21fa6a, arg1_m25159e142a21fa6a, this.itemModelResolver);
      arg1_m25159e142a21fa6a.isCharging = arg0_m25159e142a21fa6a.isCharging();
   }

   public VexRenderState createRenderState() {
      return new VexRenderState();
   }

   public ResourceLocation getTextureLocation(VexRenderState arg0_mc3b532a9bd5b9438) {
      return arg0_mc3b532a9bd5b9438.isCharging ? VEX_CHARGING_LOCATION : VEX_LOCATION;
   }
}
