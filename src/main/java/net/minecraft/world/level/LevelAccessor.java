package net.minecraft.world.level;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;

public interface LevelAccessor extends ScheduledTickAccess, LevelTimeAccess, CommonLevelAccessor {
   default void neighborShapeChanged(
      Direction arg0_mec4b468d160b3195,
      BlockPos arg1_mec4b468d160b3195,
      BlockPos arg2_mec4b468d160b3195,
      BlockState arg3_mec4b468d160b3195,
      int arg4_mec4b468d160b3195,
      int arg5_mec4b468d160b3195
   ) {
      NeighborUpdater.executeShapeUpdate(
         this,
         arg0_mec4b468d160b3195,
         arg1_mec4b468d160b3195,
         arg2_mec4b468d160b3195,
         arg3_mec4b468d160b3195,
         arg4_mec4b468d160b3195,
         arg5_mec4b468d160b3195 - 1
      );
   }

   default Difficulty getDifficulty() {
      return this.getLevelData().getDifficulty();
   }

   @Override
   default <T> ScheduledTick<T> createTick(
      BlockPos arg0_m7e2e8c8686a80332, T arg1_m7e2e8c8686a80332, int arg2_m7e2e8c8686a80332, TickPriority arg3_m7e2e8c8686a80332
   ) {
      return new ScheduledTick<>(
         arg1_m7e2e8c8686a80332,
         arg0_m7e2e8c8686a80332,
         this.getLevelData().getGameTime() + arg2_m7e2e8c8686a80332,
         arg3_m7e2e8c8686a80332,
         this.nextSubTickCount()
      );
   }

   RandomSource getRandom();

   default void levelEvent(int arg0_m378944441f69d0c0, BlockPos arg1_m378944441f69d0c0, int arg2_m378944441f69d0c0) {
      this.levelEvent(null, arg0_m378944441f69d0c0, arg1_m378944441f69d0c0, arg2_m378944441f69d0c0);
   }

   void gameEvent(Holder<GameEvent> var1, Vec3 var2, GameEvent.Context var3);

   default void gameEvent(@Nullable Entity arg0_m554bf4892318fd0f, Holder<GameEvent> arg1_m554bf4892318fd0f, BlockPos arg2_m554bf4892318fd0f) {
      this.gameEvent(arg1_m554bf4892318fd0f, arg2_m554bf4892318fd0f, new GameEvent.Context(arg0_m554bf4892318fd0f, null));
   }

   void levelEvent(@Nullable Player var1, int var2, BlockPos var3, int var4);

   void addParticle(ParticleOptions var1, double var2, double var4, double var6, double var8, double var10, double var12);

   @Nullable
   MinecraftServer getServer();

   @Override
   default long dayTime() {
      return this.getLevelData().getDayTime();
   }

   long nextSubTickCount();

   default void playSound(
      @Nullable Player arg0_mc867777b4847812b, BlockPos arg1_mc867777b4847812b, SoundEvent arg2_mc867777b4847812b, SoundSource arg3_mc867777b4847812b
   ) {
      this.playSound(arg0_mc867777b4847812b, arg1_mc867777b4847812b, arg2_mc867777b4847812b, arg3_mc867777b4847812b, 1.0F, 1.0F);
   }

   @Override
   default <T> ScheduledTick<T> createTick(BlockPos arg0_mfdc88abc0b17cedd, T arg1_mfdc88abc0b17cedd, int arg2_mfdc88abc0b17cedd) {
      return new ScheduledTick<>(
         arg1_mfdc88abc0b17cedd, arg0_mfdc88abc0b17cedd, this.getLevelData().getGameTime() + arg2_mfdc88abc0b17cedd, this.nextSubTickCount()
      );
   }

   default void gameEvent(Holder<GameEvent> arg0_md9ec4513a40536ce, BlockPos arg1_md9ec4513a40536ce, GameEvent.Context arg2_md9ec4513a40536ce) {
      this.gameEvent(arg0_md9ec4513a40536ce, Vec3.atCenterOf(arg1_md9ec4513a40536ce), arg2_md9ec4513a40536ce);
   }

   void playSound(@Nullable Player var1, BlockPos var2, SoundEvent var3, SoundSource var4, float var5, float var6);

   default void gameEvent(ResourceKey<GameEvent> arg0_m5645b9b66aa46806, BlockPos arg1_m5645b9b66aa46806, GameEvent.Context arg2_m5645b9b66aa46806) {
      this.gameEvent(
         this.registryAccess().lookupOrThrow(Registries.GAME_EVENT).getOrThrow(arg0_m5645b9b66aa46806), arg1_m5645b9b66aa46806, arg2_m5645b9b66aa46806
      );
   }

   DifficultyInstance getCurrentDifficultyAt(BlockPos var1);

   @Override
   default boolean hasChunk(int arg0_m7f2deae5c7573221, int arg1_m7f2deae5c7573221) {
      return this.getChunkSource().hasChunk(arg0_m7f2deae5c7573221, arg1_m7f2deae5c7573221);
   }

   default void blockUpdated(BlockPos arg0_mde8d76e8ddd65073, Block arg1_mde8d76e8ddd65073) {
   }

   LevelData getLevelData();

   ChunkSource getChunkSource();

   default void gameEvent(@Nullable Entity arg0_me64a45c51ad48979, Holder<GameEvent> arg1_me64a45c51ad48979, Vec3 arg2_me64a45c51ad48979) {
      this.gameEvent(arg1_me64a45c51ad48979, arg2_me64a45c51ad48979, new GameEvent.Context(arg0_me64a45c51ad48979, null));
   }
}
