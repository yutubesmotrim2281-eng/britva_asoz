package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ShulkerBoxRenderer implements BlockEntityRenderer<ShulkerBoxBlockEntity> {
   private final ShulkerBoxRenderer.ShulkerBoxModel model;

   public void render(
      PoseStack arg0_me22d5cd17ce5c45f,
      MultiBufferSource arg1_me22d5cd17ce5c45f,
      int arg2_me22d5cd17ce5c45f,
      int arg3_me22d5cd17ce5c45f,
      Direction arg4_me22d5cd17ce5c45f,
      float arg5_me22d5cd17ce5c45f,
      Material arg6_me22d5cd17ce5c45f
   ) {
      arg0_me22d5cd17ce5c45f.pushPose();
      arg0_me22d5cd17ce5c45f.translate(0.5F, 0.5F, 0.5F);
      float local8_1_me22d5cd17ce5c45f = 0.9995F;
      arg0_me22d5cd17ce5c45f.scale(0.9995F, 0.9995F, 0.9995F);
      arg0_me22d5cd17ce5c45f.mulPose(arg4_me22d5cd17ce5c45f.getRotation());
      arg0_me22d5cd17ce5c45f.scale(1.0F, -1.0F, -1.0F);
      arg0_me22d5cd17ce5c45f.translate(0.0F, -1.0F, 0.0F);
      this.model.animate(arg5_me22d5cd17ce5c45f);
      VertexConsumer local9_2_me22d5cd17ce5c45f = arg6_me22d5cd17ce5c45f.buffer(arg1_me22d5cd17ce5c45f, this.model::renderType);
      this.model.renderToBuffer(arg0_me22d5cd17ce5c45f, local9_2_me22d5cd17ce5c45f, arg2_me22d5cd17ce5c45f, arg3_me22d5cd17ce5c45f);
      arg0_me22d5cd17ce5c45f.popPose();
   }

   public ShulkerBoxRenderer(EntityModelSet arg0_m5d3a26ec20c8467b) {
      this.model = new ShulkerBoxRenderer.ShulkerBoxModel(arg0_m5d3a26ec20c8467b.bakeLayer(ModelLayers.SHULKER_BOX));
   }

   public ShulkerBoxRenderer(BlockEntityRendererProvider.Context arg0_m2bfe5664221c2256) {
      this(arg0_m2bfe5664221c2256.getModelSet());
   }

   public void render(
      ShulkerBoxBlockEntity arg0_me944cf151842ea26,
      float arg1_me944cf151842ea26,
      PoseStack arg2_me944cf151842ea26,
      MultiBufferSource arg3_me944cf151842ea26,
      int arg4_me944cf151842ea26,
      int arg5_me944cf151842ea26
   ) {
      Direction local7_1_me944cf151842ea26 = arg0_me944cf151842ea26.getBlockState().getValueOrElse(ShulkerBoxBlock.FACING, Direction.UP);
      DyeColor local8_2_me944cf151842ea26 = arg0_me944cf151842ea26.getColor();
      Material local9_3_me944cf151842ea26;
      if (local8_2_me944cf151842ea26 == null) {
         local9_3_me944cf151842ea26 = Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION;
      } else {
         local9_3_me944cf151842ea26 = Sheets.getShulkerBoxMaterial(local8_2_me944cf151842ea26);
      }

      float local10_6_me944cf151842ea26 = arg0_me944cf151842ea26.getProgress(arg1_me944cf151842ea26);
      this.render(
         arg2_me944cf151842ea26,
         arg3_me944cf151842ea26,
         arg4_me944cf151842ea26,
         arg5_me944cf151842ea26,
         local7_1_me944cf151842ea26,
         local10_6_me944cf151842ea26,
         local9_3_me944cf151842ea26
      );
   }

   @OnlyIn(Dist.CLIENT)
   static class ShulkerBoxModel extends Model {
      private final ModelPart lid;

      public ShulkerBoxModel(ModelPart arg0_mfcf3cfce0cc20008) {
         super(arg0_mfcf3cfce0cc20008, RenderType::entityCutoutNoCull);
         this.lid = arg0_mfcf3cfce0cc20008.getChild("lid");
      }

      public void animate(float arg0_m4c36e09da879914d) {
         this.lid.setPos(0.0F, 24.0F - arg0_m4c36e09da879914d * 0.5F * 16.0F, 0.0F);
         this.lid.yRot = 270.0F * arg0_m4c36e09da879914d * (float) (Math.PI / 180.0);
      }
   }
}
