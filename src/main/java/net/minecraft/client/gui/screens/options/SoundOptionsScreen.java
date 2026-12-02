package net.minecraft.client.gui.screens.options;

import java.util.Arrays;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SoundOptionsScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("options.sounds.title");

   public static OptionInstance<?>[] buttonOptions(Options arg0_m192ee6be6259083a) {
      return new OptionInstance[]{arg0_m192ee6be6259083a.showSubtitles(), arg0_m192ee6be6259083a.directionalAudio()};
   }

   @Override
   protected void addOptions() {
      this.list.addBig(this.options.getSoundSourceOptionInstance(SoundSource.MASTER));
      this.list.addSmall(this.getAllSoundOptionsExceptMaster());
      this.list.addBig(this.options.soundDevice());
      this.list.addSmall(buttonOptions(this.options));
   }

   private OptionInstance<?>[] getAllSoundOptionsExceptMaster() {
      return Arrays.stream(SoundSource.values())
         .filter(arg0_m6d4c9907cd8a6a0b -> arg0_m6d4c9907cd8a6a0b != SoundSource.MASTER)
         .map(arg0_m74db99b41b1172af -> this.options.getSoundSourceOptionInstance(arg0_m74db99b41b1172af))
         .toArray(OptionInstance[]::new);
   }

   public SoundOptionsScreen(Screen arg0_m8d4806a120341894, Options arg1_m8d4806a120341894) {
      super(arg0_m8d4806a120341894, arg1_m8d4806a120341894, TITLE);
   }
}
