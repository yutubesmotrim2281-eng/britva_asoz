package net.minecraft.core;

import com.google.common.collect.Iterators;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public enum Direction implements StringRepresentable {
   DOWN(0, 1, -1, "down", Direction.AxisDirection.NEGATIVE, Direction.Axis.Y, new Vec3i(0, -1, 0)),
   UP(1, 0, -1, "up", Direction.AxisDirection.POSITIVE, Direction.Axis.Y, new Vec3i(0, 1, 0)),
   NORTH(2, 3, 2, "north", Direction.AxisDirection.NEGATIVE, Direction.Axis.Z, new Vec3i(0, 0, -1)),
   SOUTH(3, 2, 0, "south", Direction.AxisDirection.POSITIVE, Direction.Axis.Z, new Vec3i(0, 0, 1)),
   WEST(4, 5, 1, "west", Direction.AxisDirection.NEGATIVE, Direction.Axis.X, new Vec3i(-1, 0, 0)),
   EAST(5, 4, 3, "east", Direction.AxisDirection.POSITIVE, Direction.Axis.X, new Vec3i(1, 0, 0));

   public static final StringRepresentable.EnumCodec<Direction> CODEC = StringRepresentable.fromEnum(Direction::values);
   public static final Codec<Direction> VERTICAL_CODEC = CODEC.validate(Direction::verifyVertical);
   public static final IntFunction<Direction> BY_ID = ByIdMap.continuous(Direction::get3DDataValue, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   public static final StreamCodec<ByteBuf, Direction> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Direction::get3DDataValue);
   private final int data3d;
   private final int oppositeIndex;
   private final int data2d;
   private final String name;
   private final Direction.Axis axis;
   private final Direction.AxisDirection axisDirection;
   private final Vec3i normal;
   private final Vec3 normalVec3;
   private static final Direction[] VALUES = values();
   private static final Direction[] BY_3D_DATA = Arrays.stream(VALUES)
      .sorted(Comparator.comparingInt(arg0_mbdb88339e2c8e2e1 -> arg0_mbdb88339e2c8e2e1.data3d))
      .toArray(Direction[]::new);
   private static final Direction[] BY_2D_DATA = Arrays.stream(VALUES)
      .filter(arg0_m0d018f1b4b744e2d -> arg0_m0d018f1b4b744e2d.getAxis().isHorizontal())
      .sorted(Comparator.comparingInt(arg0_mc3cd15b30eeb493e -> arg0_mc3cd15b30eeb493e.data2d))
      .toArray(Direction[]::new);

   Direction(
      int arg2_me112b0eae8984428,
      int arg3_me112b0eae8984428,
      int arg4_me112b0eae8984428,
      String arg5_me112b0eae8984428,
      Direction.AxisDirection arg6_me112b0eae8984428,
      Direction.Axis arg7_me112b0eae8984428,
      Vec3i arg8_me112b0eae8984428
   ) {
      this.data3d = arg2_me112b0eae8984428;
      this.data2d = arg4_me112b0eae8984428;
      this.oppositeIndex = arg3_me112b0eae8984428;
      this.name = arg5_me112b0eae8984428;
      this.axis = arg7_me112b0eae8984428;
      this.axisDirection = arg6_me112b0eae8984428;
      this.normal = arg8_me112b0eae8984428;
      this.normalVec3 = Vec3.atLowerCornerOf(arg8_me112b0eae8984428);
   }

   public static Direction[] orderedByNearest(Entity arg0_m402d60fe438db2e4) {
      float local1_1_m402d60fe438db2e4 = arg0_m402d60fe438db2e4.getViewXRot(1.0F) * (float) (Math.PI / 180.0);
      float local2_2_m402d60fe438db2e4 = -arg0_m402d60fe438db2e4.getViewYRot(1.0F) * (float) (Math.PI / 180.0);
      float local3_3_m402d60fe438db2e4 = Mth.sin(local1_1_m402d60fe438db2e4);
      float local4_4_m402d60fe438db2e4 = Mth.cos(local1_1_m402d60fe438db2e4);
      float local5_5_m402d60fe438db2e4 = Mth.sin(local2_2_m402d60fe438db2e4);
      float local6_6_m402d60fe438db2e4 = Mth.cos(local2_2_m402d60fe438db2e4);
      boolean local7_9_m402d60fe438db2e4 = local5_5_m402d60fe438db2e4 > 0.0F;
      boolean local8_12_m402d60fe438db2e4 = local3_3_m402d60fe438db2e4 < 0.0F;
      boolean local9_15_m402d60fe438db2e4 = local6_6_m402d60fe438db2e4 > 0.0F;
      float local10_18_m402d60fe438db2e4 = local7_9_m402d60fe438db2e4 ? local5_5_m402d60fe438db2e4 : -local5_5_m402d60fe438db2e4;
      float local11_21_m402d60fe438db2e4 = local8_12_m402d60fe438db2e4 ? -local3_3_m402d60fe438db2e4 : local3_3_m402d60fe438db2e4;
      float local12_24_m402d60fe438db2e4 = local9_15_m402d60fe438db2e4 ? local6_6_m402d60fe438db2e4 : -local6_6_m402d60fe438db2e4;
      float local13_25_m402d60fe438db2e4 = local10_18_m402d60fe438db2e4 * local4_4_m402d60fe438db2e4;
      float local14_26_m402d60fe438db2e4 = local12_24_m402d60fe438db2e4 * local4_4_m402d60fe438db2e4;
      Direction local15_29_m402d60fe438db2e4 = local7_9_m402d60fe438db2e4 ? EAST : WEST;
      Direction local16_32_m402d60fe438db2e4 = local8_12_m402d60fe438db2e4 ? UP : DOWN;
      Direction local17_35_m402d60fe438db2e4 = local9_15_m402d60fe438db2e4 ? SOUTH : NORTH;
      if (local10_18_m402d60fe438db2e4 > local12_24_m402d60fe438db2e4) {
         if (local11_21_m402d60fe438db2e4 > local13_25_m402d60fe438db2e4) {
            return makeDirectionArray(local16_32_m402d60fe438db2e4, local15_29_m402d60fe438db2e4, local17_35_m402d60fe438db2e4);
         } else {
            return local14_26_m402d60fe438db2e4 > local11_21_m402d60fe438db2e4
               ? makeDirectionArray(local15_29_m402d60fe438db2e4, local17_35_m402d60fe438db2e4, local16_32_m402d60fe438db2e4)
               : makeDirectionArray(local15_29_m402d60fe438db2e4, local16_32_m402d60fe438db2e4, local17_35_m402d60fe438db2e4);
         }
      } else if (local11_21_m402d60fe438db2e4 > local14_26_m402d60fe438db2e4) {
         return makeDirectionArray(local16_32_m402d60fe438db2e4, local17_35_m402d60fe438db2e4, local15_29_m402d60fe438db2e4);
      } else {
         return local13_25_m402d60fe438db2e4 > local11_21_m402d60fe438db2e4
            ? makeDirectionArray(local17_35_m402d60fe438db2e4, local15_29_m402d60fe438db2e4, local16_32_m402d60fe438db2e4)
            : makeDirectionArray(local17_35_m402d60fe438db2e4, local16_32_m402d60fe438db2e4, local15_29_m402d60fe438db2e4);
      }
   }

   private static Direction[] makeDirectionArray(Direction arg0_m1f3f644a22fbbc6d, Direction arg1_m1f3f644a22fbbc6d, Direction arg2_m1f3f644a22fbbc6d) {
      return new Direction[]{
         arg0_m1f3f644a22fbbc6d,
         arg1_m1f3f644a22fbbc6d,
         arg2_m1f3f644a22fbbc6d,
         arg2_m1f3f644a22fbbc6d.getOpposite(),
         arg1_m1f3f644a22fbbc6d.getOpposite(),
         arg0_m1f3f644a22fbbc6d.getOpposite()
      };
   }

   public static Direction rotate(Matrix4f arg0_m4e75ef9f34187455, Direction arg1_m4e75ef9f34187455) {
      Vec3i local2_1_m4e75ef9f34187455 = arg1_m4e75ef9f34187455.getUnitVec3i();
      Vector4f local3_2_m4e75ef9f34187455 = arg0_m4e75ef9f34187455.transform(
         new Vector4f(local2_1_m4e75ef9f34187455.getX(), local2_1_m4e75ef9f34187455.getY(), local2_1_m4e75ef9f34187455.getZ(), 0.0F)
      );
      return getApproximateNearest(local3_2_m4e75ef9f34187455.x(), local3_2_m4e75ef9f34187455.y(), local3_2_m4e75ef9f34187455.z());
   }

   public static Collection<Direction> allShuffled(RandomSource arg0_m6e7d3024391ccc7d) {
      return Util.shuffledCopy(values(), arg0_m6e7d3024391ccc7d);
   }

   public static Stream<Direction> stream() {
      return Stream.of(VALUES);
   }

   public static float getYRot(Direction arg0_m90c0815901fded72) {
      return switch (arg0_m90c0815901fded72) {
         case NORTH -> 180.0F;
         case SOUTH -> 0.0F;
         case WEST -> 90.0F;
         case EAST -> -90.0F;
         default -> throw new IllegalStateException("No y-Rot for vertical axis: " + arg0_m90c0815901fded72);
      };
   }

   public Quaternionf getRotation() {
      return switch (this) {
         case DOWN -> new Quaternionf().rotationX((float) Math.PI);
         case UP -> new Quaternionf();
         case NORTH -> new Quaternionf().rotationXYZ((float) (Math.PI / 2), 0.0F, (float) Math.PI);
         case SOUTH -> new Quaternionf().rotationX((float) (Math.PI / 2));
         case WEST -> new Quaternionf().rotationXYZ((float) (Math.PI / 2), 0.0F, (float) (Math.PI / 2));
         case EAST -> new Quaternionf().rotationXYZ((float) (Math.PI / 2), 0.0F, (float) (-Math.PI / 2));
      };
   }

   public int get3DDataValue() {
      return this.data3d;
   }

   public int get2DDataValue() {
      return this.data2d;
   }

   public Direction.AxisDirection getAxisDirection() {
      return this.axisDirection;
   }

   public static Direction getFacingAxis(Entity arg0_m41b207372aae9888, Direction.Axis arg1_m41b207372aae9888) {
      return switch (arg1_m41b207372aae9888) {
         case X -> EAST.isFacingAngle(arg0_m41b207372aae9888.getViewYRot(1.0F)) ? EAST : WEST;
         case Y -> arg0_m41b207372aae9888.getViewXRot(1.0F) < 0.0F ? UP : DOWN;
         case Z -> SOUTH.isFacingAngle(arg0_m41b207372aae9888.getViewYRot(1.0F)) ? SOUTH : NORTH;
      };
   }

   public Direction getOpposite() {
      return from3DDataValue(this.oppositeIndex);
   }

   public Direction getClockWise(Direction.Axis arg0_m50f00bba7779c895) {
      return switch (arg0_m50f00bba7779c895) {
         case X -> this != WEST && this != EAST ? this.getClockWiseX() : this;
         case Y -> this != UP && this != DOWN ? this.getClockWise() : this;
         case Z -> this != NORTH && this != SOUTH ? this.getClockWiseZ() : this;
      };
   }

   public Direction getCounterClockWise(Direction.Axis arg0_mf6c1de38f4b63c97) {
      return switch (arg0_mf6c1de38f4b63c97) {
         case X -> this != WEST && this != EAST ? this.getCounterClockWiseX() : this;
         case Y -> this != UP && this != DOWN ? this.getCounterClockWise() : this;
         case Z -> this != NORTH && this != SOUTH ? this.getCounterClockWiseZ() : this;
      };
   }

   public Direction getClockWise() {
      return switch (this) {
         case NORTH -> EAST;
         case SOUTH -> WEST;
         case WEST -> NORTH;
         case EAST -> SOUTH;
         default -> throw new IllegalStateException("Unable to get Y-rotated facing of " + this);
      };
   }

   private Direction getClockWiseX() {
      return switch (this) {
         case DOWN -> SOUTH;
         case UP -> NORTH;
         case NORTH -> DOWN;
         case SOUTH -> UP;
         default -> throw new IllegalStateException("Unable to get X-rotated facing of " + this);
      };
   }

   private Direction getCounterClockWiseX() {
      return switch (this) {
         case DOWN -> NORTH;
         case UP -> SOUTH;
         case NORTH -> UP;
         case SOUTH -> DOWN;
         default -> throw new IllegalStateException("Unable to get X-rotated facing of " + this);
      };
   }

   private Direction getClockWiseZ() {
      return switch (this) {
         case DOWN -> WEST;
         case UP -> EAST;
         default -> throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
         case WEST -> UP;
         case EAST -> DOWN;
      };
   }

   private Direction getCounterClockWiseZ() {
      return switch (this) {
         case DOWN -> EAST;
         case UP -> WEST;
         default -> throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
         case WEST -> DOWN;
         case EAST -> UP;
      };
   }

   public Direction getCounterClockWise() {
      return switch (this) {
         case NORTH -> WEST;
         case SOUTH -> EAST;
         case WEST -> SOUTH;
         case EAST -> NORTH;
         default -> throw new IllegalStateException("Unable to get CCW facing of " + this);
      };
   }

   public int getStepX() {
      return this.normal.getX();
   }

   public int getStepY() {
      return this.normal.getY();
   }

   public int getStepZ() {
      return this.normal.getZ();
   }

   public Vector3f step() {
      return new Vector3f(this.getStepX(), this.getStepY(), this.getStepZ());
   }

   public String getName() {
      return this.name;
   }

   public Direction.Axis getAxis() {
      return this.axis;
   }

   @Nullable
   public static Direction byName(@Nullable String arg0_m4fcc01fb2070375a) {
      return CODEC.byName(arg0_m4fcc01fb2070375a);
   }

   public static Direction from3DDataValue(int arg0_m93d17c5eaca0e5b8) {
      return BY_3D_DATA[Mth.abs(arg0_m93d17c5eaca0e5b8 % BY_3D_DATA.length)];
   }

   public static Direction from2DDataValue(int arg0_m4de9024d265b993f) {
      return BY_2D_DATA[Mth.abs(arg0_m4de9024d265b993f % BY_2D_DATA.length)];
   }

   public static Direction fromYRot(double arg0_m04a6ce77544c2bd4) {
      return from2DDataValue(Mth.floor(arg0_m04a6ce77544c2bd4 / 90.0 + 0.5) & 3);
   }

   public static Direction fromAxisAndDirection(Direction.Axis arg0_mce1dce02a86357ed, Direction.AxisDirection arg1_mce1dce02a86357ed) {
      return switch (arg0_mce1dce02a86357ed) {
         case X -> arg1_mce1dce02a86357ed == Direction.AxisDirection.POSITIVE ? EAST : WEST;
         case Y -> arg1_mce1dce02a86357ed == Direction.AxisDirection.POSITIVE ? UP : DOWN;
         case Z -> arg1_mce1dce02a86357ed == Direction.AxisDirection.POSITIVE ? SOUTH : NORTH;
      };
   }

   public float toYRot() {
      return (this.data2d & 3) * 90;
   }

   public static Direction getRandom(RandomSource arg0_mb561ec7ab290ce5b) {
      return Util.getRandom(VALUES, arg0_mb561ec7ab290ce5b);
   }

   public static Direction getApproximateNearest(double arg0_m41829038b68ca193, double arg1_m41829038b68ca193, double arg2_m41829038b68ca193) {
      return getApproximateNearest((float)arg0_m41829038b68ca193, (float)arg1_m41829038b68ca193, (float)arg2_m41829038b68ca193);
   }

   public static Direction getApproximateNearest(float arg0_m2bfde159884e6ee7, float arg1_m2bfde159884e6ee7, float arg2_m2bfde159884e6ee7) {
      Direction local3_1_m2bfde159884e6ee7 = NORTH;
      float local4_2_m2bfde159884e6ee7 = Float.MIN_VALUE;

      for (Direction local8_4_m2bfde159884e6ee7 : VALUES) {
         float local9_5_m2bfde159884e6ee7 = arg0_m2bfde159884e6ee7 * local8_4_m2bfde159884e6ee7.normal.getX()
            + arg1_m2bfde159884e6ee7 * local8_4_m2bfde159884e6ee7.normal.getY()
            + arg2_m2bfde159884e6ee7 * local8_4_m2bfde159884e6ee7.normal.getZ();
         if (local9_5_m2bfde159884e6ee7 > local4_2_m2bfde159884e6ee7) {
            local4_2_m2bfde159884e6ee7 = local9_5_m2bfde159884e6ee7;
            local3_1_m2bfde159884e6ee7 = local8_4_m2bfde159884e6ee7;
         }
      }

      return local3_1_m2bfde159884e6ee7;
   }

   public static Direction getApproximateNearest(Vec3 arg0_m249cc87b828a285d) {
      return getApproximateNearest(arg0_m249cc87b828a285d.x, arg0_m249cc87b828a285d.y, arg0_m249cc87b828a285d.z);
   }

   @Nullable
   @Contract("_,_,_,!null->!null;_,_,_,_->_")
   public static Direction getNearest(
      int arg0_m422666d6afd55114, int arg1_m422666d6afd55114, int arg2_m422666d6afd55114, @Nullable Direction arg3_m422666d6afd55114
   ) {
      int local4_1_m422666d6afd55114 = Math.abs(arg0_m422666d6afd55114);
      int local5_2_m422666d6afd55114 = Math.abs(arg1_m422666d6afd55114);
      int local6_3_m422666d6afd55114 = Math.abs(arg2_m422666d6afd55114);
      if (local4_1_m422666d6afd55114 > local6_3_m422666d6afd55114 && local4_1_m422666d6afd55114 > local5_2_m422666d6afd55114) {
         return arg0_m422666d6afd55114 < 0 ? WEST : EAST;
      } else if (local6_3_m422666d6afd55114 > local4_1_m422666d6afd55114 && local6_3_m422666d6afd55114 > local5_2_m422666d6afd55114) {
         return arg2_m422666d6afd55114 < 0 ? NORTH : SOUTH;
      } else if (local5_2_m422666d6afd55114 > local4_1_m422666d6afd55114 && local5_2_m422666d6afd55114 > local6_3_m422666d6afd55114) {
         return arg1_m422666d6afd55114 < 0 ? DOWN : UP;
      } else {
         return arg3_m422666d6afd55114;
      }
   }

   @Nullable
   @Contract("_,!null->!null;_,_->_")
   public static Direction getNearest(Vec3i arg0_m087e26f69368b0d0, @Nullable Direction arg1_m087e26f69368b0d0) {
      return getNearest(arg0_m087e26f69368b0d0.getX(), arg0_m087e26f69368b0d0.getY(), arg0_m087e26f69368b0d0.getZ(), arg1_m087e26f69368b0d0);
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   private static DataResult<Direction> verifyVertical(Direction arg0_m5d76fdb840141b87) {
      return arg0_m5d76fdb840141b87.getAxis().isVertical()
         ? DataResult.success(arg0_m5d76fdb840141b87)
         : DataResult.error(() -> "Expected a vertical direction");
   }

   public static Direction get(Direction.AxisDirection arg0_m69f61ccf163f534a, Direction.Axis arg1_m69f61ccf163f534a) {
      for (Direction local5_2_m69f61ccf163f534a : VALUES) {
         if (local5_2_m69f61ccf163f534a.getAxisDirection() == arg0_m69f61ccf163f534a && local5_2_m69f61ccf163f534a.getAxis() == arg1_m69f61ccf163f534a) {
            return local5_2_m69f61ccf163f534a;
         }
      }

      throw new IllegalArgumentException("No such direction: " + arg0_m69f61ccf163f534a + " " + arg1_m69f61ccf163f534a);
   }

   public Vec3i getUnitVec3i() {
      return this.normal;
   }

   public Vec3 getUnitVec3() {
      return this.normalVec3;
   }

   public boolean isFacingAngle(float arg0_m0ef6a1c464e9bdc0) {
      float local2_1_m0ef6a1c464e9bdc0 = arg0_m0ef6a1c464e9bdc0 * (float) (Math.PI / 180.0);
      float local3_2_m0ef6a1c464e9bdc0 = -Mth.sin(local2_1_m0ef6a1c464e9bdc0);
      float local4_3_m0ef6a1c464e9bdc0 = Mth.cos(local2_1_m0ef6a1c464e9bdc0);
      return this.normal.getX() * local3_2_m0ef6a1c464e9bdc0 + this.normal.getZ() * local4_3_m0ef6a1c464e9bdc0 > 0.0F;
   }

   public enum Axis implements StringRepresentable, Predicate<Direction> {
      X("x") {
         @Override
         public int choose(int arg0_m09631137133bfeb0, int arg1_m09631137133bfeb0, int arg2_m09631137133bfeb0) {
            return arg0_m09631137133bfeb0;
         }

         @Override
         public double choose(double arg0_m819eb16d701f4218, double arg1_m819eb16d701f4218, double arg2_m819eb16d701f4218) {
            return arg0_m819eb16d701f4218;
         }

         @Override
         public Direction getPositive() {
            return Direction.EAST;
         }

         @Override
         public Direction getNegative() {
            return Direction.WEST;
         }
      },
      Y("y") {
         @Override
         public int choose(int arg0_ma2c769d33c7731c9, int arg1_ma2c769d33c7731c9, int arg2_ma2c769d33c7731c9) {
            return arg1_ma2c769d33c7731c9;
         }

         @Override
         public double choose(double arg0_ma46b731409807945, double arg1_ma46b731409807945, double arg2_ma46b731409807945) {
            return arg1_ma46b731409807945;
         }

         @Override
         public Direction getPositive() {
            return Direction.UP;
         }

         @Override
         public Direction getNegative() {
            return Direction.DOWN;
         }
      },
      Z("z") {
         @Override
         public int choose(int arg0_mce7ab0210d444cfb, int arg1_mce7ab0210d444cfb, int arg2_mce7ab0210d444cfb) {
            return arg2_mce7ab0210d444cfb;
         }

         @Override
         public double choose(double arg0_mc9cb24fc237aee81, double arg1_mc9cb24fc237aee81, double arg2_mc9cb24fc237aee81) {
            return arg2_mc9cb24fc237aee81;
         }

         @Override
         public Direction getPositive() {
            return Direction.SOUTH;
         }

         @Override
         public Direction getNegative() {
            return Direction.NORTH;
         }
      };

      public static final Direction.Axis[] VALUES = values();
      public static final StringRepresentable.EnumCodec<Direction.Axis> CODEC = StringRepresentable.fromEnum(Direction.Axis::values);
      private final String name;

      Axis(String var3) {
         this.name = var3;
      }

      @Nullable
      public static Direction.Axis byName(String var0) {
         return CODEC.byName(var0);
      }

      public String getName() {
         return this.name;
      }

      public boolean isVertical() {
         return this == Y;
      }

      public boolean isHorizontal() {
         return this == X || this == Z;
      }

      public abstract Direction getPositive();

      public abstract Direction getNegative();

      public Direction[] getDirections() {
         return new Direction[]{this.getPositive(), this.getNegative()};
      }

      @Override
      public String toString() {
         return this.name;
      }

      public static Direction.Axis getRandom(RandomSource var0) {
         return Util.getRandom(VALUES, var0);
      }

      public boolean test(@Nullable Direction var1) {
         return var1 != null && var1.getAxis() == this;
      }

      public Direction.Plane getPlane() {
         return switch (this) {
            case X, Z -> Direction.Plane.HORIZONTAL;
            case Y -> Direction.Plane.VERTICAL;
         };
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public abstract int choose(int var1, int var2, int var3);

      public abstract double choose(double var1, double var3, double var5);
   }

   public enum AxisDirection {
      POSITIVE(1, "Towards positive"),
      NEGATIVE(-1, "Towards negative");

      private final int step;
      private final String name;

      AxisDirection(int arg2_m8ec1537992c31e31, String arg3_m8ec1537992c31e31) {
         this.step = arg2_m8ec1537992c31e31;
         this.name = arg3_m8ec1537992c31e31;
      }

      public int getStep() {
         return this.step;
      }

      public String getName() {
         return this.name;
      }

      @Override
      public String toString() {
         return this.name;
      }

      public Direction.AxisDirection opposite() {
         return this == POSITIVE ? NEGATIVE : POSITIVE;
      }
   }

   public enum Plane implements Iterable<Direction>, Predicate<Direction> {
      HORIZONTAL(new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}, new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}),
      VERTICAL(new Direction[]{Direction.UP, Direction.DOWN}, new Direction.Axis[]{Direction.Axis.Y});

      private final Direction[] faces;
      private final Direction.Axis[] axis;

      Plane(Direction[] var3, Direction.Axis[] var4) {
         this.faces = var3;
         this.axis = var4;
      }

      public Direction getRandomDirection(RandomSource var1) {
         return Util.getRandom(this.faces, var1);
      }

      public Direction.Axis getRandomAxis(RandomSource var1) {
         return Util.getRandom(this.axis, var1);
      }

      public boolean test(@Nullable Direction var1) {
         return var1 != null && var1.getAxis().getPlane() == this;
      }

      @Override
      public Iterator<Direction> iterator() {
         return Iterators.forArray(this.faces);
      }

      public Stream<Direction> stream() {
         return Arrays.stream(this.faces);
      }

      public List<Direction> shuffledCopy(RandomSource var1) {
         return Util.shuffledCopy(this.faces, var1);
      }

      public int length() {
         return this.faces.length;
      }
   }
}
