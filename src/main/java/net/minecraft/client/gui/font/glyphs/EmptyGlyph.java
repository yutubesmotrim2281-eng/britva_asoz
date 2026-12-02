package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class EmptyGlyph extends BakedGlyph {
   public static final EmptyGlyph INSTANCE = new EmptyGlyph();

   @Override
   public void renderChar(
      BakedGlyph.GlyphInstance arg0_m10da0f3739a5aa9d, Matrix4f arg1_m10da0f3739a5aa9d, VertexConsumer arg2_m10da0f3739a5aa9d, int arg3_m10da0f3739a5aa9d
   ) {
   }

   public EmptyGlyph() {
      super(GlyphRenderTypes.createForColorTexture(ResourceLocation.withDefaultNamespace("")), 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }
}
