package baritone.api.utils;

import com.google.common.collect.ImmutableSet;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockOptionalMetaLookup {
   private final ImmutableSet<Block> blockSet;
   private final ImmutableSet<BlockState> blockStateSet;
   private final ImmutableSet<Integer> stackHashes;
   private final BlockOptionalMeta[] boms;

   public boolean has(BlockState arg0_mf3e77433a3e46cb2) {
      return this.blockStateSet.contains(arg0_mf3e77433a3e46cb2);
   }

   public List<BlockOptionalMeta> blocks() {
      return Arrays.asList(this.boms);
   }

   public boolean has(Block arg0_m57290f1178446572) {
      return this.blockSet.contains(arg0_m57290f1178446572);
   }

   public boolean has(ItemStack arg0_mae5eb86742068178) {
      int local2_1_mae5eb86742068178 = arg0_mae5eb86742068178.getBaritoneHash();
      local2_1_mae5eb86742068178 -= arg0_mae5eb86742068178.getDamageValue();
      return this.stackHashes.contains(local2_1_mae5eb86742068178);
   }

   public BlockOptionalMetaLookup(Block... arg0_m4e0a9e8ecd18f15d) {
      this(Stream.of(arg0_m4e0a9e8ecd18f15d).map(BlockOptionalMeta::new).toArray(BlockOptionalMeta[]::new));
   }

   public BlockOptionalMetaLookup(List<Block> arg0_me9700d33ca96e21e) {
      this(arg0_me9700d33ca96e21e.stream().map(BlockOptionalMeta::new).toArray(BlockOptionalMeta[]::new));
   }

   public BlockOptionalMetaLookup(BlockOptionalMeta... arg0_m5e68ac4098ae5359) {
      this.boms = arg0_m5e68ac4098ae5359;
      Set<Block> local2_1_m5e68ac4098ae5359 = new HashSet<>();
      Set<BlockState> local3_2_m5e68ac4098ae5359 = new HashSet<>();
      Set<Integer> local4_3_m5e68ac4098ae5359 = new HashSet<>();

      for (BlockOptionalMeta local8_5_m5e68ac4098ae5359 : arg0_m5e68ac4098ae5359) {
         local2_1_m5e68ac4098ae5359.add(local8_5_m5e68ac4098ae5359.getBlock());
         local3_2_m5e68ac4098ae5359.addAll(local8_5_m5e68ac4098ae5359.getAllBlockStates());
         local4_3_m5e68ac4098ae5359.addAll(local8_5_m5e68ac4098ae5359.stackHashes());
      }

      this.blockSet = ImmutableSet.copyOf(local2_1_m5e68ac4098ae5359);
      this.blockStateSet = ImmutableSet.copyOf(local3_2_m5e68ac4098ae5359);
      this.stackHashes = ImmutableSet.copyOf(local4_3_m5e68ac4098ae5359);
   }

   public BlockOptionalMetaLookup(String... arg0_ma0b8c7a4e5e00513) {
      this(Stream.of(arg0_ma0b8c7a4e5e00513).map(BlockOptionalMeta::new).toArray(BlockOptionalMeta[]::new));
   }

   @Override
   public String toString() {
      return String.format("BlockOptionalMetaLookup{%s}", Arrays.toString(this.boms));
   }
}
