package net.minecraft.world.level.biome;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

public class Climate {
   private static final boolean DEBUG_SLOW_BIOME_SEARCH = false;
   private static final float QUANTIZATION_FACTOR = 10000.0F;
   @VisibleForTesting
   protected static final int PARAMETER_COUNT = 7;

   public static float unquantizeCoord(long arg0_m319c5dbaec971833) {
      return (float)arg0_m319c5dbaec971833 / 10000.0F;
   }

   public static Climate.Sampler empty() {
      DensityFunction local0_0_mcfa0f1d8bb31a3da = DensityFunctions.zero();
      return new Climate.Sampler(
         local0_0_mcfa0f1d8bb31a3da,
         local0_0_mcfa0f1d8bb31a3da,
         local0_0_mcfa0f1d8bb31a3da,
         local0_0_mcfa0f1d8bb31a3da,
         local0_0_mcfa0f1d8bb31a3da,
         local0_0_mcfa0f1d8bb31a3da,
         List.of()
      );
   }

   public static BlockPos findSpawnPosition(List<Climate.ParameterPoint> arg0_m01342cb92509e948, Climate.Sampler arg1_m01342cb92509e948) {
      return (new Climate.SpawnFinder(arg0_m01342cb92509e948, arg1_m01342cb92509e948)).result.location();
   }

   public static long quantizeCoord(float arg0_md3c2f4c666a24109) {
      return (long)(arg0_md3c2f4c666a24109 * 10000.0F);
   }

   public static Climate.ParameterPoint parameters(
      float arg0_ma97aa9a7d23d8359,
      float arg1_ma97aa9a7d23d8359,
      float arg2_ma97aa9a7d23d8359,
      float arg3_ma97aa9a7d23d8359,
      float arg4_ma97aa9a7d23d8359,
      float arg5_ma97aa9a7d23d8359,
      float arg6_ma97aa9a7d23d8359
   ) {
      return new Climate.ParameterPoint(
         Climate.Parameter.point(arg0_ma97aa9a7d23d8359),
         Climate.Parameter.point(arg1_ma97aa9a7d23d8359),
         Climate.Parameter.point(arg2_ma97aa9a7d23d8359),
         Climate.Parameter.point(arg3_ma97aa9a7d23d8359),
         Climate.Parameter.point(arg4_ma97aa9a7d23d8359),
         Climate.Parameter.point(arg5_ma97aa9a7d23d8359),
         quantizeCoord(arg6_ma97aa9a7d23d8359)
      );
   }

   public static Climate.TargetPoint target(
      float arg0_m99e1a278b33edf23,
      float arg1_m99e1a278b33edf23,
      float arg2_m99e1a278b33edf23,
      float arg3_m99e1a278b33edf23,
      float arg4_m99e1a278b33edf23,
      float arg5_m99e1a278b33edf23
   ) {
      return new Climate.TargetPoint(
         quantizeCoord(arg0_m99e1a278b33edf23),
         quantizeCoord(arg1_m99e1a278b33edf23),
         quantizeCoord(arg2_m99e1a278b33edf23),
         quantizeCoord(arg3_m99e1a278b33edf23),
         quantizeCoord(arg4_m99e1a278b33edf23),
         quantizeCoord(arg5_m99e1a278b33edf23)
      );
   }

   public static Climate.ParameterPoint parameters(
      Climate.Parameter arg0_m569ab346c27787de,
      Climate.Parameter arg1_m569ab346c27787de,
      Climate.Parameter arg2_m569ab346c27787de,
      Climate.Parameter arg3_m569ab346c27787de,
      Climate.Parameter arg4_m569ab346c27787de,
      Climate.Parameter arg5_m569ab346c27787de,
      float arg6_m569ab346c27787de
   ) {
      return new Climate.ParameterPoint(
         arg0_m569ab346c27787de,
         arg1_m569ab346c27787de,
         arg2_m569ab346c27787de,
         arg3_m569ab346c27787de,
         arg4_m569ab346c27787de,
         arg5_m569ab346c27787de,
         quantizeCoord(arg6_m569ab346c27787de)
      );
   }

   interface DistanceMetric<T> {
      long distance(Climate.RTree.Node<T> var1, long[] var2);
   }

