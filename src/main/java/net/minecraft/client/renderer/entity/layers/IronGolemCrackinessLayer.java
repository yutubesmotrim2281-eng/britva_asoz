package net.minecraft.client.renderer.entity.layers;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Crackiness;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IronGolemCrackinessLayer extends RenderLayer<IronGolemRenderState, IronGolemModel> {
   private static final Map<Crackiness.Level, ResourceLocation> resourceLocations = ImmutableMap.of(
      Crackiness.Level.LOW,
      ResourceLocation.withDefaultNamespace("textures/entity/iron_golem/iron_golem_crackiness_low.png"),
      Crackiness.Level.MEDIUM,
      ResourceLocation.withDefaultNamespace("textures/entity/iron_golem/iron_golem_crackiness_medium.png"),
      Crackiness.Level.HIGH,
      ResourceLocation.withDefaultNamespace("textures/entity/iron_golem/iron_golem_crackiness_high.png")
   );

   public IronGolemCrackinessLayer(RenderLayerParent<IronGolemRenderState, IronGolemModel> arg0_m457f53b4fbaa41f0) {
      super(arg0_m457f53b4fbaa41f0);
   }

   public void render(
      PoseStack arg0_meb55ef324f082d6c,
      MultiBufferSource arg1_meb55ef324f082d6c,
      int arg2_meb55ef324f082d6c,
      IronGolemRenderState arg3_meb55ef324f082d6c,
      float arg4_meb55ef324f082d6c,
      float arg5_meb55ef324f082d6c
   ) {
      if (!arg3_meb55ef324f082d6c.isInvisible) {
         Crackiness.Level local7_1_meb55ef324f082d6c = arg3_meb55ef324f082d6c.crackiness;
         if (local7_1_meb55ef324f082d6c != Crackiness.Level.NONE) {
            ResourceLocation local8_2_meb55ef324f082d6c = resourceLocations.get(local7_1_meb55ef324f082d6c);
            renderColoredCutoutModel(
               this.getParentModel(),
               local8_2_meb55ef324f082d6c,
               arg0_meb55ef324f082d6c,
               arg1_meb55ef324f082d6c,
               arg2_meb55ef324f082d6c,
               arg3_meb55ef324f082d6c,
               -1
            );
         }
      }
   }
}
