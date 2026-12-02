package net.minecraft.world.level.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.file.Path;
import java.util.Optional;
import java.util.OptionalLong;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public record DimensionType(
   OptionalLong fixedTime,
   boolean hasSkyLight,
   boolean hasCeiling,
   boolean ultraWarm,
   boolean natural,
   double coordinateScale,
   boolean bedWorks,
   boolean respawnAnchorWorks,
   int minY,
   int height,
   int logicalHeight,
   TagKey<Block> infiniburn,
   ResourceLocation effectsLocation,
   float ambientLight,
   DimensionType.MonsterSettings monsterSettings
) {
   public static final int BITS_FOR_Y = BlockPos.PACKED_Y_LENGTH;
   public static final int MIN_HEIGHT = 16;
   public static final int Y_SIZE = (1 << BITS_FOR_Y) - 32;
   public static final int MAX_Y = (Y_SIZE >> 1) - 1;
   public static final int MIN_Y = MAX_Y - Y_SIZE + 1;
   public static final int WAY_ABOVE_MAX_Y = MAX_Y << 4;
   public static final int WAY_BELOW_MIN_Y = MIN_Y << 4;
   public static final Codec<DimensionType> DIRECT_CODEC = ExtraCodecs.catchDecoderException(
      RecordCodecBuilder.create(
         arg0_m7caaabb161df8f89 -> arg0_m7caaabb161df8f89.group(
               ExtraCodecs.asOptionalLong(Codec.LONG.lenientOptionalFieldOf("fixed_time")).forGetter(DimensionType::fixedTime),
               Codec.BOOL.fieldOf("has_skylight").forGetter(DimensionType::hasSkyLight),
               Codec.BOOL.fieldOf("has_ceiling").forGetter(DimensionType::hasCeiling),
               Codec.BOOL.fieldOf("ultrawarm").forGetter(DimensionType::ultraWarm),
               Codec.BOOL.fieldOf("natural").forGetter(DimensionType::natural),
               Codec.doubleRange(1.0E-5F, 3.0E7).fieldOf("coordinate_scale").forGetter(DimensionType::coordinateScale),
               Codec.BOOL.fieldOf("bed_works").forGetter(DimensionType::bedWorks),
               Codec.BOOL.fieldOf("respawn_anchor_works").forGetter(DimensionType::respawnAnchorWorks),
               Codec.intRange(MIN_Y, MAX_Y).fieldOf("min_y").forGetter(DimensionType::minY),
               Codec.intRange(16, Y_SIZE).fieldOf("height").forGetter(DimensionType::height),
               Codec.intRange(0, Y_SIZE).fieldOf("logical_height").forGetter(DimensionType::logicalHeight),
               TagKey.hashedCodec(Registries.BLOCK).fieldOf("infiniburn").forGetter(DimensionType::infiniburn),
               ResourceLocation.CODEC.fieldOf("effects").orElse(BuiltinDimensionTypes.OVERWORLD_EFFECTS).forGetter(DimensionType::effectsLocation),
               Codec.FLOAT.fieldOf("ambient_light").forGetter(DimensionType::ambientLight),
               DimensionType.MonsterSettings.CODEC.forGetter(DimensionType::monsterSettings)
            )
            .apply(arg0_m7caaabb161df8f89, DimensionType::new)
      )
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, Holder<DimensionType>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.DIMENSION_TYPE);
   public static final int MOON_PHASES = 8;
   public static final float[] MOON_BRIGHTNESS_PER_PHASE = new float[]{1.0F, 0.75F, 0.5F, 0.25F, 0.0F, 0.25F, 0.5F, 0.75F};
   public static final Codec<Holder<DimensionType>> CODEC = RegistryFileCodec.create(Registries.DIMENSION_TYPE, DIRECT_CODEC);

   public boolean piglinSafe() {
      return this.monsterSettings.piglinSafe();
   }

   public boolean hasRaids() {
      return this.monsterSettings.hasRaids();
   }

   public float timeOfDay(long arg0_m26d6daf5516739db) {
      double local3_1_m26d6daf5516739db = Mth.frac(this.fixedTime.orElse(arg0_m26d6daf5516739db) / 24000.0 - 0.25);
      double local5_2_m26d6daf5516739db = 0.5 - Math.cos(local3_1_m26d6daf5516739db * Math.PI) / 2.0;
      return (float)(local3_1_m26d6daf5516739db * 2.0 + local5_2_m26d6daf5516739db) / 3.0F;
   }

   public static Path getStorageFolder(ResourceKey<Level> arg0_m8320baf984f2797b, Path arg1_m8320baf984f2797b) {
      if (arg0_m8320baf984f2797b == Level.OVERWORLD) {
         return arg1_m8320baf984f2797b;
      } else if (arg0_m8320baf984f2797b == Level.END) {
         return arg1_m8320baf984f2797b.resolve("DIM1");
      } else {
         return arg0_m8320baf984f2797b == Level.NETHER
            ? arg1_m8320baf984f2797b.resolve("DIM-1")
            : arg1_m8320baf984f2797b.resolve("dimensions")
               .resolve(arg0_m8320baf984f2797b.location().getNamespace())
               .resolve(arg0_m8320baf984f2797b.location().getPath());
      }
   }

   public DimensionType {
      if (height < 16) {
         throw new IllegalStateException("height has to be at least 16");
      }

      if (minY + height > MAX_Y + 1) {
         throw new IllegalStateException("min_y + height cannot be higher than: " + (MAX_Y + 1));
      }

      if (logicalHeight > height) {
         throw new IllegalStateException("logical_height cannot be higher than height");
      }

      if (height % 16 != 0) {
         throw new IllegalStateException("height has to be multiple of 16");
      }

      if (minY % 16 != 0) {
         throw new IllegalStateException("min_y has to be a multiple of 16");
      }
   }

   @Deprecated
   public static DataResult<ResourceKey<Level>> parseLegacy(Dynamic<?> arg0_m1ee9242918f78fe9) {
      Optional<Number> local1_1_m1ee9242918f78fe9 = arg0_m1ee9242918f78fe9.asNumber().result();
      if (local1_1_m1ee9242918f78fe9.isPresent()) {
         int local2_2_m1ee9242918f78fe9 = local1_1_m1ee9242918f78fe9.get().intValue();
         if (local2_2_m1ee9242918f78fe9 == -1) {
            return DataResult.success(Level.NETHER);
         }

         if (local2_2_m1ee9242918f78fe9 == 0) {
            return DataResult.success(Level.OVERWORLD);
         }

         if (local2_2_m1ee9242918f78fe9 == 1) {
            return DataResult.success(Level.END);
         }
      }

      return Level.RESOURCE_KEY_CODEC.parse(arg0_m1ee9242918f78fe9);
   }

   public IntProvider monsterSpawnLightTest() {
      return this.monsterSettings.monsterSpawnLightTest();
   }

   public int monsterSpawnBlockLightLimit() {
      return this.monsterSettings.monsterSpawnBlockLightLimit();
   }

   public static double getTeleportationScale(DimensionType arg0_m2d3027647df3ab23, DimensionType arg1_m2d3027647df3ab23) {
      double local2_1_m2d3027647df3ab23 = arg0_m2d3027647df3ab23.coordinateScale();
      double local4_2_m2d3027647df3ab23 = arg1_m2d3027647df3ab23.coordinateScale();
      return local2_1_m2d3027647df3ab23 / local4_2_m2d3027647df3ab23;
   }

   public int moonPhase(long arg0_m0bcf1be69aab9667) {
      return (int)(arg0_m0bcf1be69aab9667 / 24000L % 8L + 8L) % 8;
   }

   public boolean hasFixedTime() {
      return this.fixedTime.isPresent();
   }

   public record MonsterSettings(boolean piglinSafe, boolean hasRaids, IntProvider monsterSpawnLightTest, int monsterSpawnBlockLightLimit) {
      public static final MapCodec<DimensionType.MonsterSettings> CODEC = RecordCodecBuilder.mapCodec(
         arg0_mb3fa794dc801ccc8 -> arg0_mb3fa794dc801ccc8.group(
               Codec.BOOL.fieldOf("piglin_safe").forGetter(DimensionType.MonsterSettings::piglinSafe),
               Codec.BOOL.fieldOf("has_raids").forGetter(DimensionType.MonsterSettings::hasRaids),
               IntProvider.codec(0, 15).fieldOf("monster_spawn_light_level").forGetter(DimensionType.MonsterSettings::monsterSpawnLightTest),
               Codec.intRange(0, 15).fieldOf("monster_spawn_block_light_limit").forGetter(DimensionType.MonsterSettings::monsterSpawnBlockLightLimit)
            )
            .apply(arg0_mb3fa794dc801ccc8, DimensionType.MonsterSettings::new)
      );
   }
}
