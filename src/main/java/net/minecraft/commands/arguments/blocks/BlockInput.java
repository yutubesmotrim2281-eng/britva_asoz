package net.minecraft.commands.arguments.blocks;

import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockInput implements Predicate<BlockInWorld> {
   private final BlockState state;
   private final Set<Property<?>> properties;
   @Nullable
   private final CompoundTag tag;

   public BlockInput(BlockState arg0_mb374a45045277e63, Set<Property<?>> arg1_mb374a45045277e63, @Nullable CompoundTag arg2_mb374a45045277e63) {
      this.state = arg0_mb374a45045277e63;
      this.properties = arg1_mb374a45045277e63;
      this.tag = arg2_mb374a45045277e63;
   }

   public BlockState getState() {
      return this.state;
   }

   private BlockState overwriteWithDefinedProperties(BlockState arg0_ma68cd8a8308bc08e) {
      if (arg0_ma68cd8a8308bc08e == this.state) {
         return arg0_ma68cd8a8308bc08e;
      }

      for (Property<?> local3_3_ma68cd8a8308bc08e : this.properties) {
         arg0_ma68cd8a8308bc08e = copyProperty(arg0_ma68cd8a8308bc08e, this.state, local3_3_ma68cd8a8308bc08e);
      }

      return arg0_ma68cd8a8308bc08e;
   }

   public Set<Property<?>> getDefinedProperties() {
      return this.properties;
   }

   public boolean test(ServerLevel arg0_m57e290701a040282, BlockPos arg1_m57e290701a040282) {
      return this.test(new BlockInWorld(arg0_m57e290701a040282, arg1_m57e290701a040282, false));
   }

   public boolean test(BlockInWorld arg0_mbf7da37a2046f04b) {
      BlockState local2_1_mbf7da37a2046f04b = arg0_mbf7da37a2046f04b.getState();
      if (!local2_1_mbf7da37a2046f04b.is(this.state.getBlock())) {
         return false;
      }

      for (Property<?> local4_4_mbf7da37a2046f04b : this.properties) {
         if (local2_1_mbf7da37a2046f04b.getValue(local4_4_mbf7da37a2046f04b) != this.state.getValue(local4_4_mbf7da37a2046f04b)) {
            return false;
         }
      }

      if (this.tag == null) {
         return true;
      }

      BlockEntity local3_8_mbf7da37a2046f04b = arg0_mbf7da37a2046f04b.getEntity();
      return local3_8_mbf7da37a2046f04b != null
         && NbtUtils.compareNbt(this.tag, local3_8_mbf7da37a2046f04b.saveWithFullMetadata(arg0_mbf7da37a2046f04b.getLevel().registryAccess()), true);
   }

   private static <T extends Comparable<T>> BlockState copyProperty(
      BlockState arg0_m5fa202a792f6c8cd, BlockState arg1_m5fa202a792f6c8cd, Property<T> arg2_m5fa202a792f6c8cd
   ) {
      return arg0_m5fa202a792f6c8cd.setValue(arg2_m5fa202a792f6c8cd, arg1_m5fa202a792f6c8cd.getValue(arg2_m5fa202a792f6c8cd));
   }

   public boolean place(ServerLevel arg0_m3843c26e2223e418, BlockPos arg1_m3843c26e2223e418, int arg2_m3843c26e2223e418) {
      BlockState local4_1_m3843c26e2223e418 = Block.updateFromNeighbourShapes(this.state, arg0_m3843c26e2223e418, arg1_m3843c26e2223e418);
      if (local4_1_m3843c26e2223e418.isAir()) {
         local4_1_m3843c26e2223e418 = this.state;
      }

      local4_1_m3843c26e2223e418 = this.overwriteWithDefinedProperties(local4_1_m3843c26e2223e418);
      if (!arg0_m3843c26e2223e418.setBlock(arg1_m3843c26e2223e418, local4_1_m3843c26e2223e418, arg2_m3843c26e2223e418)) {
         return false;
      }

      if (this.tag != null) {
         BlockEntity local5_4_m3843c26e2223e418 = arg0_m3843c26e2223e418.getBlockEntity(arg1_m3843c26e2223e418);
         if (local5_4_m3843c26e2223e418 != null) {
            local5_4_m3843c26e2223e418.loadWithComponents(this.tag, arg0_m3843c26e2223e418.registryAccess());
         }
      }

      return true;
   }
}
