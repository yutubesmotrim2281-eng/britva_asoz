package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.world.entity.LivingEntity;

public class MoveControlEvent extends CancellableEvent {
   private boolean forward;
   private boolean left;
   private boolean backward;
   private boolean right;
   private boolean jump;
   private boolean shift;
   private LivingEntity entity;
   private boolean sprinting;
   private MoveControlEvent.MovementControlType type;

   @Generated
   public void setShift(boolean shift) {
      this.shift = shift;
   }

   @Generated
   public MoveControlEvent(
      boolean forward,
      boolean left,
      boolean backward,
      boolean right,
      boolean jump,
      boolean shift,
      LivingEntity entity,
      boolean sprinting,
      MoveControlEvent.MovementControlType type
   ) {
      this.forward = forward;
      this.left = left;
      this.backward = backward;
      this.right = right;
      this.jump = jump;
      this.shift = shift;
      this.entity = entity;
      this.sprinting = sprinting;
      this.type = type;
   }

   @Generated
   @Override
   public String toString() {
      return "MoveControlEvent(w="
         + this.isForward()
         + ", a="
         + this.isLeft()
         + ", s="
         + this.isBackward()
         + ", d="
         + this.isRight()
         + ", jump="
         + this.isJump()
         + ", shift="
         + this.isShift()
         + ", entity="
         + this.getEntity()
         + ", sprinting="
         + this.isSprinting()
         + ", type="
         + this.getType()
         + ")";
   }

   @Generated
   public void setJump(boolean jump) {
      this.jump = jump;
   }

   public boolean isInputControl() {
      return this.type == MoveControlEvent.MovementControlType.input;
   }

   @Generated
   public boolean isJump() {
      return this.jump;
   }

   @Generated
   public boolean isSprinting() {
      return this.sprinting;
   }

   @Generated
   public void setEntity(LivingEntity entity) {
      this.entity = entity;
   }

   @Generated
   public void setType(MoveControlEvent.MovementControlType type) {
      this.type = type;
   }

   @Generated
   public boolean isForward() {
      return this.forward;
   }

   @Generated
   public MoveControlEvent.MovementControlType getType() {
      return this.type;
   }

   @Generated
   public void setLeft(boolean left) {
      this.left = left;
   }

   @Generated
   public boolean isShift() {
      return this.shift;
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof MoveControlEvent;
   }

   @Generated
   public LivingEntity getEntity() {
      return this.entity;
   }

   @Generated
   public void setBackward(boolean backward) {
      this.backward = backward;
   }

   public void readPhysicalMovementKeys() {
      long windowHandle = Minecraft.getInstance().getWindow().getWindow();
      Options options = Minecraft.getInstance().options;
      this.forward = InputConstants.isKeyDown(windowHandle, options.keyUp.key.getValue());
      this.left = InputConstants.isKeyDown(windowHandle, options.keyLeft.key.getValue());
      this.backward = InputConstants.isKeyDown(windowHandle, options.keyDown.key.getValue());
      this.right = InputConstants.isKeyDown(windowHandle, options.keyRight.key.getValue());
      this.jump = InputConstants.isKeyDown(windowHandle, options.keyJump.key.getValue());
   }

   @Generated
   public void setForward(boolean forward) {
      this.forward = forward;
   }

   @Generated
   public void setSprinting(boolean sprinting) {
      this.sprinting = sprinting;
   }

   @Generated
   @Override
   public boolean equals(Object other) {
      if (other == this) {
         return true;
      } else if (!(other instanceof MoveControlEvent event)) {
         return false;
      } else if (!event.canEqual(this)) {
         return false;
      } else if (this.isForward() != event.isForward()) {
         return false;
      } else if (this.isLeft() != event.isLeft()) {
         return false;
      } else if (this.isBackward() != event.isBackward()) {
         return false;
      } else if (this.isRight() != event.isRight()) {
         return false;
      } else if (this.isJump() != event.isJump()) {
         return false;
      } else if (this.isShift() != event.isShift()) {
         return false;
      } else if (this.isSprinting() != event.isSprinting()) {
         return false;
      } else {
         Object thisEntity = this.getEntity();
         Object otherEntity = event.getEntity();
         if (thisEntity == null ? otherEntity == null : thisEntity.equals(otherEntity)) {
            Object thisType = this.getType();
            Object otherType = event.getType();
            return thisType == null ? otherType == null : thisType.equals(otherType);
         } else {
            return false;
         }
      }
   }

   public void clearDirectionalMovement() {
      this.forward = this.left = this.backward = this.right = false;
   }

   public boolean isSprintControl() {
      return this.type == MoveControlEvent.MovementControlType.sprint;
   }

   @Generated
   @Override
   public int hashCode() {
      int prime = 59;
      int result = 1;
      result = result * 59 + (this.isForward() ? 79 : 97);
      result = result * 59 + (this.isLeft() ? 79 : 97);
      result = result * 59 + (this.isBackward() ? 79 : 97);
      result = result * 59 + (this.isRight() ? 79 : 97);
      result = result * 59 + (this.isJump() ? 79 : 97);
      result = result * 59 + (this.isShift() ? 79 : 97);
      result = result * 59 + (this.isSprinting() ? 79 : 97);
      Object entityValue = this.getEntity();
      result = result * 59 + (entityValue == null ? 43 : entityValue.hashCode());
      Object typeValue = this.getType();
      return result * 59 + (typeValue == null ? 43 : typeValue.hashCode());
   }

   public MoveControlEvent(
      boolean forward,
      boolean left,
      boolean backward,
      boolean right,
      boolean jump,
      boolean shift
   ) {
      this(
         forward,
         left,
         backward,
         right,
         jump,
         shift,
         null,
         false,
         MoveControlEvent.MovementControlType.input
      );
   }

   @Generated
   public boolean isLeft() {
      return this.left;
   }

   @Generated
   public void setRight(boolean right) {
      this.right = right;
   }

   @Generated
   public boolean isBackward() {
      return this.backward;
   }

   @Generated
   public boolean isRight() {
      return this.right;
   }

   public enum MovementControlType {
      input,
      sprint;
   }
}
