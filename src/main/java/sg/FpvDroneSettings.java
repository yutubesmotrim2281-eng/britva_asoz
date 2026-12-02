package sg;

public final class FpvDroneSettings {
   private static final sg.FpvDroneSettings INSTANCE = new sg.FpvDroneSettings();
   public double forwardAcceleration;
   public double strafeAcceleration;
   public double verticalAcceleration;
   public double backwardAccelerationMultiplier;
   public double mouseSensitivityMultiplier;
   public boolean invertPitch;
   public double maxBankAngle;
   public double cameraBankMultiplier;
   public double modelBankMultiplier;
   public boolean mouseTricksEnabled;
   public double mouseTrickThreshold;
   public double trickCameraResponse;
   public boolean boostEnabled;
   public double boostSpeedKmh;
   public double boostRampSeconds;
   public double cameraFollowDistance;
   public double cameraFollowHeight;
   public double cameraFollowSmoothing;
   public double speedFovMultiplier;
   public double cameraShakeMultiplier;
   public double maxSignalDistance;
   public boolean batteryEnabled;
   public double batterySeconds;
   public double explosionEffectScale;
   public boolean armedByDefault;
   public boolean showFpvHud;
   public boolean fadeVanillaHud;
   public boolean signalInterferenceEnabled;
   public boolean propellerBlurEnabled;
   public double soundVolumeMultiplier;
   private static final double DEFAULT_FORWARD_ACCELERATION = 0.14;
   private static final double DEFAULT_STRAFE_ACCELERATION = 0.09;
   private static final double DEFAULT_VERTICAL_ACCELERATION = 0.115;
   private static final double DEFAULT_BACKWARD_ACCELERATION_MULTIPLIER = 0.55;
   private static final double DEFAULT_MAX_BANK_ANGLE = 40.0;
   private static final double DEFAULT_CAMERA_BANK_MULTIPLIER = 0.55;
   private static final double DEFAULT_MODEL_BANK_MULTIPLIER = 1.55;
   private static final double DEFAULT_MOUSE_TRICK_THRESHOLD = 33.0;
   private static final double DEFAULT_TRICK_CAMERA_RESPONSE = 5.0;
   private static final double DEFAULT_BOOST_SPEED_KMH = 225.0;
   private static final double DEFAULT_BOOST_RAMP_SECONDS = 1.8;
   private static final double DEFAULT_CAMERA_FOLLOW_DISTANCE = 2.55;
   private static final double DEFAULT_CAMERA_FOLLOW_HEIGHT = 0.85;
   private static final double DEFAULT_CAMERA_FOLLOW_SMOOTHING = 0.38;
   private static final double DEFAULT_SPEED_FOV_MULTIPLIER = 0.16;
   private static final double DEFAULT_MAX_SIGNAL_DISTANCE = 220.0;
   private static final double DEFAULT_BATTERY_SECONDS = 90.0;

   private FpvDroneSettings() {
      this.forwardAcceleration = DEFAULT_FORWARD_ACCELERATION;
      this.strafeAcceleration = DEFAULT_STRAFE_ACCELERATION;
      this.verticalAcceleration = DEFAULT_VERTICAL_ACCELERATION;
      this.backwardAccelerationMultiplier = DEFAULT_BACKWARD_ACCELERATION_MULTIPLIER;
      this.mouseSensitivityMultiplier = 1.0;
      this.invertPitch = false;
      this.maxBankAngle = DEFAULT_MAX_BANK_ANGLE;
      this.cameraBankMultiplier = DEFAULT_CAMERA_BANK_MULTIPLIER;
      this.modelBankMultiplier = DEFAULT_MODEL_BANK_MULTIPLIER;
      this.mouseTricksEnabled = true;
      this.mouseTrickThreshold = DEFAULT_MOUSE_TRICK_THRESHOLD;
      this.trickCameraResponse = DEFAULT_TRICK_CAMERA_RESPONSE;
      this.boostEnabled = true;
      this.boostSpeedKmh = DEFAULT_BOOST_SPEED_KMH;
      this.boostRampSeconds = DEFAULT_BOOST_RAMP_SECONDS;
      this.cameraFollowDistance = DEFAULT_CAMERA_FOLLOW_DISTANCE;
      this.cameraFollowHeight = DEFAULT_CAMERA_FOLLOW_HEIGHT;
      this.cameraFollowSmoothing = DEFAULT_CAMERA_FOLLOW_SMOOTHING;
      this.speedFovMultiplier = DEFAULT_SPEED_FOV_MULTIPLIER;
      this.cameraShakeMultiplier = 1.0;
      this.maxSignalDistance = DEFAULT_MAX_SIGNAL_DISTANCE;
      this.batteryEnabled = false;
      this.batterySeconds = DEFAULT_BATTERY_SECONDS;
      this.explosionEffectScale = 1.0;
      this.armedByDefault = true;
      this.showFpvHud = true;
      this.fadeVanillaHud = true;
      this.signalInterferenceEnabled = true;
      this.propellerBlurEnabled = true;
      this.soundVolumeMultiplier = 1.0;
   }

   public static sg.FpvDroneSettings get() {
      return INSTANCE;
   }
}
