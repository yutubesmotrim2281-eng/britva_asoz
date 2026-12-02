package sg;

import net.minecraft.client.CameraType;
import net.minecraft.world.phys.Vec3;

public class FpvDroneState {
   public sg.FpvDroneState.Phase phase = sg.FpvDroneState.Phase.OFF;
   public int ageTicks;
   public int phaseTicks;
   public Vec3 position = Vec3.ZERO;
   public Vec3 previousPosition = Vec3.ZERO;
   public Vec3 velocity = Vec3.ZERO;
   public float yaw;
   public float previousYaw;
   public float pitch;
   public float previousPitch;
   public float roll;
   public float previousRoll;
   public float bodyPitch;
   public float previousBodyPitch;
   public float throttle;
   public boolean armed;
   public float smoothedYawRate;
   public float rollVelocity;
   public float bodyPitchVelocity;
   public float boost;
   public Vec3 trickMotionOffset = Vec3.ZERO;
   public sg.FpvDroneState.Trick trick = sg.FpvDroneState.Trick.NONE;
   public int trickTicks;
   public int trickDirection;
   public float trickAngularSpeed;
   public float trickRoll;
   public float previousTrickRoll;
   public float trickPitch;
   public float previousTrickPitch;
   public float rotorPhase;
   public float previousRotorPhase;
   public float signalStrength = 1.0F;
   public float batteryCharge = 1.0F;
   public double travelledDistance;
   public double maximumSpeed;
   public Vec3 explosionPosition = Vec3.ZERO;
   public Vec3 explosionDirection = new Vec3(0.0, 0.0, 1.0);
   public CameraType previousCameraType;

   public void setPhase(sg.FpvDroneState.Phase phase) {
      this.phase = phase;
      this.phaseTicks = 0;
   }

   public void capturePreviousState() {
      this.previousPosition = this.position;
      this.previousYaw = this.yaw;
      this.previousPitch = this.pitch;
      this.previousRoll = this.roll;
      this.previousBodyPitch = this.bodyPitch;
      this.previousRotorPhase = this.rotorPhase;
      this.previousTrickRoll = this.trickRoll;
      this.previousTrickPitch = this.trickPitch;
   }

   public Vec3 interpolatedForward(float partialTick) {
      float yawRadians = sg.AnimationMath.toRadians(this.interpolatedYaw(partialTick));
      float pitchRadians = sg.AnimationMath.toRadians(this.interpolatedPitch(partialTick));
      float pitchCosine = (float)Math.cos(pitchRadians);
      return new Vec3(
         -Math.sin(yawRadians) * pitchCosine,
         -Math.sin(pitchRadians),
         Math.cos(yawRadians) * pitchCosine
      );
   }

   public float interpolatedTrickRoll(float partialTick) {
      return sg.AnimationMath.lerp(this.previousTrickRoll, this.trickRoll, partialTick);
   }

   public Vec3 forward() {
      float yawRadians = sg.AnimationMath.toRadians(this.yaw);
      float pitchRadians = sg.AnimationMath.toRadians(this.pitch);
      float pitchCosine = (float)Math.cos(pitchRadians);
      return new Vec3(
         -Math.sin(yawRadians) * pitchCosine,
         -Math.sin(pitchRadians),
         Math.cos(yawRadians) * pitchCosine
      );
   }

   public float interpolatedRotorPhase(float partialTick) {
      return sg.AnimationMath.lerp(this.previousRotorPhase, this.rotorPhase, partialTick);
   }

   public double speed() {
      return this.velocity.length();
   }

   public float interpolatedPitch(float partialTick) {
      return sg.AnimationMath.lerp(this.previousPitch, this.pitch, partialTick);
   }

   public Vec3 horizontalForward() {
      float yawRadians = sg.AnimationMath.toRadians(this.yaw);
      return new Vec3(-Math.sin(yawRadians), 0.0, Math.cos(yawRadians));
   }

   public void reset() {
      this.phase = sg.FpvDroneState.Phase.OFF;
      this.ageTicks = this.phaseTicks = 0;
      this.position = this.previousPosition = Vec3.ZERO;
      this.velocity = Vec3.ZERO;
      this.yaw = this.previousYaw = this.pitch = this.previousPitch = this.roll = this.previousRoll = 0.0F;
      this.bodyPitch = this.previousBodyPitch = 0.0F;
      this.throttle = 0.0F;
      this.armed = false;
      this.smoothedYawRate = 0.0F;
      this.rollVelocity = this.bodyPitchVelocity = 0.0F;
      this.boost = 0.0F;
      this.trickMotionOffset = Vec3.ZERO;
      this.trick = sg.FpvDroneState.Trick.NONE;
      this.trickTicks = this.trickDirection = 0;
      this.trickAngularSpeed = 0.0F;
      this.trickRoll = this.previousTrickRoll = this.trickPitch = this.previousTrickPitch = 0.0F;
      this.rotorPhase = this.previousRotorPhase = 0.0F;
      this.signalStrength = 1.0F;
      this.batteryCharge = 1.0F;
      this.travelledDistance = 0.0;
      this.maximumSpeed = 0.0;
   }

   public float interpolatedTrickPitch(float partialTick) {
      return sg.AnimationMath.lerp(this.previousTrickPitch, this.trickPitch, partialTick);
   }

   public float interpolatedYaw(float partialTick) {
      return sg.AnimationMath.angleLerp(this.previousYaw, this.yaw, partialTick);
   }

   public Vec3 interpolatedPosition(float partialTick) {
      return new Vec3(
         sg.AnimationMath.lerp(this.previousPosition.x, this.position.x, partialTick),
         sg.AnimationMath.lerp(this.previousPosition.y, this.position.y, partialTick),
         sg.AnimationMath.lerp(this.previousPosition.z, this.position.z, partialTick)
      );
   }

   public float interpolatedRoll(float partialTick) {
      return sg.AnimationMath.angleLerp(this.previousRoll, this.roll, partialTick);
   }

   public Vec3 horizontalRight() {
      float yawRadians = sg.AnimationMath.toRadians(this.yaw);
      return new Vec3(-((float)Math.cos(yawRadians)), 0.0, -((float)Math.sin(yawRadians)));
   }

   public float interpolatedBodyPitch(float partialTick) {
      return sg.AnimationMath.lerp(this.previousBodyPitch, this.bodyPitch, partialTick);
   }

   public enum Phase {
      OFF,
      LAUNCH,
      FLY,
      FAILSAFE,
      CRASHED,
      EXPLODING,
      RETURNING;
   }

   public enum Trick {
      NONE,
      ROLL,
      FLIP;
   }
}
