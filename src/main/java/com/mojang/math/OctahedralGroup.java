package com.mojang.math;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.booleans.BooleanArrayList;
import it.unimi.dsi.fastutil.booleans.BooleanList;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.util.StringRepresentable;
import org.joml.Matrix3f;

public enum OctahedralGroup implements StringRepresentable {
   IDENTITY("identity", SymmetricGroup3.P123, false, false, false),
   ROT_180_FACE_XY("rot_180_face_xy", SymmetricGroup3.P123, true, true, false),
   ROT_180_FACE_XZ("rot_180_face_xz", SymmetricGroup3.P123, true, false, true),
   ROT_180_FACE_YZ("rot_180_face_yz", SymmetricGroup3.P123, false, true, true),
   ROT_120_NNN("rot_120_nnn", SymmetricGroup3.P231, false, false, false),
   ROT_120_NNP("rot_120_nnp", SymmetricGroup3.P312, true, false, true),
   ROT_120_NPN("rot_120_npn", SymmetricGroup3.P312, false, true, true),
   ROT_120_NPP("rot_120_npp", SymmetricGroup3.P231, true, false, true),
   ROT_120_PNN("rot_120_pnn", SymmetricGroup3.P312, true, true, false),
   ROT_120_PNP("rot_120_pnp", SymmetricGroup3.P231, true, true, false),
   ROT_120_PPN("rot_120_ppn", SymmetricGroup3.P231, false, true, true),
   ROT_120_PPP("rot_120_ppp", SymmetricGroup3.P312, false, false, false),
   ROT_180_EDGE_XY_NEG("rot_180_edge_xy_neg", SymmetricGroup3.P213, true, true, true),
   ROT_180_EDGE_XY_POS("rot_180_edge_xy_pos", SymmetricGroup3.P213, false, false, true),
   ROT_180_EDGE_XZ_NEG("rot_180_edge_xz_neg", SymmetricGroup3.P321, true, true, true),
   ROT_180_EDGE_XZ_POS("rot_180_edge_xz_pos", SymmetricGroup3.P321, false, true, false),
   ROT_180_EDGE_YZ_NEG("rot_180_edge_yz_neg", SymmetricGroup3.P132, true, true, true),
   ROT_180_EDGE_YZ_POS("rot_180_edge_yz_pos", SymmetricGroup3.P132, true, false, false),
   ROT_90_X_NEG("rot_90_x_neg", SymmetricGroup3.P132, false, false, true),
   ROT_90_X_POS("rot_90_x_pos", SymmetricGroup3.P132, false, true, false),
   ROT_90_Y_NEG("rot_90_y_neg", SymmetricGroup3.P321, true, false, false),
   ROT_90_Y_POS("rot_90_y_pos", SymmetricGroup3.P321, false, false, true),
   ROT_90_Z_NEG("rot_90_z_neg", SymmetricGroup3.P213, false, true, false),
   ROT_90_Z_POS("rot_90_z_pos", SymmetricGroup3.P213, true, false, false),
   INVERSION("inversion", SymmetricGroup3.P123, true, true, true),
   INVERT_X("invert_x", SymmetricGroup3.P123, true, false, false),
   INVERT_Y("invert_y", SymmetricGroup3.P123, false, true, false),
   INVERT_Z("invert_z", SymmetricGroup3.P123, false, false, true),
   ROT_60_REF_NNN("rot_60_ref_nnn", SymmetricGroup3.P312, true, true, true),
   ROT_60_REF_NNP("rot_60_ref_nnp", SymmetricGroup3.P231, true, false, false),
   ROT_60_REF_NPN("rot_60_ref_npn", SymmetricGroup3.P231, false, false, true),
   ROT_60_REF_NPP("rot_60_ref_npp", SymmetricGroup3.P312, false, false, true),
   ROT_60_REF_PNN("rot_60_ref_pnn", SymmetricGroup3.P231, false, true, false),
   ROT_60_REF_PNP("rot_60_ref_pnp", SymmetricGroup3.P312, true, false, false),
   ROT_60_REF_PPN("rot_60_ref_ppn", SymmetricGroup3.P312, false, true, false),
   ROT_60_REF_PPP("rot_60_ref_ppp", SymmetricGroup3.P231, true, true, true),
   SWAP_XY("swap_xy", SymmetricGroup3.P213, false, false, false),
   SWAP_YZ("swap_yz", SymmetricGroup3.P132, false, false, false),
   SWAP_XZ("swap_xz", SymmetricGroup3.P321, false, false, false),
   SWAP_NEG_XY("swap_neg_xy", SymmetricGroup3.P213, true, true, false),
   SWAP_NEG_YZ("swap_neg_yz", SymmetricGroup3.P132, false, true, true),
   SWAP_NEG_XZ("swap_neg_xz", SymmetricGroup3.P321, true, false, true),
   ROT_90_REF_X_NEG("rot_90_ref_x_neg", SymmetricGroup3.P132, true, false, true),
   ROT_90_REF_X_POS("rot_90_ref_x_pos", SymmetricGroup3.P132, true, true, false),
   ROT_90_REF_Y_NEG("rot_90_ref_y_neg", SymmetricGroup3.P321, true, true, false),
   ROT_90_REF_Y_POS("rot_90_ref_y_pos", SymmetricGroup3.P321, false, true, true),
   ROT_90_REF_Z_NEG("rot_90_ref_z_neg", SymmetricGroup3.P213, false, true, true),
   ROT_90_REF_Z_POS("rot_90_ref_z_pos", SymmetricGroup3.P213, true, false, true);

