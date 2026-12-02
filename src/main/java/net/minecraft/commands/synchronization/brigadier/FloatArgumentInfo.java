package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;

public class FloatArgumentInfo implements ArgumentTypeInfo<FloatArgumentType, FloatArgumentInfo.Template> {
   public FloatArgumentInfo.Template deserializeFromNetwork(FriendlyByteBuf arg0_m26fb07e358c1a41f) {
      byte local2_1_m26fb07e358c1a41f = arg0_m26fb07e358c1a41f.readByte();
      float local3_4_m26fb07e358c1a41f = ArgumentUtils.numberHasMin(local2_1_m26fb07e358c1a41f) ? arg0_m26fb07e358c1a41f.readFloat() : -Float.MAX_VALUE;
      float local4_7_m26fb07e358c1a41f = ArgumentUtils.numberHasMax(local2_1_m26fb07e358c1a41f) ? arg0_m26fb07e358c1a41f.readFloat() : Float.MAX_VALUE;
      return new FloatArgumentInfo.Template(local3_4_m26fb07e358c1a41f, local4_7_m26fb07e358c1a41f);
   }

   public FloatArgumentInfo.Template unpack(FloatArgumentType arg0_mc1149a582b24253c) {
      return new FloatArgumentInfo.Template(arg0_mc1149a582b24253c.getMinimum(), arg0_mc1149a582b24253c.getMaximum());
   }

   public void serializeToNetwork(FloatArgumentInfo.Template arg0_m8370d0512b509cce, FriendlyByteBuf arg1_m8370d0512b509cce) {
      boolean local3_3_m8370d0512b509cce = arg0_m8370d0512b509cce.min != -Float.MAX_VALUE;
      boolean local4_6_m8370d0512b509cce = arg0_m8370d0512b509cce.max != Float.MAX_VALUE;
      arg1_m8370d0512b509cce.writeByte(ArgumentUtils.createNumberFlags(local3_3_m8370d0512b509cce, local4_6_m8370d0512b509cce));
      if (local3_3_m8370d0512b509cce) {
         arg1_m8370d0512b509cce.writeFloat(arg0_m8370d0512b509cce.min);
      }

      if (local4_6_m8370d0512b509cce) {
         arg1_m8370d0512b509cce.writeFloat(arg0_m8370d0512b509cce.max);
      }
   }

   public void serializeToJson(FloatArgumentInfo.Template arg0_m9729f155fe7b3a2e, JsonObject arg1_m9729f155fe7b3a2e) {
      if (arg0_m9729f155fe7b3a2e.min != -Float.MAX_VALUE) {
         arg1_m9729f155fe7b3a2e.addProperty("min", arg0_m9729f155fe7b3a2e.min);
      }

      if (arg0_m9729f155fe7b3a2e.max != Float.MAX_VALUE) {
         arg1_m9729f155fe7b3a2e.addProperty("max", arg0_m9729f155fe7b3a2e.max);
      }
   }

   public final class Template implements ArgumentTypeInfo.Template<FloatArgumentType> {
      final float min;
      final float max;

      public FloatArgumentType instantiate(CommandBuildContext arg0_m8e7ab42b558c4c9c) {
         return FloatArgumentType.floatArg(this.min, this.max);
      }

      Template(float arg1_m3a6a66b0495a3c3c, float arg2_m3a6a66b0495a3c3c) {
         this.min = arg1_m3a6a66b0495a3c3c;
         this.max = arg2_m3a6a66b0495a3c3c;
      }

      @Override
      public ArgumentTypeInfo<FloatArgumentType, ?> type() {
         return FloatArgumentInfo.this;
      }
   }
}
