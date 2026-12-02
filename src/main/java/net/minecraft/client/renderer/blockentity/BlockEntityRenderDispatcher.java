package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockEntityRenderDispatcher implements ResourceManagerReloadListener {
   private Map<BlockEntityType<?>, BlockEntityRenderer<?>> renderers = ImmutableMap.of();
   private final Font font;
   private final Supplier<EntityModelSet> entityModelSet;
   public Level level;
   public Camera camera;
   public HitResult cameraHitResult;
   private final BlockRenderDispatcher blockRenderDispatcher;
   private final ItemModelResolver itemModelResolver;
   private final ItemRenderer itemRenderer;
   private final EntityRenderDispatcher entityRenderer;

   public BlockEntityRenderDispatcher(
      Font arg0_m27778fda2c98ded2,
      Supplier<EntityModelSet> arg1_m27778fda2c98ded2,
      BlockRenderDispatcher arg2_m27778fda2c98ded2,
      ItemModelResolver arg3_m27778fda2c98ded2,
      ItemRenderer arg4_m27778fda2c98ded2,
      EntityRenderDispatcher arg5_m27778fda2c98ded2
   ) {
      this.itemRenderer = arg4_m27778fda2c98ded2;
      this.itemModelResolver = arg3_m27778fda2c98ded2;
      this.entityRenderer = arg5_m27778fda2c98ded2;
      this.font = arg0_m27778fda2c98ded2;
      this.entityModelSet = arg1_m27778fda2c98ded2;
      this.blockRenderDispatcher = arg2_m27778fda2c98ded2;
   }

   public <E extends BlockEntity> void render(
      E arg0_m0add874bfe1a1235, float arg1_m0add874bfe1a1235, PoseStack arg2_m0add874bfe1a1235, MultiBufferSource arg3_m0add874bfe1a1235
   ) {
      BlockEntityRenderer<E> local5_1_m0add874bfe1a1235 = this.getRenderer(arg0_m0add874bfe1a1235);
      if (local5_1_m0add874bfe1a1235 != null
         && arg0_m0add874bfe1a1235.hasLevel()
         && arg0_m0add874bfe1a1235.getType().isValid(arg0_m0add874bfe1a1235.getBlockState())
         && local5_1_m0add874bfe1a1235.shouldRender(arg0_m0add874bfe1a1235, this.camera.getPosition())) {
         try {
            setupAndRender(local5_1_m0add874bfe1a1235, arg0_m0add874bfe1a1235, arg1_m0add874bfe1a1235, arg2_m0add874bfe1a1235, arg3_m0add874bfe1a1235);
         } catch (Throwable local6_5_m0add874bfe1a1235) {
            CrashReport local7_6_m0add874bfe1a1235 = CrashReport.forThrowable(local6_5_m0add874bfe1a1235, "Rendering Block Entity");
            CrashReportCategory local8_7_m0add874bfe1a1235 = local7_6_m0add874bfe1a1235.addCategory("Block Entity Details");
            arg0_m0add874bfe1a1235.fillCrashReportCategory(local8_7_m0add874bfe1a1235);
            throw new ReportedException(local7_6_m0add874bfe1a1235);
         }
      }
   }

   @Nullable
   public <E extends BlockEntity> BlockEntityRenderer<E> getRenderer(E arg0_m8d57e3c57aaa36b0) {
      return (BlockEntityRenderer<E>)this.renderers.get(arg0_m8d57e3c57aaa36b0.getType());
   }

   @Override
   public void onResourceManagerReload(ResourceManager arg0_m7474eae48156e786) {
      BlockEntityRendererProvider.Context local2_1_m7474eae48156e786 = new BlockEntityRendererProvider.Context(
         this, this.blockRenderDispatcher, this.itemModelResolver, this.itemRenderer, this.entityRenderer, this.entityModelSet.get(), this.font
      );
      this.renderers = BlockEntityRenderers.createEntityRenderers(local2_1_m7474eae48156e786);
   }

   public void prepare(Level arg0_m85346ad44a95df18, Camera arg1_m85346ad44a95df18, HitResult arg2_m85346ad44a95df18) {
      if (this.level != arg0_m85346ad44a95df18) {
         this.setLevel(arg0_m85346ad44a95df18);
      }

      this.camera = arg1_m85346ad44a95df18;
      this.cameraHitResult = arg2_m85346ad44a95df18;
   }

   public void setLevel(@Nullable Level arg0_mfeabc7c004e25c82) {
      this.level = arg0_mfeabc7c004e25c82;
      if (arg0_mfeabc7c004e25c82 == null) {
         this.camera = null;
      }
   }

   private static <T extends BlockEntity> void setupAndRender(
      BlockEntityRenderer<T> arg0_ma0f4d905b47b0c6c,
      T arg1_ma0f4d905b47b0c6c,
      float arg2_ma0f4d905b47b0c6c,
      PoseStack arg3_ma0f4d905b47b0c6c,
      MultiBufferSource arg4_ma0f4d905b47b0c6c
   ) {
      Level local5_1_ma0f4d905b47b0c6c = arg1_ma0f4d905b47b0c6c.getLevel();
      int local6_2_ma0f4d905b47b0c6c;
      if (local5_1_ma0f4d905b47b0c6c != null) {
         local6_2_ma0f4d905b47b0c6c = LevelRenderer.getLightColor(local5_1_ma0f4d905b47b0c6c, arg1_ma0f4d905b47b0c6c.getBlockPos());
      } else {
         local6_2_ma0f4d905b47b0c6c = 15728880;
      }

      arg0_ma0f4d905b47b0c6c.render(
         arg1_ma0f4d905b47b0c6c, arg2_ma0f4d905b47b0c6c, arg3_ma0f4d905b47b0c6c, arg4_ma0f4d905b47b0c6c, local6_2_ma0f4d905b47b0c6c, OverlayTexture.NO_OVERLAY
      );
   }
}
