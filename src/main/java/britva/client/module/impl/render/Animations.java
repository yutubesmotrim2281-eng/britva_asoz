package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.HandRenderEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.SwingAnimationEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.ActionSetting;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import sg.LazyValue;
import com.mojang.math.Axis;
import sg.HandPoseEditorRenderer;
import sg.HandChamsMaterial;
import sg.RenderEffectSettings;

public class Animations extends Module {
   public static sg.LazyValue<Animations> INSTANCE = sg.LazyValue.of(() -> Module.getModule(Animations.class));
   private final SliderSetting rightX;
   private final SliderSetting rightY;
   private final SliderSetting rightZ;
   private final SliderSetting leftX;
   private final SliderSetting leftY;
   private final SliderSetting leftZ;
   public final ModeSetting swingMode;
   private final SliderSetting swingDurationMultiplier;
   private static final float О = 0.56F;
   private static final float з = -0.52F;
   private static final float С = -0.72F;
   private final SliderSetting rightPitch;
   private final SliderSetting rightYaw;
   private final SliderSetting rightRoll;
   private final SliderSetting rightScale;
   private final SliderSetting leftPitch;
   private final SliderSetting leftYaw;
   private final SliderSetting leftRoll;
   private final SliderSetting leftScale;
   private final BooleanSetting smokeEnabled;
   private final SliderSetting smokeSpeed;
   private final SliderSetting smokeBlur;
   private final BooleanSetting handChamsEnabled;
   private final ModeSetting handChamsMaterial;
   private final SliderSetting chamsDensity;
   private final SliderSetting chamsBlur;
   public final ActionSetting resetHandsAction;
   private static final String MODULE_NAME = "Animations";
   private static final String DESCRIPTION = "Изменяет руки/добавяет анимацию удара";
   private static final String RIGHT_X_LABEL = "Правая X";
   private static final float MIN_RIGHT_X = -4.0F;
   private static final float MAX_RIGHT_X = 4.0F;
   private static final float RIGHT_X_STEP = 0.05F;
   private static final String RIGHT_Y_LABEL = "Правая Y";
   private static final float DEFAULT_RIGHT_Y = -0.3F;
   private static final float MIN_RIGHT_Y = -4.0F;
   private static final float MAX_RIGHT_Y = 4.0F;
   private static final float RIGHT_Y_STEP = 0.05F;
   private static final String RIGHT_Z_LABEL = "Правая Z";
   private static final float DEFAULT_RIGHT_Z = -1.0F;
   private static final float MIN_RIGHT_Z = -1.5F;
   private static final float MAX_RIGHT_Z = 0.5F;
   private static final float RIGHT_Z_STEP = 0.05F;
   private static final String LEFT_X_LABEL = "Левая X";
   private static final float MIN_LEFT_X = -4.0F;
   private static final float MAX_LEFT_X = 4.0F;
   private static final float LEFT_X_STEP = 0.05F;
   private static final String LEFT_Y_LABEL = "Левая Y";
   private static final float DEFAULT_LEFT_Y = -0.2F;
   private static final float MIN_LEFT_Y = -4.0F;
   private static final float MAX_LEFT_Y = 4.0F;
   private static final float LEFT_Y_STEP = 0.05F;
   private static final String LEFT_Z_LABEL = "Левая Z";
   private static final float DEFAULT_LEFT_Z = -1.0F;
   private static final float MIN_LEFT_Z = -1.5F;
   private static final float MAX_LEFT_Z = 0.5F;
   private static final float LEFT_Z_STEP = 0.05F;
   private static final String SWING_MODE_LABEL = "Анимации";
   private static final String DEFAULT_SWING_MODE = "Swipe";
   private static final String SWIPE_OPTION = "Swipe";
   private static final String SWIPE_BACK_OPTION = "Swipe Back";
   private static final String SMOOTH_OLD_OPTION = "Smooth Old";
   private static final String SMOOTH_NEW_OPTION = "Smooth New";
   private static final String SLAP_OPTION = "Slap";
   private static final String NEW_ERA_OPTION = "NewEra";
   private static final String KNIFE_OPTION = "Knife";
   private static final String LOWER_POWER_OPTION = "Lower Power";
   private static final String PINCH_OPTION = "Pinch";
   private static final String KNOCK_OPTION = "Knock";
   private static final String SURF_OPTION = "Surf";
   private static final String DESTROY_OPTION = "Destroy";
   private static final String STAB_OPTION = "Stab";
   private static final String TAP_OPTION = "Tap";
   private static final String NO_ANIMATION_OPTION = "Без анимации";
   private static final String SWING_DURATION_LABEL = "Скорость анимации";
   private static final float MIN_SWING_DURATION_MULTIPLIER = 0.5F;
   private static final float MAX_SWING_DURATION_MULTIPLIER = 3.0F;
   private static final float SWING_DURATION_STEP = 0.05F;
   private static final String RIGHT_PITCH_LABEL = "Правая наклон";
   private static final float MIN_RIGHT_PITCH = -180.0F;
   private static final float MAX_RIGHT_PITCH = 180.0F;
   private static final String RIGHT_YAW_LABEL = "Правая поворот";
   private static final float MIN_RIGHT_YAW = -180.0F;
   private static final float MAX_RIGHT_YAW = 180.0F;
   private static final String RIGHT_ROLL_LABEL = "Правая крен";
   private static final float MIN_RIGHT_ROLL = -180.0F;
   private static final float MAX_RIGHT_ROLL = 180.0F;
   private static final String RIGHT_SCALE_LABEL = "Правая размер";
   private static final float MIN_RIGHT_SCALE = 0.18F;
   private static final float MAX_RIGHT_SCALE = 1.5F;
   private static final float RIGHT_SCALE_STEP = 0.05F;
   private static final String LEFT_PITCH_LABEL = "Левая наклон";
   private static final float MIN_LEFT_PITCH = -180.0F;
   private static final float MAX_LEFT_PITCH = 180.0F;
   private static final String LEFT_YAW_LABEL = "Левая поворот";
   private static final float MIN_LEFT_YAW = -180.0F;
   private static final float MAX_LEFT_YAW = 180.0F;
   private static final String LEFT_ROLL_LABEL = "Левая крен";
   private static final float MIN_LEFT_ROLL = -180.0F;
   private static final float MAX_LEFT_ROLL = 180.0F;
   private static final String LEFT_SCALE_LABEL = "Левая размер";
   private static final float MIN_LEFT_SCALE = 0.18F;
   private static final float MAX_LEFT_SCALE = 1.5F;
   private static final float LEFT_SCALE_STEP = 0.05F;
   private static final String SMOKE_LABEL = "Дым";
   private static final String SMOKE_DESCRIPTION = "Дым";
   private static final String SMOKE_SPEED_LABEL = "Скорость";
   private static final float DEFAULT_SMOKE_SPEED = 4.0F;
   private static final float MIN_SMOKE_SPEED = 0.1F;
   private static final float MAX_SMOKE_SPEED = 4.0F;
   private static final float SMOKE_SPEED_STEP = 0.1F;
   private static final String SMOKE_SPEED_DESCRIPTION = "Дым";
   private static final String SMOKE_BLUR_LABEL = "Размытие";
   private static final float DEFAULT_SMOKE_BLUR = 4.0F;
   private static final float MIN_SMOKE_BLUR = 0.1F;
   private static final float MAX_SMOKE_BLUR = 4.0F;
   private static final float SMOKE_BLUR_STEP = 0.1F;
   private static final String SMOKE_BLUR_DESCRIPTION = "Дым";
   private static final String HAND_CHAMS_LABEL = "Chams";
   private static final String HAND_CHAMS_DESCRIPTION = "Chams";
   private static final String HAND_CHAMS_MATERIAL_LABEL = "Вид";
   private static final String DEFAULT_HAND_CHAMS_MATERIAL = "Заливка";
   private static final String FILL_OPTION = "Заливка";
   private static final String GLASS_OPTION = "Стекло";
   private static final String BLUR_OPTION = "Блюр";
   private static final String HAND_CHAMS_MATERIAL_DESCRIPTION = "Chams";
   private static final String CHAMS_DENSITY_LABEL = "Плотность";
   private static final float MIN_CHAMS_DENSITY = 0.05F;
   private static final float CHAMS_DENSITY_STEP = 0.05F;
   private static final String CHAMS_DENSITY_DESCRIPTION = "Chams";
   private static final String CHAMS_BLUR_LABEL = "Размытие";
   private static final float MIN_CHAMS_BLUR = 0.1F;
   private static final float MAX_CHAMS_BLUR = 4.0F;
   private static final float CHAMS_BLUR_STEP = 0.1F;
   private static final String CHAMS_BLUR_DESCRIPTION = "Chams";
   private static final String RESET_HANDS_LABEL = "Сброс рук";
   private static final String RESET_HANDS_BUTTON_LABEL = "Вернуть по умолчанию";
   private static final String ALIAS_VIEW_MODEL = "ViewModel";
   private static final String ALIAS_HANDS = "руки";
   private static final String ALIAS_ANIMATION = "анимация";
   private static final String ALIAS_ANIMATIONS = "анимации";
   private static final String ALIAS_HANDS_SECOND = "руки";
   private static final String ALIAS_HAND = "рука";
   private static final String GLASS_MATERIAL_KEY = "Стекло";
   private static final String BLUR_MATERIAL_KEY = "Блюр";
   private static final float LEFT_HAND_SIGN = -1.0F;
   private static final float PIVOT_X = 0.56F;
   private static final float PIVOT_Y = -0.52F;
   private static final float PIVOT_Z = -0.72F;
   private static final float INVERSE_PIVOT_X = -0.56F;
   private static final float INVERSE_PIVOT_Y = 0.52F;
   private static final float INVERSE_PIVOT_Z = 0.72F;
   private static final String CHAMS_BLUR_VISIBILITY_KEY = "Блюр";
   private static final String CHAMS_DENSITY_VISIBILITY_KEY = "Заливка";

