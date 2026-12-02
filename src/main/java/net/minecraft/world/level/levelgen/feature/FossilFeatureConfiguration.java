package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

public class FossilFeatureConfiguration implements FeatureConfiguration {
   public static final Codec<FossilFeatureConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m2605c60b2ff860d4 -> arg0_m2605c60b2ff860d4.group(
            ResourceLocation.CODEC.listOf().fieldOf("fossil_structures").forGetter(arg0_md68e38a5c2231f76 -> arg0_md68e38a5c2231f76.fossilStructures),
            ResourceLocation.CODEC.listOf().fieldOf("overlay_structures").forGetter(arg0_mbc49e4a381b7a8b4 -> arg0_mbc49e4a381b7a8b4.overlayStructures),
            StructureProcessorType.LIST_CODEC.fieldOf("fossil_processors").forGetter(arg0_me120997d75d9d354 -> arg0_me120997d75d9d354.fossilProcessors),
            StructureProcessorType.LIST_CODEC.fieldOf("overlay_processors").forGetter(arg0_m69bdc10903129479 -> arg0_m69bdc10903129479.overlayProcessors),
            Codec.intRange(0, 7).fieldOf("max_empty_corners_allowed").forGetter(arg0_m8b2e8b98e13b6352 -> arg0_m8b2e8b98e13b6352.maxEmptyCornersAllowed)
         )
         .apply(arg0_m2605c60b2ff860d4, FossilFeatureConfiguration::new)
   );
   public final List<ResourceLocation> fossilStructures;
   public final List<ResourceLocation> overlayStructures;
   public final Holder<StructureProcessorList> fossilProcessors;
   public final Holder<StructureProcessorList> overlayProcessors;
   public final int maxEmptyCornersAllowed;

   public FossilFeatureConfiguration(
      List<ResourceLocation> arg0_mb668da1b36461e58,
      List<ResourceLocation> arg1_mb668da1b36461e58,
      Holder<StructureProcessorList> arg2_mb668da1b36461e58,
      Holder<StructureProcessorList> arg3_mb668da1b36461e58,
      int arg4_mb668da1b36461e58
   ) {
      if (arg0_mb668da1b36461e58.isEmpty()) {
         throw new IllegalArgumentException("Fossil structure lists need at least one entry");
      }

      if (arg0_mb668da1b36461e58.size() != arg1_mb668da1b36461e58.size()) {
         throw new IllegalArgumentException("Fossil structure lists must be equal lengths");
      }

      this.fossilStructures = arg0_mb668da1b36461e58;
      this.overlayStructures = arg1_mb668da1b36461e58;
      this.fossilProcessors = arg2_mb668da1b36461e58;
      this.overlayProcessors = arg3_mb668da1b36461e58;
      this.maxEmptyCornersAllowed = arg4_mb668da1b36461e58;
   }
}
