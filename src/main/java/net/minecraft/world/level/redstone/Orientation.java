package net.minecraft.world.level.redstone;

import com.google.common.annotations.VisibleForTesting;
import io.netty.buffer.ByteBuf;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;

public class Orientation {
   public static final StreamCodec<ByteBuf, Orientation> STREAM_CODEC = ByteBufCodecs.idMapper(Orientation::fromIndex, Orientation::getIndex);
   private static final Orientation[] ORIENTATIONS = Util.make(() -> {
      Orientation[] local0_0_ma67726d228b76214 = new Orientation[48];
      generateContext(new Orientation(Direction.UP, Direction.NORTH, Orientation.SideBias.LEFT), local0_0_ma67726d228b76214);
      return local0_0_ma67726d228b76214;
   });
   private final Direction up;
   private final Direction front;
   private final Direction side;
   private final Orientation.SideBias sideBias;
   private final int index;
   private final List<Direction> neighbors;
   private final List<Direction> horizontalNeighbors;
   private final List<Direction> verticalNeighbors;
   private final Map<Direction, Orientation> withFront = new EnumMap<>(Direction.class);
   private final Map<Direction, Orientation> withUp = new EnumMap<>(Direction.class);
   private final Map<Orientation.SideBias, Orientation> withSideBias = new EnumMap<>(Orientation.SideBias.class);

   public Orientation withSideBias(Orientation.SideBias arg0_m2a30b3754557e8b3) {
      return this.withSideBias.get(arg0_m2a30b3754557e8b3);
   }

   public Direction getSide() {
      return this.side;
   }

   public int getIndex() {
      return this.index;
   }

   public Orientation withUp(Direction arg0_md365a62963834f4a) {
      return this.withUp.get(arg0_md365a62963834f4a);
   }

   public List<Direction> getVerticalDirections() {
      return this.verticalNeighbors;
   }

   public static Orientation random(RandomSource arg0_mc287bb18ab92f565) {
      return Util.getRandom(ORIENTATIONS, arg0_mc287bb18ab92f565);
   }

   public static Orientation of(Direction arg0_m5f525df7651e9038, Direction arg1_m5f525df7651e9038, Orientation.SideBias arg2_m5f525df7651e9038) {
      return ORIENTATIONS[generateIndex(arg0_m5f525df7651e9038, arg1_m5f525df7651e9038, arg2_m5f525df7651e9038)];
   }

   @Override
   public String toString() {
      return "[up=" + this.up + ",front=" + this.front + ",sideBias=" + this.sideBias + "]";
   }

   public List<Direction> getHorizontalDirections() {
      return this.horizontalNeighbors;
   }

   public Direction getUp() {
      return this.up;
   }

   public Orientation withFrontAdjustSideBias(Direction arg0_m27cc5d57af733a14) {
      Orientation local2_1_m27cc5d57af733a14 = this.withFront(arg0_m27cc5d57af733a14);
      return this.front == local2_1_m27cc5d57af733a14.side ? local2_1_m27cc5d57af733a14.withMirror() : local2_1_m27cc5d57af733a14;
   }

   private static Orientation generateContext(Orientation arg0_m671800a79aaf92ca, Orientation[] arg1_m671800a79aaf92ca) {
      if (arg1_m671800a79aaf92ca[arg0_m671800a79aaf92ca.getIndex()] != null) {
         return arg1_m671800a79aaf92ca[arg0_m671800a79aaf92ca.getIndex()];
      }

      arg1_m671800a79aaf92ca[arg0_m671800a79aaf92ca.getIndex()] = arg0_m671800a79aaf92ca;

      for (Orientation.SideBias local5_3_m671800a79aaf92ca : Orientation.SideBias.values()) {
         arg0_m671800a79aaf92ca.withSideBias
            .put(
               local5_3_m671800a79aaf92ca,
               generateContext(new Orientation(arg0_m671800a79aaf92ca.up, arg0_m671800a79aaf92ca.front, local5_3_m671800a79aaf92ca), arg1_m671800a79aaf92ca)
            );
      }

      for (Direction local5_7_m671800a79aaf92ca : Direction.values()) {
         Direction local6_8_m671800a79aaf92ca = arg0_m671800a79aaf92ca.up;
         if (local5_7_m671800a79aaf92ca == arg0_m671800a79aaf92ca.up) {
            local6_8_m671800a79aaf92ca = arg0_m671800a79aaf92ca.front.getOpposite();
         }

         if (local5_7_m671800a79aaf92ca == arg0_m671800a79aaf92ca.up.getOpposite()) {
            local6_8_m671800a79aaf92ca = arg0_m671800a79aaf92ca.front;
         }

         arg0_m671800a79aaf92ca.withFront
            .put(
               local5_7_m671800a79aaf92ca,
               generateContext(new Orientation(local6_8_m671800a79aaf92ca, local5_7_m671800a79aaf92ca, arg0_m671800a79aaf92ca.sideBias), arg1_m671800a79aaf92ca)
            );
      }

      for (Direction local5_14_m671800a79aaf92ca : Direction.values()) {
         Direction local6_15_m671800a79aaf92ca = arg0_m671800a79aaf92ca.front;
         if (local5_14_m671800a79aaf92ca == arg0_m671800a79aaf92ca.front) {
            local6_15_m671800a79aaf92ca = arg0_m671800a79aaf92ca.up.getOpposite();
         }

         if (local5_14_m671800a79aaf92ca == arg0_m671800a79aaf92ca.front.getOpposite()) {
            local6_15_m671800a79aaf92ca = arg0_m671800a79aaf92ca.up;
         }

         arg0_m671800a79aaf92ca.withUp
            .put(
               local5_14_m671800a79aaf92ca,
               generateContext(
                  new Orientation(local5_14_m671800a79aaf92ca, local6_15_m671800a79aaf92ca, arg0_m671800a79aaf92ca.sideBias), arg1_m671800a79aaf92ca
               )
            );
      }

      return arg0_m671800a79aaf92ca;
   }

