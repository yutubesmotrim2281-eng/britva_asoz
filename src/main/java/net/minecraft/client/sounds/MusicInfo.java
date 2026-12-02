package net.minecraft.client.sounds;

import javax.annotation.Nullable;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.Music;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record MusicInfo(@Nullable Music music, float volume) {
   public boolean canReplace(SoundInstance arg0_m59d9eaa5628deefe) {
      return this.music == null
         ? false
         : this.music.replaceCurrentMusic() && !this.music.getEvent().value().location().equals(arg0_m59d9eaa5628deefe.getLocation());
   }

   public MusicInfo(Music arg0_mbb3b58c150e92fbd) {
      this(arg0_mbb3b58c150e92fbd, 1.0F);
   }
}
