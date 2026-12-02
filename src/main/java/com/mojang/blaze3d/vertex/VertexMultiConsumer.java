package com.mojang.blaze3d.vertex;

import java.util.function.Consumer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VertexMultiConsumer {
   public static VertexConsumer create(VertexConsumer arg0_m816e90524dc4e245, VertexConsumer arg1_m816e90524dc4e245) {
      return new VertexMultiConsumer.Double(arg0_m816e90524dc4e245, arg1_m816e90524dc4e245);
   }

   public static VertexConsumer create(VertexConsumer... arg0_m3d27761a43d66908) {
      return new VertexMultiConsumer.Multiple(arg0_m3d27761a43d66908);
   }

   public static VertexConsumer create(VertexConsumer arg0_ma0d24a059a7ffda2) {
      return arg0_ma0d24a059a7ffda2;
   }

   public static VertexConsumer create() {
      throw new IllegalArgumentException();
   }

   @OnlyIn(Dist.CLIENT)
   static class Double implements VertexConsumer {
      private final VertexConsumer first;
      private final VertexConsumer second;

      @Override
      public VertexConsumer setUv(float arg0_mbc50aadf6d2430de, float arg1_mbc50aadf6d2430de) {
         this.first.setUv(arg0_mbc50aadf6d2430de, arg1_mbc50aadf6d2430de);
         this.second.setUv(arg0_mbc50aadf6d2430de, arg1_mbc50aadf6d2430de);
         return this;
      }

      @Override
      public VertexConsumer setNormal(float arg0_ma227c8b35ed2a4c6, float arg1_ma227c8b35ed2a4c6, float arg2_ma227c8b35ed2a4c6) {
         this.first.setNormal(arg0_ma227c8b35ed2a4c6, arg1_ma227c8b35ed2a4c6, arg2_ma227c8b35ed2a4c6);
         this.second.setNormal(arg0_ma227c8b35ed2a4c6, arg1_ma227c8b35ed2a4c6, arg2_ma227c8b35ed2a4c6);
         return this;
      }

      public Double(VertexConsumer arg0_m6b4531874f17632e, VertexConsumer arg1_m6b4531874f17632e) {
         if (arg0_m6b4531874f17632e == arg1_m6b4531874f17632e) {
            throw new IllegalArgumentException("Duplicate delegates");
         }

         this.first = arg0_m6b4531874f17632e;
         this.second = arg1_m6b4531874f17632e;
      }

      @Override
      public VertexConsumer setColor(int arg0_m08e42ed1f21df5cc, int arg1_m08e42ed1f21df5cc, int arg2_m08e42ed1f21df5cc, int arg3_m08e42ed1f21df5cc) {
         this.first.setColor(arg0_m08e42ed1f21df5cc, arg1_m08e42ed1f21df5cc, arg2_m08e42ed1f21df5cc, arg3_m08e42ed1f21df5cc);
         this.second.setColor(arg0_m08e42ed1f21df5cc, arg1_m08e42ed1f21df5cc, arg2_m08e42ed1f21df5cc, arg3_m08e42ed1f21df5cc);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int arg0_m34090ac80ffc5d78, int arg1_m34090ac80ffc5d78) {
         this.first.setUv1(arg0_m34090ac80ffc5d78, arg1_m34090ac80ffc5d78);
         this.second.setUv1(arg0_m34090ac80ffc5d78, arg1_m34090ac80ffc5d78);
         return this;
      }

      @Override
      public VertexConsumer setUv2(int arg0_mf910a18ff0b7c61c, int arg1_mf910a18ff0b7c61c) {
         this.first.setUv2(arg0_mf910a18ff0b7c61c, arg1_mf910a18ff0b7c61c);
         this.second.setUv2(arg0_mf910a18ff0b7c61c, arg1_mf910a18ff0b7c61c);
         return this;
      }

      @Override
      public VertexConsumer addVertex(float arg0_m5c8bdb7faae041cd, float arg1_m5c8bdb7faae041cd, float arg2_m5c8bdb7faae041cd) {
         this.first.addVertex(arg0_m5c8bdb7faae041cd, arg1_m5c8bdb7faae041cd, arg2_m5c8bdb7faae041cd);
         this.second.addVertex(arg0_m5c8bdb7faae041cd, arg1_m5c8bdb7faae041cd, arg2_m5c8bdb7faae041cd);
         return this;
      }

      @Override
      public void addVertex(
         float arg0_m6bcda45c24fad6c2,
         float arg1_m6bcda45c24fad6c2,
         float arg2_m6bcda45c24fad6c2,
         int arg3_m6bcda45c24fad6c2,
         float arg4_m6bcda45c24fad6c2,
         float arg5_m6bcda45c24fad6c2,
         int arg6_m6bcda45c24fad6c2,
         int arg7_m6bcda45c24fad6c2,
         float arg8_m6bcda45c24fad6c2,
         float arg9_m6bcda45c24fad6c2,
         float arg10_m6bcda45c24fad6c2
      ) {
         this.first
            .addVertex(
               arg0_m6bcda45c24fad6c2,
               arg1_m6bcda45c24fad6c2,
               arg2_m6bcda45c24fad6c2,
               arg3_m6bcda45c24fad6c2,
               arg4_m6bcda45c24fad6c2,
               arg5_m6bcda45c24fad6c2,
               arg6_m6bcda45c24fad6c2,
               arg7_m6bcda45c24fad6c2,
               arg8_m6bcda45c24fad6c2,
               arg9_m6bcda45c24fad6c2,
               arg10_m6bcda45c24fad6c2
            );
         this.second
            .addVertex(
               arg0_m6bcda45c24fad6c2,
               arg1_m6bcda45c24fad6c2,
               arg2_m6bcda45c24fad6c2,
               arg3_m6bcda45c24fad6c2,
               arg4_m6bcda45c24fad6c2,
               arg5_m6bcda45c24fad6c2,
               arg6_m6bcda45c24fad6c2,
               arg7_m6bcda45c24fad6c2,
               arg8_m6bcda45c24fad6c2,
               arg9_m6bcda45c24fad6c2,
               arg10_m6bcda45c24fad6c2
            );
      }
   }

   @OnlyIn(Dist.CLIENT)
   record Multiple(VertexConsumer[] delegates) implements VertexConsumer {
      @Override
      public void addVertex(
         float arg0_mab9b4af6db23fdf2,
         float arg1_mab9b4af6db23fdf2,
         float arg2_mab9b4af6db23fdf2,
         int arg3_mab9b4af6db23fdf2,
         float arg4_mab9b4af6db23fdf2,
         float arg5_mab9b4af6db23fdf2,
         int arg6_mab9b4af6db23fdf2,
         int arg7_mab9b4af6db23fdf2,
         float arg8_mab9b4af6db23fdf2,
         float arg9_mab9b4af6db23fdf2,
         float arg10_mab9b4af6db23fdf2
      ) {
         this.forEach(
            arg11_m23df23c77fbd8b50 -> arg11_m23df23c77fbd8b50.addVertex(
               arg0_mab9b4af6db23fdf2,
               arg1_mab9b4af6db23fdf2,
               arg2_mab9b4af6db23fdf2,
               arg3_mab9b4af6db23fdf2,
               arg4_mab9b4af6db23fdf2,
               arg5_mab9b4af6db23fdf2,
               arg6_mab9b4af6db23fdf2,
               arg7_mab9b4af6db23fdf2,
               arg8_mab9b4af6db23fdf2,
               arg9_mab9b4af6db23fdf2,
               arg10_mab9b4af6db23fdf2
            )
         );
      }

      @Override
      public VertexConsumer setColor(int arg0_m5b077855295c7df3, int arg1_m5b077855295c7df3, int arg2_m5b077855295c7df3, int arg3_m5b077855295c7df3) {
         this.forEach(
            arg4_mb753fec72cc9b8f8 -> arg4_mb753fec72cc9b8f8.setColor(
               arg0_m5b077855295c7df3, arg1_m5b077855295c7df3, arg2_m5b077855295c7df3, arg3_m5b077855295c7df3
            )
         );
         return this;
      }

      @Override
      public VertexConsumer setUv1(int arg0_mf20b30c70428545e, int arg1_mf20b30c70428545e) {
         this.forEach(arg2_mf0a5ddcef340d109 -> arg2_mf0a5ddcef340d109.setUv1(arg0_mf20b30c70428545e, arg1_mf20b30c70428545e));
         return this;
      }

      @Override
      public VertexConsumer setUv2(int arg0_m72c48d9ae4d1820e, int arg1_m72c48d9ae4d1820e) {
         this.forEach(arg2_m4140872240742d45 -> arg2_m4140872240742d45.setUv2(arg0_m72c48d9ae4d1820e, arg1_m72c48d9ae4d1820e));
         return this;
      }

      Multiple(VertexConsumer[] delegates) {
         for (int local2_1_m799eabf72dcb9e8e = 0; local2_1_m799eabf72dcb9e8e < delegates.length; local2_1_m799eabf72dcb9e8e++) {
            for (int local3_2_m799eabf72dcb9e8e = local2_1_m799eabf72dcb9e8e + 1; local3_2_m799eabf72dcb9e8e < delegates.length; local3_2_m799eabf72dcb9e8e++) {
               if (delegates[local2_1_m799eabf72dcb9e8e] == delegates[local3_2_m799eabf72dcb9e8e]) {
                  throw new IllegalArgumentException("Duplicate delegates");
               }
            }
         }

         this.delegates = delegates;
      }

      private void forEach(Consumer<VertexConsumer> arg0_m73e8d135215f7451) {
         for (VertexConsumer local5_2_m73e8d135215f7451 : this.delegates) {
            arg0_m73e8d135215f7451.accept(local5_2_m73e8d135215f7451);
         }
      }

      @Override
      public VertexConsumer setNormal(float arg0_m0289d7990657bc7b, float arg1_m0289d7990657bc7b, float arg2_m0289d7990657bc7b) {
         this.forEach(arg3_mb780dd6bd9b1d99d -> arg3_mb780dd6bd9b1d99d.setNormal(arg0_m0289d7990657bc7b, arg1_m0289d7990657bc7b, arg2_m0289d7990657bc7b));
         return this;
      }

      @Override
      public VertexConsumer setUv(float arg0_mba378e1835d3a454, float arg1_mba378e1835d3a454) {
         this.forEach(arg2_m74b2dfd468236bae -> arg2_m74b2dfd468236bae.setUv(arg0_mba378e1835d3a454, arg1_mba378e1835d3a454));
         return this;
      }

      @Override
      public VertexConsumer addVertex(float arg0_m94caa651e175aa1e, float arg1_m94caa651e175aa1e, float arg2_m94caa651e175aa1e) {
         this.forEach(arg3_m440d8791b425097a -> arg3_m440d8791b425097a.addVertex(arg0_m94caa651e175aa1e, arg1_m94caa651e175aa1e, arg2_m94caa651e175aa1e));
         return this;
      }
   }
}
