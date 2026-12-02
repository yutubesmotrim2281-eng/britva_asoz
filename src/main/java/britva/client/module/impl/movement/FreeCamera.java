package britva.client.module.impl.movement;

import britva.client.event.Subscribe;
import britva.client.event.impl.CameraDistanceEvent;
import britva.client.event.impl.CameraSetupEvent;
import britva.client.event.impl.EntityTurnEvent;
import britva.client.event.impl.MovementInputEvent;
import britva.client.event.impl.PlayerMoveEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldChangeEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.font.Fonts;
import britva.client.setting.BooleanSetting;
import britva.client.setting.SliderSetting;
import britva.client.util.math.MutableVec2;
import britva.client.util.movement.MovementDirectionUtils;
import net.minecraft.client.CameraType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import sg.ClientKeyboardInput;
import sg.LazyValue;
import sg.RetargetedFloatAnimation;

public class FreeCamera extends Module {
   public static sg.LazyValue<FreeCamera> INSTANCE = sg.LazyValue.of(() -> Module.getModule(FreeCamera.class));
   final SliderSetting horizontalSpeed;
   final SliderSetting verticalSpeed;
   public BooleanSetting showCoordinates;
   public static float cameraX;
   public static float cameraY;
   public static float cameraZ;
   GameType Ь;
   sg.RetargetedFloatAnimation xAnimation;
   sg.RetargetedFloatAnimation yAnimation;
   sg.RetargetedFloatAnimation zAnimation;
   float savedForwardImpulse;
   float savedLeftImpulse;
   float cameraYaw;
   float cameraPitch;
   boolean savedJump;
   boolean savedShift;
   CameraType cameraType;
   Vec3 idleMovement;
   private static final String MODULE_NAME = "FreeCamera";
   private static final String DESCRIPTION = "Свободная камера";
   private static final String HORIZONTAL_SPEED_LABEL = "Скорость по XZ";
   private static final float DEFAULT_HORIZONTAL_SPEED = 0.5F;
   private static final float MIN_HORIZONTAL_SPEED = 0.1F;
   private static final float MAX_HORIZONTAL_SPEED = 5.0F;
   private static final float HORIZONTAL_SPEED_STEP = 0.5F;
   private static final String VERTICAL_SPEED_LABEL = "Скорость по Y";
   private static final float DEFAULT_VERTICAL_SPEED = 0.5F;
   private static final float MIN_VERTICAL_SPEED = 0.1F;
   private static final float MAX_VERTICAL_SPEED = 5.0F;
   private static final float VERTICAL_SPEED_STEP = 0.5F;
   private static final String COORDINATES_LABEL = "Координаты";
   private static final String COORDINATES_DESCRIPTION = "Render";
   private static final float COORDINATES_FONT_SIZE = 7.0F;
   private static final double MIN_CAMERA_PITCH = -90.0;
   private static final double MAX_CAMERA_PITCH = 90.0;
   private static final float MOVEMENT_YAW_OFFSET = 90.0F;

   @Subscribe
   public void onCameraDistance(CameraDistanceEvent event) {
      event.setDistance(0.0);
      event.setCancelled(true);
   }

   @Subscribe
   public void onPlayerMove(PlayerMoveEvent event) {
      event.setMovement(Vec3.ZERO);
   }

   @Subscribe
   public void onEntityTurn(EntityTurnEvent event) {
      this.cameraYaw = (float)(this.cameraYaw + event.getYawDelta());
      this.cameraPitch = (float)Mth.clamp(this.cameraPitch + event.getPitchDelta(), MIN_CAMERA_PITCH, MAX_CAMERA_PITCH);
      event.setYawDelta(0.0);
      event.setPitchDelta(0.0);
   }

   public FreeCamera() {
      super(MODULE_NAME, Category.Movement, -1, DESCRIPTION);
      this.horizontalSpeed = new SliderSetting(HORIZONTAL_SPEED_LABEL, DEFAULT_HORIZONTAL_SPEED, MIN_HORIZONTAL_SPEED, MAX_HORIZONTAL_SPEED, HORIZONTAL_SPEED_STEP, true);
      this.verticalSpeed = new SliderSetting(VERTICAL_SPEED_LABEL, DEFAULT_VERTICAL_SPEED, MIN_VERTICAL_SPEED, MAX_VERTICAL_SPEED, VERTICAL_SPEED_STEP, true);
      this.showCoordinates = new BooleanSetting(COORDINATES_LABEL, true).withDescription(COORDINATES_DESCRIPTION);
      this.xAnimation = new sg.RetargetedFloatAnimation();
      this.yAnimation = new sg.RetargetedFloatAnimation();
      this.zAnimation = new sg.RetargetedFloatAnimation();
      this.idleMovement = Vec3.ZERO;
      this.addSettings(this.horizontalSpeed, this.verticalSpeed, this.showCoordinates);
   }

