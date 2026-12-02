package baritone.api.utils;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class BlockUtils {
   private static transient Map<String, Block> resourceCache = new HashMap<>();

   public static Block stringToBlockNullable(String arg0_mfa481b7f0cb49fe8) {
      Block local1_1_mfa481b7f0cb49fe8 = resourceCache.get(arg0_mfa481b7f0cb49fe8);
      if (local1_1_mfa481b7f0cb49fe8 != null) {
         return local1_1_mfa481b7f0cb49fe8;
      }

      if (resourceCache.containsKey(arg0_mfa481b7f0cb49fe8)) {
         return null;
      }

      local1_1_mfa481b7f0cb49fe8 = BuiltInRegistries.BLOCK
         .getOptional(ResourceLocation.tryParse(arg0_mfa481b7f0cb49fe8.contains(":") ? arg0_mfa481b7f0cb49fe8 : "minecraft:" + arg0_mfa481b7f0cb49fe8))
         .orElse(null);
      Map<String, Block> local2_6_mfa481b7f0cb49fe8 = new HashMap<>(resourceCache);
      local2_6_mfa481b7f0cb49fe8.put(arg0_mfa481b7f0cb49fe8, local1_1_mfa481b7f0cb49fe8);
      resourceCache = local2_6_mfa481b7f0cb49fe8;
      return local1_1_mfa481b7f0cb49fe8;
   }

   public static String blockToString(Block arg0_me8de7e2f11b12300) {
      ResourceLocation local1_1_me8de7e2f11b12300 = BuiltInRegistries.BLOCK.getKey(arg0_me8de7e2f11b12300);
      String local2_2_me8de7e2f11b12300 = local1_1_me8de7e2f11b12300.getPath();
      if (!local1_1_me8de7e2f11b12300.getNamespace().equals("minecraft")) {
         local2_2_me8de7e2f11b12300 = local1_1_me8de7e2f11b12300.toString();
      }

      return local2_2_me8de7e2f11b12300;
   }

   public static Block stringToBlockRequired(String arg0_maeb2488ec0310544) {
      Block local1_1_maeb2488ec0310544 = stringToBlockNullable(arg0_maeb2488ec0310544);
      if (local1_1_maeb2488ec0310544 == null) {
         throw new IllegalArgumentException(String.format("Invalid block name %s", arg0_maeb2488ec0310544));
      } else {
         return local1_1_maeb2488ec0310544;
      }
   }

   private BlockUtils() {
   }
}
