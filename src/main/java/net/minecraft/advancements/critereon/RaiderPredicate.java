package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.phys.Vec3;

public record RaiderPredicate(boolean hasRaid, boolean isCaptain) implements EntitySubPredicate {
   public static final MapCodec<RaiderPredicate> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb8c3e301a746450a -> arg0_mb8c3e301a746450a.group(
            Codec.BOOL.optionalFieldOf("has_raid", false).forGetter(RaiderPredicate::hasRaid),
            Codec.BOOL.optionalFieldOf("is_captain", false).forGetter(RaiderPredicate::isCaptain)
         )
         .apply(arg0_mb8c3e301a746450a, RaiderPredicate::new)
   );
   public static final RaiderPredicate CAPTAIN_WITHOUT_RAID = new RaiderPredicate(false, true);

   @Override
   public boolean matches(Entity arg0_macb71fd0c4a0a231, ServerLevel arg1_macb71fd0c4a0a231, @Nullable Vec3 arg2_macb71fd0c4a0a231) {
      return arg0_macb71fd0c4a0a231 instanceof Raider local4_1_macb71fd0c4a0a231
         ? local4_1_macb71fd0c4a0a231.hasRaid() == this.hasRaid && local4_1_macb71fd0c4a0a231.isCaptain() == this.isCaptain
         : false;
   }

   @Override
   public MapCodec<RaiderPredicate> codec() {
      return EntitySubPredicates.RAIDER;
   }
}
