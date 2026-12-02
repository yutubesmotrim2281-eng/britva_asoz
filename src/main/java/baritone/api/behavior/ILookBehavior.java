package baritone.api.behavior;

import baritone.api.behavior.look.IAimProcessor;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.Rotation;
import net.minecraft.world.phys.Vec3;

public interface ILookBehavior extends IBehavior {
   IAimProcessor getAimProcessor();

   default boolean rotationsSettled() {
      return this.rotationsSettled(0.75F);
   }

   default boolean rotationsSettled(float arg0_m6ba903e9b4360e50) {
      return true;
   }

   default boolean yawSettled(float arg0_m811f69c71635036c) {
      return true;
   }

   default void gazeHint(HumanGaze.Mode arg0_m16ef4a68a9b571f8, Vec3 arg1_m16ef4a68a9b571f8) {
   }

   void updateTarget(Rotation var1, boolean var2);
}
