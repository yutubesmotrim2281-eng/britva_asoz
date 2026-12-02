package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.JukeboxSong;

public record ItemJukeboxPlayablePredicate(Optional<HolderSet<JukeboxSong>> song) implements SingleComponentItemPredicate<JukeboxPlayable> {
   public static final Codec<ItemJukeboxPlayablePredicate> CODEC = RecordCodecBuilder.create(
      arg0_mbc17688890a8f65e -> arg0_mbc17688890a8f65e.group(
            RegistryCodecs.homogeneousList(Registries.JUKEBOX_SONG).optionalFieldOf("song").forGetter(ItemJukeboxPlayablePredicate::song)
         )
         .apply(arg0_mbc17688890a8f65e, ItemJukeboxPlayablePredicate::new)
   );

   public boolean matches(ItemStack arg0_m4118707374235ca1, JukeboxPlayable arg1_m4118707374235ca1) {
      if (!this.song.isPresent()) {
         return true;
      }

      boolean local3_2_m4118707374235ca1 = false;

      for (Holder<JukeboxSong> local5_4_m4118707374235ca1 : this.song.get()) {
         Optional<ResourceKey<JukeboxSong>> local6_5_m4118707374235ca1 = local5_4_m4118707374235ca1.unwrapKey();
         if (!local6_5_m4118707374235ca1.isEmpty() && local6_5_m4118707374235ca1.get() == arg1_m4118707374235ca1.song().key()) {
            local3_2_m4118707374235ca1 = true;
            break;
         }
      }

      return local3_2_m4118707374235ca1;
   }

   public static ItemJukeboxPlayablePredicate any() {
      return new ItemJukeboxPlayablePredicate(Optional.empty());
   }

   @Override
   public DataComponentType<JukeboxPlayable> componentType() {
      return DataComponents.JUKEBOX_PLAYABLE;
   }
}
