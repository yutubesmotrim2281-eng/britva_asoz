package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;

public class IntegerArgumentInfo implements ArgumentTypeInfo<IntegerArgumentType, IntegerArgumentInfo.Template> {
   public void serializeToJson(IntegerArgumentInfo.Template arg0_m5b285f14d8238b07, JsonObject arg1_m5b285f14d8238b07) {
      if (arg0_m5b285f14d8238b07.min != Integer.MIN_VALUE) {
         arg1_m5b285f14d8238b07.addProperty("min", arg0_m5b285f14d8238b07.min);
      }

      if (arg0_m5b285f14d8238b07.max != Integer.MAX_VALUE) {
         arg1_m5b285f14d8238b07.addProperty("max", arg0_m5b285f14d8238b07.max);
      }
   }

   public IntegerArgumentInfo.Template unpack(IntegerArgumentType arg0_mb0baec7f814ab382) {
      return new IntegerArgumentInfo.Template(arg0_mb0baec7f814ab382.getMinimum(), arg0_mb0baec7f814ab382.getMaximum());
   }

   public void serializeToNetwork(IntegerArgumentInfo.Template arg0_m0e590011e2cb1384, FriendlyByteBuf arg1_m0e590011e2cb1384) {
      boolean local3_3_m0e590011e2cb1384 = arg0_m0e590011e2cb1384.min != Integer.MIN_VALUE;
      boolean local4_6_m0e590011e2cb1384 = arg0_m0e590011e2cb1384.max != Integer.MAX_VALUE;
      arg1_m0e590011e2cb1384.writeByte(ArgumentUtils.createNumberFlags(local3_3_m0e590011e2cb1384, local4_6_m0e590011e2cb1384));
      if (local3_3_m0e590011e2cb1384) {
         arg1_m0e590011e2cb1384.writeInt(arg0_m0e590011e2cb1384.min);
      }

      if (local4_6_m0e590011e2cb1384) {
         arg1_m0e590011e2cb1384.writeInt(arg0_m0e590011e2cb1384.max);
      }
   }

   public IntegerArgumentInfo.Template deserializeFromNetwork(FriendlyByteBuf arg0_m36841a2f0f0118b6) {
      byte local2_1_m36841a2f0f0118b6 = arg0_m36841a2f0f0118b6.readByte();
      int local3_4_m36841a2f0f0118b6 = ArgumentUtils.numberHasMin(local2_1_m36841a2f0f0118b6) ? arg0_m36841a2f0f0118b6.readInt() : Integer.MIN_VALUE;
      int local4_7_m36841a2f0f0118b6 = ArgumentUtils.numberHasMax(local2_1_m36841a2f0f0118b6) ? arg0_m36841a2f0f0118b6.readInt() : Integer.MAX_VALUE;
      return new IntegerArgumentInfo.Template(local3_4_m36841a2f0f0118b6, local4_7_m36841a2f0f0118b6);
   }

   public final class Template implements ArgumentTypeInfo.Template<IntegerArgumentType> {
      final int min;
      final int max;

      Template(int arg1_mbbbd7897bb6e2a7a, int arg2_mbbbd7897bb6e2a7a) {
         this.min = arg1_mbbbd7897bb6e2a7a;
         this.max = arg2_mbbbd7897bb6e2a7a;
      }

      @Override
      public ArgumentTypeInfo<IntegerArgumentType, ?> type() {
         return IntegerArgumentInfo.this;
      }

      public IntegerArgumentType instantiate(CommandBuildContext arg0_mcf89c5bc297bf1d3) {
         return IntegerArgumentType.integer(this.min, this.max);
      }
   }
}
