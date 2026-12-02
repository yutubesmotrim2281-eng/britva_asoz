package net.minecraft.client.renderer;

import britva.client.BritvaClient;
import britva.client.event.impl.HandRenderEvent;
import britva.client.module.impl.render.Animations;
import britva.client.util.rotation.CameraRotationHandler;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import com.mojang.math.Axis;
import sg.ShaderPackManager;
import sg.HandPoseEditorRenderer;

@OnlyIn(Dist.CLIENT)
public class ItemInHandRenderer {
   private static final RenderType MAP_BACKGROUND = RenderType.text(ResourceLocation.withDefaultNamespace("textures/map/map_background.png"));
   private static final RenderType MAP_BACKGROUND_CHECKERBOARD = RenderType.text(
      ResourceLocation.withDefaultNamespace("textures/map/map_background_checkerboard.png")
   );
   private static final float ITEM_SWING_X_POS_SCALE = -0.4F;
   private static final float ITEM_SWING_Y_POS_SCALE = 0.2F;
   private static final float ITEM_SWING_Z_POS_SCALE = -0.2F;
   private static final float ITEM_HEIGHT_SCALE = -0.6F;
   private static final float ITEM_POS_X = 0.56F;
   private static final float ITEM_POS_Y = -0.52F;
   private static final float ITEM_POS_Z = -0.72F;
   private static final float ITEM_PRESWING_ROT_Y = 45.0F;
   private static final float ITEM_SWING_X_ROT_AMOUNT = -80.0F;
   private static final float ITEM_SWING_Y_ROT_AMOUNT = -20.0F;
   private static final float ITEM_SWING_Z_ROT_AMOUNT = -20.0F;
   private static final float EAT_JIGGLE_X_ROT_AMOUNT = 10.0F;
   private static final float EAT_JIGGLE_Y_ROT_AMOUNT = 90.0F;
   private static final float EAT_JIGGLE_Z_ROT_AMOUNT = 30.0F;
   private static final float EAT_JIGGLE_X_POS_SCALE = 0.6F;
   private static final float EAT_JIGGLE_Y_POS_SCALE = -0.5F;
   private static final float EAT_JIGGLE_Z_POS_SCALE = 0.0F;
   private static final double EAT_JIGGLE_EXPONENT = 27.0;
   private static final float EAT_EXTRA_JIGGLE_CUTOFF = 0.8F;
   private static final float EAT_EXTRA_JIGGLE_SCALE = 0.1F;
   private static final float ARM_SWING_X_POS_SCALE = -0.3F;
   private static final float ARM_SWING_Y_POS_SCALE = 0.4F;
   private static final float ARM_SWING_Z_POS_SCALE = -0.4F;
   private static final float ARM_SWING_Y_ROT_AMOUNT = 70.0F;
   private static final float ARM_SWING_Z_ROT_AMOUNT = -20.0F;
   private static final float ARM_HEIGHT_SCALE = -0.6F;
   private static final float ARM_POS_SCALE = 0.8F;
   private static final float ARM_POS_X = 0.8F;
   private static final float ARM_POS_Y = -0.75F;
   private static final float ARM_POS_Z = -0.9F;
   private static final float ARM_PRESWING_ROT_Y = 45.0F;
   private static final float ARM_PREROTATION_X_OFFSET = -1.0F;
   private static final float ARM_PREROTATION_Y_OFFSET = 3.6F;
   private static final float ARM_PREROTATION_Z_OFFSET = 3.5F;
   private static final float ARM_POSTROTATION_X_OFFSET = 5.6F;
   private static final int ARM_ROT_X = 200;
   private static final int ARM_ROT_Y = -135;
   private static final int ARM_ROT_Z = 120;
   private static final float MAP_SWING_X_POS_SCALE = -0.4F;
   private static final float MAP_SWING_Z_POS_SCALE = -0.2F;
   private static final float MAP_HANDS_POS_X = 0.0F;
   private static final float MAP_HANDS_POS_Y = 0.04F;
   private static final float MAP_HANDS_POS_Z = -0.72F;
   private static final float MAP_HANDS_HEIGHT_SCALE = -1.2F;
   private static final float MAP_HANDS_TILT_SCALE = -0.5F;
   private static final float MAP_PLAYER_PITCH_SCALE = 45.0F;
   private static final float MAP_HANDS_Z_ROT_AMOUNT = -85.0F;
   private static final float MAPHAND_X_ROT_AMOUNT = 45.0F;
   private static final float MAPHAND_Y_ROT_AMOUNT = 92.0F;
   private static final float MAPHAND_Z_ROT_AMOUNT = -41.0F;
   private static final float MAP_HAND_X_POS = 0.3F;
   private static final float MAP_HAND_Y_POS = -1.1F;
   private static final float MAP_HAND_Z_POS = 0.45F;
   private static final float MAP_SWING_X_ROT_AMOUNT = 20.0F;
   private static final float MAP_PRE_ROT_SCALE = 0.38F;
   private static final float MAP_GLOBAL_X_POS = -0.5F;
   private static final float MAP_GLOBAL_Y_POS = -0.5F;
   private static final float MAP_GLOBAL_Z_POS = 0.0F;
   private static final float MAP_FINAL_SCALE = 0.0078125F;
   private static final int MAP_BORDER = 7;
   private static final int MAP_HEIGHT = 128;
   private static final int MAP_WIDTH = 128;
   private static final float BOW_CHARGE_X_POS_SCALE = 0.0F;
   private static final float BOW_CHARGE_Y_POS_SCALE = 0.0F;
   private static final float BOW_CHARGE_Z_POS_SCALE = 0.04F;
   private static final float BOW_CHARGE_SHAKE_X_SCALE = 0.0F;
   private static final float BOW_CHARGE_SHAKE_Y_SCALE = 0.004F;
   private static final float BOW_CHARGE_SHAKE_Z_SCALE = 0.0F;
   private static final float BOW_CHARGE_Z_SCALE = 0.2F;
   private static final float BOW_MIN_SHAKE_CHARGE = 0.1F;
   private final Minecraft minecraft;
   private final MapRenderState mapRenderState = new MapRenderState();
   private ItemStack mainHandItem = ItemStack.EMPTY;
   private ItemStack offHandItem = ItemStack.EMPTY;
   private float mainHandHeight;
   private float oMainHandHeight;
   private float offHandHeight;
   private float oOffHandHeight;
   private final EntityRenderDispatcher entityRenderDispatcher;
   private final ItemRenderer itemRenderer;
   private final ItemModelResolver itemModelResolver;

   public ItemInHandRenderer(
      Minecraft arg0_mc298585d37222b4d,
      EntityRenderDispatcher arg1_mc298585d37222b4d,
      ItemRenderer arg2_mc298585d37222b4d,
      ItemModelResolver arg3_mc298585d37222b4d
   ) {
      this.minecraft = arg0_mc298585d37222b4d;
      this.entityRenderDispatcher = arg1_mc298585d37222b4d;
      this.itemRenderer = arg2_mc298585d37222b4d;
      this.itemModelResolver = arg3_mc298585d37222b4d;
   }

   private boolean shouldInstantlyReplaceVisibleItem(ItemStack arg0_mb0d8bf824d17d19e, ItemStack arg1_mb0d8bf824d17d19e) {
      return ItemStack.matches(arg0_mb0d8bf824d17d19e, arg1_mb0d8bf824d17d19e) ? true : !this.itemModelResolver.shouldPlaySwapAnimation(arg1_mb0d8bf824d17d19e);
   }

   public void renderItem(
      LivingEntity arg0_m5540d25c684dc567,
      ItemStack arg1_m5540d25c684dc567,
      ItemDisplayContext arg2_m5540d25c684dc567,
      boolean arg3_m5540d25c684dc567,
      PoseStack arg4_m5540d25c684dc567,
      MultiBufferSource arg5_m5540d25c684dc567,
      int arg6_m5540d25c684dc567
   ) {
      if (!arg1_m5540d25c684dc567.isEmpty()) {
         this.itemRenderer
            .renderStatic(
               arg0_m5540d25c684dc567,
               arg1_m5540d25c684dc567,
               arg2_m5540d25c684dc567,
               arg3_m5540d25c684dc567,
               arg4_m5540d25c684dc567,
               arg5_m5540d25c684dc567,
               arg0_m5540d25c684dc567.level(),
               arg6_m5540d25c684dc567,
               OverlayTexture.NO_OVERLAY,
               arg0_m5540d25c684dc567.getId() + arg2_m5540d25c684dc567.ordinal()
            );
      }
   }

