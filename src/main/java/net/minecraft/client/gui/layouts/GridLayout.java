package net.minecraft.client.gui.layouts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Divisor;

@OnlyIn(Dist.CLIENT)
public class GridLayout extends AbstractLayout {
   private final List<LayoutElement> children = new ArrayList<>();
   private final List<GridLayout.CellInhabitant> cellInhabitants = new ArrayList<>();
   private final LayoutSettings defaultCellSettings = LayoutSettings.defaults();
   private int rowSpacing = 0;
   private int columnSpacing = 0;

   public GridLayout rowSpacing(int arg0_mc79773b0d0e6c961) {
      this.rowSpacing = arg0_mc79773b0d0e6c961;
      return this;
   }

   public GridLayout(int arg0_m9234c8f388496e4e, int arg1_m9234c8f388496e4e) {
      super(arg0_m9234c8f388496e4e, arg1_m9234c8f388496e4e, 0, 0);
   }

   @Override
   public void visitChildren(Consumer<LayoutElement> arg0_ma0857a5f073667ac) {
      this.children.forEach(arg0_ma0857a5f073667ac);
   }

   @Override
   public void arrangeElements() {
      super.arrangeElements();
      int local1_1_m5635ab5b41df22c3 = 0;
      int local2_2_m5635ab5b41df22c3 = 0;

      for (GridLayout.CellInhabitant local4_4_m5635ab5b41df22c3 : this.cellInhabitants) {
         local1_1_m5635ab5b41df22c3 = Math.max(local4_4_m5635ab5b41df22c3.getLastOccupiedRow(), local1_1_m5635ab5b41df22c3);
         local2_2_m5635ab5b41df22c3 = Math.max(local4_4_m5635ab5b41df22c3.getLastOccupiedColumn(), local2_2_m5635ab5b41df22c3);
      }

      int[] local3_7_m5635ab5b41df22c3 = new int[local2_2_m5635ab5b41df22c3 + 1];
      int[] local4_8_m5635ab5b41df22c3 = new int[local1_1_m5635ab5b41df22c3 + 1];

      for (GridLayout.CellInhabitant local6_10_m5635ab5b41df22c3 : this.cellInhabitants) {
         int local7_11_m5635ab5b41df22c3 = local6_10_m5635ab5b41df22c3.getHeight() - (local6_10_m5635ab5b41df22c3.occupiedRows - 1) * this.rowSpacing;
         com.mojang.math.Divisor local8_12_m5635ab5b41df22c3 = new com.mojang.math.Divisor(local7_11_m5635ab5b41df22c3, local6_10_m5635ab5b41df22c3.occupiedRows);

         for (int local9_13_m5635ab5b41df22c3 = local6_10_m5635ab5b41df22c3.row;
            local9_13_m5635ab5b41df22c3 <= local6_10_m5635ab5b41df22c3.getLastOccupiedRow();
            local9_13_m5635ab5b41df22c3++
         ) {
            local4_8_m5635ab5b41df22c3[local9_13_m5635ab5b41df22c3] = Math.max(
               local4_8_m5635ab5b41df22c3[local9_13_m5635ab5b41df22c3], local8_12_m5635ab5b41df22c3.nextInt()
            );
         }

         int local9_15_m5635ab5b41df22c3 = local6_10_m5635ab5b41df22c3.getWidth() - (local6_10_m5635ab5b41df22c3.occupiedColumns - 1) * this.columnSpacing;
         com.mojang.math.Divisor local10_16_m5635ab5b41df22c3 = new com.mojang.math.Divisor(local9_15_m5635ab5b41df22c3, local6_10_m5635ab5b41df22c3.occupiedColumns);

         for (int local11_17_m5635ab5b41df22c3 = local6_10_m5635ab5b41df22c3.column;
            local11_17_m5635ab5b41df22c3 <= local6_10_m5635ab5b41df22c3.getLastOccupiedColumn();
            local11_17_m5635ab5b41df22c3++
         ) {
            local3_7_m5635ab5b41df22c3[local11_17_m5635ab5b41df22c3] = Math.max(
               local3_7_m5635ab5b41df22c3[local11_17_m5635ab5b41df22c3], local10_16_m5635ab5b41df22c3.nextInt()
            );
         }
      }

      int[] local5_20_m5635ab5b41df22c3 = new int[local2_2_m5635ab5b41df22c3 + 1];
      int[] local6_21_m5635ab5b41df22c3 = new int[local1_1_m5635ab5b41df22c3 + 1];
      local5_20_m5635ab5b41df22c3[0] = 0;

      for (int local7_22_m5635ab5b41df22c3 = 1; local7_22_m5635ab5b41df22c3 <= local2_2_m5635ab5b41df22c3; local7_22_m5635ab5b41df22c3++) {
         local5_20_m5635ab5b41df22c3[local7_22_m5635ab5b41df22c3] = local5_20_m5635ab5b41df22c3[local7_22_m5635ab5b41df22c3 - 1]
            + local3_7_m5635ab5b41df22c3[local7_22_m5635ab5b41df22c3 - 1]
            + this.columnSpacing;
      }

      local6_21_m5635ab5b41df22c3[0] = 0;

      for (int local7_24_m5635ab5b41df22c3 = 1; local7_24_m5635ab5b41df22c3 <= local1_1_m5635ab5b41df22c3; local7_24_m5635ab5b41df22c3++) {
         local6_21_m5635ab5b41df22c3[local7_24_m5635ab5b41df22c3] = local6_21_m5635ab5b41df22c3[local7_24_m5635ab5b41df22c3 - 1]
            + local4_8_m5635ab5b41df22c3[local7_24_m5635ab5b41df22c3 - 1]
            + this.rowSpacing;
      }

      for (GridLayout.CellInhabitant local8_27_m5635ab5b41df22c3 : this.cellInhabitants) {
         int local9_28_m5635ab5b41df22c3 = 0;

         for (int local10_29_m5635ab5b41df22c3 = local8_27_m5635ab5b41df22c3.column;
            local10_29_m5635ab5b41df22c3 <= local8_27_m5635ab5b41df22c3.getLastOccupiedColumn();
            local10_29_m5635ab5b41df22c3++
         ) {
            local9_28_m5635ab5b41df22c3 += local3_7_m5635ab5b41df22c3[local10_29_m5635ab5b41df22c3];
         }

         local9_28_m5635ab5b41df22c3 += this.columnSpacing * (local8_27_m5635ab5b41df22c3.occupiedColumns - 1);
         local8_27_m5635ab5b41df22c3.setX(this.getX() + local5_20_m5635ab5b41df22c3[local8_27_m5635ab5b41df22c3.column], local9_28_m5635ab5b41df22c3);
         int local10_31_m5635ab5b41df22c3 = 0;

         for (int local11_32_m5635ab5b41df22c3 = local8_27_m5635ab5b41df22c3.row;
            local11_32_m5635ab5b41df22c3 <= local8_27_m5635ab5b41df22c3.getLastOccupiedRow();
            local11_32_m5635ab5b41df22c3++
         ) {
            local10_31_m5635ab5b41df22c3 += local4_8_m5635ab5b41df22c3[local11_32_m5635ab5b41df22c3];
         }

         local10_31_m5635ab5b41df22c3 += this.rowSpacing * (local8_27_m5635ab5b41df22c3.occupiedRows - 1);
         local8_27_m5635ab5b41df22c3.setY(this.getY() + local6_21_m5635ab5b41df22c3[local8_27_m5635ab5b41df22c3.row], local10_31_m5635ab5b41df22c3);
      }

      this.width = local5_20_m5635ab5b41df22c3[local2_2_m5635ab5b41df22c3] + local3_7_m5635ab5b41df22c3[local2_2_m5635ab5b41df22c3];
      this.height = local6_21_m5635ab5b41df22c3[local1_1_m5635ab5b41df22c3] + local4_8_m5635ab5b41df22c3[local1_1_m5635ab5b41df22c3];
   }

