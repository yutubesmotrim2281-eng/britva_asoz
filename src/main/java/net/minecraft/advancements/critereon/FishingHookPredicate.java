package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;

public record FishingHookPredicate(Optional<Boolean> inOpenWater) implements EntitySubPredicate {
   public static final FishingHookPredicate ANY = new FishingHookPredicate(Optional.empty());
   public static final MapCodec<FishingHookPredicate> CODEC = RecordCodecBuilder.mapCodec(
      arg0_md780c70fce2ee3ac -> arg0_md780c70fce2ee3ac.group(Codec.BOOL.optionalFieldOf("in_open_water").forGetter(FishingHookPredicate::inOpenWater))
         .apply(arg0_md780c70fce2ee3ac, FishingHookPredicate::new)
   );

   @Override
   public MapCodec<FishingHookPredicate> codec() {
      return EntitySubPredicates.FISHING_HOOK;
   }

   public static FishingHookPredicate inOpenWater(boolean arg0_m9ef9f8130b1f1113) {
      return new FishingHookPredicate(Optional.of(arg0_m9ef9f8130b1f1113));
   }

   @Override
   public boolean matches(Entity arg0_m650c3dc7c9ccab88, ServerLevel arg1_m650c3dc7c9ccab88, @Nullable Vec3 arg2_m650c3dc7c9ccab88) {
      if (this.inOpenWater.isEmpty()) {
         return true;
      } else {
         return arg0_m650c3dc7c9ccab88 instanceof FishingHook local4_2_m650c3dc7c9ccab88
            ? this.inOpenWater.get() == local4_2_m650c3dc7c9ccab88.isOpenWaterFishing()
            : false;
      }
   }
}
