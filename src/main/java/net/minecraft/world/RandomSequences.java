package net.minecraft.world;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public class RandomSequences extends SavedData {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final long worldSeed;
   private int salt;
   private boolean includeWorldSeed = true;
   private boolean includeSequenceId = true;
   private final Map<ResourceLocation, RandomSequence> sequences = new Object2ObjectOpenHashMap<>();

   public void reset(ResourceLocation arg0_maa5f95751391038c, int arg1_maa5f95751391038c, boolean arg2_maa5f95751391038c, boolean arg3_maa5f95751391038c) {
      this.sequences
         .put(arg0_maa5f95751391038c, this.createSequence(arg0_maa5f95751391038c, arg1_maa5f95751391038c, arg2_maa5f95751391038c, arg3_maa5f95751391038c));
   }

   @Override
   public CompoundTag save(CompoundTag arg0_m39cd1bf549fefdb9, HolderLookup.Provider arg1_m39cd1bf549fefdb9) {
      arg0_m39cd1bf549fefdb9.putInt("salt", this.salt);
      arg0_m39cd1bf549fefdb9.putBoolean("include_world_seed", this.includeWorldSeed);
      arg0_m39cd1bf549fefdb9.putBoolean("include_sequence_id", this.includeSequenceId);
      CompoundTag local3_1_m39cd1bf549fefdb9 = new CompoundTag();
      this.sequences
         .forEach(
            (arg1_m5e59fc886964ad87, arg2_m5e59fc886964ad87) -> local3_1_m39cd1bf549fefdb9.put(
               arg1_m5e59fc886964ad87.toString(), RandomSequence.CODEC.encodeStart(NbtOps.INSTANCE, arg2_m5e59fc886964ad87).result().orElseThrow()
            )
         );
      arg0_m39cd1bf549fefdb9.put("sequences", local3_1_m39cd1bf549fefdb9);
      return arg0_m39cd1bf549fefdb9;
   }

   private RandomSequence createSequence(
      ResourceLocation arg0_m0bbfee85565981e8, int arg1_m0bbfee85565981e8, boolean arg2_m0bbfee85565981e8, boolean arg3_m0bbfee85565981e8
   ) {
      long local5_3_m0bbfee85565981e8 = (arg2_m0bbfee85565981e8 ? this.worldSeed : 0L) ^ arg1_m0bbfee85565981e8;
      return new RandomSequence(local5_3_m0bbfee85565981e8, arg3_m0bbfee85565981e8 ? Optional.of(arg0_m0bbfee85565981e8) : Optional.empty());
   }

   public void setSeedDefaults(int arg0_m17dd4d7d5437052b, boolean arg1_m17dd4d7d5437052b, boolean arg2_m17dd4d7d5437052b) {
      this.salt = arg0_m17dd4d7d5437052b;
      this.includeWorldSeed = arg1_m17dd4d7d5437052b;
      this.includeSequenceId = arg2_m17dd4d7d5437052b;
   }

   public RandomSource get(ResourceLocation arg0_m1c5bab204dbb0c20) {
      RandomSource local2_1_m1c5bab204dbb0c20 = this.sequences.computeIfAbsent(arg0_m1c5bab204dbb0c20, this::createSequence).random();
      return new RandomSequences.DirtyMarkingRandomSource(local2_1_m1c5bab204dbb0c20);
   }

   private static boolean getBooleanWithDefault(CompoundTag arg0_m9357593e498e24c0, String arg1_m9357593e498e24c0, boolean arg2_m9357593e498e24c0) {
      return arg0_m9357593e498e24c0.contains(arg1_m9357593e498e24c0, 1) ? arg0_m9357593e498e24c0.getBoolean(arg1_m9357593e498e24c0) : arg2_m9357593e498e24c0;
   }

   private RandomSequence createSequence(ResourceLocation arg0_m6664d134d3505237) {
      return this.createSequence(arg0_m6664d134d3505237, this.salt, this.includeWorldSeed, this.includeSequenceId);
   }

   public void reset(ResourceLocation arg0_mf322e0daa7c1f7c5) {
      this.sequences.put(arg0_mf322e0daa7c1f7c5, this.createSequence(arg0_mf322e0daa7c1f7c5));
   }

   public static RandomSequences load(long arg0_m2f7fd6fcc9ae0b4e, CompoundTag arg1_m2f7fd6fcc9ae0b4e) {
      RandomSequences local3_1_m2f7fd6fcc9ae0b4e = new RandomSequences(arg0_m2f7fd6fcc9ae0b4e);
      local3_1_m2f7fd6fcc9ae0b4e.setSeedDefaults(
         arg1_m2f7fd6fcc9ae0b4e.getInt("salt"),
         getBooleanWithDefault(arg1_m2f7fd6fcc9ae0b4e, "include_world_seed", true),
         getBooleanWithDefault(arg1_m2f7fd6fcc9ae0b4e, "include_sequence_id", true)
      );
      CompoundTag local4_2_m2f7fd6fcc9ae0b4e = arg1_m2f7fd6fcc9ae0b4e.getCompound("sequences");

      for (String local6_4_m2f7fd6fcc9ae0b4e : local4_2_m2f7fd6fcc9ae0b4e.getAllKeys()) {
         try {
            RandomSequence local7_5_m2f7fd6fcc9ae0b4e = RandomSequence.CODEC
               .decode(NbtOps.INSTANCE, local4_2_m2f7fd6fcc9ae0b4e.get(local6_4_m2f7fd6fcc9ae0b4e))
               .result()
               .get()
               .getFirst();
            local3_1_m2f7fd6fcc9ae0b4e.sequences.put(ResourceLocation.parse(local6_4_m2f7fd6fcc9ae0b4e), local7_5_m2f7fd6fcc9ae0b4e);
         } catch (Exception local7_8_m2f7fd6fcc9ae0b4e) {
            LOGGER.error("Failed to load random sequence {}", local6_4_m2f7fd6fcc9ae0b4e, local7_8_m2f7fd6fcc9ae0b4e);
         }
      }

      return local3_1_m2f7fd6fcc9ae0b4e;
   }

   public void forAllSequences(BiConsumer<ResourceLocation, RandomSequence> arg0_m29ed590cfb2cb4e7) {
      this.sequences.forEach(arg0_m29ed590cfb2cb4e7);
   }

   public RandomSequences(long arg0_m5ed0a5a167137a4d) {
      this.worldSeed = arg0_m5ed0a5a167137a4d;
   }

   public int clear() {
      int local1_1_m1ea9b610345548c0 = this.sequences.size();
      this.sequences.clear();
      return local1_1_m1ea9b610345548c0;
   }

   public static SavedData.Factory<RandomSequences> factory(long arg0_m39015070fad7bb7b) {
      return new SavedData.Factory<>(
         () -> new RandomSequences(arg0_m39015070fad7bb7b),
         (arg1_mc9b35ad132ff76f0, arg2_mc9b35ad132ff76f0) -> load(arg0_m39015070fad7bb7b, arg1_mc9b35ad132ff76f0),
         DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES
      );
   }

   class DirtyMarkingRandomSource implements RandomSource {
      private final RandomSource random;

      @Override
      public double nextGaussian() {
         RandomSequences.this.setDirty();
         return this.random.nextGaussian();
      }

      @Override
      public long nextLong() {
         RandomSequences.this.setDirty();
         return this.random.nextLong();
      }

      @Override
      public boolean equals(Object arg0_m0923a5e3627baf3f) {
         if (this == arg0_m0923a5e3627baf3f) {
            return true;
         } else {
            return arg0_m0923a5e3627baf3f instanceof RandomSequences.DirtyMarkingRandomSource local2_2_m0923a5e3627baf3f
               ? this.random.equals(local2_2_m0923a5e3627baf3f.random)
               : false;
         }
      }

      DirtyMarkingRandomSource(RandomSource arg1_m0ee772e69dd23760) {
         this.random = arg1_m0ee772e69dd23760;
      }

      @Override
      public double nextDouble() {
         RandomSequences.this.setDirty();
         return this.random.nextDouble();
      }

      @Override
      public PositionalRandomFactory forkPositional() {
         RandomSequences.this.setDirty();
         return this.random.forkPositional();
      }

      @Override
      public RandomSource fork() {
         RandomSequences.this.setDirty();
         return this.random.fork();
      }

      @Override
      public int nextInt(int arg0_m9ba926ecaa2e905a) {
         RandomSequences.this.setDirty();
         return this.random.nextInt(arg0_m9ba926ecaa2e905a);
      }

      @Override
      public float nextFloat() {
         RandomSequences.this.setDirty();
         return this.random.nextFloat();
      }

      @Override
      public int nextInt() {
         RandomSequences.this.setDirty();
         return this.random.nextInt();
      }

      @Override
      public void setSeed(long arg0_m45886655cbbf82c8) {
         RandomSequences.this.setDirty();
         this.random.setSeed(arg0_m45886655cbbf82c8);
      }

      @Override
      public boolean nextBoolean() {
         RandomSequences.this.setDirty();
         return this.random.nextBoolean();
      }
   }
}
