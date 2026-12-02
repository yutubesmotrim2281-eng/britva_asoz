package britva.client.module.impl.utils;

import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.MouseButtonEvent;
import britva.client.event.impl.MouseScrollEvent;
import britva.client.event.impl.MovementRotationEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.movement.FreeCamera;
import britva.client.module.impl.player.AutoBrewing;
import britva.client.module.impl.player.AutoEventLoot;
import britva.client.module.impl.player.ClanUpgrade;
import britva.client.module.impl.player.MineBaritone;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.util.rotation.CameraRotationHandler;
import britva.client.util.rotation.Rotation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import org.joml.Vector2f;
import sg.LazyValue;
import sg.ThirdPersonCameraDistance;
import sg.CameraRotationTaskController;

public class FreeLook extends Module {
   public static sg.LazyValue<FreeLook> INSTANCE = sg.LazyValue.of(() -> Module.getModule(FreeLook.class));
   public ModeSetting mode;
   public BooleanSetting autoThirdPerson;
   public ModeSetting cameraModifier;
   private static final float DISTANCE_STEP = 0.5F;
   private static final float MIN_DISTANCE = 0.5F;
   private static final float MAX_DISTANCE = 12.0F;
   private static float cameraDistanceOverride = FreeLook.INITIAL_DISTANCE_SENTINEL;
   private final Vector2f savedRotation;
   private CameraType savedCameraType;
   private boolean cameraTypeChanged;
   public float savedPlayerYaw;
   float savedPlayerPitch;
   private static final String MODULE_NAME = "FreeLook";
   private static final String DESCRIPTION = "Киносъёмка";
   private static final String MODE_LABEL = "Режим";
   private static final String DEFAULT_MODE = "Киносъёмка";
   private static final String CINEMATIC_OPTION = "Киносъёмка";
   private static final String DEVELOPER_OPTION = "Разработчик";
   private static final String AUTO_THIRD_PERSON_LABEL = "Авто F5";
   private static final String CAMERA_MODIFIER_LABEL = "Перехват камеры";
   private static final String DEFAULT_MODIFIER = "CTRL";
   private static final String CTRL_OPTION = "CTRL";
   private static final String ALT_OPTION = "ALT";
   private static final String ALIAS_CAMERA_RUSSIAN = "камера";
   private static final String ALIAS_F5_RUSSIAN = "ф5";
   private static final String ALIAS_FREELOOK_RUSSIAN = "свободное";
   private static final String ALIAS_CAMERA = "camera";
   private static final String ALIAS_F3 = "f3";
   private static final float NO_OVERRIDE_DISTANCE_SENTINEL = -1.0F;
   private static final String ENABLE_DEVELOPER_MODE = "Разработчик";
   private static final String ALT_MODIFIER_MODE = "ALT";
   private static final String AUTOMATION_ACTIVE_MESSAGE = "§c[FreeLook] работает автоматика - включать нельзя";
   private static final String AIM_ACTIVE_MESSAGE = "§c[FreeLook] идёт наводка - включать нельзя";
   private static final float ENABLE_DISTANCE_SENTINEL = -1.0F;
   private static final float INITIAL_CINEMATIC_ROTATION_STEP = 360.0F;
   private static final float MIN_SCROLL_DISTANCE = 0.5F;
   private static final float MAX_SCROLL_DISTANCE = 12.0F;
   private static final float SCROLL_INCREASE_STEP = 0.5F;
   private static final float SCROLL_DECREASE_STEP = -0.5F;
   private static final float MIDDLE_CLICK_DISTANCE_SENTINEL = -1.0F;
   private static final float CINEMATIC_ROTATION_STEP = 360.0F;
   private static final float DISABLE_DISTANCE_SENTINEL = -1.0F;
   private static final String DEVELOPER_TEST_MODE = "Разработчик";
   private static final String CINEMATIC_TEST_MODE = "Киносъёмка";
   private static final float INITIAL_DISTANCE_SENTINEL = -1.0F;

   @Override
   public void onEnabled() {
      super.onEnabled();
      if (mc.player != null) {
         if (ClanUpgrade.INSTANCE.get().isActiveForPrimarySession()
            || AutoBrewing.INSTANCE.get().isActiveForPrimarySession()
            || MineBaritone.INSTANCE.get().isActiveForPrimarySession()
            || AutoEventLoot.INSTANCE.get().isActiveForPrimarySession()) {
            this.setEnabled(false);
            ClientChat.send(AUTOMATION_ACTIVE_MESSAGE);
         } else if (CameraRotationHandler.hasOwners()) {
            this.setEnabled(false);
            ClientChat.send(AIM_ACTIVE_MESSAGE);
         } else {
            if (this.isDeveloperMode() || this.autoThirdPerson.getValue()) {
               this.savedCameraType = mc.options.getCameraType();
               mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
               this.cameraTypeChanged = true;
            }

            boolean cameraOwned = CameraRotationHandler.hasOwners();
            float initialYaw = cameraOwned ? CameraRotationHandler.getYaw() : mc.player.getYRot();
            float initialPitch = cameraOwned ? CameraRotationHandler.getPitch() : mc.player.getXRot();
            CameraRotationHandler.addOwner(this);
            this.savedRotation.set(initialYaw, initialPitch);
            this.savedPlayerYaw = initialYaw;
            this.savedPlayerPitch = initialPitch;
            if (this.isDeveloperMode()) {
               CameraRotationHandler.setOverride(this, initialYaw, initialPitch, this::isCameraModifierDown);
               cameraDistanceOverride = ENABLE_DISTANCE_SENTINEL;
            } else {
               sg.CameraRotationTaskController.aim(new Rotation(initialYaw, initialPitch), INITIAL_CINEMATIC_ROTATION_STEP, 0, 1, this);
            }
         }
      }
   }

