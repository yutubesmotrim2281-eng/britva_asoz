package sg;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

final class ShaderEntityIdMap {
   private final Map<EntityType<?>, Integer> entityIds = new IdentityHashMap<>();
   private static final String PROPERTY_PREFIX = "entity.";
   private static final String PROPERTY_ID_PREFIX = "entity.";

   boolean isEmpty() {
      return this.entityIds.isEmpty();
   }

   private ShaderEntityIdMap() {
   }

   int getEntityId(EntityType<?> entityType) {
      return entityType == null ? -1 : this.entityIds.getOrDefault(entityType, -1);
   }

   static sg.ShaderEntityIdMap parse(String source) {
      sg.ShaderEntityIdMap result = new sg.ShaderEntityIdMap();
      if (source == null) {
         return result;
      }

      sg.OrderedPropertiesParser.parseOrdered(source)
         .forEach(
            (key, value) -> {
               if (key.startsWith(PROPERTY_PREFIX)) {
                  int entityId;
                  try {
                     entityId = Integer.parseInt(key.substring(PROPERTY_ID_PREFIX.length()).trim());
                  } catch (NumberFormatException invalidId) {
                     return;
                  }

                  for (String token : sg.OrderedPropertiesParser.splitWords(value)) {
                     int propertySeparator = token.indexOf(58, token.indexOf(58) + 1);
                     String typeName = propertySeparator > 0
                        ? token.substring(0, propertySeparator)
                        : token;
                     ResourceLocation location = ResourceLocation.tryParse(typeName);
                     if (location != null) {
                        BuiltInRegistries.ENTITY_TYPE
                           .getOptional(location)
                           .ifPresent(
                              entityType -> result.entityIds
                                 .putIfAbsent((EntityType<?>)entityType, entityId)
                           );
                     }
                  }
               }
            }
         );
      return result;
   }
}
