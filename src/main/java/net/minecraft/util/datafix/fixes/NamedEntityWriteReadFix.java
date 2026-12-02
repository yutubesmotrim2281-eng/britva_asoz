package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.Util;
import net.minecraft.util.datafix.ExtraDataFixUtils;

public abstract class NamedEntityWriteReadFix extends DataFix {
   private final String name;
   private final String entityName;
   private final TypeReference type;

   protected abstract <T> Dynamic<T> fix(Dynamic<T> var1);

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m4d51a3a3b52c85c7 = this.getInputSchema().getType(this.type);
      Type<?> local2_2_m4d51a3a3b52c85c7 = this.getInputSchema().getChoiceType(this.type, this.entityName);
      Type<?> local3_3_m4d51a3a3b52c85c7 = this.getOutputSchema().getType(this.type);
      Type<?> local4_4_m4d51a3a3b52c85c7 = this.getOutputSchema().getChoiceType(this.type, this.entityName);
      OpticFinder<?> local5_5_m4d51a3a3b52c85c7 = DSL.namedChoice(this.entityName, local2_2_m4d51a3a3b52c85c7);
      Type<?> local6_6_m4d51a3a3b52c85c7 = ExtraDataFixUtils.patchSubType(local2_2_m4d51a3a3b52c85c7, local1_1_m4d51a3a3b52c85c7, local3_3_m4d51a3a3b52c85c7);
      return this.fix(
         local1_1_m4d51a3a3b52c85c7, local3_3_m4d51a3a3b52c85c7, local5_5_m4d51a3a3b52c85c7, local4_4_m4d51a3a3b52c85c7, local6_6_m4d51a3a3b52c85c7
      );
   }

   private <S, T, A, B> TypeRewriteRule fix(
      Type<S> arg0_m5b35384589852f9b,
      Type<T> arg1_m5b35384589852f9b,
      OpticFinder<A> arg2_m5b35384589852f9b,
      Type<B> arg3_m5b35384589852f9b,
      Type<?> arg4_m5b35384589852f9b
   ) {
      return this.fixTypeEverywhere(this.name, arg0_m5b35384589852f9b, arg1_m5b35384589852f9b, arg4_mcf411e7cd6b5a4af -> arg5_meb989c85bdd40735 -> {
         Typed<S> local7_1_meb989c85bdd40735 = new Typed<>(arg0_m5b35384589852f9b, arg4_mcf411e7cd6b5a4af, arg5_meb989c85bdd40735);
         return (T)local7_1_meb989c85bdd40735.update(arg2_m5b35384589852f9b, arg3_m5b35384589852f9b, arg3_med200f9d0386eafa -> {
            Typed<A> local5_1_med200f9d0386eafa = new Typed<>((Type<A>)arg4_m5b35384589852f9b, arg4_mcf411e7cd6b5a4af, arg3_med200f9d0386eafa);
            return Util.<A, B>writeAndReadTypedOrThrow(local5_1_med200f9d0386eafa, arg3_m5b35384589852f9b, this::fix).getValue();
         }).getValue();
      });
   }

   public NamedEntityWriteReadFix(
      Schema arg0_m482f0494d44c16d3,
      boolean arg1_m482f0494d44c16d3,
      String arg2_m482f0494d44c16d3,
      TypeReference arg3_m482f0494d44c16d3,
      String arg4_m482f0494d44c16d3
   ) {
      super(arg0_m482f0494d44c16d3, arg1_m482f0494d44c16d3);
      this.name = arg2_m482f0494d44c16d3;
      this.type = arg3_m482f0494d44c16d3;
      this.entityName = arg4_m482f0494d44c16d3;
   }
}
