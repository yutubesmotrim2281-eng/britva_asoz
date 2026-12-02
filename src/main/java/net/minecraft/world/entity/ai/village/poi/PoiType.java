package net.minecraft.world.entity.ai.village.poi;

import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;

public record PoiType(Set<BlockState> matchingStates, int maxTickets, int validRange) {
   public static final Predicate<Holder<PoiType>> NONE = arg0_me7275aed715c8dd2 -> false;

   public boolean is(BlockState arg0_m4ade7f071aa0def6) {
      return this.matchingStates.contains(arg0_m4ade7f071aa0def6);
   }

   public PoiType {
      matchingStates = Set.copyOf(matchingStates);
   }
}
