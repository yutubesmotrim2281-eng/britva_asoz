package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.ConduitRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ConduitSpecialRenderer implements NoDataSpecialModelRenderer {
   private final ModelPart model;

   @Override
   public void render(
      ItemDisplayContext arg0_m101e1db6c17b57a2,
      PoseStack arg1_m101e1db6c17b57a2,
      MultiBufferSource arg2_m101e1db6c17b57a2,
      int arg3_m101e1db6c17b57a2,
      int arg4_m101e1db6c17b57a2,
      boolean arg5_m101e1db6c17b57a2
   ) {
      VertexConsumer local7_1_m101e1db6c17b57a2 = ConduitRenderer.SHELL_TEXTURE.buffer(arg2_m101e1db6c17b57a2, RenderType::entitySolid);
      arg1_m101e1db6c17b57a2.pushPose();
      arg1_m101e1db6c17b57a2.translate(0.5F, 0.5F, 0.5F);
      this.model.render(arg1_m101e1db6c17b57a2, local7_1_m101e1db6c17b57a2, arg3_m101e1db6c17b57a2, arg4_m101e1db6c17b57a2);
      arg1_m101e1db6c17b57a2.popPose();
   }

   public ConduitSpecialRenderer(ModelPart arg0_m92a654f6fbc1f668) {
      this.model = arg0_m92a654f6fbc1f668;
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<ConduitSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new ConduitSpecialRenderer.Unbaked());

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet var1) {
         return new ConduitSpecialRenderer(var1.bakeLayer(ModelLayers.CONDUIT_SHELL));
      }

      @Override
      public MapCodec<ConduitSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }
   }
}
