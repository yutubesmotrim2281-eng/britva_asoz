package net.minecraft.world.level.levelgen;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;

public abstract class Column {
   public static Column fromHighest(int arg0_m88fb5bbd7a1c7e99) {
      return new Column.Ray(arg0_m88fb5bbd7a1c7e99 + 1, false);
   }

   public static Column above(int arg0_m93ae5c7d68584eae) {
      return new Column.Ray(arg0_m93ae5c7d68584eae, true);
   }

   public abstract OptionalInt getHeight();

   public Column withCeiling(OptionalInt arg0_m17bd37bfe9fa36ce) {
      return create(this.getFloor(), arg0_m17bd37bfe9fa36ce);
   }

   public abstract OptionalInt getCeiling();

   public abstract OptionalInt getFloor();

   public static Optional<Column> scan(
      LevelSimulatedReader arg0_m2a6f084a6c9cc9dd,
      BlockPos arg1_m2a6f084a6c9cc9dd,
      int arg2_m2a6f084a6c9cc9dd,
      Predicate<BlockState> arg3_m2a6f084a6c9cc9dd,
      Predicate<BlockState> arg4_m2a6f084a6c9cc9dd
   ) {
      BlockPos.MutableBlockPos local5_1_m2a6f084a6c9cc9dd = arg1_m2a6f084a6c9cc9dd.mutable();
      if (!arg0_m2a6f084a6c9cc9dd.isStateAtPosition(arg1_m2a6f084a6c9cc9dd, arg3_m2a6f084a6c9cc9dd)) {
         return Optional.empty();
      }

      int local6_3_m2a6f084a6c9cc9dd = arg1_m2a6f084a6c9cc9dd.getY();
      OptionalInt local7_4_m2a6f084a6c9cc9dd = scanDirection(
         arg0_m2a6f084a6c9cc9dd,
         arg2_m2a6f084a6c9cc9dd,
         arg3_m2a6f084a6c9cc9dd,
         arg4_m2a6f084a6c9cc9dd,
         local5_1_m2a6f084a6c9cc9dd,
         local6_3_m2a6f084a6c9cc9dd,
         Direction.UP
      );
      OptionalInt local8_5_m2a6f084a6c9cc9dd = scanDirection(
         arg0_m2a6f084a6c9cc9dd,
         arg2_m2a6f084a6c9cc9dd,
         arg3_m2a6f084a6c9cc9dd,
         arg4_m2a6f084a6c9cc9dd,
         local5_1_m2a6f084a6c9cc9dd,
         local6_3_m2a6f084a6c9cc9dd,
         Direction.DOWN
      );
      return Optional.of(create(local8_5_m2a6f084a6c9cc9dd, local7_4_m2a6f084a6c9cc9dd));
   }

   public static Column create(OptionalInt arg0_mdea27a7e1ec92035, OptionalInt arg1_mdea27a7e1ec92035) {
      if (arg0_mdea27a7e1ec92035.isPresent() && arg1_mdea27a7e1ec92035.isPresent()) {
         return inside(arg0_mdea27a7e1ec92035.getAsInt(), arg1_mdea27a7e1ec92035.getAsInt());
      } else if (arg0_mdea27a7e1ec92035.isPresent()) {
         return above(arg0_mdea27a7e1ec92035.getAsInt());
      } else {
         return arg1_mdea27a7e1ec92035.isPresent() ? below(arg1_mdea27a7e1ec92035.getAsInt()) : line();
      }
   }

   public Column withFloor(OptionalInt arg0_maac17f49975bc6df) {
      return create(arg0_maac17f49975bc6df, this.getCeiling());
   }

   public static Column.Range around(int arg0_m4a7d82a7aab2fd24, int arg1_m4a7d82a7aab2fd24) {
      return new Column.Range(arg0_m4a7d82a7aab2fd24 - 1, arg1_m4a7d82a7aab2fd24 + 1);
   }

