package net.minecraft.world.level.block.state.pattern;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.lang.reflect.Array;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

public class BlockPatternBuilder {
   private static final Joiner COMMA_JOINED = Joiner.on(",");
   private final List<String[]> pattern = Lists.newArrayList();
   private final Map<Character, Predicate<BlockInWorld>> lookup = Maps.newHashMap();
   private int height;
   private int width;

   public BlockPatternBuilder where(char arg0_mfba772aa862c0d12, Predicate<BlockInWorld> arg1_mfba772aa862c0d12) {
      this.lookup.put(arg0_mfba772aa862c0d12, arg1_mfba772aa862c0d12);
      return this;
   }

   public static BlockPatternBuilder start() {
      return new BlockPatternBuilder();
   }

   private BlockPatternBuilder() {
      this.lookup.put(' ', arg0_mb4a7637459c3a428 -> true);
   }

   private Predicate<BlockInWorld>[][][] createPattern() {
      this.ensureAllCharactersMatched();
      Predicate<BlockInWorld>[][][] local1_1_m8eda2230b1e341cc = (Predicate<BlockInWorld>[][][])Array.newInstance(
         Predicate.class, this.pattern.size(), this.height, this.width
      );

      for (int local2_2_m8eda2230b1e341cc = 0; local2_2_m8eda2230b1e341cc < this.pattern.size(); local2_2_m8eda2230b1e341cc++) {
         for (int local3_3_m8eda2230b1e341cc = 0; local3_3_m8eda2230b1e341cc < this.height; local3_3_m8eda2230b1e341cc++) {
            for (int local4_4_m8eda2230b1e341cc = 0; local4_4_m8eda2230b1e341cc < this.width; local4_4_m8eda2230b1e341cc++) {
               local1_1_m8eda2230b1e341cc[local2_2_m8eda2230b1e341cc][local3_3_m8eda2230b1e341cc][local4_4_m8eda2230b1e341cc] = this.lookup
                  .get(this.pattern.get(local2_2_m8eda2230b1e341cc)[local3_3_m8eda2230b1e341cc].charAt(local4_4_m8eda2230b1e341cc));
            }
         }
      }

      return local1_1_m8eda2230b1e341cc;
   }

   public BlockPattern build() {
      return new BlockPattern(this.createPattern());
   }

   private void ensureAllCharactersMatched() {
      List<Character> local1_1_ma52a6f31468fe710 = Lists.newArrayList();

      for (Entry<Character, Predicate<BlockInWorld>> local3_3_ma52a6f31468fe710 : this.lookup.entrySet()) {
         if (local3_3_ma52a6f31468fe710.getValue() == null) {
            local1_1_ma52a6f31468fe710.add(local3_3_ma52a6f31468fe710.getKey());
         }
      }

      if (!local1_1_ma52a6f31468fe710.isEmpty()) {
         throw new IllegalStateException("Predicates for character(s) " + COMMA_JOINED.join(local1_1_ma52a6f31468fe710) + " are missing");
      }
   }

   public BlockPatternBuilder aisle(String... arg0_mc43127257a14b983) {
      if (!ArrayUtils.isEmpty(arg0_mc43127257a14b983) && !StringUtils.isEmpty(arg0_mc43127257a14b983[0])) {
         if (this.pattern.isEmpty()) {
            this.height = arg0_mc43127257a14b983.length;
            this.width = arg0_mc43127257a14b983[0].length();
         }

         if (arg0_mc43127257a14b983.length != this.height) {
            throw new IllegalArgumentException(
               "Expected aisle with height of " + this.height + ", but was given one with a height of " + arg0_mc43127257a14b983.length + ")"
            );
         }

         for (String local5_4_mc43127257a14b983 : arg0_mc43127257a14b983) {
            if (local5_4_mc43127257a14b983.length() != this.width) {
               throw new IllegalArgumentException(
                  "Not all rows in the given aisle are the correct width (expected "
                     + this.width
                     + ", found one with "
                     + local5_4_mc43127257a14b983.length()
                     + ")"
               );
            }

            for (char local9_7_mc43127257a14b983 : local5_4_mc43127257a14b983.toCharArray()) {
               if (!this.lookup.containsKey(local9_7_mc43127257a14b983)) {
                  this.lookup.put(local9_7_mc43127257a14b983, null);
               }
            }
         }

         this.pattern.add(arg0_mc43127257a14b983);
         return this;
      } else {
         throw new IllegalArgumentException("Empty pattern for aisle");
      }
   }
}
