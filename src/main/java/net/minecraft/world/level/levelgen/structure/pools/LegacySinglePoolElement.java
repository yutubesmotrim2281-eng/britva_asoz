package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class LegacySinglePoolElement extends SinglePoolElement {
   public static final MapCodec<LegacySinglePoolElement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_maad6411d4ef6ab7c -> arg0_maad6411d4ef6ab7c.group(templateCodec(), processorsCodec(), projectionCodec(), overrideLiquidSettingsCodec())
         .apply(arg0_maad6411d4ef6ab7c, LegacySinglePoolElement::new)
   );

   @Override
   public StructurePoolElementType<?> getType() {
      return StructurePoolElementType.LEGACY;
   }

   protected LegacySinglePoolElement(
      Either<ResourceLocation, StructureTemplate> arg0_m61a426fdc1556853,
      Holder<StructureProcessorList> arg1_m61a426fdc1556853,
      StructureTemplatePool.Projection arg2_m61a426fdc1556853,
      Optional<LiquidSettings> arg3_m61a426fdc1556853
   ) {
      super(arg0_m61a426fdc1556853, arg1_m61a426fdc1556853, arg2_m61a426fdc1556853, arg3_m61a426fdc1556853);
   }

   @Override
   public String toString() {
      return "LegacySingle[" + this.template + "]";
   }

   @Override
   protected StructurePlaceSettings getSettings(
      Rotation arg0_m4bc72da149cfbf7b, BoundingBox arg1_m4bc72da149cfbf7b, LiquidSettings arg2_m4bc72da149cfbf7b, boolean arg3_m4bc72da149cfbf7b
   ) {
      StructurePlaceSettings local5_1_m4bc72da149cfbf7b = super.getSettings(
         arg0_m4bc72da149cfbf7b, arg1_m4bc72da149cfbf7b, arg2_m4bc72da149cfbf7b, arg3_m4bc72da149cfbf7b
      );
      local5_1_m4bc72da149cfbf7b.popProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
      local5_1_m4bc72da149cfbf7b.addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
      return local5_1_m4bc72da149cfbf7b;
   }
}
