package net.minecraft.client.renderer.block;

import britva.client.module.impl.render.NoRender;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.ShaderPackManager;

@OnlyIn(Dist.CLIENT)
public class LiquidBlockRenderer {
   private static final float MAX_FLUID_HEIGHT = 0.8888889F;
   private final TextureAtlasSprite[] lavaIcons = new TextureAtlasSprite[2];
   private final TextureAtlasSprite[] waterIcons = new TextureAtlasSprite[2];
   private TextureAtlasSprite waterOverlay;

   private float calculateAverageHeight(
      BlockAndTintGetter arg0_m9b173b94c60f4621,
      Fluid arg1_m9b173b94c60f4621,
      float arg2_m9b173b94c60f4621,
      float arg3_m9b173b94c60f4621,
      float arg4_m9b173b94c60f4621,
      BlockPos arg5_m9b173b94c60f4621
   ) {
      if (!(arg4_m9b173b94c60f4621 >= 1.0F) && !(arg3_m9b173b94c60f4621 >= 1.0F)) {
         float[] local7_1_m9b173b94c60f4621 = new float[2];
         if (arg4_m9b173b94c60f4621 > 0.0F || arg3_m9b173b94c60f4621 > 0.0F) {
            float local8_3_m9b173b94c60f4621 = this.getHeight(arg0_m9b173b94c60f4621, arg1_m9b173b94c60f4621, arg5_m9b173b94c60f4621);
            if (local8_3_m9b173b94c60f4621 >= 1.0F) {
               return 1.0F;
            }

            this.addWeightedHeight(local7_1_m9b173b94c60f4621, local8_3_m9b173b94c60f4621);
         }

         this.addWeightedHeight(local7_1_m9b173b94c60f4621, arg2_m9b173b94c60f4621);
         this.addWeightedHeight(local7_1_m9b173b94c60f4621, arg4_m9b173b94c60f4621);
         this.addWeightedHeight(local7_1_m9b173b94c60f4621, arg3_m9b173b94c60f4621);
         return local7_1_m9b173b94c60f4621[0] / local7_1_m9b173b94c60f4621[1];
      } else {
         return 1.0F;
      }
   }

   private void vertex(
      VertexConsumer arg0_mb88a24247f664a93,
      float arg1_mb88a24247f664a93,
      float arg2_mb88a24247f664a93,
      float arg3_mb88a24247f664a93,
      float arg4_mb88a24247f664a93,
      float arg5_mb88a24247f664a93,
      float arg6_mb88a24247f664a93,
      float arg7_mb88a24247f664a93,
      float arg8_mb88a24247f664a93,
      int arg9_mb88a24247f664a93
   ) {
      arg0_mb88a24247f664a93.addVertex(arg1_mb88a24247f664a93, arg2_mb88a24247f664a93, arg3_mb88a24247f664a93)
         .setColor(arg4_mb88a24247f664a93, arg5_mb88a24247f664a93, arg6_mb88a24247f664a93, 1.0F)
         .setUv(arg7_mb88a24247f664a93, arg8_mb88a24247f664a93)
         .setLight(arg9_mb88a24247f664a93)
         .setNormal(0.0F, 1.0F, 0.0F);
   }

   private float getHeight(BlockAndTintGetter arg0_m7b4b821f4e00f873, Fluid arg1_m7b4b821f4e00f873, BlockPos arg2_m7b4b821f4e00f873) {
      BlockState local4_1_m7b4b821f4e00f873 = arg0_m7b4b821f4e00f873.getBlockState(arg2_m7b4b821f4e00f873);
      return this.getHeight(
         arg0_m7b4b821f4e00f873, arg1_m7b4b821f4e00f873, arg2_m7b4b821f4e00f873, local4_1_m7b4b821f4e00f873, local4_1_m7b4b821f4e00f873.getFluidState()
      );
   }

   private static boolean britvaHiddenByBlock(BlockState arg0_m8f41083728ac3e2a) {
      return sg.ShaderPackManager.hasActivePipeline()
         && !Boolean.getBoolean("britva.shaders.showicewater")
         && arg0_m8f41083728ac3e2a.getBlock() instanceof HalfTransparentBlock;
   }

