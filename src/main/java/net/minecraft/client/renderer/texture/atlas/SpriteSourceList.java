package net.minecraft.client.renderer.texture.atlas;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class SpriteSourceList {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter ATLAS_INFO_CONVERTER = new FileToIdConverter("atlases", ".json");
   private final List<SpriteSource> sources;

   public List<Function<SpriteResourceLoader, SpriteContents>> list(ResourceManager var1) {
      final HashMap<ResourceLocation, SpriteSource.SpriteSupplier> var2 = new HashMap<>();
      SpriteSource.Output var3 = new SpriteSource.Output() {
         @Override
         public void add(ResourceLocation var1, SpriteSource.SpriteSupplier var2x) {
            SpriteSource.SpriteSupplier var3x = var2.put(var1, var2x);
            if (var3x != null) {
               var3x.discard();
            }
         }

         @Override
         public void removeAll(Predicate<ResourceLocation> var1) {
            Iterator var2x = var2.entrySet().iterator();

            while (var2x.hasNext()) {
               Entry var3x = (Entry)var2x.next();
               if (var1.test((ResourceLocation)var3x.getKey())) {
                  ((SpriteSource.SpriteSupplier)var3x.getValue()).discard();
                  var2x.remove();
               }
            }
         }
      };
      this.sources.forEach(var2x -> var2x.run(var1, var3));
      Builder<Function<SpriteResourceLoader, SpriteContents>> var4 = ImmutableList.builder();
      var4.add(var0 -> MissingTextureAtlasSprite.create());
      var4.addAll(var2.values());
      return var4.build();
   }

   private SpriteSourceList(List<SpriteSource> var1) {
      this.sources = var1;
   }

   public static SpriteSourceList load(ResourceManager var0, ResourceLocation var1) {
      ResourceLocation var2 = ATLAS_INFO_CONVERTER.idToFile(var1);
      ArrayList<SpriteSource> var3 = new ArrayList<>();

      for (Resource var5 : var0.getResourceStack(var2)) {
         try (BufferedReader var6 = var5.openAsReader()) {
            com.mojang.serialization.Dynamic<com.google.gson.JsonElement> var7 = new Dynamic<>(JsonOps.INSTANCE, JsonParser.parseReader(var6));
            var3.addAll(SpriteSources.FILE_CODEC.parse(var7).getOrThrow());
         } catch (Exception var11) {
            LOGGER.error("Failed to parse atlas definition {} in pack {}", var2, var5.sourcePackId(), var11);
         }
      }

      return new SpriteSourceList(var3);
   }
}
