package net.minecraft.client.resources.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SimpleBakedModel implements BakedModel {
   public static final String PARTICLE_TEXTURE_REFERENCE = "particle";
   private final List<BakedQuad> unculledFaces;
   private final Map<Direction, List<BakedQuad>> culledFaces;
   private final boolean hasAmbientOcclusion;
   private final boolean isGui3d;
   private final boolean usesBlockLight;
   private final TextureAtlasSprite particleIcon;
   private final ItemTransforms transforms;

   @Override
   public boolean useAmbientOcclusion() {
      return this.hasAmbientOcclusion;
   }

   private static BakedQuad bakeFace(
      BlockElement arg0_m93fb7e7eef07f476,
      BlockElementFace arg1_m93fb7e7eef07f476,
      TextureAtlasSprite arg2_m93fb7e7eef07f476,
      Direction arg3_m93fb7e7eef07f476,
      ModelState arg4_m93fb7e7eef07f476
   ) {
      return FaceBakery.bakeQuad(
         arg0_m93fb7e7eef07f476.from,
         arg0_m93fb7e7eef07f476.to,
         arg1_m93fb7e7eef07f476,
         arg2_m93fb7e7eef07f476,
         arg3_m93fb7e7eef07f476,
         arg4_m93fb7e7eef07f476,
         arg0_m93fb7e7eef07f476.rotation,
         arg0_m93fb7e7eef07f476.shade,
         arg0_m93fb7e7eef07f476.lightEmission
      );
   }

   @Override
   public ItemTransforms getTransforms() {
      return this.transforms;
   }

   @Override
   public TextureAtlasSprite getParticleIcon() {
      return this.particleIcon;
   }

   public static BakedModel bakeElements(
      List<BlockElement> arg0_m8f79291d9356b792,
      TextureSlots arg1_m8f79291d9356b792,
      SpriteGetter arg2_m8f79291d9356b792,
      ModelState arg3_m8f79291d9356b792,
      boolean arg4_m8f79291d9356b792,
      boolean arg5_m8f79291d9356b792,
      boolean arg6_m8f79291d9356b792,
      ItemTransforms arg7_m8f79291d9356b792
   ) {
      TextureAtlasSprite local8_1_m8f79291d9356b792 = findSprite(arg2_m8f79291d9356b792, arg1_m8f79291d9356b792, "particle");
      SimpleBakedModel.Builder local9_2_m8f79291d9356b792 = new SimpleBakedModel.Builder(
            arg4_m8f79291d9356b792, arg5_m8f79291d9356b792, arg6_m8f79291d9356b792, arg7_m8f79291d9356b792
         )
         .particle(local8_1_m8f79291d9356b792);

      for (BlockElement local11_4_m8f79291d9356b792 : arg0_m8f79291d9356b792) {
         for (Direction local13_6_m8f79291d9356b792 : local11_4_m8f79291d9356b792.faces.keySet()) {
            BlockElementFace local14_7_m8f79291d9356b792 = local11_4_m8f79291d9356b792.faces.get(local13_6_m8f79291d9356b792);
            TextureAtlasSprite local15_8_m8f79291d9356b792 = findSprite(arg2_m8f79291d9356b792, arg1_m8f79291d9356b792, local14_7_m8f79291d9356b792.texture());
            if (local14_7_m8f79291d9356b792.cullForDirection() == null) {
               local9_2_m8f79291d9356b792.addUnculledFace(
                  bakeFace(
                     local11_4_m8f79291d9356b792, local14_7_m8f79291d9356b792, local15_8_m8f79291d9356b792, local13_6_m8f79291d9356b792, arg3_m8f79291d9356b792
                  )
               );
            } else {
               local9_2_m8f79291d9356b792.addCulledFace(
                  Direction.rotate(arg3_m8f79291d9356b792.getRotation().getMatrix(), local14_7_m8f79291d9356b792.cullForDirection()),
                  bakeFace(
                     local11_4_m8f79291d9356b792, local14_7_m8f79291d9356b792, local15_8_m8f79291d9356b792, local13_6_m8f79291d9356b792, arg3_m8f79291d9356b792
                  )
               );
            }
         }
      }

      return local9_2_m8f79291d9356b792.build();
   }

   @Override
   public boolean isGui3d() {
      return this.isGui3d;
   }

   @Override
   public boolean usesBlockLight() {
      return this.usesBlockLight;
   }

   private static TextureAtlasSprite findSprite(SpriteGetter arg0_mf624884c195ab360, TextureSlots arg1_mf624884c195ab360, String arg2_mf624884c195ab360) {
      Material local3_1_mf624884c195ab360 = arg1_mf624884c195ab360.getMaterial(arg2_mf624884c195ab360);
      return local3_1_mf624884c195ab360 != null
         ? arg0_mf624884c195ab360.get(local3_1_mf624884c195ab360)
         : arg0_mf624884c195ab360.reportMissingReference(arg2_mf624884c195ab360);
   }

   @Override
   public List<BakedQuad> getQuads(@Nullable BlockState arg0_m682f503f4aa29b8e, @Nullable Direction arg1_m682f503f4aa29b8e, RandomSource arg2_m682f503f4aa29b8e) {
      return arg1_m682f503f4aa29b8e == null ? this.unculledFaces : this.culledFaces.get(arg1_m682f503f4aa29b8e);
   }

   public SimpleBakedModel(
      List<BakedQuad> arg0_mfcec45de46b2e06e,
      Map<Direction, List<BakedQuad>> arg1_mfcec45de46b2e06e,
      boolean arg2_mfcec45de46b2e06e,
      boolean arg3_mfcec45de46b2e06e,
      boolean arg4_mfcec45de46b2e06e,
      TextureAtlasSprite arg5_mfcec45de46b2e06e,
      ItemTransforms arg6_mfcec45de46b2e06e
   ) {
      this.unculledFaces = arg0_mfcec45de46b2e06e;
      this.culledFaces = arg1_mfcec45de46b2e06e;
      this.hasAmbientOcclusion = arg2_mfcec45de46b2e06e;
      this.isGui3d = arg4_mfcec45de46b2e06e;
      this.usesBlockLight = arg3_mfcec45de46b2e06e;
      this.particleIcon = arg5_mfcec45de46b2e06e;
      this.transforms = arg6_mfcec45de46b2e06e;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final ImmutableList.Builder<BakedQuad> unculledFaces = ImmutableList.builder();
      private final EnumMap<Direction, ImmutableList.Builder<BakedQuad>> culledFaces = Maps.newEnumMap(Direction.class);
      private final boolean hasAmbientOcclusion;
      @Nullable
      private TextureAtlasSprite particleIcon;
      private final boolean usesBlockLight;
      private final boolean isGui3d;
      private final ItemTransforms transforms;

      public SimpleBakedModel.Builder particle(TextureAtlasSprite arg0_m1e24784bca622992) {
         this.particleIcon = arg0_m1e24784bca622992;
         return this;
      }

      public SimpleBakedModel.Builder item() {
         return this;
      }

      public BakedModel build() {
         if (this.particleIcon == null) {
            throw new RuntimeException("Missing particle!");
         }

         Map<Direction, List<BakedQuad>> local1_2_m41dea78e72673c2c = Maps.transformValues(this.culledFaces, ImmutableList.Builder::build);
         return new SimpleBakedModel(
            this.unculledFaces.build(),
            new EnumMap<>(local1_2_m41dea78e72673c2c),
            this.hasAmbientOcclusion,
            this.usesBlockLight,
            this.isGui3d,
            this.particleIcon,
            this.transforms
         );
      }

      public Builder(boolean arg0_mee4c835471a58e20, boolean arg1_mee4c835471a58e20, boolean arg2_mee4c835471a58e20, ItemTransforms arg3_mee4c835471a58e20) {
         this.hasAmbientOcclusion = arg0_mee4c835471a58e20;
         this.usesBlockLight = arg1_mee4c835471a58e20;
         this.isGui3d = arg2_mee4c835471a58e20;
         this.transforms = arg3_mee4c835471a58e20;

         for (Direction local8_2_mee4c835471a58e20 : Direction.values()) {
            this.culledFaces.put(local8_2_mee4c835471a58e20, ImmutableList.builder());
         }
      }

      public SimpleBakedModel.Builder addUnculledFace(BakedQuad arg0_md713c5ccb14f80ad) {
         this.unculledFaces.add(arg0_md713c5ccb14f80ad);
         return this;
      }

      public SimpleBakedModel.Builder addCulledFace(Direction arg0_m09a12fe4c6c21d27, BakedQuad arg1_m09a12fe4c6c21d27) {
         this.culledFaces.get(arg0_m09a12fe4c6c21d27).add(arg1_m09a12fe4c6c21d27);
         return this;
      }
   }
}