   public void tesselate(
      BlockAndTintGetter arg0_m132b326ba883490f,
      BlockPos arg1_m132b326ba883490f,
      VertexConsumer arg2_m132b326ba883490f,
      BlockState arg3_m132b326ba883490f,
      FluidState arg4_m132b326ba883490f
   ) {
      if (!arg4_m132b326ba883490f.is(FluidTags.WATER) || !NoRender.INSTANCE.get().hiddenElements.isSelected("Воду") || !NoRender.INSTANCE.get().isActiveForPrimarySession()) {
         if (!arg4_m132b326ba883490f.is(FluidTags.LAVA) || !NoRender.INSTANCE.get().hiddenElements.isSelected("Лаву") || !NoRender.INSTANCE.get().isActiveForPrimarySession()) {
            boolean local6_3_m132b326ba883490f = arg4_m132b326ba883490f.is(FluidTags.LAVA);
            TextureAtlasSprite[] local7_6_m132b326ba883490f = local6_3_m132b326ba883490f ? this.lavaIcons : this.waterIcons;
            int local8_9_m132b326ba883490f = local6_3_m132b326ba883490f
               ? 16777215
               : BiomeColors.getAverageWaterColor(arg0_m132b326ba883490f, arg1_m132b326ba883490f);
            float local9_10_m132b326ba883490f = (local8_9_m132b326ba883490f >> 16 & 0xFF) / 255.0F;
            float local10_11_m132b326ba883490f = (local8_9_m132b326ba883490f >> 8 & 0xFF) / 255.0F;
            float local11_12_m132b326ba883490f = (local8_9_m132b326ba883490f & 0xFF) / 255.0F;
            BlockState local12_13_m132b326ba883490f = arg0_m132b326ba883490f.getBlockState(arg1_m132b326ba883490f.relative(Direction.DOWN));
            FluidState local13_14_m132b326ba883490f = local12_13_m132b326ba883490f.getFluidState();
            BlockState local14_15_m132b326ba883490f = arg0_m132b326ba883490f.getBlockState(arg1_m132b326ba883490f.relative(Direction.UP));
            FluidState local15_16_m132b326ba883490f = local14_15_m132b326ba883490f.getFluidState();
            BlockState local16_17_m132b326ba883490f = arg0_m132b326ba883490f.getBlockState(arg1_m132b326ba883490f.relative(Direction.NORTH));
            FluidState local17_18_m132b326ba883490f = local16_17_m132b326ba883490f.getFluidState();
            BlockState local18_19_m132b326ba883490f = arg0_m132b326ba883490f.getBlockState(arg1_m132b326ba883490f.relative(Direction.SOUTH));
            FluidState local19_20_m132b326ba883490f = local18_19_m132b326ba883490f.getFluidState();
            BlockState local20_21_m132b326ba883490f = arg0_m132b326ba883490f.getBlockState(arg1_m132b326ba883490f.relative(Direction.WEST));
            FluidState local21_22_m132b326ba883490f = local20_21_m132b326ba883490f.getFluidState();
            BlockState local22_23_m132b326ba883490f = arg0_m132b326ba883490f.getBlockState(arg1_m132b326ba883490f.relative(Direction.EAST));
            FluidState local23_24_m132b326ba883490f = local22_23_m132b326ba883490f.getFluidState();
            boolean local24_27_m132b326ba883490f = !isNeighborSameFluid(arg4_m132b326ba883490f, local15_16_m132b326ba883490f);
            boolean local25_30_m132b326ba883490f = shouldRenderFace(
                  arg4_m132b326ba883490f, arg3_m132b326ba883490f, Direction.DOWN, local13_14_m132b326ba883490f
               )
               && !isFaceOccludedByNeighbor(Direction.DOWN, 0.8888889F, local12_13_m132b326ba883490f);
            boolean local26_31_m132b326ba883490f = shouldRenderFace(
               arg4_m132b326ba883490f, arg3_m132b326ba883490f, Direction.NORTH, local17_18_m132b326ba883490f
            );
            boolean local27_32_m132b326ba883490f = shouldRenderFace(
               arg4_m132b326ba883490f, arg3_m132b326ba883490f, Direction.SOUTH, local19_20_m132b326ba883490f
            );
            boolean local28_33_m132b326ba883490f = shouldRenderFace(
               arg4_m132b326ba883490f, arg3_m132b326ba883490f, Direction.WEST, local21_22_m132b326ba883490f
            );
            boolean local29_34_m132b326ba883490f = shouldRenderFace(
               arg4_m132b326ba883490f, arg3_m132b326ba883490f, Direction.EAST, local23_24_m132b326ba883490f
            );
            if (local24_27_m132b326ba883490f
               || local25_30_m132b326ba883490f
               || local29_34_m132b326ba883490f
               || local28_33_m132b326ba883490f
               || local26_31_m132b326ba883490f
               || local27_32_m132b326ba883490f) {
               float local30_36_m132b326ba883490f = arg0_m132b326ba883490f.getShade(Direction.DOWN, true);
               float local31_37_m132b326ba883490f = arg0_m132b326ba883490f.getShade(Direction.UP, true);
               float local32_38_m132b326ba883490f = arg0_m132b326ba883490f.getShade(Direction.NORTH, true);
               float local33_39_m132b326ba883490f = arg0_m132b326ba883490f.getShade(Direction.WEST, true);
               Fluid local34_40_m132b326ba883490f = arg4_m132b326ba883490f.getType();
               float local35_41_m132b326ba883490f = this.getHeight(
                  arg0_m132b326ba883490f, local34_40_m132b326ba883490f, arg1_m132b326ba883490f, arg3_m132b326ba883490f, arg4_m132b326ba883490f
               );
               float local36_42_m132b326ba883490f;
               float local37_43_m132b326ba883490f;
               float local38_44_m132b326ba883490f;
               float local39_45_m132b326ba883490f;
               if (local35_41_m132b326ba883490f >= 1.0F) {
                  local36_42_m132b326ba883490f = 1.0F;
                  local37_43_m132b326ba883490f = 1.0F;
                  local38_44_m132b326ba883490f = 1.0F;
                  local39_45_m132b326ba883490f = 1.0F;
               } else {
                  float local40_47_m132b326ba883490f = this.getHeight(
                     arg0_m132b326ba883490f,
                     local34_40_m132b326ba883490f,
                     arg1_m132b326ba883490f.north(),
                     local16_17_m132b326ba883490f,
                     local17_18_m132b326ba883490f
                  );
                  float local41_48_m132b326ba883490f = this.getHeight(
                     arg0_m132b326ba883490f,
                     local34_40_m132b326ba883490f,
                     arg1_m132b326ba883490f.south(),
                     local18_19_m132b326ba883490f,
                     local19_20_m132b326ba883490f
                  );
                  float local42_49_m132b326ba883490f = this.getHeight(
                     arg0_m132b326ba883490f,
                     local34_40_m132b326ba883490f,
                     arg1_m132b326ba883490f.east(),
                     local22_23_m132b326ba883490f,
                     local23_24_m132b326ba883490f
                  );
                  float local43_50_m132b326ba883490f = this.getHeight(
                     arg0_m132b326ba883490f,
                     local34_40_m132b326ba883490f,
                     arg1_m132b326ba883490f.west(),
                     local20_21_m132b326ba883490f,
                     local21_22_m132b326ba883490f
                  );
                  local36_42_m132b326ba883490f = this.calculateAverageHeight(
                     arg0_m132b326ba883490f,
                     local34_40_m132b326ba883490f,
                     local35_41_m132b326ba883490f,
                     local40_47_m132b326ba883490f,
                     local42_49_m132b326ba883490f,
                     arg1_m132b326ba883490f.relative(Direction.NORTH).relative(Direction.EAST)
                  );
                  local37_43_m132b326ba883490f = this.calculateAverageHeight(
                     arg0_m132b326ba883490f,
                     local34_40_m132b326ba883490f,
                     local35_41_m132b326ba883490f,
                     local40_47_m132b326ba883490f,
                     local43_50_m132b326ba883490f,
                     arg1_m132b326ba883490f.relative(Direction.NORTH).relative(Direction.WEST)
                  );
                  local38_44_m132b326ba883490f = this.calculateAverageHeight(
                     arg0_m132b326ba883490f,
                     local34_40_m132b326ba883490f,
                     local35_41_m132b326ba883490f,
                     local41_48_m132b326ba883490f,
                     local42_49_m132b326ba883490f,
                     arg1_m132b326ba883490f.relative(Direction.SOUTH).relative(Direction.EAST)
                  );
                  local39_45_m132b326ba883490f = this.calculateAverageHeight(
                     arg0_m132b326ba883490f,
                     local34_40_m132b326ba883490f,
                     local35_41_m132b326ba883490f,
                     local41_48_m132b326ba883490f,
                     local43_50_m132b326ba883490f,
                     arg1_m132b326ba883490f.relative(Direction.SOUTH).relative(Direction.WEST)
                  );
               }

               float local40_55_m132b326ba883490f = arg1_m132b326ba883490f.getX() & 15;
               float local41_56_m132b326ba883490f = arg1_m132b326ba883490f.getY() & 15;
               float local42_57_m132b326ba883490f = arg1_m132b326ba883490f.getZ() & 15;
               float local43_58_m132b326ba883490f = 0.001F;
               float local44_61_m132b326ba883490f = local25_30_m132b326ba883490f ? 0.001F : 0.0F;
               if (local24_27_m132b326ba883490f
                  && !britvaHiddenByBlock(local14_15_m132b326ba883490f)
                  && !isFaceOccludedByNeighbor(
                     Direction.UP,
                     Math.min(
                        Math.min(local37_43_m132b326ba883490f, local39_45_m132b326ba883490f),
                        Math.min(local38_44_m132b326ba883490f, local36_42_m132b326ba883490f)
                     ),
                     local14_15_m132b326ba883490f
                  )) {
                  local37_43_m132b326ba883490f -= 0.001F;
                  local39_45_m132b326ba883490f -= 0.001F;
                  local38_44_m132b326ba883490f -= 0.001F;
                  local36_42_m132b326ba883490f -= 0.001F;
                  Vec3 local45_62_m132b326ba883490f = arg4_m132b326ba883490f.getFlow(arg0_m132b326ba883490f, arg1_m132b326ba883490f);
                  float local46_64_m132b326ba883490f;
                  float local47_66_m132b326ba883490f;
                  float local48_68_m132b326ba883490f;
                  float local49_70_m132b326ba883490f;
                  float local50_65_m132b326ba883490f;
                  float local51_67_m132b326ba883490f;
                  float local52_69_m132b326ba883490f;
                  float local53_71_m132b326ba883490f;
                  if (local45_62_m132b326ba883490f.x == 0.0 && local45_62_m132b326ba883490f.z == 0.0) {
                     TextureAtlasSprite local54_63_m132b326ba883490f = local7_6_m132b326ba883490f[0];
                     local46_64_m132b326ba883490f = local54_63_m132b326ba883490f.getU(0.0F);
                     local50_65_m132b326ba883490f = local54_63_m132b326ba883490f.getV(0.0F);
                     local47_66_m132b326ba883490f = local46_64_m132b326ba883490f;
                     local51_67_m132b326ba883490f = local54_63_m132b326ba883490f.getV(1.0F);
                     local48_68_m132b326ba883490f = local54_63_m132b326ba883490f.getU(1.0F);
                     local52_69_m132b326ba883490f = local51_67_m132b326ba883490f;
                     local49_70_m132b326ba883490f = local48_68_m132b326ba883490f;
                     local53_71_m132b326ba883490f = local50_65_m132b326ba883490f;
                  } else {
                     TextureAtlasSprite local54_73_m132b326ba883490f = local7_6_m132b326ba883490f[1];
                     float local55_74_m132b326ba883490f = (float)Mth.atan2(local45_62_m132b326ba883490f.z, local45_62_m132b326ba883490f.x)
                        - (float) (Math.PI / 2);
                     float local56_75_m132b326ba883490f = Mth.sin(local55_74_m132b326ba883490f) * 0.25F;
                     float local57_76_m132b326ba883490f = Mth.cos(local55_74_m132b326ba883490f) * 0.25F;
                     float local58_77_m132b326ba883490f = 0.5F;
                     local46_64_m132b326ba883490f = local54_73_m132b326ba883490f.getU(0.5F + (-local57_76_m132b326ba883490f - local56_75_m132b326ba883490f));
                     local50_65_m132b326ba883490f = local54_73_m132b326ba883490f.getV(0.5F + -local57_76_m132b326ba883490f + local56_75_m132b326ba883490f);
                     local47_66_m132b326ba883490f = local54_73_m132b326ba883490f.getU(0.5F + -local57_76_m132b326ba883490f + local56_75_m132b326ba883490f);
                     local51_67_m132b326ba883490f = local54_73_m132b326ba883490f.getV(0.5F + local57_76_m132b326ba883490f + local56_75_m132b326ba883490f);
                     local48_68_m132b326ba883490f = local54_73_m132b326ba883490f.getU(0.5F + local57_76_m132b326ba883490f + local56_75_m132b326ba883490f);
                     local52_69_m132b326ba883490f = local54_73_m132b326ba883490f.getV(0.5F + (local57_76_m132b326ba883490f - local56_75_m132b326ba883490f));
                     local49_70_m132b326ba883490f = local54_73_m132b326ba883490f.getU(0.5F + (local57_76_m132b326ba883490f - local56_75_m132b326ba883490f));
                     local53_71_m132b326ba883490f = local54_73_m132b326ba883490f.getV(0.5F + (-local57_76_m132b326ba883490f - local56_75_m132b326ba883490f));
                  }

                  float local54_86_m132b326ba883490f = (
                        local46_64_m132b326ba883490f + local47_66_m132b326ba883490f + local48_68_m132b326ba883490f + local49_70_m132b326ba883490f
                     )
                     / 4.0F;
                  float local55_87_m132b326ba883490f = (
                        local50_65_m132b326ba883490f + local51_67_m132b326ba883490f + local52_69_m132b326ba883490f + local53_71_m132b326ba883490f
                     )
                     / 4.0F;
                  float local56_88_m132b326ba883490f = local7_6_m132b326ba883490f[0].uvShrinkRatio();
                  local46_64_m132b326ba883490f = Mth.lerp(local56_88_m132b326ba883490f, local46_64_m132b326ba883490f, local54_86_m132b326ba883490f);
                  local47_66_m132b326ba883490f = Mth.lerp(local56_88_m132b326ba883490f, local47_66_m132b326ba883490f, local54_86_m132b326ba883490f);
                  local48_68_m132b326ba883490f = Mth.lerp(local56_88_m132b326ba883490f, local48_68_m132b326ba883490f, local54_86_m132b326ba883490f);
                  local49_70_m132b326ba883490f = Mth.lerp(local56_88_m132b326ba883490f, local49_70_m132b326ba883490f, local54_86_m132b326ba883490f);
                  local50_65_m132b326ba883490f = Mth.lerp(local56_88_m132b326ba883490f, local50_65_m132b326ba883490f, local55_87_m132b326ba883490f);
                  local51_67_m132b326ba883490f = Mth.lerp(local56_88_m132b326ba883490f, local51_67_m132b326ba883490f, local55_87_m132b326ba883490f);
                  local52_69_m132b326ba883490f = Mth.lerp(local56_88_m132b326ba883490f, local52_69_m132b326ba883490f, local55_87_m132b326ba883490f);
                  local53_71_m132b326ba883490f = Mth.lerp(local56_88_m132b326ba883490f, local53_71_m132b326ba883490f, local55_87_m132b326ba883490f);
                  int local57_89_m132b326ba883490f = this.getLightColor(arg0_m132b326ba883490f, arg1_m132b326ba883490f);
                  float local58_90_m132b326ba883490f = local31_37_m132b326ba883490f * local9_10_m132b326ba883490f;
                  float local59_91_m132b326ba883490f = local31_37_m132b326ba883490f * local10_11_m132b326ba883490f;
                  float local60_92_m132b326ba883490f = local31_37_m132b326ba883490f * local11_12_m132b326ba883490f;
                  this.vertex(
                     arg2_m132b326ba883490f,
                     local40_55_m132b326ba883490f + 0.0F,
                     local41_56_m132b326ba883490f + local37_43_m132b326ba883490f,
                     local42_57_m132b326ba883490f + 0.0F,
                     local58_90_m132b326ba883490f,
                     local59_91_m132b326ba883490f,
                     local60_92_m132b326ba883490f,
                     local46_64_m132b326ba883490f,
                     local50_65_m132b326ba883490f,
                     local57_89_m132b326ba883490f
                  );
                  this.vertex(
                     arg2_m132b326ba883490f,
                     local40_55_m132b326ba883490f + 0.0F,
                     local41_56_m132b326ba883490f + local39_45_m132b326ba883490f,
                     local42_57_m132b326ba883490f + 1.0F,
                     local58_90_m132b326ba883490f,
                     local59_91_m132b326ba883490f,
                     local60_92_m132b326ba883490f,
                     local47_66_m132b326ba883490f,
                     local51_67_m132b326ba883490f,
                     local57_89_m132b326ba883490f
                  );
                  this.vertex(
                     arg2_m132b326ba883490f,
                     local40_55_m132b326ba883490f + 1.0F,
                     local41_56_m132b326ba883490f + local38_44_m132b326ba883490f,
                     local42_57_m132b326ba883490f + 1.0F,
                     local58_90_m132b326ba883490f,
                     local59_91_m132b326ba883490f,
                     local60_92_m132b326ba883490f,
                     local48_68_m132b326ba883490f,
                     local52_69_m132b326ba883490f,
                     local57_89_m132b326ba883490f
                  );
                  this.vertex(
                     arg2_m132b326ba883490f,
                     local40_55_m132b326ba883490f + 1.0F,
                     local41_56_m132b326ba883490f + local36_42_m132b326ba883490f,
                     local42_57_m132b326ba883490f + 0.0F,
                     local58_90_m132b326ba883490f,
                     local59_91_m132b326ba883490f,
                     local60_92_m132b326ba883490f,
                     local49_70_m132b326ba883490f,
                     local53_71_m132b326ba883490f,
                     local57_89_m132b326ba883490f
                  );
                  if (arg4_m132b326ba883490f.shouldRenderBackwardUpFace(arg0_m132b326ba883490f, arg1_m132b326ba883490f.above())) {
                     this.vertex(
                        arg2_m132b326ba883490f,
                        local40_55_m132b326ba883490f + 0.0F,
                        local41_56_m132b326ba883490f + local37_43_m132b326ba883490f,
                        local42_57_m132b326ba883490f + 0.0F,
                        local58_90_m132b326ba883490f,
                        local59_91_m132b326ba883490f,
                        local60_92_m132b326ba883490f,
                        local46_64_m132b326ba883490f,
                        local50_65_m132b326ba883490f,
                        local57_89_m132b326ba883490f
                     );
                     this.vertex(
                        arg2_m132b326ba883490f,
                        local40_55_m132b326ba883490f + 1.0F,
                        local41_56_m132b326ba883490f + local36_42_m132b326ba883490f,
                        local42_57_m132b326ba883490f + 0.0F,
                        local58_90_m132b326ba883490f,
                        local59_91_m132b326ba883490f,
                        local60_92_m132b326ba883490f,
                        local49_70_m132b326ba883490f,
                        local53_71_m132b326ba883490f,
                        local57_89_m132b326ba883490f
                     );
                     this.vertex(
                        arg2_m132b326ba883490f,
                        local40_55_m132b326ba883490f + 1.0F,
                        local41_56_m132b326ba883490f + local38_44_m132b326ba883490f,
                        local42_57_m132b326ba883490f + 1.0F,
                        local58_90_m132b326ba883490f,
                        local59_91_m132b326ba883490f,
                        local60_92_m132b326ba883490f,
                        local48_68_m132b326ba883490f,
                        local52_69_m132b326ba883490f,
                        local57_89_m132b326ba883490f
                     );
                     this.vertex(
                        arg2_m132b326ba883490f,
                        local40_55_m132b326ba883490f + 0.0F,
                        local41_56_m132b326ba883490f + local39_45_m132b326ba883490f,
                        local42_57_m132b326ba883490f + 1.0F,
                        local58_90_m132b326ba883490f,
                        local59_91_m132b326ba883490f,
                        local60_92_m132b326ba883490f,
                        local47_66_m132b326ba883490f,
                        local51_67_m132b326ba883490f,
                        local57_89_m132b326ba883490f
                     );
                  }
               }

               if (local25_30_m132b326ba883490f) {
                  float local45_94_m132b326ba883490f = local7_6_m132b326ba883490f[0].getU0();
                  float local46_95_m132b326ba883490f = local7_6_m132b326ba883490f[0].getU1();
                  float local47_96_m132b326ba883490f = local7_6_m132b326ba883490f[0].getV0();
                  float local48_97_m132b326ba883490f = local7_6_m132b326ba883490f[0].getV1();
                  int local49_98_m132b326ba883490f = this.getLightColor(arg0_m132b326ba883490f, arg1_m132b326ba883490f.below());
                  float local50_99_m132b326ba883490f = local30_36_m132b326ba883490f * local9_10_m132b326ba883490f;
                  float local51_100_m132b326ba883490f = local30_36_m132b326ba883490f * local10_11_m132b326ba883490f;
                  float local52_101_m132b326ba883490f = local30_36_m132b326ba883490f * local11_12_m132b326ba883490f;
                  this.vertex(
                     arg2_m132b326ba883490f,
                     local40_55_m132b326ba883490f,
                     local41_56_m132b326ba883490f + local44_61_m132b326ba883490f,
                     local42_57_m132b326ba883490f + 1.0F,
                     local50_99_m132b326ba883490f,
                     local51_100_m132b326ba883490f,
                     local52_101_m132b326ba883490f,
                     local45_94_m132b326ba883490f,
                     local48_97_m132b326ba883490f,
                     local49_98_m132b326ba883490f
                  );
                  this.vertex(
                     arg2_m132b326ba883490f,
                     local40_55_m132b326ba883490f,
                     local41_56_m132b326ba883490f + local44_61_m132b326ba883490f,
                     local42_57_m132b326ba883490f,
                     local50_99_m132b326ba883490f,
                     local51_100_m132b326ba883490f,
                     local52_101_m132b326ba883490f,
                     local45_94_m132b326ba883490f,
                     local47_96_m132b326ba883490f,
                     local49_98_m132b326ba883490f
                  );
                  this.vertex(
                     arg2_m132b326ba883490f,
                     local40_55_m132b326ba883490f + 1.0F,
                     local41_56_m132b326ba883490f + local44_61_m132b326ba883490f,
                     local42_57_m132b326ba883490f,
                     local50_99_m132b326ba883490f,
                     local51_100_m132b326ba883490f,
                     local52_101_m132b326ba883490f,
                     local46_95_m132b326ba883490f,
                     local47_96_m132b326ba883490f,
                     local49_98_m132b326ba883490f
                  );
                  this.vertex(
                     arg2_m132b326ba883490f,
                     local40_55_m132b326ba883490f + 1.0F,
                     local41_56_m132b326ba883490f + local44_61_m132b326ba883490f,
                     local42_57_m132b326ba883490f + 1.0F,
                     local50_99_m132b326ba883490f,
                     local51_100_m132b326ba883490f,
                     local52_101_m132b326ba883490f,
                     local46_95_m132b326ba883490f,
                     local48_97_m132b326ba883490f,
                     local49_98_m132b326ba883490f
                  );
               }

               int local45_103_m132b326ba883490f = this.getLightColor(arg0_m132b326ba883490f, arg1_m132b326ba883490f);

               for (Direction local47_105_m132b326ba883490f : Direction.Plane.HORIZONTAL) {
                  float local48_107_m132b326ba883490f;
                  float local49_108_m132b326ba883490f;
                  float local50_109_m132b326ba883490f;
                  float local51_111_m132b326ba883490f;
                  float local52_110_m132b326ba883490f;
                  float local53_112_m132b326ba883490f;
                  boolean local54_113_m132b326ba883490f;
                  switch (local47_105_m132b326ba883490f) {
                     case NORTH:
                        local48_107_m132b326ba883490f = local37_43_m132b326ba883490f;
                        local49_108_m132b326ba883490f = local36_42_m132b326ba883490f;
                        local50_109_m132b326ba883490f = local40_55_m132b326ba883490f;
                        local52_110_m132b326ba883490f = local40_55_m132b326ba883490f + 1.0F;
                        local51_111_m132b326ba883490f = local42_57_m132b326ba883490f + 0.001F;
                        local53_112_m132b326ba883490f = local42_57_m132b326ba883490f + 0.001F;
                        local54_113_m132b326ba883490f = local26_31_m132b326ba883490f;
                        break;
                     case SOUTH:
                        local48_107_m132b326ba883490f = local38_44_m132b326ba883490f;
                        local49_108_m132b326ba883490f = local39_45_m132b326ba883490f;
                        local50_109_m132b326ba883490f = local40_55_m132b326ba883490f + 1.0F;
                        local52_110_m132b326ba883490f = local40_55_m132b326ba883490f;
                        local51_111_m132b326ba883490f = local42_57_m132b326ba883490f + 1.0F - 0.001F;
                        local53_112_m132b326ba883490f = local42_57_m132b326ba883490f + 1.0F - 0.001F;
                        local54_113_m132b326ba883490f = local27_32_m132b326ba883490f;
                        break;
                     case WEST:
                        local48_107_m132b326ba883490f = local39_45_m132b326ba883490f;
                        local49_108_m132b326ba883490f = local37_43_m132b326ba883490f;
                        local50_109_m132b326ba883490f = local40_55_m132b326ba883490f + 0.001F;
                        local52_110_m132b326ba883490f = local40_55_m132b326ba883490f + 0.001F;
                        local51_111_m132b326ba883490f = local42_57_m132b326ba883490f + 1.0F;
                        local53_112_m132b326ba883490f = local42_57_m132b326ba883490f;
                        local54_113_m132b326ba883490f = local28_33_m132b326ba883490f;
                        break;
                     default:
                        local48_107_m132b326ba883490f = local36_42_m132b326ba883490f;
                        local49_108_m132b326ba883490f = local38_44_m132b326ba883490f;
                        local50_109_m132b326ba883490f = local40_55_m132b326ba883490f + 1.0F - 0.001F;
                        local52_110_m132b326ba883490f = local40_55_m132b326ba883490f + 1.0F - 0.001F;
                        local51_111_m132b326ba883490f = local42_57_m132b326ba883490f;
                        local53_112_m132b326ba883490f = local42_57_m132b326ba883490f + 1.0F;
                        local54_113_m132b326ba883490f = local29_34_m132b326ba883490f;
                  }

                  if (local54_113_m132b326ba883490f
                     && !isFaceOccludedByNeighbor(
                        local47_105_m132b326ba883490f,
                        Math.max(local48_107_m132b326ba883490f, local49_108_m132b326ba883490f),
                        arg0_m132b326ba883490f.getBlockState(arg1_m132b326ba883490f.relative(local47_105_m132b326ba883490f))
                     )) {
                     BlockPos local55_138_m132b326ba883490f = arg1_m132b326ba883490f.relative(local47_105_m132b326ba883490f);
                     TextureAtlasSprite local56_139_m132b326ba883490f = local7_6_m132b326ba883490f[1];
                     if (!local6_3_m132b326ba883490f) {
                        Block local57_140_m132b326ba883490f = arg0_m132b326ba883490f.getBlockState(local55_138_m132b326ba883490f).getBlock();
                        if (local57_140_m132b326ba883490f instanceof HalfTransparentBlock || local57_140_m132b326ba883490f instanceof LeavesBlock) {
                           local56_139_m132b326ba883490f = this.waterOverlay;
                        }
                     }

                     float local57_143_m132b326ba883490f = local56_139_m132b326ba883490f.getU(0.0F);
                     float local58_144_m132b326ba883490f = local56_139_m132b326ba883490f.getU(0.5F);
                     float local59_145_m132b326ba883490f = local56_139_m132b326ba883490f.getV((1.0F - local48_107_m132b326ba883490f) * 0.5F);
                     float local60_146_m132b326ba883490f = local56_139_m132b326ba883490f.getV((1.0F - local49_108_m132b326ba883490f) * 0.5F);
                     float local61_147_m132b326ba883490f = local56_139_m132b326ba883490f.getV(0.5F);
                     float local62_150_m132b326ba883490f = local47_105_m132b326ba883490f.getAxis() == Direction.Axis.Z
                        ? local32_38_m132b326ba883490f
                        : local33_39_m132b326ba883490f;
                     float local63_151_m132b326ba883490f = local31_37_m132b326ba883490f * local62_150_m132b326ba883490f * local9_10_m132b326ba883490f;
                     float local64_152_m132b326ba883490f = local31_37_m132b326ba883490f * local62_150_m132b326ba883490f * local10_11_m132b326ba883490f;
                     float local65_153_m132b326ba883490f = local31_37_m132b326ba883490f * local62_150_m132b326ba883490f * local11_12_m132b326ba883490f;
                     this.vertex(
                        arg2_m132b326ba883490f,
                        local50_109_m132b326ba883490f,
                        local41_56_m132b326ba883490f + local48_107_m132b326ba883490f,
                        local51_111_m132b326ba883490f,
                        local63_151_m132b326ba883490f,
                        local64_152_m132b326ba883490f,
                        local65_153_m132b326ba883490f,
                        local57_143_m132b326ba883490f,
                        local59_145_m132b326ba883490f,
                        local45_103_m132b326ba883490f
                     );
                     this.vertex(
                        arg2_m132b326ba883490f,
                        local52_110_m132b326ba883490f,
                        local41_56_m132b326ba883490f + local49_108_m132b326ba883490f,
                        local53_112_m132b326ba883490f,
                        local63_151_m132b326ba883490f,
                        local64_152_m132b326ba883490f,
                        local65_153_m132b326ba883490f,
                        local58_144_m132b326ba883490f,
                        local60_146_m132b326ba883490f,
                        local45_103_m132b326ba883490f
                     );
                     this.vertex(
                        arg2_m132b326ba883490f,
                        local52_110_m132b326ba883490f,
                        local41_56_m132b326ba883490f + local44_61_m132b326ba883490f,
                        local53_112_m132b326ba883490f,
                        local63_151_m132b326ba883490f,
                        local64_152_m132b326ba883490f,
                        local65_153_m132b326ba883490f,
                        local58_144_m132b326ba883490f,
                        local61_147_m132b326ba883490f,
                        local45_103_m132b326ba883490f
                     );
                     this.vertex(
                        arg2_m132b326ba883490f,
                        local50_109_m132b326ba883490f,
                        local41_56_m132b326ba883490f + local44_61_m132b326ba883490f,
                        local51_111_m132b326ba883490f,
                        local63_151_m132b326ba883490f,
                        local64_152_m132b326ba883490f,
                        local65_153_m132b326ba883490f,
                        local57_143_m132b326ba883490f,
                        local61_147_m132b326ba883490f,
                        local45_103_m132b326ba883490f
                     );
                     if (local56_139_m132b326ba883490f != this.waterOverlay) {
                        this.vertex(
                           arg2_m132b326ba883490f,
                           local50_109_m132b326ba883490f,
                           local41_56_m132b326ba883490f + local44_61_m132b326ba883490f,
                           local51_111_m132b326ba883490f,
                           local63_151_m132b326ba883490f,
                           local64_152_m132b326ba883490f,
                           local65_153_m132b326ba883490f,
                           local57_143_m132b326ba883490f,
                           local61_147_m132b326ba883490f,
                           local45_103_m132b326ba883490f
                        );
                        this.vertex(
                           arg2_m132b326ba883490f,
                           local52_110_m132b326ba883490f,
                           local41_56_m132b326ba883490f + local44_61_m132b326ba883490f,
                           local53_112_m132b326ba883490f,
                           local63_151_m132b326ba883490f,
                           local64_152_m132b326ba883490f,
                           local65_153_m132b326ba883490f,
                           local58_144_m132b326ba883490f,
                           local61_147_m132b326ba883490f,
                           local45_103_m132b326ba883490f
                        );
                        this.vertex(
                           arg2_m132b326ba883490f,
                           local52_110_m132b326ba883490f,
                           local41_56_m132b326ba883490f + local49_108_m132b326ba883490f,
                           local53_112_m132b326ba883490f,
                           local63_151_m132b326ba883490f,
                           local64_152_m132b326ba883490f,
                           local65_153_m132b326ba883490f,
                           local58_144_m132b326ba883490f,
                           local60_146_m132b326ba883490f,
                           local45_103_m132b326ba883490f
                        );
                        this.vertex(
                           arg2_m132b326ba883490f,
                           local50_109_m132b326ba883490f,
                           local41_56_m132b326ba883490f + local48_107_m132b326ba883490f,
                           local51_111_m132b326ba883490f,
                           local63_151_m132b326ba883490f,
                           local64_152_m132b326ba883490f,
                           local65_153_m132b326ba883490f,
                           local57_143_m132b326ba883490f,
                           local59_145_m132b326ba883490f,
                           local45_103_m132b326ba883490f
                        );
                     }
                  }
               }
            }
         }
      }
   }

