package net.minecraft.world.entity.animal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public final class WolfVariant {
   public static final Codec<WolfVariant> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_m195533b1afb0cca4 -> arg0_m195533b1afb0cca4.group(
            ResourceLocation.CODEC.fieldOf("wild_texture").forGetter(arg0_md725af698ff5ede1 -> arg0_md725af698ff5ede1.wildTexture),
            ResourceLocation.CODEC.fieldOf("tame_texture").forGetter(arg0_m88847e6a1825a6b0 -> arg0_m88847e6a1825a6b0.tameTexture),
            ResourceLocation.CODEC.fieldOf("angry_texture").forGetter(arg0_m485bc600af3d5fd2 -> arg0_m485bc600af3d5fd2.angryTexture),
            RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("biomes").forGetter(WolfVariant::biomes)
         )
         .apply(arg0_m195533b1afb0cca4, WolfVariant::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, WolfVariant> DIRECT_STREAM_CODEC = StreamCodec.composite(
      ResourceLocation.STREAM_CODEC,
      WolfVariant::wildTexture,
      ResourceLocation.STREAM_CODEC,
      WolfVariant::tameTexture,
      ResourceLocation.STREAM_CODEC,
      WolfVariant::angryTexture,
      ByteBufCodecs.holderSet(Registries.BIOME),
      WolfVariant::biomes,
      WolfVariant::new
   );
   public static final Codec<Holder<WolfVariant>> CODEC = RegistryFileCodec.create(Registries.WOLF_VARIANT, DIRECT_CODEC);
   public static final StreamCodec<RegistryFriendlyByteBuf, Holder<WolfVariant>> STREAM_CODEC = ByteBufCodecs.holder(
      Registries.WOLF_VARIANT, DIRECT_STREAM_CODEC
   );
   private final ResourceLocation wildTexture;
   private final ResourceLocation tameTexture;
   private final ResourceLocation angryTexture;
   private final ResourceLocation wildTextureFull;
   private final ResourceLocation tameTextureFull;
   private final ResourceLocation angryTextureFull;
   private final HolderSet<Biome> biomes;

   private static ResourceLocation fullTextureId(ResourceLocation arg0_m4ea2dbc1e2e5eccc) {
      return arg0_m4ea2dbc1e2e5eccc.withPath(arg0_m9593f413ca328625 -> "textures/" + arg0_m9593f413ca328625 + ".png");
   }

   public ResourceLocation wildTexture() {
      return this.wildTextureFull;
   }

   public ResourceLocation angryTexture() {
      return this.angryTextureFull;
   }

   @Override
   public int hashCode() {
      int local1_1_mfcca8be0a4d21ba3 = 1;
      local1_1_mfcca8be0a4d21ba3 = 31 * local1_1_mfcca8be0a4d21ba3 + this.wildTexture.hashCode();
      local1_1_mfcca8be0a4d21ba3 = 31 * local1_1_mfcca8be0a4d21ba3 + this.tameTexture.hashCode();
      local1_1_mfcca8be0a4d21ba3 = 31 * local1_1_mfcca8be0a4d21ba3 + this.angryTexture.hashCode();
      return 31 * local1_1_mfcca8be0a4d21ba3 + this.biomes.hashCode();
   }

   public HolderSet<Biome> biomes() {
      return this.biomes;
   }

   public ResourceLocation tameTexture() {
      return this.tameTextureFull;
   }

   @Override
   public boolean equals(Object arg0_m03546c9698af2ac3) {
      if (arg0_m03546c9698af2ac3 == this) {
         return true;
      } else {
         return arg0_m03546c9698af2ac3 instanceof WolfVariant local2_2_m03546c9698af2ac3
            ? Objects.equals(this.wildTexture, local2_2_m03546c9698af2ac3.wildTexture)
               && Objects.equals(this.tameTexture, local2_2_m03546c9698af2ac3.tameTexture)
               && Objects.equals(this.angryTexture, local2_2_m03546c9698af2ac3.angryTexture)
               && Objects.equals(this.biomes, local2_2_m03546c9698af2ac3.biomes)
            : false;
      }
   }

   public WolfVariant(
      ResourceLocation arg0_mcf3cb0a52c8f6b08,
      ResourceLocation arg1_mcf3cb0a52c8f6b08,
      ResourceLocation arg2_mcf3cb0a52c8f6b08,
      HolderSet<Biome> arg3_mcf3cb0a52c8f6b08
   ) {
      this.wildTexture = arg0_mcf3cb0a52c8f6b08;
      this.wildTextureFull = fullTextureId(arg0_mcf3cb0a52c8f6b08);
      this.tameTexture = arg1_mcf3cb0a52c8f6b08;
      this.tameTextureFull = fullTextureId(arg1_mcf3cb0a52c8f6b08);
      this.angryTexture = arg2_mcf3cb0a52c8f6b08;
      this.angryTextureFull = fullTextureId(arg2_mcf3cb0a52c8f6b08);
      this.biomes = arg3_mcf3cb0a52c8f6b08;
   }
}