   public SliderSetting getHandTransformSetting(boolean rightHand, int transformIndex) {
      SliderSetting transformSetting;
      if (rightHand) {
         switch (transformIndex) {
            case 0:
               transformSetting = this.rightX;
               break;
            case 1:
               transformSetting = this.rightY;
               break;
            case 2:
               transformSetting = this.rightZ;
               break;
            case 3:
               transformSetting = this.rightPitch;
               break;
            case 4:
               transformSetting = this.rightYaw;
               break;
            case 5:
               transformSetting = this.rightRoll;
               break;
            default:
               transformSetting = this.rightScale;
         }
      } else {
         switch (transformIndex) {
            case 0:
               transformSetting = this.leftX;
               break;
            case 1:
               transformSetting = this.leftY;
               break;
            case 2:
               transformSetting = this.leftZ;
               break;
            case 3:
               transformSetting = this.leftPitch;
               break;
            case 4:
               transformSetting = this.leftYaw;
               break;
            case 5:
               transformSetting = this.leftRoll;
               break;
            default:
               transformSetting = this.leftScale;
         }
      }

      return transformSetting;
   }

   public String getSwingMode() {
      return this.swingMode.getValue();
   }

   public boolean isHandChamsEnabled() {
      return this.isActiveForPrimarySession() && this.handChamsEnabled.getValue();
   }

