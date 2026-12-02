package baritone.pathing.movement;

import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.Rotation;
import baritone.api.utils.input.Input;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class MovementState {
   private MovementStatus status;
   private MovementState.MovementTarget target = new MovementState.MovementTarget();
   private final Map<Input, Boolean> inputState = new HashMap<>();
   private HumanGaze.Mode gaze = HumanGaze.Mode.PRECISE;
   private boolean gazeLocked;
   private boolean ownSwim;

   public HumanGaze.Mode gazeMode() {
      return this.gaze;
   }

   public MovementState ownSwim() {
      this.ownSwim = true;
      return this;
   }

   public Map<Input, Boolean> getInputStates() {
      return this.inputState;
   }

   public MovementState needPreciseGaze() {
      this.gaze = HumanGaze.Mode.PRECISE;
      this.gazeLocked = true;
      return this;
   }

   public MovementState setTarget(MovementState.MovementTarget arg0_m42760edfe4030db5) {
      this.target = arg0_m42760edfe4030db5;
      return this;
   }

   public boolean ownsSwim() {
      return this.ownSwim;
   }

   public MovementState gaze(HumanGaze.Mode arg0_m74057bd1735b053e) {
      if (!this.gazeLocked) {
         this.gaze = arg0_m74057bd1735b053e;
      }

      return this;
   }

   public MovementState.MovementTarget getTarget() {
      return this.target;
   }

   public void resetGaze() {
      this.ownSwim = false;
      this.gaze = HumanGaze.Mode.PRECISE;
      this.gazeLocked = false;
   }

   public boolean gazeLocked() {
      return this.gazeLocked;
   }

   public MovementState setInput(Input arg0_m122bef934ed40192, boolean arg1_m122bef934ed40192) {
      this.inputState.put(arg0_m122bef934ed40192, arg1_m122bef934ed40192);
      return this;
   }

   public MovementStatus getStatus() {
      return this.status;
   }

   public MovementState setStatus(MovementStatus arg0_m1698ff68650c05eb) {
      this.status = arg0_m1698ff68650c05eb;
      return this;
   }

   public static class MovementTarget {
      public Rotation rotation;
      private boolean forceRotations;

      public MovementTarget() {
         this(null, false);
      }

      public final Optional<Rotation> getRotation() {
         return Optional.ofNullable(this.rotation);
      }

      public boolean hasToForceRotations() {
         return this.forceRotations;
      }

      public MovementTarget(Rotation arg0_m091447d386ec8675, boolean arg1_m091447d386ec8675) {
         this.rotation = arg0_m091447d386ec8675;
         this.forceRotations = arg1_m091447d386ec8675;
      }
   }
}
