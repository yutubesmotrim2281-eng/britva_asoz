package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.Optional;

public class ObjectiveRenderTypeFix extends DataFix {
   private static String getRenderType(String arg0_m0166cded4862c40f) {
      return arg0_m0166cded4862c40f.equals("health") ? "hearts" : "integer";
   }

   public ObjectiveRenderTypeFix(Schema arg0_m82f7c2e6d8ea46e6, boolean arg1_m82f7c2e6d8ea46e6) {
      super(arg0_m82f7c2e6d8ea46e6, arg1_m82f7c2e6d8ea46e6);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_me7b82e35e2fe7332 = this.getInputSchema().getType(References.OBJECTIVE);
      return this.fixTypeEverywhereTyped(
         "ObjectiveRenderTypeFix",
         local1_1_me7b82e35e2fe7332,
         arg0_mc55efaee4350fbf5 -> arg0_mc55efaee4350fbf5.update(DSL.remainderFinder(), arg0_m5ccd397b68536dff -> {
            Optional<String> local1_1_m5ccd397b68536dff = arg0_m5ccd397b68536dff.get("RenderType").asString().result();
            if (local1_1_m5ccd397b68536dff.isEmpty()) {
               String local2_2_m5ccd397b68536dff = arg0_m5ccd397b68536dff.get("CriteriaName").asString("");
               String local3_3_m5ccd397b68536dff = getRenderType(local2_2_m5ccd397b68536dff);
               return arg0_m5ccd397b68536dff.set("RenderType", arg0_m5ccd397b68536dff.createString(local3_3_m5ccd397b68536dff));
            } else {
               return arg0_m5ccd397b68536dff;
            }
         })
      );
   }
}
