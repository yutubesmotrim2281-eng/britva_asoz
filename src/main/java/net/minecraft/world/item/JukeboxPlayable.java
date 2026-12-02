package net.minecraft.world.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public record JukeboxPlayable(EitherHolder<JukeboxSong> song, boolean showInTooltip) implements TooltipProvider {
   public static final Codec<JukeboxPlayable> CODEC = RecordCodecBuilder.create(
      arg0_ma6c123cb128702d6 -> arg0_ma6c123cb128702d6.group(
            EitherHolder.codec(Registries.JUKEBOX_SONG, JukeboxSong.CODEC).fieldOf("song").forGetter(JukeboxPlayable::song),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(JukeboxPlayable::showInTooltip)
         )
         .apply(arg0_ma6c123cb128702d6, JukeboxPlayable::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, JukeboxPlayable> STREAM_CODEC = StreamCodec.composite(
      EitherHolder.streamCodec(Registries.JUKEBOX_SONG, JukeboxSong.STREAM_CODEC),
      JukeboxPlayable::song,
      ByteBufCodecs.BOOL,
      JukeboxPlayable::showInTooltip,
      JukeboxPlayable::new
   );

   public static InteractionResult tryInsertIntoJukebox(
      Level arg0_m11228542eceb93c1, BlockPos arg1_m11228542eceb93c1, ItemStack arg2_m11228542eceb93c1, Player arg3_m11228542eceb93c1
   ) {
      JukeboxPlayable local4_1_m11228542eceb93c1 = arg2_m11228542eceb93c1.get(DataComponents.JUKEBOX_PLAYABLE);
      if (local4_1_m11228542eceb93c1 == null) {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      }

      BlockState local5_3_m11228542eceb93c1 = arg0_m11228542eceb93c1.getBlockState(arg1_m11228542eceb93c1);
      if (local5_3_m11228542eceb93c1.is(Blocks.JUKEBOX) && !local5_3_m11228542eceb93c1.getValue(JukeboxBlock.HAS_RECORD)) {
         if (!arg0_m11228542eceb93c1.isClientSide) {
            ItemStack local6_4_m11228542eceb93c1 = arg2_m11228542eceb93c1.consumeAndReturn(1, arg3_m11228542eceb93c1);
            if (arg0_m11228542eceb93c1.getBlockEntity(arg1_m11228542eceb93c1) instanceof JukeboxBlockEntity local7_5_m11228542eceb93c1) {
               local7_5_m11228542eceb93c1.setTheItem(local6_4_m11228542eceb93c1);
               arg0_m11228542eceb93c1.gameEvent(
                  GameEvent.BLOCK_CHANGE, arg1_m11228542eceb93c1, GameEvent.Context.of(arg3_m11228542eceb93c1, local5_3_m11228542eceb93c1)
               );
            }

            arg3_m11228542eceb93c1.awardStat(Stats.PLAY_RECORD);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      }
   }

   public JukeboxPlayable withTooltip(boolean arg0_ma19264be67568bbd) {
      return new JukeboxPlayable(this.song, arg0_ma19264be67568bbd);
   }

   @Override
   public void addToTooltip(Item.TooltipContext arg0_m3ffdaeb830c0a710, Consumer<Component> arg1_m3ffdaeb830c0a710, TooltipFlag arg2_m3ffdaeb830c0a710) {
      HolderLookup.Provider local4_1_m3ffdaeb830c0a710 = arg0_m3ffdaeb830c0a710.registries();
      if (this.showInTooltip && local4_1_m3ffdaeb830c0a710 != null) {
         this.song.unwrap(local4_1_m3ffdaeb830c0a710).ifPresent(arg1_mda5175072f9a0094 -> {
            MutableComponent local2_1_mda5175072f9a0094 = arg1_mda5175072f9a0094.value().description().copy();
            ComponentUtils.mergeStyles(local2_1_mda5175072f9a0094, Style.EMPTY.withColor(ChatFormatting.GRAY));
            arg1_m3ffdaeb830c0a710.accept(local2_1_mda5175072f9a0094);
         });
      }
   }
}
