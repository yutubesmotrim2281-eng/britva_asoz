package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class LecternRenderer implements BlockEntityRenderer<LecternBlockEntity> {
   private final BookModel bookModel;

   public void render(
      LecternBlockEntity arg0_m39f975d1d60bf590,
      float arg1_m39f975d1d60bf590,
      PoseStack arg2_m39f975d1d60bf590,
      MultiBufferSource arg3_m39f975d1d60bf590,
      int arg4_m39f975d1d60bf590,
      int arg5_m39f975d1d60bf590
   ) {
      BlockState local7_1_m39f975d1d60bf590 = arg0_m39f975d1d60bf590.getBlockState();
      if (local7_1_m39f975d1d60bf590.getValue(LecternBlock.HAS_BOOK)) {
         arg2_m39f975d1d60bf590.pushPose();
         arg2_m39f975d1d60bf590.translate(0.5F, 1.0625F, 0.5F);
         float local8_2_m39f975d1d60bf590 = local7_1_m39f975d1d60bf590.getValue(LecternBlock.FACING).getClockWise().toYRot();
         arg2_m39f975d1d60bf590.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-local8_2_m39f975d1d60bf590));
         arg2_m39f975d1d60bf590.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(67.5F));
         arg2_m39f975d1d60bf590.translate(0.0F, -0.125F, 0.0F);
         this.bookModel.setupAnim(0.0F, 0.1F, 0.9F, 1.2F);
         VertexConsumer local9_3_m39f975d1d60bf590 = EnchantTableRenderer.BOOK_LOCATION.buffer(arg3_m39f975d1d60bf590, RenderType::entitySolid);
         this.bookModel.renderToBuffer(arg2_m39f975d1d60bf590, local9_3_m39f975d1d60bf590, arg4_m39f975d1d60bf590, arg5_m39f975d1d60bf590);
         arg2_m39f975d1d60bf590.popPose();
      }
   }

   public LecternRenderer(BlockEntityRendererProvider.Context arg0_mf995346d5b4dc5bb) {
      this.bookModel = new BookModel(arg0_mf995346d5b4dc5bb.bakeLayer(ModelLayers.BOOK));
   }
}
