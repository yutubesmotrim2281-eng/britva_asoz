package net.minecraft.client.particle;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParticleDescription {
   private final List<ResourceLocation> textures;

   private ParticleDescription(List<ResourceLocation> var1) {
      this.textures = var1;
   }

   public static ParticleDescription fromJson(JsonObject var0) {
      JsonArray var1 = GsonHelper.getAsJsonArray(var0, "textures", null);
      if (var1 == null) {
         return new ParticleDescription(List.of());
      }

      java.util.List<net.minecraft.resources.ResourceLocation> var2 = Streams.stream(var1)
         .map(var0x -> GsonHelper.convertToString(var0x, "texture"))
         .map(ResourceLocation::parse)
         .collect(ImmutableList.toImmutableList());
      return new ParticleDescription(var2);
   }

   public List<ResourceLocation> getTextures() {
      return this.textures;
   }
}
