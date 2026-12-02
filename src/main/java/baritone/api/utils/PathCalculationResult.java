package baritone.api.utils;

import baritone.api.pathing.calc.IPath;
import java.util.Objects;
import java.util.Optional;

public class PathCalculationResult {
   private final IPath path;
   private final PathCalculationResult.Type type;

   public PathCalculationResult(PathCalculationResult.Type arg0_mbd3906351de56308, IPath arg1_mbd3906351de56308) {
      Objects.requireNonNull(arg0_mbd3906351de56308);
      this.path = arg1_mbd3906351de56308;
      this.type = arg0_mbd3906351de56308;
   }

   public final Optional<IPath> getPath() {
      return Optional.ofNullable(this.path);
   }

   public PathCalculationResult(PathCalculationResult.Type arg0_mbb83952fc7e2548f) {
      this(arg0_mbb83952fc7e2548f, null);
   }

   public final PathCalculationResult.Type getType() {
      return this.type;
   }

   public enum Type {
      SUCCESS_TO_GOAL,
      SUCCESS_SEGMENT,
      FAILURE,
      CANCELLATION,
      EXCEPTION;
   }
}
