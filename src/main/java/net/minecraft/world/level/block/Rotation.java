package net.minecraft.world.level.block;

import com.mojang.math.OctahedralGroup;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

public enum Rotation implements StringRepresentable {
   NONE("none", OctahedralGroup.IDENTITY),
   CLOCKWISE_90("clockwise_90", OctahedralGroup.ROT_90_Y_NEG),
   CLOCKWISE_180("180", OctahedralGroup.ROT_180_FACE_XZ),
   COUNTERCLOCKWISE_90("counterclockwise_90", OctahedralGroup.ROT_90_Y_POS);

   public static final Codec<Rotation> CODEC = StringRepresentable.fromEnum(Rotation::values);
   private final String id;
   private final OctahedralGroup rotation;

   Rotation(String arg2_m9eb580b4c4a6c7d5, OctahedralGroup arg3_m9eb580b4c4a6c7d5) {
      this.id = arg2_m9eb580b4c4a6c7d5;
      this.rotation = arg3_m9eb580b4c4a6c7d5;
   }

   public Rotation getRotated(Rotation arg0_m5a81fe6e5eb4d7b0) {
      return switch (arg0_m5a81fe6e5eb4d7b0) {
         case CLOCKWISE_90 -> {
            switch (this) {
               case NONE:
                  yield CLOCKWISE_90;
               case CLOCKWISE_90:
                  yield CLOCKWISE_180;
               case CLOCKWISE_180:
                  yield COUNTERCLOCKWISE_90;
               case COUNTERCLOCKWISE_90:
                  yield NONE;
               default:
                  throw new MatchException(null, null);
            }
         }
         case CLOCKWISE_180 -> {
            switch (this) {
               case NONE:
                  yield CLOCKWISE_180;
               case CLOCKWISE_90:
                  yield COUNTERCLOCKWISE_90;
               case CLOCKWISE_180:
                  yield NONE;
               case COUNTERCLOCKWISE_90:
                  yield CLOCKWISE_90;
               default:
                  throw new MatchException(null, null);
            }
         }
         case COUNTERCLOCKWISE_90 -> {
            switch (this) {
               case NONE:
                  yield COUNTERCLOCKWISE_90;
               case CLOCKWISE_90:
                  yield NONE;
               case CLOCKWISE_180:
                  yield CLOCKWISE_90;
               case COUNTERCLOCKWISE_90:
                  yield CLOCKWISE_180;
               default:
                  throw new MatchException(null, null);
            }
         }
         default -> this;
      };
   }

   public OctahedralGroup rotation() {
      return this.rotation;
   }

   public Direction rotate(Direction arg0_m5782019fceac015f) {
      if (arg0_m5782019fceac015f.getAxis() == Direction.Axis.Y) {
         return arg0_m5782019fceac015f;
      }

      return switch (this) {
         case CLOCKWISE_90 -> arg0_m5782019fceac015f.getClockWise();
         case CLOCKWISE_180 -> arg0_m5782019fceac015f.getOpposite();
         case COUNTERCLOCKWISE_90 -> arg0_m5782019fceac015f.getCounterClockWise();
         default -> arg0_m5782019fceac015f;
      };
   }

   public int rotate(int arg0_m664904b2a3e9ec01, int arg1_m664904b2a3e9ec01) {
      return switch (this) {
         case CLOCKWISE_90 -> (arg0_m664904b2a3e9ec01 + arg1_m664904b2a3e9ec01 / 4) % arg1_m664904b2a3e9ec01;
         case CLOCKWISE_180 -> (arg0_m664904b2a3e9ec01 + arg1_m664904b2a3e9ec01 / 2) % arg1_m664904b2a3e9ec01;
         case COUNTERCLOCKWISE_90 -> (arg0_m664904b2a3e9ec01 + arg1_m664904b2a3e9ec01 * 3 / 4) % arg1_m664904b2a3e9ec01;
         default -> arg0_m664904b2a3e9ec01;
      };
   }

   public static Rotation getRandom(RandomSource arg0_me2e06ed0961c46d9) {
      return Util.getRandom(values(), arg0_me2e06ed0961c46d9);
   }

   public static List<Rotation> getShuffled(RandomSource arg0_mcdf3f60c080eed3c) {
      return Util.shuffledCopy(values(), arg0_mcdf3f60c080eed3c);
   }

   @Override
   public String getSerializedName() {
      return this.id;
   }
}
