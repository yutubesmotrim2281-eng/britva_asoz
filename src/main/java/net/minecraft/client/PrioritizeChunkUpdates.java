package net.minecraft.client;

import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.OptionEnum;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum PrioritizeChunkUpdates implements OptionEnum {
   NONE(0, "options.prioritizeChunkUpdates.none"),
   PLAYER_AFFECTED(1, "options.prioritizeChunkUpdates.byPlayer"),
   NEARBY(2, "options.prioritizeChunkUpdates.nearby");

   private static final IntFunction<PrioritizeChunkUpdates> BY_ID = ByIdMap.continuous(
      PrioritizeChunkUpdates::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP
   );
   private final int id;
   private final String key;

   PrioritizeChunkUpdates(int arg2_m03cba542fa1d7d77, String arg3_m03cba542fa1d7d77) {
      this.id = arg2_m03cba542fa1d7d77;
      this.key = arg3_m03cba542fa1d7d77;
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public String getKey() {
      return this.key;
   }

   public static PrioritizeChunkUpdates byId(int arg0_m946a484e214ba5a5) {
      return BY_ID.apply(arg0_m946a484e214ba5a5);
   }
}
