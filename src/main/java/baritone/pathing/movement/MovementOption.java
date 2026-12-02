package baritone.pathing.movement;

import baritone.api.utils.input.Input;
import java.util.stream.Stream;
import net.minecraft.util.Mth;

public record MovementOption(Input input1, Input input2, float motionX, float motionZ) {
   private static final float SPRINT_MULTIPLIER = 1.3F;

   public static Stream<MovementOption> getOptions(float arg0_m2eddac11ae012ac2, float arg1_m2eddac11ae012ac2, boolean arg2_m2eddac11ae012ac2) {
      return Stream.of(
         new MovementOption(
            Input.MOVE_FORWARD,
            arg2_m2eddac11ae012ac2 ? arg0_m2eddac11ae012ac2 * 1.3F : arg0_m2eddac11ae012ac2,
            arg2_m2eddac11ae012ac2 ? arg1_m2eddac11ae012ac2 * 1.3F : arg1_m2eddac11ae012ac2
         ),
         new MovementOption(Input.MOVE_BACK, -arg0_m2eddac11ae012ac2, -arg1_m2eddac11ae012ac2),
         new MovementOption(Input.MOVE_LEFT, -arg1_m2eddac11ae012ac2, arg0_m2eddac11ae012ac2),
         new MovementOption(Input.MOVE_RIGHT, arg1_m2eddac11ae012ac2, -arg0_m2eddac11ae012ac2),
         new MovementOption(
            Input.MOVE_FORWARD,
            Input.MOVE_LEFT,
            (arg2_m2eddac11ae012ac2 ? arg0_m2eddac11ae012ac2 * 1.3F : arg0_m2eddac11ae012ac2) - arg1_m2eddac11ae012ac2,
            (arg2_m2eddac11ae012ac2 ? arg1_m2eddac11ae012ac2 * 1.3F : arg1_m2eddac11ae012ac2) + arg0_m2eddac11ae012ac2
         ),
         new MovementOption(
            Input.MOVE_FORWARD,
            Input.MOVE_RIGHT,
            (arg2_m2eddac11ae012ac2 ? arg0_m2eddac11ae012ac2 * 1.3F : arg0_m2eddac11ae012ac2) + arg1_m2eddac11ae012ac2,
            (arg2_m2eddac11ae012ac2 ? arg1_m2eddac11ae012ac2 * 1.3F : arg1_m2eddac11ae012ac2) - arg0_m2eddac11ae012ac2
         ),
         new MovementOption(
            Input.MOVE_BACK, Input.MOVE_LEFT, -arg0_m2eddac11ae012ac2 - arg1_m2eddac11ae012ac2, -arg1_m2eddac11ae012ac2 + arg0_m2eddac11ae012ac2
         ),
         new MovementOption(
            Input.MOVE_BACK, Input.MOVE_RIGHT, -arg0_m2eddac11ae012ac2 + arg1_m2eddac11ae012ac2, -arg1_m2eddac11ae012ac2 - arg0_m2eddac11ae012ac2
         )
      );
   }

   public float distanceToSq(float arg0_m771a52aedeb486a2, float arg1_m771a52aedeb486a2) {
      return Mth.abs(this.motionX() - arg0_m771a52aedeb486a2) + Mth.abs(this.motionZ() - arg1_m771a52aedeb486a2);
   }

   public void setInputs(MovementState arg0_mb6c206a214369f1b) {
      if (this.input1 != null) {
         arg0_mb6c206a214369f1b.setInput(this.input1, true);
      }

      if (this.input2 != null) {
         arg0_mb6c206a214369f1b.setInput(this.input2, true);
      }
   }

   public MovementOption(Input arg0_m5b95cc1b745296dd, float arg1_m5b95cc1b745296dd, float arg2_m5b95cc1b745296dd) {
      this(arg0_m5b95cc1b745296dd, null, arg1_m5b95cc1b745296dd, arg2_m5b95cc1b745296dd);
   }
}
