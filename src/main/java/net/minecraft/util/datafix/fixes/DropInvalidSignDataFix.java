package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Streams;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class DropInvalidSignDataFix extends NamedEntityFix {
   private static final String[] FIELDS_TO_DROP = new String[]{
      "Text1", "Text2", "Text3", "Text4", "FilteredText1", "FilteredText2", "FilteredText3", "FilteredText4", "Color", "GlowingText"
   };

   private static <T> Dynamic<T> fixText(Dynamic<T> arg0_mea31b961cebba065) {
      boolean local1_1_mea31b961cebba065 = arg0_mea31b961cebba065.get("_filtered_correct").asBoolean(false);
      if (local1_1_mea31b961cebba065) {
         return arg0_mea31b961cebba065.remove("_filtered_correct");
      }

      Optional<Stream<Dynamic<T>>> local2_3_mea31b961cebba065 = arg0_mea31b961cebba065.get("filtered_messages").asStreamOpt().result();
      if (local2_3_mea31b961cebba065.isEmpty()) {
         return arg0_mea31b961cebba065;
      }

      Dynamic<T> local3_5_mea31b961cebba065 = ComponentDataFixUtils.createEmptyComponent(arg0_mea31b961cebba065.getOps());
      List<Dynamic<T>> local4_6_mea31b961cebba065 = arg0_mea31b961cebba065.get("messages").asStreamOpt().result().orElse(Stream.of()).toList();
      List<Dynamic<T>> local5_7_mea31b961cebba065 = Streams.mapWithIndex(
            local2_3_mea31b961cebba065.get(),
            (arg2_mb2b54a7eb7c8f15f, arg3_mb2b54a7eb7c8f15f) -> {
               Dynamic<T> local5_3_mb2b54a7eb7c8f15f = arg3_mb2b54a7eb7c8f15f < local4_6_mea31b961cebba065.size()
                  ? local4_6_mea31b961cebba065.get((int)arg3_mb2b54a7eb7c8f15f)
                  : local3_5_mea31b961cebba065;
               return arg2_mb2b54a7eb7c8f15f.equals(local3_5_mea31b961cebba065) ? local5_3_mb2b54a7eb7c8f15f : arg2_mb2b54a7eb7c8f15f;
            }
         )
         .toList();
      return local5_7_mea31b961cebba065.stream().allMatch(arg1_m7a4219a9e8a46ab1 -> arg1_m7a4219a9e8a46ab1.equals(local3_5_mea31b961cebba065))
         ? arg0_mea31b961cebba065.remove("filtered_messages")
         : arg0_mea31b961cebba065.set("filtered_messages", arg0_mea31b961cebba065.createList(local5_7_mea31b961cebba065.stream()));
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m3b177f5fa4f08a1f) {
      return arg0_m3b177f5fa4f08a1f.update(DSL.remainderFinder(), DropInvalidSignDataFix::fix);
   }

   public DropInvalidSignDataFix(Schema arg0_m3b4779a6a486f0aa, String arg1_m3b4779a6a486f0aa, String arg2_m3b4779a6a486f0aa) {
      super(arg0_m3b4779a6a486f0aa, false, arg1_m3b4779a6a486f0aa, References.BLOCK_ENTITY, arg2_m3b4779a6a486f0aa);
   }

   private static <T> Dynamic<T> fix(Dynamic<T> arg0_m9458f5054b75244b) {
      arg0_m9458f5054b75244b = arg0_m9458f5054b75244b.update("front_text", DropInvalidSignDataFix::fixText);
      arg0_m9458f5054b75244b = arg0_m9458f5054b75244b.update("back_text", DropInvalidSignDataFix::fixText);

      for (String local4_2_m9458f5054b75244b : FIELDS_TO_DROP) {
         arg0_m9458f5054b75244b = arg0_m9458f5054b75244b.remove(local4_2_m9458f5054b75244b);
      }

      return arg0_m9458f5054b75244b;
   }
}
