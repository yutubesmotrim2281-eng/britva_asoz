package baritone.api.schematic.mask.operator;

import baritone.api.schematic.mask.AbstractMask;
import baritone.api.schematic.mask.Mask;
import baritone.api.schematic.mask.StaticMask;
import baritone.api.utils.BooleanBinaryOperator;
import net.minecraft.world.level.block.state.BlockState;

public final class BinaryOperatorMask extends AbstractMask {
   private final Mask a;
   private final Mask b;
   private final BooleanBinaryOperator operator;

   private static boolean partOfMask(
      Mask arg0_mbe6379d9af23bd2a, int arg1_mbe6379d9af23bd2a, int arg2_mbe6379d9af23bd2a, int arg3_mbe6379d9af23bd2a, BlockState arg4_mbe6379d9af23bd2a
   ) {
      return arg1_mbe6379d9af23bd2a < arg0_mbe6379d9af23bd2a.widthX()
         && arg2_mbe6379d9af23bd2a < arg0_mbe6379d9af23bd2a.heightY()
         && arg3_mbe6379d9af23bd2a < arg0_mbe6379d9af23bd2a.lengthZ()
         && arg0_mbe6379d9af23bd2a.partOfMask(arg1_mbe6379d9af23bd2a, arg2_mbe6379d9af23bd2a, arg3_mbe6379d9af23bd2a, arg4_mbe6379d9af23bd2a);
   }

   public BinaryOperatorMask(Mask arg0_md819be7ddc56853a, Mask arg1_md819be7ddc56853a, BooleanBinaryOperator arg2_md819be7ddc56853a) {
      super(
         Math.max(arg0_md819be7ddc56853a.widthX(), arg1_md819be7ddc56853a.widthX()),
         Math.max(arg0_md819be7ddc56853a.heightY(), arg1_md819be7ddc56853a.heightY()),
         Math.max(arg0_md819be7ddc56853a.lengthZ(), arg1_md819be7ddc56853a.lengthZ())
      );
      this.a = arg0_md819be7ddc56853a;
      this.b = arg1_md819be7ddc56853a;
      this.operator = arg2_md819be7ddc56853a;
   }

   @Override
   public boolean partOfMask(int arg0_mb7d0750dfe082b91, int arg1_mb7d0750dfe082b91, int arg2_mb7d0750dfe082b91, BlockState arg3_mb7d0750dfe082b91) {
      return this.operator
         .applyAsBoolean(
            partOfMask(this.a, arg0_mb7d0750dfe082b91, arg1_mb7d0750dfe082b91, arg2_mb7d0750dfe082b91, arg3_mb7d0750dfe082b91),
            partOfMask(this.b, arg0_mb7d0750dfe082b91, arg1_mb7d0750dfe082b91, arg2_mb7d0750dfe082b91, arg3_mb7d0750dfe082b91)
         );
   }

   public static final class Static extends AbstractMask implements StaticMask {
      private final StaticMask a;
      private final StaticMask b;
      private final BooleanBinaryOperator operator;

      public Static(StaticMask arg0_me6dc92c8a9674780, StaticMask arg1_me6dc92c8a9674780, BooleanBinaryOperator arg2_me6dc92c8a9674780) {
         super(
            Math.max(arg0_me6dc92c8a9674780.widthX(), arg1_me6dc92c8a9674780.widthX()),
            Math.max(arg0_me6dc92c8a9674780.heightY(), arg1_me6dc92c8a9674780.heightY()),
            Math.max(arg0_me6dc92c8a9674780.lengthZ(), arg1_me6dc92c8a9674780.lengthZ())
         );
         this.a = arg0_me6dc92c8a9674780;
         this.b = arg1_me6dc92c8a9674780;
         this.operator = arg2_me6dc92c8a9674780;
      }

      private static boolean partOfMask(StaticMask arg0_mb1db1815427b2371, int arg1_mb1db1815427b2371, int arg2_mb1db1815427b2371, int arg3_mb1db1815427b2371) {
         return arg1_mb1db1815427b2371 < arg0_mb1db1815427b2371.widthX()
            && arg2_mb1db1815427b2371 < arg0_mb1db1815427b2371.heightY()
            && arg3_mb1db1815427b2371 < arg0_mb1db1815427b2371.lengthZ()
            && arg0_mb1db1815427b2371.partOfMask(arg1_mb1db1815427b2371, arg2_mb1db1815427b2371, arg3_mb1db1815427b2371);
      }

      @Override
      public boolean partOfMask(int arg0_m668b4032f57ee57f, int arg1_m668b4032f57ee57f, int arg2_m668b4032f57ee57f) {
         return this.operator
            .applyAsBoolean(
               partOfMask(this.a, arg0_m668b4032f57ee57f, arg1_m668b4032f57ee57f, arg2_m668b4032f57ee57f),
               partOfMask(this.b, arg0_m668b4032f57ee57f, arg1_m668b4032f57ee57f, arg2_m668b4032f57ee57f)
            );
      }
   }
}
