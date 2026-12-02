package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.score.ContextScoreboardNameProvider;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProvider;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProviders;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

public record ScoreboardValue(ScoreboardNameProvider target, String score, float scale) implements NumberProvider {
   public static final MapCodec<ScoreboardValue> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me8bda6faf7da1963 -> arg0_me8bda6faf7da1963.group(
            ScoreboardNameProviders.CODEC.fieldOf("target").forGetter(ScoreboardValue::target),
            Codec.STRING.fieldOf("score").forGetter(ScoreboardValue::score),
            Codec.FLOAT.fieldOf("scale").orElse(1.0F).forGetter(ScoreboardValue::scale)
         )
         .apply(arg0_me8bda6faf7da1963, ScoreboardValue::new)
   );

   public static ScoreboardValue fromScoreboard(LootContext.EntityTarget arg0_m24d0cf16a3d51a48, String arg1_m24d0cf16a3d51a48) {
      return fromScoreboard(arg0_m24d0cf16a3d51a48, arg1_m24d0cf16a3d51a48, 1.0F);
   }

   public static ScoreboardValue fromScoreboard(LootContext.EntityTarget arg0_m736111a187050cec, String arg1_m736111a187050cec, float arg2_m736111a187050cec) {
      return new ScoreboardValue(ContextScoreboardNameProvider.forTarget(arg0_m736111a187050cec), arg1_m736111a187050cec, arg2_m736111a187050cec);
   }

   @Override
   public float getFloat(LootContext arg0_m6e6786fce81746bb) {
      ScoreHolder local2_1_m6e6786fce81746bb = this.target.getScoreHolder(arg0_m6e6786fce81746bb);
      if (local2_1_m6e6786fce81746bb == null) {
         return 0.0F;
      }

      Scoreboard local3_3_m6e6786fce81746bb = arg0_m6e6786fce81746bb.getLevel().getScoreboard();
      Objective local4_4_m6e6786fce81746bb = local3_3_m6e6786fce81746bb.getObjective(this.score);
      if (local4_4_m6e6786fce81746bb == null) {
         return 0.0F;
      }

      ReadOnlyScoreInfo local5_6_m6e6786fce81746bb = local3_3_m6e6786fce81746bb.getPlayerScoreInfo(local2_1_m6e6786fce81746bb, local4_4_m6e6786fce81746bb);
      return local5_6_m6e6786fce81746bb == null ? 0.0F : local5_6_m6e6786fce81746bb.value() * this.scale;
   }

   @Override
   public LootNumberProviderType getType() {
      return NumberProviders.SCORE;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.target.getReferencedContextParams();
   }
}