   public record Parameter(long min, long max) {
      public static final Codec<Climate.Parameter> CODEC = ExtraCodecs.intervalCodec(
         Codec.floatRange(-2.0F, 2.0F),
         "min",
         "max",
         (arg0_me523b11e8fa3f0a0, arg1_me523b11e8fa3f0a0) -> arg0_me523b11e8fa3f0a0.compareTo(arg1_me523b11e8fa3f0a0) > 0
            ? DataResult.error(() -> "Cannon construct interval, min > max (" + arg0_me523b11e8fa3f0a0 + " > " + arg1_me523b11e8fa3f0a0 + ")")
            : DataResult.success(new Climate.Parameter(Climate.quantizeCoord(arg0_me523b11e8fa3f0a0), Climate.quantizeCoord(arg1_me523b11e8fa3f0a0))),
         arg0_m6220e6d1239f7ae6 -> Climate.unquantizeCoord(arg0_m6220e6d1239f7ae6.min()),
         arg0_m787fbaebb0cbcf7a -> Climate.unquantizeCoord(arg0_m787fbaebb0cbcf7a.max())
      );

      public long distance(long arg0_m2d09ef84f2f7843a) {
         long local3_1_m2d09ef84f2f7843a = arg0_m2d09ef84f2f7843a - this.max;
         long local5_2_m2d09ef84f2f7843a = this.min - arg0_m2d09ef84f2f7843a;
         return local3_1_m2d09ef84f2f7843a > 0L ? local3_1_m2d09ef84f2f7843a : Math.max(local5_2_m2d09ef84f2f7843a, 0L);
      }

      public Climate.Parameter span(@Nullable Climate.Parameter arg0_m328aec032676d760) {
         return arg0_m328aec032676d760 == null
            ? this
            : new Climate.Parameter(Math.min(this.min, arg0_m328aec032676d760.min()), Math.max(this.max, arg0_m328aec032676d760.max()));
      }

      public static Climate.Parameter point(float arg0_m579e3d71354bbe61) {
         return span(arg0_m579e3d71354bbe61, arg0_m579e3d71354bbe61);
      }

      public static Climate.Parameter span(Climate.Parameter arg0_mb06c5f1749ec0e19, Climate.Parameter arg1_mb06c5f1749ec0e19) {
         if (arg0_mb06c5f1749ec0e19.min() > arg1_mb06c5f1749ec0e19.max()) {
            throw new IllegalArgumentException("min > max: " + arg0_mb06c5f1749ec0e19 + " " + arg1_mb06c5f1749ec0e19);
         } else {
            return new Climate.Parameter(arg0_mb06c5f1749ec0e19.min(), arg1_mb06c5f1749ec0e19.max());
         }
      }

      public long distance(Climate.Parameter arg0_mf8298fbbd2894562) {
         long local2_1_mf8298fbbd2894562 = arg0_mf8298fbbd2894562.min() - this.max;
         long local4_2_mf8298fbbd2894562 = this.min - arg0_mf8298fbbd2894562.max();
         return local2_1_mf8298fbbd2894562 > 0L ? local2_1_mf8298fbbd2894562 : Math.max(local4_2_mf8298fbbd2894562, 0L);
      }

      @Override
      public String toString() {
         return this.min == this.max ? String.format(Locale.ROOT, "%d", this.min) : String.format(Locale.ROOT, "[%d-%d]", this.min, this.max);
      }

      public static Climate.Parameter span(float arg0_m6472c294531c323e, float arg1_m6472c294531c323e) {
         if (arg0_m6472c294531c323e > arg1_m6472c294531c323e) {
            throw new IllegalArgumentException("min > max: " + arg0_m6472c294531c323e + " " + arg1_m6472c294531c323e);
         } else {
            return new Climate.Parameter(Climate.quantizeCoord(arg0_m6472c294531c323e), Climate.quantizeCoord(arg1_m6472c294531c323e));
         }
      }
   }

   public static class ParameterList<T> {
      private final List<Pair<Climate.ParameterPoint, T>> values;
      private final Climate.RTree<T> index;

      @VisibleForTesting
      public T findValueBruteForce(Climate.TargetPoint arg0_m9853584cf9e7043b) {
         Iterator<Pair<Climate.ParameterPoint, T>> local2_1_m9853584cf9e7043b = this.values().iterator();
         Pair<Climate.ParameterPoint, T> local3_2_m9853584cf9e7043b = local2_1_m9853584cf9e7043b.next();
         long local4_3_m9853584cf9e7043b = local3_2_m9853584cf9e7043b.getFirst().fitness(arg0_m9853584cf9e7043b);
         T local6_4_m9853584cf9e7043b = local3_2_m9853584cf9e7043b.getSecond();

         while (local2_1_m9853584cf9e7043b.hasNext()) {
            Pair<Climate.ParameterPoint, T> local7_5_m9853584cf9e7043b = local2_1_m9853584cf9e7043b.next();
            long local8_6_m9853584cf9e7043b = local7_5_m9853584cf9e7043b.getFirst().fitness(arg0_m9853584cf9e7043b);
            if (local8_6_m9853584cf9e7043b < local4_3_m9853584cf9e7043b) {
               local4_3_m9853584cf9e7043b = local8_6_m9853584cf9e7043b;
               local6_4_m9853584cf9e7043b = local7_5_m9853584cf9e7043b.getSecond();
            }
         }

         return local6_4_m9853584cf9e7043b;
      }

