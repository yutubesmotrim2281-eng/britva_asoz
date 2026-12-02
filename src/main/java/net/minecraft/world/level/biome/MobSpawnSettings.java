package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slf4j.Logger;

public class MobSpawnSettings {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float DEFAULT_CREATURE_SPAWN_PROBABILITY = 0.1F;
   public static final WeightedRandomList<MobSpawnSettings.SpawnerData> EMPTY_MOB_LIST = WeightedRandomList.create();
   public static final MobSpawnSettings EMPTY = new MobSpawnSettings.Builder().build();
   public static final MapCodec<MobSpawnSettings> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m84887987c174d7ff -> arg0_m84887987c174d7ff.group(
            Codec.floatRange(0.0F, 0.9999999F)
               .optionalFieldOf("creature_spawn_probability", 0.1F)
               .forGetter(arg0_m819da2ef376b7608 -> arg0_m819da2ef376b7608.creatureGenerationProbability),
            Codec.simpleMap(
                  MobCategory.CODEC,
                  WeightedRandomList.codec(MobSpawnSettings.SpawnerData.CODEC).promotePartial(Util.prefix("Spawn data: ", LOGGER::error)),
                  StringRepresentable.keys(MobCategory.values())
               )
               .fieldOf("spawners")
               .forGetter(arg0_m49a6d570b46ccbbb -> arg0_m49a6d570b46ccbbb.spawners),
            Codec.simpleMap(BuiltInRegistries.ENTITY_TYPE.byNameCodec(), MobSpawnSettings.MobSpawnCost.CODEC, BuiltInRegistries.ENTITY_TYPE)
               .fieldOf("spawn_costs")
               .forGetter(arg0_m892090e91847b09f -> arg0_m892090e91847b09f.mobSpawnCosts)
         )
         .apply(arg0_m84887987c174d7ff, MobSpawnSettings::new)
   );
   private final float creatureGenerationProbability;
   private final Map<MobCategory, WeightedRandomList<MobSpawnSettings.SpawnerData>> spawners;
   private final Map<EntityType<?>, MobSpawnSettings.MobSpawnCost> mobSpawnCosts;

   public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobs(MobCategory arg0_mbdd2f2625ae75684) {
      return this.spawners.getOrDefault(arg0_mbdd2f2625ae75684, EMPTY_MOB_LIST);
   }

   MobSpawnSettings(
      float arg0_mcf7e723bd4969e4b,
      Map<MobCategory, WeightedRandomList<MobSpawnSettings.SpawnerData>> arg1_mcf7e723bd4969e4b,
      Map<EntityType<?>, MobSpawnSettings.MobSpawnCost> arg2_mcf7e723bd4969e4b
   ) {
      this.creatureGenerationProbability = arg0_mcf7e723bd4969e4b;
      this.spawners = ImmutableMap.copyOf(arg1_mcf7e723bd4969e4b);
      this.mobSpawnCosts = ImmutableMap.copyOf(arg2_mcf7e723bd4969e4b);
   }

   @Nullable
   public MobSpawnSettings.MobSpawnCost getMobSpawnCost(EntityType<?> arg0_mf58f623a03a94216) {
      return this.mobSpawnCosts.get(arg0_mf58f623a03a94216);
   }

   public float getCreatureProbability() {
      return this.creatureGenerationProbability;
   }

   public static class Builder {
      private final Map<MobCategory, List<MobSpawnSettings.SpawnerData>> spawners = Stream.of(MobCategory.values())
         .collect(ImmutableMap.toImmutableMap(arg0_m6d995a517828aaad -> (MobCategory)arg0_m6d995a517828aaad, arg0_m32d2b80031715ac6 -> Lists.newArrayList()));
      private final Map<EntityType<?>, MobSpawnSettings.MobSpawnCost> mobSpawnCosts = Maps.newLinkedHashMap();
      private float creatureGenerationProbability = 0.1F;

      public MobSpawnSettings.Builder addSpawn(MobCategory arg0_me87daafc659b5b18, MobSpawnSettings.SpawnerData arg1_me87daafc659b5b18) {
         this.spawners.get(arg0_me87daafc659b5b18).add(arg1_me87daafc659b5b18);
         return this;
      }

      public MobSpawnSettings build() {
         return new MobSpawnSettings(
            this.creatureGenerationProbability,
            this.spawners
               .entrySet()
               .stream()
               .collect(ImmutableMap.toImmutableMap(Entry::getKey, arg0_maf5c7af7a2ae34d5 -> WeightedRandomList.create(arg0_maf5c7af7a2ae34d5.getValue()))),
            ImmutableMap.copyOf(this.mobSpawnCosts)
         );
      }

      public MobSpawnSettings.Builder addMobCharge(EntityType<?> arg0_m273abe7c4c3f42e5, double arg1_m273abe7c4c3f42e5, double arg2_m273abe7c4c3f42e5) {
         this.mobSpawnCosts.put(arg0_m273abe7c4c3f42e5, new MobSpawnSettings.MobSpawnCost(arg2_m273abe7c4c3f42e5, arg1_m273abe7c4c3f42e5));
         return this;
      }

      public MobSpawnSettings.Builder creatureGenerationProbability(float arg0_m71cfb2e925f9cfb1) {
         this.creatureGenerationProbability = arg0_m71cfb2e925f9cfb1;
         return this;
      }
   }

   public record MobSpawnCost(double energyBudget, double charge) {
      public static final Codec<MobSpawnSettings.MobSpawnCost> CODEC = RecordCodecBuilder.create(
         arg0_m61bac63e9e96efb7 -> arg0_m61bac63e9e96efb7.group(
               Codec.DOUBLE.fieldOf("energy_budget").forGetter(arg0_m776d3ae1d4f3092c -> arg0_m776d3ae1d4f3092c.energyBudget),
               Codec.DOUBLE.fieldOf("charge").forGetter(arg0_mc877e3652c6118dd -> arg0_mc877e3652c6118dd.charge)
            )
            .apply(arg0_m61bac63e9e96efb7, MobSpawnSettings.MobSpawnCost::new)
      );
   }

   public static class SpawnerData extends WeightedEntry.IntrusiveBase {
      public static final Codec<MobSpawnSettings.SpawnerData> CODEC = RecordCodecBuilder.<MobSpawnSettings.SpawnerData>create(
            arg0_m0b410cd627eb7a94 -> arg0_m0b410cd627eb7a94.group(
                  BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(arg0_m3ef8bc08ac97a228 -> arg0_m3ef8bc08ac97a228.type),
                  Weight.CODEC.fieldOf("weight").forGetter(WeightedEntry.IntrusiveBase::getWeight),
                  ExtraCodecs.POSITIVE_INT.fieldOf("minCount").forGetter(arg0_mea9a3beaaa8855e5 -> arg0_mea9a3beaaa8855e5.minCount),
                  ExtraCodecs.POSITIVE_INT.fieldOf("maxCount").forGetter(arg0_ma6204892b11e315a -> arg0_ma6204892b11e315a.maxCount)
               )
               .apply(arg0_m0b410cd627eb7a94, MobSpawnSettings.SpawnerData::new)
         )
         .validate(
            arg0_m30ead373b0f75d29 -> arg0_m30ead373b0f75d29.minCount > arg0_m30ead373b0f75d29.maxCount
               ? DataResult.error(() -> "minCount needs to be smaller or equal to maxCount")
               : DataResult.success(arg0_m30ead373b0f75d29)
         );
      public final EntityType<?> type;
      public final int minCount;
      public final int maxCount;

      public SpawnerData(EntityType<?> arg0_m6b79251a3fbdbe7c, Weight arg1_m6b79251a3fbdbe7c, int arg2_m6b79251a3fbdbe7c, int arg3_m6b79251a3fbdbe7c) {
         super(arg1_m6b79251a3fbdbe7c);
         this.type = arg0_m6b79251a3fbdbe7c.getCategory() == MobCategory.MISC ? EntityType.PIG : arg0_m6b79251a3fbdbe7c;
         this.minCount = arg2_m6b79251a3fbdbe7c;
         this.maxCount = arg3_m6b79251a3fbdbe7c;
      }

      public SpawnerData(EntityType<?> arg0_mb505156ed606535e, int arg1_mb505156ed606535e, int arg2_mb505156ed606535e, int arg3_mb505156ed606535e) {
         this(arg0_mb505156ed606535e, Weight.of(arg1_mb505156ed606535e), arg2_mb505156ed606535e, arg3_mb505156ed606535e);
      }

      @Override
      public String toString() {
         return EntityType.getKey(this.type) + "*(" + this.minCount + "-" + this.maxCount + "):" + this.getWeight();
      }
   }
}