   @Subscribe
   public void onCameraSetup(CameraSetupEvent event) {
      int cameraTransitionMillis = 50;
      event.setPosition(
         new Vec3(
            this.xAnimation.retarget(cameraX, cameraTransitionMillis),
            this.yAnimation.retarget(cameraY, cameraTransitionMillis),
            this.zAnimation.retarget(cameraZ, cameraTransitionMillis)
         )
      );
      event.setRotation(new MutableVec2(this.cameraYaw, this.cameraPitch));
      mc.options.setPointOfView(CameraType.THIRD_PERSON_BACK);
   }

   @Override
   public void onDisabled() {
      if (this.cameraType != null) {
         mc.options.setPointOfView(this.cameraType);
      }

      int resetTransitionMillis = 1;
      this.xAnimation.retarget((float)mc.player.getX(), resetTransitionMillis);
      this.yAnimation.retarget((float)mc.player.getY(), resetTransitionMillis);
      this.zAnimation.retarget((float)mc.player.getZ(), resetTransitionMillis);
      super.onDisabled();
   }

   @Subscribe
   public void onHudRender(RenderEvent.HudRenderEvent.PostBossOverlayRenderEvent event) {
      if (this.showCoordinates.getValue()) {
         int centerX = mc.getWindow().getGuiScaledWidth() / 2;
         int centerY = mc.getWindow().getGuiScaledHeight() / 2;
         Fonts.SIM.get(COORDINATES_FONT_SIZE).drawStringCenteredBoth((int)cameraX + " " + (int)cameraY + " " + (int)cameraZ, centerX, centerY, -1);
      }
   }

   @Subscribe
   public void onMovementInput(MovementInputEvent event) {
      float speed = this.horizontalSpeed.getValue();
      if (event.getForwardImpulse() != 0.0F || event.getLeftImpulse() != 0.0F) {
         double direction = MovementDirectionUtils.directionRadians(
            this.cameraYaw + MOVEMENT_YAW_OFFSET, event.getForwardImpulse(), event.getLeftImpulse()
         );
         float xMovement = (float)Math.cos(direction);
         float zMovement = (float)Math.sin(direction);
         xMovement *= speed;
         zMovement *= speed;
         cameraX += xMovement;
         cameraZ += zMovement;
      }

      if (event.isJump()) {
         cameraY = cameraY + this.verticalSpeed.getValue();
      } else if (event.isShift()) {
         cameraY = cameraY - this.verticalSpeed.getValue();
      }

      event.setForwardImpulse(0.0F);
      event.setLeftImpulse(0.0F);
      event.setJump(false);
      event.setShift(false);
   }

   @Override
   public void onEnabled() {
      this.cameraType = mc.options.getPointOfView();
      mc.options.setPointOfView(CameraType.THIRD_PERSON_BACK);
      cameraX = (float)mc.player.getX();
      cameraY = (float)mc.player.getY() + mc.player.getEyeHeight() + 2.0F;
      cameraZ = (float)mc.player.getZ();
      this.cameraYaw = mc.player.getYRot();
      this.cameraPitch = mc.player.getXRot();
      this.savedForwardImpulse = mc.player.input.forwardImpulse;
      this.savedLeftImpulse = mc.player.input.leftImpulse;
      this.savedJump = mc.player.input.keyPresses.jump();
      this.savedShift = mc.player.input.keyPresses.shift();
      this.idleMovement = Vec3.ZERO;
      super.onEnabled();
      if (!(mc.player.input instanceof sg.ClientKeyboardInput)) {
         mc.player.input = new sg.ClientKeyboardInput(mc.options);
      }
   }

   @Subscribe
   public void onWorldChange(WorldChangeEvent event) {
      this.onDisabled();
      this.setEnabled(false);
   }
}
