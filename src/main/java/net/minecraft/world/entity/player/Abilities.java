package net.minecraft.world.entity.player;

import net.minecraft.nbt.CompoundTag;

public class Abilities {
   public boolean invulnerable;
   public boolean flying;
   public boolean mayfly;
   public boolean instabuild;
   public boolean mayBuild = true;
   private float flyingSpeed = 0.05F;
   private float walkingSpeed = 0.1F;

   public void addSaveData(CompoundTag arg0_m5853f10e7fc66746) {
      CompoundTag local2_1_m5853f10e7fc66746 = new CompoundTag();
      local2_1_m5853f10e7fc66746.putBoolean("invulnerable", this.invulnerable);
      local2_1_m5853f10e7fc66746.putBoolean("flying", this.flying);
      local2_1_m5853f10e7fc66746.putBoolean("mayfly", this.mayfly);
      local2_1_m5853f10e7fc66746.putBoolean("instabuild", this.instabuild);
      local2_1_m5853f10e7fc66746.putBoolean("mayBuild", this.mayBuild);
      local2_1_m5853f10e7fc66746.putFloat("flySpeed", this.flyingSpeed);
      local2_1_m5853f10e7fc66746.putFloat("walkSpeed", this.walkingSpeed);
      arg0_m5853f10e7fc66746.put("abilities", local2_1_m5853f10e7fc66746);
   }

   public void setWalkingSpeed(float arg0_m80e676e3098f6b25) {
      this.walkingSpeed = arg0_m80e676e3098f6b25;
   }

   public void loadSaveData(CompoundTag arg0_mfcd1d94aaf68681a) {
      if (arg0_mfcd1d94aaf68681a.contains("abilities", 10)) {
         CompoundTag local2_1_mfcd1d94aaf68681a = arg0_mfcd1d94aaf68681a.getCompound("abilities");
         this.invulnerable = local2_1_mfcd1d94aaf68681a.getBoolean("invulnerable");
         this.flying = local2_1_mfcd1d94aaf68681a.getBoolean("flying");
         this.mayfly = local2_1_mfcd1d94aaf68681a.getBoolean("mayfly");
         this.instabuild = local2_1_mfcd1d94aaf68681a.getBoolean("instabuild");
         if (local2_1_mfcd1d94aaf68681a.contains("flySpeed", 99)) {
            this.flyingSpeed = local2_1_mfcd1d94aaf68681a.getFloat("flySpeed");
            this.walkingSpeed = local2_1_mfcd1d94aaf68681a.getFloat("walkSpeed");
         }

         if (local2_1_mfcd1d94aaf68681a.contains("mayBuild", 1)) {
            this.mayBuild = local2_1_mfcd1d94aaf68681a.getBoolean("mayBuild");
         }
      }
   }

   public float getFlyingSpeed() {
      return this.flyingSpeed;
   }

   public float getWalkingSpeed() {
      return this.walkingSpeed;
   }

   public void setFlyingSpeed(float arg0_m0878da8bca2f9f2a) {
      this.flyingSpeed = arg0_m0878da8bca2f9f2a;
   }
}
