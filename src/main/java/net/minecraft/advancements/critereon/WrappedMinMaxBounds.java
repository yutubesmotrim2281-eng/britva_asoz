package net.minecraft.advancements.critereon;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.GsonHelper;

public record WrappedMinMaxBounds(@Nullable Float min, @Nullable Float max) {
   public static final WrappedMinMaxBounds ANY = new WrappedMinMaxBounds(null, null);
   public static final SimpleCommandExceptionType ERROR_INTS_ONLY = new SimpleCommandExceptionType(Component.translatable("argument.range.ints"));

   public static WrappedMinMaxBounds fromReader(StringReader arg0_madf7ea187e5fac83, boolean arg1_madf7ea187e5fac83) throws CommandSyntaxException {
      return fromReader(arg0_madf7ea187e5fac83, arg1_madf7ea187e5fac83, arg0_mc6edfdd2f801b018 -> arg0_mc6edfdd2f801b018);
   }

   private static boolean isAllowedNumber(StringReader arg0_mdbe80a913da89741, boolean arg1_mdbe80a913da89741) {
      char local2_1_mdbe80a913da89741 = arg0_mdbe80a913da89741.peek();
      if ((local2_1_mdbe80a913da89741 < '0' || local2_1_mdbe80a913da89741 > '9') && local2_1_mdbe80a913da89741 != '-') {
         return arg1_mdbe80a913da89741 && local2_1_mdbe80a913da89741 == '.'
            ? !arg0_mdbe80a913da89741.canRead(2) || arg0_mdbe80a913da89741.peek(1) != '.'
            : false;
      } else {
         return true;
      }
   }

   public static WrappedMinMaxBounds atMost(float arg0_m630017777b696519) {
      return new WrappedMinMaxBounds(null, arg0_m630017777b696519);
   }

   public boolean matches(float arg0_m07bafb5c9c8d9fd0) {
      if (this.min != null && this.max != null && this.min > this.max && this.min > arg0_m07bafb5c9c8d9fd0 && this.max < arg0_m07bafb5c9c8d9fd0) {
         return false;
      } else {
         return this.min != null && this.min > arg0_m07bafb5c9c8d9fd0 ? false : this.max == null || !(this.max < arg0_m07bafb5c9c8d9fd0);
      }
   }

   public static WrappedMinMaxBounds between(float arg0_m4e28f72d6cbb9362, float arg1_m4e28f72d6cbb9362) {
      return new WrappedMinMaxBounds(arg0_m4e28f72d6cbb9362, arg1_m4e28f72d6cbb9362);
   }

   public static WrappedMinMaxBounds atLeast(float arg0_m58c330357a457dbb) {
      return new WrappedMinMaxBounds(arg0_m58c330357a457dbb, null);
   }

   @Nullable
   private static Float optionallyFormat(@Nullable Float arg0_m07de2f6bc9499406, Function<Float, Float> arg1_m07de2f6bc9499406) {
      return arg0_m07de2f6bc9499406 == null ? null : arg1_m07de2f6bc9499406.apply(arg0_m07de2f6bc9499406);
   }

   public static WrappedMinMaxBounds fromJson(@Nullable JsonElement arg0_m69a4812515317e6f) {
      if (arg0_m69a4812515317e6f == null || arg0_m69a4812515317e6f.isJsonNull()) {
         return ANY;
      } else if (GsonHelper.isNumberValue(arg0_m69a4812515317e6f)) {
         float local1_3_m69a4812515317e6f = GsonHelper.convertToFloat(arg0_m69a4812515317e6f, "value");
         return new WrappedMinMaxBounds(local1_3_m69a4812515317e6f, local1_3_m69a4812515317e6f);
      } else {
         JsonObject local1_5_m69a4812515317e6f = GsonHelper.convertToJsonObject(arg0_m69a4812515317e6f, "value");
         Float local2_8_m69a4812515317e6f = local1_5_m69a4812515317e6f.has("min") ? GsonHelper.getAsFloat(local1_5_m69a4812515317e6f, "min") : null;
         Float local3_11_m69a4812515317e6f = local1_5_m69a4812515317e6f.has("max") ? GsonHelper.getAsFloat(local1_5_m69a4812515317e6f, "max") : null;
         return new WrappedMinMaxBounds(local2_8_m69a4812515317e6f, local3_11_m69a4812515317e6f);
      }
   }

   public JsonElement serializeToJson() {
      if (this == ANY) {
         return JsonNull.INSTANCE;
      }

      if (this.min != null && this.max != null && this.min.equals(this.max)) {
         return new JsonPrimitive(this.min);
      }

      JsonObject local1_3_md48a6d96822a8742 = new JsonObject();
      if (this.min != null) {
         local1_3_md48a6d96822a8742.addProperty("min", this.min);
      }

      if (this.max != null) {
         local1_3_md48a6d96822a8742.addProperty("max", this.min);
      }

      return local1_3_md48a6d96822a8742;
   }

