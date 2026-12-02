package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import java.util.Objects;

public class EntityRavagerRenameFix extends SimplestEntityRenameFix {
   public static final Map<String, String> RENAMED_IDS = ImmutableMap.<String, String>builder()
      .put("minecraft:illager_beast_spawn_egg", "minecraft:ravager_spawn_egg")
      .build();

   @Override
   protected String rename(String arg0_m43dd2cde26eb4653) {
      return Objects.equals("minecraft:illager_beast", arg0_m43dd2cde26eb4653) ? "minecraft:ravager" : arg0_m43dd2cde26eb4653;
   }

   public EntityRavagerRenameFix(Schema arg0_m4430525dfe077999, boolean arg1_m4430525dfe077999) {
      super("EntityRavagerRenameFix", arg0_m4430525dfe077999, arg1_m4430525dfe077999);
   }
}
