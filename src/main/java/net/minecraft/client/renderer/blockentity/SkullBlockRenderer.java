package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PiglinHeadModel;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.dragon.DragonHeadModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SkullBlockRenderer implements BlockEntityRenderer<SkullBlockEntity> {
   private final Function<SkullBlock.Type, SkullModelBase> modelByType;
   private static final Map<SkullBlock.Type, ResourceLocation> SKIN_BY_TYPE = Util.make(Maps.newHashMap(), arg0_m43ccb384a2ef1e30 -> {
      arg0_m43ccb384a2ef1e30.put(SkullBlock.Types.SKELETON, ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png"));
      arg0_m43ccb384a2ef1e30.put(SkullBlock.Types.WITHER_SKELETON, ResourceLocation.withDefaultNamespace("textures/entity/skeleton/wither_skeleton.png"));
      arg0_m43ccb384a2ef1e30.put(SkullBlock.Types.ZOMBIE, ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png"));
      arg0_m43ccb384a2ef1e30.put(SkullBlock.Types.CREEPER, ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png"));
      arg0_m43ccb384a2ef1e30.put(SkullBlock.Types.DRAGON, ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png"));
      arg0_m43ccb384a2ef1e30.put(SkullBlock.Types.PIGLIN, ResourceLocation.withDefaultNamespace("textures/entity/piglin/piglin.png"));
      arg0_m43ccb384a2ef1e30.put(SkullBlock.Types.PLAYER, DefaultPlayerSkin.getDefaultTexture());
   });

   @Nullable
   public static SkullModelBase createModel(EntityModelSet arg0_me77f4e97eef5183b, SkullBlock.Type arg1_me77f4e97eef5183b) {
      if (arg1_me77f4e97eef5183b instanceof SkullBlock.Types local2_1_me77f4e97eef5183b) {
         return switch (local2_1_me77f4e97eef5183b) {
            case SKELETON -> new SkullModel(arg0_me77f4e97eef5183b.bakeLayer(ModelLayers.SKELETON_SKULL));
            case WITHER_SKELETON -> new SkullModel(arg0_me77f4e97eef5183b.bakeLayer(ModelLayers.WITHER_SKELETON_SKULL));
            case PLAYER -> new SkullModel(arg0_me77f4e97eef5183b.bakeLayer(ModelLayers.PLAYER_HEAD));
            case ZOMBIE -> new SkullModel(arg0_me77f4e97eef5183b.bakeLayer(ModelLayers.ZOMBIE_HEAD));
            case CREEPER -> new SkullModel(arg0_me77f4e97eef5183b.bakeLayer(ModelLayers.CREEPER_HEAD));
            case DRAGON -> new DragonHeadModel(arg0_me77f4e97eef5183b.bakeLayer(ModelLayers.DRAGON_SKULL));
            case PIGLIN -> new PiglinHeadModel(arg0_me77f4e97eef5183b.bakeLayer(ModelLayers.PIGLIN_HEAD));
         };
      } else {
         return null;
      }
   }

   public static void renderSkull(
      @Nullable Direction arg0_m0f1b0a78789032bc,
      float arg1_m0f1b0a78789032bc,
      float arg2_m0f1b0a78789032bc,
      PoseStack arg3_m0f1b0a78789032bc,
      MultiBufferSource arg4_m0f1b0a78789032bc,
      int arg5_m0f1b0a78789032bc,
      SkullModelBase arg6_m0f1b0a78789032bc,
      RenderType arg7_m0f1b0a78789032bc
   ) {
      arg3_m0f1b0a78789032bc.pushPose();
      if (arg0_m0f1b0a78789032bc == null) {
         arg3_m0f1b0a78789032bc.translate(0.5F, 0.0F, 0.5F);
      } else {
         float local8_2_m0f1b0a78789032bc = 0.25F;
         arg3_m0f1b0a78789032bc.translate(0.5F - arg0_m0f1b0a78789032bc.getStepX() * 0.25F, 0.25F, 0.5F - arg0_m0f1b0a78789032bc.getStepZ() * 0.25F);
      }

      arg3_m0f1b0a78789032bc.scale(-1.0F, -1.0F, 1.0F);
      VertexConsumer local8_4_m0f1b0a78789032bc = arg4_m0f1b0a78789032bc.getBuffer(arg7_m0f1b0a78789032bc);
      arg6_m0f1b0a78789032bc.setupAnim(arg2_m0f1b0a78789032bc, arg1_m0f1b0a78789032bc, 0.0F);
      arg6_m0f1b0a78789032bc.renderToBuffer(arg3_m0f1b0a78789032bc, local8_4_m0f1b0a78789032bc, arg5_m0f1b0a78789032bc, OverlayTexture.NO_OVERLAY);
      arg3_m0f1b0a78789032bc.popPose();
   }

   public static RenderType getRenderType(
      SkullBlock.Type arg0_m97ff9337d55f509e, @Nullable ResolvableProfile arg1_m97ff9337d55f509e, @Nullable ResourceLocation arg2_m97ff9337d55f509e
   ) {
      return arg0_m97ff9337d55f509e == SkullBlock.Types.PLAYER && arg1_m97ff9337d55f509e != null
         ? RenderType.entityTranslucent(
            arg2_m97ff9337d55f509e != null
               ? arg2_m97ff9337d55f509e
               : Minecraft.getInstance().getSkinManager().getInsecureSkin(arg1_m97ff9337d55f509e.gameProfile()).texture()
         )
         : RenderType.entityCutoutNoCullZOffset(arg2_m97ff9337d55f509e != null ? arg2_m97ff9337d55f509e : SKIN_BY_TYPE.get(arg0_m97ff9337d55f509e));
   }

   public static RenderType getRenderType(SkullBlock.Type arg0_m78be73aa29d62462, @Nullable ResolvableProfile arg1_m78be73aa29d62462) {
      return getRenderType(arg0_m78be73aa29d62462, arg1_m78be73aa29d62462, null);
   }

   public SkullBlockRenderer(BlockEntityRendererProvider.Context arg0_m6fb31158d6f2700d) {
      EntityModelSet local2_1_m6fb31158d6f2700d = arg0_m6fb31158d6f2700d.getModelSet();
      this.modelByType = Util.memoize(arg1_mcb18cd765c2dc7f0 -> createModel(local2_1_m6fb31158d6f2700d, arg1_mcb18cd765c2dc7f0));
   }

   public void render(
      SkullBlockEntity arg0_m21611ec1d00f2fa8,
      float arg1_m21611ec1d00f2fa8,
      PoseStack arg2_m21611ec1d00f2fa8,
      MultiBufferSource arg3_m21611ec1d00f2fa8,
      int arg4_m21611ec1d00f2fa8,
      int arg5_m21611ec1d00f2fa8
   ) {
      float local7_1_m21611ec1d00f2fa8 = arg0_m21611ec1d00f2fa8.getAnimation(arg1_m21611ec1d00f2fa8);
      BlockState local8_2_m21611ec1d00f2fa8 = arg0_m21611ec1d00f2fa8.getBlockState();
      boolean local9_3_m21611ec1d00f2fa8 = local8_2_m21611ec1d00f2fa8.getBlock() instanceof WallSkullBlock;
      Direction local10_6_m21611ec1d00f2fa8 = local9_3_m21611ec1d00f2fa8 ? local8_2_m21611ec1d00f2fa8.getValue(WallSkullBlock.FACING) : null;
      int local11_9_m21611ec1d00f2fa8 = local9_3_m21611ec1d00f2fa8
         ? RotationSegment.convertToSegment(local10_6_m21611ec1d00f2fa8.getOpposite())
         : local8_2_m21611ec1d00f2fa8.getValue(SkullBlock.ROTATION);
      float local12_10_m21611ec1d00f2fa8 = RotationSegment.convertToDegrees(local11_9_m21611ec1d00f2fa8);
      SkullBlock.Type local13_11_m21611ec1d00f2fa8 = ((AbstractSkullBlock)local8_2_m21611ec1d00f2fa8.getBlock()).getType();
      SkullModelBase local14_12_m21611ec1d00f2fa8 = this.modelByType.apply(local13_11_m21611ec1d00f2fa8);
      RenderType local15_13_m21611ec1d00f2fa8 = getRenderType(local13_11_m21611ec1d00f2fa8, arg0_m21611ec1d00f2fa8.getOwnerProfile());
      renderSkull(
         local10_6_m21611ec1d00f2fa8,
         local12_10_m21611ec1d00f2fa8,
         local7_1_m21611ec1d00f2fa8,
         arg2_m21611ec1d00f2fa8,
         arg3_m21611ec1d00f2fa8,
         arg4_m21611ec1d00f2fa8,
         local14_12_m21611ec1d00f2fa8,
         local15_13_m21611ec1d00f2fa8
      );
   }
}