      public static <T> Codec<Climate.ParameterList<T>> codec(MapCodec<T> arg0_m28b1c0289741c014) {
         return ExtraCodecs.nonEmptyList(
               RecordCodecBuilder.<Pair<Climate.ParameterPoint, T>>create(
                     arg1_me1446fb2cf776515 -> arg1_me1446fb2cf776515.group(
                           Climate.ParameterPoint.CODEC.fieldOf("parameters").forGetter(Pair::getFirst), arg0_m28b1c0289741c014.forGetter(Pair::getSecond)
                        )
                        .apply(arg1_me1446fb2cf776515, Pair::of)
                  )
                  .listOf()
            )
            .xmap(Climate.ParameterList::new, Climate.ParameterList::values);
      }

      protected T findValueIndex(Climate.TargetPoint arg0_m25742562bc66781e, Climate.DistanceMetric<T> arg1_m25742562bc66781e) {
         return this.index.search(arg0_m25742562bc66781e, arg1_m25742562bc66781e);
      }

      public List<Pair<Climate.ParameterPoint, T>> values() {
         return this.values;
      }

      public T findValue(Climate.TargetPoint arg0_mcfd8c23be44d43ac) {
         return this.findValueIndex(arg0_mcfd8c23be44d43ac);
      }

      public ParameterList(List<Pair<Climate.ParameterPoint, T>> arg0_m6d14cc48b4411a3f) {
         this.values = arg0_m6d14cc48b4411a3f;
         this.index = Climate.RTree.create(arg0_m6d14cc48b4411a3f);
      }

      public T findValueIndex(Climate.TargetPoint arg0_m5a7051a6db46acff) {
         return this.findValueIndex(arg0_m5a7051a6db46acff, Climate.RTree.Node::distance);
      }
   }

   public record ParameterPoint(
      Climate.Parameter temperature,
      Climate.Parameter humidity,
      Climate.Parameter continentalness,
      Climate.Parameter erosion,
      Climate.Parameter depth,
      Climate.Parameter weirdness,
      long offset
   ) {
      public static final Codec<Climate.ParameterPoint> CODEC = RecordCodecBuilder.create(
         arg0_m9c78c367ad4ed3c8 -> arg0_m9c78c367ad4ed3c8.group(
               Climate.Parameter.CODEC.fieldOf("temperature").forGetter(arg0_m7712b8d2310e2fad -> arg0_m7712b8d2310e2fad.temperature),
               Climate.Parameter.CODEC.fieldOf("humidity").forGetter(arg0_m6f2fe92325431aad -> arg0_m6f2fe92325431aad.humidity),
               Climate.Parameter.CODEC.fieldOf("continentalness").forGetter(arg0_m20e1068cb1f4d7f5 -> arg0_m20e1068cb1f4d7f5.continentalness),
               Climate.Parameter.CODEC.fieldOf("erosion").forGetter(arg0_m5b30c5ccaf00dcde -> arg0_m5b30c5ccaf00dcde.erosion),
               Climate.Parameter.CODEC.fieldOf("depth").forGetter(arg0_mfcd33797dedf6b97 -> arg0_mfcd33797dedf6b97.depth),
               Climate.Parameter.CODEC.fieldOf("weirdness").forGetter(arg0_mf5eb522191766589 -> arg0_mf5eb522191766589.weirdness),
               Codec.floatRange(0.0F, 1.0F)
                  .fieldOf("offset")
                  .xmap(Climate::quantizeCoord, Climate::unquantizeCoord)
                  .forGetter(arg0_m8312d11bf88ec09b -> arg0_m8312d11bf88ec09b.offset)
            )
            .apply(arg0_m9c78c367ad4ed3c8, Climate.ParameterPoint::new)
      );

      protected List<Climate.Parameter> parameterSpace() {
         return ImmutableList.of(
            this.temperature, this.humidity, this.continentalness, this.erosion, this.depth, this.weirdness, new Climate.Parameter(this.offset, this.offset)
         );
      }

      long fitness(Climate.TargetPoint arg0_md129812409d01fe9) {
         return Mth.square(this.temperature.distance(arg0_md129812409d01fe9.temperature))
            + Mth.square(this.humidity.distance(arg0_md129812409d01fe9.humidity))
            + Mth.square(this.continentalness.distance(arg0_md129812409d01fe9.continentalness))
            + Mth.square(this.erosion.distance(arg0_md129812409d01fe9.erosion))
            + Mth.square(this.depth.distance(arg0_md129812409d01fe9.depth))
            + Mth.square(this.weirdness.distance(arg0_md129812409d01fe9.weirdness))
            + Mth.square(this.offset);
      }
   }

