package net.minecraft.client.renderer.block.model;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BakedQuad {
   protected final int[] vertices;
   protected final int tintIndex;
   protected final Direction direction;
   protected final TextureAtlasSprite sprite;
   private final boolean shade;
   private final int lightEmission;

   public BakedQuad(
      int[] arg0_m18a33cbdcb8b82d2,
      int arg1_m18a33cbdcb8b82d2,
      Direction arg2_m18a33cbdcb8b82d2,
      TextureAtlasSprite arg3_m18a33cbdcb8b82d2,
      boolean arg4_m18a33cbdcb8b82d2,
      int arg5_m18a33cbdcb8b82d2
   ) {
      this.vertices = arg0_m18a33cbdcb8b82d2;
      this.tintIndex = arg1_m18a33cbdcb8b82d2;
      this.direction = arg2_m18a33cbdcb8b82d2;
      this.sprite = arg3_m18a33cbdcb8b82d2;
      this.shade = arg4_m18a33cbdcb8b82d2;
      this.lightEmission = arg5_m18a33cbdcb8b82d2;
   }

   public int getTintIndex() {
      return this.tintIndex;
   }

   public TextureAtlasSprite getSprite() {
      return this.sprite;
   }

   public boolean isShade() {
      return this.shade;
   }

   public Direction getDirection() {
      return this.direction;
   }

   public int[] getVertices() {
      return this.vertices;
   }

   public boolean isTinted() {
      return this.tintIndex != -1;
   }

   public int getLightEmission() {
      return this.lightEmission;
   }
}
