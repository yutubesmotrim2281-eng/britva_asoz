package britva.client.util.rotation;

import britva.client.event.Subscribe;
import britva.client.event.impl.CameraSetupEvent;
import britva.client.event.impl.MouseTurnEvent;
import britva.client.util.math.MutableVec2;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import lombok.Generated;
import net.minecraft.util.Mth;

public class CameraRotationHandler extends RotationHandler {
   private static final Set<Object> owners = Collections.newSetFromMap(new WeakHashMap<>());
   private static float yaw;
   private static float pitch;
   private static float overrideYaw;
   private static float overridePitch;
   private static WeakReference<Object> overrideOwner = new WeakReference<>(null);
   private static BooleanSupplier overrideMouseInputEnabled;
   private static final double OVERRIDE_PITCH_MOUSE_SCALE = 0.15;
   private static final float OVERRIDE_MIN_PITCH = -90.0F;
   private static final float OVERRIDE_MAX_PITCH = 90.0F;
   private static final double OVERRIDE_YAW_MOUSE_SCALE = 0.15;
   private static final double PITCH_MOUSE_SCALE = 0.15;
   private static final float MIN_PITCH = -90.0F;
   private static final float MAX_PITCH = 90.0F;
   private static final double YAW_MOUSE_SCALE = 0.15;

   @Generated
   public static float getYaw() {
      return yaw;
   }

   public static boolean hasOverrideOwner() {
      return overrideOwner.get() != null;
   }

   @Subscribe
   public void onCameraSetup(CameraSetupEvent event) {
      if (hasOverrideOwner()) {
         if (!shouldHandleMouseInput()) {
            yaw = event.getRotation().x;
            pitch = event.getRotation().y;
         }

         event.setRotation(new MutableVec2(overrideYaw, overridePitch));
      } else if (hasOwners()) {
         event.setRotation(new MutableVec2(yaw, pitch));
      } else {
         yaw = event.getRotation().x;
         pitch = event.getRotation().y;
      }
   }

   public static void addOwner(Object owner) {
      if (owner != null) {
         owners.add(owner);
      }
   }

   public static boolean hasOwner(Object owner) {
      return owner != null && owners.contains(owner);
   }

   public static void clearOwners() {
      overrideOwner = new WeakReference<>(null);
      overrideMouseInputEnabled = null;
      owners.clear();
   }

   public static float getOverridePitch() {
      return overridePitch;
   }

   @Generated
   public static void setPitch(float pitchValue) {
      pitch = pitchValue;
   }

   public static float getOverrideYaw() {
      return overrideYaw;
   }

   @Generated
   public static float getPitch() {
      return pitch;
   }

   public static boolean shouldHandleMouseInput() {
      return !hasOwners() ? false : !hasOverrideOwner() || isOverrideMouseInputEnabled();
   }

   public static void setOverride(Object owner, float yaw, float pitch, BooleanSupplier mouseInputEnabled) {
      if (owner != null) {
         overrideYaw = yaw;
         overridePitch = pitch;
         overrideOwner = new WeakReference<>(owner);
         overrideMouseInputEnabled = mouseInputEnabled;
         owners.add(owner);
      }
   }

   public static void acquireOwner(Object owner, float initialYaw, float initialPitch) {
      if (owner != null) {
         if (owners.isEmpty()) {
            yaw = initialYaw;
            pitch = initialPitch;
         }

         owners.add(owner);
      }
   }

   public static boolean hasOwners() {
      return !owners.isEmpty();
   }

   public static void clearOverride(Object owner) {
      if (owner != null && overrideOwner.get() == owner) {
         overrideOwner = new WeakReference<>(null);
         overrideMouseInputEnabled = null;
      }
   }

   @Generated
   public static void setYaw(float yawValue) {
      yaw = yawValue;
   }

   @Subscribe
   public void onMouseTurn(MouseTurnEvent event) {
      if (shouldHandleMouseInput()) {
         if (hasOverrideOwner()) {
            overridePitch = Mth.clamp((float)(overridePitch + event.getPitchDelta() * OVERRIDE_PITCH_MOUSE_SCALE), OVERRIDE_MIN_PITCH, OVERRIDE_MAX_PITCH);
            overrideYaw = (float)(overrideYaw + event.getYawDelta() * OVERRIDE_YAW_MOUSE_SCALE);
         } else {
            this.applyMouseDelta(event.getYawDelta(), event.getPitchDelta());
         }

         event.cancel();
      }
   }

   private static boolean isOverrideMouseInputEnabled() {
      return hasOverrideOwner() && overrideMouseInputEnabled != null && overrideMouseInputEnabled.getAsBoolean();
   }

   private void applyMouseDelta(double yawDelta, double pitchDelta) {
      pitch = Mth.clamp((float)(pitch + pitchDelta * PITCH_MOUSE_SCALE), MIN_PITCH, MAX_PITCH);
      yaw = (float)(yaw + yawDelta * YAW_MOUSE_SCALE);
   }

   public static void removeOwner(Object owner) {
      if (owner != null) {
         clearOverride(owner);
         owners.remove(owner);
      }
   }
}