   public <T extends LayoutElement> T addChild(
      T arg0_m1448701a72ab2624, int arg1_m1448701a72ab2624, int arg2_m1448701a72ab2624, int arg3_m1448701a72ab2624, int arg4_m1448701a72ab2624
   ) {
      return this.addChild(
         arg0_m1448701a72ab2624, arg1_m1448701a72ab2624, arg2_m1448701a72ab2624, arg3_m1448701a72ab2624, arg4_m1448701a72ab2624, this.newCellSettings()
      );
   }

   public <T extends LayoutElement> T addChild(
      T arg0_m4f3a80d340de4dac, int arg1_m4f3a80d340de4dac, int arg2_m4f3a80d340de4dac, LayoutSettings arg3_m4f3a80d340de4dac
   ) {
      return this.addChild(arg0_m4f3a80d340de4dac, arg1_m4f3a80d340de4dac, arg2_m4f3a80d340de4dac, 1, 1, arg3_m4f3a80d340de4dac);
   }

   public GridLayout.RowHelper createRowHelper(int arg0_m42f8d9db0d3b5912) {
      return new GridLayout.RowHelper(arg0_m42f8d9db0d3b5912);
   }

   public GridLayout() {
      this(0, 0);
   }

   public <T extends LayoutElement> T addChild(
      T arg0_mfb936df6c597c5b3, int arg1_mfb936df6c597c5b3, int arg2_mfb936df6c597c5b3, Consumer<LayoutSettings> arg3_mfb936df6c597c5b3
   ) {
      return this.addChild(
         arg0_mfb936df6c597c5b3, arg1_mfb936df6c597c5b3, arg2_mfb936df6c597c5b3, 1, 1, Util.make(this.newCellSettings(), arg3_mfb936df6c597c5b3)
      );
   }

