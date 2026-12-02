package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import java.util.Objects;

public class EntityTippedArrowFix extends SimplestEntityRenameFix {
   @Override
   protected String rename(String arg0_mce82786cf61c82e1) {
      return Objects.equals(arg0_mce82786cf61c82e1, "TippedArrow") ? "Arrow" : arg0_mce82786cf61c82e1;
   }

   public EntityTippedArrowFix(Schema arg0_me5d1af73d0139c99, boolean arg1_me5d1af73d0139c99) {
      super("EntityTippedArrowFix", arg0_me5d1af73d0139c99, arg1_me5d1af73d0139c99);
   }
}
