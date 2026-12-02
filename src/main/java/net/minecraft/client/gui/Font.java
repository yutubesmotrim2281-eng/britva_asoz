package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringDecomposer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class Font {
   private static final float EFFECT_DEPTH = 0.01F;
   public static final float SHADOW_DEPTH = 0.03F;
   public static final int NO_SHADOW = 0;
   public static final int ALPHA_CUTOFF = 8;
   public final int lineHeight = 9;
   public final RandomSource random = RandomSource.create();
   private final Function<ResourceLocation, FontSet> fonts;
   final boolean filterFishyGlyphs;
   private final StringSplitter splitter;

   private float renderText(
      FormattedCharSequence arg0_mf644ce71b89ce3cd,
      float arg1_mf644ce71b89ce3cd,
      float arg2_mf644ce71b89ce3cd,
      int arg3_mf644ce71b89ce3cd,
      boolean arg4_mf644ce71b89ce3cd,
      Matrix4f arg5_mf644ce71b89ce3cd,
      MultiBufferSource arg6_mf644ce71b89ce3cd,
      Font.DisplayMode arg7_mf644ce71b89ce3cd,
      int arg8_mf644ce71b89ce3cd,
      int arg9_mf644ce71b89ce3cd,
      boolean arg10_mf644ce71b89ce3cd
   ) {
      Font.StringRenderOutput local12_1_mf644ce71b89ce3cd = new Font.StringRenderOutput(
         arg6_mf644ce71b89ce3cd,
         arg1_mf644ce71b89ce3cd,
         arg2_mf644ce71b89ce3cd,
         arg3_mf644ce71b89ce3cd,
         arg8_mf644ce71b89ce3cd,
         arg4_mf644ce71b89ce3cd,
         arg5_mf644ce71b89ce3cd,
         arg7_mf644ce71b89ce3cd,
         arg9_mf644ce71b89ce3cd,
         arg10_mf644ce71b89ce3cd
      );
      arg0_mf644ce71b89ce3cd.accept(local12_1_mf644ce71b89ce3cd);
      return local12_1_mf644ce71b89ce3cd.finish(arg1_mf644ce71b89ce3cd);
   }

   public int drawInBatch(
      String arg0_m54553c9687765878,
      float arg1_m54553c9687765878,
      float arg2_m54553c9687765878,
      int arg3_m54553c9687765878,
      boolean arg4_m54553c9687765878,
      Matrix4f arg5_m54553c9687765878,
      MultiBufferSource arg6_m54553c9687765878,
      Font.DisplayMode arg7_m54553c9687765878,
      int arg8_m54553c9687765878,
      int arg9_m54553c9687765878
   ) {
      if (this.isBidirectional()) {
         arg0_m54553c9687765878 = this.bidirectionalShaping(arg0_m54553c9687765878);
      }

      return this.drawInternal(
         arg0_m54553c9687765878,
         arg1_m54553c9687765878,
         arg2_m54553c9687765878,
         arg3_m54553c9687765878,
         arg4_m54553c9687765878,
         arg5_m54553c9687765878,
         arg6_m54553c9687765878,
         arg7_m54553c9687765878,
         arg8_m54553c9687765878,
         arg9_m54553c9687765878,
         true
      );
   }

   public Font(Function<ResourceLocation, FontSet> arg0_m3b1b9e7d7952086a, boolean arg1_m3b1b9e7d7952086a) {
      this.fonts = arg0_m3b1b9e7d7952086a;
      this.filterFishyGlyphs = arg1_m3b1b9e7d7952086a;
      this.splitter = new StringSplitter(
         (arg0_ma88c0b62a2d9e03d, arg1_ma88c0b62a2d9e03d) -> this.getFontSet(arg1_ma88c0b62a2d9e03d.getFont())
            .getGlyphInfo(arg0_ma88c0b62a2d9e03d, this.filterFishyGlyphs)
            .getAdvance(arg1_ma88c0b62a2d9e03d.isBold())
      );
   }

   private int drawInternal(
      FormattedCharSequence arg0_m2d9afd1dcb438a90,
      float arg1_m2d9afd1dcb438a90,
      float arg2_m2d9afd1dcb438a90,
      int arg3_m2d9afd1dcb438a90,
      boolean arg4_m2d9afd1dcb438a90,
      Matrix4f arg5_m2d9afd1dcb438a90,
      MultiBufferSource arg6_m2d9afd1dcb438a90,
      Font.DisplayMode arg7_m2d9afd1dcb438a90,
      int arg8_m2d9afd1dcb438a90,
      int arg9_m2d9afd1dcb438a90,
      boolean arg10_m2d9afd1dcb438a90
   ) {
      arg3_m2d9afd1dcb438a90 = adjustColor(arg3_m2d9afd1dcb438a90);
      arg1_m2d9afd1dcb438a90 = this.renderText(
         arg0_m2d9afd1dcb438a90,
         arg1_m2d9afd1dcb438a90,
         arg2_m2d9afd1dcb438a90,
         arg3_m2d9afd1dcb438a90,
         arg4_m2d9afd1dcb438a90,
         arg5_m2d9afd1dcb438a90,
         arg6_m2d9afd1dcb438a90,
         arg7_m2d9afd1dcb438a90,
         arg8_m2d9afd1dcb438a90,
         arg9_m2d9afd1dcb438a90,
         arg10_m2d9afd1dcb438a90
      );
      return (int)arg1_m2d9afd1dcb438a90 + (arg4_m2d9afd1dcb438a90 ? 1 : 0);
   }

   public StringSplitter getSplitter() {
      return this.splitter;
   }

   private int drawInternal(
      String arg0_mcb4869a27f4d9080,
      float arg1_mcb4869a27f4d9080,
      float arg2_mcb4869a27f4d9080,
      int arg3_mcb4869a27f4d9080,
      boolean arg4_mcb4869a27f4d9080,
      Matrix4f arg5_mcb4869a27f4d9080,
      MultiBufferSource arg6_mcb4869a27f4d9080,
      Font.DisplayMode arg7_mcb4869a27f4d9080,
      int arg8_mcb4869a27f4d9080,
      int arg9_mcb4869a27f4d9080,
      boolean arg10_mcb4869a27f4d9080
   ) {
      arg3_mcb4869a27f4d9080 = adjustColor(arg3_mcb4869a27f4d9080);
      arg1_mcb4869a27f4d9080 = this.renderText(
         arg0_mcb4869a27f4d9080,
         arg1_mcb4869a27f4d9080,
         arg2_mcb4869a27f4d9080,
         arg3_mcb4869a27f4d9080,
         arg4_mcb4869a27f4d9080,
         arg5_mcb4869a27f4d9080,
         arg6_mcb4869a27f4d9080,
         arg7_mcb4869a27f4d9080,
         arg8_mcb4869a27f4d9080,
         arg9_mcb4869a27f4d9080,
         arg10_mcb4869a27f4d9080
      );
      return (int)arg1_mcb4869a27f4d9080 + (arg4_mcb4869a27f4d9080 ? 1 : 0);
   }

   public String plainSubstrByWidth(String arg0_m592432c7764aa274, int arg1_m592432c7764aa274) {
      return this.splitter.plainHeadByWidth(arg0_m592432c7764aa274, arg1_m592432c7764aa274, Style.EMPTY);
   }

   public int drawInBatch(
      Component arg0_meccc65f33a0dba6a,
      float arg1_meccc65f33a0dba6a,
      float arg2_meccc65f33a0dba6a,
      int arg3_meccc65f33a0dba6a,
      boolean arg4_meccc65f33a0dba6a,
      Matrix4f arg5_meccc65f33a0dba6a,
      MultiBufferSource arg6_meccc65f33a0dba6a,
      Font.DisplayMode arg7_meccc65f33a0dba6a,
      int arg8_meccc65f33a0dba6a,
      int arg9_meccc65f33a0dba6a
   ) {
      return this.drawInBatch(
         arg0_meccc65f33a0dba6a,
         arg1_meccc65f33a0dba6a,
         arg2_meccc65f33a0dba6a,
         arg3_meccc65f33a0dba6a,
         arg4_meccc65f33a0dba6a,
         arg5_meccc65f33a0dba6a,
         arg6_meccc65f33a0dba6a,
         arg7_meccc65f33a0dba6a,
         arg8_meccc65f33a0dba6a,
         arg9_meccc65f33a0dba6a,
         true
      );
   }

   public int width(String arg0_mcc6a52d62f72fabd) {
      return Mth.ceil(this.splitter.stringWidth(arg0_mcc6a52d62f72fabd));
   }

   public String bidirectionalShaping(String arg0_me252729e02c74a68) {
      try {
         Bidi local2_1_me252729e02c74a68 = new Bidi(new ArabicShaping(8).shape(arg0_me252729e02c74a68), 127);
         local2_1_me252729e02c74a68.setReorderingMode(0);
         return local2_1_me252729e02c74a68.writeReordered(2);
      } catch (ArabicShapingException local2_4_me252729e02c74a68) {
         return arg0_me252729e02c74a68;
      }
   }

   public int drawInBatch(
      FormattedCharSequence arg0_ma8df36ebecbc6042,
      float arg1_ma8df36ebecbc6042,
      float arg2_ma8df36ebecbc6042,
      int arg3_ma8df36ebecbc6042,
      boolean arg4_ma8df36ebecbc6042,
      Matrix4f arg5_ma8df36ebecbc6042,
      MultiBufferSource arg6_ma8df36ebecbc6042,
      Font.DisplayMode arg7_ma8df36ebecbc6042,
      int arg8_ma8df36ebecbc6042,
      int arg9_ma8df36ebecbc6042
   ) {
      return this.drawInternal(
         arg0_ma8df36ebecbc6042,
         arg1_ma8df36ebecbc6042,
         arg2_ma8df36ebecbc6042,
         arg3_ma8df36ebecbc6042,
         arg4_ma8df36ebecbc6042,
         arg5_ma8df36ebecbc6042,
         arg6_ma8df36ebecbc6042,
         arg7_ma8df36ebecbc6042,
         arg8_ma8df36ebecbc6042,
         arg9_ma8df36ebecbc6042,
         true
      );
   }

   public int drawInBatch(
      Component arg0_m12218b5c8231e65b,
      float arg1_m12218b5c8231e65b,
      float arg2_m12218b5c8231e65b,
      int arg3_m12218b5c8231e65b,
      boolean arg4_m12218b5c8231e65b,
      Matrix4f arg5_m12218b5c8231e65b,
      MultiBufferSource arg6_m12218b5c8231e65b,
      Font.DisplayMode arg7_m12218b5c8231e65b,
      int arg8_m12218b5c8231e65b,
      int arg9_m12218b5c8231e65b,
      boolean arg10_m12218b5c8231e65b
   ) {
      return this.drawInternal(
         arg0_m12218b5c8231e65b.getVisualOrderText(),
         arg1_m12218b5c8231e65b,
         arg2_m12218b5c8231e65b,
         arg3_m12218b5c8231e65b,
         arg4_m12218b5c8231e65b,
         arg5_m12218b5c8231e65b,
         arg6_m12218b5c8231e65b,
         arg7_m12218b5c8231e65b,
         arg8_m12218b5c8231e65b,
         arg9_m12218b5c8231e65b,
         arg10_m12218b5c8231e65b
      );
   }

   public List<FormattedCharSequence> split(FormattedText arg0_m345a38bf6f81d1c9, int arg1_m345a38bf6f81d1c9) {
      return Language.getInstance().getVisualOrder(this.splitter.splitLines(arg0_m345a38bf6f81d1c9, arg1_m345a38bf6f81d1c9, Style.EMPTY));
   }

   public int width(FormattedCharSequence arg0_m7e9078ce767c0700) {
      return Mth.ceil(this.splitter.stringWidth(arg0_m7e9078ce767c0700));
   }

   FontSet getFontSet(ResourceLocation arg0_m539fd85cb9347a45) {
      return this.fonts.apply(arg0_m539fd85cb9347a45);
   }

   public int width(FormattedText arg0_m82b2d37b1ccbfa80) {
      return Mth.ceil(this.splitter.stringWidth(arg0_m82b2d37b1ccbfa80));
   }

   public boolean isBidirectional() {
      return Language.getInstance().isDefaultRightToLeft();
   }

   public String plainSubstrByWidth(String arg0_ma12feb45eb09bb1b, int arg1_ma12feb45eb09bb1b, boolean arg2_ma12feb45eb09bb1b) {
      return arg2_ma12feb45eb09bb1b
         ? this.splitter.plainTailByWidth(arg0_ma12feb45eb09bb1b, arg1_ma12feb45eb09bb1b, Style.EMPTY)
         : this.splitter.plainHeadByWidth(arg0_ma12feb45eb09bb1b, arg1_ma12feb45eb09bb1b, Style.EMPTY);
   }

   private float renderText(
      String arg0_m6a52405070c0802e,
      float arg1_m6a52405070c0802e,
      float arg2_m6a52405070c0802e,
      int arg3_m6a52405070c0802e,
      boolean arg4_m6a52405070c0802e,
      Matrix4f arg5_m6a52405070c0802e,
      MultiBufferSource arg6_m6a52405070c0802e,
      Font.DisplayMode arg7_m6a52405070c0802e,
      int arg8_m6a52405070c0802e,
      int arg9_m6a52405070c0802e,
      boolean arg10_m6a52405070c0802e
   ) {
      Font.StringRenderOutput local12_1_m6a52405070c0802e = new Font.StringRenderOutput(
         arg6_m6a52405070c0802e,
         arg1_m6a52405070c0802e,
         arg2_m6a52405070c0802e,
         arg3_m6a52405070c0802e,
         arg8_m6a52405070c0802e,
         arg4_m6a52405070c0802e,
         arg5_m6a52405070c0802e,
         arg7_m6a52405070c0802e,
         arg9_m6a52405070c0802e,
         arg10_m6a52405070c0802e
      );
      StringDecomposer.iterateFormatted(arg0_m6a52405070c0802e, Style.EMPTY, local12_1_m6a52405070c0802e);
      return local12_1_m6a52405070c0802e.finish(arg1_m6a52405070c0802e);
   }

   public FormattedText substrByWidth(FormattedText arg0_mc383969127815398, int arg1_mc383969127815398) {
      return this.splitter.headByWidth(arg0_mc383969127815398, arg1_mc383969127815398, Style.EMPTY);
   }

   public int wordWrapHeight(FormattedText arg0_m00ef6f76d9dad7ab, int arg1_m00ef6f76d9dad7ab) {
      return 9 * this.splitter.splitLines(arg0_m00ef6f76d9dad7ab, arg1_m00ef6f76d9dad7ab, Style.EMPTY).size();
   }

   private static int adjustColor(int arg0_mfba3884d875b1d87) {
      return (arg0_mfba3884d875b1d87 & -67108864) == 0 ? ARGB.opaque(arg0_mfba3884d875b1d87) : arg0_mfba3884d875b1d87;
   }

   public int wordWrapHeight(String arg0_m42eb9c9f76e08387, int arg1_m42eb9c9f76e08387) {
      return 9 * this.splitter.splitLines(arg0_m42eb9c9f76e08387, arg1_m42eb9c9f76e08387, Style.EMPTY).size();
   }

   public void drawInBatch8xOutline(
      FormattedCharSequence arg0_maeaa0d6cc316b44d,
      float arg1_maeaa0d6cc316b44d,
      float arg2_maeaa0d6cc316b44d,
      int arg3_maeaa0d6cc316b44d,
      int arg4_maeaa0d6cc316b44d,
      Matrix4f arg5_maeaa0d6cc316b44d,
      MultiBufferSource arg6_maeaa0d6cc316b44d,
      int arg7_maeaa0d6cc316b44d
   ) {
      int local9_1_maeaa0d6cc316b44d = adjustColor(arg4_maeaa0d6cc316b44d);
      Font.StringRenderOutput local10_2_maeaa0d6cc316b44d = new Font.StringRenderOutput(
         arg6_maeaa0d6cc316b44d, 0.0F, 0.0F, local9_1_maeaa0d6cc316b44d, false, arg5_maeaa0d6cc316b44d, Font.DisplayMode.NORMAL, arg7_maeaa0d6cc316b44d
      );

      for (int local11_3_maeaa0d6cc316b44d = -1; local11_3_maeaa0d6cc316b44d <= 1; local11_3_maeaa0d6cc316b44d++) {
         for (int local12_4_maeaa0d6cc316b44d = -1; local12_4_maeaa0d6cc316b44d <= 1; local12_4_maeaa0d6cc316b44d++) {
            if (local11_3_maeaa0d6cc316b44d != 0 || local12_4_maeaa0d6cc316b44d != 0) {
               float[] local13_6_maeaa0d6cc316b44d = new float[]{arg1_maeaa0d6cc316b44d};
               int local14_7_maeaa0d6cc316b44d = local11_3_maeaa0d6cc316b44d;
               int local15_8_maeaa0d6cc316b44d = local12_4_maeaa0d6cc316b44d;
               arg0_maeaa0d6cc316b44d.accept(
                  (arg6_m84aca051f72a32f4, arg7_m84aca051f72a32f4, arg8_m84aca051f72a32f4) -> {
                     boolean local10_1_m84aca051f72a32f4 = arg7_m84aca051f72a32f4.isBold();
                     FontSet local11_2_m84aca051f72a32f4 = this.getFontSet(arg7_m84aca051f72a32f4.getFont());
                     GlyphInfo local12_3_m84aca051f72a32f4 = local11_2_m84aca051f72a32f4.getGlyphInfo(arg8_m84aca051f72a32f4, this.filterFishyGlyphs);
                     local10_2_maeaa0d6cc316b44d.x = local13_6_maeaa0d6cc316b44d[0]
                        + local14_7_maeaa0d6cc316b44d * local12_3_m84aca051f72a32f4.getShadowOffset();
                     local10_2_maeaa0d6cc316b44d.y = arg2_maeaa0d6cc316b44d + local15_8_maeaa0d6cc316b44d * local12_3_m84aca051f72a32f4.getShadowOffset();
                     local13_6_maeaa0d6cc316b44d[0] += local12_3_m84aca051f72a32f4.getAdvance(local10_1_m84aca051f72a32f4);
                     return local10_2_maeaa0d6cc316b44d.accept(
                        arg6_m84aca051f72a32f4, arg7_m84aca051f72a32f4.withColor(local9_1_maeaa0d6cc316b44d), arg8_m84aca051f72a32f4
                     );
                  }
               );
            }
         }
      }

      local10_2_maeaa0d6cc316b44d.renderCharacters();
      Font.StringRenderOutput local11_12_maeaa0d6cc316b44d = new Font.StringRenderOutput(
         arg6_maeaa0d6cc316b44d,
         arg1_maeaa0d6cc316b44d,
         arg2_maeaa0d6cc316b44d,
         adjustColor(arg3_maeaa0d6cc316b44d),
         false,
         arg5_maeaa0d6cc316b44d,
         Font.DisplayMode.POLYGON_OFFSET,
         arg7_maeaa0d6cc316b44d
      );
      arg0_maeaa0d6cc316b44d.accept(local11_12_maeaa0d6cc316b44d);
      local11_12_maeaa0d6cc316b44d.finish(arg1_maeaa0d6cc316b44d);
   }

   @OnlyIn(Dist.CLIENT)
   public enum DisplayMode {
      NORMAL,
      SEE_THROUGH,
      POLYGON_OFFSET;
   }

   @OnlyIn(Dist.CLIENT)
   class StringRenderOutput implements FormattedCharSink {
      final MultiBufferSource bufferSource;
      private final boolean drawShadow;
      private final int color;
      private final int backgroundColor;
      private final Matrix4f pose;
      private final Font.DisplayMode mode;
      private final int packedLightCoords;
      private final boolean inverseDepth;
      float x;
      float y;
      private final List<BakedGlyph.GlyphInstance> glyphInstances = new ArrayList<>();
      @Nullable
      private List<BakedGlyph.Effect> effects;

      private float getUnderTextEffectDepth() {
         return this.inverseDepth ? -0.01F : 0.01F;
      }

      private float getOverTextEffectDepth() {
         return this.inverseDepth ? 0.01F : -0.01F;
      }

      private int getShadowColor(Style arg0_md43fa01bccc0395a, int arg1_md43fa01bccc0395a) {
         Integer local3_1_md43fa01bccc0395a = arg0_md43fa01bccc0395a.getShadowColor();
         if (local3_1_md43fa01bccc0395a != null) {
            float local4_2_md43fa01bccc0395a = ARGB.alphaFloat(arg1_md43fa01bccc0395a);
            float local5_3_md43fa01bccc0395a = ARGB.alphaFloat(local3_1_md43fa01bccc0395a);
            return local4_2_md43fa01bccc0395a != 1.0F
               ? ARGB.color(ARGB.as8BitChannel(local4_2_md43fa01bccc0395a * local5_3_md43fa01bccc0395a), local3_1_md43fa01bccc0395a)
               : local3_1_md43fa01bccc0395a;
         } else {
            return this.drawShadow ? ARGB.scaleRGB(arg1_md43fa01bccc0395a, 0.25F) : 0;
         }
      }

      private void addEffect(BakedGlyph.Effect arg0_m724d6177c1dcbddb) {
         if (this.effects == null) {
            this.effects = Lists.newArrayList();
         }

         this.effects.add(arg0_m724d6177c1dcbddb);
      }

      private int getTextColor(@Nullable TextColor arg0_mbf4751c9f92fae5b) {
         if (arg0_mbf4751c9f92fae5b != null) {
            int local2_1_mbf4751c9f92fae5b = ARGB.alpha(this.color);
            int local3_2_mbf4751c9f92fae5b = arg0_mbf4751c9f92fae5b.getValue();
            return ARGB.color(local2_1_mbf4751c9f92fae5b, local3_2_mbf4751c9f92fae5b);
         } else {
            return this.color;
         }
      }

      public StringRenderOutput(
         MultiBufferSource arg1_mf0ca106b52309fa7,
         float arg2_mf0ca106b52309fa7,
         float arg3_mf0ca106b52309fa7,
         int arg4_mf0ca106b52309fa7,
         int arg5_mf0ca106b52309fa7,
         boolean arg6_mf0ca106b52309fa7,
         Matrix4f arg7_mf0ca106b52309fa7,
         Font.DisplayMode arg8_mf0ca106b52309fa7,
         int arg9_mf0ca106b52309fa7,
         boolean arg10_mf0ca106b52309fa7
      ) {
         this.bufferSource = arg1_mf0ca106b52309fa7;
         this.x = arg2_mf0ca106b52309fa7;
         this.y = arg3_mf0ca106b52309fa7;
         this.drawShadow = arg6_mf0ca106b52309fa7;
         this.color = arg4_mf0ca106b52309fa7;
         this.backgroundColor = arg5_mf0ca106b52309fa7;
         this.pose = arg7_mf0ca106b52309fa7;
         this.mode = arg8_mf0ca106b52309fa7;
         this.packedLightCoords = arg9_mf0ca106b52309fa7;
         this.inverseDepth = arg10_mf0ca106b52309fa7;
      }

      float finish(float arg0_m67c14a463a39513e) {
         BakedGlyph local2_1_m67c14a463a39513e = null;
         if (this.backgroundColor != 0) {
            BakedGlyph.Effect local3_2_m67c14a463a39513e = new BakedGlyph.Effect(
               arg0_m67c14a463a39513e - 1.0F, this.y + 9.0F, this.x, this.y - 1.0F, this.getUnderTextEffectDepth(), this.backgroundColor
            );
            local2_1_m67c14a463a39513e = Font.this.getFontSet(Style.DEFAULT_FONT).whiteGlyph();
            VertexConsumer local4_3_m67c14a463a39513e = this.bufferSource.getBuffer(local2_1_m67c14a463a39513e.renderType(this.mode));
            local2_1_m67c14a463a39513e.renderEffect(local3_2_m67c14a463a39513e, this.pose, local4_3_m67c14a463a39513e, this.packedLightCoords);
         }

         this.renderCharacters();
         if (this.effects != null) {
            if (local2_1_m67c14a463a39513e == null) {
               local2_1_m67c14a463a39513e = Font.this.getFontSet(Style.DEFAULT_FONT).whiteGlyph();
            }

            VertexConsumer local3_6_m67c14a463a39513e = this.bufferSource.getBuffer(local2_1_m67c14a463a39513e.renderType(this.mode));

            for (BakedGlyph.Effect local5_8_m67c14a463a39513e : this.effects) {
               local2_1_m67c14a463a39513e.renderEffect(local5_8_m67c14a463a39513e, this.pose, local3_6_m67c14a463a39513e, this.packedLightCoords);
            }
         }

         return this.x;
      }

      public StringRenderOutput(
         MultiBufferSource arg1_m7767b6e1e2dd8730,
         float arg2_m7767b6e1e2dd8730,
         float arg3_m7767b6e1e2dd8730,
         int arg4_m7767b6e1e2dd8730,
         boolean arg5_m7767b6e1e2dd8730,
         Matrix4f arg6_m7767b6e1e2dd8730,
         Font.DisplayMode arg7_m7767b6e1e2dd8730,
         int arg8_m7767b6e1e2dd8730
      ) {
         this(
            arg1_m7767b6e1e2dd8730,
            arg2_m7767b6e1e2dd8730,
            arg3_m7767b6e1e2dd8730,
            arg4_m7767b6e1e2dd8730,
            0,
            arg5_m7767b6e1e2dd8730,
            arg6_m7767b6e1e2dd8730,
            arg7_m7767b6e1e2dd8730,
            arg8_m7767b6e1e2dd8730,
            true
         );
      }

      void renderCharacters() {
         for (BakedGlyph.GlyphInstance local2_2_m9ba073b8bcd7b4a1 : this.glyphInstances) {
            BakedGlyph local3_3_m9ba073b8bcd7b4a1 = local2_2_m9ba073b8bcd7b4a1.glyph();
            VertexConsumer local4_4_m9ba073b8bcd7b4a1 = this.bufferSource.getBuffer(local3_3_m9ba073b8bcd7b4a1.renderType(this.mode));
            local3_3_m9ba073b8bcd7b4a1.renderChar(local2_2_m9ba073b8bcd7b4a1, this.pose, local4_4_m9ba073b8bcd7b4a1, this.packedLightCoords);
         }
      }

      @Override
      public boolean accept(int arg0_m164c4ff12473fbe6, Style arg1_m164c4ff12473fbe6, int arg2_m164c4ff12473fbe6) {
         FontSet local4_1_m164c4ff12473fbe6 = Font.this.getFontSet(arg1_m164c4ff12473fbe6.getFont());
         GlyphInfo local5_2_m164c4ff12473fbe6 = local4_1_m164c4ff12473fbe6.getGlyphInfo(arg2_m164c4ff12473fbe6, Font.this.filterFishyGlyphs);
         BakedGlyph local6_5_m164c4ff12473fbe6 = arg1_m164c4ff12473fbe6.isObfuscated() && arg2_m164c4ff12473fbe6 != 32
            ? local4_1_m164c4ff12473fbe6.getRandomGlyph(local5_2_m164c4ff12473fbe6)
            : local4_1_m164c4ff12473fbe6.getGlyph(arg2_m164c4ff12473fbe6);
         boolean local7_6_m164c4ff12473fbe6 = arg1_m164c4ff12473fbe6.isBold();
         TextColor local8_7_m164c4ff12473fbe6 = arg1_m164c4ff12473fbe6.getColor();
         int local9_8_m164c4ff12473fbe6 = this.getTextColor(local8_7_m164c4ff12473fbe6);
         int local10_9_m164c4ff12473fbe6 = this.getShadowColor(arg1_m164c4ff12473fbe6, local9_8_m164c4ff12473fbe6);
         float local11_10_m164c4ff12473fbe6 = local5_2_m164c4ff12473fbe6.getAdvance(local7_6_m164c4ff12473fbe6);
         float local12_13_m164c4ff12473fbe6 = arg0_m164c4ff12473fbe6 == 0 ? this.x - 1.0F : this.x;
         float local13_14_m164c4ff12473fbe6 = local5_2_m164c4ff12473fbe6.getShadowOffset();
         if (!(local6_5_m164c4ff12473fbe6 instanceof EmptyGlyph)) {
            float local14_17_m164c4ff12473fbe6 = local7_6_m164c4ff12473fbe6 ? local5_2_m164c4ff12473fbe6.getBoldOffset() : 0.0F;
            this.glyphInstances
               .add(
                  new BakedGlyph.GlyphInstance(
                     this.x,
                     this.y,
                     local9_8_m164c4ff12473fbe6,
                     local10_9_m164c4ff12473fbe6,
                     local6_5_m164c4ff12473fbe6,
                     arg1_m164c4ff12473fbe6,
                     local14_17_m164c4ff12473fbe6,
                     local13_14_m164c4ff12473fbe6
                  )
               );
         }

         if (arg1_m164c4ff12473fbe6.isStrikethrough()) {
            this.addEffect(
               new BakedGlyph.Effect(
                  local12_13_m164c4ff12473fbe6,
                  this.y + 4.5F,
                  this.x + local11_10_m164c4ff12473fbe6,
                  this.y + 4.5F - 1.0F,
                  this.getOverTextEffectDepth(),
                  local9_8_m164c4ff12473fbe6,
                  local10_9_m164c4ff12473fbe6,
                  local13_14_m164c4ff12473fbe6
               )
            );
         }

         if (arg1_m164c4ff12473fbe6.isUnderlined()) {
            this.addEffect(
               new BakedGlyph.Effect(
                  local12_13_m164c4ff12473fbe6,
                  this.y + 9.0F,
                  this.x + local11_10_m164c4ff12473fbe6,
                  this.y + 9.0F - 1.0F,
                  this.getOverTextEffectDepth(),
                  local9_8_m164c4ff12473fbe6,
                  local10_9_m164c4ff12473fbe6,
                  local13_14_m164c4ff12473fbe6
               )
            );
         }

         this.x += local11_10_m164c4ff12473fbe6;
         return true;
      }
   }
}
