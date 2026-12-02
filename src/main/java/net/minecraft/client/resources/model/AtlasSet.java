package net.minecraft.client.resources.model;

import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AtlasSet implements AutoCloseable {
   private final Map<ResourceLocation, AtlasSet.AtlasEntry> atlases;

   @Override
   public void close() {
      this.atlases.values().forEach(AtlasSet.AtlasEntry::close);
      this.atlases.clear();
   }

   public Map<ResourceLocation, CompletableFuture<AtlasSet.StitchResult>> scheduleLoad(
      ResourceManager arg0_m072f686428ed7ec1, int arg1_m072f686428ed7ec1, Executor arg2_m072f686428ed7ec1
   ) {
      return this.atlases
         .entrySet()
         .stream()
         .collect(
            Collectors.toMap(
               Entry::getKey,
               arg3_m04806fadc2e7fa97 -> {
                  AtlasSet.AtlasEntry local4_1_m04806fadc2e7fa97 = arg3_m04806fadc2e7fa97.getValue();
                  return SpriteLoader.create(local4_1_m04806fadc2e7fa97.atlas)
                     .loadAndStitch(arg0_m072f686428ed7ec1, local4_1_m04806fadc2e7fa97.atlasInfoLocation, arg1_m072f686428ed7ec1, arg2_m072f686428ed7ec1)
                     .thenApply(arg1_ma6c4b6afe6b67751 -> new AtlasSet.StitchResult(local4_1_m04806fadc2e7fa97.atlas, arg1_ma6c4b6afe6b67751));
               }
            )
         );
   }

   public AtlasSet(Map<ResourceLocation, ResourceLocation> arg0_mb5aec53808baee54, TextureManager arg1_mb5aec53808baee54) {
      this.atlases = arg0_mb5aec53808baee54.entrySet().stream().collect(Collectors.toMap(Entry::getKey, arg1_m3bf49aaf7b1ff0f6 -> {
         TextureAtlas local2_1_m3bf49aaf7b1ff0f6 = new TextureAtlas(arg1_m3bf49aaf7b1ff0f6.getKey());
         arg1_mb5aec53808baee54.register(arg1_m3bf49aaf7b1ff0f6.getKey(), local2_1_m3bf49aaf7b1ff0f6);
         return new AtlasSet.AtlasEntry(local2_1_m3bf49aaf7b1ff0f6, arg1_m3bf49aaf7b1ff0f6.getValue());
      }));
   }

   public TextureAtlas getAtlas(ResourceLocation arg0_m0d092fc96f388595) {
      return this.atlases.get(arg0_m0d092fc96f388595).atlas();
   }

   @OnlyIn(Dist.CLIENT)
   record AtlasEntry(TextureAtlas atlas, ResourceLocation atlasInfoLocation) implements AutoCloseable {
      @Override
      public void close() {
         this.atlas.clearTextureData();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class StitchResult {
      private final TextureAtlas atlas;
      private final SpriteLoader.Preparations preparations;

      public CompletableFuture<Void> readyForUpload() {
         return this.preparations.readyForUpload();
      }

      public void upload() {
         this.atlas.upload(this.preparations);
      }

      public TextureAtlasSprite missing() {
         return this.preparations.missing();
      }

      @Nullable
      public TextureAtlasSprite getSprite(ResourceLocation var1) {
         return this.preparations.regions().get(var1);
      }

      public StitchResult(TextureAtlas var1, SpriteLoader.Preparations var2) {
         this.atlas = var1;
         this.preparations = var2;
      }
   }
}