   public GridLayout spacing(int arg0_mc0a21b3ca148494e) {
      return this.columnSpacing(arg0_mc0a21b3ca148494e).rowSpacing(arg0_mc0a21b3ca148494e);
   }

   public <T extends LayoutElement> T addChild(
      T arg0_mc22ea7f817672368,
      int arg1_mc22ea7f817672368,
      int arg2_mc22ea7f817672368,
      int arg3_mc22ea7f817672368,
      int arg4_mc22ea7f817672368,
      LayoutSettings arg5_mc22ea7f817672368
   ) {
      if (arg3_mc22ea7f817672368 < 1) {
         throw new IllegalArgumentException("Occupied rows must be at least 1");
      }

      if (arg4_mc22ea7f817672368 < 1) {
         throw new IllegalArgumentException("Occupied columns must be at least 1");
      }

      this.cellInhabitants
         .add(
            new GridLayout.CellInhabitant(
               arg0_mc22ea7f817672368, arg1_mc22ea7f817672368, arg2_mc22ea7f817672368, arg3_mc22ea7f817672368, arg4_mc22ea7f817672368, arg5_mc22ea7f817672368
            )
         );
      this.children.add(arg0_mc22ea7f817672368);
      return arg0_mc22ea7f817672368;
   }

   public GridLayout columnSpacing(int arg0_mad08424994931e71) {
      this.columnSpacing = arg0_mad08424994931e71;
      return this;
   }

   public <T extends LayoutElement> T addChild(T arg0_me7334169e79f90ff, int arg1_me7334169e79f90ff, int arg2_me7334169e79f90ff) {
      return this.addChild(arg0_me7334169e79f90ff, arg1_me7334169e79f90ff, arg2_me7334169e79f90ff, this.newCellSettings());
   }

   public LayoutSettings newCellSettings() {
      return this.defaultCellSettings.copy();
   }

