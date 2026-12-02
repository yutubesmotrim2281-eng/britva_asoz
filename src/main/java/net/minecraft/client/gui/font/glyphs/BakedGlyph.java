package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Style;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class BakedGlyph {
   public static final float Z_FIGHTER = 0.001F;
   private final GlyphRenderTypes renderTypes;
   private final float u0;
   private final float u1;
   private final float v0;
   private final float v1;
   private final float left;
   private final float right;
   private final float up;
   private final float down;

   private void buildEffect(
      BakedGlyph.Effect arg0_m803dc7d89de892e4,
      float arg1_m803dc7d89de892e4,
      float arg2_m803dc7d89de892e4,
      int arg3_m803dc7d89de892e4,
      VertexConsumer arg4_m803dc7d89de892e4,
      int arg5_m803dc7d89de892e4,
      Matrix4f arg6_m803dc7d89de892e4
   ) {
      arg4_m803dc7d89de892e4.addVertex(
            arg6_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.x0 + arg1_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.y0 + arg1_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.depth + arg2_m803dc7d89de892e4
         )
         .setColor(arg3_m803dc7d89de892e4)
         .setUv(this.u0, this.v0)
         .setLight(arg5_m803dc7d89de892e4);
      arg4_m803dc7d89de892e4.addVertex(
            arg6_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.x1 + arg1_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.y0 + arg1_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.depth + arg2_m803dc7d89de892e4
         )
         .setColor(arg3_m803dc7d89de892e4)
         .setUv(this.u0, this.v1)
         .setLight(arg5_m803dc7d89de892e4);
      arg4_m803dc7d89de892e4.addVertex(
            arg6_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.x1 + arg1_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.y1 + arg1_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.depth + arg2_m803dc7d89de892e4
         )
         .setColor(arg3_m803dc7d89de892e4)
         .setUv(this.u1, this.v1)
         .setLight(arg5_m803dc7d89de892e4);
      arg4_m803dc7d89de892e4.addVertex(
            arg6_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.x0 + arg1_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.y1 + arg1_m803dc7d89de892e4,
            arg0_m803dc7d89de892e4.depth + arg2_m803dc7d89de892e4
         )
         .setColor(arg3_m803dc7d89de892e4)
         .setUv(this.u1, this.v0)
         .setLight(arg5_m803dc7d89de892e4);
   }

   private void render(
      boolean arg0_m277fad55bda193a4,
      float arg1_m277fad55bda193a4,
      float arg2_m277fad55bda193a4,
      Matrix4f arg3_m277fad55bda193a4,
      VertexConsumer arg4_m277fad55bda193a4,
      int arg5_m277fad55bda193a4,
      boolean arg6_m277fad55bda193a4,
      int arg7_m277fad55bda193a4
   ) {
      this.render(
         arg0_m277fad55bda193a4,
         arg1_m277fad55bda193a4,
         arg2_m277fad55bda193a4,
         0.0F,
         arg3_m277fad55bda193a4,
         arg4_m277fad55bda193a4,
         arg5_m277fad55bda193a4,
         arg6_m277fad55bda193a4,
         arg7_m277fad55bda193a4
      );
   }

   public RenderType renderType(Font.DisplayMode arg0_m76c83b922e2e7398) {
      return this.renderTypes.select(arg0_m76c83b922e2e7398);
   }

   public BakedGlyph(
      GlyphRenderTypes arg0_mfac0e21cb887cb51,
      float arg1_mfac0e21cb887cb51,
      float arg2_mfac0e21cb887cb51,
      float arg3_mfac0e21cb887cb51,
      float arg4_mfac0e21cb887cb51,
      float arg5_mfac0e21cb887cb51,
      float arg6_mfac0e21cb887cb51,
      float arg7_mfac0e21cb887cb51,
      float arg8_mfac0e21cb887cb51
   ) {
      this.renderTypes = arg0_mfac0e21cb887cb51;
      this.u0 = arg1_mfac0e21cb887cb51;
      this.u1 = arg2_mfac0e21cb887cb51;
      this.v0 = arg3_mfac0e21cb887cb51;
      this.v1 = arg4_mfac0e21cb887cb51;
      this.left = arg5_mfac0e21cb887cb51;
      this.right = arg6_mfac0e21cb887cb51;
      this.up = arg7_mfac0e21cb887cb51;
      this.down = arg8_mfac0e21cb887cb51;
   }

   public void renderChar(
      BakedGlyph.GlyphInstance arg0_mca4c56f06bce25df, Matrix4f arg1_mca4c56f06bce25df, VertexConsumer arg2_mca4c56f06bce25df, int arg3_mca4c56f06bce25df
   ) {
      Style local5_1_mca4c56f06bce25df = arg0_mca4c56f06bce25df.style();
      boolean local6_2_mca4c56f06bce25df = local5_1_mca4c56f06bce25df.isItalic();
      float local7_3_mca4c56f06bce25df = arg0_mca4c56f06bce25df.x();
      float local8_4_mca4c56f06bce25df = arg0_mca4c56f06bce25df.y();
      int local9_5_mca4c56f06bce25df = arg0_mca4c56f06bce25df.color();
      int local10_6_mca4c56f06bce25df = arg0_mca4c56f06bce25df.shadowColor();
      boolean local11_7_mca4c56f06bce25df = local5_1_mca4c56f06bce25df.isBold();
      if (arg0_mca4c56f06bce25df.hasShadow()) {
         this.render(
            local6_2_mca4c56f06bce25df,
            local7_3_mca4c56f06bce25df + arg0_mca4c56f06bce25df.shadowOffset(),
            local8_4_mca4c56f06bce25df + arg0_mca4c56f06bce25df.shadowOffset(),
            arg1_mca4c56f06bce25df,
            arg2_mca4c56f06bce25df,
            local10_6_mca4c56f06bce25df,
            local11_7_mca4c56f06bce25df,
            arg3_mca4c56f06bce25df
         );
         this.render(
            local6_2_mca4c56f06bce25df,
            local7_3_mca4c56f06bce25df,
            local8_4_mca4c56f06bce25df,
            0.03F,
            arg1_mca4c56f06bce25df,
            arg2_mca4c56f06bce25df,
            local9_5_mca4c56f06bce25df,
            local11_7_mca4c56f06bce25df,
            arg3_mca4c56f06bce25df
         );
      } else {
         this.render(
            local6_2_mca4c56f06bce25df,
            local7_3_mca4c56f06bce25df,
            local8_4_mca4c56f06bce25df,
            arg1_mca4c56f06bce25df,
            arg2_mca4c56f06bce25df,
            local9_5_mca4c56f06bce25df,
            local11_7_mca4c56f06bce25df,
            arg3_mca4c56f06bce25df
         );
      }

      if (local11_7_mca4c56f06bce25df) {
         if (arg0_mca4c56f06bce25df.hasShadow()) {
            this.render(
               local6_2_mca4c56f06bce25df,
               local7_3_mca4c56f06bce25df + arg0_mca4c56f06bce25df.boldOffset() + arg0_mca4c56f06bce25df.shadowOffset(),
               local8_4_mca4c56f06bce25df + arg0_mca4c56f06bce25df.shadowOffset(),
               0.001F,
               arg1_mca4c56f06bce25df,
               arg2_mca4c56f06bce25df,
               local10_6_mca4c56f06bce25df,
               true,
               arg3_mca4c56f06bce25df
            );
            this.render(
               local6_2_mca4c56f06bce25df,
               local7_3_mca4c56f06bce25df + arg0_mca4c56f06bce25df.boldOffset(),
               local8_4_mca4c56f06bce25df,
               0.03F,
               arg1_mca4c56f06bce25df,
               arg2_mca4c56f06bce25df,
               local9_5_mca4c56f06bce25df,
               true,
               arg3_mca4c56f06bce25df
            );
         } else {
            this.render(
               local6_2_mca4c56f06bce25df,
               local7_3_mca4c56f06bce25df + arg0_mca4c56f06bce25df.boldOffset(),
               local8_4_mca4c56f06bce25df,
               arg1_mca4c56f06bce25df,
               arg2_mca4c56f06bce25df,
               local9_5_mca4c56f06bce25df,
               true,
               arg3_mca4c56f06bce25df
            );
         }
      }
   }

   public void renderEffect(
      BakedGlyph.Effect arg0_mec375188840ddfbe, Matrix4f arg1_mec375188840ddfbe, VertexConsumer arg2_mec375188840ddfbe, int arg3_mec375188840ddfbe
   ) {
      if (arg0_mec375188840ddfbe.hasShadow()) {
         this.buildEffect(
            arg0_mec375188840ddfbe,
            arg0_mec375188840ddfbe.shadowOffset(),
            0.0F,
            arg0_mec375188840ddfbe.shadowColor(),
            arg2_mec375188840ddfbe,
            arg3_mec375188840ddfbe,
            arg1_mec375188840ddfbe
         );
         this.buildEffect(
            arg0_mec375188840ddfbe, 0.0F, 0.03F, arg0_mec375188840ddfbe.color, arg2_mec375188840ddfbe, arg3_mec375188840ddfbe, arg1_mec375188840ddfbe
         );
      } else {
         this.buildEffect(
            arg0_mec375188840ddfbe, 0.0F, 0.0F, arg0_mec375188840ddfbe.color, arg2_mec375188840ddfbe, arg3_mec375188840ddfbe, arg1_mec375188840ddfbe
         );
      }
   }

   private void render(
      boolean arg0_mafee20dfc75d72c8,
      float arg1_mafee20dfc75d72c8,
      float arg2_mafee20dfc75d72c8,
      float arg3_mafee20dfc75d72c8,
      Matrix4f arg4_mafee20dfc75d72c8,
      VertexConsumer arg5_mafee20dfc75d72c8,
      int arg6_mafee20dfc75d72c8,
      boolean arg7_mafee20dfc75d72c8,
      int arg8_mafee20dfc75d72c8
   ) {
      float local10_1_mafee20dfc75d72c8 = arg1_mafee20dfc75d72c8 + this.left;
      float local11_2_mafee20dfc75d72c8 = arg1_mafee20dfc75d72c8 + this.right;
      float local12_3_mafee20dfc75d72c8 = arg2_mafee20dfc75d72c8 + this.up;
      float local13_4_mafee20dfc75d72c8 = arg2_mafee20dfc75d72c8 + this.down;
      float local14_7_mafee20dfc75d72c8 = arg0_mafee20dfc75d72c8 ? 1.0F - 0.25F * this.up : 0.0F;
      float local15_10_mafee20dfc75d72c8 = arg0_mafee20dfc75d72c8 ? 1.0F - 0.25F * this.down : 0.0F;
      float local16_13_mafee20dfc75d72c8 = arg7_mafee20dfc75d72c8 ? 0.1F : 0.0F;
      arg5_mafee20dfc75d72c8.addVertex(
            arg4_mafee20dfc75d72c8,
            local10_1_mafee20dfc75d72c8 + local14_7_mafee20dfc75d72c8 - local16_13_mafee20dfc75d72c8,
            local12_3_mafee20dfc75d72c8 - local16_13_mafee20dfc75d72c8,
            arg3_mafee20dfc75d72c8
         )
         .setColor(arg6_mafee20dfc75d72c8)
         .setUv(this.u0, this.v0)
         .setLight(arg8_mafee20dfc75d72c8);
      arg5_mafee20dfc75d72c8.addVertex(
            arg4_mafee20dfc75d72c8,
            local10_1_mafee20dfc75d72c8 + local15_10_mafee20dfc75d72c8 - local16_13_mafee20dfc75d72c8,
            local13_4_mafee20dfc75d72c8 + local16_13_mafee20dfc75d72c8,
            arg3_mafee20dfc75d72c8
         )
         .setColor(arg6_mafee20dfc75d72c8)
         .setUv(this.u0, this.v1)
         .setLight(arg8_mafee20dfc75d72c8);
      arg5_mafee20dfc75d72c8.addVertex(
            arg4_mafee20dfc75d72c8,
            local11_2_mafee20dfc75d72c8 + local15_10_mafee20dfc75d72c8 + local16_13_mafee20dfc75d72c8,
            local13_4_mafee20dfc75d72c8 + local16_13_mafee20dfc75d72c8,
            arg3_mafee20dfc75d72c8
         )
         .setColor(arg6_mafee20dfc75d72c8)
         .setUv(this.u1, this.v1)
         .setLight(arg8_mafee20dfc75d72c8);
      arg5_mafee20dfc75d72c8.addVertex(
            arg4_mafee20dfc75d72c8,
            local11_2_mafee20dfc75d72c8 + local14_7_mafee20dfc75d72c8 + local16_13_mafee20dfc75d72c8,
            local12_3_mafee20dfc75d72c8 - local16_13_mafee20dfc75d72c8,
            arg3_mafee20dfc75d72c8
         )
         .setColor(arg6_mafee20dfc75d72c8)
         .setUv(this.u1, this.v0)
         .setLight(arg8_mafee20dfc75d72c8);
   }

   @OnlyIn(Dist.CLIENT)
   public record Effect(float x0, float y0, float x1, float y1, float depth, int color, int shadowColor, float shadowOffset) {
      boolean hasShadow() {
         return this.shadowColor() != 0;
      }

      public Effect(
         float arg0_m45a275b7c83e45ce,
         float arg1_m45a275b7c83e45ce,
         float arg2_m45a275b7c83e45ce,
         float arg3_m45a275b7c83e45ce,
         float arg4_m45a275b7c83e45ce,
         int arg5_m45a275b7c83e45ce
      ) {
         this(
            arg0_m45a275b7c83e45ce,
            arg1_m45a275b7c83e45ce,
            arg2_m45a275b7c83e45ce,
            arg3_m45a275b7c83e45ce,
            arg4_m45a275b7c83e45ce,
            arg5_m45a275b7c83e45ce,
            0,
            0.0F
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record GlyphInstance(float x, float y, int color, int shadowColor, BakedGlyph glyph, Style style, float boldOffset, float shadowOffset) {
      boolean hasShadow() {
         return this.shadowColor() != 0;
      }
   }
}
