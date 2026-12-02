package net.minecraft.world.level.levelgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

public record StructureSet(List<StructureSet.StructureSelectionEntry> structures, StructurePlacement placement) {
   public static final Codec<StructureSet> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_ma914cc6e3353b67c -> arg0_ma914cc6e3353b67c.group(
            StructureSet.StructureSelectionEntry.CODEC.listOf().fieldOf("structures").forGetter(StructureSet::structures),
            StructurePlacement.CODEC.fieldOf("placement").forGetter(StructureSet::placement)
         )
         .apply(arg0_ma914cc6e3353b67c, StructureSet::new)
   );
   public static final Codec<Holder<StructureSet>> CODEC = RegistryFileCodec.create(Registries.STRUCTURE_SET, DIRECT_CODEC);

   public static StructureSet.StructureSelectionEntry entry(Holder<Structure> arg0_m1b827ece40a2a4bb) {
      return new StructureSet.StructureSelectionEntry(arg0_m1b827ece40a2a4bb, 1);
   }

   public static StructureSet.StructureSelectionEntry entry(Holder<Structure> arg0_m1f0b943d10226404, int arg1_m1f0b943d10226404) {
      return new StructureSet.StructureSelectionEntry(arg0_m1f0b943d10226404, arg1_m1f0b943d10226404);
   }

   public StructureSet(Holder<Structure> arg0_m2d235514ce0b5bdb, StructurePlacement arg1_m2d235514ce0b5bdb) {
      this(List.of(new StructureSet.StructureSelectionEntry(arg0_m2d235514ce0b5bdb, 1)), arg1_m2d235514ce0b5bdb);
   }

   public record StructureSelectionEntry(Holder<Structure> structure, int weight) {
      public static final Codec<StructureSet.StructureSelectionEntry> CODEC = RecordCodecBuilder.create(
         arg0_m41938eb64a3c2e55 -> arg0_m41938eb64a3c2e55.group(
               Structure.CODEC.fieldOf("structure").forGetter(StructureSet.StructureSelectionEntry::structure),
               ExtraCodecs.POSITIVE_INT.fieldOf("weight").forGetter(StructureSet.StructureSelectionEntry::weight)
            )
            .apply(arg0_m41938eb64a3c2e55, StructureSet.StructureSelectionEntry::new)
      );
   }
}