   public <T extends LayoutElement> T addChild(
      T arg0_m76b53dc0bcb4ce18,
      int arg1_m76b53dc0bcb4ce18,
      int arg2_m76b53dc0bcb4ce18,
      int arg3_m76b53dc0bcb4ce18,
      int arg4_m76b53dc0bcb4ce18,
      Consumer<LayoutSettings> arg5_m76b53dc0bcb4ce18
   ) {
      return this.addChild(
         arg0_m76b53dc0bcb4ce18,
         arg1_m76b53dc0bcb4ce18,
         arg2_m76b53dc0bcb4ce18,
         arg3_m76b53dc0bcb4ce18,
         arg4_m76b53dc0bcb4ce18,
         Util.make(this.newCellSettings(), arg5_m76b53dc0bcb4ce18)
      );
   }

   public LayoutSettings defaultCellSetting() {
      return this.defaultCellSettings;
   }

   @OnlyIn(Dist.CLIENT)
   static class CellInhabitant extends AbstractLayout.AbstractChildWrapper {
      final int row;
      final int column;
      final int occupiedRows;
      final int occupiedColumns;

      public int getLastOccupiedRow() {
         return this.row + this.occupiedRows - 1;
      }

      public int getLastOccupiedColumn() {
         return this.column + this.occupiedColumns - 1;
      }

      CellInhabitant(
         LayoutElement arg0_m966c0bf086810714,
         int arg1_m966c0bf086810714,
         int arg2_m966c0bf086810714,
         int arg3_m966c0bf086810714,
         int arg4_m966c0bf086810714,
         LayoutSettings arg5_m966c0bf086810714
      ) {
         super(arg0_m966c0bf086810714, arg5_m966c0bf086810714.getExposed());
         this.row = arg1_m966c0bf086810714;
         this.column = arg2_m966c0bf086810714;
         this.occupiedRows = arg3_m966c0bf086810714;
         this.occupiedColumns = arg4_m966c0bf086810714;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public final class RowHelper {
      private final int columns;
      private int index;

      public LayoutSettings defaultCellSetting() {
         return GridLayout.this.defaultCellSetting();
      }

      public <T extends LayoutElement> T addChild(T arg0_m100f130a4f47ed81, int arg1_m100f130a4f47ed81) {
         return this.addChild(arg0_m100f130a4f47ed81, arg1_m100f130a4f47ed81, this.defaultCellSetting());
      }

      public <T extends LayoutElement> T addChild(T arg0_m3b2dedf2491ff087) {
         return this.addChild(arg0_m3b2dedf2491ff087, 1);
      }

      public <T extends LayoutElement> T addChild(T arg0_mcd863f5afc95e96a, LayoutSettings arg1_mcd863f5afc95e96a) {
         return this.addChild(arg0_mcd863f5afc95e96a, 1, arg1_mcd863f5afc95e96a);
      }

      public GridLayout getGrid() {
         return GridLayout.this;
      }

      public LayoutSettings newCellSettings() {
         return GridLayout.this.newCellSettings();
      }

      public <T extends LayoutElement> T addChild(T arg0_mc53c26ed765504c9, int arg1_mc53c26ed765504c9, LayoutSettings arg2_mc53c26ed765504c9) {
         int local4_1_mc53c26ed765504c9 = this.index / this.columns;
         int local5_2_mc53c26ed765504c9 = this.index % this.columns;
         if (local5_2_mc53c26ed765504c9 + arg1_mc53c26ed765504c9 > this.columns) {
            local4_1_mc53c26ed765504c9++;
            local5_2_mc53c26ed765504c9 = 0;
            this.index = Mth.roundToward(this.index, this.columns);
         }

         this.index += arg1_mc53c26ed765504c9;
         return GridLayout.this.addChild(
            arg0_mc53c26ed765504c9, local4_1_mc53c26ed765504c9, local5_2_mc53c26ed765504c9, 1, arg1_mc53c26ed765504c9, arg2_mc53c26ed765504c9
         );
      }

      RowHelper(int arg1_me9561118216cf880) {
         this.columns = arg1_me9561118216cf880;
      }
   }
}
