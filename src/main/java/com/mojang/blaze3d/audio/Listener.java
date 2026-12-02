package com.mojang.blaze3d.audio;

import com.mojang.blaze3d.audio.ListenerTransform;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.openal.AL10;

@OnlyIn(Dist.CLIENT)
public class Listener {
   private float gain = 1.0F;
   private ListenerTransform transform = ListenerTransform.INITIAL;

   public ListenerTransform getTransform() {
      return this.transform;
   }

   public float getGain() {
      return this.gain;
   }

   public void setGain(float arg0_mccabf0b727ef5231) {
      AL10.alListenerf(4106, arg0_mccabf0b727ef5231);
      this.gain = arg0_mccabf0b727ef5231;
   }

   public void reset() {
      this.setTransform(ListenerTransform.INITIAL);
   }

   public void setTransform(ListenerTransform arg0_m9dcfb2d129f69aef) {
      this.transform = arg0_m9dcfb2d129f69aef;
      Vec3 local2_1_m9dcfb2d129f69aef = arg0_m9dcfb2d129f69aef.position();
      Vec3 local3_2_m9dcfb2d129f69aef = arg0_m9dcfb2d129f69aef.forward();
      Vec3 local4_3_m9dcfb2d129f69aef = arg0_m9dcfb2d129f69aef.up();
      AL10.alListener3f(4100, (float)local2_1_m9dcfb2d129f69aef.x, (float)local2_1_m9dcfb2d129f69aef.y, (float)local2_1_m9dcfb2d129f69aef.z);
      AL10.alListenerfv(
         4111,
         new float[]{
            (float)local3_2_m9dcfb2d129f69aef.x,
            (float)local3_2_m9dcfb2d129f69aef.y,
            (float)local3_2_m9dcfb2d129f69aef.z,
            (float)local4_3_m9dcfb2d129f69aef.x(),
            (float)local4_3_m9dcfb2d129f69aef.y(),
            (float)local4_3_m9dcfb2d129f69aef.z()
         }
      );
   }
}
