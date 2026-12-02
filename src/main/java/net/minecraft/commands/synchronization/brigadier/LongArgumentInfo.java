package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;

public class LongArgumentInfo implements ArgumentTypeInfo<LongArgumentType, LongArgumentInfo.Template> {
   public void serializeToNetwork(LongArgumentInfo.Template arg0_m16be3a29f20740bb, FriendlyByteBuf arg1_m16be3a29f20740bb) {
      boolean local3_3_m16be3a29f20740bb = arg0_m16be3a29f20740bb.min != Long.MIN_VALUE;
      boolean local4_6_m16be3a29f20740bb = arg0_m16be3a29f20740bb.max != Long.MAX_VALUE;
      arg1_m16be3a29f20740bb.writeByte(ArgumentUtils.createNumberFlags(local3_3_m16be3a29f20740bb, local4_6_m16be3a29f20740bb));
      if (local3_3_m16be3a29f20740bb) {
         arg1_m16be3a29f20740bb.writeLong(arg0_m16be3a29f20740bb.min);
      }

      if (local4_6_m16be3a29f20740bb) {
         arg1_m16be3a29f20740bb.writeLong(arg0_m16be3a29f20740bb.max);
      }
   }

   public LongArgumentInfo.Template deserializeFromNetwork(FriendlyByteBuf arg0_m05df60c6aa8c0830) {
      byte local2_1_m05df60c6aa8c0830 = arg0_m05df60c6aa8c0830.readByte();
      long local3_4_m05df60c6aa8c0830 = ArgumentUtils.numberHasMin(local2_1_m05df60c6aa8c0830) ? arg0_m05df60c6aa8c0830.readLong() : Long.MIN_VALUE;
      long local5_7_m05df60c6aa8c0830 = ArgumentUtils.numberHasMax(local2_1_m05df60c6aa8c0830) ? arg0_m05df60c6aa8c0830.readLong() : Long.MAX_VALUE;
      return new LongArgumentInfo.Template(local3_4_m05df60c6aa8c0830, local5_7_m05df60c6aa8c0830);
   }

   public void serializeToJson(LongArgumentInfo.Template arg0_mf56a452c9b82d980, JsonObject arg1_mf56a452c9b82d980) {
      if (arg0_mf56a452c9b82d980.min != Long.MIN_VALUE) {
         arg1_mf56a452c9b82d980.addProperty("min", arg0_mf56a452c9b82d980.min);
      }

      if (arg0_mf56a452c9b82d980.max != Long.MAX_VALUE) {
         arg1_mf56a452c9b82d980.addProperty("max", arg0_mf56a452c9b82d980.max);
      }
   }

   public LongArgumentInfo.Template unpack(LongArgumentType arg0_mbdc30f2a1e4e93a9) {
      return new LongArgumentInfo.Template(arg0_mbdc30f2a1e4e93a9.getMinimum(), arg0_mbdc30f2a1e4e93a9.getMaximum());
   }

   public final class Template implements ArgumentTypeInfo.Template<LongArgumentType> {
      final long min;
      final long max;

      public LongArgumentType instantiate(CommandBuildContext arg0_mf832462772b6f6a6) {
         return LongArgumentType.longArg(this.min, this.max);
      }

      Template(long arg1_m9d780f9ff138105a, long arg2_m9d780f9ff138105a) {
         this.min = arg1_m9d780f9ff138105a;
         this.max = arg2_m9d780f9ff138105a;
      }

      @Override
      public ArgumentTypeInfo<LongArgumentType, ?> type() {
         return LongArgumentInfo.this;
      }
   }
}