   public Orientation.SideBias getSideBias() {
      return this.sideBias;
   }

   public Orientation withFront(Direction arg0_m28a445268118fa98) {
      return this.withFront.get(arg0_m28a445268118fa98);
   }

   @VisibleForTesting
   protected static int generateIndex(Direction arg0_m290e8992e063928c, Direction arg1_m290e8992e063928c, Orientation.SideBias arg2_m290e8992e063928c) {
      if (arg0_m290e8992e063928c.getAxis() == arg1_m290e8992e063928c.getAxis()) {
         throw new IllegalStateException("Up-vector and front-vector can not be on the same axis");
      }

      int local3_4_m290e8992e063928c;
      if (arg0_m290e8992e063928c.getAxis() == Direction.Axis.Y) {
         local3_4_m290e8992e063928c = arg1_m290e8992e063928c.getAxis() == Direction.Axis.X ? 1 : 0;
      } else {
         local3_4_m290e8992e063928c = arg1_m290e8992e063928c.getAxis() == Direction.Axis.Y ? 1 : 0;
      }

      int local4_9_m290e8992e063928c = local3_4_m290e8992e063928c << 1 | arg1_m290e8992e063928c.getAxisDirection().ordinal();
      return ((arg0_m290e8992e063928c.ordinal() << 2) + local4_9_m290e8992e063928c << 1) + arg2_m290e8992e063928c.ordinal();
   }

   public Orientation withMirror() {
      return this.withSideBias(this.sideBias.getOpposite());
   }

   public static Orientation fromIndex(int arg0_mc64469da4f177b9c) {
      return ORIENTATIONS[arg0_mc64469da4f177b9c];
   }

   public List<Direction> getDirections() {
      return this.neighbors;
   }

   private Orientation(Direction arg0_m871cbcbc91b829a8, Direction arg1_m871cbcbc91b829a8, Orientation.SideBias arg2_m871cbcbc91b829a8) {
      this.up = arg0_m871cbcbc91b829a8;
      this.front = arg1_m871cbcbc91b829a8;
      this.sideBias = arg2_m871cbcbc91b829a8;
      this.index = generateIndex(arg0_m871cbcbc91b829a8, arg1_m871cbcbc91b829a8, arg2_m871cbcbc91b829a8);
      Vec3i local4_1_m871cbcbc91b829a8 = arg1_m871cbcbc91b829a8.getUnitVec3i().cross(arg0_m871cbcbc91b829a8.getUnitVec3i());
      Direction local5_2_m871cbcbc91b829a8 = Direction.getNearest(local4_1_m871cbcbc91b829a8, null);
      Objects.requireNonNull(local5_2_m871cbcbc91b829a8);
      if (this.sideBias == Orientation.SideBias.RIGHT) {
         this.side = local5_2_m871cbcbc91b829a8;
      } else {
         this.side = local5_2_m871cbcbc91b829a8.getOpposite();
      }

      this.neighbors = List.of(this.front.getOpposite(), this.front, this.side, this.side.getOpposite(), this.up.getOpposite(), this.up);
      this.horizontalNeighbors = this.neighbors.stream().filter(arg0_mb9f5ad9683718812 -> arg0_mb9f5ad9683718812.getAxis() != this.up.getAxis()).toList();
      this.verticalNeighbors = this.neighbors.stream().filter(arg0_m4261b0f652ce4e5b -> arg0_m4261b0f652ce4e5b.getAxis() == this.up.getAxis()).toList();
   }

   public Orientation withFrontPreserveUp(Direction arg0_m7bfc2610b904b223) {
      return arg0_m7bfc2610b904b223.getAxis() == this.up.getAxis() ? this : this.withFront.get(arg0_m7bfc2610b904b223);
   }

   public Direction getFront() {
      return this.front;
   }

   public enum SideBias {
      LEFT("left"),
      RIGHT("right");

      private final String name;

      SideBias(String var3) {
         this.name = var3;
      }

      public Orientation.SideBias getOpposite() {
         return this == LEFT ? RIGHT : LEFT;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
