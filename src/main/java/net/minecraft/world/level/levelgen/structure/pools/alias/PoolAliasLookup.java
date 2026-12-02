package net.minecraft.world.level.levelgen.structure.pools.alias;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

@FunctionalInterface
public interface PoolAliasLookup {
   PoolAliasLookup EMPTY = arg0_mba480aa43a46937a -> arg0_mba480aa43a46937a;

   ResourceKey<StructureTemplatePool> lookup(ResourceKey<StructureTemplatePool> var1);

   static PoolAliasLookup create(List<PoolAliasBinding> arg0_m239d29a195508ba1, BlockPos arg1_m239d29a195508ba1, long arg2_m239d29a195508ba1) {
      if (arg0_m239d29a195508ba1.isEmpty()) {
         return EMPTY;
      }

      RandomSource local4_2_m239d29a195508ba1 = RandomSource.create(arg2_m239d29a195508ba1).forkPositional().at(arg1_m239d29a195508ba1);
      Builder<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> local5_3_m239d29a195508ba1 = ImmutableMap.builder();
      arg0_m239d29a195508ba1.forEach(
         arg2_madd42331e3ac4ccb -> arg2_madd42331e3ac4ccb.forEachResolved(local4_2_m239d29a195508ba1, local5_3_m239d29a195508ba1::put)
      );
      Map<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> local6_4_m239d29a195508ba1 = local5_3_m239d29a195508ba1.build();
      return arg1_m7ed59add29f5f6d2 -> Objects.requireNonNull(
         local6_4_m239d29a195508ba1.getOrDefault(arg1_m7ed59add29f5f6d2, arg1_m7ed59add29f5f6d2),
         () -> "alias " + arg1_m7ed59add29f5f6d2.location() + " was mapped to null value"
      );
   }
}