   protected static final class RTree<T> {
      private static final int CHILDREN_PER_NODE = 6;
      private final Climate.RTree.Node<T> root;
      private final ThreadLocal<Climate.RTree.Leaf<T>> lastResult = new ThreadLocal<>();

      private static <T> void sort(
         List<? extends Climate.RTree.Node<T>> arg0_med2491afcbde62da, int arg1_med2491afcbde62da, int arg2_med2491afcbde62da, boolean arg3_med2491afcbde62da
      ) {
         Comparator<Climate.RTree.Node<T>> local4_1_med2491afcbde62da = comparator(arg2_med2491afcbde62da, arg3_med2491afcbde62da);

         for (int local5_2_med2491afcbde62da = 1; local5_2_med2491afcbde62da < arg1_med2491afcbde62da; local5_2_med2491afcbde62da++) {
            local4_1_med2491afcbde62da = local4_1_med2491afcbde62da.thenComparing(
               comparator((arg2_med2491afcbde62da + local5_2_med2491afcbde62da) % arg1_med2491afcbde62da, arg3_med2491afcbde62da)
            );
         }

         arg0_med2491afcbde62da.sort(local4_1_med2491afcbde62da);
      }

      private static <T> List<Climate.RTree.SubTree<T>> bucketize(List<? extends Climate.RTree.Node<T>> arg0_m89fa5312d5194ab3) {
         List<Climate.RTree.SubTree<T>> local1_1_m89fa5312d5194ab3 = Lists.newArrayList();
         List<Climate.RTree.Node<T>> local2_2_m89fa5312d5194ab3 = Lists.newArrayList();
         int local3_3_m89fa5312d5194ab3 = (int)Math.pow(6.0, Math.floor(Math.log(arg0_m89fa5312d5194ab3.size() - 0.01) / Math.log(6.0)));

         for (Climate.RTree.Node<T> local5_5_m89fa5312d5194ab3 : arg0_m89fa5312d5194ab3) {
            local2_2_m89fa5312d5194ab3.add(local5_5_m89fa5312d5194ab3);
            if (local2_2_m89fa5312d5194ab3.size() >= local3_3_m89fa5312d5194ab3) {
               local1_1_m89fa5312d5194ab3.add(new Climate.RTree.SubTree<>(local2_2_m89fa5312d5194ab3));
               local2_2_m89fa5312d5194ab3 = Lists.newArrayList();
            }
         }

         if (!local2_2_m89fa5312d5194ab3.isEmpty()) {
            local1_1_m89fa5312d5194ab3.add(new Climate.RTree.SubTree<>(local2_2_m89fa5312d5194ab3));
         }

         return local1_1_m89fa5312d5194ab3;
      }

      private static <T> Comparator<Climate.RTree.Node<T>> comparator(int arg0_mc72ff3454feec9ad, boolean arg1_mc72ff3454feec9ad) {
         return Comparator.comparingLong(arg2_m298cc01692fb0f23 -> {
            Climate.Parameter local3_1_m298cc01692fb0f23 = arg2_m298cc01692fb0f23.parameterSpace[arg0_mc72ff3454feec9ad];
            long local4_2_m298cc01692fb0f23 = (local3_1_m298cc01692fb0f23.min() + local3_1_m298cc01692fb0f23.max()) / 2L;
            return arg1_mc72ff3454feec9ad ? Math.abs(local4_2_m298cc01692fb0f23) : local4_2_m298cc01692fb0f23;
         });
      }

      private RTree(Climate.RTree.Node<T> arg0_m450d4c2592128030) {
         this.root = arg0_m450d4c2592128030;
      }

