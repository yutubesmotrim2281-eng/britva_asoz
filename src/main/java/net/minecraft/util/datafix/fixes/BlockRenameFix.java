package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public abstract class BlockRenameFix extends DataFix {
   private final String name;

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_mfa007888f60ed26b = this.getInputSchema().getType(References.BLOCK_NAME);
      Type<Pair<String, String>> local2_2_mfa007888f60ed26b = DSL.named(References.BLOCK_NAME.typeName(), NamespacedSchema.namespacedString());
      if (!Objects.equals(local1_1_mfa007888f60ed26b, local2_2_mfa007888f60ed26b)) {
         throw new IllegalStateException("block type is not what was expected.");
      }

      TypeRewriteRule local3_4_mfa007888f60ed26b = this.fixTypeEverywhere(
         this.name + " for block",
         local2_2_mfa007888f60ed26b,
         arg0_m090b3298b4f0538f -> arg0_mc7c8c5f966af51cc -> arg0_mc7c8c5f966af51cc.mapSecond(this::renameBlock)
      );
      TypeRewriteRule local4_5_mfa007888f60ed26b = this.fixTypeEverywhereTyped(
         this.name + " for block_state",
         this.getInputSchema().getType(References.BLOCK_STATE),
         arg0_m84669bb4b15878db -> arg0_m84669bb4b15878db.update(DSL.remainderFinder(), this::fixBlockState)
      );
      TypeRewriteRule local5_6_mfa007888f60ed26b = this.fixTypeEverywhereTyped(
         this.name + " for flat_block_state",
         this.getInputSchema().getType(References.FLAT_BLOCK_STATE),
         arg0_m37c8bacc2ec1480b -> arg0_m37c8bacc2ec1480b.update(
            DSL.remainderFinder(),
            arg0_mb346fc3666f0894a -> DataFixUtils.orElse(
               arg0_mb346fc3666f0894a.asString().result().map(this::fixFlatBlockState).map(arg0_mb346fc3666f0894a::createString), arg0_mb346fc3666f0894a
            )
         )
      );
      return TypeRewriteRule.seq(local3_4_mfa007888f60ed26b, local4_5_mfa007888f60ed26b, local5_6_mfa007888f60ed26b);
   }

   protected abstract String renameBlock(String var1);

   private Dynamic<?> fixBlockState(Dynamic<?> arg0_m3e4de4699425ae00) {
      Optional<String> local2_1_m3e4de4699425ae00 = arg0_m3e4de4699425ae00.get("Name").asString().result();
      return local2_1_m3e4de4699425ae00.isPresent()
         ? arg0_m3e4de4699425ae00.set("Name", arg0_m3e4de4699425ae00.createString(this.renameBlock(local2_1_m3e4de4699425ae00.get())))
         : arg0_m3e4de4699425ae00;
   }

   public BlockRenameFix(Schema arg0_maf0723bcaa84a5ec, String arg1_maf0723bcaa84a5ec) {
      super(arg0_maf0723bcaa84a5ec, false);
      this.name = arg1_maf0723bcaa84a5ec;
   }

   private String fixFlatBlockState(String arg0_m8cc13255e5a1ef33) {
      int local2_1_m8cc13255e5a1ef33 = arg0_m8cc13255e5a1ef33.indexOf(91);
      int local3_2_m8cc13255e5a1ef33 = arg0_m8cc13255e5a1ef33.indexOf(123);
      int local4_3_m8cc13255e5a1ef33 = arg0_m8cc13255e5a1ef33.length();
      if (local2_1_m8cc13255e5a1ef33 > 0) {
         local4_3_m8cc13255e5a1ef33 = local2_1_m8cc13255e5a1ef33;
      }

      if (local3_2_m8cc13255e5a1ef33 > 0) {
         local4_3_m8cc13255e5a1ef33 = Math.min(local4_3_m8cc13255e5a1ef33, local3_2_m8cc13255e5a1ef33);
      }

      String local5_6_m8cc13255e5a1ef33 = arg0_m8cc13255e5a1ef33.substring(0, local4_3_m8cc13255e5a1ef33);
      String local6_7_m8cc13255e5a1ef33 = this.renameBlock(local5_6_m8cc13255e5a1ef33);
      return local6_7_m8cc13255e5a1ef33 + arg0_m8cc13255e5a1ef33.substring(local4_3_m8cc13255e5a1ef33);
   }

   public static DataFix create(Schema arg0_mef88b7de48fe63dd, String arg1_mef88b7de48fe63dd, final Function<String, String> arg2_mef88b7de48fe63dd) {
      return new BlockRenameFix(arg0_mef88b7de48fe63dd, arg1_mef88b7de48fe63dd) {
         @Override
         protected String renameBlock(String var1) {
            return arg2_mef88b7de48fe63dd.apply(var1);
         }
      };
   }
}
