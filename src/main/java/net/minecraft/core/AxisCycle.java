package net.minecraft.core;

public enum AxisCycle {
   NONE {
      @Override
      public int cycle(int arg0_m9e0fbfc3435dd4b1, int arg1_m9e0fbfc3435dd4b1, int arg2_m9e0fbfc3435dd4b1, Direction.Axis arg3_m9e0fbfc3435dd4b1) {
         return arg3_m9e0fbfc3435dd4b1.choose(arg0_m9e0fbfc3435dd4b1, arg1_m9e0fbfc3435dd4b1, arg2_m9e0fbfc3435dd4b1);
      }

      @Override
      public double cycle(double arg0_m6b5cd57dbf50b32f, double arg1_m6b5cd57dbf50b32f, double arg2_m6b5cd57dbf50b32f, Direction.Axis arg3_m6b5cd57dbf50b32f) {
         return arg3_m6b5cd57dbf50b32f.choose(arg0_m6b5cd57dbf50b32f, arg1_m6b5cd57dbf50b32f, arg2_m6b5cd57dbf50b32f);
      }

      @Override
      public Direction.Axis cycle(Direction.Axis arg0_m52a5ec4876e55578) {
         return arg0_m52a5ec4876e55578;
      }

      @Override
      public AxisCycle inverse() {
         return this;
      }
   },
   FORWARD {
      @Override
      public int cycle(int arg0_medb6bae5f71bc871, int arg1_medb6bae5f71bc871, int arg2_medb6bae5f71bc871, Direction.Axis arg3_medb6bae5f71bc871) {
         return arg3_medb6bae5f71bc871.choose(arg2_medb6bae5f71bc871, arg0_medb6bae5f71bc871, arg1_medb6bae5f71bc871);
      }

      @Override
      public double cycle(double arg0_ma35d693728b8b856, double arg1_ma35d693728b8b856, double arg2_ma35d693728b8b856, Direction.Axis arg3_ma35d693728b8b856) {
         return arg3_ma35d693728b8b856.choose(arg2_ma35d693728b8b856, arg0_ma35d693728b8b856, arg1_ma35d693728b8b856);
      }

      @Override
      public Direction.Axis cycle(Direction.Axis arg0_m30734ca32107e2a8) {
         return AXIS_VALUES[Math.floorMod(arg0_m30734ca32107e2a8.ordinal() + 1, 3)];
      }

      @Override
      public AxisCycle inverse() {
         return BACKWARD;
      }
   },
   BACKWARD {
      @Override
      public int cycle(int arg0_maa6cbf20bc8640e0, int arg1_maa6cbf20bc8640e0, int arg2_maa6cbf20bc8640e0, Direction.Axis arg3_maa6cbf20bc8640e0) {
         return arg3_maa6cbf20bc8640e0.choose(arg1_maa6cbf20bc8640e0, arg2_maa6cbf20bc8640e0, arg0_maa6cbf20bc8640e0);
      }

      @Override
      public double cycle(double arg0_m228610617bd901fa, double arg1_m228610617bd901fa, double arg2_m228610617bd901fa, Direction.Axis arg3_m228610617bd901fa) {
         return arg3_m228610617bd901fa.choose(arg1_m228610617bd901fa, arg2_m228610617bd901fa, arg0_m228610617bd901fa);
      }

      @Override
      public Direction.Axis cycle(Direction.Axis arg0_m51a660419f52497a) {
         return AXIS_VALUES[Math.floorMod(arg0_m51a660419f52497a.ordinal() - 1, 3)];
      }

      @Override
      public AxisCycle inverse() {
         return FORWARD;
      }
   };

   public static final Direction.Axis[] AXIS_VALUES = Direction.Axis.values();
   public static final AxisCycle[] VALUES = values();

   public abstract int cycle(int var1, int var2, int var3, Direction.Axis var4);

   public abstract double cycle(double var1, double var3, double var5, Direction.Axis var7);

   public abstract Direction.Axis cycle(Direction.Axis var1);

   public abstract AxisCycle inverse();

   public static AxisCycle between(Direction.Axis var0, Direction.Axis var1) {
      return VALUES[Math.floorMod(var1.ordinal() - var0.ordinal(), 3)];
   }
}
