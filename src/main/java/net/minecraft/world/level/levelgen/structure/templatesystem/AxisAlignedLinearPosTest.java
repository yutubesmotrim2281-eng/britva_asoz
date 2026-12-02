package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class AxisAlignedLinearPosTest extends PosRuleTest {
   public static final MapCodec<AxisAlignedLinearPosTest> CODEC = RecordCodecBuilder.mapCodec(
      arg0_meee63fa1f518406e -> arg0_meee63fa1f518406e.group(
            Codec.FLOAT.fieldOf("min_chance").orElse(0.0F).forGetter(arg0_m6028d0e21de9104e -> arg0_m6028d0e21de9104e.minChance),
            Codec.FLOAT.fieldOf("max_chance").orElse(0.0F).forGetter(arg0_mca9925eab985191a -> arg0_mca9925eab985191a.maxChance),
            Codec.INT.fieldOf("min_dist").orElse(0).forGetter(arg0_m3d3a5a3159fa0341 -> arg0_m3d3a5a3159fa0341.minDist),
            Codec.INT.fieldOf("max_dist").orElse(0).forGetter(arg0_mbfbf7691a662b7ac -> arg0_mbfbf7691a662b7ac.maxDist),
            Direction.Axis.CODEC.fieldOf("axis").orElse(Direction.Axis.Y).forGetter(arg0_me958bf36786888ef -> arg0_me958bf36786888ef.axis)
         )
         .apply(arg0_meee63fa1f518406e, AxisAlignedLinearPosTest::new)
   );
   private final float minChance;
   private final float maxChance;
   private final int minDist;
   private final int maxDist;
   private final Direction.Axis axis;

   @Override
   protected PosRuleTestType<?> getType() {
      return PosRuleTestType.AXIS_ALIGNED_LINEAR_POS_TEST;
   }

   public AxisAlignedLinearPosTest(
      float arg0_m2eae912482591e3b, float arg1_m2eae912482591e3b, int arg2_m2eae912482591e3b, int arg3_m2eae912482591e3b, Direction.Axis arg4_m2eae912482591e3b
   ) {
      if (arg2_m2eae912482591e3b >= arg3_m2eae912482591e3b) {
         throw new IllegalArgumentException("Invalid range: [" + arg2_m2eae912482591e3b + "," + arg3_m2eae912482591e3b + "]");
      }

      this.minChance = arg0_m2eae912482591e3b;
      this.maxChance = arg1_m2eae912482591e3b;
      this.minDist = arg2_m2eae912482591e3b;
      this.maxDist = arg3_m2eae912482591e3b;
      this.axis = arg4_m2eae912482591e3b;
   }

   @Override
   public boolean test(BlockPos arg0_m4ffecde67c675a63, BlockPos arg1_m4ffecde67c675a63, BlockPos arg2_m4ffecde67c675a63, RandomSource arg3_m4ffecde67c675a63) {
      Direction local5_1_m4ffecde67c675a63 = Direction.get(Direction.AxisDirection.POSITIVE, this.axis);
      float local6_2_m4ffecde67c675a63 = Math.abs((arg1_m4ffecde67c675a63.getX() - arg2_m4ffecde67c675a63.getX()) * local5_1_m4ffecde67c675a63.getStepX());
      float local7_3_m4ffecde67c675a63 = Math.abs((arg1_m4ffecde67c675a63.getY() - arg2_m4ffecde67c675a63.getY()) * local5_1_m4ffecde67c675a63.getStepY());
      float local8_4_m4ffecde67c675a63 = Math.abs((arg1_m4ffecde67c675a63.getZ() - arg2_m4ffecde67c675a63.getZ()) * local5_1_m4ffecde67c675a63.getStepZ());
      int local9_5_m4ffecde67c675a63 = (int)(local6_2_m4ffecde67c675a63 + local7_3_m4ffecde67c675a63 + local8_4_m4ffecde67c675a63);
      float local10_6_m4ffecde67c675a63 = arg3_m4ffecde67c675a63.nextFloat();
      return local10_6_m4ffecde67c675a63
         <= Mth.clampedLerp(this.minChance, this.maxChance, Mth.inverseLerp(local9_5_m4ffecde67c675a63, this.minDist, this.maxDist));
   }
}
