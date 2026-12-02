package net.minecraft.client.resources.metadata.texture;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record TextureMetadataSection(boolean blur, boolean clamp) {
   public static final boolean DEFAULT_BLUR = false;
   public static final boolean DEFAULT_CLAMP = false;
   public static final Codec<TextureMetadataSection> CODEC = RecordCodecBuilder.create(
      arg0_me38de484e7a04534 -> arg0_me38de484e7a04534.group(
            Codec.BOOL.optionalFieldOf("blur", false).forGetter(TextureMetadataSection::blur),
            Codec.BOOL.optionalFieldOf("clamp", false).forGetter(TextureMetadataSection::clamp)
         )
         .apply(arg0_me38de484e7a04534, TextureMetadataSection::new)
   );
   public static final MetadataSectionType<TextureMetadataSection> TYPE = new MetadataSectionType<>("texture", CODEC);
}
