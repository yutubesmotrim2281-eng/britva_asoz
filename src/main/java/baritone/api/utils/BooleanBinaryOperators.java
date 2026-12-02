package baritone.api.utils;

public enum BooleanBinaryOperators implements BooleanBinaryOperator {
   OR((arg0_m89cf8cb28f58fb3d, arg1_m89cf8cb28f58fb3d) -> arg0_m89cf8cb28f58fb3d || arg1_m89cf8cb28f58fb3d),
   AND((arg0_m5e7ed6bf6d9a1da6, arg1_m5e7ed6bf6d9a1da6) -> arg0_m5e7ed6bf6d9a1da6 && arg1_m5e7ed6bf6d9a1da6),
   XOR((arg0_mb69a4fc958d0e404, arg1_mb69a4fc958d0e404) -> arg0_mb69a4fc958d0e404 ^ arg1_mb69a4fc958d0e404);

   private final BooleanBinaryOperator op;

   BooleanBinaryOperators(BooleanBinaryOperator arg2_mf1ed37b8916cc6a6) {
      this.op = arg2_mf1ed37b8916cc6a6;
   }

   @Override
   public boolean applyAsBoolean(boolean arg0_m1bb183999fb6216f, boolean arg1_m1bb183999fb6216f) {
      return this.op.applyAsBoolean(arg0_m1bb183999fb6216f, arg1_m1bb183999fb6216f);
   }
}
