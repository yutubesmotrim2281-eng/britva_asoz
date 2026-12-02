package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

public class EntityCodSalmonFix extends SimplestEntityRenameFix {
   public static final Map<String, String> RENAMED_IDS = ImmutableMap.<String, String>builder()
      .put("minecraft:salmon_mob", "minecraft:salmon")
      .put("minecraft:cod_mob", "minecraft:cod")
      .build();
   public static final Map<String, String> RENAMED_EGG_IDS = ImmutableMap.<String, String>builder()
      .put("minecraft:salmon_mob_spawn_egg", "minecraft:salmon_spawn_egg")
      .put("minecraft:cod_mob_spawn_egg", "minecraft:cod_spawn_egg")
      .build();

   public EntityCodSalmonFix(Schema arg0_mde489ac3b938b38d, boolean arg1_mde489ac3b938b38d) {
      super("EntityCodSalmonFix", arg0_mde489ac3b938b38d, arg1_mde489ac3b938b38d);
   }

   @Override
   protected String rename(String arg0_mc35d75ac03d50d75) {
      return RENAMED_IDS.getOrDefault(arg0_mc35d75ac03d50d75, arg0_mc35d75ac03d50d75);
   }
}
