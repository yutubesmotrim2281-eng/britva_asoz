package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PlayerMoveEvent extends CancellableEvent {
   private Vec3 startPosition;
   private Vec3 endPosition;
   private Vec3 movement;
   private boolean verticalCollisionBelow;
   private AABB boundingBox;
   private boolean ignoreHorizontalCollisions;
   private boolean ignoreVerticalCollisions;
   private boolean horizontalCollision;
   private boolean verticalCollision;

   @Generated
   public boolean isVerticalCollision() {
      return this.verticalCollision;
   }

   @Generated
   public Vec3 getStartPosition() {
      return this.startPosition;
   }

   @Generated
   public Vec3 getEndPosition() {
      return this.endPosition;
   }

   @Generated
   public void setEndPosition(Vec3 endPosition) {
      this.endPosition = endPosition;
   }

   @Generated
   public void setStartPosition(Vec3 startPosition) {
      this.startPosition = startPosition;
   }

   @Generated
   public Vec3 getMovement() {
      return this.movement;
   }

   @Generated
   public void setIgnoreHorizontalCollisions(boolean ignoreHorizontalCollisions) {
      this.ignoreHorizontalCollisions = ignoreHorizontalCollisions;
   }

   @Generated
   public boolean isHorizontalCollision() {
      return this.horizontalCollision;
   }

   @Generated
   public void setMovement(Vec3 movement) {
      this.movement = movement;
   }

   @Generated
   public boolean isVerticalCollisionBelow() {
      return this.verticalCollisionBelow;
   }

   @Generated
   public void setVerticalCollisionBelow(boolean verticalCollisionBelow) {
      this.verticalCollisionBelow = verticalCollisionBelow;
   }

   @Generated
   public void setBoundingBox(AABB boundingBox) {
      this.boundingBox = boundingBox;
   }

   @Generated
   public boolean isIgnoreVerticalCollisions() {
      return this.ignoreVerticalCollisions;
   }

   @Generated
   public void setHorizontalCollision(boolean horizontalCollision) {
      this.horizontalCollision = horizontalCollision;
   }

   @Generated
   public void setVerticalCollision(boolean verticalCollision) {
      this.verticalCollision = verticalCollision;
   }

   @Generated
   public void setIgnoreVerticalCollisions(boolean ignoreVerticalCollisions) {
      this.ignoreVerticalCollisions = ignoreVerticalCollisions;
   }

   @Generated
   public PlayerMoveEvent(
      Vec3 startPosition,
      Vec3 endPosition,
      Vec3 movement,
      boolean verticalCollisionBelow,
      AABB boundingBox,
      boolean ignoreHorizontalCollisions,
      boolean ignoreVerticalCollisions,
      boolean horizontalCollision,
      boolean verticalCollision
   ) {
      this.startPosition = startPosition;
      this.endPosition = endPosition;
      this.movement = movement;
      this.verticalCollisionBelow = verticalCollisionBelow;
      this.boundingBox = boundingBox;
      this.ignoreHorizontalCollisions = ignoreHorizontalCollisions;
      this.ignoreVerticalCollisions = ignoreVerticalCollisions;
      this.horizontalCollision = horizontalCollision;
      this.verticalCollision = verticalCollision;
   }

   @Generated
   public AABB getBoundingBox() {
      return this.boundingBox;
   }

   @Generated
   public boolean isIgnoreHorizontalCollisions() {
      return this.ignoreHorizontalCollisions;
   }
}
