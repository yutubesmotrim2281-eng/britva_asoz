package net.minecraft.client.resources.model;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Material {
   public static final Comparator<Material> COMPARATOR = Comparator.comparing(Material::atlasLocation).thenComparing(Material::texture);
   private final ResourceLocation atlasLocation;
   private final ResourceLocation texture;
   @Nullable
   private RenderType renderType;

   @Override
   public boolean equals(Object arg0_m9fad010b64560ef7) {
      if (this == arg0_m9fad010b64560ef7) {
         return true;
      } else if (arg0_m9fad010b64560ef7 != null && this.getClass() == arg0_m9fad010b64560ef7.getClass()) {
         Material local2_2_m9fad010b64560ef7 = (Material)arg0_m9fad010b64560ef7;
         return this.atlasLocation.equals(local2_2_m9fad010b64560ef7.atlasLocation) && this.texture.equals(local2_2_m9fad010b64560ef7.texture);
      } else {
         return false;
      }
   }

   public ResourceLocation texture() {
      return this.texture;
   }

   public RenderType renderType(Function<ResourceLocation, RenderType> arg0_m2dfee18d33230568) {
      if (this.renderType == null) {
         this.renderType = arg0_m2dfee18d33230568.apply(this.atlasLocation);
      }

      return this.renderType;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.atlasLocation, this.texture);
   }

   public VertexConsumer buffer(MultiBufferSource arg0_m43ca0c419e4f3179, Function<ResourceLocation, RenderType> arg1_m43ca0c419e4f3179) {
      return this.sprite().wrap(arg0_m43ca0c419e4f3179.getBuffer(this.renderType(arg1_m43ca0c419e4f3179)));
   }

   public TextureAtlasSprite sprite() {
      return Minecraft.getInstance().getTextureAtlas(this.atlasLocation()).apply(this.texture());
   }

   public Material(ResourceLocation arg0_m867002fdcdd3bef4, ResourceLocation arg1_m867002fdcdd3bef4) {
      this.atlasLocation = arg0_m867002fdcdd3bef4;
      this.texture = arg1_m867002fdcdd3bef4;
   }

   public ResourceLocation atlasLocation() {
      return this.atlasLocation;
   }

   public VertexConsumer buffer(
      MultiBufferSource arg0_m250324d343ba8b37,
      Function<ResourceLocation, RenderType> arg1_m250324d343ba8b37,
      boolean arg2_m250324d343ba8b37,
      boolean arg3_m250324d343ba8b37
   ) {
      return this.sprite()
         .wrap(ItemRenderer.getFoilBuffer(arg0_m250324d343ba8b37, this.renderType(arg1_m250324d343ba8b37), arg2_m250324d343ba8b37, arg3_m250324d343ba8b37));
   }

   @Override
   public String toString() {
      return "Material{atlasLocation=" + this.atlasLocation + ", texture=" + this.texture + "}";
   }
}
