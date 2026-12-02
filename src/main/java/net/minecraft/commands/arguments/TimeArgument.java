package net.minecraft.commands.arguments;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

public class TimeArgument implements ArgumentType<Integer> {
   private static final Collection<String> EXAMPLES = Arrays.asList("0d", "0s", "0t", "0");
   private static final SimpleCommandExceptionType ERROR_INVALID_UNIT = new SimpleCommandExceptionType(Component.translatable("argument.time.invalid_unit"));
   private static final Dynamic2CommandExceptionType ERROR_TICK_COUNT_TOO_LOW = new Dynamic2CommandExceptionType(
      (arg0_m87dca2eb1abf0c27, arg1_m87dca2eb1abf0c27) -> Component.translatableEscape(
         "argument.time.tick_count_too_low", arg1_m87dca2eb1abf0c27, arg0_m87dca2eb1abf0c27
      )
   );
   private static final Object2IntMap<String> UNITS = new Object2IntOpenHashMap<>();
   final int minimum;

   public static TimeArgument time(int arg0_m4edde41eaffe410d) {
      return new TimeArgument(arg0_m4edde41eaffe410d);
   }

   static {
      UNITS.put("d", 24000);
      UNITS.put("s", 20);
      UNITS.put("t", 1);
      UNITS.put("", 1);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m09e26154897734a0, SuggestionsBuilder arg1_m09e26154897734a0) {
      StringReader local3_1_m09e26154897734a0 = new StringReader(arg1_m09e26154897734a0.getRemaining());

      try {
         local3_1_m09e26154897734a0.readFloat();
      } catch (CommandSyntaxException local4_4_m09e26154897734a0) {
         return arg1_m09e26154897734a0.buildFuture();
      }

      return SharedSuggestionProvider.suggest(
         UNITS.keySet(), arg1_m09e26154897734a0.createOffset(arg1_m09e26154897734a0.getStart() + local3_1_m09e26154897734a0.getCursor())
      );
   }

   public static TimeArgument time() {
      return new TimeArgument(0);
   }

   public Integer parse(StringReader arg0_mffcf202672d6a1f5) throws CommandSyntaxException {
      float local2_1_mffcf202672d6a1f5 = arg0_mffcf202672d6a1f5.readFloat();
      String local3_2_mffcf202672d6a1f5 = arg0_mffcf202672d6a1f5.readUnquotedString();
      int local4_3_mffcf202672d6a1f5 = UNITS.getOrDefault(local3_2_mffcf202672d6a1f5, 0);
      if (local4_3_mffcf202672d6a1f5 == 0) {
         throw ERROR_INVALID_UNIT.createWithContext(arg0_mffcf202672d6a1f5);
      } else {
         int local5_5_mffcf202672d6a1f5 = Math.round(local2_1_mffcf202672d6a1f5 * local4_3_mffcf202672d6a1f5);
         if (local5_5_mffcf202672d6a1f5 < this.minimum) {
            throw ERROR_TICK_COUNT_TOO_LOW.createWithContext(arg0_mffcf202672d6a1f5, local5_5_mffcf202672d6a1f5, this.minimum);
         } else {
            return local5_5_mffcf202672d6a1f5;
         }
      }
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   private TimeArgument(int arg0_m2374f631483c61d1) {
      this.minimum = arg0_m2374f631483c61d1;
   }

   public static class Info implements ArgumentTypeInfo<TimeArgument, TimeArgument.Info.Template> {
      public TimeArgument.Info.Template deserializeFromNetwork(FriendlyByteBuf arg0_m65f27b5613c7f926) {
         int local2_1_m65f27b5613c7f926 = arg0_m65f27b5613c7f926.readInt();
         return new TimeArgument.Info.Template(local2_1_m65f27b5613c7f926);
      }

      public void serializeToNetwork(TimeArgument.Info.Template arg0_me42299f8fc543ad1, FriendlyByteBuf arg1_me42299f8fc543ad1) {
         arg1_me42299f8fc543ad1.writeInt(arg0_me42299f8fc543ad1.min);
      }

      public void serializeToJson(TimeArgument.Info.Template arg0_mc2c9f771a34309f1, JsonObject arg1_mc2c9f771a34309f1) {
         arg1_mc2c9f771a34309f1.addProperty("min", arg0_mc2c9f771a34309f1.min);
      }

      public TimeArgument.Info.Template unpack(TimeArgument arg0_mccf9c42ef2766c65) {
         return new TimeArgument.Info.Template(arg0_mccf9c42ef2766c65.minimum);
      }

      public final class Template implements ArgumentTypeInfo.Template<TimeArgument> {
         final int min;

         public TimeArgument instantiate(CommandBuildContext arg0_m682da9026d5cf2e1) {
            return TimeArgument.time(this.min);
         }

         Template(int arg1_m34b4fb399423dfc9) {
            this.min = arg1_m34b4fb399423dfc9;
         }

         @Override
         public ArgumentTypeInfo<TimeArgument, ?> type() {
            return Info.this;
         }
      }
   }
}