      private static <T> Climate.RTree.Node<T> build(int arg0_m30b51ad8a3fb50e3, List<? extends Climate.RTree.Node<T>> arg1_m30b51ad8a3fb50e3) {
         if (arg1_m30b51ad8a3fb50e3.isEmpty()) {
            throw new IllegalStateException("Need at least one child to build a node");
         }

         if (arg1_m30b51ad8a3fb50e3.size() == 1) {
            return (Climate.RTree.Node<T>)arg1_m30b51ad8a3fb50e3.get(0);
         }

         if (arg1_m30b51ad8a3fb50e3.size() <= 6) {
            arg1_m30b51ad8a3fb50e3.sort(Comparator.comparingLong(arg1_ma3351c66c4aaee4d -> {
               long local2_1_ma3351c66c4aaee4d = 0L;

               for (int local4_2_ma3351c66c4aaee4d = 0; local4_2_ma3351c66c4aaee4d < arg0_m30b51ad8a3fb50e3; local4_2_ma3351c66c4aaee4d++) {
                  Climate.Parameter local5_3_ma3351c66c4aaee4d = arg1_ma3351c66c4aaee4d.parameterSpace[local4_2_ma3351c66c4aaee4d];
                  local2_1_ma3351c66c4aaee4d += Math.abs((local5_3_ma3351c66c4aaee4d.min() + local5_3_ma3351c66c4aaee4d.max()) / 2L);
               }

               return local2_1_ma3351c66c4aaee4d;
            }));
            return new Climate.RTree.SubTree<>(arg1_m30b51ad8a3fb50e3);
         }

         long local2_4_m30b51ad8a3fb50e3 = Long.MAX_VALUE;
         int local4_5_m30b51ad8a3fb50e3 = -1;
         List<Climate.RTree.SubTree<T>> local5_6_m30b51ad8a3fb50e3 = null;

         for (int local6_7_m30b51ad8a3fb50e3 = 0; local6_7_m30b51ad8a3fb50e3 < arg0_m30b51ad8a3fb50e3; local6_7_m30b51ad8a3fb50e3++) {
            sort(arg1_m30b51ad8a3fb50e3, arg0_m30b51ad8a3fb50e3, local6_7_m30b51ad8a3fb50e3, false);
            List<Climate.RTree.SubTree<T>> local7_8_m30b51ad8a3fb50e3 = bucketize(arg1_m30b51ad8a3fb50e3);
            long local8_9_m30b51ad8a3fb50e3 = 0L;

            for (Climate.RTree.SubTree<T> local11_11_m30b51ad8a3fb50e3 : local7_8_m30b51ad8a3fb50e3) {
               local8_9_m30b51ad8a3fb50e3 += cost(local11_11_m30b51ad8a3fb50e3.parameterSpace);
            }

            if (local2_4_m30b51ad8a3fb50e3 > local8_9_m30b51ad8a3fb50e3) {
               local2_4_m30b51ad8a3fb50e3 = local8_9_m30b51ad8a3fb50e3;
               local4_5_m30b51ad8a3fb50e3 = local6_7_m30b51ad8a3fb50e3;
               local5_6_m30b51ad8a3fb50e3 = local7_8_m30b51ad8a3fb50e3;
            }
         }

         sort(local5_6_m30b51ad8a3fb50e3, arg0_m30b51ad8a3fb50e3, local4_5_m30b51ad8a3fb50e3, true);
         return new Climate.RTree.SubTree<>(
            local5_6_m30b51ad8a3fb50e3.stream()
               .map(arg1_mcb1455e77cb89073 -> build(arg0_m30b51ad8a3fb50e3, Arrays.asList(arg1_mcb1455e77cb89073.children)))
               .collect(Collectors.toList())
         );
      }

      public static <T> Climate.RTree<T> create(List<Pair<Climate.ParameterPoint, T>> arg0_m94e52c3c7f051221) {
         if (arg0_m94e52c3c7f051221.isEmpty()) {
            throw new IllegalArgumentException("Need at least one value to build the search tree.");
         }

         int local1_2_m94e52c3c7f051221 = arg0_m94e52c3c7f051221.get(0).getFirst().parameterSpace().size();
         if (local1_2_m94e52c3c7f051221 != 7) {
            throw new IllegalStateException("Expecting parameter space to be 7, got " + local1_2_m94e52c3c7f051221);
         }

         List<Climate.RTree.Leaf<T>> local2_4_m94e52c3c7f051221 = arg0_m94e52c3c7f051221.stream()
            .map(arg0_m91129fa7afd5dca0 -> new Climate.RTree.Leaf<>(arg0_m91129fa7afd5dca0.getFirst(), arg0_m91129fa7afd5dca0.getSecond()))
            .collect(Collectors.toCollection(ArrayList::new));
         return new Climate.RTree<>(build(local1_2_m94e52c3c7f051221, local2_4_m94e52c3c7f051221));
      }