   private static OptionalInt scanDirection(
      LevelSimulatedReader arg0_mb81d9706e052f850,
      int arg1_mb81d9706e052f850,
      Predicate<BlockState> arg2_mb81d9706e052f850,
      Predicate<BlockState> arg3_mb81d9706e052f850,
      BlockPos.MutableBlockPos arg4_mb81d9706e052f850,
      int arg5_mb81d9706e052f850,
      Direction arg6_mb81d9706e052f850
   ) {
      arg4_mb81d9706e052f850.setY(arg5_mb81d9706e052f850);

      for (int local7_1_mb81d9706e052f850 = 1;
         local7_1_mb81d9706e052f850 < arg1_mb81d9706e052f850 && arg0_mb81d9706e052f850.isStateAtPosition(arg4_mb81d9706e052f850, arg2_mb81d9706e052f850);
         local7_1_mb81d9706e052f850++
      ) {
         arg4_mb81d9706e052f850.move(arg6_mb81d9706e052f850);
      }

      return arg0_mb81d9706e052f850.isStateAtPosition(arg4_mb81d9706e052f850, arg3_mb81d9706e052f850)
         ? OptionalInt.of(arg4_mb81d9706e052f850.getY())
         : OptionalInt.empty();
   }

   public static Column line() {
      return Column.Line.INSTANCE;
   }

   public static Column below(int arg0_m8f13bfe367a76404) {
      return new Column.Ray(arg0_m8f13bfe367a76404, false);
   }

   public static Column fromLowest(int arg0_m57559e2bcf11004e) {
      return new Column.Ray(arg0_m57559e2bcf11004e - 1, true);
   }

   public static Column.Range inside(int arg0_m10e86138f86c7392, int arg1_m10e86138f86c7392) {
      return new Column.Range(arg0_m10e86138f86c7392, arg1_m10e86138f86c7392);
   }

   public static final class Line extends Column {
      static final Column.Line INSTANCE = new Column.Line();

      @Override
      public OptionalInt getCeiling() {
         return OptionalInt.empty();
      }

      private Line() {
      }

      @Override
      public String toString() {
         return "C(-)";
      }

      @Override
      public OptionalInt getHeight() {
         return OptionalInt.empty();
      }

      @Override
      public OptionalInt getFloor() {
         return OptionalInt.empty();
      }
   }

   public static final class Range extends Column {
      private final int floor;
      private final int ceiling;

      @Override
      public OptionalInt getFloor() {
         return OptionalInt.of(this.floor);
      }

      public int floor() {
         return this.floor;
      }

      @Override
      public String toString() {
         return "C(" + this.ceiling + "-" + this.floor + ")";
      }

      public int ceiling() {
         return this.ceiling;
      }

      @Override
      public OptionalInt getCeiling() {
         return OptionalInt.of(this.ceiling);
      }

      @Override
      public OptionalInt getHeight() {
         return OptionalInt.of(this.height());
      }

      protected Range(int arg0_ma65f560c09903097, int arg1_ma65f560c09903097) {
         this.floor = arg0_ma65f560c09903097;
         this.ceiling = arg1_ma65f560c09903097;
         if (this.height() < 0) {
            throw new IllegalArgumentException("Column of negative height: " + this);
         }
      }

      public int height() {
         return this.ceiling - this.floor - 1;
      }
   }

   public static final class Ray extends Column {
      private final int edge;
      private final boolean pointingUp;

      @Override
      public OptionalInt getFloor() {
         return this.pointingUp ? OptionalInt.of(this.edge) : OptionalInt.empty();
      }

      @Override
      public OptionalInt getHeight() {
         return OptionalInt.empty();
      }

      @Override
      public OptionalInt getCeiling() {
         return this.pointingUp ? OptionalInt.empty() : OptionalInt.of(this.edge);
      }

      public Ray(int arg0_m79afe2542ac0bc0a, boolean arg1_m79afe2542ac0bc0a) {
         this.edge = arg0_m79afe2542ac0bc0a;
         this.pointingUp = arg1_m79afe2542ac0bc0a;
      }

      @Override
      public String toString() {
         return this.pointingUp ? "C(" + this.edge + "-)" : "C(-" + this.edge + ")";
      }
   }
}