   public boolean matchesSqr(double arg0_m9606492c9a42d4e0) {
      if (this.min != null
         && this.max != null
         && this.min > this.max
         && this.min * this.min > arg0_m9606492c9a42d4e0
         && this.max * this.max < arg0_m9606492c9a42d4e0) {
         return false;
      } else {
         return this.min != null && this.min * this.min > arg0_m9606492c9a42d4e0 ? false : this.max == null || !(this.max * this.max < arg0_m9606492c9a42d4e0);
      }
   }

   public static WrappedMinMaxBounds exactly(float arg0_m7f82a7c8de185971) {
      return new WrappedMinMaxBounds(arg0_m7f82a7c8de185971, arg0_m7f82a7c8de185971);
   }

   @Nullable
   private static Float readNumber(StringReader arg0_m3bbc83326616d6a0, boolean arg1_m3bbc83326616d6a0) throws CommandSyntaxException {
      int local2_1_m3bbc83326616d6a0 = arg0_m3bbc83326616d6a0.getCursor();

      while (arg0_m3bbc83326616d6a0.canRead() && isAllowedNumber(arg0_m3bbc83326616d6a0, arg1_m3bbc83326616d6a0)) {
         arg0_m3bbc83326616d6a0.skip();
      }

      String local3_3_m3bbc83326616d6a0 = arg0_m3bbc83326616d6a0.getString().substring(local2_1_m3bbc83326616d6a0, arg0_m3bbc83326616d6a0.getCursor());
      if (local3_3_m3bbc83326616d6a0.isEmpty()) {
         return null;
      }

      try {
         return Float.parseFloat(local3_3_m3bbc83326616d6a0);
      } catch (NumberFormatException local4_7_m3bbc83326616d6a0) {
         if (arg1_m3bbc83326616d6a0) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidDouble().createWithContext(arg0_m3bbc83326616d6a0, local3_3_m3bbc83326616d6a0);
         } else {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidInt().createWithContext(arg0_m3bbc83326616d6a0, local3_3_m3bbc83326616d6a0);
         }
      }
   }

   public static WrappedMinMaxBounds fromReader(
      StringReader arg0_me6bd3e30002372c5, boolean arg1_me6bd3e30002372c5, Function<Float, Float> arg2_me6bd3e30002372c5
   ) throws CommandSyntaxException {
      if (!arg0_me6bd3e30002372c5.canRead()) {
         throw MinMaxBounds.ERROR_EMPTY.createWithContext(arg0_me6bd3e30002372c5);
      }

      int local3_2_me6bd3e30002372c5 = arg0_me6bd3e30002372c5.getCursor();
      Float local4_3_me6bd3e30002372c5 = optionallyFormat(readNumber(arg0_me6bd3e30002372c5, arg1_me6bd3e30002372c5), arg2_me6bd3e30002372c5);
      Float local5_4_me6bd3e30002372c5;
      if (arg0_me6bd3e30002372c5.canRead(2) && arg0_me6bd3e30002372c5.peek() == '.' && arg0_me6bd3e30002372c5.peek(1) == '.') {
         arg0_me6bd3e30002372c5.skip();
         arg0_me6bd3e30002372c5.skip();
         local5_4_me6bd3e30002372c5 = optionallyFormat(readNumber(arg0_me6bd3e30002372c5, arg1_me6bd3e30002372c5), arg2_me6bd3e30002372c5);
         if (local4_3_me6bd3e30002372c5 == null && local5_4_me6bd3e30002372c5 == null) {
            arg0_me6bd3e30002372c5.setCursor(local3_2_me6bd3e30002372c5);
            throw MinMaxBounds.ERROR_EMPTY.createWithContext(arg0_me6bd3e30002372c5);
         }
      } else {
         if (!arg1_me6bd3e30002372c5 && arg0_me6bd3e30002372c5.canRead() && arg0_me6bd3e30002372c5.peek() == '.') {
            arg0_me6bd3e30002372c5.setCursor(local3_2_me6bd3e30002372c5);
            throw ERROR_INTS_ONLY.createWithContext(arg0_me6bd3e30002372c5);
         }

         local5_4_me6bd3e30002372c5 = local4_3_me6bd3e30002372c5;
      }

      if (local4_3_me6bd3e30002372c5 == null && local5_4_me6bd3e30002372c5 == null) {
         arg0_me6bd3e30002372c5.setCursor(local3_2_me6bd3e30002372c5);
         throw MinMaxBounds.ERROR_EMPTY.createWithContext(arg0_me6bd3e30002372c5);
      } else {
         return new WrappedMinMaxBounds(local4_3_me6bd3e30002372c5, local5_4_me6bd3e30002372c5);
      }
   }
}