   @Subscribe
   public void onSwingAnimation(SwingAnimationEvent event) {
      event.setAnimation((int)(event.getAnimation() * this.swingDurationMultiplier.getValue()));
   }

   @Subscribe
   public void onHandRender(HandRenderEvent event) {
      boolean rightHand = event.getArm() == HumanoidArm.RIGHT;
      PoseStack poseStack = event.getPoseStack();
      sg.HandPoseEditorRenderer.captureProjectionBasis(rightHand, poseStack);
      if (rightHand) {
         poseStack.translate(this.rightX.getValue(), this.rightY.getValue(), this.rightZ.getValue());
      } else {
         poseStack.translate(-this.leftX.getValue(), this.leftY.getValue(), this.leftZ.getValue());
      }

      float pitch = rightHand ? this.rightPitch.getValue() : this.leftPitch.getValue();
      float yaw = rightHand ? this.rightYaw.getValue() : this.leftYaw.getValue();
      float roll = rightHand ? this.rightRoll.getValue() : this.leftRoll.getValue();
      float scale = rightHand ? this.rightScale.getValue() : this.leftScale.getValue();
      if (pitch != 0.0F
         || yaw != 0.0F
         || roll != 0.0F
         || scale != 1.0F) {
         float handSign = rightHand ? 1.0F : LEFT_HAND_SIGN;
         poseStack.translate(handSign * PIVOT_X, PIVOT_Y, PIVOT_Z);
         poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(pitch));
         poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(handSign * yaw));
         poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(handSign * roll));
         poseStack.scale(scale, scale, scale);
         poseStack.translate(handSign * INVERSE_PIVOT_X, INVERSE_PIVOT_Y, INVERSE_PIVOT_Z);
      }
   }

   @Subscribe
   public void onPostCameraOverlayRender(RenderEvent.HudRenderEvent.PostCameraOverlayRenderEvent event) {
      if (this.isActiveForPrimarySession()) {
         sg.HandPoseEditorRenderer.renderOverlay();
      }
   }

   public Animations() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.rightX = new SliderSetting(RIGHT_X_LABEL, 1.0F, MIN_RIGHT_X, MAX_RIGHT_X, RIGHT_X_STEP).visibleWhen(() -> false);
      this.rightY = new SliderSetting(RIGHT_Y_LABEL, DEFAULT_RIGHT_Y, MIN_RIGHT_Y, MAX_RIGHT_Y, RIGHT_Y_STEP).visibleWhen(() -> false);
      this.rightZ = new SliderSetting(RIGHT_Z_LABEL, DEFAULT_RIGHT_Z, MIN_RIGHT_Z, MAX_RIGHT_Z, RIGHT_Z_STEP).visibleWhen(() -> false);
      this.leftX = new SliderSetting(LEFT_X_LABEL, 1.0F, MIN_LEFT_X, MAX_LEFT_X, LEFT_X_STEP).visibleWhen(() -> false);
      this.leftY = new SliderSetting(LEFT_Y_LABEL, DEFAULT_LEFT_Y, MIN_LEFT_Y, MAX_LEFT_Y, LEFT_Y_STEP).visibleWhen(() -> false);
      this.leftZ = new SliderSetting(LEFT_Z_LABEL, DEFAULT_LEFT_Z, MIN_LEFT_Z, MAX_LEFT_Z, LEFT_Z_STEP).visibleWhen(() -> false);
      this.swingMode = new ModeSetting(SWING_MODE_LABEL, DEFAULT_SWING_MODE, SWIPE_OPTION, SWIPE_BACK_OPTION, SMOOTH_OLD_OPTION, SMOOTH_NEW_OPTION, SLAP_OPTION, NEW_ERA_OPTION, KNIFE_OPTION, LOWER_POWER_OPTION, PINCH_OPTION, KNOCK_OPTION, SURF_OPTION, DESTROY_OPTION, STAB_OPTION, TAP_OPTION, NO_ANIMATION_OPTION);
      this.swingDurationMultiplier = new SliderSetting(SWING_DURATION_LABEL, 1.0F, MIN_SWING_DURATION_MULTIPLIER, MAX_SWING_DURATION_MULTIPLIER, SWING_DURATION_STEP);
      this.rightPitch = new SliderSetting(RIGHT_PITCH_LABEL, 0.0F, MIN_RIGHT_PITCH, MAX_RIGHT_PITCH, 1.0F).visibleWhen(() -> false);
      this.rightYaw = new SliderSetting(RIGHT_YAW_LABEL, 0.0F, MIN_RIGHT_YAW, MAX_RIGHT_YAW, 1.0F).visibleWhen(() -> false);
      this.rightRoll = new SliderSetting(RIGHT_ROLL_LABEL, 0.0F, MIN_RIGHT_ROLL, MAX_RIGHT_ROLL, 1.0F).visibleWhen(() -> false);
      this.rightScale = new SliderSetting(RIGHT_SCALE_LABEL, 1.0F, MIN_RIGHT_SCALE, MAX_RIGHT_SCALE, RIGHT_SCALE_STEP).visibleWhen(() -> false);
      this.leftPitch = new SliderSetting(LEFT_PITCH_LABEL, 0.0F, MIN_LEFT_PITCH, MAX_LEFT_PITCH, 1.0F).visibleWhen(() -> false);
      this.leftYaw = new SliderSetting(LEFT_YAW_LABEL, 0.0F, MIN_LEFT_YAW, MAX_LEFT_YAW, 1.0F).visibleWhen(() -> false);
      this.leftRoll = new SliderSetting(LEFT_ROLL_LABEL, 0.0F, MIN_LEFT_ROLL, MAX_LEFT_ROLL, 1.0F).visibleWhen(() -> false);
      this.leftScale = new SliderSetting(LEFT_SCALE_LABEL, 1.0F, MIN_LEFT_SCALE, MAX_LEFT_SCALE, LEFT_SCALE_STEP).visibleWhen(() -> false);
      this.smokeEnabled = new BooleanSetting(SMOKE_LABEL, false).withDescription(SMOKE_DESCRIPTION);
      this.smokeSpeed = new SliderSetting(SMOKE_SPEED_LABEL, DEFAULT_SMOKE_SPEED, MIN_SMOKE_SPEED, MAX_SMOKE_SPEED, SMOKE_SPEED_STEP).visibleWhen(this.smokeEnabled).withDescription(SMOKE_SPEED_DESCRIPTION);
      this.smokeBlur = new SliderSetting(SMOKE_BLUR_LABEL, DEFAULT_SMOKE_BLUR, MIN_SMOKE_BLUR, MAX_SMOKE_BLUR, SMOKE_BLUR_STEP).visibleWhen(this.smokeEnabled).withDescription(SMOKE_BLUR_DESCRIPTION);
      this.handChamsEnabled = new BooleanSetting(HAND_CHAMS_LABEL, false).withDescription(HAND_CHAMS_DESCRIPTION);
      this.handChamsMaterial = new ModeSetting(HAND_CHAMS_MATERIAL_LABEL, DEFAULT_HAND_CHAMS_MATERIAL, FILL_OPTION, GLASS_OPTION, BLUR_OPTION).visibleWhen(this.handChamsEnabled).withDescription(HAND_CHAMS_MATERIAL_DESCRIPTION);
      this.chamsDensity = new SliderSetting(CHAMS_DENSITY_LABEL, 1.0F, MIN_CHAMS_DENSITY, 1.0F, CHAMS_DENSITY_STEP).visibleWhen(() -> this.handChamsEnabled.getValue() && this.handChamsMaterial.isSelected(CHAMS_DENSITY_VISIBILITY_KEY)).withDescription(CHAMS_DENSITY_DESCRIPTION);
      this.chamsBlur = new SliderSetting(CHAMS_BLUR_LABEL, 1.0F, MIN_CHAMS_BLUR, MAX_CHAMS_BLUR, CHAMS_BLUR_STEP).visibleWhen(() -> this.handChamsEnabled.getValue() && this.handChamsMaterial.isSelected(CHAMS_BLUR_VISIBILITY_KEY)).withDescription(CHAMS_BLUR_DESCRIPTION);
      this.resetHandsAction = new ActionSetting(RESET_HANDS_LABEL, RESET_HANDS_BUTTON_LABEL, sg.HandPoseEditorRenderer::resetBothHands);
      this.addSettings(this.swingMode, this.swingDurationMultiplier);
      this.addSettings(this.rightX, this.rightY, this.rightZ, this.leftX, this.leftY, this.leftZ);
      this.addSettings(this.rightPitch, this.rightYaw, this.rightRoll, this.rightScale, this.leftPitch, this.leftYaw, this.leftRoll, this.leftScale);
      this.addSettings(this.resetHandsAction);
      this.addSettings(this.smokeEnabled, this.smokeSpeed, this.smokeBlur);
      this.addSettings(this.handChamsEnabled, this.handChamsMaterial, this.chamsDensity, this.chamsBlur);
      this.addSearchAliases(ALIAS_VIEW_MODEL, ALIAS_HANDS, ALIAS_ANIMATION, ALIAS_ANIMATIONS, ALIAS_HANDS_SECOND, ALIAS_HAND);
   }

   public sg.HandChamsMaterial getHandChamsMaterial() {
      if (this.handChamsMaterial.isSelected(GLASS_MATERIAL_KEY)) {
         return sg.HandChamsMaterial.GLASS;
      } else {
         return this.handChamsMaterial.isSelected(BLUR_MATERIAL_KEY) ? sg.HandChamsMaterial.BLUR : sg.HandChamsMaterial.FILL;
      }
   }

   public float getChamsBlur() {
      return this.chamsBlur.getValue();
   }

   public float getSmokeBlur() {
      return this.smokeBlur.getValue();
   }

   public float getSmokeSpeed() {
      return this.smokeSpeed.getValue();
   }

   public int getSmokeColor() {
      return sg.RenderEffectSettings.getRgbColor(true, 0.0F);
   }

   public float getChamsDensity() {
      return this.chamsDensity.getValue();
   }

   @Subscribe
   public void onGuiOverlayRender(RenderEvent.HudRenderEvent.GuiOverlayRenderEvent event) {
      if (this.isActiveForPrimarySession()) {
         sg.HandPoseEditorRenderer.update();
      }
   }

   public int getHandChamsColor() {
      return sg.RenderEffectSettings.getRgbColor(true, 0.0F);
   }

   public boolean isSmokeEnabled() {
      return this.isActiveForPrimarySession() && this.smokeEnabled.getValue();
   }
}
