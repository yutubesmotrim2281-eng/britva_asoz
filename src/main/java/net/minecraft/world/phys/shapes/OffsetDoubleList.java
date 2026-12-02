package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class OffsetDoubleList extends AbstractDoubleList {
   private final DoubleList delegate;
   private final double offset;

   public OffsetDoubleList(DoubleList arg0_m9595c9454f1c8189, double arg1_m9595c9454f1c8189) {
      this.delegate = arg0_m9595c9454f1c8189;
      this.offset = arg1_m9595c9454f1c8189;
   }

   @Override
   public double getDouble(int arg0_m205e4b5b1c95b9b3) {
      return this.delegate.getDouble(arg0_m205e4b5b1c95b9b3) + this.offset;
   }

   @Override
   public int size() {
      return this.delegate.size();
   }
}
