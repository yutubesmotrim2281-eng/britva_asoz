package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.TurtleModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.TurtleRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TurtleRenderer extends AgeableMobRenderer<Turtle, TurtleRenderState, TurtleModel> {
   private static final ResourceLocation TURTLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/turtle/big_sea_turtle.png");

   public void extractRenderState(Turtle arg0_m4472b8c7e4fbc939, TurtleRenderState arg1_m4472b8c7e4fbc939, float arg2_m4472b8c7e4fbc939) {
      super.extractRenderState(arg0_m4472b8c7e4fbc939, arg1_m4472b8c7e4fbc939, arg2_m4472b8c7e4fbc939);
      arg1_m4472b8c7e4fbc939.isOnLand = !arg0_m4472b8c7e4fbc939.isInWater() && arg0_m4472b8c7e4fbc939.onGround();
      arg1_m4472b8c7e4fbc939.isLayingEgg = arg0_m4472b8c7e4fbc939.isLayingEgg();
      arg1_m4472b8c7e4fbc939.hasEgg = !arg0_m4472b8c7e4fbc939.isBaby() && arg0_m4472b8c7e4fbc939.hasEgg();
   }

   public TurtleRenderState createRenderState() {
      return new TurtleRenderState();
   }

   public ResourceLocation getTextureLocation(TurtleRenderState arg0_mf80e233510baa444) {
      return TURTLE_LOCATION;
   }

   public TurtleRenderer(EntityRendererProvider.Context arg0_mc91a1975a43c91b7) {
      super(
         arg0_mc91a1975a43c91b7,
         new TurtleModel(arg0_mc91a1975a43c91b7.bakeLayer(ModelLayers.TURTLE)),
         new TurtleModel(arg0_mc91a1975a43c91b7.bakeLayer(ModelLayers.TURTLE_BABY)),
         0.7F
      );
   }

   protected float getShadowRadius(TurtleRenderState arg0_m4b4b6046c04065a9) {
      float local2_1_m4b4b6046c04065a9 = super.getShadowRadius(arg0_m4b4b6046c04065a9);
      return arg0_m4b4b6046c04065a9.isBaby ? local2_1_m4b4b6046c04065a9 * 0.83F : local2_1_m4b4b6046c04065a9;
   }
}
