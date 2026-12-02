package net.minecraft.client.gui.navigation;

import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import sg.MatrixUtil;

@OnlyIn(Dist.CLIENT)
public record ScreenRectangle(ScreenPosition position, int width, int height) {
   private static final ScreenRectangle EMPTY = new ScreenRectangle(0, 0, 0, 0);

   public int top() {
      return this.position.y();
   }

   public boolean overlapsInAxis(ScreenRectangle arg0_m2b4f18b1572b828a, ScreenAxis arg1_m2b4f18b1572b828a) {
      int local3_1_m2b4f18b1572b828a = this.getBoundInDirection(arg1_m2b4f18b1572b828a.getNegative());
      int local4_2_m2b4f18b1572b828a = arg0_m2b4f18b1572b828a.getBoundInDirection(arg1_m2b4f18b1572b828a.getNegative());
      int local5_3_m2b4f18b1572b828a = this.getBoundInDirection(arg1_m2b4f18b1572b828a.getPositive());
      int local6_4_m2b4f18b1572b828a = arg0_m2b4f18b1572b828a.getBoundInDirection(arg1_m2b4f18b1572b828a.getPositive());
      return Math.max(local3_1_m2b4f18b1572b828a, local4_2_m2b4f18b1572b828a) <= Math.min(local5_3_m2b4f18b1572b828a, local6_4_m2b4f18b1572b828a);
   }

   public static ScreenRectangle empty() {
      return EMPTY;
   }

   public boolean overlaps(ScreenRectangle arg0_mcd9d48302f859b4a) {
      return this.overlapsInAxis(arg0_mcd9d48302f859b4a, ScreenAxis.HORIZONTAL) && this.overlapsInAxis(arg0_mcd9d48302f859b4a, ScreenAxis.VERTICAL);
   }

   public int getLength(ScreenAxis arg0_m2528d79586d18a8c) {
      return switch (arg0_m2528d79586d18a8c) {
         case HORIZONTAL -> this.width;
         case VERTICAL -> this.height;
      };
   }

   public ScreenRectangle transformAxisAligned(Matrix4f arg0_ma7ea11f7bd0e5433) {
      if (sg.MatrixUtil.isIdentity(arg0_ma7ea11f7bd0e5433)) {
         return this;
      }

      Vector3f local2_2_ma7ea11f7bd0e5433 = arg0_ma7ea11f7bd0e5433.transformPosition(this.left(), this.top(), 0.0F, new Vector3f());
      Vector3f local3_3_ma7ea11f7bd0e5433 = arg0_ma7ea11f7bd0e5433.transformPosition(this.right(), this.bottom(), 0.0F, new Vector3f());
      return new ScreenRectangle(
         Mth.floor(local2_2_ma7ea11f7bd0e5433.x),
         Mth.floor(local2_2_ma7ea11f7bd0e5433.y),
         Mth.floor(local3_3_ma7ea11f7bd0e5433.x - local2_2_ma7ea11f7bd0e5433.x),
         Mth.floor(local3_3_ma7ea11f7bd0e5433.y - local2_2_ma7ea11f7bd0e5433.y)
      );
   }

   public int right() {
      return this.position.x() + this.width;
   }

   public boolean containsPoint(int arg0_m663848d3d8896ced, int arg1_m663848d3d8896ced) {
      return arg0_m663848d3d8896ced >= this.left()
         && arg0_m663848d3d8896ced < this.right()
         && arg1_m663848d3d8896ced >= this.top()
         && arg1_m663848d3d8896ced < this.bottom();
   }

