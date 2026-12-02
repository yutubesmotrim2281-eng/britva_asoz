package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record Tool(List<Tool.Rule> rules, float defaultMiningSpeed, int damagePerBlock) {
   public static final Codec<Tool> CODEC = RecordCodecBuilder.create(
      arg0_m8e1c025335900376 -> arg0_m8e1c025335900376.group(
            Tool.Rule.CODEC.listOf().fieldOf("rules").forGetter(Tool::rules),
            Codec.FLOAT.optionalFieldOf("default_mining_speed", 1.0F).forGetter(Tool::defaultMiningSpeed),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("damage_per_block", 1).forGetter(Tool::damagePerBlock)
         )
         .apply(arg0_m8e1c025335900376, Tool::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, Tool> STREAM_CODEC = StreamCodec.composite(
      Tool.Rule.STREAM_CODEC.apply(ByteBufCodecs.list()),
      Tool::rules,
      ByteBufCodecs.FLOAT,
      Tool::defaultMiningSpeed,
      ByteBufCodecs.VAR_INT,
      Tool::damagePerBlock,
      Tool::new
   );

   public boolean isCorrectForDrops(BlockState arg0_m3a5a8fd18a4e33c7) {
      for (Tool.Rule local3_2_m3a5a8fd18a4e33c7 : this.rules) {
         if (local3_2_m3a5a8fd18a4e33c7.correctForDrops.isPresent() && arg0_m3a5a8fd18a4e33c7.is(local3_2_m3a5a8fd18a4e33c7.blocks)) {
            return local3_2_m3a5a8fd18a4e33c7.correctForDrops.get();
         }
      }

      return false;
   }

   public float getMiningSpeed(BlockState arg0_m9bc0cd269f6aa455) {
      for (Tool.Rule local3_2_m9bc0cd269f6aa455 : this.rules) {
         if (local3_2_m9bc0cd269f6aa455.speed.isPresent() && arg0_m9bc0cd269f6aa455.is(local3_2_m9bc0cd269f6aa455.blocks)) {
            return local3_2_m9bc0cd269f6aa455.speed.get();
         }
      }

      return this.defaultMiningSpeed;
   }

   public record Rule(HolderSet<Block> blocks, Optional<Float> speed, Optional<Boolean> correctForDrops) {
      public static final Codec<Tool.Rule> CODEC = RecordCodecBuilder.create(
         arg0_mcee427071804ccc4 -> arg0_mcee427071804ccc4.group(
               RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("blocks").forGetter(Tool.Rule::blocks),
               ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("speed").forGetter(Tool.Rule::speed),
               Codec.BOOL.optionalFieldOf("correct_for_drops").forGetter(Tool.Rule::correctForDrops)
            )
            .apply(arg0_mcee427071804ccc4, Tool.Rule::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, Tool.Rule> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.holderSet(Registries.BLOCK),
         Tool.Rule::blocks,
         ByteBufCodecs.FLOAT.apply(ByteBufCodecs::optional),
         Tool.Rule::speed,
         ByteBufCodecs.BOOL.apply(ByteBufCodecs::optional),
         Tool.Rule::correctForDrops,
         Tool.Rule::new
      );

      public static Tool.Rule minesAndDrops(HolderSet<Block> arg0_m0e2f0d48dbafd7a0, float arg1_m0e2f0d48dbafd7a0) {
         return new Tool.Rule(arg0_m0e2f0d48dbafd7a0, Optional.of(arg1_m0e2f0d48dbafd7a0), Optional.of(true));
      }

      public static Tool.Rule overrideSpeed(HolderSet<Block> arg0_mc16f99bfeb17c667, float arg1_mc16f99bfeb17c667) {
         return new Tool.Rule(arg0_mc16f99bfeb17c667, Optional.of(arg1_mc16f99bfeb17c667), Optional.empty());
      }

      public static Tool.Rule deniesDrops(HolderSet<Block> arg0_m29838224698172ed) {
         return new Tool.Rule(arg0_m29838224698172ed, Optional.empty(), Optional.of(false));
      }
   }
}
