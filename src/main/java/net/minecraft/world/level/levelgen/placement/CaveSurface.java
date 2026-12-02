package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

public enum CaveSurface implements StringRepresentable {
   CEILING(Direction.UP, 1, "ceiling"),
   FLOOR(Direction.DOWN, -1, "floor");

   public static final Codec<CaveSurface> CODEC = StringRepresentable.fromEnum(CaveSurface::values);
   private final Direction direction;
   private final int y;
   private final String id;

   CaveSurface(Direction arg2_m0c716dd4918ddcd9, int arg3_m0c716dd4918ddcd9, String arg4_m0c716dd4918ddcd9) {
      this.direction = arg2_m0c716dd4918ddcd9;
      this.y = arg3_m0c716dd4918ddcd9;
      this.id = arg4_m0c716dd4918ddcd9;
   }

   public Direction getDirection() {
      return this.direction;
   }

   public int getY() {
      return this.y;
   }

   @Override
   public String getSerializedName() {
      return this.id;
   }
}