   protected void setupSprites() {
      this.lavaIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.LAVA.defaultBlockState()).getParticleIcon();
      this.lavaIcons[1] = ModelBakery.LAVA_FLOW.sprite();
      this.waterIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.WATER.defaultBlockState()).getParticleIcon();
      this.waterIcons[1] = ModelBakery.WATER_FLOW.sprite();
      this.waterOverlay = ModelBakery.WATER_OVERLAY.sprite();
   }

   private static boolean isFaceOccludedByNeighbor(Direction arg0_m53cda01fc64a6e7e, float arg1_m53cda01fc64a6e7e, BlockState arg2_m53cda01fc64a6e7e) {
      return isFaceOccludedByState(arg0_m53cda01fc64a6e7e, arg1_m53cda01fc64a6e7e, arg2_m53cda01fc64a6e7e);
   }

   private static boolean isFaceOccludedByState(Direction arg0_m3f25abc71c7a1d29, float arg1_m3f25abc71c7a1d29, BlockState arg2_m3f25abc71c7a1d29) {
      VoxelShape local3_1_m3f25abc71c7a1d29 = arg2_m3f25abc71c7a1d29.getFaceOcclusionShape(arg0_m3f25abc71c7a1d29.getOpposite());
      if (local3_1_m3f25abc71c7a1d29 == Shapes.empty()) {
         return false;
      } else if (local3_1_m3f25abc71c7a1d29 == Shapes.block()) {
         boolean local4_5_m3f25abc71c7a1d29 = arg1_m3f25abc71c7a1d29 == 1.0F;
         return arg0_m3f25abc71c7a1d29 != Direction.UP || local4_5_m3f25abc71c7a1d29;
      } else {
         VoxelShape local4_10_m3f25abc71c7a1d29 = Shapes.box(0.0, 0.0, 0.0, 1.0, arg1_m3f25abc71c7a1d29, 1.0);
         return Shapes.blockOccudes(local4_10_m3f25abc71c7a1d29, local3_1_m3f25abc71c7a1d29, arg0_m3f25abc71c7a1d29);
      }
   }

   private static boolean isNeighborSameFluid(FluidState arg0_m3ae9c9f9a7f86a60, FluidState arg1_m3ae9c9f9a7f86a60) {
      return arg1_m3ae9c9f9a7f86a60.getType().isSame(arg0_m3ae9c9f9a7f86a60.getType());
   }

   private int getLightColor(BlockAndTintGetter arg0_mda1c2e10e56b884a, BlockPos arg1_mda1c2e10e56b884a) {
      int local3_1_mda1c2e10e56b884a = LevelRenderer.getLightColor(arg0_mda1c2e10e56b884a, arg1_mda1c2e10e56b884a);
      int local4_2_mda1c2e10e56b884a = LevelRenderer.getLightColor(arg0_mda1c2e10e56b884a, arg1_mda1c2e10e56b884a.above());
      int local5_3_mda1c2e10e56b884a = local3_1_mda1c2e10e56b884a & 0xFF;
      int local6_4_mda1c2e10e56b884a = local4_2_mda1c2e10e56b884a & 0xFF;
      int local7_5_mda1c2e10e56b884a = local3_1_mda1c2e10e56b884a >> 16 & 0xFF;
      int local8_6_mda1c2e10e56b884a = local4_2_mda1c2e10e56b884a >> 16 & 0xFF;
      return (local5_3_mda1c2e10e56b884a > local6_4_mda1c2e10e56b884a ? local5_3_mda1c2e10e56b884a : local6_4_mda1c2e10e56b884a)
         | (local7_5_mda1c2e10e56b884a > local8_6_mda1c2e10e56b884a ? local7_5_mda1c2e10e56b884a : local8_6_mda1c2e10e56b884a) << 16;
   }

   public static boolean shouldRenderFace(
      FluidState arg0_mb3ca881bab4309bf, BlockState arg1_mb3ca881bab4309bf, Direction arg2_mb3ca881bab4309bf, FluidState arg3_mb3ca881bab4309bf
   ) {
      return !isFaceOccludedBySelf(arg1_mb3ca881bab4309bf, arg2_mb3ca881bab4309bf) && !isNeighborSameFluid(arg0_mb3ca881bab4309bf, arg3_mb3ca881bab4309bf);
   }

   private float getHeight(
      BlockAndTintGetter arg0_mf40514073847cdfa,
      Fluid arg1_mf40514073847cdfa,
      BlockPos arg2_mf40514073847cdfa,
      BlockState arg3_mf40514073847cdfa,
      FluidState arg4_mf40514073847cdfa
   ) {
      if (arg1_mf40514073847cdfa.isSame(arg4_mf40514073847cdfa.getType())) {
         BlockState local6_1_mf40514073847cdfa = arg0_mf40514073847cdfa.getBlockState(arg2_mf40514073847cdfa.above());
         return arg1_mf40514073847cdfa.isSame(local6_1_mf40514073847cdfa.getFluidState().getType()) ? 1.0F : arg4_mf40514073847cdfa.getOwnHeight();
      } else {
         return !arg3_mf40514073847cdfa.isSolid() ? 0.0F : -1.0F;
      }
   }

   private void addWeightedHeight(float[] arg0_m8955d2a7dd249755, float arg1_m8955d2a7dd249755) {
      if (arg1_m8955d2a7dd249755 >= 0.8F) {
         arg0_m8955d2a7dd249755[0] += arg1_m8955d2a7dd249755 * 10.0F;
         arg0_m8955d2a7dd249755[1] += 10.0F;
      } else if (arg1_m8955d2a7dd249755 >= 0.0F) {
         arg0_m8955d2a7dd249755[0] += arg1_m8955d2a7dd249755;
         arg0_m8955d2a7dd249755[1]++;
      }
   }

   private static boolean isFaceOccludedBySelf(BlockState arg0_m42476fd7d022d4a0, Direction arg1_m42476fd7d022d4a0) {
      return isFaceOccludedByState(arg1_m42476fd7d022d4a0.getOpposite(), 1.0F, arg0_m42476fd7d022d4a0);
   }
}