      public T search(Climate.TargetPoint arg0_mc129860197411064, Climate.DistanceMetric<T> arg1_mc129860197411064) {
         long[] local3_1_mc129860197411064 = arg0_mc129860197411064.toParameterArray();
         Climate.RTree.Leaf<T> local4_2_mc129860197411064 = this.root.search(local3_1_mc129860197411064, this.lastResult.get(), arg1_mc129860197411064);
         this.lastResult.set(local4_2_mc129860197411064);
         return local4_2_mc129860197411064.value;
      }

      private static long cost(Climate.Parameter[] arg0_m981b69a9cedd59c2) {
         long local1_1_m981b69a9cedd59c2 = 0L;

         for (Climate.Parameter local6_3_m981b69a9cedd59c2 : arg0_m981b69a9cedd59c2) {
            local1_1_m981b69a9cedd59c2 += Math.abs(local6_3_m981b69a9cedd59c2.max() - local6_3_m981b69a9cedd59c2.min());
         }

         return local1_1_m981b69a9cedd59c2;
      }

      static <T> List<Climate.Parameter> buildParameterSpace(List<? extends Climate.RTree.Node<T>> arg0_m2f2ea4b78b7e3f4a) {
         if (arg0_m2f2ea4b78b7e3f4a.isEmpty()) {
            throw new IllegalArgumentException("SubTree needs at least one child");
         }

         int local1_2_m2f2ea4b78b7e3f4a = 7;
         List<Climate.Parameter> local2_3_m2f2ea4b78b7e3f4a = Lists.newArrayList();

         for (int local3_4_m2f2ea4b78b7e3f4a = 0; local3_4_m2f2ea4b78b7e3f4a < 7; local3_4_m2f2ea4b78b7e3f4a++) {
            local2_3_m2f2ea4b78b7e3f4a.add(null);
         }

         for (Climate.RTree.Node<T> local4_7_m2f2ea4b78b7e3f4a : arg0_m2f2ea4b78b7e3f4a) {
            for (int local5_8_m2f2ea4b78b7e3f4a = 0; local5_8_m2f2ea4b78b7e3f4a < 7; local5_8_m2f2ea4b78b7e3f4a++) {
               local2_3_m2f2ea4b78b7e3f4a.set(
                  local5_8_m2f2ea4b78b7e3f4a,
                  local4_7_m2f2ea4b78b7e3f4a.parameterSpace[local5_8_m2f2ea4b78b7e3f4a].span(local2_3_m2f2ea4b78b7e3f4a.get(local5_8_m2f2ea4b78b7e3f4a))
               );
            }
         }

         return local2_3_m2f2ea4b78b7e3f4a;
      }

      static final class Leaf<T> extends Climate.RTree.Node<T> {
         final T value;

         @Override
         protected Climate.RTree.Leaf<T> search(long[] var1, @Nullable Climate.RTree.Leaf<T> var2, Climate.DistanceMetric<T> var3) {
            return this;
         }

         Leaf(Climate.ParameterPoint var1, T var2) {
            super(var1.parameterSpace());
            this.value = (T)var2;
         }
      }

      abstract static class Node<T> {
         protected final Climate.Parameter[] parameterSpace;

         protected abstract Climate.RTree.Leaf<T> search(long[] var1, @Nullable Climate.RTree.Leaf<T> var2, Climate.DistanceMetric<T> var3);

         @Override
         public String toString() {
            return Arrays.toString(this.parameterSpace);
         }

         protected Node(List<Climate.Parameter> arg0_m98b469a41a224ab9) {
            this.parameterSpace = arg0_m98b469a41a224ab9.toArray(new Climate.Parameter[0]);
         }

         protected long distance(long[] arg0_mc3889a67191988f0) {
            long local2_1_mc3889a67191988f0 = 0L;

            for (int local4_2_mc3889a67191988f0 = 0; local4_2_mc3889a67191988f0 < 7; local4_2_mc3889a67191988f0++) {
               local2_1_mc3889a67191988f0 += Mth.square(
                  this.parameterSpace[local4_2_mc3889a67191988f0].distance(arg0_mc3889a67191988f0[local4_2_mc3889a67191988f0])
               );
            }

            return local2_1_mc3889a67191988f0;
         }
      }

      static final class SubTree<T> extends Climate.RTree.Node<T> {
         final Climate.RTree.Node<T>[] children;

         protected SubTree(List<? extends Climate.RTree.Node<T>> arg0_md8a584d066a62395) {
            this(Climate.RTree.buildParameterSpace(arg0_md8a584d066a62395), arg0_md8a584d066a62395);
         }

