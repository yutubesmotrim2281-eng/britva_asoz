package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

public class EntityElderGuardianSplitFix extends SimpleEntityRenameFix {
   public EntityElderGuardianSplitFix(Schema arg0_me11da1d5fb8cba80, boolean arg1_me11da1d5fb8cba80) {
      super("EntityElderGuardianSplitFix", arg0_me11da1d5fb8cba80, arg1_me11da1d5fb8cba80);
   }

   @Override
   protected Pair<String, Dynamic<?>> getNewNameAndTag(String arg0_m358bb4fe2152fb97, Dynamic<?> arg1_m358bb4fe2152fb97) {
      return Pair.of(
         Objects.equals(arg0_m358bb4fe2152fb97, "Guardian") && arg1_m358bb4fe2152fb97.get("Elder").asBoolean(false) ? "ElderGuardian" : arg0_m358bb4fe2152fb97,
         arg1_m358bb4fe2152fb97
      );
   }
}
