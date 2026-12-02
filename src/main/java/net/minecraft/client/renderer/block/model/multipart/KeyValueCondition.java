package net.minecraft.client.renderer.block.model.multipart;

import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class KeyValueCondition implements Condition {
   private static final Splitter PIPE_SPLITTER = Splitter.on('|').omitEmptyStrings();
   private final String key;
   private final String value;

   private Predicate<BlockState> getBlockStatePredicate(
      StateDefinition<Block, BlockState> arg0_mcb06a5d85c91cb21, Property<?> arg1_mcb06a5d85c91cb21, String arg2_mcb06a5d85c91cb21
   ) {
      Optional<?> local4_1_mcb06a5d85c91cb21 = arg1_mcb06a5d85c91cb21.getValue(arg2_mcb06a5d85c91cb21);
      if (local4_1_mcb06a5d85c91cb21.isEmpty()) {
         throw new RuntimeException(
            String.format(
               Locale.ROOT,
               "Unknown value '%s' for property '%s' on '%s' in '%s'",
               arg2_mcb06a5d85c91cb21,
               this.key,
               arg0_mcb06a5d85c91cb21.getOwner(),
               this.value
            )
         );
      } else {
         return arg2_mcccf4941efde4200 -> arg2_mcccf4941efde4200.getValue(arg1_mcb06a5d85c91cb21).equals(local4_1_mcb06a5d85c91cb21.get());
      }
   }

   public KeyValueCondition(String arg0_m61fae8d2e442470a, String arg1_m61fae8d2e442470a) {
      this.key = arg0_m61fae8d2e442470a;
      this.value = arg1_m61fae8d2e442470a;
   }

   @Override
   public Predicate<BlockState> getPredicate(StateDefinition<Block, BlockState> arg0_m5901779f99c08406) {
      Property<?> local2_1_m5901779f99c08406 = arg0_m5901779f99c08406.getProperty(this.key);
      if (local2_1_m5901779f99c08406 == null) {
         throw new RuntimeException(String.format(Locale.ROOT, "Unknown property '%s' on '%s'", this.key, arg0_m5901779f99c08406.getOwner()));
      }

      String local3_3_m5901779f99c08406 = this.value;
      boolean local4_6_m5901779f99c08406 = !local3_3_m5901779f99c08406.isEmpty() && local3_3_m5901779f99c08406.charAt(0) == '!';
      if (local4_6_m5901779f99c08406) {
         local3_3_m5901779f99c08406 = local3_3_m5901779f99c08406.substring(1);
      }

      List<String> local5_8_m5901779f99c08406 = PIPE_SPLITTER.splitToList(local3_3_m5901779f99c08406);
      if (local5_8_m5901779f99c08406.isEmpty()) {
         throw new RuntimeException(
            String.format(Locale.ROOT, "Empty value '%s' for property '%s' on '%s'", this.value, this.key, arg0_m5901779f99c08406.getOwner())
         );
      }

      Predicate<BlockState> local6_10_m5901779f99c08406;
      if (local5_8_m5901779f99c08406.size() == 1) {
         local6_10_m5901779f99c08406 = this.getBlockStatePredicate(arg0_m5901779f99c08406, local2_1_m5901779f99c08406, local3_3_m5901779f99c08406);
      } else {
         local6_10_m5901779f99c08406 = Util.anyOf(
            local5_8_m5901779f99c08406.stream()
               .map(arg2_mde95492848c06b1a -> this.getBlockStatePredicate(arg0_m5901779f99c08406, local2_1_m5901779f99c08406, arg2_mde95492848c06b1a))
               .toList()
         );
      }

      return local4_6_m5901779f99c08406 ? local6_10_m5901779f99c08406.negate() : local6_10_m5901779f99c08406;
   }

   @Override
   public String toString() {
      return MoreObjects.toStringHelper(this).add("key", this.key).add("value", this.value).toString();
   }
}
