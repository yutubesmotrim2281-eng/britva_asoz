package net.minecraft.client.resources.model;

import com.mojang.math.OctahedralGroup;
import com.mojang.math.Transformation;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;

@OnlyIn(Dist.CLIENT)
public enum BlockModelRotation implements ModelState {
   X0_Y0(0, 0),
   X0_Y90(0, 90),
   X0_Y180(0, 180),
   X0_Y270(0, 270),
   X90_Y0(90, 0),
   X90_Y90(90, 90),
   X90_Y180(90, 180),
   X90_Y270(90, 270),
   X180_Y0(180, 0),
   X180_Y90(180, 90),
   X180_Y180(180, 180),
   X180_Y270(180, 270),
   X270_Y0(270, 0),
   X270_Y90(270, 90),
   X270_Y180(270, 180),
   X270_Y270(270, 270);

   private static final int DEGREES = 360;
   private static final Map<Integer, BlockModelRotation> BY_INDEX = Arrays.stream(values())
      .collect(Collectors.toMap(arg0_ma503a61e33ee1dd5 -> arg0_ma503a61e33ee1dd5.index, arg0_ma9888d7129404fba -> (BlockModelRotation)arg0_ma9888d7129404fba));
   private final Transformation transformation;
   private final OctahedralGroup actualRotation;
   private final int index;

   private static int getIndex(int arg0_m11a3b1e1921be828, int arg1_m11a3b1e1921be828) {
      return arg0_m11a3b1e1921be828 * 360 + arg1_m11a3b1e1921be828;
   }

   BlockModelRotation(int arg2_m29a17f2efa955abd, int arg3_m29a17f2efa955abd) {
      this.index = getIndex(arg2_m29a17f2efa955abd, arg3_m29a17f2efa955abd);
      Quaternionf local5_1_m29a17f2efa955abd = new Quaternionf()
         .rotateYXZ(-arg3_m29a17f2efa955abd * (float) (Math.PI / 180.0), -arg2_m29a17f2efa955abd * (float) (Math.PI / 180.0), 0.0F);
      OctahedralGroup local6_2_m29a17f2efa955abd = OctahedralGroup.IDENTITY;

      for (int local7_3_m29a17f2efa955abd = 0; local7_3_m29a17f2efa955abd < arg3_m29a17f2efa955abd; local7_3_m29a17f2efa955abd += 90) {
         local6_2_m29a17f2efa955abd = local6_2_m29a17f2efa955abd.compose(OctahedralGroup.ROT_90_Y_NEG);
      }

      for (int local7_5_m29a17f2efa955abd = 0; local7_5_m29a17f2efa955abd < arg2_m29a17f2efa955abd; local7_5_m29a17f2efa955abd += 90) {
         local6_2_m29a17f2efa955abd = local6_2_m29a17f2efa955abd.compose(OctahedralGroup.ROT_90_X_NEG);
      }

      this.transformation = new Transformation(null, local5_1_m29a17f2efa955abd, null, null);
      this.actualRotation = local6_2_m29a17f2efa955abd;
   }

   @Override
   public Transformation getRotation() {
      return this.transformation;
   }

   public static BlockModelRotation by(int arg0_m71536153070d0678, int arg1_m71536153070d0678) {
      return BY_INDEX.get(getIndex(Mth.positiveModulo(arg0_m71536153070d0678, 360), Mth.positiveModulo(arg1_m71536153070d0678, 360)));
   }

   public OctahedralGroup actualRotation() {
      return this.actualRotation;
   }
}
