package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import java.util.Optional;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OutlineBufferSource implements MultiBufferSource {
   private final MultiBufferSource.BufferSource bufferSource;
   private final MultiBufferSource.BufferSource outlineBufferSource = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
   private int teamR = 255;
   private int teamG = 255;
   private int teamB = 255;
   private int teamA = 255;

   public OutlineBufferSource(MultiBufferSource.BufferSource arg0_m38a97d044b22c7a4) {
      this.bufferSource = arg0_m38a97d044b22c7a4;
   }

   @Override
   public VertexConsumer getBuffer(RenderType arg0_mf1019e84a4b90032) {
      if (arg0_mf1019e84a4b90032.isOutline()) {
         VertexConsumer local2_1_mf1019e84a4b90032 = this.outlineBufferSource.getBuffer(arg0_mf1019e84a4b90032);
         return new OutlineBufferSource.EntityOutlineGenerator(local2_1_mf1019e84a4b90032, this.teamR, this.teamG, this.teamB, this.teamA);
      } else {
         VertexConsumer local2_3_mf1019e84a4b90032 = this.bufferSource.getBuffer(arg0_mf1019e84a4b90032);
         Optional<RenderType> local3_4_mf1019e84a4b90032 = arg0_mf1019e84a4b90032.outline();
         if (local3_4_mf1019e84a4b90032.isPresent()) {
            VertexConsumer local4_5_mf1019e84a4b90032 = this.outlineBufferSource.getBuffer(local3_4_mf1019e84a4b90032.get());
            OutlineBufferSource.EntityOutlineGenerator local5_6_mf1019e84a4b90032 = new OutlineBufferSource.EntityOutlineGenerator(
               local4_5_mf1019e84a4b90032, this.teamR, this.teamG, this.teamB, this.teamA
            );
            return VertexMultiConsumer.create(local5_6_mf1019e84a4b90032, local2_3_mf1019e84a4b90032);
         } else {
            return local2_3_mf1019e84a4b90032;
         }
      }
   }

   public void endOutlineBatch() {
      this.outlineBufferSource.endBatch();
   }

   public void setColor(int arg0_m95ec16447c000502, int arg1_m95ec16447c000502, int arg2_m95ec16447c000502, int arg3_m95ec16447c000502) {
      this.teamR = arg0_m95ec16447c000502;
      this.teamG = arg1_m95ec16447c000502;
      this.teamB = arg2_m95ec16447c000502;
      this.teamA = arg3_m95ec16447c000502;
   }

   @OnlyIn(Dist.CLIENT)
   record EntityOutlineGenerator(VertexConsumer delegate, int color) implements VertexConsumer {
      @Override
      public VertexConsumer setUv2(int arg0_ma9ea1ba7155d9b4f, int arg1_ma9ea1ba7155d9b4f) {
         return this;
      }

      @Override
      public VertexConsumer addVertex(float arg0_mfa98ede6a3dc1067, float arg1_mfa98ede6a3dc1067, float arg2_mfa98ede6a3dc1067) {
         this.delegate.addVertex(arg0_mfa98ede6a3dc1067, arg1_mfa98ede6a3dc1067, arg2_mfa98ede6a3dc1067).setColor(this.color);
         return this;
      }

      @Override
      public VertexConsumer setNormal(float arg0_md58235c67c625b86, float arg1_md58235c67c625b86, float arg2_md58235c67c625b86) {
         return this;
      }

      public EntityOutlineGenerator(
         VertexConsumer arg0_mecc75efa77434216, int arg1_mecc75efa77434216, int arg2_mecc75efa77434216, int arg3_mecc75efa77434216, int arg4_mecc75efa77434216
      ) {
         this(arg0_mecc75efa77434216, ARGB.color(arg4_mecc75efa77434216, arg1_mecc75efa77434216, arg2_mecc75efa77434216, arg3_mecc75efa77434216));
      }

      @Override
      public VertexConsumer setColor(int arg0_m2eb9104b60f72554, int arg1_m2eb9104b60f72554, int arg2_m2eb9104b60f72554, int arg3_m2eb9104b60f72554) {
         return this;
      }

      @Override
      public VertexConsumer setUv(float arg0_m9152573d1ee92cd9, float arg1_m9152573d1ee92cd9) {
         this.delegate.setUv(arg0_m9152573d1ee92cd9, arg1_m9152573d1ee92cd9);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int arg0_m77c55a3d9124afa5, int arg1_m77c55a3d9124afa5) {
         return this;
      }
   }
}
