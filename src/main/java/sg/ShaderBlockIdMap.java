package sg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

final class ShaderBlockIdMap {
   private static final int NO_MATCH = Integer.MIN_VALUE;
   private final Map<BlockState, Integer> explicitStateIds = new IdentityHashMap<>();
   private final List<sg.ShaderBlockIdMap.BlockTagRule> tagRules = new ArrayList<>();
   private final Map<BlockState, Integer> tagStateCache = new ConcurrentHashMap<>();
   private static final int CACHE_NO_MATCH = Integer.MIN_VALUE;
   private static final int TAG_EXCEPTION_NO_MATCH = Integer.MIN_VALUE;
   private static final int TAG_FALLTHROUGH_NO_MATCH = Integer.MIN_VALUE;
   private static final String TAG_PREFIX = "#";
   private static final String SELECTOR_SEPARATOR = ":";
   private static final String DEFAULT_NAMESPACE = "minecraft";
   private static final String PROPERTY_VALUES_SEPARATOR = ",";
   private static final String BLOCK_KEY_PREFIX = "block.";
   private static final String BLOCK_KEY_STRIP_PREFIX = "block.";

   static sg.ShaderBlockIdMap parse(String propertiesText) {
      sg.ShaderBlockIdMap result = new sg.ShaderBlockIdMap();
      if (propertiesText != null) {
         sg.OrderedPropertiesParser.parseOrdered(propertiesText).forEach((key, selectors) -> {
            if (key.startsWith(BLOCK_KEY_PREFIX)) {
               int id;
               try {
                  id = Integer.parseInt(key.substring(BLOCK_KEY_STRIP_PREFIX.length()).trim());
               } catch (NumberFormatException invalidId) {
                  return;
               }

               for (String selector : sg.OrderedPropertiesParser.splitWords(selectors)) {
                  result.addRule(selector, id);
               }
            }
         });
      }

      return result;
   }

   int getId(BlockState state) {
      Integer explicitId = this.explicitStateIds.get(state);
      if (explicitId != null) {
         return explicitId;
      }

      if (this.tagRules.isEmpty()) {
         return 0;
      }

      int tagId = this.tagStateCache.computeIfAbsent(state, this::resolveTagId);
      return tagId == CACHE_NO_MATCH ? 0 : tagId;
   }

   private void addRule(String selector, int id) {
      boolean tagSelector = selector.startsWith(TAG_PREFIX);
      List<String> parts = new ArrayList<>(
         List.of((tagSelector ? selector.substring(1) : selector).split(SELECTOR_SEPARATOR))
      );
      String namespace = DEFAULT_NAMESPACE;
      if (parts.size() > 1 && parts.get(1).indexOf(61) < 0) {
         namespace = parts.remove(0);
      }

      String path = parts.remove(0);
      ResourceLocation location = ResourceLocation.tryBuild(namespace, path);
      if (location != null) {
         Map<String, Set<String>> filters = new HashMap<>();

         for (String filter : parts) {
            int equalsIndex = filter.indexOf(61);
            if (equalsIndex > 0) {
               filters.put(
                  filter.substring(0, equalsIndex),
                  Set.of(filter.substring(equalsIndex + 1).split(PROPERTY_VALUES_SEPARATOR))
               );
            }
         }

         if (tagSelector) {
            this.tagRules
               .add(new sg.ShaderBlockIdMap.BlockTagRule(TagKey.create(Registries.BLOCK, location), filters, id));
         } else if (BuiltInRegistries.BLOCK.containsKey(location)) {
            Block block = BuiltInRegistries.BLOCK.getValue(location);

            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
               if (matchesProperties(state, filters)) {
                  this.explicitStateIds.put(state, id);
               }
            }
         }
      }
   }

   private int resolveTagId(BlockState state) {
      for (sg.ShaderBlockIdMap.BlockTagRule rule : this.tagRules) {
         try {
            if (state.is(rule.key) && matchesProperties(state, rule.filters)) {
               return rule.id;
            }
         } catch (RuntimeException error) {
            return TAG_EXCEPTION_NO_MATCH;
         }
      }

      return TAG_FALLTHROUGH_NO_MATCH;
   }

   private static boolean matchesProperties(BlockState state, Map<String, Set<String>> filters) {
      for (Entry<String, Set<String>> filter : filters.entrySet()) {
         Property<?> property = state.getBlock().getStateDefinition().getProperty(filter.getKey());
         if (property == null
            || !filter.getValue().contains(propertyValueName(state, property))) {
            return false;
         }
      }

      return true;
   }

   private ShaderBlockIdMap() {
   }

   private static <T extends Comparable<T>> String propertyValueName(BlockState state, Property<T> property) {
      return property.getName(state.getValue(property));
   }

   private record BlockTagRule(TagKey<Block> key, Map<String, Set<String>> filters, int id) {
   }
}
