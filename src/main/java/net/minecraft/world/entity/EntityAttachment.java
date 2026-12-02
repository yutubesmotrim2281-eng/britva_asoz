package net.minecraft.world.entity;

import java.util.List;
import net.minecraft.world.phys.Vec3;

public enum EntityAttachment {
   PASSENGER(EntityAttachment.Fallback.AT_HEIGHT),
   VEHICLE(EntityAttachment.Fallback.AT_FEET),
   NAME_TAG(EntityAttachment.Fallback.AT_HEIGHT),
   WARDEN_CHEST(EntityAttachment.Fallback.AT_CENTER);

   private final EntityAttachment.Fallback fallback;

   EntityAttachment(EntityAttachment.Fallback arg2_mafea14e35c74b47d) {
      this.fallback = arg2_mafea14e35c74b47d;
   }

   public List<Vec3> createFallbackPoints(float arg0_meafe450186235b80, float arg1_meafe450186235b80) {
      return this.fallback.create(arg0_meafe450186235b80, arg1_meafe450186235b80);
   }

   public interface Fallback {
      List<Vec3> ZERO = List.of(Vec3.ZERO);
      EntityAttachment.Fallback AT_FEET = (arg0_mb928c05901738d4f, arg1_mb928c05901738d4f) -> ZERO;
      EntityAttachment.Fallback AT_HEIGHT = (arg0_md4e491f8965900f1, arg1_md4e491f8965900f1) -> List.of(new Vec3(0.0, arg1_md4e491f8965900f1, 0.0));
      EntityAttachment.Fallback AT_CENTER = (arg0_m0bad4ffcab5a64b8, arg1_m0bad4ffcab5a64b8) -> List.of(new Vec3(0.0, arg1_m0bad4ffcab5a64b8 / 2.0, 0.0));

      List<Vec3> create(float var1, float var2);
   }
}