         @Override
         protected Climate.RTree.Leaf<T> search(
            long[] arg0_ma6fe5f8cf5522253, @Nullable Climate.RTree.Leaf<T> arg1_ma6fe5f8cf5522253, Climate.DistanceMetric<T> arg2_ma6fe5f8cf5522253
         ) {
            long local4_3_ma6fe5f8cf5522253 = arg1_ma6fe5f8cf5522253 == null
               ? Long.MAX_VALUE
               : arg2_ma6fe5f8cf5522253.distance(arg1_ma6fe5f8cf5522253, arg0_ma6fe5f8cf5522253);
            Climate.RTree.Leaf<T> local6_4_ma6fe5f8cf5522253 = arg1_ma6fe5f8cf5522253;

            for (Climate.RTree.Node<T> local10_6_ma6fe5f8cf5522253 : this.children) {
               long local11_7_ma6fe5f8cf5522253 = arg2_ma6fe5f8cf5522253.distance(local10_6_ma6fe5f8cf5522253, arg0_ma6fe5f8cf5522253);
               if (local4_3_ma6fe5f8cf5522253 > local11_7_ma6fe5f8cf5522253) {
                  Climate.RTree.Leaf<T> local13_8_ma6fe5f8cf5522253 = local10_6_ma6fe5f8cf5522253.search(
                     arg0_ma6fe5f8cf5522253, local6_4_ma6fe5f8cf5522253, arg2_ma6fe5f8cf5522253
                  );
                  long local14_11_ma6fe5f8cf5522253 = local10_6_ma6fe5f8cf5522253 == local13_8_ma6fe5f8cf5522253
                     ? local11_7_ma6fe5f8cf5522253
                     : arg2_ma6fe5f8cf5522253.distance(local13_8_ma6fe5f8cf5522253, arg0_ma6fe5f8cf5522253);
                  if (local4_3_ma6fe5f8cf5522253 > local14_11_ma6fe5f8cf5522253) {
                     local4_3_ma6fe5f8cf5522253 = local14_11_ma6fe5f8cf5522253;
                     local6_4_ma6fe5f8cf5522253 = local13_8_ma6fe5f8cf5522253;
                  }
               }
            }

            return local6_4_ma6fe5f8cf5522253;
         }

         protected SubTree(List<Climate.Parameter> arg0_m486efd20aec91bdb, List<? extends Climate.RTree.Node<T>> arg1_m486efd20aec91bdb) {
            super(arg0_m486efd20aec91bdb);
            this.children = arg1_m486efd20aec91bdb.toArray(new Climate.RTree.Node[0]);
         }
      }
   }

   public record Sampler(
      DensityFunction temperature,
      DensityFunction humidity,
      DensityFunction continentalness,
      DensityFunction erosion,
      DensityFunction depth,
      DensityFunction weirdness,
      List<Climate.ParameterPoint> spawnTarget
   ) {
      public Climate.TargetPoint sample(int arg0_m3b23f334cccd4484, int arg1_m3b23f334cccd4484, int arg2_m3b23f334cccd4484) {
         int local4_1_m3b23f334cccd4484 = QuartPos.toBlock(arg0_m3b23f334cccd4484);
         int local5_2_m3b23f334cccd4484 = QuartPos.toBlock(arg1_m3b23f334cccd4484);
         int local6_3_m3b23f334cccd4484 = QuartPos.toBlock(arg2_m3b23f334cccd4484);
         DensityFunction.SinglePointContext local7_4_m3b23f334cccd4484 = new DensityFunction.SinglePointContext(
            local4_1_m3b23f334cccd4484, local5_2_m3b23f334cccd4484, local6_3_m3b23f334cccd4484
         );
         return Climate.target(
            (float)this.temperature.compute(local7_4_m3b23f334cccd4484),
            (float)this.humidity.compute(local7_4_m3b23f334cccd4484),
            (float)this.continentalness.compute(local7_4_m3b23f334cccd4484),
            (float)this.erosion.compute(local7_4_m3b23f334cccd4484),
            (float)this.depth.compute(local7_4_m3b23f334cccd4484),
            (float)this.weirdness.compute(local7_4_m3b23f334cccd4484)
         );
      }

      public BlockPos findSpawnPosition() {
         return this.spawnTarget.isEmpty() ? BlockPos.ZERO : Climate.findSpawnPosition(this.spawnTarget, this);
      }
   }

   static class SpawnFinder {
      private static final long MAX_RADIUS = 2048L;
      Climate.SpawnFinder.Result result;

