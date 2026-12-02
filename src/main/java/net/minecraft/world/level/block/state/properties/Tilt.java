package net.minecraft.world.level.block.state.properties;

import net.minecraft.util.StringRepresentable;

public enum Tilt implements StringRepresentable {
   NONE("none", true),
   UNSTABLE("unstable", false),
   PARTIAL("partial", true),
   FULL("full", true);

   private final String name;
   private final boolean causesVibration;

   Tilt(String arg2_m799d8c87966ef361, boolean arg3_m799d8c87966ef361) {
      this.name = arg2_m799d8c87966ef361;
      this.causesVibration = arg3_m799d8c87966ef361;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   public boolean causesVibration() {
      return this.causesVibration;
   }
}
