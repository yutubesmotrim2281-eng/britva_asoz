package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.OptionalLong;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.StringUtils;

public class WorldOptions {
   public static final MapCodec<WorldOptions> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m3481a0d16fcf6d20 -> arg0_m3481a0d16fcf6d20.group(
            Codec.LONG.fieldOf("seed").stable().forGetter(WorldOptions::seed),
            Codec.BOOL.fieldOf("generate_features").orElse(true).stable().forGetter(WorldOptions::generateStructures),
            Codec.BOOL.fieldOf("bonus_chest").orElse(false).stable().forGetter(WorldOptions::generateBonusChest),
            Codec.STRING
               .lenientOptionalFieldOf("legacy_custom_options")
               .stable()
               .forGetter(arg0_m997b3e1c04bddc3b -> arg0_m997b3e1c04bddc3b.legacyCustomOptions)
         )
         .apply(arg0_m3481a0d16fcf6d20, arg0_m3481a0d16fcf6d20.stable(WorldOptions::new))
   );
   public static final WorldOptions DEMO_OPTIONS = new WorldOptions("North Carolina".hashCode(), true, true);
   private final long seed;
   private final boolean generateStructures;
   private final boolean generateBonusChest;
   private final Optional<String> legacyCustomOptions;

   public WorldOptions withSeed(OptionalLong arg0_mf9a3575bb1074b3a) {
      return new WorldOptions(arg0_mf9a3575bb1074b3a.orElse(randomSeed()), this.generateStructures, this.generateBonusChest, this.legacyCustomOptions);
   }

   private WorldOptions(long arg0_m0ac638684d20adcc, boolean arg1_m0ac638684d20adcc, boolean arg2_m0ac638684d20adcc, Optional<String> arg3_m0ac638684d20adcc) {
      this.seed = arg0_m0ac638684d20adcc;
      this.generateStructures = arg1_m0ac638684d20adcc;
      this.generateBonusChest = arg2_m0ac638684d20adcc;
      this.legacyCustomOptions = arg3_m0ac638684d20adcc;
   }

   public static WorldOptions defaultWithRandomSeed() {
      return new WorldOptions(randomSeed(), true, false);
   }

   public WorldOptions(long arg0_m952420a0de67a321, boolean arg1_m952420a0de67a321, boolean arg2_m952420a0de67a321) {
      this(arg0_m952420a0de67a321, arg1_m952420a0de67a321, arg2_m952420a0de67a321, Optional.empty());
   }

   public static long randomSeed() {
      return RandomSource.create().nextLong();
   }

   public static WorldOptions testWorldWithRandomSeed() {
      return new WorldOptions(randomSeed(), false, false);
   }

   public boolean isOldCustomizedWorld() {
      return this.legacyCustomOptions.isPresent();
   }

   public static OptionalLong parseSeed(String arg0_m1585699c8f89037c) {
      arg0_m1585699c8f89037c = arg0_m1585699c8f89037c.trim();
      if (StringUtils.isEmpty(arg0_m1585699c8f89037c)) {
         return OptionalLong.empty();
      }

      try {
         return OptionalLong.of(Long.parseLong(arg0_m1585699c8f89037c));
      } catch (NumberFormatException local1_4_m1585699c8f89037c) {
         return OptionalLong.of(arg0_m1585699c8f89037c.hashCode());
      }
   }

   public boolean generateStructures() {
      return this.generateStructures;
   }

   public boolean generateBonusChest() {
      return this.generateBonusChest;
   }

   public long seed() {
      return this.seed;
   }

   public WorldOptions withStructures(boolean arg0_m1ab7cfb8f196ff08) {
      return new WorldOptions(this.seed, arg0_m1ab7cfb8f196ff08, this.generateBonusChest, this.legacyCustomOptions);
   }

   public WorldOptions withBonusChest(boolean arg0_m6ef09249270449a9) {
      return new WorldOptions(this.seed, this.generateStructures, arg0_m6ef09249270449a9, this.legacyCustomOptions);
   }
}
