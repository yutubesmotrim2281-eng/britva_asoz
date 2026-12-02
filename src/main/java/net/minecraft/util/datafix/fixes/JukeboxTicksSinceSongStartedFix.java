package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class JukeboxTicksSinceSongStartedFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_maf5a1fbedef5a275) {
      return arg0_maf5a1fbedef5a275.update(DSL.remainderFinder(), this::fixTag);
   }

   public JukeboxTicksSinceSongStartedFix(Schema arg0_mea6d748f63edfec7) {
      super(arg0_mea6d748f63edfec7, false, "JukeboxTicksSinceSongStartedFix", References.BLOCK_ENTITY, "minecraft:jukebox");
   }

   public Dynamic<?> fixTag(Dynamic<?> arg0_mba1d92caf15980cb) {
      long local2_1_mba1d92caf15980cb = arg0_mba1d92caf15980cb.get("TickCount").asLong(0L) - arg0_mba1d92caf15980cb.get("RecordStartTick").asLong(0L);
      Dynamic<?> local4_2_mba1d92caf15980cb = arg0_mba1d92caf15980cb.remove("IsPlaying").remove("TickCount").remove("RecordStartTick");
      return local2_1_mba1d92caf15980cb > 0L
         ? local4_2_mba1d92caf15980cb.set("ticks_since_song_started", arg0_mba1d92caf15980cb.createLong(local2_1_mba1d92caf15980cb))
         : local4_2_mba1d92caf15980cb;
   }
}
