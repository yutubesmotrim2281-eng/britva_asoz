package net.minecraft.client.resources.sounds;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SoundEventRegistration {
   private final List<Sound> sounds;
   private final boolean replace;
   @Nullable
   private final String subtitle;

   public boolean isReplace() {
      return this.replace;
   }

   @Nullable
   public String getSubtitle() {
      return this.subtitle;
   }

   public SoundEventRegistration(List<Sound> arg0_m958559b454b1b6cc, boolean arg1_m958559b454b1b6cc, @Nullable String arg2_m958559b454b1b6cc) {
      this.sounds = arg0_m958559b454b1b6cc;
      this.replace = arg1_m958559b454b1b6cc;
      this.subtitle = arg2_m958559b454b1b6cc;
   }

   public List<Sound> getSounds() {
      return this.sounds;
   }
}
