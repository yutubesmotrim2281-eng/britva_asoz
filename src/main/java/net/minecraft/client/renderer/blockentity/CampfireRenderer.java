package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class CampfireRenderer implements BlockEntityRenderer<CampfireBlockEntity> {
   private static final float SIZE = 0.375F;
   private final ItemRenderer itemRenderer;

   public void render(
      CampfireBlockEntity arg0_m1ac1806c40a58d3f,
      float arg1_m1ac1806c40a58d3f,
      PoseStack arg2_m1ac1806c40a58d3f,
      MultiBufferSource arg3_m1ac1806c40a58d3f,
      int arg4_m1ac1806c40a58d3f,
      int arg5_m1ac1806c40a58d3f
   ) {
      Direction local7_1_m1ac1806c40a58d3f = arg0_m1ac1806c40a58d3f.getBlockState().getValue(CampfireBlock.FACING);
      NonNullList<ItemStack> local8_2_m1ac1806c40a58d3f = arg0_m1ac1806c40a58d3f.getItems();
      int local9_3_m1ac1806c40a58d3f = (int)arg0_m1ac1806c40a58d3f.getBlockPos().asLong();

      for (int local10_4_m1ac1806c40a58d3f = 0; local10_4_m1ac1806c40a58d3f < local8_2_m1ac1806c40a58d3f.size(); local10_4_m1ac1806c40a58d3f++) {
         ItemStack local11_5_m1ac1806c40a58d3f = local8_2_m1ac1806c40a58d3f.get(local10_4_m1ac1806c40a58d3f);
         if (local11_5_m1ac1806c40a58d3f != ItemStack.EMPTY) {
            arg2_m1ac1806c40a58d3f.pushPose();
            arg2_m1ac1806c40a58d3f.translate(0.5F, 0.44921875F, 0.5F);
            Direction local12_6_m1ac1806c40a58d3f = Direction.from2DDataValue((local10_4_m1ac1806c40a58d3f + local7_1_m1ac1806c40a58d3f.get2DDataValue()) % 4);
            float local13_7_m1ac1806c40a58d3f = -local12_6_m1ac1806c40a58d3f.toYRot();
            arg2_m1ac1806c40a58d3f.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local13_7_m1ac1806c40a58d3f));
            arg2_m1ac1806c40a58d3f.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90.0F));
            arg2_m1ac1806c40a58d3f.translate(-0.3125F, -0.3125F, 0.0F);
            arg2_m1ac1806c40a58d3f.scale(0.375F, 0.375F, 0.375F);
            this.itemRenderer
               .renderStatic(
                  local11_5_m1ac1806c40a58d3f,
                  ItemDisplayContext.FIXED,
                  arg4_m1ac1806c40a58d3f,
                  arg5_m1ac1806c40a58d3f,
                  arg2_m1ac1806c40a58d3f,
                  arg3_m1ac1806c40a58d3f,
                  arg0_m1ac1806c40a58d3f.getLevel(),
                  local9_3_m1ac1806c40a58d3f + local10_4_m1ac1806c40a58d3f
               );
            arg2_m1ac1806c40a58d3f.popPose();
         }
      }
   }

   public CampfireRenderer(BlockEntityRendererProvider.Context arg0_m64885f3d779528f7) {
      this.itemRenderer = arg0_m64885f3d779528f7.getItemRenderer();
   }
}
