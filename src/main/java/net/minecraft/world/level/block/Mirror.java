package net.minecraft.world.level.block;

import com.mojang.math.OctahedralGroup;
import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum Mirror implements StringRepresentable {
   NONE("none", OctahedralGroup.IDENTITY),
   LEFT_RIGHT("left_right", OctahedralGroup.INVERT_Z),
   FRONT_BACK("front_back", OctahedralGroup.INVERT_X);

   public static final Codec<Mirror> CODEC = StringRepresentable.fromEnum(Mirror::values);
   private final String id;
   private final Component symbol;
   private final OctahedralGroup rotation;

   Mirror(String arg2_mceb845ef172d7f14, OctahedralGroup arg3_mceb845ef172d7f14) {
      this.id = arg2_mceb845ef172d7f14;
      this.symbol = Component.translatable("mirror." + arg2_mceb845ef172d7f14);
      this.rotation = arg3_mceb845ef172d7f14;
   }

   public int mirror(int arg0_ma68abe01e01553c0, int arg1_ma68abe01e01553c0) {
      int local3_1_ma68abe01e01553c0 = arg1_ma68abe01e01553c0 / 2;
      int local4_4_ma68abe01e01553c0 = arg0_ma68abe01e01553c0 > local3_1_ma68abe01e01553c0
         ? arg0_ma68abe01e01553c0 - arg1_ma68abe01e01553c0
         : arg0_ma68abe01e01553c0;
      switch (this) {
         case LEFT_RIGHT:
            return (local3_1_ma68abe01e01553c0 - local4_4_ma68abe01e01553c0 + arg1_ma68abe01e01553c0) % arg1_ma68abe01e01553c0;
         case FRONT_BACK:
            return (arg1_ma68abe01e01553c0 - local4_4_ma68abe01e01553c0) % arg1_ma68abe01e01553c0;
         default:
            return arg0_ma68abe01e01553c0;
      }
   }

   public Rotation getRotation(Direction arg0_mb5e3d6e08727fbd2) {
      Direction.Axis local2_1_mb5e3d6e08727fbd2 = arg0_mb5e3d6e08727fbd2.getAxis();
      return this == LEFT_RIGHT && local2_1_mb5e3d6e08727fbd2 == Direction.Axis.Z || this == FRONT_BACK && local2_1_mb5e3d6e08727fbd2 == Direction.Axis.X
         ? Rotation.CLOCKWISE_180
         : Rotation.NONE;
   }

   public Direction mirror(Direction arg0_m37d591b14df3d1b2) {
      if (this == FRONT_BACK && arg0_m37d591b14df3d1b2.getAxis() == Direction.Axis.X) {
         return arg0_m37d591b14df3d1b2.getOpposite();
      } else {
         return this == LEFT_RIGHT && arg0_m37d591b14df3d1b2.getAxis() == Direction.Axis.Z ? arg0_m37d591b14df3d1b2.getOpposite() : arg0_m37d591b14df3d1b2;
      }
   }

   public OctahedralGroup rotation() {
      return this.rotation;
   }

   public Component symbol() {
      return this.symbol;
   }

   @Override
   public String getSerializedName() {
      return this.id;
   }
}
