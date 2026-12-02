package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap.Entry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class TextureSlots {
   public static final TextureSlots EMPTY = new TextureSlots(Map.of());
   private static final char REFERENCE_CHAR = '#';
   private final Map<String, Material> resolvedValues;

   private static void parseEntry(ResourceLocation var0, String var1, String var2, TextureSlots.Data.Builder var3) {
      if (isTextureReference(var2)) {
         var3.addReference(var1, var2.substring(1));
      } else {
         ResourceLocation var4 = ResourceLocation.tryParse(var2);
         if (var4 == null) {
            throw new JsonParseException(var2 + " is not valid resource location");
         }

         var3.addTexture(var1, new Material(var0, var4));
      }
   }

   private static boolean isTextureReference(String var0) {
      return var0.charAt(0) == '#';
   }

   @Nullable
   public Material getMaterial(String var1) {
      if (isTextureReference(var1)) {
         var1 = var1.substring(1);
      }

      return this.resolvedValues.get(var1);
   }

   public static TextureSlots.Data parseTextureMap(JsonObject var0, ResourceLocation var1) {
      TextureSlots.Data.Builder var2 = new TextureSlots.Data.Builder();

      for (java.util.Map.Entry<java.lang.String,com.google.gson.JsonElement> var4 : var0.entrySet()) {
         parseEntry(var1, (String)var4.getKey(), ((JsonElement)var4.getValue()).getAsString(), var2);
      }

      return var2.build();
   }

   TextureSlots(Map<String, Material> var1) {
      this.resolvedValues = var1;
   }

   @OnlyIn(Dist.CLIENT)
   public record Data(Map<String, TextureSlots.SlotContents> values) {
      public static final TextureSlots.Data EMPTY = new TextureSlots.Data(Map.of());

      @OnlyIn(Dist.CLIENT)
      public static class Builder {
         private final Map<String, TextureSlots.SlotContents> textureMap = new HashMap<>();

         public TextureSlots.Data build() {
            return this.textureMap.isEmpty() ? TextureSlots.Data.EMPTY : new TextureSlots.Data(Map.copyOf(this.textureMap));
         }

         public TextureSlots.Data.Builder addTexture(String var1, Material var2) {
            this.textureMap.put(var1, new TextureSlots.Value(var2));
            return this;
         }

         public TextureSlots.Data.Builder addReference(String var1, String var2) {
            this.textureMap.put(var1, new TextureSlots.Reference(var2));
            return this;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   record Reference(String target) implements TextureSlots.SlotContents {
   }

   @OnlyIn(Dist.CLIENT)
   public static class Resolver {
      private static final Logger LOGGER = LogUtils.getLogger();
      private final List<TextureSlots.Data> entries = new ArrayList<>();

      public TextureSlots.Resolver addFirst(TextureSlots.Data arg0_mce1631181f605669) {
         this.entries.addFirst(arg0_mce1631181f605669);
         return this;
      }

      public TextureSlots resolve(ModelDebugName arg0_m58844f10b3094cee) {
         if (this.entries.isEmpty()) {
            return TextureSlots.EMPTY;
         }

         Object2ObjectMap<String, Material> local2_2_m58844f10b3094cee = new Object2ObjectArrayMap<>();
         Object2ObjectMap<String, TextureSlots.Reference> local3_3_m58844f10b3094cee = new Object2ObjectArrayMap<>();

         for (TextureSlots.Data local5_5_m58844f10b3094cee : Lists.reverse(this.entries)) {
            local5_5_m58844f10b3094cee.values.forEach((arg2_m93d00d9d36ddc51d, arg3_m93d00d9d36ddc51d) -> {
               Objects.requireNonNull(arg3_m93d00d9d36ddc51d);
               switch (arg3_m93d00d9d36ddc51d) {
                  case TextureSlots.Value local6_4_m93d00d9d36ddc51d:
                     local3_3_m58844f10b3094cee.remove(arg2_m93d00d9d36ddc51d);
                     local2_2_m58844f10b3094cee.put(arg2_m93d00d9d36ddc51d, local6_4_m93d00d9d36ddc51d.material());
                     break;
                  case TextureSlots.Reference local7_6_m93d00d9d36ddc51d:
                     local2_2_m58844f10b3094cee.remove(arg2_m93d00d9d36ddc51d);
                     local3_3_m58844f10b3094cee.put(arg2_m93d00d9d36ddc51d, local7_6_m93d00d9d36ddc51d);
                     break;
                  default:
                     throw new MatchException(null, null);
               }
            });
         }

         if (local3_3_m58844f10b3094cee.isEmpty()) {
            return new TextureSlots(local2_2_m58844f10b3094cee);
         }

         boolean local4_9_m58844f10b3094cee = true;

         while (local4_9_m58844f10b3094cee) {
            local4_9_m58844f10b3094cee = false;
            ObjectIterator<Entry<String, TextureSlots.Reference>> local5_10_m58844f10b3094cee = Object2ObjectMaps.fastIterator(local3_3_m58844f10b3094cee);

            while (local5_10_m58844f10b3094cee.hasNext()) {
               Entry<String, TextureSlots.Reference> local6_11_m58844f10b3094cee = local5_10_m58844f10b3094cee.next();
               Material local7_12_m58844f10b3094cee = local2_2_m58844f10b3094cee.get(local6_11_m58844f10b3094cee.getValue().target);
               if (local7_12_m58844f10b3094cee != null) {
                  local2_2_m58844f10b3094cee.put(local6_11_m58844f10b3094cee.getKey(), local7_12_m58844f10b3094cee);
                  local5_10_m58844f10b3094cee.remove();
                  local4_9_m58844f10b3094cee = true;
               }
            }
         }

         if (!local3_3_m58844f10b3094cee.isEmpty()) {
            LOGGER.warn(
               "Unresolved texture references in {}:\n{}",
               arg0_m58844f10b3094cee.get(),
               local3_3_m58844f10b3094cee.entrySet()
                  .stream()
                  .map(arg0_m284e9a7936ffbe79 -> "\t#" + arg0_m284e9a7936ffbe79.getKey() + "-> #" + arg0_m284e9a7936ffbe79.getValue().target + "\n")
                  .collect(Collectors.joining())
            );
         }

         return new TextureSlots(local2_2_m58844f10b3094cee);
      }

      public TextureSlots.Resolver addLast(TextureSlots.Data arg0_m2508603d4c481338) {
         this.entries.addLast(arg0_m2508603d4c481338);
         return this;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public sealed interface SlotContents permits TextureSlots.Value, TextureSlots.Reference {
   }

   @OnlyIn(Dist.CLIENT)
   record Value(Material material) implements TextureSlots.SlotContents {
   }
}
