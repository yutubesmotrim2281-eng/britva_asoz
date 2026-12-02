package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.phys.Vec3;

public record ReplaceDisk(
   LevelBasedValue radius,
   LevelBasedValue height,
   Vec3i offset,
   Optional<BlockPredicate> predicate,
   BlockStateProvider blockState,
   Optional<Holder<GameEvent>> triggerGameEvent
) implements EnchantmentEntityEffect {
   public static final MapCodec<ReplaceDisk> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb34d75f1d387e553 -> arg0_mb34d75f1d387e553.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(ReplaceDisk::radius),
            LevelBasedValue.CODEC.fieldOf("height").forGetter(ReplaceDisk::height),
            Vec3i.CODEC.optionalFieldOf("offset", Vec3i.ZERO).forGetter(ReplaceDisk::offset),
            BlockPredicate.CODEC.optionalFieldOf("predicate").forGetter(ReplaceDisk::predicate),
            BlockStateProvider.CODEC.fieldOf("block_state").forGetter(ReplaceDisk::blockState),
            GameEvent.CODEC.optionalFieldOf("trigger_game_event").forGetter(ReplaceDisk::triggerGameEvent)
         )
         .apply(arg0_mb34d75f1d387e553, ReplaceDisk::new)
   );

   @Override
   public MapCodec<ReplaceDisk> codec() {
      return CODEC;
   }

   @Override
   public void apply(
      ServerLevel arg0_m6b0df8166805dc55,
      int arg1_m6b0df8166805dc55,
      EnchantedItemInUse arg2_m6b0df8166805dc55,
      Entity arg3_m6b0df8166805dc55,
      Vec3 arg4_m6b0df8166805dc55
   ) {
      BlockPos local6_1_m6b0df8166805dc55 = BlockPos.containing(arg4_m6b0df8166805dc55).offset(this.offset);
      RandomSource local7_2_m6b0df8166805dc55 = arg3_m6b0df8166805dc55.getRandom();
      int local8_3_m6b0df8166805dc55 = (int)this.radius.calculate(arg1_m6b0df8166805dc55);
      int local9_4_m6b0df8166805dc55 = (int)this.height.calculate(arg1_m6b0df8166805dc55);

      for (BlockPos local11_6_m6b0df8166805dc55 : BlockPos.betweenClosed(
         local6_1_m6b0df8166805dc55.offset(-local8_3_m6b0df8166805dc55, 0, -local8_3_m6b0df8166805dc55),
         local6_1_m6b0df8166805dc55.offset(local8_3_m6b0df8166805dc55, Math.min(local9_4_m6b0df8166805dc55 - 1, 0), local8_3_m6b0df8166805dc55)
      )) {
         if (local11_6_m6b0df8166805dc55.distToCenterSqr(arg4_m6b0df8166805dc55.x(), local11_6_m6b0df8166805dc55.getY() + 0.5, arg4_m6b0df8166805dc55.z())
               < Mth.square(local8_3_m6b0df8166805dc55)
            && this.predicate.map(arg2_m381923f732b62c29 -> arg2_m381923f732b62c29.test(arg0_m6b0df8166805dc55, local11_6_m6b0df8166805dc55)).orElse(true)
            && arg0_m6b0df8166805dc55.setBlockAndUpdate(
               local11_6_m6b0df8166805dc55, this.blockState.getState(local7_2_m6b0df8166805dc55, local11_6_m6b0df8166805dc55)
            )) {
            this.triggerGameEvent
               .ifPresent(
                  arg3_m23c3abb34d276eb1 -> arg0_m6b0df8166805dc55.gameEvent(
                     arg3_m6b0df8166805dc55, (Holder<GameEvent>)arg3_m23c3abb34d276eb1, local11_6_m6b0df8166805dc55
                  )
               );
         }
      }
   }
}
