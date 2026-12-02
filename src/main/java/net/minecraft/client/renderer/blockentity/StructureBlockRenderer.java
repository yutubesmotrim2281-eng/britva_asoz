package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StructureBlockRenderer implements BlockEntityRenderer<StructureBlockEntity> {
   public void render(
      StructureBlockEntity arg0_m3c8dded7b98a9c9c,
      float arg1_m3c8dded7b98a9c9c,
      PoseStack arg2_m3c8dded7b98a9c9c,
      MultiBufferSource arg3_m3c8dded7b98a9c9c,
      int arg4_m3c8dded7b98a9c9c,
      int arg5_m3c8dded7b98a9c9c
   ) {
      if (Minecraft.getInstance().player.canUseGameMasterBlocks() || Minecraft.getInstance().player.isSpectator()) {
         BlockPos local7_2_m3c8dded7b98a9c9c = arg0_m3c8dded7b98a9c9c.getStructurePos();
         Vec3i local8_3_m3c8dded7b98a9c9c = arg0_m3c8dded7b98a9c9c.getStructureSize();
         if (local8_3_m3c8dded7b98a9c9c.getX() >= 1
            && local8_3_m3c8dded7b98a9c9c.getY() >= 1
            && local8_3_m3c8dded7b98a9c9c.getZ() >= 1
            && (arg0_m3c8dded7b98a9c9c.getMode() == StructureMode.SAVE || arg0_m3c8dded7b98a9c9c.getMode() == StructureMode.LOAD)) {
            double local9_5_m3c8dded7b98a9c9c = local7_2_m3c8dded7b98a9c9c.getX();
            double local11_6_m3c8dded7b98a9c9c = local7_2_m3c8dded7b98a9c9c.getZ();
            double local13_7_m3c8dded7b98a9c9c = local7_2_m3c8dded7b98a9c9c.getY();
            double local15_8_m3c8dded7b98a9c9c = local13_7_m3c8dded7b98a9c9c + local8_3_m3c8dded7b98a9c9c.getY();
            double local17_10_m3c8dded7b98a9c9c;
            double local19_11_m3c8dded7b98a9c9c;
            switch (arg0_m3c8dded7b98a9c9c.getMirror()) {
               case LEFT_RIGHT:
                  local17_10_m3c8dded7b98a9c9c = local8_3_m3c8dded7b98a9c9c.getX();
                  local19_11_m3c8dded7b98a9c9c = -local8_3_m3c8dded7b98a9c9c.getZ();
                  break;
               case FRONT_BACK:
                  local17_10_m3c8dded7b98a9c9c = -local8_3_m3c8dded7b98a9c9c.getX();
                  local19_11_m3c8dded7b98a9c9c = local8_3_m3c8dded7b98a9c9c.getZ();
                  break;
               default:
                  local17_10_m3c8dded7b98a9c9c = local8_3_m3c8dded7b98a9c9c.getX();
                  local19_11_m3c8dded7b98a9c9c = local8_3_m3c8dded7b98a9c9c.getZ();
            }

            double local21_48_m3c8dded7b98a9c9c;
            double local23_51_m3c8dded7b98a9c9c;
            double local25_52_m3c8dded7b98a9c9c;
            double local27_53_m3c8dded7b98a9c9c;
            switch (arg0_m3c8dded7b98a9c9c.getRotation()) {
               case CLOCKWISE_90:
                  local21_48_m3c8dded7b98a9c9c = local19_11_m3c8dded7b98a9c9c < 0.0 ? local9_5_m3c8dded7b98a9c9c : local9_5_m3c8dded7b98a9c9c + 1.0;
                  local23_51_m3c8dded7b98a9c9c = local17_10_m3c8dded7b98a9c9c < 0.0 ? local11_6_m3c8dded7b98a9c9c + 1.0 : local11_6_m3c8dded7b98a9c9c;
                  local25_52_m3c8dded7b98a9c9c = local21_48_m3c8dded7b98a9c9c - local19_11_m3c8dded7b98a9c9c;
                  local27_53_m3c8dded7b98a9c9c = local23_51_m3c8dded7b98a9c9c + local17_10_m3c8dded7b98a9c9c;
                  break;
               case CLOCKWISE_180:
                  local21_48_m3c8dded7b98a9c9c = local17_10_m3c8dded7b98a9c9c < 0.0 ? local9_5_m3c8dded7b98a9c9c : local9_5_m3c8dded7b98a9c9c + 1.0;
                  local23_51_m3c8dded7b98a9c9c = local19_11_m3c8dded7b98a9c9c < 0.0 ? local11_6_m3c8dded7b98a9c9c : local11_6_m3c8dded7b98a9c9c + 1.0;
                  local25_52_m3c8dded7b98a9c9c = local21_48_m3c8dded7b98a9c9c - local17_10_m3c8dded7b98a9c9c;
                  local27_53_m3c8dded7b98a9c9c = local23_51_m3c8dded7b98a9c9c - local19_11_m3c8dded7b98a9c9c;
                  break;
               case COUNTERCLOCKWISE_90:
                  local21_48_m3c8dded7b98a9c9c = local19_11_m3c8dded7b98a9c9c < 0.0 ? local9_5_m3c8dded7b98a9c9c + 1.0 : local9_5_m3c8dded7b98a9c9c;
                  local23_51_m3c8dded7b98a9c9c = local17_10_m3c8dded7b98a9c9c < 0.0 ? local11_6_m3c8dded7b98a9c9c : local11_6_m3c8dded7b98a9c9c + 1.0;
                  local25_52_m3c8dded7b98a9c9c = local21_48_m3c8dded7b98a9c9c + local19_11_m3c8dded7b98a9c9c;
                  local27_53_m3c8dded7b98a9c9c = local23_51_m3c8dded7b98a9c9c - local17_10_m3c8dded7b98a9c9c;
                  break;
               default:
                  local21_48_m3c8dded7b98a9c9c = local17_10_m3c8dded7b98a9c9c < 0.0 ? local9_5_m3c8dded7b98a9c9c + 1.0 : local9_5_m3c8dded7b98a9c9c;
                  local23_51_m3c8dded7b98a9c9c = local19_11_m3c8dded7b98a9c9c < 0.0 ? local11_6_m3c8dded7b98a9c9c + 1.0 : local11_6_m3c8dded7b98a9c9c;
                  local25_52_m3c8dded7b98a9c9c = local21_48_m3c8dded7b98a9c9c + local17_10_m3c8dded7b98a9c9c;
                  local27_53_m3c8dded7b98a9c9c = local23_51_m3c8dded7b98a9c9c + local19_11_m3c8dded7b98a9c9c;
            }

            float local29_54_m3c8dded7b98a9c9c = 1.0F;
            float local30_55_m3c8dded7b98a9c9c = 0.9F;
            float local31_56_m3c8dded7b98a9c9c = 0.5F;
            if (arg0_m3c8dded7b98a9c9c.getMode() == StructureMode.SAVE || arg0_m3c8dded7b98a9c9c.getShowBoundingBox()) {
               VertexConsumer local32_58_m3c8dded7b98a9c9c = arg3_m3c8dded7b98a9c9c.getBuffer(RenderType.lines());
               ShapeRenderer.renderLineBox(
                  arg2_m3c8dded7b98a9c9c,
                  local32_58_m3c8dded7b98a9c9c,
                  local21_48_m3c8dded7b98a9c9c,
                  local13_7_m3c8dded7b98a9c9c,
                  local23_51_m3c8dded7b98a9c9c,
                  local25_52_m3c8dded7b98a9c9c,
                  local15_8_m3c8dded7b98a9c9c,
                  local27_53_m3c8dded7b98a9c9c,
                  0.9F,
                  0.9F,
                  0.9F,
                  1.0F,
                  0.5F,
                  0.5F,
                  0.5F
               );
            }

            if (arg0_m3c8dded7b98a9c9c.getMode() == StructureMode.SAVE && arg0_m3c8dded7b98a9c9c.getShowAir()) {
               this.renderInvisibleBlocks(arg0_m3c8dded7b98a9c9c, arg3_m3c8dded7b98a9c9c, arg2_m3c8dded7b98a9c9c);
            }
         }
      }
   }

   private void renderInvisibleBlocks(StructureBlockEntity arg0_m7a5e34908b048985, MultiBufferSource arg1_m7a5e34908b048985, PoseStack arg2_m7a5e34908b048985) {
      BlockGetter local4_1_m7a5e34908b048985 = arg0_m7a5e34908b048985.getLevel();
      VertexConsumer local5_2_m7a5e34908b048985 = arg1_m7a5e34908b048985.getBuffer(RenderType.lines());
      BlockPos local6_3_m7a5e34908b048985 = arg0_m7a5e34908b048985.getBlockPos();
      BlockPos local7_4_m7a5e34908b048985 = StructureUtils.getStructureOrigin(arg0_m7a5e34908b048985);

      for (BlockPos local9_6_m7a5e34908b048985 : BlockPos.betweenClosed(
         local7_4_m7a5e34908b048985, local7_4_m7a5e34908b048985.offset(arg0_m7a5e34908b048985.getStructureSize()).offset(-1, -1, -1)
      )) {
         BlockState local10_7_m7a5e34908b048985 = local4_1_m7a5e34908b048985.getBlockState(local9_6_m7a5e34908b048985);
         boolean local11_8_m7a5e34908b048985 = local10_7_m7a5e34908b048985.isAir();
         boolean local12_9_m7a5e34908b048985 = local10_7_m7a5e34908b048985.is(Blocks.STRUCTURE_VOID);
         boolean local13_10_m7a5e34908b048985 = local10_7_m7a5e34908b048985.is(Blocks.BARRIER);
         boolean local14_11_m7a5e34908b048985 = local10_7_m7a5e34908b048985.is(Blocks.LIGHT);
         boolean local15_15_m7a5e34908b048985 = local12_9_m7a5e34908b048985 || local13_10_m7a5e34908b048985 || local14_11_m7a5e34908b048985;
         if (local11_8_m7a5e34908b048985 || local15_15_m7a5e34908b048985) {
            float local16_19_m7a5e34908b048985 = local11_8_m7a5e34908b048985 ? 0.05F : 0.0F;
            double local17_20_m7a5e34908b048985 = local9_6_m7a5e34908b048985.getX() - local6_3_m7a5e34908b048985.getX() + 0.45F - local16_19_m7a5e34908b048985;
            double local19_21_m7a5e34908b048985 = local9_6_m7a5e34908b048985.getY() - local6_3_m7a5e34908b048985.getY() + 0.45F - local16_19_m7a5e34908b048985;
            double local21_22_m7a5e34908b048985 = local9_6_m7a5e34908b048985.getZ() - local6_3_m7a5e34908b048985.getZ() + 0.45F - local16_19_m7a5e34908b048985;
            double local23_23_m7a5e34908b048985 = local9_6_m7a5e34908b048985.getX() - local6_3_m7a5e34908b048985.getX() + 0.55F + local16_19_m7a5e34908b048985;
            double local25_24_m7a5e34908b048985 = local9_6_m7a5e34908b048985.getY() - local6_3_m7a5e34908b048985.getY() + 0.55F + local16_19_m7a5e34908b048985;
            double local27_25_m7a5e34908b048985 = local9_6_m7a5e34908b048985.getZ() - local6_3_m7a5e34908b048985.getZ() + 0.55F + local16_19_m7a5e34908b048985;
            if (local11_8_m7a5e34908b048985) {
               ShapeRenderer.renderLineBox(
                  arg2_m7a5e34908b048985,
                  local5_2_m7a5e34908b048985,
                  local17_20_m7a5e34908b048985,
                  local19_21_m7a5e34908b048985,
                  local21_22_m7a5e34908b048985,
                  local23_23_m7a5e34908b048985,
                  local25_24_m7a5e34908b048985,
                  local27_25_m7a5e34908b048985,
                  0.5F,
                  0.5F,
                  1.0F,
                  1.0F,
                  0.5F,
                  0.5F,
                  1.0F
               );
            } else if (local12_9_m7a5e34908b048985) {
               ShapeRenderer.renderLineBox(
                  arg2_m7a5e34908b048985,
                  local5_2_m7a5e34908b048985,
                  local17_20_m7a5e34908b048985,
                  local19_21_m7a5e34908b048985,
                  local21_22_m7a5e34908b048985,
                  local23_23_m7a5e34908b048985,
                  local25_24_m7a5e34908b048985,
                  local27_25_m7a5e34908b048985,
                  1.0F,
                  0.75F,
                  0.75F,
                  1.0F,
                  1.0F,
                  0.75F,
                  0.75F
               );
            } else if (local13_10_m7a5e34908b048985) {
               ShapeRenderer.renderLineBox(
                  arg2_m7a5e34908b048985,
                  local5_2_m7a5e34908b048985,
                  local17_20_m7a5e34908b048985,
                  local19_21_m7a5e34908b048985,
                  local21_22_m7a5e34908b048985,
                  local23_23_m7a5e34908b048985,
                  local25_24_m7a5e34908b048985,
                  local27_25_m7a5e34908b048985,
                  1.0F,
                  0.0F,
                  0.0F,
                  1.0F,
                  1.0F,
                  0.0F,
                  0.0F
               );
            } else if (local14_11_m7a5e34908b048985) {
               ShapeRenderer.renderLineBox(
                  arg2_m7a5e34908b048985,
                  local5_2_m7a5e34908b048985,
                  local17_20_m7a5e34908b048985,
                  local19_21_m7a5e34908b048985,
                  local21_22_m7a5e34908b048985,
                  local23_23_m7a5e34908b048985,
                  local25_24_m7a5e34908b048985,
                  local27_25_m7a5e34908b048985,
                  1.0F,
                  1.0F,
                  0.0F,
                  1.0F,
                  1.0F,
                  1.0F,
                  0.0F
               );
            }
         }
      }
   }

   public StructureBlockRenderer(BlockEntityRendererProvider.Context arg0_md9f15f2254925a7f) {
   }

   private void renderStructureVoids(StructureBlockEntity arg0_m18260810a5762f0e, VertexConsumer arg1_m18260810a5762f0e, PoseStack arg2_m18260810a5762f0e) {
      BlockGetter local4_1_m18260810a5762f0e = arg0_m18260810a5762f0e.getLevel();
      if (local4_1_m18260810a5762f0e != null) {
         BlockPos local5_2_m18260810a5762f0e = arg0_m18260810a5762f0e.getBlockPos();
         BlockPos local6_3_m18260810a5762f0e = StructureUtils.getStructureOrigin(arg0_m18260810a5762f0e);
         Vec3i local7_4_m18260810a5762f0e = arg0_m18260810a5762f0e.getStructureSize();
         DiscreteVoxelShape local8_5_m18260810a5762f0e = new BitSetDiscreteVoxelShape(
            local7_4_m18260810a5762f0e.getX(), local7_4_m18260810a5762f0e.getY(), local7_4_m18260810a5762f0e.getZ()
         );

         for (BlockPos local10_7_m18260810a5762f0e : BlockPos.betweenClosed(
            local6_3_m18260810a5762f0e, local6_3_m18260810a5762f0e.offset(local7_4_m18260810a5762f0e).offset(-1, -1, -1)
         )) {
            if (local4_1_m18260810a5762f0e.getBlockState(local10_7_m18260810a5762f0e).is(Blocks.STRUCTURE_VOID)) {
               local8_5_m18260810a5762f0e.fill(
                  local10_7_m18260810a5762f0e.getX() - local6_3_m18260810a5762f0e.getX(),
                  local10_7_m18260810a5762f0e.getY() - local6_3_m18260810a5762f0e.getY(),
                  local10_7_m18260810a5762f0e.getZ() - local6_3_m18260810a5762f0e.getZ()
               );
            }
         }

         local8_5_m18260810a5762f0e.forAllFaces(
            (arg4_m4d6962b9cbe2496f, arg5_m4d6962b9cbe2496f, arg6_m4d6962b9cbe2496f, arg7_m4d6962b9cbe2496f) -> {
               float local8_1_m4d6962b9cbe2496f = 0.48F;
               float local9_2_m4d6962b9cbe2496f = arg5_m4d6962b9cbe2496f + local6_3_m18260810a5762f0e.getX() - local5_2_m18260810a5762f0e.getX() + 0.5F - 0.48F;
               float local10_3_m4d6962b9cbe2496f = arg6_m4d6962b9cbe2496f + local6_3_m18260810a5762f0e.getY() - local5_2_m18260810a5762f0e.getY()
                  + 0.5F
                  - 0.48F;
               float local11_4_m4d6962b9cbe2496f = arg7_m4d6962b9cbe2496f + local6_3_m18260810a5762f0e.getZ() - local5_2_m18260810a5762f0e.getZ()
                  + 0.5F
                  - 0.48F;
               float local12_5_m4d6962b9cbe2496f = arg5_m4d6962b9cbe2496f + local6_3_m18260810a5762f0e.getX() - local5_2_m18260810a5762f0e.getX()
                  + 0.5F
                  + 0.48F;
               float local13_6_m4d6962b9cbe2496f = arg6_m4d6962b9cbe2496f + local6_3_m18260810a5762f0e.getY() - local5_2_m18260810a5762f0e.getY()
                  + 0.5F
                  + 0.48F;
               float local14_7_m4d6962b9cbe2496f = arg7_m4d6962b9cbe2496f + local6_3_m18260810a5762f0e.getZ() - local5_2_m18260810a5762f0e.getZ()
                  + 0.5F
                  + 0.48F;
               ShapeRenderer.renderFace(
                  arg2_m18260810a5762f0e,
                  arg1_m18260810a5762f0e,
                  arg4_m4d6962b9cbe2496f,
                  local9_2_m4d6962b9cbe2496f,
                  local10_3_m4d6962b9cbe2496f,
                  local11_4_m4d6962b9cbe2496f,
                  local12_5_m4d6962b9cbe2496f,
                  local13_6_m4d6962b9cbe2496f,
                  local14_7_m4d6962b9cbe2496f,
                  0.75F,
                  0.75F,
                  1.0F,
                  0.2F
               );
            }
         );
      }
   }

   public boolean shouldRenderOffScreen(StructureBlockEntity arg0_me5a19bd9c26fc469) {
      return true;
   }

   @Override
   public int getViewDistance() {
      return 96;
   }
}
