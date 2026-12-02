package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicateType;
import net.minecraft.world.level.levelgen.blockpredicates.StateTestingPredicate;

@Deprecated
public class SolidPredicate extends StateTestingPredicate {
   public static final MapCodec<net.minecraft.world.level.levelgen.blockpredicates.SolidPredicate> CODEC = RecordCodecBuilder.mapCodec(var0 -> stateTestingCodec(var0).apply(var0, net.minecraft.world.level.levelgen.blockpredicates.SolidPredicate::new));

   public SolidPredicate(Vec3i var1) {
      super(var1);
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.SOLID;
   }

   @Override
   protected boolean test(BlockState var1) {
      return var1.isSolid();
   }
}
