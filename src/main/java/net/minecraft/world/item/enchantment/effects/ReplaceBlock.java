package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.phys.Vec3;

public record ReplaceBlock(Vec3i offset, Optional<BlockPredicate> predicate, BlockStateProvider blockState, Optional<Holder<GameEvent>> triggerGameEvent)
   implements EnchantmentEntityEffect {
   public static final MapCodec<ReplaceBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_md898ee49378cc2c6 -> arg0_md898ee49378cc2c6.group(
            Vec3i.CODEC.optionalFieldOf("offset", Vec3i.ZERO).forGetter(ReplaceBlock::offset),
            BlockPredicate.CODEC.optionalFieldOf("predicate").forGetter(ReplaceBlock::predicate),
            BlockStateProvider.CODEC.fieldOf("block_state").forGetter(ReplaceBlock::blockState),
            GameEvent.CODEC.optionalFieldOf("trigger_game_event").forGetter(ReplaceBlock::triggerGameEvent)
         )
         .apply(arg0_md898ee49378cc2c6, ReplaceBlock::new)
   );

   @Override
   public MapCodec<ReplaceBlock> codec() {
      return CODEC;
   }

   @Override
   public void apply(
      ServerLevel arg0_ma2d6dfa7bd27f850,
      int arg1_ma2d6dfa7bd27f850,
      EnchantedItemInUse arg2_ma2d6dfa7bd27f850,
      Entity arg3_ma2d6dfa7bd27f850,
      Vec3 arg4_ma2d6dfa7bd27f850
   ) {
      BlockPos local6_1_ma2d6dfa7bd27f850 = BlockPos.containing(arg4_ma2d6dfa7bd27f850).offset(this.offset);
      if (this.predicate.map(arg2_mf12cfdda003b2ae8 -> arg2_mf12cfdda003b2ae8.test(arg0_ma2d6dfa7bd27f850, local6_1_ma2d6dfa7bd27f850)).orElse(true)
         && arg0_ma2d6dfa7bd27f850.setBlockAndUpdate(
            local6_1_ma2d6dfa7bd27f850, this.blockState.getState(arg3_ma2d6dfa7bd27f850.getRandom(), local6_1_ma2d6dfa7bd27f850)
         )) {
         this.triggerGameEvent
            .ifPresent(
               arg3_ma327f059fd87a9d9 -> arg0_ma2d6dfa7bd27f850.gameEvent(
                  arg3_ma2d6dfa7bd27f850, (Holder<GameEvent>)arg3_ma327f059fd87a9d9, local6_1_ma2d6dfa7bd27f850
               )
            );
      }
   }
}
