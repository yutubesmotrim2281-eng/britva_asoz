package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.GravityProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.apache.commons.lang3.mutable.MutableObject;

public class StructureTemplatePool {
   private static final int SIZE_UNSET = Integer.MIN_VALUE;
   private static final MutableObject<Codec<Holder<StructureTemplatePool>>> CODEC_REFERENCE = new MutableObject<>();
   public static final Codec<StructureTemplatePool> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_m9ed704b3c7e5a94d -> arg0_m9ed704b3c7e5a94d.group(
            Codec.lazyInitialized(CODEC_REFERENCE::getValue).fieldOf("fallback").forGetter(StructureTemplatePool::getFallback),
            Codec.mapPair(StructurePoolElement.CODEC.fieldOf("element"), Codec.intRange(1, 150).fieldOf("weight"))
               .codec()
               .listOf()
               .fieldOf("elements")
               .forGetter(arg0_me40b6ed8ebbc8460 -> arg0_me40b6ed8ebbc8460.rawTemplates)
         )
         .apply(arg0_m9ed704b3c7e5a94d, StructureTemplatePool::new)
   );
   public static final Codec<Holder<StructureTemplatePool>> CODEC = Util.make(
      RegistryFileCodec.create(Registries.TEMPLATE_POOL, DIRECT_CODEC), CODEC_REFERENCE::setValue
   );
   private final List<Pair<StructurePoolElement, Integer>> rawTemplates;
   private final ObjectArrayList<StructurePoolElement> templates;
   private final Holder<StructureTemplatePool> fallback;
   private int maxSize = Integer.MIN_VALUE;

   public StructureTemplatePool(
      Holder<StructureTemplatePool> arg0_mb4f2f5a2f8664583,
      List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>> arg1_mb4f2f5a2f8664583,
      StructureTemplatePool.Projection arg2_mb4f2f5a2f8664583
   ) {
      this.rawTemplates = Lists.newArrayList();
      this.templates = new ObjectArrayList<>();

      for (Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer> local5_2_mb4f2f5a2f8664583 : arg1_mb4f2f5a2f8664583) {
         StructurePoolElement local6_3_mb4f2f5a2f8664583 = local5_2_mb4f2f5a2f8664583.getFirst().apply(arg2_mb4f2f5a2f8664583);
         this.rawTemplates.add(Pair.of(local6_3_mb4f2f5a2f8664583, local5_2_mb4f2f5a2f8664583.getSecond()));

         for (int local7_4_mb4f2f5a2f8664583 = 0; local7_4_mb4f2f5a2f8664583 < local5_2_mb4f2f5a2f8664583.getSecond(); local7_4_mb4f2f5a2f8664583++) {
            this.templates.add(local6_3_mb4f2f5a2f8664583);
         }
      }

      this.fallback = arg0_mb4f2f5a2f8664583;
   }

   public List<StructurePoolElement> getShuffledTemplates(RandomSource arg0_mb92ff6d570d3b8ac) {
      return Util.shuffledCopy(this.templates, arg0_mb92ff6d570d3b8ac);
   }

   public int getMaxSize(StructureTemplateManager arg0_me6d25276f630a81d) {
      if (this.maxSize == Integer.MIN_VALUE) {
         this.maxSize = this.templates
            .stream()
            .filter(arg0_m4b8d94a3e66a60dc -> arg0_m4b8d94a3e66a60dc != EmptyPoolElement.INSTANCE)
            .mapToInt(arg1_m881cda0bc8d626e0 -> arg1_m881cda0bc8d626e0.getBoundingBox(arg0_me6d25276f630a81d, BlockPos.ZERO, Rotation.NONE).getYSpan())
            .max()
            .orElse(0);
      }

      return this.maxSize;
   }

   public Holder<StructureTemplatePool> getFallback() {
      return this.fallback;
   }

   public StructureTemplatePool(Holder<StructureTemplatePool> arg0_m0e0f1fe8bf34e827, List<Pair<StructurePoolElement, Integer>> arg1_m0e0f1fe8bf34e827) {
      this.rawTemplates = arg1_m0e0f1fe8bf34e827;
      this.templates = new ObjectArrayList<>();

      for (Pair<StructurePoolElement, Integer> local4_2_m0e0f1fe8bf34e827 : arg1_m0e0f1fe8bf34e827) {
         StructurePoolElement local5_3_m0e0f1fe8bf34e827 = local4_2_m0e0f1fe8bf34e827.getFirst();

         for (int local6_4_m0e0f1fe8bf34e827 = 0; local6_4_m0e0f1fe8bf34e827 < local4_2_m0e0f1fe8bf34e827.getSecond(); local6_4_m0e0f1fe8bf34e827++) {
            this.templates.add(local5_3_m0e0f1fe8bf34e827);
         }
      }

      this.fallback = arg0_m0e0f1fe8bf34e827;
   }

   public int size() {
      return this.templates.size();
   }

   public StructurePoolElement getRandomTemplate(RandomSource arg0_m931bee68454c79d0) {
      return this.templates.isEmpty() ? EmptyPoolElement.INSTANCE : this.templates.get(arg0_m931bee68454c79d0.nextInt(this.templates.size()));
   }

   public enum Projection implements StringRepresentable {
      TERRAIN_MATCHING("terrain_matching", ImmutableList.of(new GravityProcessor(Heightmap.Types.WORLD_SURFACE_WG, -1))),
      RIGID("rigid", ImmutableList.of());

      public static final StringRepresentable.EnumCodec<StructureTemplatePool.Projection> CODEC = StringRepresentable.fromEnum(
         StructureTemplatePool.Projection::values
      );
      private final String name;
      private final ImmutableList<StructureProcessor> processors;

      Projection(String var3, ImmutableList<StructureProcessor> var4) {
         this.name = var3;
         this.processors = var4;
      }

      public String getName() {
         return this.name;
      }

      public static StructureTemplatePool.Projection byName(String var0) {
         return CODEC.byName(var0);
      }

      public ImmutableList<StructureProcessor> getProcessors() {
         return this.processors;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
