package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class MovementInputEvent extends CancellableEvent {
   private float forwardImpulse;
   private float leftImpulse;
   private boolean jump;
   private boolean shift;
   private boolean forward;
   private boolean backward;
   private boolean right;
   private boolean left;
   private boolean sprint;

   @Generated
   public void setShift(boolean shift) {
      this.shift = shift;
   }

   @Generated
   public void setForwardImpulse(float forwardImpulse) {
      this.forwardImpulse = forwardImpulse;
   }

   @Generated
   public void setBackward(boolean backward) {
      this.backward = backward;
   }

   @Generated
   public float getForwardImpulse() {
      return this.forwardImpulse;
   }

   @Generated
   public boolean isShift() {
      return this.shift;
   }

   @Generated
   public void setRight(boolean right) {
      this.right = right;
   }

   @Generated
   public void setSprint(boolean sprint) {
      this.sprint = sprint;
   }

   @Generated
   public void setLeft(boolean left) {
      this.left = left;
   }

   @Generated
   public boolean isBackward() {
      return this.backward;
   }

   @Generated
   public boolean isForward() {
      return this.forward;
   }

   @Generated
   public boolean isSprint() {
      return this.sprint;
   }

   @Generated
   public void setForward(boolean forward) {
      this.forward = forward;
   }

   public MovementInputEvent(
      float forwardImpulse,
      float leftImpulse,
      boolean jump,
      boolean shift,
      boolean forward,
      boolean backward,
      boolean right,
      boolean left,
      boolean sprint
   ) {
      this.forwardImpulse = forwardImpulse;
      this.leftImpulse = leftImpulse;
      this.jump = jump;
      this.shift = shift;
      this.forward = forward;
      this.backward = backward;
      this.right = right;
      this.left = left;
      this.sprint = sprint;
   }

   @Generated
   public void setJump(boolean jump) {
      this.jump = jump;
   }

   @Generated
   public float getLeftImpulse() {
      return this.leftImpulse;
   }

   @Generated
   public void setLeftImpulse(float leftImpulse) {
      this.leftImpulse = leftImpulse;
   }

   @Generated
   public boolean isJump() {
      return this.jump;
   }

   @Generated
   public boolean isRight() {
      return this.right;
   }

   @Generated
   public boolean isLeft() {
      return this.left;
   }
}
