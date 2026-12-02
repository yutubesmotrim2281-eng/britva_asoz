package sg;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class ShaderItemIdMap {
   private final Map<Item, Integer> itemIds = new IdentityHashMap<>();
   private static final String PROPERTY_PREFIX = "item.";
   private static final String PROPERTY_ID_PREFIX = "item.";
   private static final String NAMESPACE_SEPARATOR = ":";

   private ShaderItemIdMap() {
   }

   int getItemId(ItemStack stack) {
      if (stack == null) {
         return -1;
      }

      Integer itemId = this.itemIds.get(stack.getItem());
      return itemId == null ? -1 : itemId;
   }

   static sg.ShaderItemIdMap parse(String source) {
      sg.ShaderItemIdMap result = new sg.ShaderItemIdMap();
      if (source == null) {
         return result;
      }

      sg.OrderedPropertiesParser.parseOrdered(source)
         .forEach(
            (key, value) -> {
               if (key.startsWith(PROPERTY_PREFIX)) {
                  int itemId;
                  try {
                     itemId = Integer.parseInt(key.substring(PROPERTY_ID_PREFIX.length()).trim());
                  } catch (NumberFormatException invalidId) {
                     return;
                  }

                  for (String token : sg.OrderedPropertiesParser.splitWords(value)) {
                     ResourceLocation location = ResourceLocation.tryParse(
                        token.contains(NAMESPACE_SEPARATOR) ? token : "minecraft:" + token
                     );
                     if (location != null && BuiltInRegistries.ITEM.containsKey(location)) {
                        result.itemIds.put(BuiltInRegistries.ITEM.getValue(location), itemId);
                     }
                  }
               }
            }
         );
      return result;
   }
}
