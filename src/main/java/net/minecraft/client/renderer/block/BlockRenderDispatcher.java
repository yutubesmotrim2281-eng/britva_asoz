package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Supplier;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SpecialBlockModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockRenderDispatcher implements ResourceManagerReloadListener {
   private final BlockModelShaper blockModelShaper;
   private final ModelBlockRenderer modelRenderer;
   private final Supplier<SpecialBlockModelRenderer> specialBlockModelRenderer;
   private final LiquidBlockRenderer liquidBlockRenderer;
   private final RandomSource random = RandomSource.create();
   private final BlockColors blockColors;

   public ModelBlockRenderer getModelRenderer() {
      return this.modelRenderer;
   }

   public void renderSingleBlock(
      BlockState arg0_m90bc708a469d0d4e,
      PoseStack arg1_m90bc708a469d0d4e,
      MultiBufferSource arg2_m90bc708a469d0d4e,
      int arg3_m90bc708a469d0d4e,
      int arg4_m90bc708a469d0d4e
   ) {
      RenderShape local6_1_m90bc708a469d0d4e = arg0_m90bc708a469d0d4e.getRenderShape();
      if (local6_1_m90bc708a469d0d4e != RenderShape.INVISIBLE) {
         BakedModel local7_2_m90bc708a469d0d4e = this.getBlockModel(arg0_m90bc708a469d0d4e);
         int local8_3_m90bc708a469d0d4e = this.blockColors.getColor(arg0_m90bc708a469d0d4e, null, null, 0);
         float local9_4_m90bc708a469d0d4e = (local8_3_m90bc708a469d0d4e >> 16 & 0xFF) / 255.0F;
         float local10_5_m90bc708a469d0d4e = (local8_3_m90bc708a469d0d4e >> 8 & 0xFF) / 255.0F;
         float local11_6_m90bc708a469d0d4e = (local8_3_m90bc708a469d0d4e & 0xFF) / 255.0F;
         this.modelRenderer
            .renderModel(
               arg1_m90bc708a469d0d4e.last(),
               arg2_m90bc708a469d0d4e.getBuffer(ItemBlockRenderTypes.getRenderType(arg0_m90bc708a469d0d4e)),
               arg0_m90bc708a469d0d4e,
               local7_2_m90bc708a469d0d4e,
               local9_4_m90bc708a469d0d4e,
               local10_5_m90bc708a469d0d4e,
               local11_6_m90bc708a469d0d4e,
               arg3_m90bc708a469d0d4e,
               arg4_m90bc708a469d0d4e
            );
         this.specialBlockModelRenderer
            .get()
            .renderByBlock(
               arg0_m90bc708a469d0d4e.getBlock(),
               ItemDisplayContext.NONE,
               arg1_m90bc708a469d0d4e,
               arg2_m90bc708a469d0d4e,
               arg3_m90bc708a469d0d4e,
               arg4_m90bc708a469d0d4e
            );
      }
   }

   public void renderBreakingTexture(
      BlockState arg0_m0a4b093393bf6692,
      BlockPos arg1_m0a4b093393bf6692,
      BlockAndTintGetter arg2_m0a4b093393bf6692,
      PoseStack arg3_m0a4b093393bf6692,
      VertexConsumer arg4_m0a4b093393bf6692
   ) {
      if (arg0_m0a4b093393bf6692.getRenderShape() == RenderShape.MODEL) {
         BakedModel local6_1_m0a4b093393bf6692 = this.blockModelShaper.getBlockModel(arg0_m0a4b093393bf6692);
         long local7_2_m0a4b093393bf6692 = arg0_m0a4b093393bf6692.getSeed(arg1_m0a4b093393bf6692);
         this.modelRenderer
            .tesselateBlock(
               arg2_m0a4b093393bf6692,
               local6_1_m0a4b093393bf6692,
               arg0_m0a4b093393bf6692,
               arg1_m0a4b093393bf6692,
               arg3_m0a4b093393bf6692,
               arg4_m0a4b093393bf6692,
               true,
               this.random,
               local7_2_m0a4b093393bf6692,
               OverlayTexture.NO_OVERLAY
            );
      }
   }

   public void renderLiquid(
      BlockPos arg0_m717259ea3118e3c2,
      BlockAndTintGetter arg1_m717259ea3118e3c2,
      VertexConsumer arg2_m717259ea3118e3c2,
      BlockState arg3_m717259ea3118e3c2,
      FluidState arg4_m717259ea3118e3c2
   ) {
      try {
         this.liquidBlockRenderer
            .tesselate(arg1_m717259ea3118e3c2, arg0_m717259ea3118e3c2, arg2_m717259ea3118e3c2, arg3_m717259ea3118e3c2, arg4_m717259ea3118e3c2);
      } catch (Throwable local6_3_m717259ea3118e3c2) {
         CrashReport local7_4_m717259ea3118e3c2 = CrashReport.forThrowable(local6_3_m717259ea3118e3c2, "Tesselating liquid in world");
         CrashReportCategory local8_5_m717259ea3118e3c2 = local7_4_m717259ea3118e3c2.addCategory("Block being tesselated");
         CrashReportCategory.populateBlockDetails(local8_5_m717259ea3118e3c2, arg1_m717259ea3118e3c2, arg0_m717259ea3118e3c2, null);
         throw new ReportedException(local7_4_m717259ea3118e3c2);
      }
   }

   public void renderBatched(
      BlockState arg0_m76de79c84ad5fdd9,
      BlockPos arg1_m76de79c84ad5fdd9,
      BlockAndTintGetter arg2_m76de79c84ad5fdd9,
      PoseStack arg3_m76de79c84ad5fdd9,
      VertexConsumer arg4_m76de79c84ad5fdd9,
      boolean arg5_m76de79c84ad5fdd9,
      RandomSource arg6_m76de79c84ad5fdd9
   ) {
      try {
         this.modelRenderer
            .tesselateBlock(
               arg2_m76de79c84ad5fdd9,
               this.getBlockModel(arg0_m76de79c84ad5fdd9),
               arg0_m76de79c84ad5fdd9,
               arg1_m76de79c84ad5fdd9,
               arg3_m76de79c84ad5fdd9,
               arg4_m76de79c84ad5fdd9,
               arg5_m76de79c84ad5fdd9,
               arg6_m76de79c84ad5fdd9,
               arg0_m76de79c84ad5fdd9.getSeed(arg1_m76de79c84ad5fdd9),
               OverlayTexture.NO_OVERLAY
            );
      } catch (Throwable local8_3_m76de79c84ad5fdd9) {
         CrashReport local9_4_m76de79c84ad5fdd9 = CrashReport.forThrowable(local8_3_m76de79c84ad5fdd9, "Tesselating block in world");
         CrashReportCategory local10_5_m76de79c84ad5fdd9 = local9_4_m76de79c84ad5fdd9.addCategory("Block being tesselated");
         CrashReportCategory.populateBlockDetails(local10_5_m76de79c84ad5fdd9, arg2_m76de79c84ad5fdd9, arg1_m76de79c84ad5fdd9, arg0_m76de79c84ad5fdd9);
         throw new ReportedException(local9_4_m76de79c84ad5fdd9);
      }
   }

   @Override
   public void onResourceManagerReload(ResourceManager arg0_m0c50982d7ccb3a6f) {
      this.liquidBlockRenderer.setupSprites();
   }

   public BlockRenderDispatcher(
      BlockModelShaper arg0_mfc718f1bb943ab65, Supplier<SpecialBlockModelRenderer> arg1_mfc718f1bb943ab65, BlockColors arg2_mfc718f1bb943ab65
   ) {
      this.blockModelShaper = arg0_mfc718f1bb943ab65;
      this.specialBlockModelRenderer = arg1_mfc718f1bb943ab65;
      this.blockColors = arg2_mfc718f1bb943ab65;
      this.modelRenderer = new ModelBlockRenderer(this.blockColors);
      this.liquidBlockRenderer = new LiquidBlockRenderer();
   }

   public BakedModel getBlockModel(BlockState arg0_mdca597f6b884c8da) {
      return this.blockModelShaper.getBlockModel(arg0_mdca597f6b884c8da);
   }

   public BlockModelShaper getBlockModelShaper() {
      return this.blockModelShaper;
   }
}
