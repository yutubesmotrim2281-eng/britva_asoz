package net.minecraft.world.entity.ai.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;

public class LongJumpToPreferredBlock<E extends Mob> extends LongJumpToRandomPos<E> {
   private final TagKey<Block> preferredBlockTag;
   private final float preferredBlocksChance;
   private final List<LongJumpToRandomPos.PossibleJump> notPrefferedJumpCandidates = new ArrayList<>();
   private boolean currentlyWantingPreferredOnes;

   public LongJumpToPreferredBlock(
      UniformInt arg0_md028d2c986c2d516,
      int arg1_md028d2c986c2d516,
      int arg2_md028d2c986c2d516,
      float arg3_md028d2c986c2d516,
      Function<E, SoundEvent> arg4_md028d2c986c2d516,
      TagKey<Block> arg5_md028d2c986c2d516,
      float arg6_md028d2c986c2d516,
      BiPredicate<E, BlockPos> arg7_md028d2c986c2d516
   ) {
      super(arg0_md028d2c986c2d516, arg1_md028d2c986c2d516, arg2_md028d2c986c2d516, arg3_md028d2c986c2d516, arg4_md028d2c986c2d516, arg7_md028d2c986c2d516);
      this.preferredBlockTag = arg5_md028d2c986c2d516;
      this.preferredBlocksChance = arg6_md028d2c986c2d516;
   }

   @Override
   protected void start(ServerLevel arg0_m79d0e58629c747df, E arg1_m79d0e58629c747df, long arg2_m79d0e58629c747df) {
      super.start(arg0_m79d0e58629c747df, arg1_m79d0e58629c747df, arg2_m79d0e58629c747df);
      this.notPrefferedJumpCandidates.clear();
      this.currentlyWantingPreferredOnes = arg1_m79d0e58629c747df.getRandom().nextFloat() < this.preferredBlocksChance;
   }

   @Override
   protected Optional<LongJumpToRandomPos.PossibleJump> getJumpCandidate(ServerLevel arg0_mcb59c2545ba7edc0) {
      if (!this.currentlyWantingPreferredOnes) {
         return super.getJumpCandidate(arg0_mcb59c2545ba7edc0);
      }

      BlockPos.MutableBlockPos local2_2_mcb59c2545ba7edc0 = new BlockPos.MutableBlockPos();

      while (!this.jumpCandidates.isEmpty()) {
         Optional<LongJumpToRandomPos.PossibleJump> local3_3_mcb59c2545ba7edc0 = super.getJumpCandidate(arg0_mcb59c2545ba7edc0);
         if (local3_3_mcb59c2545ba7edc0.isPresent()) {
            LongJumpToRandomPos.PossibleJump local4_4_mcb59c2545ba7edc0 = local3_3_mcb59c2545ba7edc0.get();
            if (arg0_mcb59c2545ba7edc0.getBlockState(local2_2_mcb59c2545ba7edc0.setWithOffset(local4_4_mcb59c2545ba7edc0.getJumpTarget(), Direction.DOWN))
               .is(this.preferredBlockTag)) {
               return local3_3_mcb59c2545ba7edc0;
            }

            this.notPrefferedJumpCandidates.add(local4_4_mcb59c2545ba7edc0);
         }
      }

      return !this.notPrefferedJumpCandidates.isEmpty() ? Optional.of(this.notPrefferedJumpCandidates.remove(0)) : Optional.empty();
   }
}
