package net.minecraft.util.profiling;

public final class ResultField implements Comparable<ResultField> {
   public final double percentage;
   public final double globalPercentage;
   public final long count;
   public final String name;

   public ResultField(String arg0_m5e67f07c9de9bc75, double arg1_m5e67f07c9de9bc75, double arg2_m5e67f07c9de9bc75, long arg3_m5e67f07c9de9bc75) {
      this.name = arg0_m5e67f07c9de9bc75;
      this.percentage = arg1_m5e67f07c9de9bc75;
      this.globalPercentage = arg2_m5e67f07c9de9bc75;
      this.count = arg3_m5e67f07c9de9bc75;
   }

   public int getColor() {
      return (this.name.hashCode() & 11184810) + 4473924;
   }

   public int compareTo(ResultField arg0_m5b37fac5ef64982c) {
      if (arg0_m5b37fac5ef64982c.percentage < this.percentage) {
         return -1;
      } else {
         return arg0_m5b37fac5ef64982c.percentage > this.percentage ? 1 : arg0_m5b37fac5ef64982c.name.compareTo(this.name);
      }
   }
}
