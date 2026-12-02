package net.minecraft.world.level.block.entity.trialspawner;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

public record TrialSpawnerConfig(
   int spawnRange,
   float totalMobs,
   float simultaneousMobs,
   float totalMobsAddedPerPlayer,
   float simultaneousMobsAddedPerPlayer,
   int ticksBetweenSpawn,
   SimpleWeightedRandomList<SpawnData> spawnPotentialsDefinition,
   SimpleWeightedRandomList<ResourceKey<LootTable>> lootTablesToEject,
   ResourceKey<LootTable> itemsToDropWhenOminous
) {
   public static final TrialSpawnerConfig DEFAULT = builder().build();
   public static final Codec<TrialSpawnerConfig> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_mee585abe136575b8 -> arg0_mee585abe136575b8.group(
            Codec.intRange(1, 128).optionalFieldOf("spawn_range", DEFAULT.spawnRange).forGetter(TrialSpawnerConfig::spawnRange),
            Codec.floatRange(0.0F, Float.MAX_VALUE).optionalFieldOf("total_mobs", DEFAULT.totalMobs).forGetter(TrialSpawnerConfig::totalMobs),
            Codec.floatRange(0.0F, Float.MAX_VALUE)
               .optionalFieldOf("simultaneous_mobs", DEFAULT.simultaneousMobs)
               .forGetter(TrialSpawnerConfig::simultaneousMobs),
            Codec.floatRange(0.0F, Float.MAX_VALUE)
               .optionalFieldOf("total_mobs_added_per_player", DEFAULT.totalMobsAddedPerPlayer)
               .forGetter(TrialSpawnerConfig::totalMobsAddedPerPlayer),
            Codec.floatRange(0.0F, Float.MAX_VALUE)
               .optionalFieldOf("simultaneous_mobs_added_per_player", DEFAULT.simultaneousMobsAddedPerPlayer)
               .forGetter(TrialSpawnerConfig::simultaneousMobsAddedPerPlayer),
            Codec.intRange(0, Integer.MAX_VALUE)
               .optionalFieldOf("ticks_between_spawn", DEFAULT.ticksBetweenSpawn)
               .forGetter(TrialSpawnerConfig::ticksBetweenSpawn),
            SpawnData.LIST_CODEC.optionalFieldOf("spawn_potentials", SimpleWeightedRandomList.empty()).forGetter(TrialSpawnerConfig::spawnPotentialsDefinition),
            SimpleWeightedRandomList.wrappedCodecAllowingEmpty(ResourceKey.codec(Registries.LOOT_TABLE))
               .optionalFieldOf("loot_tables_to_eject", DEFAULT.lootTablesToEject)
               .forGetter(TrialSpawnerConfig::lootTablesToEject),
            ResourceKey.codec(Registries.LOOT_TABLE)
               .optionalFieldOf("items_to_drop_when_ominous", DEFAULT.itemsToDropWhenOminous)
               .forGetter(TrialSpawnerConfig::itemsToDropWhenOminous)
         )
         .apply(arg0_mee585abe136575b8, TrialSpawnerConfig::new)
   );
   public static final Codec<Holder<TrialSpawnerConfig>> CODEC = RegistryFileCodec.create(Registries.TRIAL_SPAWNER_CONFIG, DIRECT_CODEC);

   public static TrialSpawnerConfig.Builder builder() {
      return new TrialSpawnerConfig.Builder();
   }

   public long ticksBetweenItemSpawners() {
      return 160L;
   }

   public TrialSpawnerConfig withSpawning(EntityType<?> arg0_m105d03297f374456) {
      CompoundTag local2_1_m105d03297f374456 = new CompoundTag();
      local2_1_m105d03297f374456.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(arg0_m105d03297f374456).toString());
      SpawnData local3_2_m105d03297f374456 = new SpawnData(local2_1_m105d03297f374456, Optional.empty(), Optional.empty());
      return new TrialSpawnerConfig(
         this.spawnRange,
         this.totalMobs,
         this.simultaneousMobs,
         this.totalMobsAddedPerPlayer,
         this.simultaneousMobsAddedPerPlayer,
         this.ticksBetweenSpawn,
         SimpleWeightedRandomList.single(local3_2_m105d03297f374456),
         this.lootTablesToEject,
         this.itemsToDropWhenOminous
      );
   }

   public int calculateTargetTotalMobs(int arg0_m0f0022b7ac03bd35) {
      return (int)Math.floor(this.totalMobs + this.totalMobsAddedPerPlayer * arg0_m0f0022b7ac03bd35);
   }

   public int calculateTargetSimultaneousMobs(int arg0_m3ec47f1eb951af8b) {
      return (int)Math.floor(this.simultaneousMobs + this.simultaneousMobsAddedPerPlayer * arg0_m3ec47f1eb951af8b);
   }

   public static class Builder {
      private int spawnRange = 4;
      private float totalMobs = 6.0F;
      private float simultaneousMobs = 2.0F;
      private float totalMobsAddedPerPlayer = 2.0F;
      private float simultaneousMobsAddedPerPlayer = 1.0F;
      private int ticksBetweenSpawn = 40;
      private SimpleWeightedRandomList<SpawnData> spawnPotentialsDefinition = SimpleWeightedRandomList.empty();
      private SimpleWeightedRandomList<ResourceKey<LootTable>> lootTablesToEject = SimpleWeightedRandomList.<ResourceKey<LootTable>>builder()
         .add(BuiltInLootTables.SPAWNER_TRIAL_CHAMBER_CONSUMABLES)
         .add(BuiltInLootTables.SPAWNER_TRIAL_CHAMBER_KEY)
         .build();
      private ResourceKey<LootTable> itemsToDropWhenOminous = BuiltInLootTables.SPAWNER_TRIAL_ITEMS_TO_DROP_WHEN_OMINOUS;

      public TrialSpawnerConfig.Builder simultaneousMobs(float arg0_m351e89d5b5f6b8a6) {
         this.simultaneousMobs = arg0_m351e89d5b5f6b8a6;
         return this;
      }

      public TrialSpawnerConfig.Builder lootTablesToEject(SimpleWeightedRandomList<ResourceKey<LootTable>> arg0_m1aec7d6fc1b44758) {
         this.lootTablesToEject = arg0_m1aec7d6fc1b44758;
         return this;
      }

      public TrialSpawnerConfig.Builder spawnPotentialsDefinition(SimpleWeightedRandomList<SpawnData> arg0_m75219bcdb08db047) {
         this.spawnPotentialsDefinition = arg0_m75219bcdb08db047;
         return this;
      }

      public TrialSpawnerConfig.Builder simultaneousMobsAddedPerPlayer(float arg0_m6bff283a5abca96f) {
         this.simultaneousMobsAddedPerPlayer = arg0_m6bff283a5abca96f;
         return this;
      }

      public TrialSpawnerConfig.Builder totalMobs(float arg0_m1c202ef29f9bd707) {
         this.totalMobs = arg0_m1c202ef29f9bd707;
         return this;
      }

      public TrialSpawnerConfig.Builder totalMobsAddedPerPlayer(float arg0_m39c64d06390525f0) {
         this.totalMobsAddedPerPlayer = arg0_m39c64d06390525f0;
         return this;
      }

      public TrialSpawnerConfig.Builder spawnRange(int arg0_m75cd4aa3f37e08ea) {
         this.spawnRange = arg0_m75cd4aa3f37e08ea;
         return this;
      }

      public TrialSpawnerConfig.Builder itemsToDropWhenOminous(ResourceKey<LootTable> arg0_md7317a68226a7c03) {
         this.itemsToDropWhenOminous = arg0_md7317a68226a7c03;
         return this;
      }

      public TrialSpawnerConfig build() {
         return new TrialSpawnerConfig(
            this.spawnRange,
            this.totalMobs,
            this.simultaneousMobs,
            this.totalMobsAddedPerPlayer,
            this.simultaneousMobsAddedPerPlayer,
            this.ticksBetweenSpawn,
            this.spawnPotentialsDefinition,
            this.lootTablesToEject,
            this.itemsToDropWhenOminous
         );
      }

      public TrialSpawnerConfig.Builder ticksBetweenSpawn(int arg0_mdeccd33003b759dd) {
         this.ticksBetweenSpawn = arg0_mdeccd33003b759dd;
         return this;
      }
   }
}
