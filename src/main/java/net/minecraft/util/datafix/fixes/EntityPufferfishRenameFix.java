package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import java.util.Objects;

public class EntityPufferfishRenameFix extends SimplestEntityRenameFix {
   public static final Map<String, String> RENAMED_IDS = ImmutableMap.<String, String>builder()
      .put("minecraft:puffer_fish_spawn_egg", "minecraft:pufferfish_spawn_egg")
      .build();

   public EntityPufferfishRenameFix(Schema arg0_mb10fcd57396f7817, boolean arg1_mb10fcd57396f7817) {
      super("EntityPufferfishRenameFix", arg0_mb10fcd57396f7817, arg1_mb10fcd57396f7817);
   }

   @Override
   protected String rename(String arg0_m35bb79119d2b8ee1) {
      return Objects.equals("minecraft:puffer_fish", arg0_m35bb79119d2b8ee1) ? "minecraft:pufferfish" : arg0_m35bb79119d2b8ee1;
   }
}
