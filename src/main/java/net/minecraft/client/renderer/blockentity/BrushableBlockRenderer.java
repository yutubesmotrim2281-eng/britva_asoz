package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class BrushableBlockRenderer implements BlockEntityRenderer<BrushableBlockEntity> {
   private final ItemRenderer itemRenderer;

   public void render(
      BrushableBlockEntity arg0_m0a70384888c3dff2,
      float arg1_m0a70384888c3dff2,
      PoseStack arg2_m0a70384888c3dff2,
      MultiBufferSource arg3_m0a70384888c3dff2,
      int arg4_m0a70384888c3dff2,
      int arg5_m0a70384888c3dff2
   ) {
      if (arg0_m0a70384888c3dff2.getLevel() != null) {
         int local7_1_m0a70384888c3dff2 = arg0_m0a70384888c3dff2.getBlockState().getValue(BlockStateProperties.DUSTED);
         if (local7_1_m0a70384888c3dff2 > 0) {
            Direction local8_2_m0a70384888c3dff2 = arg0_m0a70384888c3dff2.getHitDirection();
            if (local8_2_m0a70384888c3dff2 != null) {
               ItemStack local9_3_m0a70384888c3dff2 = arg0_m0a70384888c3dff2.getItem();
               if (!local9_3_m0a70384888c3dff2.isEmpty()) {
                  arg2_m0a70384888c3dff2.pushPose();
                  arg2_m0a70384888c3dff2.translate(0.0F, 0.5F, 0.0F);
                  float[] local10_4_m0a70384888c3dff2 = this.translations(local8_2_m0a70384888c3dff2, local7_1_m0a70384888c3dff2);
                  arg2_m0a70384888c3dff2.translate(local10_4_m0a70384888c3dff2[0], local10_4_m0a70384888c3dff2[1], local10_4_m0a70384888c3dff2[2]);
                  arg2_m0a70384888c3dff2.mulPose(com.mojang.math.Axis.YP.rotationDegrees(75.0F));
                  boolean local11_8_m0a70384888c3dff2 = local8_2_m0a70384888c3dff2 == Direction.EAST || local8_2_m0a70384888c3dff2 == Direction.WEST;
                  arg2_m0a70384888c3dff2.mulPose(com.mojang.math.Axis.YP.rotationDegrees((local11_8_m0a70384888c3dff2 ? 90 : 0) + 11));
                  arg2_m0a70384888c3dff2.scale(0.5F, 0.5F, 0.5F);
                  int local12_11_m0a70384888c3dff2 = LevelRenderer.getLightColor(
                     arg0_m0a70384888c3dff2.getLevel(),
                     arg0_m0a70384888c3dff2.getBlockState(),
                     arg0_m0a70384888c3dff2.getBlockPos().relative(local8_2_m0a70384888c3dff2)
                  );
                  this.itemRenderer
                     .renderStatic(
                        local9_3_m0a70384888c3dff2,
                        ItemDisplayContext.FIXED,
                        local12_11_m0a70384888c3dff2,
                        OverlayTexture.NO_OVERLAY,
                        arg2_m0a70384888c3dff2,
                        arg3_m0a70384888c3dff2,
                        arg0_m0a70384888c3dff2.getLevel(),
                        0
                     );
                  arg2_m0a70384888c3dff2.popPose();
               }
            }
         }
      }
   }

   public BrushableBlockRenderer(BlockEntityRendererProvider.Context arg0_m77d055a3a6776af6) {
      this.itemRenderer = arg0_m77d055a3a6776af6.getItemRenderer();
   }

   private float[] translations(Direction arg0_m70bbe85a374d1d56, int arg1_m70bbe85a374d1d56) {
      float[] local3_1_m70bbe85a374d1d56 = new float[]{0.5F, 0.0F, 0.5F};
      float local4_2_m70bbe85a374d1d56 = arg1_m70bbe85a374d1d56 / 10.0F * 0.75F;
      switch (arg0_m70bbe85a374d1d56) {
         case EAST:
            local3_1_m70bbe85a374d1d56[0] = 0.73F + local4_2_m70bbe85a374d1d56;
            break;
         case WEST:
            local3_1_m70bbe85a374d1d56[0] = 0.25F - local4_2_m70bbe85a374d1d56;
            break;
         case UP:
            local3_1_m70bbe85a374d1d56[1] = 0.25F + local4_2_m70bbe85a374d1d56;
            break;
         case DOWN:
            local3_1_m70bbe85a374d1d56[1] = -0.23F - local4_2_m70bbe85a374d1d56;
            break;
         case NORTH:
            local3_1_m70bbe85a374d1d56[2] = 0.25F - local4_2_m70bbe85a374d1d56;
            break;
         case SOUTH:
            local3_1_m70bbe85a374d1d56[2] = 0.73F + local4_2_m70bbe85a374d1d56;
      }

      return local3_1_m70bbe85a374d1d56;
   }
}