   private final Matrix3f transformation;
   private final String name;
   @Nullable
   private Map<Direction, Direction> rotatedDirections;
   private final boolean invertX;
   private final boolean invertY;
   private final boolean invertZ;
   private final SymmetricGroup3 permutation;
   private static final OctahedralGroup[][] cayleyTable = Util.make(
      new OctahedralGroup[values().length][values().length],
      arg0_m0c44690771a826fa -> {
         Map<Pair<SymmetricGroup3, BooleanList>, OctahedralGroup> local1_1_m0c44690771a826fa = Arrays.stream(values())
            .collect(
               Collectors.toMap(
                  arg0_m59b2988897d13a91 -> Pair.of(arg0_m59b2988897d13a91.permutation, arg0_m59b2988897d13a91.packInversions()),
                  arg0_m62fc25ff4cccf159 -> (OctahedralGroup)arg0_m62fc25ff4cccf159
               )
            );

         for (OctahedralGroup local5_3_m0c44690771a826fa : values()) {
            for (OctahedralGroup local9_5_m0c44690771a826fa : values()) {
               BooleanList local10_6_m0c44690771a826fa = local5_3_m0c44690771a826fa.packInversions();
               BooleanList local11_7_m0c44690771a826fa = local9_5_m0c44690771a826fa.packInversions();
               SymmetricGroup3 local12_8_m0c44690771a826fa = local9_5_m0c44690771a826fa.permutation.compose(local5_3_m0c44690771a826fa.permutation);
               BooleanArrayList local13_9_m0c44690771a826fa = new BooleanArrayList(3);

               for (int local14_10_m0c44690771a826fa = 0; local14_10_m0c44690771a826fa < 3; local14_10_m0c44690771a826fa++) {
                  local13_9_m0c44690771a826fa.add(
                     local10_6_m0c44690771a826fa.getBoolean(local14_10_m0c44690771a826fa)
                        ^ local11_7_m0c44690771a826fa.getBoolean(local5_3_m0c44690771a826fa.permutation.permutation(local14_10_m0c44690771a826fa))
                  );
               }

               arg0_m0c44690771a826fa[local5_3_m0c44690771a826fa.ordinal()][local9_5_m0c44690771a826fa.ordinal()] = local1_1_m0c44690771a826fa.get(
                  Pair.of(local12_8_m0c44690771a826fa, local13_9_m0c44690771a826fa)
               );
            }
         }
      }
   );
   private static final OctahedralGroup[] inverseTable = Arrays.stream(values())
      .map(
         arg0_mc03bb20b58f7203b -> Arrays.stream(values())
            .filter(arg1_m3e302d02e4d7b08b -> arg0_mc03bb20b58f7203b.compose(arg1_m3e302d02e4d7b08b) == IDENTITY)
            .findAny()
            .get()
      )
      .toArray(OctahedralGroup[]::new);

