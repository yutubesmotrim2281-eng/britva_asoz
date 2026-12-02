package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class EnchantTableRenderer implements BlockEntityRenderer<EnchantingTableBlockEntity> {
   public static final Material BOOK_LOCATION = new Material(
      TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("entity/enchanting_table_book")
   );
   private final BookModel bookModel;

   public EnchantTableRenderer(BlockEntityRendererProvider.Context arg0_mf226d46e68de5466) {
      this.bookModel = new BookModel(arg0_mf226d46e68de5466.bakeLayer(ModelLayers.BOOK));
   }

   public void render(
      EnchantingTableBlockEntity arg0_m6f6d36a7034f18be,
      float arg1_m6f6d36a7034f18be,
      PoseStack arg2_m6f6d36a7034f18be,
      MultiBufferSource arg3_m6f6d36a7034f18be,
      int arg4_m6f6d36a7034f18be,
      int arg5_m6f6d36a7034f18be
   ) {
      arg2_m6f6d36a7034f18be.pushPose();
      arg2_m6f6d36a7034f18be.translate(0.5F, 0.75F, 0.5F);
      float local7_1_m6f6d36a7034f18be = arg0_m6f6d36a7034f18be.time + arg1_m6f6d36a7034f18be;
      arg2_m6f6d36a7034f18be.translate(0.0F, 0.1F + Mth.sin(local7_1_m6f6d36a7034f18be * 0.1F) * 0.01F, 0.0F);
      float local8_2_m6f6d36a7034f18be = arg0_m6f6d36a7034f18be.rot - arg0_m6f6d36a7034f18be.oRot;

      while (local8_2_m6f6d36a7034f18be >= (float) Math.PI) {
         local8_2_m6f6d36a7034f18be -= (float) (Math.PI * 2);
      }

      while (local8_2_m6f6d36a7034f18be < (float) -Math.PI) {
         local8_2_m6f6d36a7034f18be += (float) (Math.PI * 2);
      }

      float local9_5_m6f6d36a7034f18be = arg0_m6f6d36a7034f18be.oRot + local8_2_m6f6d36a7034f18be * arg1_m6f6d36a7034f18be;
      arg2_m6f6d36a7034f18be.mulPose(com.mojang.math.Axis.YP.rotation(-local9_5_m6f6d36a7034f18be));
      arg2_m6f6d36a7034f18be.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(80.0F));
      float local10_6_m6f6d36a7034f18be = Mth.lerp(arg1_m6f6d36a7034f18be, arg0_m6f6d36a7034f18be.oFlip, arg0_m6f6d36a7034f18be.flip);
      float local11_7_m6f6d36a7034f18be = Mth.frac(local10_6_m6f6d36a7034f18be + 0.25F) * 1.6F - 0.3F;
      float local12_8_m6f6d36a7034f18be = Mth.frac(local10_6_m6f6d36a7034f18be + 0.75F) * 1.6F - 0.3F;
      float local13_9_m6f6d36a7034f18be = Mth.lerp(arg1_m6f6d36a7034f18be, arg0_m6f6d36a7034f18be.oOpen, arg0_m6f6d36a7034f18be.open);
      this.bookModel
         .setupAnim(
            local7_1_m6f6d36a7034f18be,
            Mth.clamp(local11_7_m6f6d36a7034f18be, 0.0F, 1.0F),
            Mth.clamp(local12_8_m6f6d36a7034f18be, 0.0F, 1.0F),
            local13_9_m6f6d36a7034f18be
         );
      VertexConsumer local14_10_m6f6d36a7034f18be = BOOK_LOCATION.buffer(arg3_m6f6d36a7034f18be, RenderType::entitySolid);
      this.bookModel.renderToBuffer(arg2_m6f6d36a7034f18be, local14_10_m6f6d36a7034f18be, arg4_m6f6d36a7034f18be, arg5_m6f6d36a7034f18be);
      arg2_m6f6d36a7034f18be.popPose();
   }
}
