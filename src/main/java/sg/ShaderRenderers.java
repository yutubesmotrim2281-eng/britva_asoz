package sg;

import lombok.Generated;

public class ShaderRenderers {
   private static final sg.ShaderRenderers INSTANCE = new sg.ShaderRenderers();
   private final sg.ShaderQuadRenderer<sg.RoundedFillMaterial> roundedFill = sg.ShaderQuadRenderer.create(new sg.RoundedFillMaterial(0.0F, 0.0F, 0.0F, 0.0F));
   private final sg.ShaderQuadRenderer<sg.RoundedOutlineMaterial> roundedOutline = sg.ShaderQuadRenderer.create(new sg.RoundedOutlineMaterial(0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   private final sg.ShaderQuadRenderer<sg.RoundedEdgeDistanceMaterial> roundedEdgeDistance = sg.ShaderQuadRenderer.create(new sg.RoundedEdgeDistanceMaterial(0.0F, 0.0F, 0.0F, false));
   private final sg.ShaderQuadRenderer<sg.RoundedFillOutlineMaterial> roundedFillOutline = sg.ShaderQuadRenderer.create(new sg.RoundedFillOutlineMaterial(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0, 0));
   private final sg.ShaderQuadRenderer<sg.DashedRoundedOutlineMaterial> dashedRoundedOutline = sg.ShaderQuadRenderer.create(new sg.DashedRoundedOutlineMaterial(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   private final sg.ShaderQuadRenderer<sg.RoundedVerticalGradientMaterial> roundedVerticalGradient = sg.ShaderQuadRenderer.create(new sg.RoundedVerticalGradientMaterial(0.0F, 0.0F, 0.0F, 0.0F, 0, 0));
   private final sg.ShaderQuadRenderer<sg.TextureAlphaMaterial> textureAlpha = sg.ShaderQuadRenderer.create(new sg.TextureAlphaMaterial());
   private final sg.ShaderQuadRenderer<sg.TextureRegionMaterial> textureRegion = sg.ShaderQuadRenderer.create(new sg.TextureRegionMaterial(0.0F, 0.0F, 0.0F, 0.0F));
   private final sg.ShaderQuadRenderer<sg.RoundedTextureRegionMaterial> roundedTextureRegion = sg.ShaderQuadRenderer.create(new sg.RoundedTextureRegionMaterial(0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   private final sg.ShaderQuadRenderer<sg.SmoothUnionMaterial> smoothUnion = sg.ShaderQuadRenderer.create(new sg.SmoothUnionMaterial());
   private final sg.ShaderQuadRenderer<sg.RoundedTextureTintMaterial> roundedTextureTint = sg.ShaderQuadRenderer.create(new sg.RoundedTextureTintMaterial());
   private final sg.ShaderQuadRenderer<sg.RoundedFramebufferMaterial> roundedFramebuffer = sg.ShaderQuadRenderer.create(new sg.RoundedFramebufferMaterial(0.0F, 0.0F, 0.0F, 0.0F));
   private final sg.ShaderQuadRenderer<sg.FourTapBlurMaterial> fourTapBlur = sg.ShaderQuadRenderer.create(new sg.FourTapBlurMaterial());
   private final sg.ShaderQuadRenderer<sg.RoundedPaletteGradientMaterial> roundedPaletteGradient;
   private final sg.ShaderQuadRenderer<sg.ColorPickerMaterial> colorPicker;
   private final sg.ShaderQuadRenderer<sg.RoundedGlowMaterial> roundedGlow;
   private final sg.ShaderQuadRenderer<sg.SilkMaterial> silk;
   private static final float DEFAULT_PALETTE_BLEND = 0.56F;

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedPaletteGradientMaterial> getRoundedPaletteGradientRenderer() {
      return this.roundedPaletteGradient;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedGlowMaterial> getRoundedGlowRenderer() {
      return this.roundedGlow;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.DashedRoundedOutlineMaterial> getDashedRoundedOutlineRenderer() {
      return this.dashedRoundedOutline;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.ColorPickerMaterial> getColorPickerRenderer() {
      return this.colorPicker;
   }

   @Generated
   public static sg.ShaderRenderers getInstance() {
      return INSTANCE;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.SilkMaterial> getSilkRenderer() {
      return this.silk;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedEdgeDistanceMaterial> getRoundedEdgeDistanceRenderer() {
      return this.roundedEdgeDistance;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedOutlineMaterial> getRoundedOutlineRenderer() {
      return this.roundedOutline;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedFillOutlineMaterial> getRoundedFillOutlineRenderer() {
      return this.roundedFillOutline;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.SmoothUnionMaterial> getSmoothUnionRenderer() {
      return this.smoothUnion;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.TextureRegionMaterial> getTextureRegionRenderer() {
      return this.textureRegion;
   }

   public ShaderRenderers() {
      this.roundedPaletteGradient = sg.ShaderQuadRenderer.create(new sg.RoundedPaletteGradientMaterial(0.0F, 0.0F, 0.0F, 0.0F, DEFAULT_PALETTE_BLEND, new int[]{0, 0}));
      this.colorPicker = sg.ShaderQuadRenderer.create(new sg.ColorPickerMaterial(0.0F, 0.0F, 0.0F, 0.0F, 0, 0, 0.0F));
      this.roundedGlow = sg.ShaderQuadRenderer.create(new sg.RoundedGlowMaterial(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      this.silk = sg.ShaderQuadRenderer.create(new sg.SilkMaterial(0, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.TextureAlphaMaterial> getTextureAlphaRenderer() {
      return this.textureAlpha;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedTextureRegionMaterial> getRoundedTextureRegionRenderer() {
      return this.roundedTextureRegion;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedFramebufferMaterial> getRoundedFramebufferRenderer() {
      return this.roundedFramebuffer;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedFillMaterial> getRoundedFillRenderer() {
      return this.roundedFill;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.FourTapBlurMaterial> getFourTapBlurRenderer() {
      return this.fourTapBlur;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedVerticalGradientMaterial> getRoundedVerticalGradientRenderer() {
      return this.roundedVerticalGradient;
   }

   @Generated
   public sg.ShaderQuadRenderer<sg.RoundedTextureTintMaterial> getRoundedTextureTintRenderer() {
      return this.roundedTextureTint;
   }
}
