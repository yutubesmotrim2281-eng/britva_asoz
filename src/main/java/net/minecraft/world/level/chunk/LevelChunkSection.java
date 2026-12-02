package net.minecraft.world.level.chunk;

import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class LevelChunkSection {
   public static final int SECTION_WIDTH = 16;
   public static final int SECTION_HEIGHT = 16;
   public static final int SECTION_SIZE = 4096;
   public static final int BIOME_CONTAINER_BITS = 2;
   private short nonEmptyBlockCount;
   private short tickingBlockCount;
   private short tickingFluidCount;
   private final PalettedContainer<BlockState> states;
   private PalettedContainerRO<Holder<Biome>> biomes;

   public void read(FriendlyByteBuf arg0_m7ff31791308d3716) {
      this.nonEmptyBlockCount = arg0_m7ff31791308d3716.readShort();
      this.states.read(arg0_m7ff31791308d3716);
      PalettedContainer<Holder<Biome>> local2_1_m7ff31791308d3716 = this.biomes.recreate();
      local2_1_m7ff31791308d3716.read(arg0_m7ff31791308d3716);
      this.biomes = local2_1_m7ff31791308d3716;
   }

   private LevelChunkSection(LevelChunkSection arg0_ma618df9826e8fe3b) {
      this.nonEmptyBlockCount = arg0_ma618df9826e8fe3b.nonEmptyBlockCount;
      this.tickingBlockCount = arg0_ma618df9826e8fe3b.tickingBlockCount;
      this.tickingFluidCount = arg0_ma618df9826e8fe3b.tickingFluidCount;
      this.states = arg0_ma618df9826e8fe3b.states.copy();
      this.biomes = arg0_ma618df9826e8fe3b.biomes.copy();
   }

   public LevelChunkSection copy() {
      return new LevelChunkSection(this);
   }

   public BlockState setBlockState(
      int arg0_m4bc0be2aae491f2c, int arg1_m4bc0be2aae491f2c, int arg2_m4bc0be2aae491f2c, BlockState arg3_m4bc0be2aae491f2c, boolean arg4_m4bc0be2aae491f2c
   ) {
      BlockState local6_1_m4bc0be2aae491f2c;
      if (arg4_m4bc0be2aae491f2c) {
         local6_1_m4bc0be2aae491f2c = this.states.getAndSet(arg0_m4bc0be2aae491f2c, arg1_m4bc0be2aae491f2c, arg2_m4bc0be2aae491f2c, arg3_m4bc0be2aae491f2c);
      } else {
         local6_1_m4bc0be2aae491f2c = this.states
            .getAndSetUnchecked(arg0_m4bc0be2aae491f2c, arg1_m4bc0be2aae491f2c, arg2_m4bc0be2aae491f2c, arg3_m4bc0be2aae491f2c);
      }

      FluidState local7_4_m4bc0be2aae491f2c = local6_1_m4bc0be2aae491f2c.getFluidState();
      FluidState local8_5_m4bc0be2aae491f2c = arg3_m4bc0be2aae491f2c.getFluidState();
      if (!local6_1_m4bc0be2aae491f2c.isAir()) {
         this.nonEmptyBlockCount--;
         if (local6_1_m4bc0be2aae491f2c.isRandomlyTicking()) {
            this.tickingBlockCount--;
         }
      }

      if (!local7_4_m4bc0be2aae491f2c.isEmpty()) {
         this.tickingFluidCount--;
      }

      if (!arg3_m4bc0be2aae491f2c.isAir()) {
         this.nonEmptyBlockCount++;
         if (arg3_m4bc0be2aae491f2c.isRandomlyTicking()) {
            this.tickingBlockCount++;
         }
      }

      if (!local8_5_m4bc0be2aae491f2c.isEmpty()) {
         this.tickingFluidCount++;
      }

      return local6_1_m4bc0be2aae491f2c;
   }

   public void write(FriendlyByteBuf arg0_m95419ce66dcab82c) {
      arg0_m95419ce66dcab82c.writeShort(this.nonEmptyBlockCount);
      this.states.write(arg0_m95419ce66dcab82c);
      this.biomes.write(arg0_m95419ce66dcab82c);
   }

   public LevelChunkSection(Registry<Biome> arg0_mcc559c8bc7223a5e) {
      this.states = new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES);
      this.biomes = new PalettedContainer<>(
         arg0_mcc559c8bc7223a5e.asHolderIdMap(), arg0_mcc559c8bc7223a5e.getOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES
      );
   }

   public void recalcBlockCounts() {
      class BlockCounter implements PalettedContainer.CountConsumer<BlockState> {
         public int nonEmptyBlockCount;
         public int tickingBlockCount;
         public int tickingFluidCount;

         public void accept(BlockState arg0_mf4bf4351952a0394, int arg1_mf4bf4351952a0394) {
            FluidState local3_1_mf4bf4351952a0394 = arg0_mf4bf4351952a0394.getFluidState();
            if (!arg0_mf4bf4351952a0394.isAir()) {
               this.nonEmptyBlockCount += arg1_mf4bf4351952a0394;
               if (arg0_mf4bf4351952a0394.isRandomlyTicking()) {
                  this.tickingBlockCount += arg1_mf4bf4351952a0394;
               }
            }

            if (!local3_1_mf4bf4351952a0394.isEmpty()) {
               this.nonEmptyBlockCount += arg1_mf4bf4351952a0394;
               if (local3_1_mf4bf4351952a0394.isRandomlyTicking()) {
                  this.tickingFluidCount += arg1_mf4bf4351952a0394;
               }
            }
         }
      }

      BlockCounter local1_1_ma5a889c76f41df15 = new BlockCounter();
      this.states.count(local1_1_ma5a889c76f41df15);
      this.nonEmptyBlockCount = (short)local1_1_ma5a889c76f41df15.nonEmptyBlockCount;
      this.tickingBlockCount = (short)local1_1_ma5a889c76f41df15.tickingBlockCount;
      this.tickingFluidCount = (short)local1_1_ma5a889c76f41df15.tickingFluidCount;
   }

   public void acquire() {
      this.states.acquire();
   }

   public BlockState setBlockState(int arg0_m0abafd66a144953d, int arg1_m0abafd66a144953d, int arg2_m0abafd66a144953d, BlockState arg3_m0abafd66a144953d) {
      return this.setBlockState(arg0_m0abafd66a144953d, arg1_m0abafd66a144953d, arg2_m0abafd66a144953d, arg3_m0abafd66a144953d, true);
   }

   public void release() {
      this.states.release();
   }

   public boolean isRandomlyTickingFluids() {
      return this.tickingFluidCount > 0;
   }

   public void readBiomes(FriendlyByteBuf arg0_me7f6756d43f7cecf) {
      PalettedContainer<Holder<Biome>> local2_1_me7f6756d43f7cecf = this.biomes.recreate();
      local2_1_me7f6756d43f7cecf.read(arg0_me7f6756d43f7cecf);
      this.biomes = local2_1_me7f6756d43f7cecf;
   }

   public Holder<Biome> getNoiseBiome(int arg0_mc00af82fe6e9b2de, int arg1_mc00af82fe6e9b2de, int arg2_mc00af82fe6e9b2de) {
      return this.biomes.get(arg0_mc00af82fe6e9b2de, arg1_mc00af82fe6e9b2de, arg2_mc00af82fe6e9b2de);
   }

   public boolean hasOnlyAir() {
      return this.nonEmptyBlockCount == 0;
   }

   public boolean maybeHas(Predicate<BlockState> arg0_mf8d40b76516570f2) {
      return this.states.maybeHas(arg0_mf8d40b76516570f2);
   }

   public BlockState getBlockState(int arg0_m2028acf3bfc72751, int arg1_m2028acf3bfc72751, int arg2_m2028acf3bfc72751) {
      return this.states.get(arg0_m2028acf3bfc72751, arg1_m2028acf3bfc72751, arg2_m2028acf3bfc72751);
   }

   public boolean isRandomlyTickingBlocks() {
      return this.tickingBlockCount > 0;
   }

   public void fillBiomesFromNoise(
      BiomeResolver arg0_ma942c1bd6ae0fc32,
      Climate.Sampler arg1_ma942c1bd6ae0fc32,
      int arg2_ma942c1bd6ae0fc32,
      int arg3_ma942c1bd6ae0fc32,
      int arg4_ma942c1bd6ae0fc32
   ) {
      PalettedContainer<Holder<Biome>> local6_1_ma942c1bd6ae0fc32 = this.biomes.recreate();
      int local7_2_ma942c1bd6ae0fc32 = 4;

      for (int local8_3_ma942c1bd6ae0fc32 = 0; local8_3_ma942c1bd6ae0fc32 < 4; local8_3_ma942c1bd6ae0fc32++) {
         for (int local9_4_ma942c1bd6ae0fc32 = 0; local9_4_ma942c1bd6ae0fc32 < 4; local9_4_ma942c1bd6ae0fc32++) {
            for (int local10_5_ma942c1bd6ae0fc32 = 0; local10_5_ma942c1bd6ae0fc32 < 4; local10_5_ma942c1bd6ae0fc32++) {
               local6_1_ma942c1bd6ae0fc32.getAndSetUnchecked(
                  local8_3_ma942c1bd6ae0fc32,
                  local9_4_ma942c1bd6ae0fc32,
                  local10_5_ma942c1bd6ae0fc32,
                  arg0_ma942c1bd6ae0fc32.getNoiseBiome(
                     arg2_ma942c1bd6ae0fc32 + local8_3_ma942c1bd6ae0fc32,
                     arg3_ma942c1bd6ae0fc32 + local9_4_ma942c1bd6ae0fc32,
                     arg4_ma942c1bd6ae0fc32 + local10_5_ma942c1bd6ae0fc32,
                     arg1_ma942c1bd6ae0fc32
                  )
               );
            }
         }
      }

      this.biomes = local6_1_ma942c1bd6ae0fc32;
   }

   public PalettedContainerRO<Holder<Biome>> getBiomes() {
      return this.biomes;
   }

   public PalettedContainer<BlockState> getStates() {
      return this.states;
   }

   public int getSerializedSize() {
      return 2 + this.states.getSerializedSize() + this.biomes.getSerializedSize();
   }

   public boolean isRandomlyTicking() {
      return this.isRandomlyTickingBlocks() || this.isRandomlyTickingFluids();
   }

   public FluidState getFluidState(int arg0_mef5cc77793a03d32, int arg1_mef5cc77793a03d32, int arg2_mef5cc77793a03d32) {
      return this.states.get(arg0_mef5cc77793a03d32, arg1_mef5cc77793a03d32, arg2_mef5cc77793a03d32).getFluidState();
   }

   public LevelChunkSection(PalettedContainer<BlockState> arg0_md6860895205c8fbd, PalettedContainerRO<Holder<Biome>> arg1_md6860895205c8fbd) {
      this.states = arg0_md6860895205c8fbd;
      this.biomes = arg1_md6860895205c8fbd;
      this.recalcBlockCounts();
   }
}
