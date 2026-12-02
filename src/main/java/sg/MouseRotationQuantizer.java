package sg;

import lombok.Generated;
import net.minecraft.client.Minecraft;

public final class MouseRotationQuantizer {
   private static final double ROTATION_SCALE = 0.15;
   private static final double SENSITIVITY_SCALE = 0.6;
   private static final double SENSITIVITY_OFFSET = 0.2;
   private static final float CUBIC_SCALE = 8.0F;
   private static final String UTILITY_CONSTRUCTOR_MESSAGE = "This is a utility class and cannot be instantiated";

   public static float getRotationStep() {
      return (float)(getSensitivityMultiplier() * ROTATION_SCALE);
   }

   public static float quantizeDelta(float delta) {
      return getRoundedStepCount(delta) * getRotationStep();
   }

   public static float getSensitivityMultiplier() {
      double sensitivity = Minecraft.getInstance().options.sensitivity().get();
      float scaledSensitivity;
      return (scaledSensitivity = (float)(sensitivity * SENSITIVITY_SCALE + SENSITIVITY_OFFSET)) * scaledSensitivity * scaledSensitivity * CUBIC_SCALE;
   }

   @Generated
   private MouseRotationQuantizer() {
      throw new UnsupportedOperationException(UTILITY_CONSTRUCTOR_MESSAGE);
   }

   public static float getRoundedStepCount(float delta) {
      return Math.round(delta / getRotationStep());
   }
}
