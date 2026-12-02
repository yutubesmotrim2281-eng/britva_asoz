package sg;

import java.util.Locale;

public record PlanningVector3(double x, double y, double z) {
   public static final sg.PlanningVector3 ZERO = new sg.PlanningVector3(0.0, 0.0, 0.0);

   @Override
   public String toString() {
      return String.format(Locale.ROOT, "(%.1f %.1f %.1f)", this.x, this.y, this.z);
   }

   public sg.PlanningVector3 add(sg.PlanningVector3 other) {
      return new sg.PlanningVector3(this.x + other.x, this.y + other.y, this.z + other.z);
   }

   public double flatLen() {
      return Math.sqrt(this.x * this.x + this.z * this.z);
   }

   public sg.PlanningVector3 scale(double factor) {
      return new sg.PlanningVector3(this.x * factor, this.y * factor, this.z * factor);
   }

   public double flatDist(sg.PlanningVector3 other) {
      double deltaX = this.x - other.x;
      double deltaZ = this.z - other.z;
      return Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
   }

   public sg.PlanningVector3 sub(sg.PlanningVector3 other) {
      return new sg.PlanningVector3(this.x - other.x, this.y - other.y, this.z - other.z);
   }

   public sg.PlanningVector3 add(double deltaX, double deltaY, double deltaZ) {
      return new sg.PlanningVector3(this.x + deltaX, this.y + deltaY, this.z + deltaZ);
   }

   public double dist(sg.PlanningVector3 other) {
      double deltaX = this.x - other.x;
      double deltaY = this.y - other.y;
      double deltaZ = this.z - other.z;
      return Math.sqrt(
         deltaX * deltaX
            + deltaY * deltaY
            + deltaZ * deltaZ
      );
   }

   public sg.PlanningVector3 flatDirTo(sg.PlanningVector3 target) {
      double deltaX = target.x - this.x;
      double deltaZ = target.z - this.z;
      double distance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      return distance < 1.0E-6
         ? ZERO
         : new sg.PlanningVector3(deltaX / distance, 0.0, deltaZ / distance);
   }
}
