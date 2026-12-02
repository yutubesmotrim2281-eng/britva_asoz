package baritone.api.pathing.calc;

import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.movement.IMovement;
import baritone.api.utils.BetterBlockPos;
import java.util.HashSet;
import java.util.List;

public interface IPath {
   default BetterBlockPos getSrc() {
      return this.positions().get(0);
   }

   Goal getGoal();

   int getNumNodesConsidered();

   List<IMovement> movements();

   default IPath staticCutoff(Goal arg0_m7e9696f7d3952b59) {
      throw new UnsupportedOperationException();
   }

   default IPath postProcess() {
      throw new UnsupportedOperationException();
   }

   default void sanityCheck() {
      List<BetterBlockPos> local1_1_m6f8c897d8dfa5a72 = this.positions();
      List<IMovement> local2_2_m6f8c897d8dfa5a72 = this.movements();
      if (!this.getSrc().equals(local1_1_m6f8c897d8dfa5a72.get(0))) {
         throw new IllegalStateException("Start node does not equal first path element");
      }

      if (!this.getDest().equals(local1_1_m6f8c897d8dfa5a72.get(local1_1_m6f8c897d8dfa5a72.size() - 1))) {
         throw new IllegalStateException("End node does not equal last path element");
      }

      if (local1_1_m6f8c897d8dfa5a72.size() != local2_2_m6f8c897d8dfa5a72.size() + 1) {
         throw new IllegalStateException("Size of path array is unexpected");
      }

      HashSet<BetterBlockPos> local3_6_m6f8c897d8dfa5a72 = new HashSet<>();

      for (int local4_7_m6f8c897d8dfa5a72 = 0; local4_7_m6f8c897d8dfa5a72 < local1_1_m6f8c897d8dfa5a72.size() - 1; local4_7_m6f8c897d8dfa5a72++) {
         BetterBlockPos local5_8_m6f8c897d8dfa5a72 = local1_1_m6f8c897d8dfa5a72.get(local4_7_m6f8c897d8dfa5a72);
         BetterBlockPos local6_9_m6f8c897d8dfa5a72 = local1_1_m6f8c897d8dfa5a72.get(local4_7_m6f8c897d8dfa5a72 + 1);
         IMovement local7_10_m6f8c897d8dfa5a72 = local2_2_m6f8c897d8dfa5a72.get(local4_7_m6f8c897d8dfa5a72);
         if (!local5_8_m6f8c897d8dfa5a72.equals(local7_10_m6f8c897d8dfa5a72.getSrc())) {
            throw new IllegalStateException("Path source is not equal to the movement source");
         }

         if (!local6_9_m6f8c897d8dfa5a72.equals(local7_10_m6f8c897d8dfa5a72.getDest())) {
            throw new IllegalStateException("Path destination is not equal to the movement destination");
         }

         if (local3_6_m6f8c897d8dfa5a72.contains(local5_8_m6f8c897d8dfa5a72)) {
            throw new IllegalStateException("Path doubles back on itself, making a loop");
         }

         local3_6_m6f8c897d8dfa5a72.add(local5_8_m6f8c897d8dfa5a72);
      }
   }

   default BetterBlockPos getDest() {
      List<BetterBlockPos> local1_1_m7a8608476718bd71 = this.positions();
      return local1_1_m7a8608476718bd71.get(local1_1_m7a8608476718bd71.size() - 1);
   }

   default int length() {
      return this.positions().size();
   }

   default IPath cutoffAtLoadedChunks(Object arg0_md0eaf546f3fe438a) {
      throw new UnsupportedOperationException();
   }

   default double ticksRemainingFrom(int arg0_me1e72f2a351db319) {
      double local2_1_me1e72f2a351db319 = 0.0;
      List<IMovement> local4_2_me1e72f2a351db319 = this.movements();

      for (int local5_3_me1e72f2a351db319 = arg0_me1e72f2a351db319;
         local5_3_me1e72f2a351db319 < local4_2_me1e72f2a351db319.size();
         local5_3_me1e72f2a351db319++
      ) {
         local2_1_me1e72f2a351db319 += local4_2_me1e72f2a351db319.get(local5_3_me1e72f2a351db319).getCost();
      }

      return local2_1_me1e72f2a351db319;
   }

   List<BetterBlockPos> positions();
}
