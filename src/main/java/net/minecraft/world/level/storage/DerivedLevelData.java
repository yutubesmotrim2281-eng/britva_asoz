package net.minecraft.world.level.storage;

import java.util.UUID;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.timers.TimerQueue;

public class DerivedLevelData implements ServerLevelData {
   private final WorldData worldData;
   private final ServerLevelData wrapped;

   @Override
   public String getLevelName() {
      return this.worldData.getLevelName();
   }

   @Override
   public long getGameTime() {
      return this.wrapped.getGameTime();
   }

   @Override
   public void setWanderingTraderId(UUID arg0_mfe720f539d2cf25d) {
   }

   @Override
   public boolean isHardcore() {
      return this.worldData.isHardcore();
   }

   @Override
   public boolean isThundering() {
      return this.wrapped.isThundering();
   }

   @Override
   public void setThunderTime(int arg0_maadbf2c4ce2fe154) {
   }

   @Override
   public void setClearWeatherTime(int arg0_m9a2280f9e53ed482) {
   }

   @Override
   public void setGameTime(long arg0_m4c05727db4345425) {
   }

   @Override
   public int getWanderingTraderSpawnDelay() {
      return 0;
   }

   @Override
   public boolean isAllowCommands() {
      return this.worldData.isAllowCommands();
   }

   @Override
   public int getRainTime() {
      return this.wrapped.getRainTime();
   }

   @Override
   public void setGameType(GameType arg0_mf5d0d72a20cf361d) {
   }

   @Override
   public void setDayTime(long arg0_m766c894246ca1628) {
   }

   @Override
   public long getDayTime() {
      return this.wrapped.getDayTime();
   }

   @Override
   public void setInitialized(boolean arg0_m04972f0180fac6dc) {
   }

   @Override
   public TimerQueue<MinecraftServer> getScheduledEvents() {
      return this.wrapped.getScheduledEvents();
   }

   @Override
   public void setRaining(boolean arg0_m5c55165db63a9730) {
   }

   @Override
   public boolean isRaining() {
      return this.wrapped.isRaining();
   }

   @Override
   public void setThundering(boolean arg0_m4c3193a0be0b242f) {
   }

   @Override
   public Difficulty getDifficulty() {
      return this.worldData.getDifficulty();
   }

   @Override
   public WorldBorder.Settings getWorldBorder() {
      return this.wrapped.getWorldBorder();
   }

   @Override
   public boolean isDifficultyLocked() {
      return this.worldData.isDifficultyLocked();
   }

   @Override
   public void setSpawn(BlockPos arg0_ma8bffd89b579d97d, float arg1_ma8bffd89b579d97d) {
   }

   @Override
   public boolean isInitialized() {
      return this.wrapped.isInitialized();
   }

   @Override
   public int getThunderTime() {
      return this.wrapped.getThunderTime();
   }

   @Override
   public void setWanderingTraderSpawnDelay(int arg0_m733e3b62745bab23) {
   }

   @Override
   public int getWanderingTraderSpawnChance() {
      return 0;
   }

   @Override
   public void setWorldBorder(WorldBorder.Settings arg0_m035bca87a68435a5) {
   }

   @Override
   public BlockPos getSpawnPos() {
      return this.wrapped.getSpawnPos();
   }

   @Override
   public void setWanderingTraderSpawnChance(int arg0_md0246385f589cf23) {
   }

   @Override
   public int getClearWeatherTime() {
      return this.wrapped.getClearWeatherTime();
   }

   public DerivedLevelData(WorldData arg0_me17c49e80e14b6d7, ServerLevelData arg1_me17c49e80e14b6d7) {
      this.worldData = arg0_me17c49e80e14b6d7;
      this.wrapped = arg1_me17c49e80e14b6d7;
   }

   @Override
   public void setRainTime(int arg0_m3ca044884b3f5765) {
   }

   @Override
   public GameType getGameType() {
      return this.worldData.getGameType();
   }

   @Override
   public void fillCrashReportCategory(CrashReportCategory arg0_m217f01afa10c3b2f, LevelHeightAccessor arg1_m217f01afa10c3b2f) {
      arg0_m217f01afa10c3b2f.setDetail("Derived", true);
      this.wrapped.fillCrashReportCategory(arg0_m217f01afa10c3b2f, arg1_m217f01afa10c3b2f);
   }

   @Override
   public GameRules getGameRules() {
      return this.worldData.getGameRules();
   }

   @Override
   public float getSpawnAngle() {
      return this.wrapped.getSpawnAngle();
   }

   @Override
   public UUID getWanderingTraderId() {
      return null;
   }
}
