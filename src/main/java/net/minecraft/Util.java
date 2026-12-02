package net.minecraft;

import com.google.common.base.Ticker;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.MoreExecutors;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.jtracy.TracyClient;
import com.mojang.jtracy.Zone;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceImmutableList;
import it.unimi.dsi.fastutil.objects.ReferenceList;
import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.security.AccessController;
import java.security.PrivilegedActionException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SingleKeyCache;
import net.minecraft.util.TimeSource;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.block.state.properties.Property;
import org.slf4j.Logger;
import net.minecraft.DefaultUncaughtExceptionHandler;

public class Util {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int DEFAULT_MAX_THREADS = 255;
   private static final int DEFAULT_SAFE_FILE_OPERATION_RETRIES = 10;
   private static final String MAX_THREADS_SYSTEM_PROPERTY = "max.bg.threads";
   private static final TracingExecutor BACKGROUND_EXECUTOR = makeExecutor("Main");
   private static final TracingExecutor IO_POOL = makeIoExecutor("IO-Worker-", false);
   private static final TracingExecutor DOWNLOAD_POOL = makeIoExecutor("Download-", true);
   private static final DateTimeFormatter FILENAME_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss", Locale.ROOT);
   public static final int LINEAR_LOOKUP_THRESHOLD = 8;
   private static final Set<String> ALLOWED_UNTRUSTED_LINK_PROTOCOLS = Set.of("http", "https");
   public static final long NANOS_PER_MILLI = 1000000L;
   public static TimeSource.NanoTimeSource timeSource = System::nanoTime;
   public static final Ticker TICKER = new Ticker() {
      @Override
      public long read() {
         return Util.timeSource.getAsLong();
      }
   };
   public static final UUID NIL_UUID = new UUID(0L, 0L);
   public static final FileSystemProvider ZIP_FILE_SYSTEM_PROVIDER = FileSystemProvider.installedProviders()
      .stream()
      .filter(arg0_m2c6a474ceefd7bc9 -> arg0_m2c6a474ceefd7bc9.getScheme().equalsIgnoreCase("jar"))
      .findFirst()
      .orElseThrow(() -> new IllegalStateException("No jar file system provider found"));
   private static Consumer<String> thePauser = arg0_me2f5de7dd5b15692 -> {};

   public static DataResult<int[]> fixedSize(IntStream arg0_m5ce04a9a4c912956, int arg1_m5ce04a9a4c912956) {
      int[] local2_1_m5ce04a9a4c912956 = arg0_m5ce04a9a4c912956.limit(arg1_m5ce04a9a4c912956 + 1).toArray();
      if (local2_1_m5ce04a9a4c912956.length != arg1_m5ce04a9a4c912956) {
         Supplier<String> local3_2_m5ce04a9a4c912956 = () -> "Input is not a list of " + arg1_m5ce04a9a4c912956 + " ints";
         return local2_1_m5ce04a9a4c912956.length >= arg1_m5ce04a9a4c912956
            ? DataResult.error(local3_2_m5ce04a9a4c912956, Arrays.copyOf(local2_1_m5ce04a9a4c912956, arg1_m5ce04a9a4c912956))
            : DataResult.error(local3_2_m5ce04a9a4c912956);
      } else {
         return DataResult.success(local2_1_m5ce04a9a4c912956);
      }
   }

   public static String describeError(Throwable arg0_md908456eb8bebed5) {
      if (arg0_md908456eb8bebed5.getCause() != null) {
         return describeError(arg0_md908456eb8bebed5.getCause());
      } else {
         return arg0_md908456eb8bebed5.getMessage() != null ? arg0_md908456eb8bebed5.getMessage() : arg0_md908456eb8bebed5.toString();
      }
   }

   public static long getMillis() {
      return getNanos() / 1000000L;
   }