   public ScreenRectangle getBorder(ScreenDirection arg0_mfd6e6fc4c368f281) {
      int local2_1_mfd6e6fc4c368f281 = this.getBoundInDirection(arg0_mfd6e6fc4c368f281);
      ScreenAxis local3_2_mfd6e6fc4c368f281 = arg0_mfd6e6fc4c368f281.getAxis().orthogonal();
      int local4_3_mfd6e6fc4c368f281 = this.getBoundInDirection(local3_2_mfd6e6fc4c368f281.getNegative());
      int local5_4_mfd6e6fc4c368f281 = this.getLength(local3_2_mfd6e6fc4c368f281);
      return of(arg0_mfd6e6fc4c368f281.getAxis(), local2_1_mfd6e6fc4c368f281, local4_3_mfd6e6fc4c368f281, 1, local5_4_mfd6e6fc4c368f281)
         .step(arg0_mfd6e6fc4c368f281);
   }

   @Nullable
   public ScreenRectangle intersection(ScreenRectangle arg0_m66d3a377e44b6def) {
      int local2_1_m66d3a377e44b6def = Math.max(this.left(), arg0_m66d3a377e44b6def.left());
      int local3_2_m66d3a377e44b6def = Math.max(this.top(), arg0_m66d3a377e44b6def.top());
      int local4_3_m66d3a377e44b6def = Math.min(this.right(), arg0_m66d3a377e44b6def.right());
      int local5_4_m66d3a377e44b6def = Math.min(this.bottom(), arg0_m66d3a377e44b6def.bottom());
      return local2_1_m66d3a377e44b6def < local4_3_m66d3a377e44b6def && local3_2_m66d3a377e44b6def < local5_4_m66d3a377e44b6def
         ? new ScreenRectangle(
            local2_1_m66d3a377e44b6def,
            local3_2_m66d3a377e44b6def,
            local4_3_m66d3a377e44b6def - local2_1_m66d3a377e44b6def,
            local5_4_m66d3a377e44b6def - local3_2_m66d3a377e44b6def
         )
         : null;
   }

   public static ScreenRectangle of(
      ScreenAxis arg0_m6c282468ac1636e4, int arg1_m6c282468ac1636e4, int arg2_m6c282468ac1636e4, int arg3_m6c282468ac1636e4, int arg4_m6c282468ac1636e4
   ) {
      return switch (arg0_m6c282468ac1636e4) {
         case HORIZONTAL -> new ScreenRectangle(arg1_m6c282468ac1636e4, arg2_m6c282468ac1636e4, arg3_m6c282468ac1636e4, arg4_m6c282468ac1636e4);
         case VERTICAL -> new ScreenRectangle(arg2_m6c282468ac1636e4, arg1_m6c282468ac1636e4, arg4_m6c282468ac1636e4, arg3_m6c282468ac1636e4);
      };
   }

   public int left() {
      return this.position.x();
   }

   public ScreenRectangle step(ScreenDirection arg0_m688b7697d285a015) {
      return new ScreenRectangle(this.position.step(arg0_m688b7697d285a015), this.width, this.height);
   }

   public int bottom() {
      return this.position.y() + this.height;
   }

   public int getCenterInAxis(ScreenAxis arg0_m02983a0694414f88) {
      return (this.getBoundInDirection(arg0_m02983a0694414f88.getPositive()) + this.getBoundInDirection(arg0_m02983a0694414f88.getNegative())) / 2;
   }

   public ScreenRectangle(int arg0_m5d9152a5a15c5342, int arg1_m5d9152a5a15c5342, int arg2_m5d9152a5a15c5342, int arg3_m5d9152a5a15c5342) {
      this(new ScreenPosition(arg0_m5d9152a5a15c5342, arg1_m5d9152a5a15c5342), arg2_m5d9152a5a15c5342, arg3_m5d9152a5a15c5342);
   }

   public int getBoundInDirection(ScreenDirection arg0_ma04378deaf89e9a2) {
      ScreenAxis local2_1_ma04378deaf89e9a2 = arg0_ma04378deaf89e9a2.getAxis();
      return arg0_ma04378deaf89e9a2.isPositive()
         ? this.position.getCoordinate(local2_1_ma04378deaf89e9a2) + this.getLength(local2_1_ma04378deaf89e9a2) - 1
         : this.position.getCoordinate(local2_1_ma04378deaf89e9a2);
   }
}
