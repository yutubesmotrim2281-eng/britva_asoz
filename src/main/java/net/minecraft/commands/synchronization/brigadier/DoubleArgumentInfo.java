package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;

public class DoubleArgumentInfo implements ArgumentTypeInfo<DoubleArgumentType, DoubleArgumentInfo.Template> {
   public void serializeToNetwork(DoubleArgumentInfo.Template arg0_m6d28d14433a84057, FriendlyByteBuf arg1_m6d28d14433a84057) {
      boolean local3_3_m6d28d14433a84057 = arg0_m6d28d14433a84057.min != -Double.MAX_VALUE;
      boolean local4_6_m6d28d14433a84057 = arg0_m6d28d14433a84057.max != Double.MAX_VALUE;
      arg1_m6d28d14433a84057.writeByte(ArgumentUtils.createNumberFlags(local3_3_m6d28d14433a84057, local4_6_m6d28d14433a84057));
      if (local3_3_m6d28d14433a84057) {
         arg1_m6d28d14433a84057.writeDouble(arg0_m6d28d14433a84057.min);
      }

      if (local4_6_m6d28d14433a84057) {
         arg1_m6d28d14433a84057.writeDouble(arg0_m6d28d14433a84057.max);
      }
   }

   public DoubleArgumentInfo.Template unpack(DoubleArgumentType arg0_m894eb0fc242fc8db) {
      return new DoubleArgumentInfo.Template(arg0_m894eb0fc242fc8db.getMinimum(), arg0_m894eb0fc242fc8db.getMaximum());
   }

   public void serializeToJson(DoubleArgumentInfo.Template arg0_m4e8278b5eabbffbf, JsonObject arg1_m4e8278b5eabbffbf) {
      if (arg0_m4e8278b5eabbffbf.min != -Double.MAX_VALUE) {
         arg1_m4e8278b5eabbffbf.addProperty("min", arg0_m4e8278b5eabbffbf.min);
      }

      if (arg0_m4e8278b5eabbffbf.max != Double.MAX_VALUE) {
         arg1_m4e8278b5eabbffbf.addProperty("max", arg0_m4e8278b5eabbffbf.max);
      }
   }

   public DoubleArgumentInfo.Template deserializeFromNetwork(FriendlyByteBuf arg0_m1998a6e064dbde2b) {
      byte local2_1_m1998a6e064dbde2b = arg0_m1998a6e064dbde2b.readByte();
      double local3_4_m1998a6e064dbde2b = ArgumentUtils.numberHasMin(local2_1_m1998a6e064dbde2b) ? arg0_m1998a6e064dbde2b.readDouble() : -Double.MAX_VALUE;
      double local5_7_m1998a6e064dbde2b = ArgumentUtils.numberHasMax(local2_1_m1998a6e064dbde2b) ? arg0_m1998a6e064dbde2b.readDouble() : Double.MAX_VALUE;
      return new DoubleArgumentInfo.Template(local3_4_m1998a6e064dbde2b, local5_7_m1998a6e064dbde2b);
   }

   public final class Template implements ArgumentTypeInfo.Template<DoubleArgumentType> {
      final double min;
      final double max;

      @Override
      public ArgumentTypeInfo<DoubleArgumentType, ?> type() {
         return DoubleArgumentInfo.this;
      }

      Template(double arg1_m529c0a8e7a3df435, double arg2_m529c0a8e7a3df435) {
         this.min = arg1_m529c0a8e7a3df435;
         this.max = arg2_m529c0a8e7a3df435;
      }

      public DoubleArgumentType instantiate(CommandBuildContext arg0_mf804ad7f5ec36b97) {
         return DoubleArgumentType.doubleArg(this.min, this.max);
      }
   }
}
