package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class ItemFrameRenderer<T extends ItemFrame> extends EntityRenderer<T, ItemFrameRenderState> {
   public static final int GLOW_FRAME_BRIGHTNESS = 5;
   public static final int BRIGHT_MAP_LIGHT_ADJUSTMENT = 30;
   private final ItemModelResolver itemModelResolver;
   private final MapRenderer mapRenderer;
   private final BlockRenderDispatcher blockRenderer;

   protected Component getNameTag(T arg0_m5dc3a7da786597db) {
      return arg0_m5dc3a7da786597db.getItem().getHoverName();
   }

   private static ModelResourceLocation getFrameModelResourceLocation(ItemFrameRenderState arg0_mb6e6d7559fdbaa75) {
      if (arg0_mb6e6d7559fdbaa75.mapId != null) {
         return arg0_mb6e6d7559fdbaa75.isGlowFrame ? BlockStateModelLoader.GLOW_MAP_FRAME_LOCATION : BlockStateModelLoader.MAP_FRAME_LOCATION;
      } else {
         return arg0_mb6e6d7559fdbaa75.isGlowFrame ? BlockStateModelLoader.GLOW_FRAME_LOCATION : BlockStateModelLoader.FRAME_LOCATION;
      }
   }

   public Vec3 getRenderOffset(ItemFrameRenderState arg0_m06b1f3d2e0e26451) {
      return new Vec3(arg0_m06b1f3d2e0e26451.direction.getStepX() * 0.3F, -0.25, arg0_m06b1f3d2e0e26451.direction.getStepZ() * 0.3F);
   }

   public ItemFrameRenderState createRenderState() {
      return new ItemFrameRenderState();
   }

   public void render(
      ItemFrameRenderState arg0_m75731a75815f43a2, PoseStack arg1_m75731a75815f43a2, MultiBufferSource arg2_m75731a75815f43a2, int arg3_m75731a75815f43a2
   ) {
      super.render(arg0_m75731a75815f43a2, arg1_m75731a75815f43a2, arg2_m75731a75815f43a2, arg3_m75731a75815f43a2);
      arg1_m75731a75815f43a2.pushPose();
      Direction local5_1_m75731a75815f43a2 = arg0_m75731a75815f43a2.direction;
      Vec3 local6_2_m75731a75815f43a2 = this.getRenderOffset(arg0_m75731a75815f43a2);
      arg1_m75731a75815f43a2.translate(-local6_2_m75731a75815f43a2.x(), -local6_2_m75731a75815f43a2.y(), -local6_2_m75731a75815f43a2.z());
      double local7_3_m75731a75815f43a2 = 0.46875;
      arg1_m75731a75815f43a2.translate(
         local5_1_m75731a75815f43a2.getStepX() * 0.46875, local5_1_m75731a75815f43a2.getStepY() * 0.46875, local5_1_m75731a75815f43a2.getStepZ() * 0.46875
      );
      float local9_4_m75731a75815f43a2;
      float local10_5_m75731a75815f43a2;
      if (local5_1_m75731a75815f43a2.getAxis().isHorizontal()) {
         local9_4_m75731a75815f43a2 = 0.0F;
         local10_5_m75731a75815f43a2 = 180.0F - local5_1_m75731a75815f43a2.toYRot();
      } else {
         local9_4_m75731a75815f43a2 = -90 * local5_1_m75731a75815f43a2.getAxisDirection().getStep();
         local10_5_m75731a75815f43a2 = 180.0F;
      }

      arg1_m75731a75815f43a2.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local9_4_m75731a75815f43a2));
      arg1_m75731a75815f43a2.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local10_5_m75731a75815f43a2));
      if (!arg0_m75731a75815f43a2.isInvisible) {
         ModelManager local11_9_m75731a75815f43a2 = this.blockRenderer.getBlockModelShaper().getModelManager();
         ModelResourceLocation local12_10_m75731a75815f43a2 = getFrameModelResourceLocation(arg0_m75731a75815f43a2);
         arg1_m75731a75815f43a2.pushPose();
         arg1_m75731a75815f43a2.translate(-0.5F, -0.5F, -0.5F);
         this.blockRenderer
            .getModelRenderer()
            .renderModel(
               arg1_m75731a75815f43a2.last(),
               arg2_m75731a75815f43a2.getBuffer(RenderType.entitySolidZOffsetForward(TextureAtlas.LOCATION_BLOCKS)),
               null,
               local11_9_m75731a75815f43a2.getModel(local12_10_m75731a75815f43a2),
               1.0F,
               1.0F,
               1.0F,
               arg3_m75731a75815f43a2,
               OverlayTexture.NO_OVERLAY
            );
         arg1_m75731a75815f43a2.popPose();
      }

      if (arg0_m75731a75815f43a2.isInvisible) {
         arg1_m75731a75815f43a2.translate(0.0F, 0.0F, 0.5F);
      } else {
         arg1_m75731a75815f43a2.translate(0.0F, 0.0F, 0.4375F);
      }

      if (arg0_m75731a75815f43a2.mapId != null) {
         int local11_14_m75731a75815f43a2 = arg0_m75731a75815f43a2.rotation % 4 * 2;
         arg1_m75731a75815f43a2.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local11_14_m75731a75815f43a2 * 360.0F / 8.0F));
         arg1_m75731a75815f43a2.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));
         float local12_15_m75731a75815f43a2 = 0.0078125F;
         arg1_m75731a75815f43a2.scale(0.0078125F, 0.0078125F, 0.0078125F);
         arg1_m75731a75815f43a2.translate(-64.0F, -64.0F, 0.0F);
         arg1_m75731a75815f43a2.translate(0.0F, 0.0F, -1.0F);
         int local13_16_m75731a75815f43a2 = this.getLightCoords(arg0_m75731a75815f43a2.isGlowFrame, 15728850, arg3_m75731a75815f43a2);
         this.mapRenderer.render(arg0_m75731a75815f43a2.mapRenderState, arg1_m75731a75815f43a2, arg2_m75731a75815f43a2, true, local13_16_m75731a75815f43a2);
      } else if (!arg0_m75731a75815f43a2.item.isEmpty()) {
         arg1_m75731a75815f43a2.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(arg0_m75731a75815f43a2.rotation * 360.0F / 8.0F));
         int local11_19_m75731a75815f43a2 = this.getLightCoords(arg0_m75731a75815f43a2.isGlowFrame, 15728880, arg3_m75731a75815f43a2);
         arg1_m75731a75815f43a2.scale(0.5F, 0.5F, 0.5F);
         arg0_m75731a75815f43a2.item.render(arg1_m75731a75815f43a2, arg2_m75731a75815f43a2, local11_19_m75731a75815f43a2, OverlayTexture.NO_OVERLAY);
      }

      arg1_m75731a75815f43a2.popPose();
   }

   protected boolean shouldShowName(T arg0_mac00e1a0235e9f88, double arg1_mac00e1a0235e9f88) {
      return Minecraft.renderNames()
         && this.entityRenderDispatcher.crosshairPickEntity == arg0_mac00e1a0235e9f88
         && arg0_mac00e1a0235e9f88.getItem().getCustomName() != null;
   }

   public void extractRenderState(T arg0_md9eef0219701e204, ItemFrameRenderState arg1_md9eef0219701e204, float arg2_md9eef0219701e204) {
      super.extractRenderState(arg0_md9eef0219701e204, arg1_md9eef0219701e204, arg2_md9eef0219701e204);
      arg1_md9eef0219701e204.direction = arg0_md9eef0219701e204.getDirection();
      ItemStack local4_1_md9eef0219701e204 = arg0_md9eef0219701e204.getItem();
      this.itemModelResolver.updateForNonLiving(arg1_md9eef0219701e204.item, local4_1_md9eef0219701e204, ItemDisplayContext.FIXED, arg0_md9eef0219701e204);
      arg1_md9eef0219701e204.rotation = arg0_md9eef0219701e204.getRotation();
      arg1_md9eef0219701e204.isGlowFrame = arg0_md9eef0219701e204.getType() == EntityType.GLOW_ITEM_FRAME;
      arg1_md9eef0219701e204.mapId = null;
      if (!local4_1_md9eef0219701e204.isEmpty()) {
         MapId local5_4_md9eef0219701e204 = arg0_md9eef0219701e204.getFramedMapId(local4_1_md9eef0219701e204);
         if (local5_4_md9eef0219701e204 != null) {
            MapItemSavedData local6_5_md9eef0219701e204 = arg0_md9eef0219701e204.level().getMapData(local5_4_md9eef0219701e204);
            if (local6_5_md9eef0219701e204 != null) {
               this.mapRenderer.extractRenderState(local5_4_md9eef0219701e204, local6_5_md9eef0219701e204, arg1_md9eef0219701e204.mapRenderState);
               arg1_md9eef0219701e204.mapId = local5_4_md9eef0219701e204;
            }
         }
      }
   }

   protected int getBlockLightLevel(T arg0_m1e3eee9ef05b4971, BlockPos arg1_m1e3eee9ef05b4971) {
      return arg0_m1e3eee9ef05b4971.getType() == EntityType.GLOW_ITEM_FRAME
         ? Math.max(5, super.getBlockLightLevel(arg0_m1e3eee9ef05b4971, arg1_m1e3eee9ef05b4971))
         : super.getBlockLightLevel(arg0_m1e3eee9ef05b4971, arg1_m1e3eee9ef05b4971);
   }

   public ItemFrameRenderer(EntityRendererProvider.Context arg0_m20c553c9894aaf03) {
      super(arg0_m20c553c9894aaf03);
      this.itemModelResolver = arg0_m20c553c9894aaf03.getItemModelResolver();
      this.mapRenderer = arg0_m20c553c9894aaf03.getMapRenderer();
      this.blockRenderer = arg0_m20c553c9894aaf03.getBlockRenderDispatcher();
   }

   private int getLightCoords(boolean arg0_med5eb9a3ca177cb4, int arg1_med5eb9a3ca177cb4, int arg2_med5eb9a3ca177cb4) {
      return arg0_med5eb9a3ca177cb4 ? arg1_med5eb9a3ca177cb4 : arg2_med5eb9a3ca177cb4;
   }
}
