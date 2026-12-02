package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public record SetBlockProperties(BlockItemStateProperties properties, Vec3i offset, Optional<Holder<GameEvent>> triggerGameEvent)
   implements EnchantmentEntityEffect {
   public static final MapCodec<SetBlockProperties> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m283333d8c0f79ee0 -> arg0_m283333d8c0f79ee0.group(
            BlockItemStateProperties.CODEC.fieldOf("properties").forGetter(SetBlockProperties::properties),
            Vec3i.CODEC.optionalFieldOf("offset", Vec3i.ZERO).forGetter(SetBlockProperties::offset),
            GameEvent.CODEC.optionalFieldOf("trigger_game_event").forGetter(SetBlockProperties::triggerGameEvent)
         )
         .apply(arg0_m283333d8c0f79ee0, SetBlockProperties::new)
   );

   @Override
   public MapCodec<SetBlockProperties> codec() {
      return CODEC;
   }

   @Override
   public void apply(
      ServerLevel arg0_m7631290fe9e11bd3,
      int arg1_m7631290fe9e11bd3,
      EnchantedItemInUse arg2_m7631290fe9e11bd3,
      Entity arg3_m7631290fe9e11bd3,
      Vec3 arg4_m7631290fe9e11bd3
   ) {
      BlockPos local6_1_m7631290fe9e11bd3 = BlockPos.containing(arg4_m7631290fe9e11bd3).offset(this.offset);
      BlockState local7_2_m7631290fe9e11bd3 = arg3_m7631290fe9e11bd3.level().getBlockState(local6_1_m7631290fe9e11bd3);
      BlockState local8_3_m7631290fe9e11bd3 = this.properties.apply(local7_2_m7631290fe9e11bd3);
      if (!local7_2_m7631290fe9e11bd3.equals(local8_3_m7631290fe9e11bd3)
         && arg3_m7631290fe9e11bd3.level().setBlock(local6_1_m7631290fe9e11bd3, local8_3_m7631290fe9e11bd3, 3)) {
         this.triggerGameEvent
            .ifPresent(
               arg3_mf8ae935a2dd7df38 -> arg0_m7631290fe9e11bd3.gameEvent(
                  arg3_m7631290fe9e11bd3, (Holder<GameEvent>)arg3_mf8ae935a2dd7df38, local6_1_m7631290fe9e11bd3
               )
            );
      }
   }

   public SetBlockProperties(BlockItemStateProperties arg0_m6baf60f5de105f77) {
      this(arg0_m6baf60f5de105f77, Vec3i.ZERO, Optional.of(GameEvent.BLOCK_CHANGE));
   }
}
