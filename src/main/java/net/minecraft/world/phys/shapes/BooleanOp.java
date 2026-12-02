package net.minecraft.world.phys.shapes;

public interface BooleanOp {
   BooleanOp FALSE = (arg0_m0c74bf81965a81bc, arg1_m0c74bf81965a81bc) -> false;
   BooleanOp NOT_OR = (arg0_m68f22e94b66e78ba, arg1_m68f22e94b66e78ba) -> !arg0_m68f22e94b66e78ba && !arg1_m68f22e94b66e78ba;
   BooleanOp ONLY_SECOND = (arg0_mf09f05eaca584e93, arg1_mf09f05eaca584e93) -> arg1_mf09f05eaca584e93 && !arg0_mf09f05eaca584e93;
   BooleanOp NOT_FIRST = (arg0_m689650124df14ac0, arg1_m689650124df14ac0) -> !arg0_m689650124df14ac0;
   BooleanOp ONLY_FIRST = (arg0_ma9eefdcfddeec4c1, arg1_ma9eefdcfddeec4c1) -> arg0_ma9eefdcfddeec4c1 && !arg1_ma9eefdcfddeec4c1;
   BooleanOp NOT_SECOND = (arg0_m53f038037f053ef7, arg1_m53f038037f053ef7) -> !arg1_m53f038037f053ef7;
   BooleanOp NOT_SAME = (arg0_m7f205aa52203b3ae, arg1_m7f205aa52203b3ae) -> arg0_m7f205aa52203b3ae != arg1_m7f205aa52203b3ae;
   BooleanOp NOT_AND = (arg0_m97e472a4b912d578, arg1_m97e472a4b912d578) -> !arg0_m97e472a4b912d578 || !arg1_m97e472a4b912d578;
   BooleanOp AND = (arg0_m4eefbbed64a17cdb, arg1_m4eefbbed64a17cdb) -> arg0_m4eefbbed64a17cdb && arg1_m4eefbbed64a17cdb;
   BooleanOp SAME = (arg0_m3524af2eef1f3d1b, arg1_m3524af2eef1f3d1b) -> arg0_m3524af2eef1f3d1b == arg1_m3524af2eef1f3d1b;
   BooleanOp SECOND = (arg0_m98a8c9e7017c9cc3, arg1_m98a8c9e7017c9cc3) -> arg1_m98a8c9e7017c9cc3;
   BooleanOp CAUSES = (arg0_m28682727b6e227f1, arg1_m28682727b6e227f1) -> !arg0_m28682727b6e227f1 || arg1_m28682727b6e227f1;
   BooleanOp FIRST = (arg0_m7cfc9b2eac9d5b8a, arg1_m7cfc9b2eac9d5b8a) -> arg0_m7cfc9b2eac9d5b8a;
   BooleanOp CAUSED_BY = (arg0_mba746e47e4f69d43, arg1_mba746e47e4f69d43) -> arg0_mba746e47e4f69d43 || !arg1_mba746e47e4f69d43;
   BooleanOp OR = (arg0_mb0b5b1e2b3a3f9eb, arg1_mb0b5b1e2b3a3f9eb) -> arg0_mb0b5b1e2b3a3f9eb || arg1_mb0b5b1e2b3a3f9eb;
   BooleanOp TRUE = (arg0_m5e5c4e239c1df287, arg1_m5e5c4e239c1df287) -> true;

   boolean apply(boolean var1, boolean var2);
}