      private void radialSearch(
         List<Climate.ParameterPoint> arg0_m646c784eb05b174f,
         Climate.Sampler arg1_m646c784eb05b174f,
         float arg2_m646c784eb05b174f,
         float arg3_m646c784eb05b174f
      ) {
         float local5_1_m646c784eb05b174f = 0.0F;
         float local6_2_m646c784eb05b174f = arg3_m646c784eb05b174f;
         BlockPos local7_3_m646c784eb05b174f = this.result.location();

         while (local6_2_m646c784eb05b174f <= arg2_m646c784eb05b174f) {
            int local8_4_m646c784eb05b174f = local7_3_m646c784eb05b174f.getX() + (int)(Math.sin(local5_1_m646c784eb05b174f) * local6_2_m646c784eb05b174f);
            int local9_5_m646c784eb05b174f = local7_3_m646c784eb05b174f.getZ() + (int)(Math.cos(local5_1_m646c784eb05b174f) * local6_2_m646c784eb05b174f);
            Climate.SpawnFinder.Result local10_6_m646c784eb05b174f = getSpawnPositionAndFitness(
               arg0_m646c784eb05b174f, arg1_m646c784eb05b174f, local8_4_m646c784eb05b174f, local9_5_m646c784eb05b174f
            );
            if (local10_6_m646c784eb05b174f.fitness() < this.result.fitness()) {
               this.result = local10_6_m646c784eb05b174f;
            }

            local5_1_m646c784eb05b174f += arg3_m646c784eb05b174f / local6_2_m646c784eb05b174f;
            if (local5_1_m646c784eb05b174f > Math.PI * 2) {
               local5_1_m646c784eb05b174f = 0.0F;
               local6_2_m646c784eb05b174f += arg3_m646c784eb05b174f;
            }
         }
      }

      private static Climate.SpawnFinder.Result getSpawnPositionAndFitness(
         List<Climate.ParameterPoint> arg0_mcfdf985259e35056, Climate.Sampler arg1_mcfdf985259e35056, int arg2_mcfdf985259e35056, int arg3_mcfdf985259e35056
      ) {
         Climate.TargetPoint local4_1_mcfdf985259e35056 = arg1_mcfdf985259e35056.sample(
            QuartPos.fromBlock(arg2_mcfdf985259e35056), 0, QuartPos.fromBlock(arg3_mcfdf985259e35056)
         );
         Climate.TargetPoint local5_2_mcfdf985259e35056 = new Climate.TargetPoint(
            local4_1_mcfdf985259e35056.temperature(),
            local4_1_mcfdf985259e35056.humidity(),
            local4_1_mcfdf985259e35056.continentalness(),
            local4_1_mcfdf985259e35056.erosion(),
            0L,
            local4_1_mcfdf985259e35056.weirdness()
         );
         long local6_3_mcfdf985259e35056 = Long.MAX_VALUE;

         for (Climate.ParameterPoint local9_5_mcfdf985259e35056 : arg0_mcfdf985259e35056) {
            local6_3_mcfdf985259e35056 = Math.min(local6_3_mcfdf985259e35056, local9_5_mcfdf985259e35056.fitness(local5_2_mcfdf985259e35056));
         }

         long local8_8_mcfdf985259e35056 = Mth.square((long)arg2_mcfdf985259e35056) + Mth.square((long)arg3_mcfdf985259e35056);
         long local10_9_mcfdf985259e35056 = local6_3_mcfdf985259e35056 * Mth.square(2048L) + local8_8_mcfdf985259e35056;
         return new Climate.SpawnFinder.Result(new BlockPos(arg2_mcfdf985259e35056, 0, arg3_mcfdf985259e35056), local10_9_mcfdf985259e35056);
      }

      SpawnFinder(List<Climate.ParameterPoint> arg0_mfde3433971642e11, Climate.Sampler arg1_mfde3433971642e11) {
         this.result = getSpawnPositionAndFitness(arg0_mfde3433971642e11, arg1_mfde3433971642e11, 0, 0);
         this.radialSearch(arg0_mfde3433971642e11, arg1_mfde3433971642e11, 2048.0F, 512.0F);
         this.radialSearch(arg0_mfde3433971642e11, arg1_mfde3433971642e11, 512.0F, 32.0F);
      }

      record Result(BlockPos location, long fitness) {
      }
   }

   public record TargetPoint(long temperature, long humidity, long continentalness, long erosion, long depth, long weirdness) {
      @VisibleForTesting
      protected long[] toParameterArray() {
         return new long[]{this.temperature, this.humidity, this.continentalness, this.erosion, this.depth, this.weirdness, 0L};
      }
   }
}
