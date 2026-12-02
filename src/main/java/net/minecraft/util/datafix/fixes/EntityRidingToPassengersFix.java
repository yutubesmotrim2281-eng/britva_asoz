package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class EntityRidingToPassengersFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      Schema local1_1_m2364b07d69bcdba3 = this.getInputSchema();
      Schema local2_2_m2364b07d69bcdba3 = this.getOutputSchema();
      Type<?> local3_3_m2364b07d69bcdba3 = local1_1_m2364b07d69bcdba3.getTypeRaw(References.ENTITY_TREE);
      Type<?> local4_4_m2364b07d69bcdba3 = local2_2_m2364b07d69bcdba3.getTypeRaw(References.ENTITY_TREE);
      Type<?> local5_5_m2364b07d69bcdba3 = local1_1_m2364b07d69bcdba3.getTypeRaw(References.ENTITY);
      return this.cap(
         local1_1_m2364b07d69bcdba3, local2_2_m2364b07d69bcdba3, local3_3_m2364b07d69bcdba3, local4_4_m2364b07d69bcdba3, local5_5_m2364b07d69bcdba3
      );
   }

   public EntityRidingToPassengersFix(Schema arg0_m8d21cb9735843639, boolean arg1_m8d21cb9735843639) {
      super(arg0_m8d21cb9735843639, arg1_m8d21cb9735843639);
   }

   private <OldEntityTree, NewEntityTree, Entity> TypeRewriteRule cap(
      Schema arg0_m102acf24d95bcf80,
      Schema arg1_m102acf24d95bcf80,
      Type<OldEntityTree> arg2_m102acf24d95bcf80,
      Type<NewEntityTree> arg3_m102acf24d95bcf80,
      Type<Entity> arg4_m102acf24d95bcf80
   ) {
      Type<Pair<String, Pair<Either<OldEntityTree, Unit>, Entity>>> local6_1_m102acf24d95bcf80 = DSL.named(
         References.ENTITY_TREE.typeName(), DSL.and(DSL.optional(DSL.field("Riding", arg2_m102acf24d95bcf80)), arg4_m102acf24d95bcf80)
      );
      Type<Pair<String, Pair<Either<List<NewEntityTree>, Unit>, Entity>>> local7_2_m102acf24d95bcf80 = DSL.named(
         References.ENTITY_TREE.typeName(), DSL.and(DSL.optional(DSL.field("Passengers", DSL.list(arg3_m102acf24d95bcf80))), arg4_m102acf24d95bcf80)
      );
      Type<?> local8_3_m102acf24d95bcf80 = arg0_m102acf24d95bcf80.getType(References.ENTITY_TREE);
      Type<?> local9_4_m102acf24d95bcf80 = arg1_m102acf24d95bcf80.getType(References.ENTITY_TREE);
      if (!Objects.equals(local8_3_m102acf24d95bcf80, local6_1_m102acf24d95bcf80)) {
         throw new IllegalStateException("Old entity type is not what was expected.");
      }

      if (!local9_4_m102acf24d95bcf80.equals(local7_2_m102acf24d95bcf80, true, true)) {
         throw new IllegalStateException("New entity type is not what was expected.");
      }

      OpticFinder<Pair<String, Pair<Either<OldEntityTree, Unit>, Entity>>> local10_7_m102acf24d95bcf80 = DSL.typeFinder(local6_1_m102acf24d95bcf80);
      OpticFinder<Pair<String, Pair<Either<List<NewEntityTree>, Unit>, Entity>>> local11_8_m102acf24d95bcf80 = DSL.typeFinder(local7_2_m102acf24d95bcf80);
      OpticFinder<NewEntityTree> local12_9_m102acf24d95bcf80 = DSL.typeFinder(arg3_m102acf24d95bcf80);
      Type<?> local13_10_m102acf24d95bcf80 = arg0_m102acf24d95bcf80.getType(References.PLAYER);
      Type<?> local14_11_m102acf24d95bcf80 = arg1_m102acf24d95bcf80.getType(References.PLAYER);
      return TypeRewriteRule.seq(
         this.fixTypeEverywhere(
            "EntityRidingToPassengerFix",
            local6_1_m102acf24d95bcf80,
            local7_2_m102acf24d95bcf80,
            arg5_md66ab4d8f32f5a7d -> arg6_mb1cdc735061ad2c3 -> {
               Optional<Pair<String, Pair<Either<List<NewEntityTree>, Unit>, Entity>>> local7_1_mb1cdc735061ad2c3 = Optional.empty();
               Pair<String, Pair<Either<OldEntityTree, Unit>, Entity>> local8_2_mb1cdc735061ad2c3 = arg6_mb1cdc735061ad2c3;

               while (true) {
                  Either<List<NewEntityTree>, Unit> local9_3_mb1cdc735061ad2c3 = DataFixUtils.orElse(
                     local7_1_mb1cdc735061ad2c3.map(
                        arg4_m0d8dbcfb245b1ddf -> {
                           Typed<NewEntityTree> local5_1_m0d8dbcfb245b1ddf = arg3_m102acf24d95bcf80.pointTyped(arg5_md66ab4d8f32f5a7d)
                              .orElseThrow(() -> new IllegalStateException("Could not create new entity tree"));
                           NewEntityTree local6_2_m0d8dbcfb245b1ddf = local5_1_m0d8dbcfb245b1ddf.set(
                                 local11_8_m102acf24d95bcf80, (Pair<String, Pair<Either<List<NewEntityTree>, Unit>, Entity>>)arg4_m0d8dbcfb245b1ddf
                              )
                              .getOptional(local12_9_m102acf24d95bcf80)
                              .orElseThrow(() -> new IllegalStateException("Should always have an entity tree here"));
                           return Either.left(ImmutableList.of(local6_2_m0d8dbcfb245b1ddf));
                        }
                     ),
                     Either.right(DSL.unit())
                  );
                  local7_1_mb1cdc735061ad2c3 = Optional.of(
                     Pair.of(References.ENTITY_TREE.typeName(), Pair.of(local9_3_mb1cdc735061ad2c3, local8_2_mb1cdc735061ad2c3.getSecond().getSecond()))
                  );
                  Optional<OldEntityTree> local10_4_mb1cdc735061ad2c3 = local8_2_mb1cdc735061ad2c3.getSecond().getFirst().left();
                  if (local10_4_mb1cdc735061ad2c3.isEmpty()) {
                     return local7_1_mb1cdc735061ad2c3.orElseThrow(() -> new IllegalStateException("Should always have an entity tree here"));
                  }

                  local8_2_mb1cdc735061ad2c3 = new Typed<>(arg2_m102acf24d95bcf80, arg5_md66ab4d8f32f5a7d, local10_4_mb1cdc735061ad2c3.get())
                     .getOptional(local10_7_m102acf24d95bcf80)
                     .orElseThrow(() -> new IllegalStateException("Should always have an entity here"));
               }
            }
         ),
         this.writeAndRead("player RootVehicle injecter", local13_10_m102acf24d95bcf80, local14_11_m102acf24d95bcf80)
      );
   }
}