   public static void startTimerHackThread() {
      Thread local0_0_m4358be15136b8c3d = new Thread("Timer hack thread") {
         @Override
         public void run() {
            while (true) {
               try {
                  Thread.sleep(2147483647L);
               } catch (InterruptedException var2) {
                  Util.LOGGER.warn("Timer hack thread interrupted, that really should not happen");
                  return;
               }
            }
         }
      };
      local0_0_m4358be15136b8c3d.setDaemon(true);
      local0_0_m4358be15136b8c3d.setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(LOGGER));
      local0_0_m4358be15136b8c3d.start();
   }

   public static <T> void shuffle(List<T> arg0_m5c5eef3337be571c, RandomSource arg1_m5c5eef3337be571c) {
      int local2_1_m5c5eef3337be571c = arg0_m5c5eef3337be571c.size();

      for (int local3_2_m5c5eef3337be571c = local2_1_m5c5eef3337be571c; local3_2_m5c5eef3337be571c > 1; local3_2_m5c5eef3337be571c--) {
         int local4_3_m5c5eef3337be571c = arg1_m5c5eef3337be571c.nextInt(local3_2_m5c5eef3337be571c);
         arg0_m5c5eef3337be571c.set(
            local3_2_m5c5eef3337be571c - 1, arg0_m5c5eef3337be571c.set(local4_3_m5c5eef3337be571c, arg0_m5c5eef3337be571c.get(local3_2_m5c5eef3337be571c - 1))
         );
      }
   }

   public static String sanitizeName(String arg0_m1dc6a2f6629cc41b, CharPredicate arg1_m1dc6a2f6629cc41b) {
      return arg0_m1dc6a2f6629cc41b.toLowerCase(Locale.ROOT)
         .chars()
         .mapToObj(arg1_m743f5506dab92654 -> arg1_m1dc6a2f6629cc41b.test((char)arg1_m743f5506dab92654) ? Character.toString((char)arg1_m743f5506dab92654) : "_")
         .collect(Collectors.joining());
   }

   public static <T> Optional<T> ifElse(Optional<T> arg0_mb0c7c06e72e23be4, Consumer<T> arg1_mb0c7c06e72e23be4, Runnable arg2_mb0c7c06e72e23be4) {
      if (arg0_mb0c7c06e72e23be4.isPresent()) {
         arg1_mb0c7c06e72e23be4.accept(arg0_mb0c7c06e72e23be4.get());
      } else {
         arg2_mb0c7c06e72e23be4.run();
      }

      return arg0_mb0c7c06e72e23be4;
   }

   public static DataResult<long[]> fixedSize(LongStream arg0_m04569cf56e640a96, int arg1_m04569cf56e640a96) {
      long[] local2_1_m04569cf56e640a96 = arg0_m04569cf56e640a96.limit(arg1_m04569cf56e640a96 + 1).toArray();
      if (local2_1_m04569cf56e640a96.length != arg1_m04569cf56e640a96) {
         Supplier<String> local3_2_m04569cf56e640a96 = () -> "Input is not a list of " + arg1_m04569cf56e640a96 + " longs";
         return local2_1_m04569cf56e640a96.length >= arg1_m04569cf56e640a96
            ? DataResult.error(local3_2_m04569cf56e640a96, Arrays.copyOf(local2_1_m04569cf56e640a96, arg1_m04569cf56e640a96))
            : DataResult.error(local3_2_m04569cf56e640a96);
      } else {
         return DataResult.success(local2_1_m04569cf56e640a96);
      }
   }

   public static <T> List<T> shuffledCopy(T[] arg0_mdd31b8532500ae66, RandomSource arg1_mdd31b8532500ae66) {
      ObjectArrayList<T> local2_1_mdd31b8532500ae66 = new ObjectArrayList<>(arg0_mdd31b8532500ae66);
      shuffle(local2_1_mdd31b8532500ae66, arg1_mdd31b8532500ae66);
      return local2_1_mdd31b8532500ae66;
   }

   public static <V> CompletableFuture<List<V>> sequenceFailFastAndCancel(List<? extends CompletableFuture<? extends V>> arg0_m0e7ca647af9f1bbd) {
      CompletableFuture<List<V>> local1_1_m0e7ca647af9f1bbd = new CompletableFuture<>();
      return fallibleSequence(arg0_m0e7ca647af9f1bbd, arg2_m89986b5609c81ec3 -> {
         if (local1_1_m0e7ca647af9f1bbd.completeExceptionally(arg2_m89986b5609c81ec3)) {
            for (CompletableFuture<? extends V> local4_2_m89986b5609c81ec3 : arg0_m0e7ca647af9f1bbd) {
               local4_2_m89986b5609c81ec3.cancel(true);
            }
         }
      }).applyToEither(local1_1_m0e7ca647af9f1bbd, Function.identity());
   }

   public static <T> Predicate<T> allOf(Predicate<? super T> arg0_m10ca70352ba3b4e4, Predicate<? super T> arg1_m10ca70352ba3b4e4) {
      return arg2_me45b7a7b4b46195a -> arg0_m10ca70352ba3b4e4.test(arg2_me45b7a7b4b46195a) && arg1_m10ca70352ba3b4e4.test(arg2_me45b7a7b4b46195a);
   }

   public static void logAndPauseIfInIde(String arg0_md2817f0e68bcd553) {
      LOGGER.error(arg0_md2817f0e68bcd553);
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         doPause(arg0_md2817f0e68bcd553);
      }
   }

   public static void copyBetweenDirs(Path arg0_mab23dc3c2c2aff3c, Path arg1_mab23dc3c2c2aff3c, Path arg2_mab23dc3c2c2aff3c) throws IOException {
      Path local3_1_mab23dc3c2c2aff3c = arg0_mab23dc3c2c2aff3c.relativize(arg2_mab23dc3c2c2aff3c);
      Path local4_2_mab23dc3c2c2aff3c = arg1_mab23dc3c2c2aff3c.resolve(local3_1_mab23dc3c2c2aff3c);
      Files.copy(arg2_mab23dc3c2c2aff3c, local4_2_mab23dc3c2c2aff3c);
   }

   public static <T> DataResult<List<T>> fixedSize(List<T> arg0_m75d98a3765ffe613, int arg1_m75d98a3765ffe613) {
      if (arg0_m75d98a3765ffe613.size() != arg1_m75d98a3765ffe613) {
         Supplier<String> local2_1_m75d98a3765ffe613 = () -> "Input is not a list of " + arg1_m75d98a3765ffe613 + " elements";
         return arg0_m75d98a3765ffe613.size() >= arg1_m75d98a3765ffe613
            ? DataResult.error(local2_1_m75d98a3765ffe613, arg0_m75d98a3765ffe613.subList(0, arg1_m75d98a3765ffe613))
            : DataResult.error(local2_1_m75d98a3765ffe613);
      } else {
         return DataResult.success(arg0_m75d98a3765ffe613);
      }
   }

   public static Util.OS getPlatform() {
      String local0_0_me82ed5322ea00dc9 = System.getProperty("os.name").toLowerCase(Locale.ROOT);
      if (local0_0_me82ed5322ea00dc9.contains("win")) {
         return Util.OS.WINDOWS;
      } else if (local0_0_me82ed5322ea00dc9.contains("mac")) {
         return Util.OS.OSX;
      } else if (local0_0_me82ed5322ea00dc9.contains("solaris")) {
         return Util.OS.SOLARIS;
      } else if (local0_0_me82ed5322ea00dc9.contains("sunos")) {
         return Util.OS.SOLARIS;
      } else if (local0_0_me82ed5322ea00dc9.contains("linux")) {
         return Util.OS.LINUX;
      } else {
         return local0_0_me82ed5322ea00dc9.contains("unix") ? Util.OS.LINUX : Util.OS.UNKNOWN;
      }
   }

   public static <T extends Throwable> T pauseInIde(T arg0_m0139b84afd87ea4b) {
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         LOGGER.error("Trying to throw a fatal exception, pausing in IDE", arg0_m0139b84afd87ea4b);
         doPause(arg0_m0139b84afd87ea4b.getMessage());
      }

      return arg0_m0139b84afd87ea4b;
   }

   public static <T> T make(Supplier<T> arg0_m689b4e16cce53cb8) {
      return arg0_m689b4e16cce53cb8.get();
   }

   @SafeVarargs
   public static <T> Predicate<T> anyOf(Predicate<? super T>... arg0_mda8d33b57d5586ef) {
      return arg1_m725ad4c0c93c450f -> {
         for (Predicate<? super T> local5_2_m725ad4c0c93c450f : arg0_mda8d33b57d5586ef) {
            if (local5_2_m725ad4c0c93c450f.test(arg1_m725ad4c0c93c450f)) {
               return true;
            }
         }

         return false;
      };
   }

   public static <K, V> Map<K, V> copyAndPut(Map<K, V> arg0_mdbb4ab714f7c358a, K arg1_mdbb4ab714f7c358a, V arg2_mdbb4ab714f7c358a) {
      return ImmutableMap.<K, V>builderWithExpectedSize(arg0_mdbb4ab714f7c358a.size() + 1)
         .putAll(arg0_mdbb4ab714f7c358a)
         .put(arg1_mdbb4ab714f7c358a, arg2_mdbb4ab714f7c358a)
         .buildKeepingLast();
   }

   public static <T> Predicate<T> anyOf(
      Predicate<? super T> arg0_m0cccf8968757c8de,
      Predicate<? super T> arg1_m0cccf8968757c8de,
      Predicate<? super T> arg2_m0cccf8968757c8de,
      Predicate<? super T> arg3_m0cccf8968757c8de
   ) {
      return arg4_m76e84a5c1cc59399 -> arg0_m0cccf8968757c8de.test(arg4_m76e84a5c1cc59399)
         || arg1_m0cccf8968757c8de.test(arg4_m76e84a5c1cc59399)
         || arg2_m0cccf8968757c8de.test(arg4_m76e84a5c1cc59399)
         || arg3_m0cccf8968757c8de.test(arg4_m76e84a5c1cc59399);
   }

   public static <T> T getRandom(T[] arg0_m96cd32b280dc8ccc, RandomSource arg1_m96cd32b280dc8ccc) {
      return arg0_m96cd32b280dc8ccc[arg1_m96cd32b280dc8ccc.nextInt(arg0_m96cd32b280dc8ccc.length)];
   }

   public static IntArrayList toShuffledList(IntStream arg0_mddf5ff9cc216c558, RandomSource arg1_mddf5ff9cc216c558) {
      IntArrayList local2_1_mddf5ff9cc216c558 = IntArrayList.wrap(arg0_mddf5ff9cc216c558.toArray());
      int local3_2_mddf5ff9cc216c558 = local2_1_mddf5ff9cc216c558.size();

      for (int local4_3_mddf5ff9cc216c558 = local3_2_mddf5ff9cc216c558; local4_3_mddf5ff9cc216c558 > 1; local4_3_mddf5ff9cc216c558--) {
         int local5_4_mddf5ff9cc216c558 = arg1_mddf5ff9cc216c558.nextInt(local4_3_mddf5ff9cc216c558);
         local2_1_mddf5ff9cc216c558.set(
            local4_3_mddf5ff9cc216c558 - 1,
            local2_1_mddf5ff9cc216c558.set(local5_4_mddf5ff9cc216c558, local2_1_mddf5ff9cc216c558.getInt(local4_3_mddf5ff9cc216c558 - 1))
         );
      }

      return local2_1_mddf5ff9cc216c558;
   }

   @Nullable
   public static Type<?> fetchChoiceType(TypeReference arg0_ma7738bd8ee2e89b5, String arg1_ma7738bd8ee2e89b5) {
      return !SharedConstants.CHECK_DATA_FIXER_SCHEMA ? null : doFetchChoiceType(arg0_ma7738bd8ee2e89b5, arg1_ma7738bd8ee2e89b5);
   }

   public static <T> List<T> copyAndAdd(List<T> arg0_m208102ebaa76f9bf, T arg1_m208102ebaa76f9bf) {
      return ImmutableList.<T>builderWithExpectedSize(arg0_m208102ebaa76f9bf.size() + 1).addAll(arg0_m208102ebaa76f9bf).add(arg1_m208102ebaa76f9bf).build();
   }

   public static <T> T findPreviousInIterable(Iterable<T> arg0_m9bc685338a61f674, @Nullable T arg1_m9bc685338a61f674) {
      Iterator<T> local2_1_m9bc685338a61f674 = arg0_m9bc685338a61f674.iterator();
      T local3_2_m9bc685338a61f674 = null;

      while (local2_1_m9bc685338a61f674.hasNext()) {
         T local4_3_m9bc685338a61f674 = local2_1_m9bc685338a61f674.next();
         if (local4_3_m9bc685338a61f674 == arg1_m9bc685338a61f674) {
            if (local3_2_m9bc685338a61f674 == null) {
               local3_2_m9bc685338a61f674 = local2_1_m9bc685338a61f674.hasNext() ? Iterators.getLast(local2_1_m9bc685338a61f674) : arg1_m9bc685338a61f674;
            }
            break;
         }

         local3_2_m9bc685338a61f674 = local4_3_m9bc685338a61f674;
      }

      return local3_2_m9bc685338a61f674;
   }

   private static TracingExecutor makeIoExecutor(String arg0_m18ae9e0857dc4b85, boolean arg1_m18ae9e0857dc4b85) {
      AtomicInteger local2_1_m18ae9e0857dc4b85 = new AtomicInteger(1);
      return new TracingExecutor(Executors.newCachedThreadPool(arg3_m012c6a18013e38bf -> {
         Thread local4_1_m012c6a18013e38bf = new Thread(arg3_m012c6a18013e38bf);
         String local5_2_m012c6a18013e38bf = arg0_m18ae9e0857dc4b85 + local2_1_m18ae9e0857dc4b85.getAndIncrement();
         TracyClient.setThreadName(local5_2_m012c6a18013e38bf, arg0_m18ae9e0857dc4b85.hashCode());
         local4_1_m012c6a18013e38bf.setName(local5_2_m012c6a18013e38bf);
         local4_1_m012c6a18013e38bf.setDaemon(arg1_m18ae9e0857dc4b85);
         local4_1_m012c6a18013e38bf.setUncaughtExceptionHandler(Util::onThreadException);
         return local4_1_m012c6a18013e38bf;
      }));
   }

   public static <T> Typed<T> readTypedOrThrow(Type<T> arg0_mb82581a986cca3cb, Dynamic<?> arg1_mb82581a986cca3cb) {
      return readTypedOrThrow(arg0_mb82581a986cca3cb, arg1_mb82581a986cca3cb, false);
   }

   public static <T> Predicate<T> allOf(List<? extends Predicate<? super T>> arg0_me1919eb8fa80141d) {
      return switch (arg0_me1919eb8fa80141d.size()) {
         case 0 -> allOf();
         case 1 -> allOf((Predicate<? super T>)arg0_me1919eb8fa80141d.get(0));
         case 2 -> allOf((Predicate<? super T>)arg0_me1919eb8fa80141d.get(0), (Predicate<? super T>)arg0_me1919eb8fa80141d.get(1));
         case 3 -> allOf(
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(0),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(1),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(2)
         );
         case 4 -> allOf(
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(0),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(1),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(2),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(3)
         );
         case 5 -> allOf(
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(0),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(1),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(2),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(3),
            (Predicate<? super T>)arg0_me1919eb8fa80141d.get(4)
         );
         default -> {
            Predicate<? super T>[] local1_8_me1919eb8fa80141d = arg0_me1919eb8fa80141d.toArray(Predicate[]::new);
            yield allOf(local1_8_me1919eb8fa80141d);
         }
      };
   }

   public static <T> T lastOf(List<T> arg0_mc7754c310b0dbfc8) {
      return arg0_mc7754c310b0dbfc8.get(arg0_mc7754c310b0dbfc8.size() - 1);
   }

   public static <T> Supplier<T> name(Supplier<T> arg0_m0c8e45f4ffbfce61, Supplier<String> arg1_m0c8e45f4ffbfce61) {
      return arg0_m0c8e45f4ffbfce61;
   }

   public static String makeDescriptionId(String arg0_m641013428386ec86, @Nullable ResourceLocation arg1_m641013428386ec86) {
      return arg1_m641013428386ec86 == null
         ? arg0_m641013428386ec86 + ".unregistered_sadface"
         : arg0_m641013428386ec86 + "." + arg1_m641013428386ec86.getNamespace() + "." + arg1_m641013428386ec86.getPath().replace('/', '.');
   }

   public static <T extends Comparable<T>> String getPropertyName(Property<T> arg0_mfe18829e8c7224bc, Object arg1_mfe18829e8c7224bc) {
      return arg0_mfe18829e8c7224bc.getName((T)arg1_mfe18829e8c7224bc);
   }

   public static void runNamed(Runnable arg0_m8fc7ba8f5e71fd3d, String arg1_m8fc7ba8f5e71fd3d) {
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         Thread local2_1_m8fc7ba8f5e71fd3d = Thread.currentThread();
         String local3_2_m8fc7ba8f5e71fd3d = local2_1_m8fc7ba8f5e71fd3d.getName();
         local2_1_m8fc7ba8f5e71fd3d.setName(arg1_m8fc7ba8f5e71fd3d);

         try (Zone local4_4_m8fc7ba8f5e71fd3d = TracyClient.beginZone(arg1_m8fc7ba8f5e71fd3d, SharedConstants.IS_RUNNING_IN_IDE)) {
            arg0_m8fc7ba8f5e71fd3d.run();
         } finally {
            local2_1_m8fc7ba8f5e71fd3d.setName(local3_2_m8fc7ba8f5e71fd3d);
         }
      } else {
         try (Zone local2_16_m8fc7ba8f5e71fd3d = TracyClient.beginZone(arg1_m8fc7ba8f5e71fd3d, SharedConstants.IS_RUNNING_IN_IDE)) {
            arg0_m8fc7ba8f5e71fd3d.run();
         }
      }
   }

   @Nullable
   private static Type<?> doFetchChoiceType(TypeReference arg0_mb57762606f8a7626, String arg1_mb57762606f8a7626) {
      Type<?> local2_1_mb57762606f8a7626 = null;

      try {
         local2_1_mb57762606f8a7626 = DataFixers.getDataFixer()
            .getSchema(DataFixUtils.makeKey(SharedConstants.getCurrentVersion().getDataVersion().getVersion()))
            .getChoiceType(arg0_mb57762606f8a7626, arg1_mb57762606f8a7626);
      } catch (IllegalArgumentException local3_4_mb57762606f8a7626) {
         LOGGER.error("No data fixer registered for {}", arg1_mb57762606f8a7626);
         if (SharedConstants.IS_RUNNING_IN_IDE) {
            throw local3_4_mb57762606f8a7626;
         }
      }

      return local2_1_mb57762606f8a7626;
   }

   public static TracingExecutor ioPool() {
      return IO_POOL;
   }

   public static int offsetByCodepoints(String arg0_m19fc6fb7c6367c99, int arg1_m19fc6fb7c6367c99, int arg2_m19fc6fb7c6367c99) {
      int local3_1_m19fc6fb7c6367c99 = arg0_m19fc6fb7c6367c99.length();
      if (arg2_m19fc6fb7c6367c99 >= 0) {
         for (int local4_2_m19fc6fb7c6367c99 = 0;
            arg1_m19fc6fb7c6367c99 < local3_1_m19fc6fb7c6367c99 && local4_2_m19fc6fb7c6367c99 < arg2_m19fc6fb7c6367c99;
            local4_2_m19fc6fb7c6367c99++
         ) {
            if (Character.isHighSurrogate(arg0_m19fc6fb7c6367c99.charAt(arg1_m19fc6fb7c6367c99++))
               && arg1_m19fc6fb7c6367c99 < local3_1_m19fc6fb7c6367c99
               && Character.isLowSurrogate(arg0_m19fc6fb7c6367c99.charAt(arg1_m19fc6fb7c6367c99))) {
               arg1_m19fc6fb7c6367c99++;
            }
         }
      } else {
         for (int local4_6_m19fc6fb7c6367c99 = arg2_m19fc6fb7c6367c99;
            arg1_m19fc6fb7c6367c99 > 0 && local4_6_m19fc6fb7c6367c99 < 0;
            local4_6_m19fc6fb7c6367c99++
         ) {
            arg1_m19fc6fb7c6367c99--;
            if (Character.isLowSurrogate(arg0_m19fc6fb7c6367c99.charAt(arg1_m19fc6fb7c6367c99))
               && arg1_m19fc6fb7c6367c99 > 0
               && Character.isHighSurrogate(arg0_m19fc6fb7c6367c99.charAt(arg1_m19fc6fb7c6367c99 - 1))) {
               arg1_m19fc6fb7c6367c99--;
            }
         }
      }

      return arg1_m19fc6fb7c6367c99;
   }

   public static <V> CompletableFuture<List<V>> sequence(List<? extends CompletableFuture<V>> arg0_m818c7f07da020ad5) {
      if (arg0_m818c7f07da020ad5.isEmpty()) {
         return CompletableFuture.completedFuture(List.of());
      }

      if (arg0_m818c7f07da020ad5.size() == 1) {
         return arg0_m818c7f07da020ad5.get(0).thenApply(List::of);
      }

      CompletableFuture<Void> local1_3_m818c7f07da020ad5 = CompletableFuture.allOf(arg0_m818c7f07da020ad5.toArray(new CompletableFuture[0]));
      return local1_3_m818c7f07da020ad5.thenApply(arg1_m8644fd0fc63e7063 -> arg0_m818c7f07da020ad5.stream().map(CompletableFuture::join).toList());
   }

   private static TracingExecutor makeExecutor(String arg0_mb2681fd3766bd60d) {
      int local1_1_mb2681fd3766bd60d = maxAllowedExecutorThreads();
      ExecutorService local2_2_mb2681fd3766bd60d;
      if (local1_1_mb2681fd3766bd60d <= 0) {
         local2_2_mb2681fd3766bd60d = MoreExecutors.newDirectExecutorService();
      } else {
         AtomicInteger local3_4_mb2681fd3766bd60d = new AtomicInteger(1);
         local2_2_mb2681fd3766bd60d = new ForkJoinPool(local1_1_mb2681fd3766bd60d, arg2_me892e6422b239bdb -> {
            final String local3_1_me892e6422b239bdb = "Worker-" + arg0_mb2681fd3766bd60d + "-" + local3_4_mb2681fd3766bd60d.getAndIncrement();
            ForkJoinWorkerThread local4_2_me892e6422b239bdb = new ForkJoinWorkerThread(arg2_me892e6422b239bdb) {
               @Override
               protected void onStart() {
                  TracyClient.setThreadName(local3_1_me892e6422b239bdb, arg0_mb2681fd3766bd60d.hashCode());
                  super.onStart();
               }

               @Override
               protected void onTermination(Throwable var1) {
                  if (var1 != null) {
                     Util.LOGGER.warn("{} died", this.getName(), var1);
                  } else {
                     Util.LOGGER.debug("{} shutdown", this.getName());
                  }

                  super.onTermination(var1);
               }
            };
            local4_2_me892e6422b239bdb.setName(local3_1_me892e6422b239bdb);
            return local4_2_me892e6422b239bdb;
         }, Util::onThreadException, true);
      }

      return new TracingExecutor(local2_2_mb2681fd3766bd60d);
   }

   public static String getFilenameFormattedDateTime() {
      return FILENAME_DATE_TIME_FORMATTER.format(ZonedDateTime.now());
   }

   private static BooleanSupplier createFileDeletedCheck(final Path arg0_mef5404dba9cf48f4) {
      return new BooleanSupplier() {
         @Override
         public String toString() {
            return "verify that " + arg0_mef5404dba9cf48f4 + " is deleted";
         }

         @Override
         public boolean getAsBoolean() {
            return !Files.exists(arg0_mef5404dba9cf48f4);
         }
      };
   }

   public static <T> CompletableFuture<T> blockUntilDone(Function<Executor, CompletableFuture<T>> arg0_m69c5816fbe9d7e2d) {
      return blockUntilDone(arg0_m69c5816fbe9d7e2d, CompletableFuture::isDone);
   }

   public static <T> List<T> shuffledCopy(ObjectArrayList<T> arg0_m51434c090e0ec7f1, RandomSource arg1_m51434c090e0ec7f1) {
      ObjectArrayList<T> local2_1_m51434c090e0ec7f1 = new ObjectArrayList<>(arg0_m51434c090e0ec7f1);
      shuffle(local2_1_m51434c090e0ec7f1, arg1_m51434c090e0ec7f1);
      return local2_1_m51434c090e0ec7f1;
   }

   private static void doPause(String arg0_m0f9c25fb3e343cd1) {
      Instant local1_1_m0f9c25fb3e343cd1 = Instant.now();
      LOGGER.warn("Did you remember to set a breakpoint here?");
      boolean local2_4_m0f9c25fb3e343cd1 = Duration.between(local1_1_m0f9c25fb3e343cd1, Instant.now()).toMillis() > 500L;
      if (!local2_4_m0f9c25fb3e343cd1) {
         thePauser.accept(arg0_m0f9c25fb3e343cd1);
      }
   }

   public static void shutdownExecutors() {
      BACKGROUND_EXECUTOR.shutdownAndAwait(3L, TimeUnit.SECONDS);
      IO_POOL.shutdownAndAwait(3L, TimeUnit.SECONDS);
   }

   public static <T> List<T> copyAndAdd(T arg0_me2784bb05f5df467, List<T> arg1_me2784bb05f5df467) {
      return ImmutableList.<T>builderWithExpectedSize(arg1_me2784bb05f5df467.size() + 1).add(arg0_me2784bb05f5df467).addAll(arg1_me2784bb05f5df467).build();
   }

   public static <T> ToIntFunction<T> createIndexLookup(List<T> arg0_m856a2928ae9c50b6) {
      int local1_1_m856a2928ae9c50b6 = arg0_m856a2928ae9c50b6.size();
      if (local1_1_m856a2928ae9c50b6 < 8) {
         return arg0_m856a2928ae9c50b6::indexOf;
      }

      Object2IntMap<T> local2_3_m856a2928ae9c50b6 = new Object2IntOpenHashMap<>(local1_1_m856a2928ae9c50b6);
      local2_3_m856a2928ae9c50b6.defaultReturnValue(-1);

      for (int local3_4_m856a2928ae9c50b6 = 0; local3_4_m856a2928ae9c50b6 < local1_1_m856a2928ae9c50b6; local3_4_m856a2928ae9c50b6++) {
         local2_3_m856a2928ae9c50b6.put(arg0_m856a2928ae9c50b6.get(local3_4_m856a2928ae9c50b6), local3_4_m856a2928ae9c50b6);
      }

      return local2_3_m856a2928ae9c50b6;
   }

   public static <T> Predicate<T> allOf() {
      return arg0_m791b75ca425e5e24 -> true;
   }

   public static <T> Predicate<T> allOf(Predicate<? super T> arg0_m3859242b37b50f43) {
      return (Predicate<T>)arg0_m3859242b37b50f43;
   }

   public static <T> Predicate<T> anyOf(List<? extends Predicate<? super T>> arg0_m90b09f8bf1c08f0e) {
      return switch (arg0_m90b09f8bf1c08f0e.size()) {
         case 0 -> anyOf();
         case 1 -> anyOf((Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(0));
         case 2 -> anyOf((Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(0), (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(1));
         case 3 -> anyOf(
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(0),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(1),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(2)
         );
         case 4 -> anyOf(
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(0),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(1),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(2),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(3)
         );
         case 5 -> anyOf(
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(0),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(1),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(2),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(3),
            (Predicate<? super T>)arg0_m90b09f8bf1c08f0e.get(4)
         );
         default -> {
            Predicate<? super T>[] local1_8_m90b09f8bf1c08f0e = arg0_m90b09f8bf1c08f0e.toArray(Predicate[]::new);
            yield anyOf(local1_8_m90b09f8bf1c08f0e);
         }
      };
   }

   public static int getRandom(int[] arg0_m833fe819313b1b6d, RandomSource arg1_m833fe819313b1b6d) {
      return arg0_m833fe819313b1b6d[arg1_m833fe819313b1b6d.nextInt(arg0_m833fe819313b1b6d.length)];
   }

   public static <K extends Enum<K>, V> EnumMap<K, V> makeEnumMap(Class<K> arg0_m84d90549a1322c45, Function<K, V> arg1_m84d90549a1322c45) {
      EnumMap<K, V> local2_1_m84d90549a1322c45 = new EnumMap<>(arg0_m84d90549a1322c45);

      for (K local6_3_m84d90549a1322c45 : arg0_m84d90549a1322c45.getEnumConstants()) {
         local2_1_m84d90549a1322c45.put(local6_3_m84d90549a1322c45, arg1_m84d90549a1322c45.apply(local6_3_m84d90549a1322c45));
      }

      return local2_1_m84d90549a1322c45;
   }

   public static URI parseAndValidateUntrustedUri(String arg0_md6e0ce5f264613e4) throws URISyntaxException {
      URI local1_1_md6e0ce5f264613e4 = new URI(arg0_md6e0ce5f264613e4);
      String local2_2_md6e0ce5f264613e4 = local1_1_md6e0ce5f264613e4.getScheme();
      if (local2_2_md6e0ce5f264613e4 == null) {
         throw new URISyntaxException(arg0_md6e0ce5f264613e4, "Missing protocol in URI: " + arg0_md6e0ce5f264613e4);
      } else {
         String local3_4_md6e0ce5f264613e4 = local2_2_md6e0ce5f264613e4.toLowerCase(Locale.ROOT);
         if (!ALLOWED_UNTRUSTED_LINK_PROTOCOLS.contains(local3_4_md6e0ce5f264613e4)) {
            throw new URISyntaxException(arg0_md6e0ce5f264613e4, "Unsupported protocol in URI: " + arg0_md6e0ce5f264613e4);
         } else {
            return local1_1_md6e0ce5f264613e4;
         }
      }
   }

   public static long getEpochMillis() {
      return Instant.now().toEpochMilli();
   }

   public static <T> Predicate<T> anyOf(
      Predicate<? super T> arg0_m8adb67f69f4c8bc4, Predicate<? super T> arg1_m8adb67f69f4c8bc4, Predicate<? super T> arg2_m8adb67f69f4c8bc4
   ) {
      return arg3_mf62de70e7d01bd6d -> arg0_m8adb67f69f4c8bc4.test(arg3_mf62de70e7d01bd6d)
         || arg1_m8adb67f69f4c8bc4.test(arg3_mf62de70e7d01bd6d)
         || arg2_m8adb67f69f4c8bc4.test(arg3_mf62de70e7d01bd6d);
   }

   public static void setPause(Consumer<String> arg0_mb30dc93162167a0f) {
      thePauser = arg0_mb30dc93162167a0f;
   }

   public static <T, R> Function<T, R> memoize(final Function<T, R> arg0_me0703bc584174069) {
      return new Function<T, R>() {
         private final Map<T, R> cache = new ConcurrentHashMap<>();

         @Override
         public R apply(T var1) {
            return this.cache.computeIfAbsent((T)var1, arg0_me0703bc584174069);
         }

         @Override
         public String toString() {
            return "memoize/1[function=" + arg0_me0703bc584174069 + ", size=" + this.cache.size() + "]";
         }
      };
   }

   public static <T> T getRandom(List<T> arg0_m1b97d54c1643dd34, RandomSource arg1_m1b97d54c1643dd34) {
      return arg0_m1b97d54c1643dd34.get(arg1_m1b97d54c1643dd34.nextInt(arg0_m1b97d54c1643dd34.size()));
   }

   private static BooleanSupplier createFileCreatedCheck(final Path arg0_m7685d12b07652233) {
      return new BooleanSupplier() {
         @Override
         public String toString() {
            return "verify that " + arg0_m7685d12b07652233 + " is present";
         }

         @Override
         public boolean getAsBoolean() {
            return Files.isRegularFile(arg0_m7685d12b07652233);
         }
      };
   }

   public static <T> ToIntFunction<T> createIndexIdentityLookup(List<T> arg0_m6890cac6dcf374b1) {
      int local1_1_m6890cac6dcf374b1 = arg0_m6890cac6dcf374b1.size();
      if (local1_1_m6890cac6dcf374b1 < 8) {
         ReferenceList<T> local2_2_m6890cac6dcf374b1 = new ReferenceImmutableList<>(arg0_m6890cac6dcf374b1);
         return local2_2_m6890cac6dcf374b1::indexOf;
      }

      Reference2IntMap<T> local2_4_m6890cac6dcf374b1 = new Reference2IntOpenHashMap<>(local1_1_m6890cac6dcf374b1);
      local2_4_m6890cac6dcf374b1.defaultReturnValue(-1);

      for (int local3_5_m6890cac6dcf374b1 = 0; local3_5_m6890cac6dcf374b1 < local1_1_m6890cac6dcf374b1; local3_5_m6890cac6dcf374b1++) {
         local2_4_m6890cac6dcf374b1.put(arg0_m6890cac6dcf374b1.get(local3_5_m6890cac6dcf374b1), local3_5_m6890cac6dcf374b1);
      }

      return local2_4_m6890cac6dcf374b1;
   }

   public static <T> Predicate<T> anyOf() {
      return arg0_m93ab35aa2927ed37 -> false;
   }

   public static Stream<String> getVmArguments() {
      RuntimeMXBean local0_0_m95940c8e93ab8488 = ManagementFactory.getRuntimeMXBean();
      return local0_0_m95940c8e93ab8488.getInputArguments().stream().filter(arg0_m6ed3fb31e9ce1187 -> arg0_m6ed3fb31e9ce1187.startsWith("-X"));
   }

   public static <T> boolean isSymmetrical(int arg0_m60a0b8658391f08a, int arg1_m60a0b8658391f08a, List<T> arg2_m60a0b8658391f08a) {
      if (arg0_m60a0b8658391f08a == 1) {
         return true;
      }

      int local3_2_m60a0b8658391f08a = arg0_m60a0b8658391f08a / 2;

      for (int local4_3_m60a0b8658391f08a = 0; local4_3_m60a0b8658391f08a < arg1_m60a0b8658391f08a; local4_3_m60a0b8658391f08a++) {
         for (int local5_4_m60a0b8658391f08a = 0; local5_4_m60a0b8658391f08a < local3_2_m60a0b8658391f08a; local5_4_m60a0b8658391f08a++) {
            int local6_5_m60a0b8658391f08a = arg0_m60a0b8658391f08a - 1 - local5_4_m60a0b8658391f08a;
            T local7_6_m60a0b8658391f08a = arg2_m60a0b8658391f08a.get(local5_4_m60a0b8658391f08a + local4_3_m60a0b8658391f08a * arg0_m60a0b8658391f08a);
            T local8_7_m60a0b8658391f08a = arg2_m60a0b8658391f08a.get(local6_5_m60a0b8658391f08a + local4_3_m60a0b8658391f08a * arg0_m60a0b8658391f08a);
            if (!local7_6_m60a0b8658391f08a.equals(local8_7_m60a0b8658391f08a)) {
               return false;
            }
         }
      }

      return true;
   }

   public static int maxAllowedExecutorThreads() {
      return Mth.clamp(Runtime.getRuntime().availableProcessors() - 1, 1, getMaxThreads());
   }

   public static <T> Predicate<T> anyOf(Predicate<? super T> arg0_mc71b27792e71bc7a) {
      return (Predicate<T>)arg0_mc71b27792e71bc7a;
   }

   private static void onThreadException(Thread arg0_md32e1ba839464c67, Throwable arg1_md32e1ba839464c67) {
      pauseInIde(arg1_md32e1ba839464c67);
      if (arg1_md32e1ba839464c67 instanceof CompletionException) {
         arg1_md32e1ba839464c67 = arg1_md32e1ba839464c67.getCause();
      }

      if (arg1_md32e1ba839464c67 instanceof ReportedException local2_2_md32e1ba839464c67) {
         Bootstrap.realStdoutPrintln(local2_2_md32e1ba839464c67.getReport().getFriendlyReport(ReportType.CRASH));
         System.exit(-1);
      }

      LOGGER.error(String.format(Locale.ROOT, "Caught exception in thread %s", arg0_md32e1ba839464c67), arg1_md32e1ba839464c67);
   }

   public static boolean safeReplaceOrMoveFile(
      Path arg0_m7fc45732e034f58b, Path arg1_m7fc45732e034f58b, Path arg2_m7fc45732e034f58b, boolean arg3_m7fc45732e034f58b
   ) {
      if (Files.exists(arg0_m7fc45732e034f58b)
         && !runWithRetries(
            10,
            "create backup " + arg2_m7fc45732e034f58b,
            createDeleter(arg2_m7fc45732e034f58b),
            createRenamer(arg0_m7fc45732e034f58b, arg2_m7fc45732e034f58b),
            createFileCreatedCheck(arg2_m7fc45732e034f58b)
         )) {
         return false;
      } else if (!runWithRetries(
         10, "remove old " + arg0_m7fc45732e034f58b, createDeleter(arg0_m7fc45732e034f58b), createFileDeletedCheck(arg0_m7fc45732e034f58b)
      )) {
         return false;
      } else if (!runWithRetries(
            10,
            "replace " + arg0_m7fc45732e034f58b + " with " + arg1_m7fc45732e034f58b,
            createRenamer(arg1_m7fc45732e034f58b, arg0_m7fc45732e034f58b),
            createFileCreatedCheck(arg0_m7fc45732e034f58b)
         )
         && !arg3_m7fc45732e034f58b) {
         runWithRetries(
            10,
            "restore " + arg0_m7fc45732e034f58b + " from " + arg2_m7fc45732e034f58b,
            createRenamer(arg2_m7fc45732e034f58b, arg0_m7fc45732e034f58b),
            createFileCreatedCheck(arg0_m7fc45732e034f58b)
         );
         return false;
      } else {
         return true;
      }
   }

   private static int getMaxThreads() {
      String local0_0_mfc063ce1c3a0265f = System.getProperty("max.bg.threads");
      if (local0_0_mfc063ce1c3a0265f != null) {
         try {
            int local1_2_mfc063ce1c3a0265f = Integer.parseInt(local0_0_mfc063ce1c3a0265f);
            if (local1_2_mfc063ce1c3a0265f >= 1 && local1_2_mfc063ce1c3a0265f <= 255) {
               return local1_2_mfc063ce1c3a0265f;
            }

            LOGGER.error("Wrong {} property value '{}'. Should be an integer value between 1 and {}.", "max.bg.threads", local0_0_mfc063ce1c3a0265f, 255);
         } catch (NumberFormatException local1_7_mfc063ce1c3a0265f) {
            LOGGER.error(
               "Could not parse {} property value '{}'. Should be an integer value between 1 and {}.", "max.bg.threads", local0_0_mfc063ce1c3a0265f, 255
            );
         }
      }

      return 255;
   }

   @SafeVarargs
   public static <T> Predicate<T> allOf(Predicate<? super T>... arg0_m10bb1ee68adfaf52) {
      return arg1_ma8f0f22bd29c9b8d -> {
         for (Predicate<? super T> local5_2_ma8f0f22bd29c9b8d : arg0_m10bb1ee68adfaf52) {
            if (!local5_2_ma8f0f22bd29c9b8d.test(arg1_ma8f0f22bd29c9b8d)) {
               return false;
            }
         }

         return true;
      };
   }

   public static <T> Typed<T> readTypedOrThrow(Type<T> arg0_m1867887520562583, Dynamic<?> arg1_m1867887520562583, boolean arg2_m1867887520562583) {
      DataResult<Typed<T>> local3_1_m1867887520562583 = arg0_m1867887520562583.readTyped(arg1_m1867887520562583).map(Pair::getFirst);

      try {
         return arg2_m1867887520562583
            ? local3_1_m1867887520562583.getPartialOrThrow(IllegalStateException::new)
            : local3_1_m1867887520562583.getOrThrow(IllegalStateException::new);
      } catch (IllegalStateException local4_5_m1867887520562583) {
         CrashReport local5_6_m1867887520562583 = CrashReport.forThrowable(local4_5_m1867887520562583, "Reading type");
         CrashReportCategory local6_7_m1867887520562583 = local5_6_m1867887520562583.addCategory("Info");
         local6_7_m1867887520562583.setDetail("Data", arg1_m1867887520562583);
         local6_7_m1867887520562583.setDetail("Type", arg0_m1867887520562583);
         throw new ReportedException(local5_6_m1867887520562583);
      }
   }

   public static <A, B> Typed<B> writeAndReadTypedOrThrow(
      Typed<A> arg0_m180618358e2e8615, Type<B> arg1_m180618358e2e8615, UnaryOperator<Dynamic<?>> arg2_m180618358e2e8615
   ) {
      Dynamic<?> local3_1_m180618358e2e8615 = (Dynamic<?>)arg0_m180618358e2e8615.write().getOrThrow();
      return readTypedOrThrow(arg1_m180618358e2e8615, arg2_m180618358e2e8615.apply(local3_1_m180618358e2e8615), true);
   }

   public static <T> Collector<T, ?, List<T>> toMutableList() {
      return Collectors.toCollection(Lists::newArrayList);
   }

   public static <T> T blockUntilDone(Function<Executor, T> arg0_ma876e6875e14d810, Predicate<T> arg1_ma876e6875e14d810) {
      BlockingQueue<Runnable> local2_1_ma876e6875e14d810 = new LinkedBlockingQueue<>();
      T local3_2_ma876e6875e14d810 = arg0_ma876e6875e14d810.apply(local2_1_ma876e6875e14d810::add);

      while (!arg1_ma876e6875e14d810.test(local3_2_ma876e6875e14d810)) {
         try {
            Runnable local4_4_ma876e6875e14d810 = local2_1_ma876e6875e14d810.poll(100L, TimeUnit.MILLISECONDS);
            if (local4_4_ma876e6875e14d810 != null) {
               local4_4_ma876e6875e14d810.run();
            }
         } catch (InterruptedException local4_7_ma876e6875e14d810) {
            LOGGER.warn("Interrupted wait");
            break;
         }
      }

      int local4_9_ma876e6875e14d810 = local2_1_ma876e6875e14d810.size();
      if (local4_9_ma876e6875e14d810 > 0) {
         LOGGER.warn("Tasks left in queue: {}", local4_9_ma876e6875e14d810);
      }

      return local3_2_ma876e6875e14d810;
   }

   private static boolean executeInSequence(BooleanSupplier... arg0_mea14b4d10d210c83) {
      for (BooleanSupplier local4_2_mea14b4d10d210c83 : arg0_mea14b4d10d210c83) {
         if (!local4_2_mea14b4d10d210c83.getAsBoolean()) {
            LOGGER.warn("Failed to execute {}", local4_2_mea14b4d10d210c83);
            return false;
         }
      }

      return true;
   }

   public static <T> Optional<T> getRandomSafe(List<T> arg0_m076c711c7bf9fdf5, RandomSource arg1_m076c711c7bf9fdf5) {
      return arg0_m076c711c7bf9fdf5.isEmpty() ? Optional.empty() : Optional.of(getRandom(arg0_m076c711c7bf9fdf5, arg1_m076c711c7bf9fdf5));
   }

   public static void throwAsRuntime(Throwable arg0_m84754c792929a4ca) {
      throw arg0_m84754c792929a4ca instanceof RuntimeException ? (RuntimeException)arg0_m84754c792929a4ca : new RuntimeException(arg0_m84754c792929a4ca);
   }

   public static <T> Predicate<T> allOf(
      Predicate<? super T> arg0_m4993797dc4ca2150,
      Predicate<? super T> arg1_m4993797dc4ca2150,
      Predicate<? super T> arg2_m4993797dc4ca2150,
      Predicate<? super T> arg3_m4993797dc4ca2150
   ) {
      return arg4_m429bfe40225c0f6a -> arg0_m4993797dc4ca2150.test(arg4_m429bfe40225c0f6a)
         && arg1_m4993797dc4ca2150.test(arg4_m429bfe40225c0f6a)
         && arg2_m4993797dc4ca2150.test(arg4_m429bfe40225c0f6a)
         && arg3_m4993797dc4ca2150.test(arg4_m429bfe40225c0f6a);
   }

   public static <T, U, R> BiFunction<T, U, R> memoize(final BiFunction<T, U, R> arg0_me52b1a860394fd8e) {
      return new BiFunction<T, U, R>() {
         private final Map<Pair<T, U>, R> cache = new ConcurrentHashMap<>();

         @Override
         public R apply(T var1, U var2) {
            return this.cache.computeIfAbsent(Pair.of((T)var1, (U)var2), var1x -> arg0_me52b1a860394fd8e.apply(var1x.getFirst(), var1x.getSecond()));
         }

         @Override
         public String toString() {
            return "memoize/2[function=" + arg0_me52b1a860394fd8e + ", size=" + this.cache.size() + "]";
         }
      };
   }

   public static <T> T make(T arg0_mf165415178b9f25c, Consumer<? super T> arg1_mf165415178b9f25c) {
      arg1_mf165415178b9f25c.accept(arg0_mf165415178b9f25c);
      return arg0_mf165415178b9f25c;
   }

   public static Runnable name(Runnable arg0_m578aa93dd3ef8dc4, Supplier<String> arg1_m578aa93dd3ef8dc4) {
      return arg0_m578aa93dd3ef8dc4;
   }

   public static <T> Predicate<T> allOf(
      Predicate<? super T> arg0_m89e21cf8702a56f1, Predicate<? super T> arg1_m89e21cf8702a56f1, Predicate<? super T> arg2_m89e21cf8702a56f1
   ) {
      return arg3_m89997818168408ad -> arg0_m89e21cf8702a56f1.test(arg3_m89997818168408ad)
         && arg1_m89e21cf8702a56f1.test(arg3_m89997818168408ad)
         && arg2_m89e21cf8702a56f1.test(arg3_m89997818168408ad);
   }

   private static BooleanSupplier createDeleter(final Path arg0_m9fb8a9e79160df7b) {
      return new BooleanSupplier() {
         @Override
         public boolean getAsBoolean() {
            try {
               Files.deleteIfExists(arg0_m9fb8a9e79160df7b);
               return true;
            } catch (IOException var2) {
               Util.LOGGER.warn("Failed to delete", var2);
               return false;
            }
         }

         @Override
         public String toString() {
            return "delete old " + arg0_m9fb8a9e79160df7b;
         }
      };
   }

   public static TracingExecutor backgroundExecutor() {
      return BACKGROUND_EXECUTOR;
   }

   public static <V> CompletableFuture<List<V>> sequenceFailFast(List<? extends CompletableFuture<? extends V>> arg0_m5ba7a2adab66cb4e) {
      CompletableFuture<List<V>> local1_1_m5ba7a2adab66cb4e = new CompletableFuture<>();
      return fallibleSequence(arg0_m5ba7a2adab66cb4e, local1_1_m5ba7a2adab66cb4e::completeExceptionally)
         .applyToEither(local1_1_m5ba7a2adab66cb4e, Function.identity());
   }

   public static <K, V> Collector<Entry<? extends K, ? extends V>, ?, Map<K, V>> toMap() {
      return Collectors.toMap(Entry::getKey, Entry::getValue);
   }

   private static BooleanSupplier createRenamer(final Path arg0_m379a4d356147be32, final Path arg1_m379a4d356147be32) {
      return new BooleanSupplier() {
         @Override
         public String toString() {
            return "rename " + arg0_m379a4d356147be32 + " to " + arg1_m379a4d356147be32;
         }

         @Override
         public boolean getAsBoolean() {
            try {
               Files.move(arg0_m379a4d356147be32, arg1_m379a4d356147be32);
               return true;
            } catch (IOException var2) {
               Util.LOGGER.error("Failed to rename", var2);
               return false;
            }
         }
      };
   }

   public static <T> Predicate<T> anyOf(
      Predicate<? super T> arg0_m25c7da361acec2c6,
      Predicate<? super T> arg1_m25c7da361acec2c6,
      Predicate<? super T> arg2_m25c7da361acec2c6,
      Predicate<? super T> arg3_m25c7da361acec2c6,
      Predicate<? super T> arg4_m25c7da361acec2c6
   ) {
      return arg5_m7e95fedf7bdc3e79 -> arg0_m25c7da361acec2c6.test(arg5_m7e95fedf7bdc3e79)
         || arg1_m25c7da361acec2c6.test(arg5_m7e95fedf7bdc3e79)
         || arg2_m25c7da361acec2c6.test(arg5_m7e95fedf7bdc3e79)
         || arg3_m25c7da361acec2c6.test(arg5_m7e95fedf7bdc3e79)
         || arg4_m25c7da361acec2c6.test(arg5_m7e95fedf7bdc3e79);
   }

   public static <K, V> SingleKeyCache<K, V> singleKeyCache(Function<K, V> arg0_m8e0508be5c205f77) {
      return new SingleKeyCache<>(arg0_m8e0508be5c205f77);
   }

   public static <T> Predicate<T> anyOf(Predicate<? super T> arg0_mcc17c45f547045c8, Predicate<? super T> arg1_mcc17c45f547045c8) {
      return arg2_mef74074956d1dffb -> arg0_mcc17c45f547045c8.test(arg2_mef74074956d1dffb) || arg1_mcc17c45f547045c8.test(arg2_mef74074956d1dffb);
   }

   public static long getNanos() {
      return timeSource.getAsLong();
   }

   public static void safeReplaceFile(Path arg0_m8c0fdfb439baab29, Path arg1_m8c0fdfb439baab29, Path arg2_m8c0fdfb439baab29) {
      safeReplaceOrMoveFile(arg0_m8c0fdfb439baab29, arg1_m8c0fdfb439baab29, arg2_m8c0fdfb439baab29, false);
   }

   public static <T> String getRegisteredName(Registry<T> arg0_m0ae434cf8c40ff3f, T arg1_m0ae434cf8c40ff3f) {
      ResourceLocation local2_1_m0ae434cf8c40ff3f = arg0_m0ae434cf8c40ff3f.getKey(arg1_m0ae434cf8c40ff3f);
      return local2_1_m0ae434cf8c40ff3f == null ? "[unregistered]" : local2_1_m0ae434cf8c40ff3f.toString();
   }

   public static void logAndPauseIfInIde(String arg0_m9d54e73ba1fdebbe, Throwable arg1_m9d54e73ba1fdebbe) {
      LOGGER.error(arg0_m9d54e73ba1fdebbe, arg1_m9d54e73ba1fdebbe);
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         doPause(arg0_m9d54e73ba1fdebbe);
      }
   }

   public static Consumer<String> prefix(String arg0_m574b140a21e155b5, Consumer<String> arg1_m574b140a21e155b5) {
      return arg2_m4b3a568dbbb418c1 -> arg1_m574b140a21e155b5.accept(arg0_m574b140a21e155b5 + arg2_m4b3a568dbbb418c1);
   }

   public static <T> T findNextInIterable(Iterable<T> arg0_m2d61246bc4349d27, @Nullable T arg1_m2d61246bc4349d27) {
      Iterator<T> local2_1_m2d61246bc4349d27 = arg0_m2d61246bc4349d27.iterator();
      T local3_2_m2d61246bc4349d27 = local2_1_m2d61246bc4349d27.next();
      if (arg1_m2d61246bc4349d27 != null) {
         T local4_3_m2d61246bc4349d27 = local3_2_m2d61246bc4349d27;

         while (local4_3_m2d61246bc4349d27 != arg1_m2d61246bc4349d27) {
            if (local2_1_m2d61246bc4349d27.hasNext()) {
               local4_3_m2d61246bc4349d27 = local2_1_m2d61246bc4349d27.next();
            }
         }

         if (local2_1_m2d61246bc4349d27.hasNext()) {
            return local2_1_m2d61246bc4349d27.next();
         }
      }

      return local3_2_m2d61246bc4349d27;
   }

   private static <V> CompletableFuture<List<V>> fallibleSequence(
      List<? extends CompletableFuture<? extends V>> arg0_m7c7695125e8c5df4, Consumer<Throwable> arg1_m7c7695125e8c5df4
   ) {
      List<V> local2_1_m7c7695125e8c5df4 = Lists.newArrayListWithCapacity(arg0_m7c7695125e8c5df4.size());
      CompletableFuture<?>[] local3_2_m7c7695125e8c5df4 = new CompletableFuture[arg0_m7c7695125e8c5df4.size()];
      arg0_m7c7695125e8c5df4.forEach(arg3_me36c970b4ccf1717 -> {
         int local4_1_me36c970b4ccf1717 = local2_1_m7c7695125e8c5df4.size();
         local2_1_m7c7695125e8c5df4.add(null);
         local3_2_m7c7695125e8c5df4[local4_1_me36c970b4ccf1717] = arg3_me36c970b4ccf1717.whenComplete((arg3_m62824af8048093be, arg4_m62824af8048093be) -> {
            if (arg4_m62824af8048093be != null) {
               arg1_m7c7695125e8c5df4.accept(arg4_m62824af8048093be);
            } else {
               local2_1_m7c7695125e8c5df4.set(local4_1_me36c970b4ccf1717, (V)arg3_m62824af8048093be);
            }
         });
      });
      return CompletableFuture.allOf(local3_2_m7c7695125e8c5df4).thenApply(arg1_md531ea8164e0c241 -> local2_1_m7c7695125e8c5df4);
   }

   public static TracingExecutor nonCriticalIoPool() {
      return DOWNLOAD_POOL;
   }

   public static <T> List<T> toShuffledList(Stream<T> arg0_m4d0369020b001566, RandomSource arg1_m4d0369020b001566) {
      ObjectArrayList<T> local2_1_m4d0369020b001566 = arg0_m4d0369020b001566.collect(ObjectArrayList.toList());
      shuffle(local2_1_m4d0369020b001566, arg1_m4d0369020b001566);
      return local2_1_m4d0369020b001566;
   }

   private static boolean runWithRetries(int arg0_m63f727e087f83d2e, String arg1_m63f727e087f83d2e, BooleanSupplier... arg2_m63f727e087f83d2e) {
      for (int local3_1_m63f727e087f83d2e = 0; local3_1_m63f727e087f83d2e < arg0_m63f727e087f83d2e; local3_1_m63f727e087f83d2e++) {
         if (executeInSequence(arg2_m63f727e087f83d2e)) {
            return true;
         }

         LOGGER.error("Failed to {}, retrying {}/{}", arg1_m63f727e087f83d2e, local3_1_m63f727e087f83d2e, arg0_m63f727e087f83d2e);
      }

      LOGGER.error("Failed to {}, aborting, progress might be lost", arg1_m63f727e087f83d2e);
      return false;
   }

   public static <T> Predicate<T> allOf(
      Predicate<? super T> arg0_mc2d0434c03aca163,
      Predicate<? super T> arg1_mc2d0434c03aca163,
      Predicate<? super T> arg2_mc2d0434c03aca163,
      Predicate<? super T> arg3_mc2d0434c03aca163,
      Predicate<? super T> arg4_mc2d0434c03aca163
   ) {
      return arg5_md95b6d8778ed3679 -> arg0_mc2d0434c03aca163.test(arg5_md95b6d8778ed3679)
         && arg1_mc2d0434c03aca163.test(arg5_md95b6d8778ed3679)
         && arg2_mc2d0434c03aca163.test(arg5_md95b6d8778ed3679)
         && arg3_mc2d0434c03aca163.test(arg5_md95b6d8778ed3679)
         && arg4_mc2d0434c03aca163.test(arg5_md95b6d8778ed3679);
   }

   public enum OS {
      LINUX("linux"),
      SOLARIS("solaris"),
      WINDOWS("windows") {
         @Override
         protected String[] getOpenUriArguments(URI var1) {
            return new String[]{"rundll32", "url.dll,FileProtocolHandler", var1.toString()};
         }
      },
      OSX("mac") {
         @Override
         protected String[] getOpenUriArguments(URI var1) {
            return new String[]{"open", var1.toString()};
         }
      },
      UNKNOWN("unknown");

      private final String telemetryName;

      OS(String var3) {
         this.telemetryName = var3;
      }

      public void openUri(URI var1) {
         try {
            Process var2 = AccessController.doPrivileged((java.security.PrivilegedExceptionAction<Process>)() -> Runtime.getRuntime().exec(this.getOpenUriArguments(var1)));
            var2.getInputStream().close();
            var2.getErrorStream().close();
            var2.getOutputStream().close();
         } catch (IOException | PrivilegedActionException var3) {
            Util.LOGGER.error("Couldn't open location '{}'", var1, var3);
         }
      }

      public void openFile(File var1) {
         this.openUri(var1.toURI());
      }

      public void openPath(Path var1) {
         this.openUri(var1.toUri());
      }

      protected String[] getOpenUriArguments(URI var1) {
         String var2 = var1.toString();
         if ("file".equals(var1.getScheme())) {
            var2 = var2.replace("file:", "file://");
         }

         return new String[]{"xdg-open", var2};
      }

      public void openUri(String var1) {
         try {
            this.openUri(new URI(var1));
         } catch (IllegalArgumentException | URISyntaxException var3) {
            Util.LOGGER.error("Couldn't open uri '{}'", var1, var3);
         }
      }

      public String telemetryName() {
         return this.telemetryName;
      }
   }
}
