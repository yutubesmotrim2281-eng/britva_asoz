package net.minecraft.client.model.geom.builders;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CubeListBuilder {
   private static final Set<Direction> ALL_VISIBLE = EnumSet.allOf(Direction.class);
   private final List<CubeDefinition> cubes = Lists.newArrayList();
   private int xTexOffs;
   private int yTexOffs;
   private boolean mirror;

   public CubeListBuilder mirror(boolean arg0_mebb29c5918f83540) {
      this.mirror = arg0_mebb29c5918f83540;
      return this;
   }

   public CubeListBuilder addBox(
      float arg0_m6ce690c38ba60d34,
      float arg1_m6ce690c38ba60d34,
      float arg2_m6ce690c38ba60d34,
      float arg3_m6ce690c38ba60d34,
      float arg4_m6ce690c38ba60d34,
      float arg5_m6ce690c38ba60d34,
      boolean arg6_m6ce690c38ba60d34
   ) {
      this.cubes
         .add(
            new CubeDefinition(
               null,
               this.xTexOffs,
               this.yTexOffs,
               arg0_m6ce690c38ba60d34,
               arg1_m6ce690c38ba60d34,
               arg2_m6ce690c38ba60d34,
               arg3_m6ce690c38ba60d34,
               arg4_m6ce690c38ba60d34,
               arg5_m6ce690c38ba60d34,
               CubeDeformation.NONE,
               arg6_m6ce690c38ba60d34,
               1.0F,
               1.0F,
               ALL_VISIBLE
            )
         );
      return this;
   }

   public CubeListBuilder addBox(
      String arg0_ma2c5e21fb4e57ef4,
      float arg1_ma2c5e21fb4e57ef4,
      float arg2_ma2c5e21fb4e57ef4,
      float arg3_ma2c5e21fb4e57ef4,
      float arg4_ma2c5e21fb4e57ef4,
      float arg5_ma2c5e21fb4e57ef4,
      float arg6_ma2c5e21fb4e57ef4,
      CubeDeformation arg7_ma2c5e21fb4e57ef4
   ) {
      this.cubes
         .add(
            new CubeDefinition(
               arg0_ma2c5e21fb4e57ef4,
               this.xTexOffs,
               this.yTexOffs,
               arg1_ma2c5e21fb4e57ef4,
               arg2_ma2c5e21fb4e57ef4,
               arg3_ma2c5e21fb4e57ef4,
               arg4_ma2c5e21fb4e57ef4,
               arg5_ma2c5e21fb4e57ef4,
               arg6_ma2c5e21fb4e57ef4,
               arg7_ma2c5e21fb4e57ef4,
               this.mirror,
               1.0F,
               1.0F,
               ALL_VISIBLE
            )
         );
      return this;
   }

   public List<CubeDefinition> getCubes() {
      return ImmutableList.copyOf(this.cubes);
   }

   public CubeListBuilder addBox(
      String arg0_m4bee6eb003299634,
      float arg1_m4bee6eb003299634,
      float arg2_m4bee6eb003299634,
      float arg3_m4bee6eb003299634,
      float arg4_m4bee6eb003299634,
      float arg5_m4bee6eb003299634,
      float arg6_m4bee6eb003299634
   ) {
      this.cubes
         .add(
            new CubeDefinition(
               arg0_m4bee6eb003299634,
               this.xTexOffs,
               this.yTexOffs,
               arg1_m4bee6eb003299634,
               arg2_m4bee6eb003299634,
               arg3_m4bee6eb003299634,
               arg4_m4bee6eb003299634,
               arg5_m4bee6eb003299634,
               arg6_m4bee6eb003299634,
               CubeDeformation.NONE,
               this.mirror,
               1.0F,
               1.0F,
               ALL_VISIBLE
            )
         );
      return this;
   }

   public CubeListBuilder addBox(
      float arg0_m4c0c8c7a3bd08409,
      float arg1_m4c0c8c7a3bd08409,
      float arg2_m4c0c8c7a3bd08409,
      float arg3_m4c0c8c7a3bd08409,
      float arg4_m4c0c8c7a3bd08409,
      float arg5_m4c0c8c7a3bd08409,
      CubeDeformation arg6_m4c0c8c7a3bd08409,
      float arg7_m4c0c8c7a3bd08409,
      float arg8_m4c0c8c7a3bd08409
   ) {
      this.cubes
         .add(
            new CubeDefinition(
               null,
               this.xTexOffs,
               this.yTexOffs,
               arg0_m4c0c8c7a3bd08409,
               arg1_m4c0c8c7a3bd08409,
               arg2_m4c0c8c7a3bd08409,
               arg3_m4c0c8c7a3bd08409,
               arg4_m4c0c8c7a3bd08409,
               arg5_m4c0c8c7a3bd08409,
               arg6_m4c0c8c7a3bd08409,
               this.mirror,
               arg7_m4c0c8c7a3bd08409,
               arg8_m4c0c8c7a3bd08409,
               ALL_VISIBLE
            )
         );
      return this;
   }

   public CubeListBuilder addBox(
      float arg0_m8a29b8a12818014e,
      float arg1_m8a29b8a12818014e,
      float arg2_m8a29b8a12818014e,
      float arg3_m8a29b8a12818014e,
      float arg4_m8a29b8a12818014e,
      float arg5_m8a29b8a12818014e
   ) {
      this.cubes
         .add(
            new CubeDefinition(
               null,
               this.xTexOffs,
               this.yTexOffs,
               arg0_m8a29b8a12818014e,
               arg1_m8a29b8a12818014e,
               arg2_m8a29b8a12818014e,
               arg3_m8a29b8a12818014e,
               arg4_m8a29b8a12818014e,
               arg5_m8a29b8a12818014e,
               CubeDeformation.NONE,
               this.mirror,
               1.0F,
               1.0F,
               ALL_VISIBLE
            )
         );
      return this;
   }

   public CubeListBuilder mirror() {
      return this.mirror(true);
   }

   public CubeListBuilder addBox(
      String arg0_m6e30e6e29fe0adf8,
      float arg1_m6e30e6e29fe0adf8,
      float arg2_m6e30e6e29fe0adf8,
      float arg3_m6e30e6e29fe0adf8,
      int arg4_m6e30e6e29fe0adf8,
      int arg5_m6e30e6e29fe0adf8,
      int arg6_m6e30e6e29fe0adf8,
      int arg7_m6e30e6e29fe0adf8,
      int arg8_m6e30e6e29fe0adf8
   ) {
      this.texOffs(arg7_m6e30e6e29fe0adf8, arg8_m6e30e6e29fe0adf8);
      this.cubes
         .add(
            new CubeDefinition(
               arg0_m6e30e6e29fe0adf8,
               this.xTexOffs,
               this.yTexOffs,
               arg1_m6e30e6e29fe0adf8,
               arg2_m6e30e6e29fe0adf8,
               arg3_m6e30e6e29fe0adf8,
               arg4_m6e30e6e29fe0adf8,
               arg5_m6e30e6e29fe0adf8,
               arg6_m6e30e6e29fe0adf8,
               CubeDeformation.NONE,
               this.mirror,
               1.0F,
               1.0F,
               ALL_VISIBLE
            )
         );
      return this;
   }

   public CubeListBuilder texOffs(int arg0_m0df3ff1c8f046439, int arg1_m0df3ff1c8f046439) {
      this.xTexOffs = arg0_m0df3ff1c8f046439;
      this.yTexOffs = arg1_m0df3ff1c8f046439;
      return this;
   }

   public static CubeListBuilder create() {
      return new CubeListBuilder();
   }

   public CubeListBuilder addBox(
      float arg0_m9c230cd4f95e9539,
      float arg1_m9c230cd4f95e9539,
      float arg2_m9c230cd4f95e9539,
      float arg3_m9c230cd4f95e9539,
      float arg4_m9c230cd4f95e9539,
      float arg5_m9c230cd4f95e9539,
      CubeDeformation arg6_m9c230cd4f95e9539
   ) {
      this.cubes
         .add(
            new CubeDefinition(
               null,
               this.xTexOffs,
               this.yTexOffs,
               arg0_m9c230cd4f95e9539,
               arg1_m9c230cd4f95e9539,
               arg2_m9c230cd4f95e9539,
               arg3_m9c230cd4f95e9539,
               arg4_m9c230cd4f95e9539,
               arg5_m9c230cd4f95e9539,
               arg6_m9c230cd4f95e9539,
               this.mirror,
               1.0F,
               1.0F,
               ALL_VISIBLE
            )
         );
      return this;
   }

   public CubeListBuilder addBox(
      float arg0_m21d11784069deab9,
      float arg1_m21d11784069deab9,
      float arg2_m21d11784069deab9,
      float arg3_m21d11784069deab9,
      float arg4_m21d11784069deab9,
      float arg5_m21d11784069deab9,
      Set<Direction> arg6_m21d11784069deab9
   ) {
      this.cubes
         .add(
            new CubeDefinition(
               null,
               this.xTexOffs,
               this.yTexOffs,
               arg0_m21d11784069deab9,
               arg1_m21d11784069deab9,
               arg2_m21d11784069deab9,
               arg3_m21d11784069deab9,
               arg4_m21d11784069deab9,
               arg5_m21d11784069deab9,
               CubeDeformation.NONE,
               this.mirror,
               1.0F,
               1.0F,
               arg6_m21d11784069deab9
            )
         );
      return this;
   }

   public CubeListBuilder addBox(
      String arg0_m99476067e41aa3ce,
      float arg1_m99476067e41aa3ce,
      float arg2_m99476067e41aa3ce,
      float arg3_m99476067e41aa3ce,
      int arg4_m99476067e41aa3ce,
      int arg5_m99476067e41aa3ce,
      int arg6_m99476067e41aa3ce,
      CubeDeformation arg7_m99476067e41aa3ce,
      int arg8_m99476067e41aa3ce,
      int arg9_m99476067e41aa3ce
   ) {
      this.texOffs(arg8_m99476067e41aa3ce, arg9_m99476067e41aa3ce);
      this.cubes
         .add(
            new CubeDefinition(
               arg0_m99476067e41aa3ce,
               this.xTexOffs,
               this.yTexOffs,
               arg1_m99476067e41aa3ce,
               arg2_m99476067e41aa3ce,
               arg3_m99476067e41aa3ce,
               arg4_m99476067e41aa3ce,
               arg5_m99476067e41aa3ce,
               arg6_m99476067e41aa3ce,
               arg7_m99476067e41aa3ce,
               this.mirror,
               1.0F,
               1.0F,
               ALL_VISIBLE
            )
         );
      return this;
   }
}
