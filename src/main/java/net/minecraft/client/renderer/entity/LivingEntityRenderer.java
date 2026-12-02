package net.minecraft.client.renderer.entity;

import britva.client.module.impl.render.SeeInvisible;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.Team;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.EntityChamsRenderCoordinator;
import sg.SkinTrailWorldRenderer;
import com.mojang.math.Axis;
import sg.PlayerPoseCache;
import sg.CloneTrailMeshCapture;

@OnlyIn(Dist.CLIENT)
public abstract class LivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
   extends EntityRenderer<T, S>
   implements RenderLayerParent<S, M> {
   private static final float EYE_BED_OFFSET = 0.1F;
   protected M model;
   protected final ItemModelResolver itemModelResolver;
   protected final List<RenderLayer<S, M>> layers = Lists.newArrayList();

   protected void setupRotations(S arg0_m397f0e0672db346f, PoseStack arg1_m397f0e0672db346f, float arg2_m397f0e0672db346f, float arg3_m397f0e0672db346f) {
      if (this.isShaking(arg0_m397f0e0672db346f)) {
         arg2_m397f0e0672db346f += (float)(Math.cos(Mth.floor(arg0_m397f0e0672db346f.ageInTicks) * 3.25F) * Math.PI * 0.4F);
      }

      if (!arg0_m397f0e0672db346f.hasPose(Pose.SLEEPING)) {
         arg1_m397f0e0672db346f.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - arg2_m397f0e0672db346f));
      }

      if (arg0_m397f0e0672db346f.deathTime > 0.0F) {
         float local5_3_m397f0e0672db346f = (arg0_m397f0e0672db346f.deathTime - 1.0F) / 20.0F * 1.6F;
         local5_3_m397f0e0672db346f = Mth.sqrt(local5_3_m397f0e0672db346f);
         if (local5_3_m397f0e0672db346f > 1.0F) {
            local5_3_m397f0e0672db346f = 1.0F;
         }

         arg1_m397f0e0672db346f.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local5_3_m397f0e0672db346f * this.getFlipDegrees()));
      } else if (arg0_m397f0e0672db346f.isAutoSpinAttack) {
         arg1_m397f0e0672db346f.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90.0F - arg0_m397f0e0672db346f.xRot));
         arg1_m397f0e0672db346f.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg0_m397f0e0672db346f.ageInTicks * -75.0F));
      } else if (arg0_m397f0e0672db346f.hasPose(Pose.SLEEPING)) {
         Direction local5_8_m397f0e0672db346f = arg0_m397f0e0672db346f.bedOrientation;
         float local6_11_m397f0e0672db346f = local5_8_m397f0e0672db346f != null ? sleepDirectionToRotation(local5_8_m397f0e0672db346f) : arg2_m397f0e0672db346f;
         arg1_m397f0e0672db346f.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local6_11_m397f0e0672db346f));
         arg1_m397f0e0672db346f.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(this.getFlipDegrees()));
         arg1_m397f0e0672db346f.mulPose(com.mojang.math.Axis.YP.rotationDegrees(270.0F));
      } else if (arg0_m397f0e0672db346f.isUpsideDown) {
         arg1_m397f0e0672db346f.translate(0.0F, (arg0_m397f0e0672db346f.boundingBoxHeight + 0.1F) / arg3_m397f0e0672db346f, 0.0F);
         arg1_m397f0e0672db346f.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));
      }
   }

   protected float getShadowRadius(S arg0_mf3b0ee974c8b432d) {
      return super.getShadowRadius(arg0_mf3b0ee974c8b432d) * arg0_mf3b0ee974c8b432d.scale;
   }

   protected final boolean addLayer(RenderLayer<S, M> arg0_m6a9b6c95e28bd1b3) {
      return this.layers.add(arg0_m6a9b6c95e28bd1b3);
   }

   private static float solveBodyRot(LivingEntity arg0_m327b8fcc82b97649, float arg1_m327b8fcc82b97649, float arg2_m327b8fcc82b97649) {
      if (arg0_m327b8fcc82b97649.getVehicle() instanceof LivingEntity local3_1_m327b8fcc82b97649) {
         float local4_2_m327b8fcc82b97649 = Mth.rotLerp(arg2_m327b8fcc82b97649, local3_1_m327b8fcc82b97649.yBodyRotO, local3_1_m327b8fcc82b97649.yBodyRot);
         float local5_3_m327b8fcc82b97649 = 85.0F;
         float local6_4_m327b8fcc82b97649 = Mth.clamp(Mth.wrapDegrees(arg1_m327b8fcc82b97649 - local4_2_m327b8fcc82b97649), -85.0F, 85.0F);
         local4_2_m327b8fcc82b97649 = arg1_m327b8fcc82b97649 - local6_4_m327b8fcc82b97649;
         if (Math.abs(local6_4_m327b8fcc82b97649) > 50.0F) {
            local4_2_m327b8fcc82b97649 += local6_4_m327b8fcc82b97649 * 0.2F;
         }

         return local4_2_m327b8fcc82b97649;
      } else {
         return Mth.rotLerp(arg2_m327b8fcc82b97649, arg0_m327b8fcc82b97649.yBodyRotO, arg0_m327b8fcc82b97649.yBodyRot);
      }
   }

   public void extractRenderState(T arg0_m5aa4bdbbfc94e371, S arg1_m5aa4bdbbfc94e371, float arg2_m5aa4bdbbfc94e371) {
      super.extractRenderState(arg0_m5aa4bdbbfc94e371, arg1_m5aa4bdbbfc94e371, arg2_m5aa4bdbbfc94e371);
      float local4_1_m5aa4bdbbfc94e371 = Mth.rotLerp(arg2_m5aa4bdbbfc94e371, arg0_m5aa4bdbbfc94e371.yHeadRotO, arg0_m5aa4bdbbfc94e371.yHeadRot);
      arg1_m5aa4bdbbfc94e371.bodyRot = solveBodyRot(arg0_m5aa4bdbbfc94e371, local4_1_m5aa4bdbbfc94e371, arg2_m5aa4bdbbfc94e371);
      arg1_m5aa4bdbbfc94e371.yRot = Mth.wrapDegrees(local4_1_m5aa4bdbbfc94e371 - arg1_m5aa4bdbbfc94e371.bodyRot);
      arg1_m5aa4bdbbfc94e371.xRot = arg0_m5aa4bdbbfc94e371.getXRot(arg2_m5aa4bdbbfc94e371);
      arg1_m5aa4bdbbfc94e371.customName = arg0_m5aa4bdbbfc94e371.getCustomName();
      arg1_m5aa4bdbbfc94e371.isUpsideDown = isEntityUpsideDown(arg0_m5aa4bdbbfc94e371);
      if (arg1_m5aa4bdbbfc94e371.isUpsideDown) {
         arg1_m5aa4bdbbfc94e371.xRot *= -1.0F;
         arg1_m5aa4bdbbfc94e371.yRot *= -1.0F;
      }

      if (!arg0_m5aa4bdbbfc94e371.isPassenger() && arg0_m5aa4bdbbfc94e371.isAlive()) {
         arg1_m5aa4bdbbfc94e371.walkAnimationPos = arg0_m5aa4bdbbfc94e371.walkAnimation.position(arg2_m5aa4bdbbfc94e371);
         arg1_m5aa4bdbbfc94e371.walkAnimationSpeed = arg0_m5aa4bdbbfc94e371.walkAnimation.speed(arg2_m5aa4bdbbfc94e371);
      } else {
         arg1_m5aa4bdbbfc94e371.walkAnimationPos = 0.0F;
         arg1_m5aa4bdbbfc94e371.walkAnimationSpeed = 0.0F;
      }

      if (arg0_m5aa4bdbbfc94e371.getVehicle() instanceof LivingEntity local5_5_m5aa4bdbbfc94e371) {
         arg1_m5aa4bdbbfc94e371.wornHeadAnimationPos = local5_5_m5aa4bdbbfc94e371.walkAnimation.position(arg2_m5aa4bdbbfc94e371);
      } else {
         arg1_m5aa4bdbbfc94e371.wornHeadAnimationPos = arg1_m5aa4bdbbfc94e371.walkAnimationPos;
      }

      arg1_m5aa4bdbbfc94e371.scale = arg0_m5aa4bdbbfc94e371.getScale();
      arg1_m5aa4bdbbfc94e371.ageScale = arg0_m5aa4bdbbfc94e371.getAgeScale();
      arg1_m5aa4bdbbfc94e371.pose = arg0_m5aa4bdbbfc94e371.getPose();
      arg1_m5aa4bdbbfc94e371.bedOrientation = arg0_m5aa4bdbbfc94e371.getBedOrientation();
      if (arg1_m5aa4bdbbfc94e371.bedOrientation != null) {
         arg1_m5aa4bdbbfc94e371.eyeHeight = arg0_m5aa4bdbbfc94e371.getEyeHeight(Pose.STANDING);
      }

      arg1_m5aa4bdbbfc94e371.isFullyFrozen = arg0_m5aa4bdbbfc94e371.isFullyFrozen();
      arg1_m5aa4bdbbfc94e371.isBaby = arg0_m5aa4bdbbfc94e371.isBaby();
      arg1_m5aa4bdbbfc94e371.isInWater = arg0_m5aa4bdbbfc94e371.isInWater();
      arg1_m5aa4bdbbfc94e371.isAutoSpinAttack = arg0_m5aa4bdbbfc94e371.isAutoSpinAttack();
      arg1_m5aa4bdbbfc94e371.hasRedOverlay = arg0_m5aa4bdbbfc94e371.hurtTime > 0 || arg0_m5aa4bdbbfc94e371.deathTime > 0;
      ItemStack local5_12_m5aa4bdbbfc94e371 = arg0_m5aa4bdbbfc94e371.getItemBySlot(EquipmentSlot.HEAD);
      if (local5_12_m5aa4bdbbfc94e371.getItem() instanceof BlockItem local6_13_m5aa4bdbbfc94e371
         && local6_13_m5aa4bdbbfc94e371.getBlock() instanceof AbstractSkullBlock local7_14_m5aa4bdbbfc94e371) {
         arg1_m5aa4bdbbfc94e371.wornHeadType = local7_14_m5aa4bdbbfc94e371.getType();
         arg1_m5aa4bdbbfc94e371.wornHeadProfile = local5_12_m5aa4bdbbfc94e371.get(DataComponents.PROFILE);
         arg1_m5aa4bdbbfc94e371.headItem.clear();
      } else {
         arg1_m5aa4bdbbfc94e371.wornHeadType = null;
         arg1_m5aa4bdbbfc94e371.wornHeadProfile = null;
         if (!HumanoidArmorLayer.shouldRender(local5_12_m5aa4bdbbfc94e371, EquipmentSlot.HEAD)) {
            this.itemModelResolver
               .updateForLiving(arg1_m5aa4bdbbfc94e371.headItem, local5_12_m5aa4bdbbfc94e371, ItemDisplayContext.HEAD, false, arg0_m5aa4bdbbfc94e371);
         } else {
            arg1_m5aa4bdbbfc94e371.headItem.clear();
         }
      }

      arg1_m5aa4bdbbfc94e371.deathTime = arg0_m5aa4bdbbfc94e371.deathTime > 0 ? arg0_m5aa4bdbbfc94e371.deathTime + arg2_m5aa4bdbbfc94e371 : 0.0F;
      Minecraft local5_20_m5aa4bdbbfc94e371 = Minecraft.getInstance();
      arg1_m5aa4bdbbfc94e371.isInvisibleToPlayer = arg1_m5aa4bdbbfc94e371.isInvisible
         && arg0_m5aa4bdbbfc94e371.isInvisibleTo(local5_20_m5aa4bdbbfc94e371.player);
      arg1_m5aa4bdbbfc94e371.appearsGlowing = local5_20_m5aa4bdbbfc94e371.shouldEntityAppearGlowing(arg0_m5aa4bdbbfc94e371);
   }

   public abstract ResourceLocation getTextureLocation(S var1);

   @Nullable
   protected RenderType getRenderType(S arg0_m8f3cbc159c7fea84, boolean arg1_m8f3cbc159c7fea84, boolean arg2_m8f3cbc159c7fea84, boolean arg3_m8f3cbc159c7fea84) {
      ResourceLocation local5_1_m8f3cbc159c7fea84 = this.getTextureLocation(arg0_m8f3cbc159c7fea84);
      if (arg2_m8f3cbc159c7fea84) {
         return RenderType.itemEntityTranslucentCull(local5_1_m8f3cbc159c7fea84);
      } else if (arg1_m8f3cbc159c7fea84) {
         return this.model.renderType(local5_1_m8f3cbc159c7fea84);
      } else {
         return arg3_m8f3cbc159c7fea84 ? RenderType.outline(local5_1_m8f3cbc159c7fea84) : null;
      }
   }

   public static int getOverlayCoords(LivingEntityRenderState arg0_mac0d7d34737d0ae7, float arg1_mac0d7d34737d0ae7) {
      return OverlayTexture.pack(OverlayTexture.u(arg1_mac0d7d34737d0ae7), OverlayTexture.v(arg0_mac0d7d34737d0ae7.hasRedOverlay));
   }

   protected boolean isShaking(S arg0_m06307a2da3764b71) {
      return arg0_m06307a2da3764b71.isFullyFrozen;
   }

   private static float sleepDirectionToRotation(Direction arg0_m67c022fe72eba191) {
      switch (arg0_m67c022fe72eba191) {
         case SOUTH:
            return 90.0F;
         case WEST:
            return 0.0F;
         case NORTH:
            return 270.0F;
         case EAST:
            return 180.0F;
         default:
            return 0.0F;
      }
   }

   protected boolean shouldShowName(T arg0_m2c023a2a862c10ff, double arg1_m2c023a2a862c10ff) {
      if (arg0_m2c023a2a862c10ff.isDiscrete()) {
         float local4_1_m2c023a2a862c10ff = 32.0F;
         if (arg1_m2c023a2a862c10ff >= 1024.0) {
            return false;
         }
      }

      Minecraft local4_3_m2c023a2a862c10ff = Minecraft.getInstance();
      LocalPlayer local5_4_m2c023a2a862c10ff = local4_3_m2c023a2a862c10ff.player;
      boolean local6_7_m2c023a2a862c10ff = !arg0_m2c023a2a862c10ff.isInvisibleTo(local5_4_m2c023a2a862c10ff);
      if (arg0_m2c023a2a862c10ff != local5_4_m2c023a2a862c10ff) {
         Team local7_8_m2c023a2a862c10ff = arg0_m2c023a2a862c10ff.getTeam();
         Team local8_9_m2c023a2a862c10ff = local5_4_m2c023a2a862c10ff.getTeam();
         if (local7_8_m2c023a2a862c10ff != null) {
            Team.Visibility local9_10_m2c023a2a862c10ff = local7_8_m2c023a2a862c10ff.getNameTagVisibility();
            switch (local9_10_m2c023a2a862c10ff) {
               case ALWAYS:
                  return local6_7_m2c023a2a862c10ff;
               case NEVER:
                  return false;
               case HIDE_FOR_OTHER_TEAMS:
                  return local8_9_m2c023a2a862c10ff == null
                     ? local6_7_m2c023a2a862c10ff
                     : local7_8_m2c023a2a862c10ff.isAlliedTo(local8_9_m2c023a2a862c10ff)
                        && (local7_8_m2c023a2a862c10ff.canSeeFriendlyInvisibles() || local6_7_m2c023a2a862c10ff);
               case HIDE_FOR_OWN_TEAM:
                  return local8_9_m2c023a2a862c10ff == null
                     ? local6_7_m2c023a2a862c10ff
                     : !local7_8_m2c023a2a862c10ff.isAlliedTo(local8_9_m2c023a2a862c10ff) && local6_7_m2c023a2a862c10ff;
               default:
                  return true;
            }
         }
      }

      return Minecraft.renderNames()
         && arg0_m2c023a2a862c10ff != local4_3_m2c023a2a862c10ff.getCameraEntity()
         && local6_7_m2c023a2a862c10ff
         && !arg0_m2c023a2a862c10ff.isVehicle();
   }

   protected boolean shouldRenderLayers(S arg0_m33e429e160b70dc5) {
      return true;
   }

   protected boolean isBodyVisible(S arg0_m290e223e72be88cc) {
      return !arg0_m290e223e72be88cc.isInvisible;
   }

   public LivingEntityRenderer(EntityRendererProvider.Context arg0_m1d6e24138b61ce03, M arg1_m1d6e24138b61ce03, float arg2_m1d6e24138b61ce03) {
      super(arg0_m1d6e24138b61ce03);
      this.itemModelResolver = arg0_m1d6e24138b61ce03.getItemModelResolver();
      this.model = arg1_m1d6e24138b61ce03;
      this.shadowRadius = arg2_m1d6e24138b61ce03;
   }

   protected float getWhiteOverlayProgress(S arg0_m8cbca185d38a22e2) {
      return 0.0F;
   }

   public void render(S arg0_mdf95595698eb1691, PoseStack arg1_mdf95595698eb1691, MultiBufferSource arg2_mdf95595698eb1691, int arg3_mdf95595698eb1691) {
      arg1_mdf95595698eb1691.pushPose();
      if (arg0_mdf95595698eb1691.hasPose(Pose.SLEEPING)) {
         Direction local5_1_mdf95595698eb1691 = arg0_mdf95595698eb1691.bedOrientation;
         if (local5_1_mdf95595698eb1691 != null) {
            float local6_2_mdf95595698eb1691 = arg0_mdf95595698eb1691.eyeHeight - 0.1F;
            arg1_mdf95595698eb1691.translate(
               -local5_1_mdf95595698eb1691.getStepX() * local6_2_mdf95595698eb1691, 0.0F, -local5_1_mdf95595698eb1691.getStepZ() * local6_2_mdf95595698eb1691
            );
         }
      }

      float local5_4_mdf95595698eb1691 = arg0_mdf95595698eb1691.scale;
      arg1_mdf95595698eb1691.scale(local5_4_mdf95595698eb1691, local5_4_mdf95595698eb1691, local5_4_mdf95595698eb1691);
      this.setupRotations(arg0_mdf95595698eb1691, arg1_mdf95595698eb1691, arg0_mdf95595698eb1691.bodyRot, local5_4_mdf95595698eb1691);
      arg1_mdf95595698eb1691.scale(-1.0F, -1.0F, 1.0F);
      this.scale(arg0_mdf95595698eb1691, arg1_mdf95595698eb1691);
      arg1_mdf95595698eb1691.translate(0.0F, -1.501F, 0.0F);
      this.model.setupAnim(arg0_mdf95595698eb1691);
      if (arg0_mdf95595698eb1691 instanceof PlayerRenderState local6_5_mdf95595698eb1691 && this.model instanceof PlayerModel local7_6_mdf95595698eb1691) {
         sg.PlayerPoseCache.capture(local6_5_mdf95595698eb1691, local7_6_mdf95595698eb1691);
         sg.SkinTrailWorldRenderer.capturePlayerPose(local6_5_mdf95595698eb1691, local7_6_mdf95595698eb1691, arg1_mdf95595698eb1691);
         sg.CloneTrailMeshCapture.captureLocalPlayer(local6_5_mdf95595698eb1691, local7_6_mdf95595698eb1691, arg1_mdf95595698eb1691);
      }

      boolean local6_8_mdf95595698eb1691 = this.isBodyVisible(arg0_mdf95595698eb1691);
      boolean local7_11_mdf95595698eb1691 = !local6_8_mdf95595698eb1691 && !arg0_mdf95595698eb1691.isInvisibleToPlayer;
      RenderType local8_12_mdf95595698eb1691 = this.getRenderType(
         arg0_mdf95595698eb1691, local6_8_mdf95595698eb1691, local7_11_mdf95595698eb1691, arg0_mdf95595698eb1691.appearsGlowing
      );
      if (local8_12_mdf95595698eb1691 != null) {
         VertexConsumer local9_13_mdf95595698eb1691 = arg2_mdf95595698eb1691.getBuffer(local8_12_mdf95595698eb1691);
         int local10_14_mdf95595698eb1691 = getOverlayCoords(arg0_mdf95595698eb1691, this.getWhiteOverlayProgress(arg0_mdf95595698eb1691));
         int local11_18_mdf95595698eb1691;
         if (local7_11_mdf95595698eb1691) {
            int local12_17_mdf95595698eb1691 = SeeInvisible.INSTANCE.get().isActiveForPrimarySession() ? 128 : 39;
            local11_18_mdf95595698eb1691 = local12_17_mdf95595698eb1691 << 24 | 16777215;
         } else {
            local11_18_mdf95595698eb1691 = -1;
         }

         int local12_21_mdf95595698eb1691 = ARGB.multiply(local11_18_mdf95595698eb1691, this.getModelTint(arg0_mdf95595698eb1691));
         this.model
            .renderToBuffer(
               arg1_mdf95595698eb1691, local9_13_mdf95595698eb1691, arg3_mdf95595698eb1691, local10_14_mdf95595698eb1691, local12_21_mdf95595698eb1691
            );
         if (sg.EntityChamsRenderCoordinator.isPlayerChamsEnabled()
            && sg.EntityChamsRenderCoordinator.isOtherPlayer(arg0_mdf95595698eb1691, Minecraft.getInstance().player == null ? -1 : Minecraft.getInstance().player.getId())) {
            this.model
               .renderToBuffer(
                  arg1_mdf95595698eb1691,
                  sg.EntityChamsRenderCoordinator.wrap(arg2_mdf95595698eb1691).getBuffer(local8_12_mdf95595698eb1691),
                  arg3_mdf95595698eb1691,
                  local10_14_mdf95595698eb1691,
                  -1
               );
         }
      }

      if (this.shouldRenderLayers(arg0_mdf95595698eb1691)) {
         for (RenderLayer<S, M> local10_26_mdf95595698eb1691 : this.layers) {
            local10_26_mdf95595698eb1691.render(
               arg1_mdf95595698eb1691,
               arg2_mdf95595698eb1691,
               arg3_mdf95595698eb1691,
               arg0_mdf95595698eb1691,
               arg0_mdf95595698eb1691.yRot,
               arg0_mdf95595698eb1691.xRot
            );
         }
      }

      arg1_mdf95595698eb1691.popPose();
      super.render(arg0_mdf95595698eb1691, arg1_mdf95595698eb1691, arg2_mdf95595698eb1691, arg3_mdf95595698eb1691);
   }

   public static boolean isEntityUpsideDown(LivingEntity arg0_m267f175b9a40d1e8) {
      if (arg0_m267f175b9a40d1e8 instanceof Player || arg0_m267f175b9a40d1e8.hasCustomName()) {
         String local1_2_m267f175b9a40d1e8 = ChatFormatting.stripFormatting(arg0_m267f175b9a40d1e8.getName().getString());
         if ("Dinnerbone".equals(local1_2_m267f175b9a40d1e8) || "Grumm".equals(local1_2_m267f175b9a40d1e8)) {
            return !(arg0_m267f175b9a40d1e8 instanceof Player) || ((Player)arg0_m267f175b9a40d1e8).isModelPartShown(PlayerModelPart.CAPE);
         }
      }

      return false;
   }

   @Override
   public M getModel() {
      return this.model;
   }

   protected int getModelTint(S arg0_m30bb8db473662096) {
      return -1;
   }

   protected AABB getBoundingBoxForCulling(T arg0_m9b6984ada8df5bb4) {
      AABB local2_1_m9b6984ada8df5bb4 = super.getBoundingBoxForCulling(arg0_m9b6984ada8df5bb4);
      if (arg0_m9b6984ada8df5bb4.getItemBySlot(EquipmentSlot.HEAD).is(Items.DRAGON_HEAD)) {
         float local3_2_m9b6984ada8df5bb4 = 0.5F;
         return local2_1_m9b6984ada8df5bb4.inflate(0.5, 0.5, 0.5);
      } else {
         return local2_1_m9b6984ada8df5bb4;
      }
   }

   protected float getFlipDegrees() {
      return 90.0F;
   }

   protected void scale(S arg0_mdc9124835aa714bc, PoseStack arg1_mdc9124835aa714bc) {
   }
}