   @Subscribe
   public void onMouseButton(MouseButtonEvent event) {
      if (this.isDeveloperMode() && CameraRotationHandler.hasOverrideOwner() && this.isCameraModifierDown()) {
         if (event.getButton() == 2 && event.getAction() == 1) {
            cameraDistanceOverride = MIDDLE_CLICK_DISTANCE_SENTINEL;
            event.setCancelled(true);
         }
      }
   }

   public static float getCameraDistanceOverride() {
      return CameraRotationHandler.hasOverrideOwner() ? cameraDistanceOverride : NO_OVERRIDE_DISTANCE_SENTINEL;
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      if (mc.player == null) {
         sg.CameraRotationTaskController.cancelOwnedTask(this);
         CameraRotationHandler.removeOwner(this);
      } else if (ClanUpgrade.INSTANCE.get().isActiveForPrimarySession()
         || AutoBrewing.INSTANCE.get().isActiveForPrimarySession()
         || AutoEventLoot.INSTANCE.get().isActiveForPrimarySession()) {
         sg.CameraRotationTaskController.cancelOwnedTask(this);
         CameraRotationHandler.removeOwner(this);
      } else if (this.isDeveloperMode()) {
         cameraDistanceOverride = DISABLE_DISTANCE_SENTINEL;
         if (this.cameraTypeChanged) {
            this.cameraTypeChanged = false;
            if (this.savedCameraType != CameraType.THIRD_PERSON_BACK) {
               mc.options.setCameraType(this.savedCameraType);
               mc.gameRenderer.resetFirstPersonEntry();
            }
         }

         CameraRotationHandler.removeOwner(this);
      } else {
         if (this.cameraTypeChanged) {
            this.cameraTypeChanged = false;
            if (this.savedCameraType != CameraType.THIRD_PERSON_BACK) {
               mc.options.setCameraType(this.savedCameraType);
               mc.gameRenderer.resetFirstPersonEntry();
            }
         }

         sg.CameraRotationTaskController.cancelOwnedTask(this);
         CameraRotationHandler.removeOwner(this);
         if (!CameraRotationHandler.hasOwners()) {
            mc.player.setYRot(this.savedPlayerYaw);
            mc.player.setXRot(this.savedPlayerPitch);
         }
      }
   }

   private boolean isDeveloperMode() {
      return this.mode.isSelected(ENABLE_DEVELOPER_MODE);
   }

   @Subscribe
   public void onMovementRotation(MovementRotationEvent event) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         if (!this.isDeveloperMode()) {
            if (mc.player.isFallFlying()) {
               event.setYaw(this.savedPlayerYaw);
               event.setPitch(this.savedPlayerPitch);
            }
         }
      }
   }

   @Subscribe
   public void onMouseScroll(MouseScrollEvent event) {
      if (this.isDeveloperMode() && CameraRotationHandler.hasOverrideOwner() && this.isCameraModifierDown() && event.getScrollAmount() != 0.0) {
         float distance = cameraDistanceOverride >= 0.0F ? cameraDistanceOverride : sg.ThirdPersonCameraDistance.distance();
         cameraDistanceOverride = Math.max(MIN_SCROLL_DISTANCE, Math.min(MAX_SCROLL_DISTANCE, distance + (event.getScrollAmount() > 0.0 ? SCROLL_INCREASE_STEP : SCROLL_DECREASE_STEP)));
         event.setCancelled(true);
      }
   }

   private boolean isCameraModifierDown() {
      if (mc.screen != null) {
         return false;
      }

      long windowHandle = mc.getWindow().getWindow();
      return this.cameraModifier.isSelected(ALT_MODIFIER_MODE)
         ? InputConstants.isKeyDown(windowHandle, 342) || InputConstants.isKeyDown(windowHandle, 346)
         : InputConstants.isKeyDown(windowHandle, 341) || InputConstants.isKeyDown(windowHandle, 345);
   }

   public FreeLook() {
      super(MODULE_NAME, Category.Utils, -1, DESCRIPTION);
      this.mode = new ModeSetting(MODE_LABEL, DEFAULT_MODE, CINEMATIC_OPTION, DEVELOPER_OPTION);
      this.autoThirdPerson = new BooleanSetting(AUTO_THIRD_PERSON_LABEL, true).visibleWhen(() -> this.mode.isSelected(CINEMATIC_TEST_MODE));
      this.cameraModifier = new ModeSetting(CAMERA_MODIFIER_LABEL, DEFAULT_MODIFIER, CTRL_OPTION, ALT_OPTION).visibleWhen(() -> this.mode.isSelected(DEVELOPER_TEST_MODE));
      this.savedRotation = new Vector2f();
      this.savedCameraType = CameraType.FIRST_PERSON;
      this.savedPlayerYaw = 0.0F;
      this.savedPlayerPitch = 0.0F;
      this.addSettings(this.mode, this.cameraModifier, this.autoThirdPerson);
      this.addSearchAliases(ALIAS_CAMERA_RUSSIAN, ALIAS_F5_RUSSIAN, ALIAS_FREELOOK_RUSSIAN, ALIAS_CAMERA, ALIAS_F3);
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null) {
         if (!FreeCamera.INSTANCE.get().isActiveForPrimarySession()) {
            if (this.isDeveloperMode()) {
               if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
                  mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                  mc.gameRenderer.resetFirstPersonEntry();
               }
            } else {
               sg.CameraRotationTaskController.aim(new Rotation(this.savedRotation.x, this.savedRotation.y), CINEMATIC_ROTATION_STEP, 1, 1, this);
            }
         }
      }
   }
}
