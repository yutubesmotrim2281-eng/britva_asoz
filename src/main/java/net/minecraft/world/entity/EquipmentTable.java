package net.minecraft.world.entity;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public record EquipmentTable(ResourceKey<LootTable> lootTable, Map<EquipmentSlot, Float> slotDropChances) {
   public static final Codec<Map<EquipmentSlot, Float>> DROP_CHANCES_CODEC = Codec.either(Codec.FLOAT, Codec.unboundedMap(EquipmentSlot.CODEC, Codec.FLOAT))
      .xmap(
         arg0_m8746e4f33d751659 -> arg0_m8746e4f33d751659.map(EquipmentTable::createForAllSlots, Function.identity()),
         arg0_mfb53e3c47008c288 -> {
            boolean local1_3_mfb53e3c47008c288 = arg0_mfb53e3c47008c288.values().stream().distinct().count() == 1L;
            boolean local2_4_mfb53e3c47008c288 = arg0_mfb53e3c47008c288.keySet().containsAll(EquipmentSlot.VALUES);
            return local1_3_mfb53e3c47008c288 && local2_4_mfb53e3c47008c288
               ? Either.left(arg0_mfb53e3c47008c288.values().stream().findFirst().orElse(0.0F))
               : Either.right((Map<EquipmentSlot, Float>)arg0_mfb53e3c47008c288);
         }
      );
   public static final Codec<EquipmentTable> CODEC = RecordCodecBuilder.create(
      arg0_m7bb6abe9d9669849 -> arg0_m7bb6abe9d9669849.group(
            ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("loot_table").forGetter(EquipmentTable::lootTable),
            DROP_CHANCES_CODEC.optionalFieldOf("slot_drop_chances", Map.of()).forGetter(EquipmentTable::slotDropChances)
         )
         .apply(arg0_m7bb6abe9d9669849, EquipmentTable::new)
   );

   private static Map<EquipmentSlot, Float> createForAllSlots(List<EquipmentSlot> arg0_ma4a4514d1a9f3eb9, float arg1_ma4a4514d1a9f3eb9) {
      Map<EquipmentSlot, Float> local2_1_ma4a4514d1a9f3eb9 = Maps.newHashMap();

      for (EquipmentSlot local4_3_ma4a4514d1a9f3eb9 : arg0_ma4a4514d1a9f3eb9) {
         local2_1_ma4a4514d1a9f3eb9.put(local4_3_ma4a4514d1a9f3eb9, arg1_ma4a4514d1a9f3eb9);
      }

      return local2_1_ma4a4514d1a9f3eb9;
   }

   public EquipmentTable(ResourceKey<LootTable> arg0_m601418a601ee053d, float arg1_m601418a601ee053d) {
      this(arg0_m601418a601ee053d, createForAllSlots(arg1_m601418a601ee053d));
   }

   private static Map<EquipmentSlot, Float> createForAllSlots(float arg0_m6fec9a899f3f2beb) {
      return createForAllSlots(List.of(EquipmentSlot.values()), arg0_m6fec9a899f3f2beb);
   }
}
