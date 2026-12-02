package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.BannerFlagModel;
import net.minecraft.client.model.BannerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class BannerRenderer implements BlockEntityRenderer<BannerBlockEntity> {
   private static final int MAX_PATTERNS = 16;
   private static final float SIZE = 0.6666667F;
   private final BannerModel standingModel;
   private final BannerModel wallModel;
   private final BannerFlagModel standingFlagModel;
   private final BannerFlagModel wallFlagModel;

   private static void renderPatternLayer(
      PoseStack arg0_m992c1bda931cc910,
      MultiBufferSource arg1_m992c1bda931cc910,
      int arg2_m992c1bda931cc910,
      int arg3_m992c1bda931cc910,
      ModelPart arg4_m992c1bda931cc910,
      Material arg5_m992c1bda931cc910,
      DyeColor arg6_m992c1bda931cc910
   ) {
      int local7_1_m992c1bda931cc910 = arg6_m992c1bda931cc910.getTextureDiffuseColor();
      arg4_m992c1bda931cc910.render(
         arg0_m992c1bda931cc910,
         arg5_m992c1bda931cc910.buffer(arg1_m992c1bda931cc910, RenderType::entityNoOutline),
         arg2_m992c1bda931cc910,
         arg3_m992c1bda931cc910,
         local7_1_m992c1bda931cc910
      );
   }

   public static void renderPatterns(
      PoseStack arg0_ma18a221de900719b,
      MultiBufferSource arg1_ma18a221de900719b,
      int arg2_ma18a221de900719b,
      int arg3_ma18a221de900719b,
      ModelPart arg4_ma18a221de900719b,
      Material arg5_ma18a221de900719b,
      boolean arg6_ma18a221de900719b,
      DyeColor arg7_ma18a221de900719b,
      BannerPatternLayers arg8_ma18a221de900719b,
      boolean arg9_ma18a221de900719b,
      boolean arg10_ma18a221de900719b
   ) {
      arg4_ma18a221de900719b.render(
         arg0_ma18a221de900719b,
         arg5_ma18a221de900719b.buffer(arg1_ma18a221de900719b, RenderType::entitySolid, arg10_ma18a221de900719b, arg9_ma18a221de900719b),
         arg2_ma18a221de900719b,
         arg3_ma18a221de900719b
      );
      renderPatternLayer(
         arg0_ma18a221de900719b,
         arg1_ma18a221de900719b,
         arg2_ma18a221de900719b,
         arg3_ma18a221de900719b,
         arg4_ma18a221de900719b,
         arg6_ma18a221de900719b ? Sheets.BANNER_BASE : Sheets.SHIELD_BASE,
         arg7_ma18a221de900719b
      );

      for (int local11_3_ma18a221de900719b = 0;
         local11_3_ma18a221de900719b < 16 && local11_3_ma18a221de900719b < arg8_ma18a221de900719b.layers().size();
         local11_3_ma18a221de900719b++
      ) {
         BannerPatternLayers.Layer local12_4_ma18a221de900719b = arg8_ma18a221de900719b.layers().get(local11_3_ma18a221de900719b);
         Material local13_7_ma18a221de900719b = arg6_ma18a221de900719b
            ? Sheets.getBannerMaterial(local12_4_ma18a221de900719b.pattern())
            : Sheets.getShieldMaterial(local12_4_ma18a221de900719b.pattern());
         renderPatternLayer(
            arg0_ma18a221de900719b,
            arg1_ma18a221de900719b,
            arg2_ma18a221de900719b,
            arg3_ma18a221de900719b,
            arg4_ma18a221de900719b,
            local13_7_ma18a221de900719b,
            local12_4_ma18a221de900719b.color()
         );
      }
   }

   private static void renderBanner(
      PoseStack arg0_me87e38d56f2d70ea,
      MultiBufferSource arg1_me87e38d56f2d70ea,
      int arg2_me87e38d56f2d70ea,
      int arg3_me87e38d56f2d70ea,
      float arg4_me87e38d56f2d70ea,
      BannerModel arg5_me87e38d56f2d70ea,
      BannerFlagModel arg6_me87e38d56f2d70ea,
      float arg7_me87e38d56f2d70ea,
      DyeColor arg8_me87e38d56f2d70ea,
      BannerPatternLayers arg9_me87e38d56f2d70ea
   ) {
      arg0_me87e38d56f2d70ea.pushPose();
      arg0_me87e38d56f2d70ea.translate(0.5F, 0.0F, 0.5F);
      arg0_me87e38d56f2d70ea.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg4_me87e38d56f2d70ea));
      arg0_me87e38d56f2d70ea.scale(0.6666667F, -0.6666667F, -0.6666667F);
      arg5_me87e38d56f2d70ea.renderToBuffer(
         arg0_me87e38d56f2d70ea,
         ModelBakery.BANNER_BASE.buffer(arg1_me87e38d56f2d70ea, RenderType::entitySolid),
         arg2_me87e38d56f2d70ea,
         arg3_me87e38d56f2d70ea
      );
      arg6_me87e38d56f2d70ea.setupAnim(arg7_me87e38d56f2d70ea);
      renderPatterns(
         arg0_me87e38d56f2d70ea,
         arg1_me87e38d56f2d70ea,
         arg2_me87e38d56f2d70ea,
         arg3_me87e38d56f2d70ea,
         arg6_me87e38d56f2d70ea.root(),
         ModelBakery.BANNER_BASE,
         true,
         arg8_me87e38d56f2d70ea,
         arg9_me87e38d56f2d70ea
      );
      arg0_me87e38d56f2d70ea.popPose();
   }

   public void render(
      BannerBlockEntity arg0_m9e286fe56f90a28d,
      float arg1_m9e286fe56f90a28d,
      PoseStack arg2_m9e286fe56f90a28d,
      MultiBufferSource arg3_m9e286fe56f90a28d,
      int arg4_m9e286fe56f90a28d,
      int arg5_m9e286fe56f90a28d
   ) {
      BlockState local7_1_m9e286fe56f90a28d = arg0_m9e286fe56f90a28d.getBlockState();
      BannerModel local8_3_m9e286fe56f90a28d;
      BannerFlagModel local9_4_m9e286fe56f90a28d;
      float local10_2_m9e286fe56f90a28d;
      if (local7_1_m9e286fe56f90a28d.getBlock() instanceof BannerBlock) {
         local10_2_m9e286fe56f90a28d = -RotationSegment.convertToDegrees(local7_1_m9e286fe56f90a28d.getValue(BannerBlock.ROTATION));
         local8_3_m9e286fe56f90a28d = this.standingModel;
         local9_4_m9e286fe56f90a28d = this.standingFlagModel;
      } else {
         local10_2_m9e286fe56f90a28d = -local7_1_m9e286fe56f90a28d.getValue(WallBannerBlock.FACING).toYRot();
         local8_3_m9e286fe56f90a28d = this.wallModel;
         local9_4_m9e286fe56f90a28d = this.wallFlagModel;
      }

      long local11_9_m9e286fe56f90a28d = arg0_m9e286fe56f90a28d.getLevel().getGameTime();
      BlockPos local13_10_m9e286fe56f90a28d = arg0_m9e286fe56f90a28d.getBlockPos();
      float local14_11_m9e286fe56f90a28d = (
            (float)Math.floorMod(
                  local13_10_m9e286fe56f90a28d.getX() * 7 + local13_10_m9e286fe56f90a28d.getY() * 9 + local13_10_m9e286fe56f90a28d.getZ() * 13
                     + local11_9_m9e286fe56f90a28d,
                  100L
               )
               + arg1_m9e286fe56f90a28d
         )
         / 100.0F;
      renderBanner(
         arg2_m9e286fe56f90a28d,
         arg3_m9e286fe56f90a28d,
         arg4_m9e286fe56f90a28d,
         arg5_m9e286fe56f90a28d,
         local10_2_m9e286fe56f90a28d,
         local8_3_m9e286fe56f90a28d,
         local9_4_m9e286fe56f90a28d,
         local14_11_m9e286fe56f90a28d,
         arg0_m9e286fe56f90a28d.getBaseColor(),
         arg0_m9e286fe56f90a28d.getPatterns()
      );
   }

   public static void renderPatterns(
      PoseStack arg0_mb7093d96ea633940,
      MultiBufferSource arg1_mb7093d96ea633940,
      int arg2_mb7093d96ea633940,
      int arg3_mb7093d96ea633940,
      ModelPart arg4_mb7093d96ea633940,
      Material arg5_mb7093d96ea633940,
      boolean arg6_mb7093d96ea633940,
      DyeColor arg7_mb7093d96ea633940,
      BannerPatternLayers arg8_mb7093d96ea633940
   ) {
      renderPatterns(
         arg0_mb7093d96ea633940,
         arg1_mb7093d96ea633940,
         arg2_mb7093d96ea633940,
         arg3_mb7093d96ea633940,
         arg4_mb7093d96ea633940,
         arg5_mb7093d96ea633940,
         arg6_mb7093d96ea633940,
         arg7_mb7093d96ea633940,
         arg8_mb7093d96ea633940,
         false,
         true
      );
   }

   public BannerRenderer(EntityModelSet arg0_mbb1f3568d3cc2b30) {
      this.standingModel = new BannerModel(arg0_mbb1f3568d3cc2b30.bakeLayer(ModelLayers.STANDING_BANNER));
      this.wallModel = new BannerModel(arg0_mbb1f3568d3cc2b30.bakeLayer(ModelLayers.WALL_BANNER));
      this.standingFlagModel = new BannerFlagModel(arg0_mbb1f3568d3cc2b30.bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
      this.wallFlagModel = new BannerFlagModel(arg0_mbb1f3568d3cc2b30.bakeLayer(ModelLayers.WALL_BANNER_FLAG));
   }

   public void renderInHand(
      PoseStack arg0_m7176b55369987e37,
      MultiBufferSource arg1_m7176b55369987e37,
      int arg2_m7176b55369987e37,
      int arg3_m7176b55369987e37,
      DyeColor arg4_m7176b55369987e37,
      BannerPatternLayers arg5_m7176b55369987e37
   ) {
      renderBanner(
         arg0_m7176b55369987e37,
         arg1_m7176b55369987e37,
         arg2_m7176b55369987e37,
         arg3_m7176b55369987e37,
         0.0F,
         this.standingModel,
         this.standingFlagModel,
         0.0F,
         arg4_m7176b55369987e37,
         arg5_m7176b55369987e37
      );
   }

   public BannerRenderer(BlockEntityRendererProvider.Context arg0_m2fada1b4d35c1426) {
      this(arg0_m2fada1b4d35c1426.getModelSet());
   }
}
