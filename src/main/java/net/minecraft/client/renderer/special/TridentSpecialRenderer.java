package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TridentSpecialRenderer implements NoDataSpecialModelRenderer {
   private final TridentModel model;

   public TridentSpecialRenderer(TridentModel arg0_m838916bb69125973) {
      this.model = arg0_m838916bb69125973;
   }

   @Override
   public void render(
      ItemDisplayContext arg0_ma0e5932fec55f887,
      PoseStack arg1_ma0e5932fec55f887,
      MultiBufferSource arg2_ma0e5932fec55f887,
      int arg3_ma0e5932fec55f887,
      int arg4_ma0e5932fec55f887,
      boolean arg5_ma0e5932fec55f887
   ) {
      arg1_ma0e5932fec55f887.pushPose();
      arg1_ma0e5932fec55f887.scale(1.0F, -1.0F, -1.0F);
      VertexConsumer local7_1_ma0e5932fec55f887 = ItemRenderer.getFoilBuffer(
         arg2_ma0e5932fec55f887, this.model.renderType(TridentModel.TEXTURE), false, arg5_ma0e5932fec55f887
      );
      this.model.renderToBuffer(arg1_ma0e5932fec55f887, local7_1_ma0e5932fec55f887, arg3_ma0e5932fec55f887, arg4_ma0e5932fec55f887);
      arg1_ma0e5932fec55f887.popPose();
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<TridentSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new TridentSpecialRenderer.Unbaked());

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet var1) {
         return new TridentSpecialRenderer(new TridentModel(var1.bakeLayer(ModelLayers.TRIDENT)));
      }

      @Override
      public MapCodec<TridentSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }
   }
}
