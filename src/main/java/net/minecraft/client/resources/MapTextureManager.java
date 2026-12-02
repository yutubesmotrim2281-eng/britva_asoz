package net.minecraft.client.resources;

import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MapTextureManager implements AutoCloseable {
   private final Int2ObjectMap<MapTextureManager.MapInstance> maps = new Int2ObjectOpenHashMap<>();
   final TextureManager textureManager;

   private MapTextureManager.MapInstance getOrCreateMapInstance(MapId var1, MapItemSavedData var2) {
      return this.maps.compute(var1.id(), (var2x, var3) -> {
         if (var3 == null) {
            return new MapTextureManager.MapInstance(var2x, var2);
         }

         var3.replaceMapData(var2);
         return (MapTextureManager.MapInstance)var3;
      });
   }

   public void resetData() {
      for (MapTextureManager.MapInstance var2 : this.maps.values()) {
         var2.close();
      }

      this.maps.clear();
   }

   public ResourceLocation prepareMapTexture(MapId var1, MapItemSavedData var2) {
      MapTextureManager.MapInstance var3 = this.getOrCreateMapInstance(var1, var2);
      var3.updateTextureIfNeeded();
      return var3.location;
   }

   public void update(MapId var1, MapItemSavedData var2) {
      this.getOrCreateMapInstance(var1, var2).forceUpload();
   }

   @Override
   public void close() {
      this.resetData();
   }

   public MapTextureManager(TextureManager var1) {
      this.textureManager = var1;
   }

   @OnlyIn(Dist.CLIENT)
   class MapInstance implements AutoCloseable {
      private MapItemSavedData data;
      private final DynamicTexture texture;
      private boolean requiresUpload = true;
      final ResourceLocation location;

      MapInstance(int arg1_m23bdb833cf278cc4, MapItemSavedData arg2_m23bdb833cf278cc4) {
         this.data = arg2_m23bdb833cf278cc4;
         this.texture = new DynamicTexture(128, 128, true);
         this.location = ResourceLocation.withDefaultNamespace("map/" + arg1_m23bdb833cf278cc4);
         MapTextureManager.this.textureManager.register(this.location, this.texture);
      }

      @Override
      public void close() {
         this.texture.close();
      }

      void replaceMapData(MapItemSavedData arg0_m03c13e6a7f99b9d2) {
         boolean local2_3_m03c13e6a7f99b9d2 = this.data != arg0_m03c13e6a7f99b9d2;
         this.data = arg0_m03c13e6a7f99b9d2;
         this.requiresUpload |= local2_3_m03c13e6a7f99b9d2;
      }

      void updateTextureIfNeeded() {
         if (this.requiresUpload) {
            NativeImage local1_1_m4069d6f7851306bd = this.texture.getPixels();
            if (local1_1_m4069d6f7851306bd != null) {
               for (int local2_2_m4069d6f7851306bd = 0; local2_2_m4069d6f7851306bd < 128; local2_2_m4069d6f7851306bd++) {
                  for (int local3_3_m4069d6f7851306bd = 0; local3_3_m4069d6f7851306bd < 128; local3_3_m4069d6f7851306bd++) {
                     int local4_4_m4069d6f7851306bd = local3_3_m4069d6f7851306bd + local2_2_m4069d6f7851306bd * 128;
                     local1_1_m4069d6f7851306bd.setPixel(
                        local3_3_m4069d6f7851306bd, local2_2_m4069d6f7851306bd, MapColor.getColorFromPackedId(this.data.colors[local4_4_m4069d6f7851306bd])
                     );
                  }
               }
            }

            this.texture.upload();
            this.requiresUpload = false;
         }
      }

      public void forceUpload() {
         this.requiresUpload = true;
      }
   }
}
