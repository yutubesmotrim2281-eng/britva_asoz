package sg;

public final class PathFailureClassifier {
   private static final long MAX_FAILURE_AGE_MS = 3000L;

   private PathFailureClassifier() {
   }

   public static sg.PathFailureClassifier.Verdict classify(
      long failedAtMillis,
      long handledFailureMillis,
      long nowMillis,
      int[] failedGoal,
      int[] currentGoal,
      boolean carrotGoal,
      boolean evasionGoal,
      boolean pathStartWalkable,
      boolean sameTarget,
      boolean fidgetPlan
   ) {
      if (failedAtMillis > 0L && failedAtMillis > handledFailureMillis) {
         if (nowMillis - failedAtMillis > MAX_FAILURE_AGE_MS) {
            return sg.PathFailureClassifier.Verdict.NONE;
         } else if (failedGoal == null
            || currentGoal == null
            || failedGoal[0] != currentGoal[0]
            || failedGoal[1] != currentGoal[1]
            || failedGoal[2] != currentGoal[2]) {
            return sg.PathFailureClassifier.Verdict.OTHER;
         } else if (carrotGoal) {
            return sg.PathFailureClassifier.Verdict.CARROT;
         } else if (!pathStartWalkable) {
            return sg.PathFailureClassifier.Verdict.START;
         } else if (evasionGoal) {
            return sg.PathFailureClassifier.Verdict.EVADE;
         } else {
            return sameTarget && !fidgetPlan ? sg.PathFailureClassifier.Verdict.BLOCK : sg.PathFailureClassifier.Verdict.NONE;
         }
      } else {
         return sg.PathFailureClassifier.Verdict.NONE;
      }
   }

   public enum Verdict {
      NONE,
      OTHER,
      CARROT,
      START,
      EVADE,
      BLOCK;
   }
}
