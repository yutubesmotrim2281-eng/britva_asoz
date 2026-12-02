package net.minecraft.world.level;

import com.mojang.serialization.Dynamic;
import net.minecraft.world.Difficulty;

public final class LevelSettings {
   private final String levelName;
   private final GameType gameType;
   private final boolean hardcore;
   private final Difficulty difficulty;
   private final boolean allowCommands;
   private final GameRules gameRules;
   private final WorldDataConfiguration dataConfiguration;

   public GameType gameType() {
      return this.gameType;
   }

   public LevelSettings withDataConfiguration(WorldDataConfiguration arg0_m45d2c4feebbc7aff) {
      return new LevelSettings(this.levelName, this.gameType, this.hardcore, this.difficulty, this.allowCommands, this.gameRules, arg0_m45d2c4feebbc7aff);
   }

   public GameRules gameRules() {
      return this.gameRules;
   }

   public boolean hardcore() {
      return this.hardcore;
   }

   public LevelSettings withGameType(GameType arg0_mc5c8dffaeccb5a12) {
      return new LevelSettings(
         this.levelName, arg0_mc5c8dffaeccb5a12, this.hardcore, this.difficulty, this.allowCommands, this.gameRules, this.dataConfiguration
      );
   }

   public LevelSettings withDifficulty(Difficulty arg0_m82e6d3f5e3f9a3ae) {
      return new LevelSettings(this.levelName, this.gameType, this.hardcore, arg0_m82e6d3f5e3f9a3ae, this.allowCommands, this.gameRules, this.dataConfiguration);
   }

   public String levelName() {
      return this.levelName;
   }

   public boolean allowCommands() {
      return this.allowCommands;
   }

   public WorldDataConfiguration getDataConfiguration() {
      return this.dataConfiguration;
   }

   public LevelSettings(
      String arg0_m64614954a552cfc6,
      GameType arg1_m64614954a552cfc6,
      boolean arg2_m64614954a552cfc6,
      Difficulty arg3_m64614954a552cfc6,
      boolean arg4_m64614954a552cfc6,
      GameRules arg5_m64614954a552cfc6,
      WorldDataConfiguration arg6_m64614954a552cfc6
   ) {
      this.levelName = arg0_m64614954a552cfc6;
      this.gameType = arg1_m64614954a552cfc6;
      this.hardcore = arg2_m64614954a552cfc6;
      this.difficulty = arg3_m64614954a552cfc6;
      this.allowCommands = arg4_m64614954a552cfc6;
      this.gameRules = arg5_m64614954a552cfc6;
      this.dataConfiguration = arg6_m64614954a552cfc6;
   }

   public LevelSettings copy() {
      return new LevelSettings(
         this.levelName,
         this.gameType,
         this.hardcore,
         this.difficulty,
         this.allowCommands,
         this.gameRules.copy(this.dataConfiguration.enabledFeatures()),
         this.dataConfiguration
      );
   }

   public static LevelSettings parse(Dynamic<?> arg0_mffddf36d9c6f8ee6, WorldDataConfiguration arg1_mffddf36d9c6f8ee6) {
      GameType local2_1_mffddf36d9c6f8ee6 = GameType.byId(arg0_mffddf36d9c6f8ee6.get("GameType").asInt(0));
      return new LevelSettings(
         arg0_mffddf36d9c6f8ee6.get("LevelName").asString(""),
         local2_1_mffddf36d9c6f8ee6,
         arg0_mffddf36d9c6f8ee6.get("hardcore").asBoolean(false),
         arg0_mffddf36d9c6f8ee6.get("Difficulty")
            .asNumber()
            .map(arg0_m487b13226bfc1eca -> Difficulty.byId(arg0_m487b13226bfc1eca.byteValue()))
            .result()
            .orElse(Difficulty.NORMAL),
         arg0_mffddf36d9c6f8ee6.get("allowCommands").asBoolean(local2_1_mffddf36d9c6f8ee6 == GameType.CREATIVE),
         new GameRules(arg1_mffddf36d9c6f8ee6.enabledFeatures(), arg0_mffddf36d9c6f8ee6.get("GameRules")),
         arg1_mffddf36d9c6f8ee6
      );
   }

   public Difficulty difficulty() {
      return this.difficulty;
   }
}
