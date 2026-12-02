package net.minecraft.client.sounds;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WeighedSoundEvents implements Weighted<Sound> {
   private final List<Weighted<Sound>> list = Lists.newArrayList();
   @Nullable
   private final Component subtitle;

   @Nullable
   public Component getSubtitle() {
      return this.subtitle;
   }

   public WeighedSoundEvents(ResourceLocation arg0_mb18b6e16cb7a4026, @Nullable String arg1_mb18b6e16cb7a4026) {
      this.subtitle = arg1_mb18b6e16cb7a4026 == null ? null : Component.translatable(arg1_mb18b6e16cb7a4026);
   }

   public Sound getSound(RandomSource arg0_m7d7ae9dc0d85b145) {
      int local2_1_m7d7ae9dc0d85b145 = this.getWeight();
      if (!this.list.isEmpty() && local2_1_m7d7ae9dc0d85b145 != 0) {
         int local3_2_m7d7ae9dc0d85b145 = arg0_m7d7ae9dc0d85b145.nextInt(local2_1_m7d7ae9dc0d85b145);

         for (Weighted<Sound> local5_4_m7d7ae9dc0d85b145 : this.list) {
            local3_2_m7d7ae9dc0d85b145 -= local5_4_m7d7ae9dc0d85b145.getWeight();
            if (local3_2_m7d7ae9dc0d85b145 < 0) {
               return local5_4_m7d7ae9dc0d85b145.getSound(arg0_m7d7ae9dc0d85b145);
            }
         }

         return SoundManager.EMPTY_SOUND;
      } else {
         return SoundManager.EMPTY_SOUND;
      }
   }

   public void addSound(Weighted<Sound> arg0_m25d391743c007c4f) {
      this.list.add(arg0_m25d391743c007c4f);
   }

   @Override
   public void preloadIfRequired(SoundEngine arg0_ma0c3b21f62d0d7c6) {
      for (Weighted<Sound> local3_2_ma0c3b21f62d0d7c6 : this.list) {
         local3_2_ma0c3b21f62d0d7c6.preloadIfRequired(arg0_ma0c3b21f62d0d7c6);
      }
   }

   @Override
   public int getWeight() {
      int local1_1_m9a025dda1d4d9099 = 0;

      for (Weighted<Sound> local3_3_m9a025dda1d4d9099 : this.list) {
         local1_1_m9a025dda1d4d9099 += local3_3_m9a025dda1d4d9099.getWeight();
      }

      return local1_1_m9a025dda1d4d9099;
   }
}
