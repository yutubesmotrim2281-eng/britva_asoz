package net.minecraft.world.item;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public class JukeboxSongPlayer {
   public static final int PLAY_EVENT_INTERVAL_TICKS = 20;
   private long ticksSinceSongStarted;
   @Nullable
   private Holder<JukeboxSong> song;
   private final BlockPos blockPos;
   private final JukeboxSongPlayer.OnSongChanged onSongChanged;

   public JukeboxSongPlayer(JukeboxSongPlayer.OnSongChanged arg0_m437c6b1adb8a14d1, BlockPos arg1_m437c6b1adb8a14d1) {
      this.onSongChanged = arg0_m437c6b1adb8a14d1;
      this.blockPos = arg1_m437c6b1adb8a14d1;
   }

   public void stop(LevelAccessor arg0_m432971689167b7d9, @Nullable BlockState arg1_m432971689167b7d9) {
      if (this.song != null) {
         this.song = null;
         this.ticksSinceSongStarted = 0L;
         arg0_m432971689167b7d9.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, this.blockPos, GameEvent.Context.of(arg1_m432971689167b7d9));
         arg0_m432971689167b7d9.levelEvent(1011, this.blockPos, 0);
         this.onSongChanged.notifyChange();
      }
   }

   public void setSongWithoutPlaying(Holder<JukeboxSong> arg0_m4490b0d5db7e96f6, long arg1_m4490b0d5db7e96f6) {
      if (!arg0_m4490b0d5db7e96f6.value().hasFinished(arg1_m4490b0d5db7e96f6)) {
         this.song = arg0_m4490b0d5db7e96f6;
         this.ticksSinceSongStarted = arg1_m4490b0d5db7e96f6;
      }
   }

   @Nullable
   public JukeboxSong getSong() {
      return this.song == null ? null : this.song.value();
   }

   private static void spawnMusicParticles(LevelAccessor arg0_mc7584f92add483f3, BlockPos arg1_mc7584f92add483f3) {
      if (arg0_mc7584f92add483f3 instanceof ServerLevel local2_1_mc7584f92add483f3) {
         Vec3 local3_2_mc7584f92add483f3 = Vec3.atBottomCenterOf(arg1_mc7584f92add483f3).add(0.0, 1.2F, 0.0);
         float local4_3_mc7584f92add483f3 = arg0_mc7584f92add483f3.getRandom().nextInt(4) / 24.0F;
         local2_1_mc7584f92add483f3.sendParticles(
            ParticleTypes.NOTE,
            local3_2_mc7584f92add483f3.x(),
            local3_2_mc7584f92add483f3.y(),
            local3_2_mc7584f92add483f3.z(),
            0,
            local4_3_mc7584f92add483f3,
            0.0,
            0.0,
            1.0
         );
      }
   }

   public void tick(LevelAccessor arg0_m36f6d48dbfd4ffc2, @Nullable BlockState arg1_m36f6d48dbfd4ffc2) {
      if (this.song != null) {
         if (this.song.value().hasFinished(this.ticksSinceSongStarted)) {
            this.stop(arg0_m36f6d48dbfd4ffc2, arg1_m36f6d48dbfd4ffc2);
         } else {
            if (this.shouldEmitJukeboxPlayingEvent()) {
               arg0_m36f6d48dbfd4ffc2.gameEvent(GameEvent.JUKEBOX_PLAY, this.blockPos, GameEvent.Context.of(arg1_m36f6d48dbfd4ffc2));
               spawnMusicParticles(arg0_m36f6d48dbfd4ffc2, this.blockPos);
            }

            this.ticksSinceSongStarted++;
         }
      }
   }

   public boolean isPlaying() {
      return this.song != null;
   }

   private boolean shouldEmitJukeboxPlayingEvent() {
      return this.ticksSinceSongStarted % 20L == 0L;
   }

   public long getTicksSinceSongStarted() {
      return this.ticksSinceSongStarted;
   }

   public void play(LevelAccessor arg0_m65526f69687e0463, Holder<JukeboxSong> arg1_m65526f69687e0463) {
      this.song = arg1_m65526f69687e0463;
      this.ticksSinceSongStarted = 0L;
      int local3_1_m65526f69687e0463 = arg0_m65526f69687e0463.registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG).getId(this.song.value());
      arg0_m65526f69687e0463.levelEvent(null, 1010, this.blockPos, local3_1_m65526f69687e0463);
      this.onSongChanged.notifyChange();
   }

   @FunctionalInterface
   public interface OnSongChanged {
      void notifyChange();
   }
}
