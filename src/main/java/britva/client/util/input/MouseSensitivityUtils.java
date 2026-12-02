package britva.client.util.input;

import britva.client.api.MinecraftAccess;
import lombok.Generated;

public final class MouseSensitivityUtils implements MinecraftAccess {
   private static final double ROTATION_STEP_SCALE = 0.15;
   private static final double SENSITIVITY_SCALE = 0.6F;
   private static final double SENSITIVITY_OFFSET = 0.2F;
   private static final double SENSITIVITY_EXPONENT = 3.0;
   private static final double SENSITIVITY_CUBIC_SCALE = 8.0;
   private static final String UTILITY_CONSTRUCTOR_MESSAGE = "This is a utility class and cannot be instantiated";

   public static float getSensitivityScale() {
      double sensitivity = mc.options.sensitivity().get();
      return (float)(Math.pow(sensitivity * SENSITIVITY_SCALE + SENSITIVITY_OFFSET, SENSITIVITY_EXPONENT) * SENSITIVITY_CUBIC_SCALE);
   }

   public static float countRotationSteps(float rotationDelta) {
      return Math.round(rotationDelta / getRotationStep());
   }

   @Generated
   private MouseSensitivityUtils() {
      throw new UnsupportedOperationException(UTILITY_CONSTRUCTOR_MESSAGE);
   }

   public static float getRotationStep() {
      return (float)(getSensitivityScale() * ROTATION_STEP_SCALE);
   }

   public static float quantizeRotation(float rotationDelta) {
      return countRotationSteps(rotationDelta) * getRotationStep();
   }
}
