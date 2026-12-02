package net.minecraft.client.renderer.entity.player;

import britva.client.BritvaClient;
import britva.client.event.impl.PlayerRenderEvent;
import britva.client.module.impl.player.EventHelper;
import britva.client.module.impl.utils.Optimization;
import britva.client.util.world.ClientWorldUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.Deadmau5EarsLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;
import sg.NeuroBoostCoordinator;

@OnlyIn(Dist.CLIENT)
public class PlayerRenderer extends LivingEntityRenderer<AbstractClientPlayer, PlayerRenderState, PlayerModel> {
   private AbstractClientPlayer britvaLastPlayer;
   private float britvaLastPartialTick;

   public PlayerRenderer(EntityRendererProvider.Context arg0_m7fcae34a60bd922c, boolean arg1_m7fcae34a60bd922c) {
      super(
         arg0_m7fcae34a60bd922c,
         new PlayerModel(arg0_m7fcae34a60bd922c.bakeLayer(arg1_m7fcae34a60bd922c ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), arg1_m7fcae34a60bd922c),
         0.5F
      );
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            new HumanoidArmorModel(
               arg0_m7fcae34a60bd922c.bakeLayer(arg1_m7fcae34a60bd922c ? ModelLayers.PLAYER_SLIM_INNER_ARMOR : ModelLayers.PLAYER_INNER_ARMOR)
            ),
            new HumanoidArmorModel(
               arg0_m7fcae34a60bd922c.bakeLayer(arg1_m7fcae34a60bd922c ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR)
            ),
            arg0_m7fcae34a60bd922c.getEquipmentRenderer()
         )
      );
      this.addLayer(new PlayerItemInHandLayer<>(this));
      this.addLayer(new ArrowLayer<>(this, arg0_m7fcae34a60bd922c));
      this.addLayer(new Deadmau5EarsLayer(this, arg0_m7fcae34a60bd922c.getModelSet()));
      this.addLayer(new CapeLayer(this, arg0_m7fcae34a60bd922c.getModelSet(), arg0_m7fcae34a60bd922c.getEquipmentAssets()));
      this.addLayer(new CustomHeadLayer<>(this, arg0_m7fcae34a60bd922c.getModelSet()));
      this.addLayer(new WingsLayer<>(this, arg0_m7fcae34a60bd922c.getModelSet(), arg0_m7fcae34a60bd922c.getEquipmentRenderer()));
      this.addLayer(new ParrotOnShoulderLayer(this, arg0_m7fcae34a60bd922c.getModelSet()));
      this.addLayer(new SpinAttackEffectLayer(this, arg0_m7fcae34a60bd922c.getModelSet()));
      this.addLayer(new BeeStingerLayer<>(this, arg0_m7fcae34a60bd922c));
   }

   private static HumanoidModel.ArmPose getArmPose(AbstractClientPlayer arg0_m277973f0449f8400, HumanoidArm arg1_m277973f0449f8400) {
      ItemStack local2_1_m277973f0449f8400 = arg0_m277973f0449f8400.getItemInHand(InteractionHand.MAIN_HAND);
      ItemStack local3_2_m277973f0449f8400 = arg0_m277973f0449f8400.getItemInHand(InteractionHand.OFF_HAND);
      HumanoidModel.ArmPose local4_3_m277973f0449f8400 = getArmPose(arg0_m277973f0449f8400, local2_1_m277973f0449f8400, InteractionHand.MAIN_HAND);
      HumanoidModel.ArmPose local5_4_m277973f0449f8400 = getArmPose(arg0_m277973f0449f8400, local3_2_m277973f0449f8400, InteractionHand.OFF_HAND);
      if (local4_3_m277973f0449f8400.isTwoHanded()) {
         local5_4_m277973f0449f8400 = local3_2_m277973f0449f8400.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
      }

      return arg0_m277973f0449f8400.getMainArm() == arg1_m277973f0449f8400 ? local4_3_m277973f0449f8400 : local5_4_m277973f0449f8400;
   }

   protected void setupRotations(
      PlayerRenderState arg0_m84d6e731712fe7ee, PoseStack arg1_m84d6e731712fe7ee, float arg2_m84d6e731712fe7ee, float arg3_m84d6e731712fe7ee
   ) {
      float local5_1_m84d6e731712fe7ee = arg0_m84d6e731712fe7ee.swimAmount;
      float local6_2_m84d6e731712fe7ee = arg0_m84d6e731712fe7ee.xRot;
      if (arg0_m84d6e731712fe7ee.isFallFlying) {
         super.setupRotations(arg0_m84d6e731712fe7ee, arg1_m84d6e731712fe7ee, arg2_m84d6e731712fe7ee, arg3_m84d6e731712fe7ee);
         float local7_3_m84d6e731712fe7ee = arg0_m84d6e731712fe7ee.fallFlyingScale();
         if (!arg0_m84d6e731712fe7ee.isAutoSpinAttack) {
            arg1_m84d6e731712fe7ee.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local7_3_m84d6e731712fe7ee * (-90.0F - local6_2_m84d6e731712fe7ee)));
         }

         if (arg0_m84d6e731712fe7ee.shouldApplyFlyingYRot) {
            arg1_m84d6e731712fe7ee.mulPose(com.mojang.math.Axis.YP.rotation(arg0_m84d6e731712fe7ee.flyingYRot));
         }
      } else if (local5_1_m84d6e731712fe7ee > 0.0F) {
         super.setupRotations(arg0_m84d6e731712fe7ee, arg1_m84d6e731712fe7ee, arg2_m84d6e731712fe7ee, arg3_m84d6e731712fe7ee);
         float local7_9_m84d6e731712fe7ee = arg0_m84d6e731712fe7ee.isInWater ? -90.0F - local6_2_m84d6e731712fe7ee : -90.0F;
         float local8_10_m84d6e731712fe7ee = Mth.lerp(local5_1_m84d6e731712fe7ee, 0.0F, local7_9_m84d6e731712fe7ee);
         arg1_m84d6e731712fe7ee.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local8_10_m84d6e731712fe7ee));
         if (arg0_m84d6e731712fe7ee.isVisuallySwimming) {
            arg1_m84d6e731712fe7ee.translate(0.0F, -1.0F, 0.3F);
         }
      } else {
         super.setupRotations(arg0_m84d6e731712fe7ee, arg1_m84d6e731712fe7ee, arg2_m84d6e731712fe7ee, arg3_m84d6e731712fe7ee);
      }
   }

   private void renderHand(
      PoseStack arg0_m20fa6b49a5b53da1,
      MultiBufferSource arg1_m20fa6b49a5b53da1,
      int arg2_m20fa6b49a5b53da1,
      ResourceLocation arg3_m20fa6b49a5b53da1,
      ModelPart arg4_m20fa6b49a5b53da1,
      boolean arg5_m20fa6b49a5b53da1
   ) {
      PlayerModel local7_1_m20fa6b49a5b53da1 = this.getModel();
      arg4_m20fa6b49a5b53da1.resetPose();
      arg4_m20fa6b49a5b53da1.visible = true;
      local7_1_m20fa6b49a5b53da1.leftForearm.resetPose();
      local7_1_m20fa6b49a5b53da1.rightForearm.resetPose();
      local7_1_m20fa6b49a5b53da1.leftUpperArm.resetPose();
      local7_1_m20fa6b49a5b53da1.rightUpperArm.resetPose();
      local7_1_m20fa6b49a5b53da1.leftArmBox.resetPose();
      local7_1_m20fa6b49a5b53da1.rightArmBox.resetPose();
      local7_1_m20fa6b49a5b53da1.leftForearm.visible = false;
      local7_1_m20fa6b49a5b53da1.rightForearm.visible = false;
      local7_1_m20fa6b49a5b53da1.leftUpperArm.visible = false;
      local7_1_m20fa6b49a5b53da1.rightUpperArm.visible = false;
      local7_1_m20fa6b49a5b53da1.leftArmBox.visible = true;
      local7_1_m20fa6b49a5b53da1.rightArmBox.visible = true;
      local7_1_m20fa6b49a5b53da1.leftSleeve.visible = arg5_m20fa6b49a5b53da1;
      local7_1_m20fa6b49a5b53da1.rightSleeve.visible = arg5_m20fa6b49a5b53da1;
      local7_1_m20fa6b49a5b53da1.leftArm.zRot = -0.1F;
      local7_1_m20fa6b49a5b53da1.rightArm.zRot = 0.1F;
      arg4_m20fa6b49a5b53da1.render(
         arg0_m20fa6b49a5b53da1,
         arg1_m20fa6b49a5b53da1.getBuffer(RenderType.entityTranslucent(arg3_m20fa6b49a5b53da1)),
         arg2_m20fa6b49a5b53da1,
         OverlayTexture.NO_OVERLAY
      );
   }

   private static void extractFlightData(AbstractClientPlayer arg0_m154d362719585d07, PlayerRenderState arg1_m154d362719585d07, float arg2_m154d362719585d07) {
      arg1_m154d362719585d07.fallFlyingTimeInTicks = arg0_m154d362719585d07.getFallFlyingTicks() + arg2_m154d362719585d07;
      Vec3 local3_1_m154d362719585d07 = arg0_m154d362719585d07.getViewVector(arg2_m154d362719585d07);
      Vec3 local4_2_m154d362719585d07 = arg0_m154d362719585d07.getDeltaMovementLerped(arg2_m154d362719585d07);
      double local5_3_m154d362719585d07 = local4_2_m154d362719585d07.horizontalDistanceSqr();
      double local7_4_m154d362719585d07 = local3_1_m154d362719585d07.horizontalDistanceSqr();
      if (local5_3_m154d362719585d07 > 0.0 && local7_4_m154d362719585d07 > 0.0) {
         arg1_m154d362719585d07.shouldApplyFlyingYRot = true;
         double local9_5_m154d362719585d07 = Math.min(
            1.0,
            (local4_2_m154d362719585d07.x * local3_1_m154d362719585d07.x + local4_2_m154d362719585d07.z * local3_1_m154d362719585d07.z)
               / Math.sqrt(local5_3_m154d362719585d07 * local7_4_m154d362719585d07)
         );
         double local11_6_m154d362719585d07 = local4_2_m154d362719585d07.x * local3_1_m154d362719585d07.z
            - local4_2_m154d362719585d07.z * local3_1_m154d362719585d07.x;
         arg1_m154d362719585d07.flyingYRot = (float)(Math.signum(local11_6_m154d362719585d07) * Math.acos(local9_5_m154d362719585d07));
      } else {
         arg1_m154d362719585d07.shouldApplyFlyingYRot = false;
         arg1_m154d362719585d07.flyingYRot = 0.0F;
      }
   }

   protected void scale(PlayerRenderState arg0_m2467fbf89f472190, PoseStack arg1_m2467fbf89f472190) {
      float local3_1_m2467fbf89f472190 = 0.9375F;
      arg1_m2467fbf89f472190.scale(0.9375F, 0.9375F, 0.9375F);
   }

   public void renderRightHand(
      PoseStack arg0_maefd5194739107d7,
      MultiBufferSource arg1_maefd5194739107d7,
      int arg2_maefd5194739107d7,
      ResourceLocation arg3_maefd5194739107d7,
      boolean arg4_maefd5194739107d7
   ) {
      this.renderHand(
         arg0_maefd5194739107d7, arg1_maefd5194739107d7, arg2_maefd5194739107d7, arg3_maefd5194739107d7, this.model.rightArm, arg4_maefd5194739107d7
      );
   }

   @Nullable
   private static Parrot.Variant getParrotOnShoulder(AbstractClientPlayer arg0_m1642bb1d8848fc6f, boolean arg1_m1642bb1d8848fc6f) {
      CompoundTag local2_3_m1642bb1d8848fc6f = arg1_m1642bb1d8848fc6f
         ? arg0_m1642bb1d8848fc6f.getShoulderEntityLeft()
         : arg0_m1642bb1d8848fc6f.getShoulderEntityRight();
      return EntityType.byString(local2_3_m1642bb1d8848fc6f.getString("id"))
            .filter(arg0_mf575485a9125baae -> arg0_mf575485a9125baae == EntityType.PARROT)
            .isPresent()
         ? Parrot.Variant.byId(local2_3_m1642bb1d8848fc6f.getInt("Variant"))
         : null;
   }

   private static void extractCapeState(AbstractClientPlayer arg0_m436078e5f8fef4bc, PlayerRenderState arg1_m436078e5f8fef4bc, float arg2_m436078e5f8fef4bc) {
      double local3_1_m436078e5f8fef4bc = Mth.lerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.xCloakO, arg0_m436078e5f8fef4bc.xCloak)
         - Mth.lerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.xo, arg0_m436078e5f8fef4bc.getX());
      double local5_2_m436078e5f8fef4bc = Mth.lerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.yCloakO, arg0_m436078e5f8fef4bc.yCloak)
         - Mth.lerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.yo, arg0_m436078e5f8fef4bc.getY());
      double local7_3_m436078e5f8fef4bc = Mth.lerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.zCloakO, arg0_m436078e5f8fef4bc.zCloak)
         - Mth.lerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.zo, arg0_m436078e5f8fef4bc.getZ());
      float local9_4_m436078e5f8fef4bc = Mth.rotLerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.yBodyRotO, arg0_m436078e5f8fef4bc.yBodyRot);
      double local10_5_m436078e5f8fef4bc = Mth.sin(local9_4_m436078e5f8fef4bc * (float) (Math.PI / 180.0));
      double local12_6_m436078e5f8fef4bc = -Mth.cos(local9_4_m436078e5f8fef4bc * (float) (Math.PI / 180.0));
      arg1_m436078e5f8fef4bc.capeFlap = (float)local5_2_m436078e5f8fef4bc * 10.0F;
      arg1_m436078e5f8fef4bc.capeFlap = Mth.clamp(arg1_m436078e5f8fef4bc.capeFlap, -6.0F, 32.0F);
      arg1_m436078e5f8fef4bc.capeLean = (float)(
            local3_1_m436078e5f8fef4bc * local10_5_m436078e5f8fef4bc + local7_3_m436078e5f8fef4bc * local12_6_m436078e5f8fef4bc
         )
         * 100.0F;
      arg1_m436078e5f8fef4bc.capeLean = arg1_m436078e5f8fef4bc.capeLean * (1.0F - arg1_m436078e5f8fef4bc.fallFlyingScale());
      arg1_m436078e5f8fef4bc.capeLean = Mth.clamp(arg1_m436078e5f8fef4bc.capeLean, 0.0F, 150.0F);
      arg1_m436078e5f8fef4bc.capeLean2 = (float)(
            local3_1_m436078e5f8fef4bc * local12_6_m436078e5f8fef4bc - local7_3_m436078e5f8fef4bc * local10_5_m436078e5f8fef4bc
         )
         * 100.0F;
      arg1_m436078e5f8fef4bc.capeLean2 = Mth.clamp(arg1_m436078e5f8fef4bc.capeLean2, -20.0F, 20.0F);
      float local14_7_m436078e5f8fef4bc = Mth.lerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.oBob, arg0_m436078e5f8fef4bc.bob);
      float local15_8_m436078e5f8fef4bc = Mth.lerp(arg2_m436078e5f8fef4bc, arg0_m436078e5f8fef4bc.walkDistO, arg0_m436078e5f8fef4bc.walkDist);
      arg1_m436078e5f8fef4bc.capeFlap = arg1_m436078e5f8fef4bc.capeFlap + Mth.sin(local15_8_m436078e5f8fef4bc * 6.0F) * 32.0F * local14_7_m436078e5f8fef4bc;
   }

   public boolean shouldRender(
      AbstractClientPlayer arg0_mfa3947d91aaa5e13,
      Frustum arg1_mfa3947d91aaa5e13,
      double arg2_mfa3947d91aaa5e13,
      double arg3_mfa3947d91aaa5e13,
      double arg4_mfa3947d91aaa5e13
   ) {
      boolean local9_1_mfa3947d91aaa5e13 = Optimization.INSTANCE.get().isActiveForPrimarySession();
      if (local9_1_mfa3947d91aaa5e13
         && arg0_mfa3947d91aaa5e13 != Minecraft.getInstance().player
         && !ClientWorldUtils.isEntityPositionVisible(arg0_mfa3947d91aaa5e13.position())) {
         return false;
      }

      EventHelper local10_3_mfa3947d91aaa5e13 = EventHelper.INSTANCE.get();
      if (local10_3_mfa3947d91aaa5e13.isActiveForPrimarySession()
         && local10_3_mfa3947d91aaa5e13.hidePlayers.getValue()
         && arg0_mfa3947d91aaa5e13 != Minecraft.getInstance().player) {
         if (!local10_3_mfa3947d91aaa5e13.eventMode.isSelected("Вулкан") && !local10_3_mfa3947d91aaa5e13.eventMode.isSelected("Гейзер")) {
            return false;
         }

         if (Minecraft.getInstance().player != null
            && Minecraft.getInstance().player.distanceTo(arg0_mfa3947d91aaa5e13) > local10_3_mfa3947d91aaa5e13.keepPlayersRadius.getValue().intValue()) {
            return false;
         }
      }

      return super.shouldRender(arg0_mfa3947d91aaa5e13, arg1_mfa3947d91aaa5e13, arg2_mfa3947d91aaa5e13, arg3_mfa3947d91aaa5e13, arg4_mfa3947d91aaa5e13);
   }

   public void render(
      PlayerRenderState arg0_m426e4ec1c2845692, PoseStack arg1_m426e4ec1c2845692, MultiBufferSource arg2_m426e4ec1c2845692, int arg3_m426e4ec1c2845692
   ) {
      AbstractClientPlayer local5_1_m426e4ec1c2845692 = this.britvaLastPlayer;
      float local6_2_m426e4ec1c2845692 = this.britvaLastPartialTick;
      if (sg.NeuroBoostCoordinator.isOpponent(local5_1_m426e4ec1c2845692)) {
         arg3_m426e4ec1c2845692 = 15728880;
      }

      PlayerRenderEvent.PrePlayerRenderEvent local7_4_m426e4ec1c2845692 = new PlayerRenderEvent.PrePlayerRenderEvent(
         local5_1_m426e4ec1c2845692, this, local6_2_m426e4ec1c2845692, arg1_m426e4ec1c2845692, arg2_m426e4ec1c2845692, arg3_m426e4ec1c2845692
      );
      BritvaClient.getInstance().getEventBus().post(local7_4_m426e4ec1c2845692);
      if (!local7_4_m426e4ec1c2845692.isCancelled()) {
         super.render(arg0_m426e4ec1c2845692, arg1_m426e4ec1c2845692, arg2_m426e4ec1c2845692, arg3_m426e4ec1c2845692);
         PlayerRenderEvent.PostPlayerRenderEvent local8_6_m426e4ec1c2845692 = new PlayerRenderEvent.PostPlayerRenderEvent(
            local5_1_m426e4ec1c2845692, this, local6_2_m426e4ec1c2845692, arg1_m426e4ec1c2845692, arg2_m426e4ec1c2845692, arg3_m426e4ec1c2845692
         );
         BritvaClient.getInstance().getEventBus().post(local8_6_m426e4ec1c2845692);
      }
   }

   public void renderLeftHand(
      PoseStack arg0_me8aa3e50a44882d8,
      MultiBufferSource arg1_me8aa3e50a44882d8,
      int arg2_me8aa3e50a44882d8,
      ResourceLocation arg3_me8aa3e50a44882d8,
      boolean arg4_me8aa3e50a44882d8
   ) {
      this.renderHand(
         arg0_me8aa3e50a44882d8, arg1_me8aa3e50a44882d8, arg2_me8aa3e50a44882d8, arg3_me8aa3e50a44882d8, this.model.leftArm, arg4_me8aa3e50a44882d8
      );
   }

   public ResourceLocation getTextureLocation(PlayerRenderState arg0_mf88b02d75d16db12) {
      return arg0_mf88b02d75d16db12.skin.texture();
   }

   public void extractRenderState(AbstractClientPlayer arg0_mbb9c4023c96f7fdf, PlayerRenderState arg1_mbb9c4023c96f7fdf, float arg2_mbb9c4023c96f7fdf) {
      super.extractRenderState(arg0_mbb9c4023c96f7fdf, arg1_mbb9c4023c96f7fdf, arg2_mbb9c4023c96f7fdf);
      this.britvaLastPlayer = arg0_mbb9c4023c96f7fdf;
      this.britvaLastPartialTick = arg2_mbb9c4023c96f7fdf;
      HumanoidMobRenderer.extractHumanoidRenderState(arg0_mbb9c4023c96f7fdf, arg1_mbb9c4023c96f7fdf, arg2_mbb9c4023c96f7fdf, this.itemModelResolver);
      arg1_mbb9c4023c96f7fdf.leftArmPose = getArmPose(arg0_mbb9c4023c96f7fdf, HumanoidArm.LEFT);
      arg1_mbb9c4023c96f7fdf.rightArmPose = getArmPose(arg0_mbb9c4023c96f7fdf, HumanoidArm.RIGHT);
      arg1_mbb9c4023c96f7fdf.skin = arg0_mbb9c4023c96f7fdf.getSkin();
      arg1_mbb9c4023c96f7fdf.arrowCount = arg0_mbb9c4023c96f7fdf.getArrowCount();
      arg1_mbb9c4023c96f7fdf.stingerCount = arg0_mbb9c4023c96f7fdf.getStingerCount();
      arg1_mbb9c4023c96f7fdf.useItemRemainingTicks = arg0_mbb9c4023c96f7fdf.getUseItemRemainingTicks();
      arg1_mbb9c4023c96f7fdf.swinging = arg0_mbb9c4023c96f7fdf.swinging;
      arg1_mbb9c4023c96f7fdf.isSpectator = arg0_mbb9c4023c96f7fdf.isSpectator();
      arg1_mbb9c4023c96f7fdf.showHat = arg0_mbb9c4023c96f7fdf.isModelPartShown(PlayerModelPart.HAT);
      arg1_mbb9c4023c96f7fdf.showJacket = arg0_mbb9c4023c96f7fdf.isModelPartShown(PlayerModelPart.JACKET);
      arg1_mbb9c4023c96f7fdf.showLeftPants = arg0_mbb9c4023c96f7fdf.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
      arg1_mbb9c4023c96f7fdf.showRightPants = arg0_mbb9c4023c96f7fdf.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
      arg1_mbb9c4023c96f7fdf.showLeftSleeve = arg0_mbb9c4023c96f7fdf.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
      arg1_mbb9c4023c96f7fdf.showRightSleeve = arg0_mbb9c4023c96f7fdf.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
      arg1_mbb9c4023c96f7fdf.showCape = arg0_mbb9c4023c96f7fdf.isModelPartShown(PlayerModelPart.CAPE);
      extractFlightData(arg0_mbb9c4023c96f7fdf, arg1_mbb9c4023c96f7fdf, arg2_mbb9c4023c96f7fdf);
      extractCapeState(arg0_mbb9c4023c96f7fdf, arg1_mbb9c4023c96f7fdf, arg2_mbb9c4023c96f7fdf);
      if (arg1_mbb9c4023c96f7fdf.distanceToCameraSq < 100.0) {
         Scoreboard local4_1_mbb9c4023c96f7fdf = arg0_mbb9c4023c96f7fdf.getScoreboard();
         Objective local5_2_mbb9c4023c96f7fdf = local4_1_mbb9c4023c96f7fdf.getDisplayObjective(DisplaySlot.BELOW_NAME);
         if (local5_2_mbb9c4023c96f7fdf != null) {
            ReadOnlyScoreInfo local6_3_mbb9c4023c96f7fdf = local4_1_mbb9c4023c96f7fdf.getPlayerScoreInfo(arg0_mbb9c4023c96f7fdf, local5_2_mbb9c4023c96f7fdf);
            Component local7_4_mbb9c4023c96f7fdf = ReadOnlyScoreInfo.safeFormatValue(
               local6_3_mbb9c4023c96f7fdf, local5_2_mbb9c4023c96f7fdf.numberFormatOrDefault(StyledFormat.NO_STYLE)
            );
            arg1_mbb9c4023c96f7fdf.scoreText = Component.empty()
               .append(local7_4_mbb9c4023c96f7fdf)
               .append(CommonComponents.SPACE)
               .append(local5_2_mbb9c4023c96f7fdf.getDisplayName());
         } else {
            arg1_mbb9c4023c96f7fdf.scoreText = null;
         }
      } else {
         arg1_mbb9c4023c96f7fdf.scoreText = null;
      }

      arg1_mbb9c4023c96f7fdf.parrotOnLeftShoulder = getParrotOnShoulder(arg0_mbb9c4023c96f7fdf, true);
      arg1_mbb9c4023c96f7fdf.parrotOnRightShoulder = getParrotOnShoulder(arg0_mbb9c4023c96f7fdf, false);
      arg1_mbb9c4023c96f7fdf.id = arg0_mbb9c4023c96f7fdf.getId();
      arg1_mbb9c4023c96f7fdf.name = arg0_mbb9c4023c96f7fdf.getGameProfile().getName();
      arg1_mbb9c4023c96f7fdf.heldOnHead.clear();
      if (arg1_mbb9c4023c96f7fdf.isUsingItem) {
         ItemStack local4_10_mbb9c4023c96f7fdf = arg0_mbb9c4023c96f7fdf.getItemInHand(arg1_mbb9c4023c96f7fdf.useItemHand);
         if (local4_10_mbb9c4023c96f7fdf.is(Items.SPYGLASS)) {
            this.itemModelResolver
               .updateForLiving(arg1_mbb9c4023c96f7fdf.heldOnHead, local4_10_mbb9c4023c96f7fdf, ItemDisplayContext.HEAD, false, arg0_mbb9c4023c96f7fdf);
         }
      }
   }

   private static HumanoidModel.ArmPose getArmPose(Player arg0_mae14b241cf457c1c, ItemStack arg1_mae14b241cf457c1c, InteractionHand arg2_mae14b241cf457c1c) {
      if (arg1_mae14b241cf457c1c.isEmpty()) {
         return HumanoidModel.ArmPose.EMPTY;
      }

      if (arg0_mae14b241cf457c1c.getUsedItemHand() == arg2_mae14b241cf457c1c && arg0_mae14b241cf457c1c.getUseItemRemainingTicks() > 0) {
         ItemUseAnimation local3_2_mae14b241cf457c1c = arg1_mae14b241cf457c1c.getUseAnimation();
         if (local3_2_mae14b241cf457c1c == ItemUseAnimation.BLOCK) {
            return HumanoidModel.ArmPose.BLOCK;
         }

         if (local3_2_mae14b241cf457c1c == ItemUseAnimation.BOW) {
            return HumanoidModel.ArmPose.BOW_AND_ARROW;
         }

         if (local3_2_mae14b241cf457c1c == ItemUseAnimation.SPEAR) {
            return HumanoidModel.ArmPose.THROW_SPEAR;
         }

         if (local3_2_mae14b241cf457c1c == ItemUseAnimation.CROSSBOW) {
            return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
         }

         if (local3_2_mae14b241cf457c1c == ItemUseAnimation.SPYGLASS) {
            return HumanoidModel.ArmPose.SPYGLASS;
         }

         if (local3_2_mae14b241cf457c1c == ItemUseAnimation.TOOT_HORN) {
            return HumanoidModel.ArmPose.TOOT_HORN;
         }

         if (local3_2_mae14b241cf457c1c == ItemUseAnimation.BRUSH) {
            return HumanoidModel.ArmPose.BRUSH;
         }
      } else if (!arg0_mae14b241cf457c1c.swinging && arg1_mae14b241cf457c1c.is(Items.CROSSBOW) && CrossbowItem.isCharged(arg1_mae14b241cf457c1c)) {
         return HumanoidModel.ArmPose.CROSSBOW_HOLD;
      }

      return HumanoidModel.ArmPose.ITEM;
   }

   public PlayerRenderState createRenderState() {
      return new PlayerRenderState();
   }

   protected void renderNameTag(
      PlayerRenderState arg0_mb0cc1968033a6db7,
      Component arg1_mb0cc1968033a6db7,
      PoseStack arg2_mb0cc1968033a6db7,
      MultiBufferSource arg3_mb0cc1968033a6db7,
      int arg4_mb0cc1968033a6db7
   ) {
      arg2_mb0cc1968033a6db7.pushPose();
      if (arg0_mb0cc1968033a6db7.scoreText != null) {
         super.renderNameTag(arg0_mb0cc1968033a6db7, arg0_mb0cc1968033a6db7.scoreText, arg2_mb0cc1968033a6db7, arg3_mb0cc1968033a6db7, arg4_mb0cc1968033a6db7);
         arg2_mb0cc1968033a6db7.translate(0.0F, 0.25875F, 0.0F);
      }

      super.renderNameTag(arg0_mb0cc1968033a6db7, arg1_mb0cc1968033a6db7, arg2_mb0cc1968033a6db7, arg3_mb0cc1968033a6db7, arg4_mb0cc1968033a6db7);
      arg2_mb0cc1968033a6db7.popPose();
   }

   protected boolean shouldRenderLayers(PlayerRenderState arg0_mf6f990444e8145d5) {
      return !arg0_mf6f990444e8145d5.isSpectator;
   }

   public Vec3 getRenderOffset(PlayerRenderState arg0_m8e376eb8e4477217) {
      Vec3 local2_1_m8e376eb8e4477217 = super.getRenderOffset(arg0_m8e376eb8e4477217);
      return arg0_m8e376eb8e4477217.isCrouching
         ? local2_1_m8e376eb8e4477217.add(0.0, arg0_m8e376eb8e4477217.scale * -2.0F / 16.0, 0.0)
         : local2_1_m8e376eb8e4477217;
   }
}
