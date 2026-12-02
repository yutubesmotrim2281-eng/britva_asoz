package net.minecraft.client.renderer.entity;

import britva.client.chat.ClientChat;
import britva.client.module.impl.player.MineBaritone;
import britva.client.module.impl.render.NameTags;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public abstract class EntityRenderer<T extends Entity, S extends EntityRenderState> {
   protected static final float NAMETAG_SCALE = 0.025F;
   public static final int LEASH_RENDER_STEPS = 24;
   protected final EntityRenderDispatcher entityRenderDispatcher;
   private final Font font;
   protected float shadowRadius;
   protected float shadowStrength = 1.0F;
   private final S reusedState = this.createRenderState();

   public Font getFont() {
      return this.font;
   }

   public abstract S createRenderState();

   protected float getShadowRadius(S arg0_m9515ab452d80bae2) {
      return this.shadowRadius;
   }

   private static void addVertexPair(
      VertexConsumer arg0_m0f68dce8cf9fcc36,
      Matrix4f arg1_m0f68dce8cf9fcc36,
      float arg2_m0f68dce8cf9fcc36,
      float arg3_m0f68dce8cf9fcc36,
      float arg4_m0f68dce8cf9fcc36,
      int arg5_m0f68dce8cf9fcc36,
      int arg6_m0f68dce8cf9fcc36,
      int arg7_m0f68dce8cf9fcc36,
      int arg8_m0f68dce8cf9fcc36,
      float arg9_m0f68dce8cf9fcc36,
      float arg10_m0f68dce8cf9fcc36,
      float arg11_m0f68dce8cf9fcc36,
      float arg12_m0f68dce8cf9fcc36,
      int arg13_m0f68dce8cf9fcc36,
      boolean arg14_m0f68dce8cf9fcc36
   ) {
      float local15_1_m0f68dce8cf9fcc36 = arg13_m0f68dce8cf9fcc36 / 24.0F;
      int local16_2_m0f68dce8cf9fcc36 = (int)Mth.lerp(local15_1_m0f68dce8cf9fcc36, arg5_m0f68dce8cf9fcc36, arg6_m0f68dce8cf9fcc36);
      int local17_3_m0f68dce8cf9fcc36 = (int)Mth.lerp(local15_1_m0f68dce8cf9fcc36, arg7_m0f68dce8cf9fcc36, arg8_m0f68dce8cf9fcc36);
      int local18_4_m0f68dce8cf9fcc36 = LightTexture.pack(local16_2_m0f68dce8cf9fcc36, local17_3_m0f68dce8cf9fcc36);
      float local19_9_m0f68dce8cf9fcc36 = arg13_m0f68dce8cf9fcc36 % 2 == (arg14_m0f68dce8cf9fcc36 ? 1 : 0) ? 0.7F : 1.0F;
      float local20_10_m0f68dce8cf9fcc36 = 0.5F * local19_9_m0f68dce8cf9fcc36;
      float local21_11_m0f68dce8cf9fcc36 = 0.4F * local19_9_m0f68dce8cf9fcc36;
      float local22_12_m0f68dce8cf9fcc36 = 0.3F * local19_9_m0f68dce8cf9fcc36;
      float local23_13_m0f68dce8cf9fcc36 = arg2_m0f68dce8cf9fcc36 * local15_1_m0f68dce8cf9fcc36;
      float local24_16_m0f68dce8cf9fcc36 = arg3_m0f68dce8cf9fcc36 > 0.0F
         ? arg3_m0f68dce8cf9fcc36 * local15_1_m0f68dce8cf9fcc36 * local15_1_m0f68dce8cf9fcc36
         : arg3_m0f68dce8cf9fcc36 - arg3_m0f68dce8cf9fcc36 * (1.0F - local15_1_m0f68dce8cf9fcc36) * (1.0F - local15_1_m0f68dce8cf9fcc36);
      float local25_17_m0f68dce8cf9fcc36 = arg4_m0f68dce8cf9fcc36 * local15_1_m0f68dce8cf9fcc36;
      arg0_m0f68dce8cf9fcc36.addVertex(
            arg1_m0f68dce8cf9fcc36,
            local23_13_m0f68dce8cf9fcc36 - arg11_m0f68dce8cf9fcc36,
            local24_16_m0f68dce8cf9fcc36 + arg10_m0f68dce8cf9fcc36,
            local25_17_m0f68dce8cf9fcc36 + arg12_m0f68dce8cf9fcc36
         )
         .setColor(local20_10_m0f68dce8cf9fcc36, local21_11_m0f68dce8cf9fcc36, local22_12_m0f68dce8cf9fcc36, 1.0F)
         .setLight(local18_4_m0f68dce8cf9fcc36);
      arg0_m0f68dce8cf9fcc36.addVertex(
            arg1_m0f68dce8cf9fcc36,
            local23_13_m0f68dce8cf9fcc36 + arg11_m0f68dce8cf9fcc36,
            local24_16_m0f68dce8cf9fcc36 + arg9_m0f68dce8cf9fcc36 - arg10_m0f68dce8cf9fcc36,
            local25_17_m0f68dce8cf9fcc36 - arg12_m0f68dce8cf9fcc36
         )
         .setColor(local20_10_m0f68dce8cf9fcc36, local21_11_m0f68dce8cf9fcc36, local22_12_m0f68dce8cf9fcc36, 1.0F)
         .setLight(local18_4_m0f68dce8cf9fcc36);
   }

   public boolean shouldRender(
      T arg0_mdc101f08910bd9d3, Frustum arg1_mdc101f08910bd9d3, double arg2_mdc101f08910bd9d3, double arg3_mdc101f08910bd9d3, double arg4_mdc101f08910bd9d3
   ) {
      if (!arg0_mdc101f08910bd9d3.shouldRender(arg2_mdc101f08910bd9d3, arg3_mdc101f08910bd9d3, arg4_mdc101f08910bd9d3)) {
         return false;
      }

      if (!this.affectedByCulling(arg0_mdc101f08910bd9d3)) {
         return true;
      }

      AABB local9_3_mdc101f08910bd9d3 = this.getBoundingBoxForCulling(arg0_mdc101f08910bd9d3).inflate(0.5);
      if (local9_3_mdc101f08910bd9d3.hasNaN() || local9_3_mdc101f08910bd9d3.getSize() == 0.0) {
         local9_3_mdc101f08910bd9d3 = new AABB(
            arg0_mdc101f08910bd9d3.getX() - 2.0,
            arg0_mdc101f08910bd9d3.getY() - 2.0,
            arg0_mdc101f08910bd9d3.getZ() - 2.0,
            arg0_mdc101f08910bd9d3.getX() + 2.0,
            arg0_mdc101f08910bd9d3.getY() + 2.0,
            arg0_mdc101f08910bd9d3.getZ() + 2.0
         );
      }

      if (arg1_mdc101f08910bd9d3.isVisible(local9_3_mdc101f08910bd9d3)) {
         return true;
      }

      if (arg0_mdc101f08910bd9d3 instanceof Leashable local10_7_mdc101f08910bd9d3) {
         Entity local11_8_mdc101f08910bd9d3 = local10_7_mdc101f08910bd9d3.getLeashHolder();
         if (local11_8_mdc101f08910bd9d3 != null) {
            return arg1_mdc101f08910bd9d3.isVisible(
               this.entityRenderDispatcher.getRenderer(local11_8_mdc101f08910bd9d3).getBoundingBoxForCulling(local11_8_mdc101f08910bd9d3)
            );
         }
      }

      return false;
   }

   protected boolean shouldShowName(T arg0_mf15680572a8c6d55, double arg1_mf15680572a8c6d55) {
      return arg0_mf15680572a8c6d55.shouldShowName()
         || arg0_mf15680572a8c6d55.hasCustomName() && arg0_mf15680572a8c6d55 == this.entityRenderDispatcher.crosshairPickEntity;
   }

   protected float getShadowStrength(S arg0_mb44e9075380493d4) {
      return this.shadowStrength;
   }

   protected int getBlockLightLevel(T arg0_m17be035069a89b78, BlockPos arg1_m17be035069a89b78) {
      return arg0_m17be035069a89b78.isOnFire() ? 15 : arg0_m17be035069a89b78.level().getBrightness(LightLayer.BLOCK, arg1_m17be035069a89b78);
   }

   @Nullable
   protected Component getNameTag(T arg0_mca79cadc39a5af00) {
      return arg0_mca79cadc39a5af00.getDisplayName();
   }

   protected EntityRenderer(EntityRendererProvider.Context arg0_m1e493c5e4465d987) {
      this.entityRenderDispatcher = arg0_m1e493c5e4465d987.getEntityRenderDispatcher();
      this.font = arg0_m1e493c5e4465d987.getFont();
   }

   protected boolean affectedByCulling(T arg0_mbeee1b0e66f8e9b6) {
      return true;
   }

   protected void renderNameTag(
      S arg0_m48dabe1efd84370a,
      Component arg1_m48dabe1efd84370a,
      PoseStack arg2_m48dabe1efd84370a,
      MultiBufferSource arg3_m48dabe1efd84370a,
      int arg4_m48dabe1efd84370a
   ) {
      Vec3 local6_1_m48dabe1efd84370a = arg0_m48dabe1efd84370a.nameTagAttachment;
      if (NameTags.INSTANCE.get().isActiveForPrimarySession()) {
         if (MineBaritone.INSTANCE.get().isActiveForPrimarySession()) {
            ClientChat.send("NameTags мешает MineBaritone");
            NameTags.INSTANCE.get().setEnabled(false);
         }

         if (arg0_m48dabe1efd84370a instanceof PlayerRenderState) {
            return;
         }

         if (NameTags.shouldCullVanillaNameTag(arg0_m48dabe1efd84370a)) {
            return;
         }
      }

      if (local6_1_m48dabe1efd84370a != null) {
         boolean local7_7_m48dabe1efd84370a = !arg0_m48dabe1efd84370a.isDiscrete;
         int local8_10_m48dabe1efd84370a = "deadmau5".equals(arg1_m48dabe1efd84370a.getString()) ? -10 : 0;
         arg2_m48dabe1efd84370a.pushPose();
         arg2_m48dabe1efd84370a.translate(local6_1_m48dabe1efd84370a.x, local6_1_m48dabe1efd84370a.y + 0.5, local6_1_m48dabe1efd84370a.z);
         arg2_m48dabe1efd84370a.mulPose(this.entityRenderDispatcher.cameraOrientation());
         arg2_m48dabe1efd84370a.scale(0.025F, -0.025F, 0.025F);
         Matrix4f local9_11_m48dabe1efd84370a = arg2_m48dabe1efd84370a.last().pose();
         Font local10_12_m48dabe1efd84370a = this.getFont();
         float local11_13_m48dabe1efd84370a = -local10_12_m48dabe1efd84370a.width(arg1_m48dabe1efd84370a) / 2.0F;
         int local12_14_m48dabe1efd84370a = (int)(Minecraft.getInstance().options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
         local10_12_m48dabe1efd84370a.drawInBatch(
            arg1_m48dabe1efd84370a,
            local11_13_m48dabe1efd84370a,
            local8_10_m48dabe1efd84370a,
            -2130706433,
            false,
            local9_11_m48dabe1efd84370a,
            arg3_m48dabe1efd84370a,
            local7_7_m48dabe1efd84370a ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL,
            local12_14_m48dabe1efd84370a,
            arg4_m48dabe1efd84370a
         );
         if (local7_7_m48dabe1efd84370a) {
            local10_12_m48dabe1efd84370a.drawInBatch(
               arg1_m48dabe1efd84370a,
               local11_13_m48dabe1efd84370a,
               local8_10_m48dabe1efd84370a,
               -1,
               false,
               local9_11_m48dabe1efd84370a,
               arg3_m48dabe1efd84370a,
               Font.DisplayMode.NORMAL,
               0,
               LightTexture.lightCoordsWithEmission(arg4_m48dabe1efd84370a, 2)
            );
         }

         arg2_m48dabe1efd84370a.popPose();
      }
   }

   protected AABB getBoundingBoxForCulling(T arg0_mf3a2a5791d9e78cf) {
      return arg0_mf3a2a5791d9e78cf.getBoundingBox();
   }

   public void extractRenderState(T arg0_m50f9fcae5e031cc4, S arg1_m50f9fcae5e031cc4, float arg2_m50f9fcae5e031cc4) {
      arg1_m50f9fcae5e031cc4.britvaId = arg0_m50f9fcae5e031cc4.getId();
      arg1_m50f9fcae5e031cc4.x = Mth.lerp(arg2_m50f9fcae5e031cc4, arg0_m50f9fcae5e031cc4.xOld, arg0_m50f9fcae5e031cc4.getX());
      arg1_m50f9fcae5e031cc4.y = Mth.lerp(arg2_m50f9fcae5e031cc4, arg0_m50f9fcae5e031cc4.yOld, arg0_m50f9fcae5e031cc4.getY());
      arg1_m50f9fcae5e031cc4.z = Mth.lerp(arg2_m50f9fcae5e031cc4, arg0_m50f9fcae5e031cc4.zOld, arg0_m50f9fcae5e031cc4.getZ());
      arg1_m50f9fcae5e031cc4.isInvisible = arg0_m50f9fcae5e031cc4.isInvisible();
      arg1_m50f9fcae5e031cc4.ageInTicks = arg0_m50f9fcae5e031cc4.tickCount + arg2_m50f9fcae5e031cc4;
      arg1_m50f9fcae5e031cc4.boundingBoxWidth = arg0_m50f9fcae5e031cc4.getBbWidth();
      arg1_m50f9fcae5e031cc4.boundingBoxHeight = arg0_m50f9fcae5e031cc4.getBbHeight();
      arg1_m50f9fcae5e031cc4.eyeHeight = arg0_m50f9fcae5e031cc4.getEyeHeight();
      if (arg0_m50f9fcae5e031cc4.isPassenger()
         && arg0_m50f9fcae5e031cc4.getVehicle() instanceof AbstractMinecart local4_1_m50f9fcae5e031cc4
         && local4_1_m50f9fcae5e031cc4.getBehavior() instanceof NewMinecartBehavior local5_2_m50f9fcae5e031cc4
         && local5_2_m50f9fcae5e031cc4.cartHasPosRotLerp()) {
         double local6_3_m50f9fcae5e031cc4 = Mth.lerp(arg2_m50f9fcae5e031cc4, local4_1_m50f9fcae5e031cc4.xOld, local4_1_m50f9fcae5e031cc4.getX());
         double local8_4_m50f9fcae5e031cc4 = Mth.lerp(arg2_m50f9fcae5e031cc4, local4_1_m50f9fcae5e031cc4.yOld, local4_1_m50f9fcae5e031cc4.getY());
         double local10_5_m50f9fcae5e031cc4 = Mth.lerp(arg2_m50f9fcae5e031cc4, local4_1_m50f9fcae5e031cc4.zOld, local4_1_m50f9fcae5e031cc4.getZ());
         arg1_m50f9fcae5e031cc4.passengerOffset = local5_2_m50f9fcae5e031cc4.getCartLerpPosition(arg2_m50f9fcae5e031cc4)
            .subtract(new Vec3(local6_3_m50f9fcae5e031cc4, local8_4_m50f9fcae5e031cc4, local10_5_m50f9fcae5e031cc4));
      } else {
         arg1_m50f9fcae5e031cc4.passengerOffset = null;
      }

      arg1_m50f9fcae5e031cc4.distanceToCameraSq = this.entityRenderDispatcher.distanceToSqr(arg0_m50f9fcae5e031cc4);
      boolean local4_11_m50f9fcae5e031cc4 = arg1_m50f9fcae5e031cc4.distanceToCameraSq < 4096.0
         && this.shouldShowName(arg0_m50f9fcae5e031cc4, arg1_m50f9fcae5e031cc4.distanceToCameraSq);
      if (local4_11_m50f9fcae5e031cc4) {
         arg1_m50f9fcae5e031cc4.nameTag = this.getNameTag(arg0_m50f9fcae5e031cc4);
         arg1_m50f9fcae5e031cc4.nameTagAttachment = arg0_m50f9fcae5e031cc4.getAttachments()
            .getNullable(EntityAttachment.NAME_TAG, 0, arg0_m50f9fcae5e031cc4.getYRot(arg2_m50f9fcae5e031cc4));
      } else {
         arg1_m50f9fcae5e031cc4.nameTag = null;
      }

      arg1_m50f9fcae5e031cc4.isDiscrete = arg0_m50f9fcae5e031cc4.isDiscrete();
      Entity local5_17_m50f9fcae5e031cc4 = arg0_m50f9fcae5e031cc4 instanceof Leashable local6_14_m50f9fcae5e031cc4
         ? local6_14_m50f9fcae5e031cc4.getLeashHolder()
         : null;
      if (local5_17_m50f9fcae5e031cc4 != null) {
         float local6_18_m50f9fcae5e031cc4 = arg0_m50f9fcae5e031cc4.getPreciseBodyRotation(arg2_m50f9fcae5e031cc4) * (float) (Math.PI / 180.0);
         Vec3 local7_19_m50f9fcae5e031cc4 = arg0_m50f9fcae5e031cc4.getLeashOffset(arg2_m50f9fcae5e031cc4).yRot(-local6_18_m50f9fcae5e031cc4);
         BlockPos local8_20_m50f9fcae5e031cc4 = BlockPos.containing(arg0_m50f9fcae5e031cc4.getEyePosition(arg2_m50f9fcae5e031cc4));
         BlockPos local9_21_m50f9fcae5e031cc4 = BlockPos.containing(local5_17_m50f9fcae5e031cc4.getEyePosition(arg2_m50f9fcae5e031cc4));
         if (arg1_m50f9fcae5e031cc4.leashState == null) {
            arg1_m50f9fcae5e031cc4.leashState = new EntityRenderState.LeashState();
         }

         EntityRenderState.LeashState local10_23_m50f9fcae5e031cc4 = arg1_m50f9fcae5e031cc4.leashState;
         local10_23_m50f9fcae5e031cc4.offset = local7_19_m50f9fcae5e031cc4;
         local10_23_m50f9fcae5e031cc4.start = arg0_m50f9fcae5e031cc4.getPosition(arg2_m50f9fcae5e031cc4).add(local7_19_m50f9fcae5e031cc4);
         local10_23_m50f9fcae5e031cc4.end = local5_17_m50f9fcae5e031cc4.getRopeHoldPosition(arg2_m50f9fcae5e031cc4);
         local10_23_m50f9fcae5e031cc4.startBlockLight = this.getBlockLightLevel(arg0_m50f9fcae5e031cc4, local8_20_m50f9fcae5e031cc4);
         local10_23_m50f9fcae5e031cc4.endBlockLight = this.entityRenderDispatcher
            .getRenderer(local5_17_m50f9fcae5e031cc4)
            .getBlockLightLevel(local5_17_m50f9fcae5e031cc4, local9_21_m50f9fcae5e031cc4);
         local10_23_m50f9fcae5e031cc4.startSkyLight = arg0_m50f9fcae5e031cc4.level().getBrightness(LightLayer.SKY, local8_20_m50f9fcae5e031cc4);
         local10_23_m50f9fcae5e031cc4.endSkyLight = arg0_m50f9fcae5e031cc4.level().getBrightness(LightLayer.SKY, local9_21_m50f9fcae5e031cc4);
      } else {
         arg1_m50f9fcae5e031cc4.leashState = null;
      }

      arg1_m50f9fcae5e031cc4.displayFireAnimation = arg0_m50f9fcae5e031cc4.displayFireAnimation();
   }

   public Vec3 getRenderOffset(S arg0_m438234cb970d5c66) {
      return arg0_m438234cb970d5c66.passengerOffset != null ? arg0_m438234cb970d5c66.passengerOffset : Vec3.ZERO;
   }

   public final int getPackedLightCoords(T arg0_m4d4201b8b08bd349, float arg1_m4d4201b8b08bd349) {
      BlockPos local3_1_m4d4201b8b08bd349 = BlockPos.containing(arg0_m4d4201b8b08bd349.getLightProbePosition(arg1_m4d4201b8b08bd349));
      return LightTexture.pack(
         this.getBlockLightLevel(arg0_m4d4201b8b08bd349, local3_1_m4d4201b8b08bd349), this.getSkyLightLevel(arg0_m4d4201b8b08bd349, local3_1_m4d4201b8b08bd349)
      );
   }

   public void render(S arg0_m1629f55805b09e97, PoseStack arg1_m1629f55805b09e97, MultiBufferSource arg2_m1629f55805b09e97, int arg3_m1629f55805b09e97) {
      EntityRenderState.LeashState local5_1_m1629f55805b09e97 = arg0_m1629f55805b09e97.leashState;
      if (local5_1_m1629f55805b09e97 != null) {
         renderLeash(arg1_m1629f55805b09e97, arg2_m1629f55805b09e97, local5_1_m1629f55805b09e97);
      }

      if (arg0_m1629f55805b09e97.nameTag != null) {
         this.renderNameTag(arg0_m1629f55805b09e97, arg0_m1629f55805b09e97.nameTag, arg1_m1629f55805b09e97, arg2_m1629f55805b09e97, arg3_m1629f55805b09e97);
      }
   }

   public final S createRenderState(T arg0_mbba8fcc04335a878, float arg1_mbba8fcc04335a878) {
      S local3_1_mbba8fcc04335a878 = this.reusedState;
      this.extractRenderState(arg0_mbba8fcc04335a878, local3_1_mbba8fcc04335a878, arg1_mbba8fcc04335a878);
      return local3_1_mbba8fcc04335a878;
   }

   protected int getSkyLightLevel(T arg0_m957cba7fece4b6a5, BlockPos arg1_m957cba7fece4b6a5) {
      return arg0_m957cba7fece4b6a5.level().getBrightness(LightLayer.SKY, arg1_m957cba7fece4b6a5);
   }

   private static void renderLeash(
      PoseStack arg0_mf45ff9fbedf887c0, MultiBufferSource arg1_mf45ff9fbedf887c0, EntityRenderState.LeashState arg2_mf45ff9fbedf887c0
   ) {
      float local3_1_mf45ff9fbedf887c0 = 0.025F;
      float local4_2_mf45ff9fbedf887c0 = (float)(arg2_mf45ff9fbedf887c0.end.x - arg2_mf45ff9fbedf887c0.start.x);
      float local5_3_mf45ff9fbedf887c0 = (float)(arg2_mf45ff9fbedf887c0.end.y - arg2_mf45ff9fbedf887c0.start.y);
      float local6_4_mf45ff9fbedf887c0 = (float)(arg2_mf45ff9fbedf887c0.end.z - arg2_mf45ff9fbedf887c0.start.z);
      float local7_5_mf45ff9fbedf887c0 = Mth.invSqrt(
            local4_2_mf45ff9fbedf887c0 * local4_2_mf45ff9fbedf887c0 + local6_4_mf45ff9fbedf887c0 * local6_4_mf45ff9fbedf887c0
         )
         * 0.025F
         / 2.0F;
      float local8_6_mf45ff9fbedf887c0 = local6_4_mf45ff9fbedf887c0 * local7_5_mf45ff9fbedf887c0;
      float local9_7_mf45ff9fbedf887c0 = local4_2_mf45ff9fbedf887c0 * local7_5_mf45ff9fbedf887c0;
      arg0_mf45ff9fbedf887c0.pushPose();
      arg0_mf45ff9fbedf887c0.translate(arg2_mf45ff9fbedf887c0.offset);
      VertexConsumer local10_8_mf45ff9fbedf887c0 = arg1_mf45ff9fbedf887c0.getBuffer(RenderType.leash());
      Matrix4f local11_9_mf45ff9fbedf887c0 = arg0_mf45ff9fbedf887c0.last().pose();

      for (int local12_10_mf45ff9fbedf887c0 = 0; local12_10_mf45ff9fbedf887c0 <= 24; local12_10_mf45ff9fbedf887c0++) {
         addVertexPair(
            local10_8_mf45ff9fbedf887c0,
            local11_9_mf45ff9fbedf887c0,
            local4_2_mf45ff9fbedf887c0,
            local5_3_mf45ff9fbedf887c0,
            local6_4_mf45ff9fbedf887c0,
            arg2_mf45ff9fbedf887c0.startBlockLight,
            arg2_mf45ff9fbedf887c0.endBlockLight,
            arg2_mf45ff9fbedf887c0.startSkyLight,
            arg2_mf45ff9fbedf887c0.endSkyLight,
            0.025F,
            0.025F,
            local8_6_mf45ff9fbedf887c0,
            local9_7_mf45ff9fbedf887c0,
            local12_10_mf45ff9fbedf887c0,
            false
         );
      }

      for (int local12_12_mf45ff9fbedf887c0 = 24; local12_12_mf45ff9fbedf887c0 >= 0; local12_12_mf45ff9fbedf887c0--) {
         addVertexPair(
            local10_8_mf45ff9fbedf887c0,
            local11_9_mf45ff9fbedf887c0,
            local4_2_mf45ff9fbedf887c0,
            local5_3_mf45ff9fbedf887c0,
            local6_4_mf45ff9fbedf887c0,
            arg2_mf45ff9fbedf887c0.startBlockLight,
            arg2_mf45ff9fbedf887c0.endBlockLight,
            arg2_mf45ff9fbedf887c0.startSkyLight,
            arg2_mf45ff9fbedf887c0.endSkyLight,
            0.025F,
            0.0F,
            local8_6_mf45ff9fbedf887c0,
            local9_7_mf45ff9fbedf887c0,
            local12_12_mf45ff9fbedf887c0,
            true
         );
      }

      arg0_mf45ff9fbedf887c0.popPose();
   }
}
