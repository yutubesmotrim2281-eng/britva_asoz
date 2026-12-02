package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ThrownItemRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T, ThrownItemRenderState> {
   private final ItemModelResolver itemModelResolver;
   private final float scale;
   private final boolean fullBright;

   public void render(
      ThrownItemRenderState arg0_mb1a5cffdd45ffe0b, PoseStack arg1_mb1a5cffdd45ffe0b, MultiBufferSource arg2_mb1a5cffdd45ffe0b, int arg3_mb1a5cffdd45ffe0b
   ) {
      arg1_mb1a5cffdd45ffe0b.pushPose();
      arg1_mb1a5cffdd45ffe0b.scale(this.scale, this.scale, this.scale);
      arg1_mb1a5cffdd45ffe0b.mulPose(this.entityRenderDispatcher.cameraOrientation());
      arg0_mb1a5cffdd45ffe0b.item.render(arg1_mb1a5cffdd45ffe0b, arg2_mb1a5cffdd45ffe0b, arg3_mb1a5cffdd45ffe0b, OverlayTexture.NO_OVERLAY);
      arg1_mb1a5cffdd45ffe0b.popPose();
      super.render(arg0_mb1a5cffdd45ffe0b, arg1_mb1a5cffdd45ffe0b, arg2_mb1a5cffdd45ffe0b, arg3_mb1a5cffdd45ffe0b);
   }

   public ThrownItemRenderState createRenderState() {
      return new ThrownItemRenderState();
   }

   public ThrownItemRenderer(EntityRendererProvider.Context arg0_m9d0cd79ae8f1aea5, float arg1_m9d0cd79ae8f1aea5, boolean arg2_m9d0cd79ae8f1aea5) {
      super(arg0_m9d0cd79ae8f1aea5);
      this.itemModelResolver = arg0_m9d0cd79ae8f1aea5.getItemModelResolver();
      this.scale = arg1_m9d0cd79ae8f1aea5;
      this.fullBright = arg2_m9d0cd79ae8f1aea5;
   }

   public ThrownItemRenderer(EntityRendererProvider.Context arg0_m686188717faea34c) {
      this(arg0_m686188717faea34c, 1.0F, false);
   }

   public void extractRenderState(T arg0_mbe5a03ded2ff7404, ThrownItemRenderState arg1_mbe5a03ded2ff7404, float arg2_mbe5a03ded2ff7404) {
      super.extractRenderState(arg0_mbe5a03ded2ff7404, arg1_mbe5a03ded2ff7404, arg2_mbe5a03ded2ff7404);
      this.itemModelResolver
         .updateForNonLiving(arg1_mbe5a03ded2ff7404.item, arg0_mbe5a03ded2ff7404.getItem(), ItemDisplayContext.GROUND, arg0_mbe5a03ded2ff7404);
   }

   @Override
   protected int getBlockLightLevel(T arg0_md64d4e07eac98ec6, BlockPos arg1_md64d4e07eac98ec6) {
      return this.fullBright ? 15 : super.getBlockLightLevel(arg0_md64d4e07eac98ec6, arg1_md64d4e07eac98ec6);
   }
}
