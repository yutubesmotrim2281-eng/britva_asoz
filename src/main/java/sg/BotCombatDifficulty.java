package sg;

public record BotCombatDifficulty(
   int reactBy, int swing, double press, int critShare, int flankChance, int tapChance, boolean punish, boolean dodge, double recoverGap
) {
   public static final sg.BotCombatDifficulty CALM = new sg.BotCombatDifficulty(7, 26, 0.55, 20, 0, 40, false, false, 0.0);
   public static final sg.BotCombatDifficulty NORMAL = new sg.BotCombatDifficulty(5, 18, 0.8, 55, 35, 70, true, false, 0.6);
   public static final sg.BotCombatDifficulty HARD = new sg.BotCombatDifficulty(3, 15, 1.0, 70, 55, 100, true, true, 1.0);
   public static final sg.BotCombatDifficulty[] LEVELS = new sg.BotCombatDifficulty[]{CALM, NORMAL, HARD};

   public static sg.BotCombatDifficulty of(int level) {
      return LEVELS[Math.max(0, Math.min(LEVELS.length - 1, level))];
   }
}
