package net.minecraft.network.chat.contents;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

public record ScoreContents(Either<SelectorPattern, String> name, String objective) implements ComponentContents {
   public static final MapCodec<ScoreContents> INNER_CODEC = RecordCodecBuilder.mapCodec(
      arg0_made0c4ada0b7eb9c -> arg0_made0c4ada0b7eb9c.group(
            Codec.either(SelectorPattern.CODEC, Codec.STRING).fieldOf("name").forGetter(ScoreContents::name),
            Codec.STRING.fieldOf("objective").forGetter(ScoreContents::objective)
         )
         .apply(arg0_made0c4ada0b7eb9c, ScoreContents::new)
   );
   public static final MapCodec<ScoreContents> CODEC = INNER_CODEC.fieldOf("score");
   public static final ComponentContents.Type<ScoreContents> TYPE = new ComponentContents.Type<>(CODEC, "score");

   @Override
   public MutableComponent resolve(@Nullable CommandSourceStack arg0_m173b4fbf80e60cf6, @Nullable Entity arg1_m173b4fbf80e60cf6, int arg2_m173b4fbf80e60cf6) throws CommandSyntaxException {
      if (arg0_m173b4fbf80e60cf6 == null) {
         return Component.empty();
      }

      ScoreHolder local4_2_m173b4fbf80e60cf6 = this.findTargetName(arg0_m173b4fbf80e60cf6);
      ScoreHolder local5_5_m173b4fbf80e60cf6 = arg1_m173b4fbf80e60cf6 != null && local4_2_m173b4fbf80e60cf6.equals(ScoreHolder.WILDCARD)
         ? arg1_m173b4fbf80e60cf6
         : local4_2_m173b4fbf80e60cf6;
      return this.getScore(local5_5_m173b4fbf80e60cf6, arg0_m173b4fbf80e60cf6);
   }

   private ScoreHolder findTargetName(CommandSourceStack arg0_mfde74810878e9d8c) throws CommandSyntaxException {
      Optional<SelectorPattern> local2_1_mfde74810878e9d8c = this.name.left();
      if (local2_1_mfde74810878e9d8c.isPresent()) {
         List<? extends Entity> local3_2_mfde74810878e9d8c = local2_1_mfde74810878e9d8c.get().resolved().findEntities(arg0_mfde74810878e9d8c);
         if (!local3_2_mfde74810878e9d8c.isEmpty()) {
            if (local3_2_mfde74810878e9d8c.size() != 1) {
               throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.create();
            } else {
               return local3_2_mfde74810878e9d8c.getFirst();
            }
         } else {
            return ScoreHolder.forNameOnly(local2_1_mfde74810878e9d8c.get().pattern());
         }
      } else {
         return ScoreHolder.forNameOnly(this.name.right().orElseThrow());
      }
   }

   @Override
   public String toString() {
      return "score{name='" + this.name + "', objective='" + this.objective + "'}";
   }

   @Override
   public ComponentContents.Type<?> type() {
      return TYPE;
   }

   private MutableComponent getScore(ScoreHolder arg0_mca134f7952332741, CommandSourceStack arg1_mca134f7952332741) {
      MinecraftServer local3_1_mca134f7952332741 = arg1_mca134f7952332741.getServer();
      if (local3_1_mca134f7952332741 != null) {
         Scoreboard local4_2_mca134f7952332741 = local3_1_mca134f7952332741.getScoreboard();
         Objective local5_3_mca134f7952332741 = local4_2_mca134f7952332741.getObjective(this.objective);
         if (local5_3_mca134f7952332741 != null) {
            ReadOnlyScoreInfo local6_4_mca134f7952332741 = local4_2_mca134f7952332741.getPlayerScoreInfo(arg0_mca134f7952332741, local5_3_mca134f7952332741);
            if (local6_4_mca134f7952332741 != null) {
               return local6_4_mca134f7952332741.formatValue(local5_3_mca134f7952332741.numberFormatOrDefault(StyledFormat.NO_STYLE));
            }
         }
      }

      return Component.empty();
   }
}
