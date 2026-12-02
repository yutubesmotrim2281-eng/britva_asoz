package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public abstract class AbstractUUIDFix extends DataFix {
   protected TypeReference typeReference;

   protected static Optional<Dynamic<?>> createUUIDTag(Dynamic<?> arg0_mcdae7104eaf3ee5f, long arg1_mcdae7104eaf3ee5f, long arg2_mcdae7104eaf3ee5f) {
      return Optional.of(
         arg0_mcdae7104eaf3ee5f.createIntList(
            Arrays.stream(
               new int[]{(int)(arg1_mcdae7104eaf3ee5f >> 32), (int)arg1_mcdae7104eaf3ee5f, (int)(arg2_mcdae7104eaf3ee5f >> 32), (int)arg2_mcdae7104eaf3ee5f}
            )
         )
      );
   }

   protected static Optional<Dynamic<?>> replaceUUIDMLTag(Dynamic<?> arg0_mcb23ea457bb0f32a, String arg1_mcb23ea457bb0f32a, String arg2_mcb23ea457bb0f32a) {
      return arg0_mcb23ea457bb0f32a.get(arg1_mcb23ea457bb0f32a)
         .result()
         .flatMap(AbstractUUIDFix::createUUIDFromML)
         .map(arg3_m140848541c17d5ee -> arg0_mcb23ea457bb0f32a.remove(arg1_mcb23ea457bb0f32a).set(arg2_mcb23ea457bb0f32a, (Dynamic<?>)arg3_m140848541c17d5ee));
   }

   protected static Optional<Dynamic<?>> replaceUUIDString(Dynamic<?> arg0_m719f0b75260ef5ba, String arg1_m719f0b75260ef5ba, String arg2_m719f0b75260ef5ba) {
      return createUUIDFromString(arg0_m719f0b75260ef5ba, arg1_m719f0b75260ef5ba)
         .map(arg3_m17b5268af80b85c7 -> arg0_m719f0b75260ef5ba.remove(arg1_m719f0b75260ef5ba).set(arg2_m719f0b75260ef5ba, (Dynamic<?>)arg3_m17b5268af80b85c7));
   }

   protected static Optional<Dynamic<?>> createUUIDFromML(Dynamic<?> arg0_md16c8876e725f232) {
      return createUUIDFromLongs(arg0_md16c8876e725f232, "M", "L");
   }

   protected static Optional<Dynamic<?>> createUUIDFromLongs(Dynamic<?> arg0_mfcbb42e72ee0e25e, String arg1_mfcbb42e72ee0e25e, String arg2_mfcbb42e72ee0e25e) {
      long local3_1_mfcbb42e72ee0e25e = arg0_mfcbb42e72ee0e25e.get(arg1_mfcbb42e72ee0e25e).asLong(0L);
      long local5_2_mfcbb42e72ee0e25e = arg0_mfcbb42e72ee0e25e.get(arg2_mfcbb42e72ee0e25e).asLong(0L);
      return local3_1_mfcbb42e72ee0e25e != 0L && local5_2_mfcbb42e72ee0e25e != 0L
         ? createUUIDTag(arg0_mfcbb42e72ee0e25e, local3_1_mfcbb42e72ee0e25e, local5_2_mfcbb42e72ee0e25e)
         : Optional.empty();
   }

   protected static Optional<Dynamic<?>> createUUIDFromString(Dynamic<?> arg0_mc14d3721587ae3f7, String arg1_mc14d3721587ae3f7) {
      return arg0_mc14d3721587ae3f7.get(arg1_mc14d3721587ae3f7)
         .result()
         .flatMap(
            arg1_md0bb0dffc37d5428 -> {
               String local2_1_md0bb0dffc37d5428 = arg1_md0bb0dffc37d5428.asString(null);
               if (local2_1_md0bb0dffc37d5428 != null) {
                  try {
                     UUID local3_3_md0bb0dffc37d5428 = UUID.fromString(local2_1_md0bb0dffc37d5428);
                     return createUUIDTag(
                        arg0_mc14d3721587ae3f7, local3_3_md0bb0dffc37d5428.getMostSignificantBits(), local3_3_md0bb0dffc37d5428.getLeastSignificantBits()
                     );
                  } catch (IllegalArgumentException var4) {
                  }
               }

               return Optional.empty();
            }
         );
   }

   protected Typed<?> updateNamedChoice(Typed<?> arg0_mca741df62366cebe, String arg1_mca741df62366cebe, Function<Dynamic<?>, Dynamic<?>> arg2_mca741df62366cebe) {
      Type<?> local4_1_mca741df62366cebe = this.getInputSchema().getChoiceType(this.typeReference, arg1_mca741df62366cebe);
      Type<?> local5_2_mca741df62366cebe = this.getOutputSchema().getChoiceType(this.typeReference, arg1_mca741df62366cebe);
      return arg0_mca741df62366cebe.updateTyped(
         DSL.namedChoice(arg1_mca741df62366cebe, local4_1_mca741df62366cebe),
         local5_2_mca741df62366cebe,
         arg1_m86082ab024681a84 -> arg1_m86082ab024681a84.update(DSL.remainderFinder(), arg2_mca741df62366cebe)
      );
   }

   public AbstractUUIDFix(Schema arg0_m80a7c9c80e1d841f, TypeReference arg1_m80a7c9c80e1d841f) {
      super(arg0_m80a7c9c80e1d841f, false);
      this.typeReference = arg1_m80a7c9c80e1d841f;
   }

   protected static Optional<Dynamic<?>> replaceUUIDLeastMost(Dynamic<?> arg0_m9a5a951901126aba, String arg1_m9a5a951901126aba, String arg2_m9a5a951901126aba) {
      String local3_1_m9a5a951901126aba = arg1_m9a5a951901126aba + "Most";
      String local4_2_m9a5a951901126aba = arg1_m9a5a951901126aba + "Least";
      return createUUIDFromLongs(arg0_m9a5a951901126aba, local3_1_m9a5a951901126aba, local4_2_m9a5a951901126aba)
         .map(
            arg4_mbc1641b3f4339bf4 -> arg0_m9a5a951901126aba.remove(local3_1_m9a5a951901126aba)
               .remove(local4_2_m9a5a951901126aba)
               .set(arg2_m9a5a951901126aba, (Dynamic<?>)arg4_mbc1641b3f4339bf4)
         );
   }
}
