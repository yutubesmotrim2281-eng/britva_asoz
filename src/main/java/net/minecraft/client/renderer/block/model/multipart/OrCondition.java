package net.minecraft.client.renderer.block.model.multipart;

import com.google.common.collect.Streams;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OrCondition implements Condition {
   public static final String TOKEN = "OR";
   private final Iterable<? extends Condition> conditions;

   public OrCondition(Iterable<? extends Condition> var1) {
      this.conditions = var1;
   }

   @Override
   public Predicate<BlockState> getPredicate(StateDefinition<Block, BlockState> var1) {
      return Util.anyOf(Streams.stream(this.conditions).map(var1x -> var1x.getPredicate(var1)).toList());
   }
}
