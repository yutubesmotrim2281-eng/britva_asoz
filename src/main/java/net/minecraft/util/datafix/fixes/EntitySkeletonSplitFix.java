package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

public class EntitySkeletonSplitFix extends SimpleEntityRenameFix {
   @Override
   protected Pair<String, Dynamic<?>> getNewNameAndTag(String arg0_mb8e49ca5b789c843, Dynamic<?> arg1_mb8e49ca5b789c843) {
      if (Objects.equals(arg0_mb8e49ca5b789c843, "Skeleton")) {
         int local3_1_mb8e49ca5b789c843 = arg1_mb8e49ca5b789c843.get("SkeletonType").asInt(0);
         if (local3_1_mb8e49ca5b789c843 == 1) {
            arg0_mb8e49ca5b789c843 = "WitherSkeleton";
         } else if (local3_1_mb8e49ca5b789c843 == 2) {
            arg0_mb8e49ca5b789c843 = "Stray";
         }
      }

      return Pair.of(arg0_mb8e49ca5b789c843, arg1_mb8e49ca5b789c843);
   }

   public EntitySkeletonSplitFix(Schema arg0_m768a7ed19e36e948, boolean arg1_m768a7ed19e36e948) {
      super("EntitySkeletonSplitFix", arg0_m768a7ed19e36e948, arg1_m768a7ed19e36e948);
   }
}
