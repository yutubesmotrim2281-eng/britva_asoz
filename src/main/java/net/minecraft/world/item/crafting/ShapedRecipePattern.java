package net.minecraft.world.item.crafting;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.chars.CharArraySet;
import it.unimi.dsi.fastutil.chars.CharSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;

public final class ShapedRecipePattern {
   private static final int MAX_SIZE = 3;
   public static final char EMPTY_SLOT = ' ';
   public static final MapCodec<ShapedRecipePattern> MAP_CODEC = ShapedRecipePattern.Data.MAP_CODEC
      .flatXmap(
         ShapedRecipePattern::unpack,
         arg0_m2ebfa097a44db725 -> arg0_m2ebfa097a44db725.data
            .map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> "Cannot encode unpacked recipe"))
      );
   public static final StreamCodec<RegistryFriendlyByteBuf, ShapedRecipePattern> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      arg0_m1d27a66afe415863 -> arg0_m1d27a66afe415863.width,
      ByteBufCodecs.VAR_INT,
      arg0_mce54e21037cc399c -> arg0_mce54e21037cc399c.height,
      Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()),
      arg0_m12fc43ace06c792c -> arg0_m12fc43ace06c792c.ingredients,
      ShapedRecipePattern::createFromNetwork
   );
   private final int width;
   private final int height;
   private final List<Optional<Ingredient>> ingredients;
   private final Optional<ShapedRecipePattern.Data> data;
   private final int ingredientCount;
   private final boolean symmetrical;

   public static ShapedRecipePattern of(Map<Character, Ingredient> arg0_m2af92b516ab62095, String... arg1_m2af92b516ab62095) {
      return of(arg0_m2af92b516ab62095, List.of(arg1_m2af92b516ab62095));
   }

   public static ShapedRecipePattern of(Map<Character, Ingredient> arg0_me5db69b19d22128f, List<String> arg1_me5db69b19d22128f) {
      ShapedRecipePattern.Data local2_1_me5db69b19d22128f = new ShapedRecipePattern.Data(arg0_me5db69b19d22128f, arg1_me5db69b19d22128f);
      return unpack(local2_1_me5db69b19d22128f).getOrThrow();
   }

   public boolean matches(CraftingInput arg0_m0cfa561c0b0208f4) {
      if (arg0_m0cfa561c0b0208f4.ingredientCount() != this.ingredientCount) {
         return false;
      }

      if (arg0_m0cfa561c0b0208f4.width() == this.width && arg0_m0cfa561c0b0208f4.height() == this.height) {
         if (!this.symmetrical && this.matches(arg0_m0cfa561c0b0208f4, true)) {
            return true;
         }

         if (this.matches(arg0_m0cfa561c0b0208f4, false)) {
            return true;
         }
      }

      return false;
   }

   private static ShapedRecipePattern createFromNetwork(
      Integer arg0_mbf8f036fe87a1102, Integer arg1_mbf8f036fe87a1102, List<Optional<Ingredient>> arg2_mbf8f036fe87a1102
   ) {
      return new ShapedRecipePattern(arg0_mbf8f036fe87a1102, arg1_mbf8f036fe87a1102, arg2_mbf8f036fe87a1102, Optional.empty());
   }

   @VisibleForTesting
   static String[] shrink(List<String> arg0_mae346797a16b8646) {
      int local1_1_mae346797a16b8646 = Integer.MAX_VALUE;
      int local2_2_mae346797a16b8646 = 0;
      int local3_3_mae346797a16b8646 = 0;
      int local4_4_mae346797a16b8646 = 0;

      for (int local5_5_mae346797a16b8646 = 0; local5_5_mae346797a16b8646 < arg0_mae346797a16b8646.size(); local5_5_mae346797a16b8646++) {
         String local6_6_mae346797a16b8646 = arg0_mae346797a16b8646.get(local5_5_mae346797a16b8646);
         local1_1_mae346797a16b8646 = Math.min(local1_1_mae346797a16b8646, firstNonEmpty(local6_6_mae346797a16b8646));
         int local7_7_mae346797a16b8646 = lastNonEmpty(local6_6_mae346797a16b8646);
         local2_2_mae346797a16b8646 = Math.max(local2_2_mae346797a16b8646, local7_7_mae346797a16b8646);
         if (local7_7_mae346797a16b8646 < 0) {
            if (local3_3_mae346797a16b8646 == local5_5_mae346797a16b8646) {
               local3_3_mae346797a16b8646++;
            }

            local4_4_mae346797a16b8646++;
         } else {
            local4_4_mae346797a16b8646 = 0;
         }
      }

      if (arg0_mae346797a16b8646.size() == local4_4_mae346797a16b8646) {
         return new String[0];
      }

      String[] local5_13_mae346797a16b8646 = new String[arg0_mae346797a16b8646.size() - local4_4_mae346797a16b8646 - local3_3_mae346797a16b8646];

      for (int local6_14_mae346797a16b8646 = 0; local6_14_mae346797a16b8646 < local5_13_mae346797a16b8646.length; local6_14_mae346797a16b8646++) {
         local5_13_mae346797a16b8646[local6_14_mae346797a16b8646] = arg0_mae346797a16b8646.get(local6_14_mae346797a16b8646 + local3_3_mae346797a16b8646)
            .substring(local1_1_mae346797a16b8646, local2_2_mae346797a16b8646 + 1);
      }

      return local5_13_mae346797a16b8646;
   }

   private static int lastNonEmpty(String arg0_m44b1337577a808be) {
      int local1_1_m44b1337577a808be = arg0_m44b1337577a808be.length() - 1;

      while (local1_1_m44b1337577a808be >= 0 && arg0_m44b1337577a808be.charAt(local1_1_m44b1337577a808be) == ' ') {
         local1_1_m44b1337577a808be--;
      }

      return local1_1_m44b1337577a808be;
   }

   private boolean matches(CraftingInput arg0_m80201e22773e938a, boolean arg1_m80201e22773e938a) {
      for (int local3_1_m80201e22773e938a = 0; local3_1_m80201e22773e938a < this.height; local3_1_m80201e22773e938a++) {
         for (int local4_2_m80201e22773e938a = 0; local4_2_m80201e22773e938a < this.width; local4_2_m80201e22773e938a++) {
            Optional<Ingredient> local5_3_m80201e22773e938a;
            if (arg1_m80201e22773e938a) {
               local5_3_m80201e22773e938a = this.ingredients.get(this.width - local4_2_m80201e22773e938a - 1 + local3_1_m80201e22773e938a * this.width);
            } else {
               local5_3_m80201e22773e938a = this.ingredients.get(local4_2_m80201e22773e938a + local3_1_m80201e22773e938a * this.width);
            }

            ItemStack local6_6_m80201e22773e938a = arg0_m80201e22773e938a.getItem(local4_2_m80201e22773e938a, local3_1_m80201e22773e938a);
            if (!Ingredient.testOptionalIngredient(local5_3_m80201e22773e938a, local6_6_m80201e22773e938a)) {
               return false;
            }
         }
      }

      return true;
   }

   public int height() {
      return this.height;
   }

   private static DataResult<ShapedRecipePattern> unpack(ShapedRecipePattern.Data arg0_m99174732437abe6f) {
      String[] local1_1_m99174732437abe6f = shrink(arg0_m99174732437abe6f.pattern);
      int local2_2_m99174732437abe6f = local1_1_m99174732437abe6f[0].length();
      int local3_3_m99174732437abe6f = local1_1_m99174732437abe6f.length;
      List<Optional<Ingredient>> local4_4_m99174732437abe6f = new ArrayList<>(local2_2_m99174732437abe6f * local3_3_m99174732437abe6f);
      CharSet local5_5_m99174732437abe6f = new CharArraySet(arg0_m99174732437abe6f.key.keySet());

      for (String local9_7_m99174732437abe6f : local1_1_m99174732437abe6f) {
         for (int local10_8_m99174732437abe6f = 0; local10_8_m99174732437abe6f < local9_7_m99174732437abe6f.length(); local10_8_m99174732437abe6f++) {
            char local11_9_m99174732437abe6f = local9_7_m99174732437abe6f.charAt(local10_8_m99174732437abe6f);
            Optional<Ingredient> local12_10_m99174732437abe6f;
            if (local11_9_m99174732437abe6f == ' ') {
               local12_10_m99174732437abe6f = Optional.empty();
            } else {
               Ingredient local13_12_m99174732437abe6f = arg0_m99174732437abe6f.key.get(local11_9_m99174732437abe6f);
               if (local13_12_m99174732437abe6f == null) {
                  return DataResult.error(() -> "Pattern references symbol '" + local11_9_m99174732437abe6f + "' but it's not defined in the key");
               }

               local12_10_m99174732437abe6f = Optional.of(local13_12_m99174732437abe6f);
            }

            local5_5_m99174732437abe6f.remove(local11_9_m99174732437abe6f);
            local4_4_m99174732437abe6f.add(local12_10_m99174732437abe6f);
         }
      }

      return !local5_5_m99174732437abe6f.isEmpty()
         ? DataResult.error(() -> "Key defines symbols that aren't used in pattern: " + local5_5_m99174732437abe6f)
         : DataResult.success(
            new ShapedRecipePattern(local2_2_m99174732437abe6f, local3_3_m99174732437abe6f, local4_4_m99174732437abe6f, Optional.of(arg0_m99174732437abe6f))
         );
   }

   private static int firstNonEmpty(String arg0_m893cd63cbf649d7a) {
      int local1_1_m893cd63cbf649d7a = 0;

      while (local1_1_m893cd63cbf649d7a < arg0_m893cd63cbf649d7a.length() && arg0_m893cd63cbf649d7a.charAt(local1_1_m893cd63cbf649d7a) == ' ') {
         local1_1_m893cd63cbf649d7a++;
      }

      return local1_1_m893cd63cbf649d7a;
   }

   public int width() {
      return this.width;
   }

   public ShapedRecipePattern(
      int arg0_mdd56e31d802da983,
      int arg1_mdd56e31d802da983,
      List<Optional<Ingredient>> arg2_mdd56e31d802da983,
      Optional<ShapedRecipePattern.Data> arg3_mdd56e31d802da983
   ) {
      this.width = arg0_mdd56e31d802da983;
      this.height = arg1_mdd56e31d802da983;
      this.ingredients = arg2_mdd56e31d802da983;
      this.data = arg3_mdd56e31d802da983;
      this.ingredientCount = (int)arg2_mdd56e31d802da983.stream().flatMap(Optional::stream).count();
      this.symmetrical = Util.isSymmetrical(arg0_mdd56e31d802da983, arg1_mdd56e31d802da983, arg2_mdd56e31d802da983);
   }

   public List<Optional<Ingredient>> ingredients() {
      return this.ingredients;
   }

   public record Data(Map<Character, Ingredient> key, List<String> pattern) {
      private static final Codec<List<String>> PATTERN_CODEC = Codec.STRING.listOf().comapFlatMap(arg0_m8e7606c975dcdb52 -> {
         if (arg0_m8e7606c975dcdb52.size() > 3) {
            return DataResult.error(() -> "Invalid pattern: too many rows, 3 is maximum");
         }

         if (arg0_m8e7606c975dcdb52.isEmpty()) {
            return DataResult.error(() -> "Invalid pattern: empty pattern not allowed");
         }

         int local1_3_m8e7606c975dcdb52 = arg0_m8e7606c975dcdb52.getFirst().length();

         for (String local3_5_m8e7606c975dcdb52 : arg0_m8e7606c975dcdb52) {
            if (local3_5_m8e7606c975dcdb52.length() > 3) {
               return DataResult.error(() -> "Invalid pattern: too many columns, 3 is maximum");
            }

            if (local1_3_m8e7606c975dcdb52 != local3_5_m8e7606c975dcdb52.length()) {
               return DataResult.error(() -> "Invalid pattern: each row must be the same width");
            }
         }

         return DataResult.success(arg0_m8e7606c975dcdb52);
      }, Function.identity());
      private static final Codec<Character> SYMBOL_CODEC = Codec.STRING
         .comapFlatMap(
            arg0_m611b7cd176b1daae -> {
               if (arg0_m611b7cd176b1daae.length() != 1) {
                  return DataResult.error(() -> "Invalid key entry: '" + arg0_m611b7cd176b1daae + "' is an invalid symbol (must be 1 character only).");
               } else {
                  return " ".equals(arg0_m611b7cd176b1daae)
                     ? DataResult.error(() -> "Invalid key entry: ' ' is a reserved symbol.")
                     : DataResult.success(arg0_m611b7cd176b1daae.charAt(0));
               }
            },
            String::valueOf
         );
      public static final MapCodec<ShapedRecipePattern.Data> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_mca67a89eacf9dfe7 -> arg0_mca67a89eacf9dfe7.group(
               ExtraCodecs.strictUnboundedMap(SYMBOL_CODEC, Ingredient.CODEC).fieldOf("key").forGetter(arg0_m7fd6cd70c0b647ae -> arg0_m7fd6cd70c0b647ae.key),
               PATTERN_CODEC.fieldOf("pattern").forGetter(arg0_m751817b5e1aac9dc -> arg0_m751817b5e1aac9dc.pattern)
            )
            .apply(arg0_mca67a89eacf9dfe7, ShapedRecipePattern.Data::new)
      );
   }
}