   OctahedralGroup(
      String arg2_mecd38fa15a332f59,
      SymmetricGroup3 arg3_mecd38fa15a332f59,
      boolean arg4_mecd38fa15a332f59,
      boolean arg5_mecd38fa15a332f59,
      boolean arg6_mecd38fa15a332f59
   ) {
      this.name = arg2_mecd38fa15a332f59;
      this.invertX = arg4_mecd38fa15a332f59;
      this.invertY = arg5_mecd38fa15a332f59;
      this.invertZ = arg6_mecd38fa15a332f59;
      this.permutation = arg3_mecd38fa15a332f59;
      this.transformation = new Matrix3f()
         .scaling(arg4_mecd38fa15a332f59 ? -1.0F : 1.0F, arg5_mecd38fa15a332f59 ? -1.0F : 1.0F, arg6_mecd38fa15a332f59 ? -1.0F : 1.0F);
      this.transformation.mul(arg3_mecd38fa15a332f59.transformation());
   }

   private BooleanList packInversions() {
      return new BooleanArrayList(new boolean[]{this.invertX, this.invertY, this.invertZ});
   }

   public OctahedralGroup compose(OctahedralGroup arg0_m3db2ae0c610c59c7) {
      return cayleyTable[this.ordinal()][arg0_m3db2ae0c610c59c7.ordinal()];
   }

   public OctahedralGroup inverse() {
      return inverseTable[this.ordinal()];
   }

   public Matrix3f transformation() {
      return new Matrix3f(this.transformation);
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   public Direction rotate(Direction arg0_mcee1447c5ab94689) {
      if (this.rotatedDirections == null) {
         this.rotatedDirections = Maps.newEnumMap(Direction.class);
         Direction.Axis[] local2_1_mcee1447c5ab94689 = Direction.Axis.values();

         for (Direction local6_3_mcee1447c5ab94689 : Direction.values()) {
            Direction.Axis local7_4_mcee1447c5ab94689 = local6_3_mcee1447c5ab94689.getAxis();
            Direction.AxisDirection local8_5_mcee1447c5ab94689 = local6_3_mcee1447c5ab94689.getAxisDirection();
            Direction.Axis local9_6_mcee1447c5ab94689 = local2_1_mcee1447c5ab94689[this.permutation.permutation(local7_4_mcee1447c5ab94689.ordinal())];
            Direction.AxisDirection local10_9_mcee1447c5ab94689 = this.inverts(local9_6_mcee1447c5ab94689)
               ? local8_5_mcee1447c5ab94689.opposite()
               : local8_5_mcee1447c5ab94689;
            Direction local11_10_mcee1447c5ab94689 = Direction.fromAxisAndDirection(local9_6_mcee1447c5ab94689, local10_9_mcee1447c5ab94689);
            this.rotatedDirections.put(local6_3_mcee1447c5ab94689, local11_10_mcee1447c5ab94689);
         }
      }

      return this.rotatedDirections.get(arg0_mcee1447c5ab94689);
   }

   public boolean inverts(Direction.Axis arg0_ma28e10cd6f2f38e7) {
      switch (arg0_ma28e10cd6f2f38e7) {
         case X:
            return this.invertX;
         case Y:
            return this.invertY;
         case Z:
         default:
            return this.invertZ;
      }
   }

   public FrontAndTop rotate(FrontAndTop arg0_m2bcf2b28c9e914de) {
      return FrontAndTop.fromFrontAndTop(this.rotate(arg0_m2bcf2b28c9e914de.front()), this.rotate(arg0_m2bcf2b28c9e914de.top()));
   }
}
