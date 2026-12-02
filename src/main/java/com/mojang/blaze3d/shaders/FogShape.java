package com.mojang.blaze3d.shaders;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum FogShape {
   SPHERE(0),
   CYLINDER(1);

   private final int index;

   FogShape(int arg2_m40c5061b75b8471a) {
      this.index = arg2_m40c5061b75b8471a;
   }

   public int getIndex() {
      return this.index;
   }
}
