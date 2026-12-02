package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public record SeededContainerLoot(ResourceKey<LootTable> lootTable, long seed) {
   public static final Codec<SeededContainerLoot> CODEC = RecordCodecBuilder.create(
      arg0_m8869aed51e745c5f -> arg0_m8869aed51e745c5f.group(
            ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("loot_table").forGetter(SeededContainerLoot::lootTable),
            Codec.LONG.optionalFieldOf("seed", 0L).forGetter(SeededContainerLoot::seed)
         )
         .apply(arg0_m8869aed51e745c5f, SeededContainerLoot::new)
   );
}