   private void renderTwoHandedMap(
      PoseStack arg0_mb99e0ac9be9504d8,
      MultiBufferSource arg1_mb99e0ac9be9504d8,
      int arg2_mb99e0ac9be9504d8,
      float arg3_mb99e0ac9be9504d8,
      float arg4_mb99e0ac9be9504d8,
      float arg5_mb99e0ac9be9504d8
   ) {
      float local7_1_mb99e0ac9be9504d8 = Mth.sqrt(arg5_mb99e0ac9be9504d8);
      float local8_2_mb99e0ac9be9504d8 = -0.2F * Mth.sin(arg5_mb99e0ac9be9504d8 * (float) Math.PI);
      float local9_3_mb99e0ac9be9504d8 = -0.4F * Mth.sin(local7_1_mb99e0ac9be9504d8 * (float) Math.PI);
      arg0_mb99e0ac9be9504d8.translate(0.0F, -local8_2_mb99e0ac9be9504d8 / 2.0F, local9_3_mb99e0ac9be9504d8);
      float local10_4_mb99e0ac9be9504d8 = this.calculateMapTilt(arg3_mb99e0ac9be9504d8);
      arg0_mb99e0ac9be9504d8.translate(0.0F, 0.04F + arg4_mb99e0ac9be9504d8 * -1.2F + local10_4_mb99e0ac9be9504d8 * -0.5F, -0.72F);
      arg0_mb99e0ac9be9504d8.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local10_4_mb99e0ac9be9504d8 * -85.0F));
      if (!this.minecraft.player.isInvisible()) {
         arg0_mb99e0ac9be9504d8.pushPose();
         arg0_mb99e0ac9be9504d8.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
         this.renderMapHand(arg0_mb99e0ac9be9504d8, arg1_mb99e0ac9be9504d8, arg2_mb99e0ac9be9504d8, HumanoidArm.RIGHT);
         this.renderMapHand(arg0_mb99e0ac9be9504d8, arg1_mb99e0ac9be9504d8, arg2_mb99e0ac9be9504d8, HumanoidArm.LEFT);
         arg0_mb99e0ac9be9504d8.popPose();
      }

      float local11_6_mb99e0ac9be9504d8 = Mth.sin(local7_1_mb99e0ac9be9504d8 * (float) Math.PI);
      arg0_mb99e0ac9be9504d8.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local11_6_mb99e0ac9be9504d8 * 20.0F));
      arg0_mb99e0ac9be9504d8.scale(2.0F, 2.0F, 2.0F);
      this.renderMap(arg0_mb99e0ac9be9504d8, arg1_mb99e0ac9be9504d8, arg2_mb99e0ac9be9504d8, this.mainHandItem);
   }

   private void renderOneHandedMap(
      PoseStack arg0_mad6d09595dcb148d,
      MultiBufferSource arg1_mad6d09595dcb148d,
      int arg2_mad6d09595dcb148d,
      float arg3_mad6d09595dcb148d,
      HumanoidArm arg4_mad6d09595dcb148d,
      float arg5_mad6d09595dcb148d,
      ItemStack arg6_mad6d09595dcb148d
   ) {
      float local8_3_mad6d09595dcb148d = arg4_mad6d09595dcb148d == HumanoidArm.RIGHT ? 1.0F : -1.0F;
      arg0_mad6d09595dcb148d.translate(local8_3_mad6d09595dcb148d * 0.125F, -0.125F, 0.0F);
      if (!this.minecraft.player.isInvisible()) {
         arg0_mad6d09595dcb148d.pushPose();
         arg0_mad6d09595dcb148d.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local8_3_mad6d09595dcb148d * 10.0F));
         this.renderPlayerArm(
            arg0_mad6d09595dcb148d, arg1_mad6d09595dcb148d, arg2_mad6d09595dcb148d, arg3_mad6d09595dcb148d, arg5_mad6d09595dcb148d, arg4_mad6d09595dcb148d
         );
         arg0_mad6d09595dcb148d.popPose();
      }

      arg0_mad6d09595dcb148d.pushPose();
      arg0_mad6d09595dcb148d.translate(local8_3_mad6d09595dcb148d * 0.51F, -0.08F + arg3_mad6d09595dcb148d * -1.2F, -0.75F);
      float local9_5_mad6d09595dcb148d = Mth.sqrt(arg5_mad6d09595dcb148d);
      float local10_6_mad6d09595dcb148d = Mth.sin(local9_5_mad6d09595dcb148d * (float) Math.PI);
      float local11_7_mad6d09595dcb148d = -0.5F * local10_6_mad6d09595dcb148d;
      float local12_8_mad6d09595dcb148d = 0.4F * Mth.sin(local9_5_mad6d09595dcb148d * (float) (Math.PI * 2));
      float local13_9_mad6d09595dcb148d = -0.3F * Mth.sin(arg5_mad6d09595dcb148d * (float) Math.PI);
      arg0_mad6d09595dcb148d.translate(
         local8_3_mad6d09595dcb148d * local11_7_mad6d09595dcb148d,
         local12_8_mad6d09595dcb148d - 0.3F * local10_6_mad6d09595dcb148d,
         local13_9_mad6d09595dcb148d
      );
      arg0_mad6d09595dcb148d.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local10_6_mad6d09595dcb148d * -45.0F));
      arg0_mad6d09595dcb148d.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local8_3_mad6d09595dcb148d * local10_6_mad6d09595dcb148d * -30.0F));
      this.renderMap(arg0_mad6d09595dcb148d, arg1_mad6d09595dcb148d, arg2_mad6d09595dcb148d, arg6_mad6d09595dcb148d);
      arg0_mad6d09595dcb148d.popPose();
   }

   private void applyBrushTransform(
      PoseStack arg0_mccd2b6dc99c6d377,
      float arg1_mccd2b6dc99c6d377,
      HumanoidArm arg2_mccd2b6dc99c6d377,
      ItemStack arg3_mccd2b6dc99c6d377,
      Player arg4_mccd2b6dc99c6d377,
      float arg5_mccd2b6dc99c6d377
   ) {
      this.applyItemArmTransform(arg0_mccd2b6dc99c6d377, arg2_mccd2b6dc99c6d377, arg5_mccd2b6dc99c6d377);
      float local7_1_mccd2b6dc99c6d377 = arg4_mccd2b6dc99c6d377.getUseItemRemainingTicks() % 10;
      float local8_2_mccd2b6dc99c6d377 = local7_1_mccd2b6dc99c6d377 - arg1_mccd2b6dc99c6d377 + 1.0F;
      float local9_3_mccd2b6dc99c6d377 = 1.0F - local8_2_mccd2b6dc99c6d377 / 10.0F;
      float local10_4_mccd2b6dc99c6d377 = -90.0F;
      float local11_5_mccd2b6dc99c6d377 = 60.0F;
      float local12_6_mccd2b6dc99c6d377 = 150.0F;
      float local13_7_mccd2b6dc99c6d377 = -15.0F;
      int local14_8_mccd2b6dc99c6d377 = 2;
      float local15_9_mccd2b6dc99c6d377 = -15.0F + 75.0F * Mth.cos(local9_3_mccd2b6dc99c6d377 * 2.0F * (float) Math.PI);
      if (arg2_mccd2b6dc99c6d377 != HumanoidArm.RIGHT) {
         arg0_mccd2b6dc99c6d377.translate(0.1, 0.83, 0.35);
         arg0_mccd2b6dc99c6d377.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-80.0F));
         arg0_mccd2b6dc99c6d377.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-90.0F));
         arg0_mccd2b6dc99c6d377.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local15_9_mccd2b6dc99c6d377));
         arg0_mccd2b6dc99c6d377.translate(-0.3, 0.22, 0.35);
      } else {
         arg0_mccd2b6dc99c6d377.translate(-0.25, 0.22, 0.35);
         arg0_mccd2b6dc99c6d377.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-80.0F));
         arg0_mccd2b6dc99c6d377.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
         arg0_mccd2b6dc99c6d377.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(0.0F));
         arg0_mccd2b6dc99c6d377.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local15_9_mccd2b6dc99c6d377));
      }
   }

   private static ItemInHandRenderer.HandRenderSelection selectionUsingItemWhileHoldingBowLike(LocalPlayer arg0_m63707b2d17f9791d) {
      ItemStack local1_1_m63707b2d17f9791d = arg0_m63707b2d17f9791d.getUseItem();
      InteractionHand local2_2_m63707b2d17f9791d = arg0_m63707b2d17f9791d.getUsedItemHand();
      if (!local1_1_m63707b2d17f9791d.is(Items.BOW) && !local1_1_m63707b2d17f9791d.is(Items.CROSSBOW)) {
         return local2_2_m63707b2d17f9791d == InteractionHand.MAIN_HAND && isChargedCrossbow(arg0_m63707b2d17f9791d.getOffhandItem())
            ? ItemInHandRenderer.HandRenderSelection.RENDER_MAIN_HAND_ONLY
            : ItemInHandRenderer.HandRenderSelection.RENDER_BOTH_HANDS;
      } else {
         return ItemInHandRenderer.HandRenderSelection.onlyForHand(local2_2_m63707b2d17f9791d);
      }
   }

   private void swingArm(
      float arg0_m5234cfaa2a014789,
      float arg1_m5234cfaa2a014789,
      PoseStack arg2_m5234cfaa2a014789,
      int arg3_m5234cfaa2a014789,
      HumanoidArm arg4_m5234cfaa2a014789
   ) {
      float local6_1_m5234cfaa2a014789 = -0.4F * Mth.sin(Mth.sqrt(arg0_m5234cfaa2a014789) * (float) Math.PI);
      float local7_2_m5234cfaa2a014789 = 0.2F * Mth.sin(Mth.sqrt(arg0_m5234cfaa2a014789) * (float) (Math.PI * 2));
      float local8_3_m5234cfaa2a014789 = -0.2F * Mth.sin(arg0_m5234cfaa2a014789 * (float) Math.PI);
      arg2_m5234cfaa2a014789.translate(arg3_m5234cfaa2a014789 * local6_1_m5234cfaa2a014789, local7_2_m5234cfaa2a014789, local8_3_m5234cfaa2a014789);
      this.applyItemArmTransform(arg2_m5234cfaa2a014789, arg4_m5234cfaa2a014789, arg1_m5234cfaa2a014789);
      this.applyItemArmAttackTransform(arg2_m5234cfaa2a014789, arg4_m5234cfaa2a014789, arg0_m5234cfaa2a014789);
   }

   private float calculateMapTilt(float arg0_mc29cc5a821d4c725) {
      float local2_1_mc29cc5a821d4c725 = 1.0F - arg0_mc29cc5a821d4c725 / 45.0F + 0.1F;
      local2_1_mc29cc5a821d4c725 = Mth.clamp(local2_1_mc29cc5a821d4c725, 0.0F, 1.0F);
      return -Mth.cos(local2_1_mc29cc5a821d4c725 * (float) Math.PI) * 0.5F + 0.5F;
   }

   public ItemStack britvaOffItem() {
      return this.offHandItem;
   }

   private static boolean isChargedCrossbow(ItemStack arg0_m5ac5d09ee22123a9) {
      return arg0_m5ac5d09ee22123a9.is(Items.CROSSBOW) && CrossbowItem.isCharged(arg0_m5ac5d09ee22123a9);
   }

   private void renderMapHand(
      PoseStack arg0_m04cf62e76d17a23f, MultiBufferSource arg1_m04cf62e76d17a23f, int arg2_m04cf62e76d17a23f, HumanoidArm arg3_m04cf62e76d17a23f
   ) {
      PlayerRenderer local5_1_m04cf62e76d17a23f = (PlayerRenderer)this.entityRenderDispatcher.<AbstractClientPlayer>getRenderer(this.minecraft.player);
      arg0_m04cf62e76d17a23f.pushPose();
      float local6_4_m04cf62e76d17a23f = arg3_m04cf62e76d17a23f == HumanoidArm.RIGHT ? 1.0F : -1.0F;
      arg0_m04cf62e76d17a23f.mulPose(com.mojang.math.Axis.YP.rotationDegrees(92.0F));
      arg0_m04cf62e76d17a23f.mulPose(com.mojang.math.Axis.XP.rotationDegrees(45.0F));
      arg0_m04cf62e76d17a23f.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local6_4_m04cf62e76d17a23f * -41.0F));
      arg0_m04cf62e76d17a23f.translate(local6_4_m04cf62e76d17a23f * 0.3F, -1.1F, 0.45F);
      ResourceLocation local7_5_m04cf62e76d17a23f = this.minecraft.player.getSkin().texture();
      if (arg3_m04cf62e76d17a23f == HumanoidArm.RIGHT) {
         local5_1_m04cf62e76d17a23f.renderRightHand(
            arg0_m04cf62e76d17a23f,
            arg1_m04cf62e76d17a23f,
            arg2_m04cf62e76d17a23f,
            local7_5_m04cf62e76d17a23f,
            this.minecraft.player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE)
         );
      } else {
         local5_1_m04cf62e76d17a23f.renderLeftHand(
            arg0_m04cf62e76d17a23f,
            arg1_m04cf62e76d17a23f,
            arg2_m04cf62e76d17a23f,
            local7_5_m04cf62e76d17a23f,
            this.minecraft.player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE)
         );
      }

      arg0_m04cf62e76d17a23f.popPose();
   }

   private void renderArmWithItem(
      AbstractClientPlayer arg0_ma3b261c4497eff58,
      float arg1_ma3b261c4497eff58,
      float arg2_ma3b261c4497eff58,
      InteractionHand arg3_ma3b261c4497eff58,
      float arg4_ma3b261c4497eff58,
      ItemStack arg5_ma3b261c4497eff58,
      float arg6_ma3b261c4497eff58,
      PoseStack arg7_ma3b261c4497eff58,
      MultiBufferSource arg8_ma3b261c4497eff58,
      int arg9_ma3b261c4497eff58
   ) {
      if (!sg.ShaderPackManager.shouldSkipHand(arg3_ma3b261c4497eff58)) {
         if (!arg0_ma3b261c4497eff58.isScoping()) {
            sg.ShaderPackManager.setRenderedItem(arg5_ma3b261c4497eff58, arg8_ma3b261c4497eff58);
            boolean local11_4_ma3b261c4497eff58 = arg3_ma3b261c4497eff58 == InteractionHand.MAIN_HAND;
            HumanoidArm local12_7_ma3b261c4497eff58 = local11_4_ma3b261c4497eff58
               ? arg0_ma3b261c4497eff58.getMainArm()
               : arg0_ma3b261c4497eff58.getMainArm().getOpposite();
            arg7_ma3b261c4497eff58.pushPose();
            HandRenderEvent local13_8_ma3b261c4497eff58 = new HandRenderEvent(
               arg7_ma3b261c4497eff58, arg3_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg4_ma3b261c4497eff58
            );
            BritvaClient.getInstance().getEventBus().post(local13_8_ma3b261c4497eff58);
            if (arg5_ma3b261c4497eff58.isEmpty()) {
               if (local11_4_ma3b261c4497eff58 && !arg0_ma3b261c4497eff58.isInvisible()) {
                  this.renderPlayerArm(
                     arg7_ma3b261c4497eff58,
                     arg8_ma3b261c4497eff58,
                     arg9_ma3b261c4497eff58,
                     arg6_ma3b261c4497eff58,
                     arg4_ma3b261c4497eff58,
                     local12_7_ma3b261c4497eff58
                  );
               }
            } else if (arg5_ma3b261c4497eff58.has(DataComponents.MAP_ID)) {
               if (local11_4_ma3b261c4497eff58 && this.offHandItem.isEmpty()) {
                  this.renderTwoHandedMap(
                     arg7_ma3b261c4497eff58,
                     arg8_ma3b261c4497eff58,
                     arg9_ma3b261c4497eff58,
                     arg2_ma3b261c4497eff58,
                     arg6_ma3b261c4497eff58,
                     arg4_ma3b261c4497eff58
                  );
               } else {
                  this.renderOneHandedMap(
                     arg7_ma3b261c4497eff58,
                     arg8_ma3b261c4497eff58,
                     arg9_ma3b261c4497eff58,
                     arg6_ma3b261c4497eff58,
                     local12_7_ma3b261c4497eff58,
                     arg4_ma3b261c4497eff58,
                     arg5_ma3b261c4497eff58
                  );
               }
            } else if (arg5_ma3b261c4497eff58.is(Items.CROSSBOW)) {
               boolean local14_12_ma3b261c4497eff58 = CrossbowItem.isCharged(arg5_ma3b261c4497eff58);
               boolean local15_15_ma3b261c4497eff58 = local12_7_ma3b261c4497eff58 == HumanoidArm.RIGHT;
               int local16_18_ma3b261c4497eff58 = local15_15_ma3b261c4497eff58 ? 1 : -1;
               if (arg0_ma3b261c4497eff58.isUsingItem()
                  && arg0_ma3b261c4497eff58.getUseItemRemainingTicks() > 0
                  && arg0_ma3b261c4497eff58.getUsedItemHand() == arg3_ma3b261c4497eff58) {
                  this.applyItemArmTransform(arg7_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg6_ma3b261c4497eff58);
                  arg7_ma3b261c4497eff58.translate(local16_18_ma3b261c4497eff58 * -0.4785682F, -0.094387F, 0.05731531F);
                  arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-11.935F));
                  arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local16_18_ma3b261c4497eff58 * 65.3F));
                  arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local16_18_ma3b261c4497eff58 * -9.785F));
                  float local17_19_ma3b261c4497eff58 = arg5_ma3b261c4497eff58.getUseDuration(arg0_ma3b261c4497eff58)
                     - (arg0_ma3b261c4497eff58.getUseItemRemainingTicks() - arg1_ma3b261c4497eff58 + 1.0F);
                  float local18_20_ma3b261c4497eff58 = local17_19_ma3b261c4497eff58
                     / CrossbowItem.getChargeDuration(arg5_ma3b261c4497eff58, arg0_ma3b261c4497eff58);
                  if (local18_20_ma3b261c4497eff58 > 1.0F) {
                     local18_20_ma3b261c4497eff58 = 1.0F;
                  }

                  if (local18_20_ma3b261c4497eff58 > 0.1F) {
                     float local19_22_ma3b261c4497eff58 = Mth.sin((local17_19_ma3b261c4497eff58 - 0.1F) * 1.3F);
                     float local20_23_ma3b261c4497eff58 = local18_20_ma3b261c4497eff58 - 0.1F;
                     float local21_24_ma3b261c4497eff58 = local19_22_ma3b261c4497eff58 * local20_23_ma3b261c4497eff58;
                     arg7_ma3b261c4497eff58.translate(
                        local21_24_ma3b261c4497eff58 * 0.0F, local21_24_ma3b261c4497eff58 * 0.004F, local21_24_ma3b261c4497eff58 * 0.0F
                     );
                  }

                  arg7_ma3b261c4497eff58.translate(
                     local18_20_ma3b261c4497eff58 * 0.0F, local18_20_ma3b261c4497eff58 * 0.0F, local18_20_ma3b261c4497eff58 * 0.04F
                  );
                  arg7_ma3b261c4497eff58.scale(1.0F, 1.0F, 1.0F + local18_20_ma3b261c4497eff58 * 0.2F);
                  arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YN.rotationDegrees(local16_18_ma3b261c4497eff58 * 45.0F));
               } else {
                  this.swingArm(
                     arg4_ma3b261c4497eff58, arg6_ma3b261c4497eff58, arg7_ma3b261c4497eff58, local16_18_ma3b261c4497eff58, local12_7_ma3b261c4497eff58
                  );
                  if (local14_12_ma3b261c4497eff58 && arg4_ma3b261c4497eff58 < 0.001F && local11_4_ma3b261c4497eff58) {
                     arg7_ma3b261c4497eff58.translate(local16_18_ma3b261c4497eff58 * -0.641864F, 0.0F, 0.0F);
                     arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local16_18_ma3b261c4497eff58 * 10.0F));
                  }
               }

               this.renderItem(
                  arg0_ma3b261c4497eff58,
                  arg5_ma3b261c4497eff58,
                  local15_15_ma3b261c4497eff58 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                  !local15_15_ma3b261c4497eff58,
                  arg7_ma3b261c4497eff58,
                  arg8_ma3b261c4497eff58,
                  arg9_ma3b261c4497eff58
               );
            } else {
               boolean local14_37_ma3b261c4497eff58 = local12_7_ma3b261c4497eff58 == HumanoidArm.RIGHT;
               int local15_40_ma3b261c4497eff58 = local14_37_ma3b261c4497eff58 ? 1 : -1;
               if (arg0_ma3b261c4497eff58.isUsingItem()
                  && arg0_ma3b261c4497eff58.getUseItemRemainingTicks() > 0
                  && arg0_ma3b261c4497eff58.getUsedItemHand() == arg3_ma3b261c4497eff58) {
                  switch (arg5_ma3b261c4497eff58.getUseAnimation()) {
                     case NONE:
                        this.applyItemArmTransform(arg7_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg6_ma3b261c4497eff58);
                        break;
                     case EAT:
                     case DRINK:
                        this.applyEatTransform(
                           arg7_ma3b261c4497eff58, arg1_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg5_ma3b261c4497eff58, arg0_ma3b261c4497eff58
                        );
                        this.applyItemArmTransform(arg7_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg6_ma3b261c4497eff58);
                        break;
                     case BLOCK:
                        this.applyItemArmTransform(arg7_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg6_ma3b261c4497eff58);
                        if (!(arg5_ma3b261c4497eff58.getItem() instanceof ShieldItem)) {
                           arg7_ma3b261c4497eff58.translate(local15_40_ma3b261c4497eff58 * -0.14142136F, 0.08F, 0.14142136F);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-102.25F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local15_40_ma3b261c4497eff58 * 13.365F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local15_40_ma3b261c4497eff58 * 78.05F));
                        }
                        break;
                     case BOW:
                        this.applyItemArmTransform(arg7_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg6_ma3b261c4497eff58);
                        arg7_ma3b261c4497eff58.translate(local15_40_ma3b261c4497eff58 * -0.2785682F, 0.18344387F, 0.15731531F);
                        arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-13.935F));
                        arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local15_40_ma3b261c4497eff58 * 35.3F));
                        arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local15_40_ma3b261c4497eff58 * -9.785F));
                        float local16_45_ma3b261c4497eff58 = arg5_ma3b261c4497eff58.getUseDuration(arg0_ma3b261c4497eff58)
                           - (arg0_ma3b261c4497eff58.getUseItemRemainingTicks() - arg1_ma3b261c4497eff58 + 1.0F);
                        float local17_46_ma3b261c4497eff58 = local16_45_ma3b261c4497eff58 / 20.0F;
                        local17_46_ma3b261c4497eff58 = (local17_46_ma3b261c4497eff58 * local17_46_ma3b261c4497eff58 + local17_46_ma3b261c4497eff58 * 2.0F)
                           / 3.0F;
                        if (local17_46_ma3b261c4497eff58 > 1.0F) {
                           local17_46_ma3b261c4497eff58 = 1.0F;
                        }

                        if (local17_46_ma3b261c4497eff58 > 0.1F) {
                           float local18_48_ma3b261c4497eff58 = Mth.sin((local16_45_ma3b261c4497eff58 - 0.1F) * 1.3F);
                           float local19_49_ma3b261c4497eff58 = local17_46_ma3b261c4497eff58 - 0.1F;
                           float local20_50_ma3b261c4497eff58 = local18_48_ma3b261c4497eff58 * local19_49_ma3b261c4497eff58;
                           arg7_ma3b261c4497eff58.translate(
                              local20_50_ma3b261c4497eff58 * 0.0F, local20_50_ma3b261c4497eff58 * 0.004F, local20_50_ma3b261c4497eff58 * 0.0F
                           );
                        }

                        arg7_ma3b261c4497eff58.translate(
                           local17_46_ma3b261c4497eff58 * 0.0F, local17_46_ma3b261c4497eff58 * 0.0F, local17_46_ma3b261c4497eff58 * 0.04F
                        );
                        arg7_ma3b261c4497eff58.scale(1.0F, 1.0F, 1.0F + local17_46_ma3b261c4497eff58 * 0.2F);
                        arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YN.rotationDegrees(local15_40_ma3b261c4497eff58 * 45.0F));
                        break;
                     case SPEAR:
                        this.applyItemArmTransform(arg7_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg6_ma3b261c4497eff58);
                        arg7_ma3b261c4497eff58.translate(local15_40_ma3b261c4497eff58 * -0.5F, 0.7F, 0.1F);
                        arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-55.0F));
                        arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local15_40_ma3b261c4497eff58 * 35.3F));
                        arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local15_40_ma3b261c4497eff58 * -9.785F));
                        float local18_53_ma3b261c4497eff58 = arg5_ma3b261c4497eff58.getUseDuration(arg0_ma3b261c4497eff58)
                           - (arg0_ma3b261c4497eff58.getUseItemRemainingTicks() - arg1_ma3b261c4497eff58 + 1.0F);
                        float local19_54_ma3b261c4497eff58 = local18_53_ma3b261c4497eff58 / 10.0F;
                        if (local19_54_ma3b261c4497eff58 > 1.0F) {
                           local19_54_ma3b261c4497eff58 = 1.0F;
                        }

                        if (local19_54_ma3b261c4497eff58 > 0.1F) {
                           float local20_56_ma3b261c4497eff58 = Mth.sin((local18_53_ma3b261c4497eff58 - 0.1F) * 1.3F);
                           float local21_57_ma3b261c4497eff58 = local19_54_ma3b261c4497eff58 - 0.1F;
                           float local22_58_ma3b261c4497eff58 = local20_56_ma3b261c4497eff58 * local21_57_ma3b261c4497eff58;
                           arg7_ma3b261c4497eff58.translate(
                              local22_58_ma3b261c4497eff58 * 0.0F, local22_58_ma3b261c4497eff58 * 0.004F, local22_58_ma3b261c4497eff58 * 0.0F
                           );
                        }

                        arg7_ma3b261c4497eff58.translate(0.0F, 0.0F, local19_54_ma3b261c4497eff58 * 0.2F);
                        arg7_ma3b261c4497eff58.scale(1.0F, 1.0F, 1.0F + local19_54_ma3b261c4497eff58 * 0.2F);
                        arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YN.rotationDegrees(local15_40_ma3b261c4497eff58 * 45.0F));
                        break;
                     case BRUSH:
                        this.applyBrushTransform(
                           arg7_ma3b261c4497eff58,
                           arg1_ma3b261c4497eff58,
                           local12_7_ma3b261c4497eff58,
                           arg5_ma3b261c4497eff58,
                           arg0_ma3b261c4497eff58,
                           arg6_ma3b261c4497eff58
                        );
                        break;
                     case BUNDLE:
                        this.swingArm(
                           arg4_ma3b261c4497eff58, arg6_ma3b261c4497eff58, arg7_ma3b261c4497eff58, local15_40_ma3b261c4497eff58, local12_7_ma3b261c4497eff58
                        );
                  }
               } else if (arg0_ma3b261c4497eff58.isAutoSpinAttack()) {
                  this.applyItemArmTransform(arg7_ma3b261c4497eff58, local12_7_ma3b261c4497eff58, arg6_ma3b261c4497eff58);
                  arg7_ma3b261c4497eff58.translate(local15_40_ma3b261c4497eff58 * -0.4F, 0.8F, 0.3F);
                  arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local15_40_ma3b261c4497eff58 * 65.0F));
                  arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local15_40_ma3b261c4497eff58 * -85.0F));
               } else {
                  Animations local16_65_ma3b261c4497eff58 = Animations.INSTANCE.get();
                  if (local16_65_ma3b261c4497eff58.isEnabled()
                     && arg3_ma3b261c4497eff58 == InteractionHand.MAIN_HAND
                     && local12_7_ma3b261c4497eff58 == HumanoidArm.RIGHT
                     && this.mainHandItem.getItem() != Items.SHIELD
                     && !local16_65_ma3b261c4497eff58.swingMode.getValue().equals("Без анимации")) {
                     String local17_66_ma3b261c4497eff58 = local16_65_ma3b261c4497eff58.swingMode.getValue();
                     float local18_67_ma3b261c4497eff58 = Mth.sin(arg4_ma3b261c4497eff58 * arg4_ma3b261c4497eff58 * (float) Math.PI);
                     float local19_68_ma3b261c4497eff58 = Mth.sin(Mth.sqrt(arg4_ma3b261c4497eff58) * (float) Math.PI);
                     float local20_69_ma3b261c4497eff58 = 0.5F;
                     float local21_70_ma3b261c4497eff58 = (float)(Math.sin(arg4_ma3b261c4497eff58 * Math.PI) * local20_69_ma3b261c4497eff58);
                     int local22_73_ma3b261c4497eff58 = local12_7_ma3b261c4497eff58 == HumanoidArm.RIGHT ? 1 : -1;
                     switch (local17_66_ma3b261c4497eff58) {
                        case "Swipe":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.32F, -0.72F);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(60.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-60.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * -5.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * -120.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-60.0F));
                           break;
                        case "Swipe Back":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.32F, -0.72F);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(60.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-60.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * -5.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * 120.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-60.0F));
                           break;
                        case "Smooth Old":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.32F, -0.72F);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(76.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 * -5.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XN.rotationDegrees(local19_68_ma3b261c4497eff58 * -100.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * -155.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-100.0F));
                           break;
                        case "Smooth New":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.52F, -0.72F);
                           arg7_ma3b261c4497eff58.translate(0.0, 0.1, 0.0);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * -80.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local19_68_ma3b261c4497eff58 * 45.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 * 15.0F));
                           arg7_ma3b261c4497eff58.translate(0.0, -0.1, 0.0);
                           break;
                        case "Slap":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.52F, -0.72F);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XN.rotationDegrees(local19_68_ma3b261c4497eff58 * 55.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * 2.0F * -60.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 * 60.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * 55.0F));
                           break;
                        case "NewEra":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.32F, -0.72F);
                           arg7_ma3b261c4497eff58.translate(0.5, -0.1, 0.0);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * -45.0F));
                           arg7_ma3b261c4497eff58.translate(-0.5, 0.1, 0.0);
                           arg7_ma3b261c4497eff58.translate(0.5, -0.1, 0.0);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 * -20.0F));
                           arg7_ma3b261c4497eff58.translate(-0.5, 0.1, 0.0);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(50.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(50.0F));
                           break;
                        case "Knife":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.8F, -0.52F, -1.2F);
                           arg7_ma3b261c4497eff58.translate(0.0, 0.0, -1.5 * local19_68_ma3b261c4497eff58 * 1.0);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(0.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZN.rotationDegrees(0.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-100.0F));
                           break;
                        case "Lower Power":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.32F, -0.72F);
                           arg7_ma3b261c4497eff58.translate(
                              -local21_70_ma3b261c4497eff58 * local21_70_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58, 0.0F, 0.0F
                           );
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(61.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local19_68_ma3b261c4497eff58));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * -5.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * -30.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-60.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local21_70_ma3b261c4497eff58 * -60.0F));
                           break;
                        case "Pinch":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.32F, -0.72F);
                           arg7_ma3b261c4497eff58.translate(0.0, 0.0, -1.5 * local19_68_ma3b261c4497eff58 / 5.0);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(80.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZN.rotationDegrees(45.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-55.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * 35.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-80.0F));
                           break;
                        case "Knock":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.32F, -0.72F);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 + 55.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-90.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local19_68_ma3b261c4497eff58 + 5.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YN.rotationDegrees(local19_68_ma3b261c4497eff58 * 35.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-135.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local18_67_ma3b261c4497eff58 + 15.0F));
                           break;
                        case "Surf":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.32F, -0.72F);
                           arg7_ma3b261c4497eff58.translate(0.0, 0.0, -1.5 * local19_68_ma3b261c4497eff58 / 5.0);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(80.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZN.rotationDegrees(45.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-30.0F));
                           arg7_ma3b261c4497eff58.translate(0.0, 0.0, -0.5 * local19_68_ma3b261c4497eff58);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XN.rotationDegrees(local19_68_ma3b261c4497eff58 * -100.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * -155.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90.0F));
                           break;
                        case "Destroy":
                           float local25_101_ma3b261c4497eff58 = local19_68_ma3b261c4497eff58 * 0.2F;
                           float local26_102_ma3b261c4497eff58 = -0.1F;
                           local25_101_ma3b261c4497eff58 += local26_102_ma3b261c4497eff58;
                           arg7_ma3b261c4497eff58.translate(0.5, -local25_101_ma3b261c4497eff58, -0.9F);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(170.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.ZN.rotationDegrees(15.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-55.0F));
                           arg7_ma3b261c4497eff58.pushPose();
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-55.0F));
                           arg7_ma3b261c4497eff58.popPose();
                           break;
                        case "Stab":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.42F, -0.72F);
                           arg7_ma3b261c4497eff58.translate(0.0, 0.0, -1.6 * local19_68_ma3b261c4497eff58);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(35.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * local18_67_ma3b261c4497eff58 * 20.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-85.0F));
                           break;
                        case "Tap":
                           arg7_ma3b261c4497eff58.translate(local22_73_ma3b261c4497eff58 * 0.56F, -0.52F, -0.72F);
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local19_68_ma3b261c4497eff58 * -35.0F));
                           arg7_ma3b261c4497eff58.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local19_68_ma3b261c4497eff58 * 8.0F));
                           break;
                        default:
                           this.swingArm(
                              arg4_ma3b261c4497eff58, arg6_ma3b261c4497eff58, arg7_ma3b261c4497eff58, local15_40_ma3b261c4497eff58, local12_7_ma3b261c4497eff58
                           );
                     }
                  } else {
                     this.swingArm(
                        arg4_ma3b261c4497eff58, arg6_ma3b261c4497eff58, arg7_ma3b261c4497eff58, local15_40_ma3b261c4497eff58, local12_7_ma3b261c4497eff58
                     );
                  }
               }

               this.renderItem(
                  arg0_ma3b261c4497eff58,
                  arg5_ma3b261c4497eff58,
                  local14_37_ma3b261c4497eff58 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                  !local14_37_ma3b261c4497eff58,
                  arg7_ma3b261c4497eff58,
                  arg8_ma3b261c4497eff58,
                  arg9_ma3b261c4497eff58
               );
            }

            arg7_ma3b261c4497eff58.popPose();
         }
      }
   }

   private void renderMap(
      PoseStack arg0_m103ba8b7f795f171, MultiBufferSource arg1_m103ba8b7f795f171, int arg2_m103ba8b7f795f171, ItemStack arg3_m103ba8b7f795f171
   ) {
      arg0_m103ba8b7f795f171.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
      arg0_m103ba8b7f795f171.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));
      arg0_m103ba8b7f795f171.scale(0.38F, 0.38F, 0.38F);
      arg0_m103ba8b7f795f171.translate(-0.5F, -0.5F, 0.0F);
      arg0_m103ba8b7f795f171.scale(0.0078125F, 0.0078125F, 0.0078125F);
      MapId local5_1_m103ba8b7f795f171 = arg3_m103ba8b7f795f171.get(DataComponents.MAP_ID);
      MapItemSavedData local6_2_m103ba8b7f795f171 = MapItem.getSavedData(local5_1_m103ba8b7f795f171, this.minecraft.level);
      VertexConsumer local7_5_m103ba8b7f795f171 = arg1_m103ba8b7f795f171.getBuffer(
         local6_2_m103ba8b7f795f171 == null ? MAP_BACKGROUND : MAP_BACKGROUND_CHECKERBOARD
      );
      Matrix4f local8_6_m103ba8b7f795f171 = arg0_m103ba8b7f795f171.last().pose();
      local7_5_m103ba8b7f795f171.addVertex(local8_6_m103ba8b7f795f171, -7.0F, 135.0F, 0.0F).setColor(-1).setUv(0.0F, 1.0F).setLight(arg2_m103ba8b7f795f171);
      local7_5_m103ba8b7f795f171.addVertex(local8_6_m103ba8b7f795f171, 135.0F, 135.0F, 0.0F).setColor(-1).setUv(1.0F, 1.0F).setLight(arg2_m103ba8b7f795f171);
      local7_5_m103ba8b7f795f171.addVertex(local8_6_m103ba8b7f795f171, 135.0F, -7.0F, 0.0F).setColor(-1).setUv(1.0F, 0.0F).setLight(arg2_m103ba8b7f795f171);
      local7_5_m103ba8b7f795f171.addVertex(local8_6_m103ba8b7f795f171, -7.0F, -7.0F, 0.0F).setColor(-1).setUv(0.0F, 0.0F).setLight(arg2_m103ba8b7f795f171);
      if (local6_2_m103ba8b7f795f171 != null) {
         MapRenderer local9_7_m103ba8b7f795f171 = this.minecraft.getMapRenderer();
         local9_7_m103ba8b7f795f171.extractRenderState(local5_1_m103ba8b7f795f171, local6_2_m103ba8b7f795f171, this.mapRenderState);
         local9_7_m103ba8b7f795f171.render(this.mapRenderState, arg0_m103ba8b7f795f171, arg1_m103ba8b7f795f171, false, arg2_m103ba8b7f795f171);
      }
   }

   private void applyItemArmAttackTransform(PoseStack arg0_mb2667d699a837950, HumanoidArm arg1_mb2667d699a837950, float arg2_mb2667d699a837950) {
      int local4_3_mb2667d699a837950 = arg1_mb2667d699a837950 == HumanoidArm.RIGHT ? 1 : -1;
      float local5_4_mb2667d699a837950 = Mth.sin(arg2_mb2667d699a837950 * arg2_mb2667d699a837950 * (float) Math.PI);
      arg0_mb2667d699a837950.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local4_3_mb2667d699a837950 * (45.0F + local5_4_mb2667d699a837950 * -20.0F)));
      float local6_5_mb2667d699a837950 = Mth.sin(Mth.sqrt(arg2_mb2667d699a837950) * (float) Math.PI);
      arg0_mb2667d699a837950.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local4_3_mb2667d699a837950 * local6_5_mb2667d699a837950 * -20.0F));
      arg0_mb2667d699a837950.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local6_5_mb2667d699a837950 * -80.0F));
      arg0_mb2667d699a837950.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local4_3_mb2667d699a837950 * -45.0F));
   }

   public void tick() {
      this.oMainHandHeight = this.mainHandHeight;
      this.oOffHandHeight = this.offHandHeight;
      LocalPlayer local1_1_m014e9eaf199064b7 = this.minecraft.player;
      ItemStack local2_2_m014e9eaf199064b7 = local1_1_m014e9eaf199064b7.getMainHandItem();
      ItemStack local3_3_m014e9eaf199064b7 = local1_1_m014e9eaf199064b7.getOffhandItem();
      if (this.shouldInstantlyReplaceVisibleItem(this.mainHandItem, local2_2_m014e9eaf199064b7)) {
         this.mainHandItem = local2_2_m014e9eaf199064b7;
      }

      if (this.shouldInstantlyReplaceVisibleItem(this.offHandItem, local3_3_m014e9eaf199064b7)) {
         this.offHandItem = local3_3_m014e9eaf199064b7;
      }

      if (local1_1_m014e9eaf199064b7.isHandsBusy()) {
         this.mainHandHeight = Mth.clamp(this.mainHandHeight - 0.4F, 0.0F, 1.0F);
         this.offHandHeight = Mth.clamp(this.offHandHeight - 0.4F, 0.0F, 1.0F);
      } else {
         float local4_7_m014e9eaf199064b7 = local1_1_m014e9eaf199064b7.getAttackStrengthScale(1.0F);
         float local5_10_m014e9eaf199064b7 = this.mainHandItem != local2_2_m014e9eaf199064b7
            ? 0.0F
            : local4_7_m014e9eaf199064b7 * local4_7_m014e9eaf199064b7 * local4_7_m014e9eaf199064b7;
         float local6_13_m014e9eaf199064b7 = this.offHandItem != local3_3_m014e9eaf199064b7 ? 0.0F : 1.0F;
         this.mainHandHeight = this.mainHandHeight + Mth.clamp(local5_10_m014e9eaf199064b7 - this.mainHandHeight, -0.4F, 0.4F);
         this.offHandHeight = this.offHandHeight + Mth.clamp(local6_13_m014e9eaf199064b7 - this.offHandHeight, -0.4F, 0.4F);
      }

      if (this.mainHandHeight < 0.1F) {
         this.mainHandItem = local2_2_m014e9eaf199064b7;
      }

      if (this.offHandHeight < 0.1F) {
         this.offHandItem = local3_3_m014e9eaf199064b7;
      }
   }

   @VisibleForTesting
   static ItemInHandRenderer.HandRenderSelection evaluateWhichHandsToRender(LocalPlayer arg0_m15ff748ca9400314) {
      ItemStack local1_1_m15ff748ca9400314 = arg0_m15ff748ca9400314.getMainHandItem();
      ItemStack local2_2_m15ff748ca9400314 = arg0_m15ff748ca9400314.getOffhandItem();
      boolean local3_6_m15ff748ca9400314 = local1_1_m15ff748ca9400314.is(Items.BOW) || local2_2_m15ff748ca9400314.is(Items.BOW);
      boolean local4_10_m15ff748ca9400314 = local1_1_m15ff748ca9400314.is(Items.CROSSBOW) || local2_2_m15ff748ca9400314.is(Items.CROSSBOW);
      if (!local3_6_m15ff748ca9400314 && !local4_10_m15ff748ca9400314) {
         return ItemInHandRenderer.HandRenderSelection.RENDER_BOTH_HANDS;
      } else if (arg0_m15ff748ca9400314.isUsingItem()) {
         return selectionUsingItemWhileHoldingBowLike(arg0_m15ff748ca9400314);
      } else {
         return isChargedCrossbow(local1_1_m15ff748ca9400314)
            ? ItemInHandRenderer.HandRenderSelection.RENDER_MAIN_HAND_ONLY
            : ItemInHandRenderer.HandRenderSelection.RENDER_BOTH_HANDS;
      }
   }

   private void applyEatTransform(
      PoseStack arg0_m01c1690326830b9d,
      float arg1_m01c1690326830b9d,
      HumanoidArm arg2_m01c1690326830b9d,
      ItemStack arg3_m01c1690326830b9d,
      Player arg4_m01c1690326830b9d
   ) {
      float local6_1_m01c1690326830b9d = arg4_m01c1690326830b9d.getUseItemRemainingTicks() - arg1_m01c1690326830b9d + 1.0F;
      float local7_2_m01c1690326830b9d = local6_1_m01c1690326830b9d / arg3_m01c1690326830b9d.getUseDuration(arg4_m01c1690326830b9d);
      if (local7_2_m01c1690326830b9d < 0.8F) {
         float local8_3_m01c1690326830b9d = Mth.abs(Mth.cos(local6_1_m01c1690326830b9d / 4.0F * (float) Math.PI) * 0.1F);
         arg0_m01c1690326830b9d.translate(0.0F, local8_3_m01c1690326830b9d, 0.0F);
      }

      float local8_5_m01c1690326830b9d = 1.0F - (float)Math.pow(local7_2_m01c1690326830b9d, 27.0);
      int local9_8_m01c1690326830b9d = arg2_m01c1690326830b9d == HumanoidArm.RIGHT ? 1 : -1;
      arg0_m01c1690326830b9d.translate(
         local8_5_m01c1690326830b9d * 0.6F * local9_8_m01c1690326830b9d, local8_5_m01c1690326830b9d * -0.5F, local8_5_m01c1690326830b9d * 0.0F
      );
      arg0_m01c1690326830b9d.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local9_8_m01c1690326830b9d * local8_5_m01c1690326830b9d * 90.0F));
      arg0_m01c1690326830b9d.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local8_5_m01c1690326830b9d * 10.0F));
      arg0_m01c1690326830b9d.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local9_8_m01c1690326830b9d * local8_5_m01c1690326830b9d * 30.0F));
   }

   public void renderHandsWithItems(
      float arg0_mb09f3f6e3137e1c8,
      PoseStack arg1_mb09f3f6e3137e1c8,
      MultiBufferSource arg2_mb09f3f6e3137e1c8,
      LocalPlayer arg3_mb09f3f6e3137e1c8,
      int arg4_mb09f3f6e3137e1c8
   ) {
      float local6_1_mb09f3f6e3137e1c8 = arg3_mb09f3f6e3137e1c8.getAttackAnim(arg0_mb09f3f6e3137e1c8);
      InteractionHand local7_2_mb09f3f6e3137e1c8 = MoreObjects.firstNonNull(arg3_mb09f3f6e3137e1c8.swingingArm, InteractionHand.MAIN_HAND);
      float local8_3_mb09f3f6e3137e1c8 = arg3_mb09f3f6e3137e1c8.getXRot(arg0_mb09f3f6e3137e1c8);
      ItemInHandRenderer.HandRenderSelection local9_4_mb09f3f6e3137e1c8 = evaluateWhichHandsToRender(arg3_mb09f3f6e3137e1c8);
      float local10_5_mb09f3f6e3137e1c8 = Mth.lerp(arg0_mb09f3f6e3137e1c8, arg3_mb09f3f6e3137e1c8.xBobO, arg3_mb09f3f6e3137e1c8.xBob);
      float local11_6_mb09f3f6e3137e1c8 = Mth.lerp(arg0_mb09f3f6e3137e1c8, arg3_mb09f3f6e3137e1c8.yBobO, arg3_mb09f3f6e3137e1c8.yBob);
      if (CameraRotationHandler.hasOwners()) {
         Minecraft local12_7_mb09f3f6e3137e1c8 = Minecraft.getInstance();
         arg1_mb09f3f6e3137e1c8.mulPose(
            com.mojang.math.Axis.XP.rotationDegrees((local12_7_mb09f3f6e3137e1c8.gameRenderer.getMainCamera().getXRot() - local10_5_mb09f3f6e3137e1c8) * 0.1F)
         );
         arg1_mb09f3f6e3137e1c8.mulPose(
            com.mojang.math.Axis.YP.rotationDegrees((local12_7_mb09f3f6e3137e1c8.gameRenderer.getMainCamera().getYRot() - local11_6_mb09f3f6e3137e1c8) * 0.1F)
         );
      } else {
         arg1_mb09f3f6e3137e1c8.mulPose(com.mojang.math.Axis.XP.rotationDegrees((arg3_mb09f3f6e3137e1c8.getViewXRot(arg0_mb09f3f6e3137e1c8) - local10_5_mb09f3f6e3137e1c8) * 0.1F));
         arg1_mb09f3f6e3137e1c8.mulPose(com.mojang.math.Axis.YP.rotationDegrees((arg3_mb09f3f6e3137e1c8.getViewYRot(arg0_mb09f3f6e3137e1c8) - local11_6_mb09f3f6e3137e1c8) * 0.1F));
      }

      if (local9_4_mb09f3f6e3137e1c8.renderMainHand) {
         float local12_13_mb09f3f6e3137e1c8 = local7_2_mb09f3f6e3137e1c8 == InteractionHand.MAIN_HAND ? local6_1_mb09f3f6e3137e1c8 : 0.0F;
         float local13_14_mb09f3f6e3137e1c8 = 1.0F - Mth.lerp(arg0_mb09f3f6e3137e1c8, this.oMainHandHeight, this.mainHandHeight);
         this.renderArmWithItem(
            arg3_mb09f3f6e3137e1c8,
            arg0_mb09f3f6e3137e1c8,
            local8_3_mb09f3f6e3137e1c8,
            InteractionHand.MAIN_HAND,
            local12_13_mb09f3f6e3137e1c8,
            this.mainHandItem,
            local13_14_mb09f3f6e3137e1c8,
            arg1_mb09f3f6e3137e1c8,
            arg2_mb09f3f6e3137e1c8,
            arg4_mb09f3f6e3137e1c8
         );
      }

      if (local9_4_mb09f3f6e3137e1c8.renderOffHand) {
         float local12_18_mb09f3f6e3137e1c8 = local7_2_mb09f3f6e3137e1c8 == InteractionHand.OFF_HAND ? local6_1_mb09f3f6e3137e1c8 : 0.0F;
         float local13_19_mb09f3f6e3137e1c8 = 1.0F - Mth.lerp(arg0_mb09f3f6e3137e1c8, this.oOffHandHeight, this.offHandHeight);
         this.renderArmWithItem(
            arg3_mb09f3f6e3137e1c8,
            arg0_mb09f3f6e3137e1c8,
            local8_3_mb09f3f6e3137e1c8,
            InteractionHand.OFF_HAND,
            local12_18_mb09f3f6e3137e1c8,
            this.offHandItem,
            local13_19_mb09f3f6e3137e1c8,
            arg1_mb09f3f6e3137e1c8,
            arg2_mb09f3f6e3137e1c8,
            arg4_mb09f3f6e3137e1c8
         );
      }
   }

   private void renderPlayerArm(
      PoseStack arg0_me6d10672d7b53b6b,
      MultiBufferSource arg1_me6d10672d7b53b6b,
      int arg2_me6d10672d7b53b6b,
      float arg3_me6d10672d7b53b6b,
      float arg4_me6d10672d7b53b6b,
      HumanoidArm arg5_me6d10672d7b53b6b
   ) {
      boolean local7_3_me6d10672d7b53b6b = arg5_me6d10672d7b53b6b != HumanoidArm.LEFT;
      float local8_6_me6d10672d7b53b6b = local7_3_me6d10672d7b53b6b ? 1.0F : -1.0F;
      float local9_7_me6d10672d7b53b6b = Mth.sqrt(arg4_me6d10672d7b53b6b);
      float local10_8_me6d10672d7b53b6b = -0.3F * Mth.sin(local9_7_me6d10672d7b53b6b * (float) Math.PI);
      float local11_9_me6d10672d7b53b6b = 0.4F * Mth.sin(local9_7_me6d10672d7b53b6b * (float) (Math.PI * 2));
      float local12_10_me6d10672d7b53b6b = -0.4F * Mth.sin(arg4_me6d10672d7b53b6b * (float) Math.PI);
      arg0_me6d10672d7b53b6b.translate(
         local8_6_me6d10672d7b53b6b * (local10_8_me6d10672d7b53b6b + 0.64000005F),
         local11_9_me6d10672d7b53b6b + -0.6F + arg3_me6d10672d7b53b6b * -0.6F,
         local12_10_me6d10672d7b53b6b + -0.71999997F
      );
      arg0_me6d10672d7b53b6b.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local8_6_me6d10672d7b53b6b * 45.0F));
      float local13_11_me6d10672d7b53b6b = Mth.sin(arg4_me6d10672d7b53b6b * arg4_me6d10672d7b53b6b * (float) Math.PI);
      float local14_12_me6d10672d7b53b6b = Mth.sin(local9_7_me6d10672d7b53b6b * (float) Math.PI);
      arg0_me6d10672d7b53b6b.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local8_6_me6d10672d7b53b6b * local14_12_me6d10672d7b53b6b * 70.0F));
      arg0_me6d10672d7b53b6b.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local8_6_me6d10672d7b53b6b * local13_11_me6d10672d7b53b6b * -20.0F));
      AbstractClientPlayer local15_13_me6d10672d7b53b6b = this.minecraft.player;
      arg0_me6d10672d7b53b6b.translate(local8_6_me6d10672d7b53b6b * -1.0F, 3.6F, 3.5F);
      arg0_me6d10672d7b53b6b.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local8_6_me6d10672d7b53b6b * 120.0F));
      arg0_me6d10672d7b53b6b.mulPose(com.mojang.math.Axis.XP.rotationDegrees(200.0F));
      arg0_me6d10672d7b53b6b.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local8_6_me6d10672d7b53b6b * -135.0F));
      arg0_me6d10672d7b53b6b.translate(local8_6_me6d10672d7b53b6b * 5.6F, 0.0F, 0.0F);
      PlayerRenderer local16_14_me6d10672d7b53b6b = (PlayerRenderer)this.entityRenderDispatcher.<AbstractClientPlayer>getRenderer(local15_13_me6d10672d7b53b6b);
      ResourceLocation local17_15_me6d10672d7b53b6b = local15_13_me6d10672d7b53b6b.getSkin().texture();
      boolean local18_16_me6d10672d7b53b6b = sg.HandPoseEditorRenderer.shouldCapture(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
      MultiBufferSource local19_19_me6d10672d7b53b6b = local18_16_me6d10672d7b53b6b ? sg.HandPoseEditorRenderer.beginCapture(arg1_me6d10672d7b53b6b) : arg1_me6d10672d7b53b6b;
      if (local7_3_me6d10672d7b53b6b) {
         local16_14_me6d10672d7b53b6b.renderRightHand(
            arg0_me6d10672d7b53b6b,
            local19_19_me6d10672d7b53b6b,
            arg2_me6d10672d7b53b6b,
            local17_15_me6d10672d7b53b6b,
            local15_13_me6d10672d7b53b6b.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE)
         );
      } else {
         local16_14_me6d10672d7b53b6b.renderLeftHand(
            arg0_me6d10672d7b53b6b,
            local19_19_me6d10672d7b53b6b,
            arg2_me6d10672d7b53b6b,
            local17_15_me6d10672d7b53b6b,
            local15_13_me6d10672d7b53b6b.isModelPartShown(PlayerModelPart.LEFT_SLEEVE)
         );
      }

      if (local18_16_me6d10672d7b53b6b) {
         sg.HandPoseEditorRenderer.endCapture(!local7_3_me6d10672d7b53b6b);
      }
   }

   public ItemStack britvaMainItem() {
      return this.mainHandItem;
   }

   public void itemUsed(InteractionHand arg0_md68e0ebb16538984) {
      if (arg0_md68e0ebb16538984 == InteractionHand.MAIN_HAND) {
         this.mainHandHeight = 0.0F;
      } else {
         this.offHandHeight = 0.0F;
      }
   }

   private void applyItemArmTransform(PoseStack arg0_mf0d13d69f819ee3e, HumanoidArm arg1_mf0d13d69f819ee3e, float arg2_mf0d13d69f819ee3e) {
      int local4_3_mf0d13d69f819ee3e = arg1_mf0d13d69f819ee3e == HumanoidArm.RIGHT ? 1 : -1;
      arg0_mf0d13d69f819ee3e.translate(local4_3_mf0d13d69f819ee3e * 0.56F, -0.52F + arg2_mf0d13d69f819ee3e * -0.6F, -0.72F);
   }

   @OnlyIn(Dist.CLIENT)
   @VisibleForTesting
   enum HandRenderSelection {
      RENDER_BOTH_HANDS(true, true),
      RENDER_MAIN_HAND_ONLY(true, false),
      RENDER_OFF_HAND_ONLY(false, true);

      final boolean renderMainHand;
      final boolean renderOffHand;

      HandRenderSelection(boolean arg2_m62abd511bbc35080, boolean arg3_m62abd511bbc35080) {
         this.renderMainHand = arg2_m62abd511bbc35080;
         this.renderOffHand = arg3_m62abd511bbc35080;
      }

      public static ItemInHandRenderer.HandRenderSelection onlyForHand(InteractionHand arg0_md7fb6e2b8d863757) {
         return arg0_md7fb6e2b8d863757 == InteractionHand.MAIN_HAND ? RENDER_MAIN_HAND_ONLY : RENDER_OFF_HAND_ONLY;
      }
   }
}
