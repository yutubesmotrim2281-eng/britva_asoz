package baritone.api.utils;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableMap.Builder;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import sun.misc.Unsafe;

public final class BlockOptionalMeta {
   private static final Pattern PATTERN = Pattern.compile("^(?<id>.+?)(?:\\[(?<properties>.+?)?\\])?$");
   private final Block block;
   private final String propertiesDescription;
   private final Set<BlockState> blockstates;
   private final ImmutableSet<Integer> stateHashes;
   private final ImmutableSet<Integer> stackHashes;
   private static Map<Block, List<Item>> drops = new HashMap<>();
   private static Method getVanillaServerPack;
   private static final Map<Block, List<Item>> DROP_OVERRIDES = Map.ofEntries(
      Map.entry(Blocks.ANCIENT_DEBRIS, List.of(Items.ANCIENT_DEBRIS)),
      Map.entry(Blocks.NETHER_GOLD_ORE, List.of(Items.GOLD_NUGGET)),
      Map.entry(Blocks.NETHER_QUARTZ_ORE, List.of(Items.QUARTZ)),
      Map.entry(Blocks.DIAMOND_ORE, List.of(Items.DIAMOND)),
      Map.entry(Blocks.DEEPSLATE_DIAMOND_ORE, List.of(Items.DIAMOND)),
      Map.entry(Blocks.IRON_ORE, List.of(Items.RAW_IRON)),
      Map.entry(Blocks.DEEPSLATE_IRON_ORE, List.of(Items.RAW_IRON)),
      Map.entry(Blocks.GOLD_ORE, List.of(Items.RAW_GOLD)),
      Map.entry(Blocks.DEEPSLATE_GOLD_ORE, List.of(Items.RAW_GOLD)),
      Map.entry(Blocks.COPPER_ORE, List.of(Items.RAW_COPPER)),
      Map.entry(Blocks.DEEPSLATE_COPPER_ORE, List.of(Items.RAW_COPPER)),
      Map.entry(Blocks.COAL_ORE, List.of(Items.COAL)),
      Map.entry(Blocks.DEEPSLATE_COAL_ORE, List.of(Items.COAL)),
      Map.entry(Blocks.EMERALD_ORE, List.of(Items.EMERALD)),
      Map.entry(Blocks.DEEPSLATE_EMERALD_ORE, List.of(Items.EMERALD)),
      Map.entry(Blocks.LAPIS_ORE, List.of(Items.LAPIS_LAZULI)),
      Map.entry(Blocks.DEEPSLATE_LAPIS_ORE, List.of(Items.LAPIS_LAZULI)),
      Map.entry(Blocks.REDSTONE_ORE, List.of(Items.REDSTONE)),
      Map.entry(Blocks.DEEPSLATE_REDSTONE_ORE, List.of(Items.REDSTONE))
   );

   private static synchronized List<Item> drops(Block arg0_m2d96ce2e5d261e6f) {
      List<Item> local1_1_m2d96ce2e5d261e6f = DROP_OVERRIDES.get(arg0_m2d96ce2e5d261e6f);
      return local1_1_m2d96ce2e5d261e6f != null
         ? local1_1_m2d96ce2e5d261e6f
         : drops.computeIfAbsent(
            arg0_m2d96ce2e5d261e6f,
            arg0_med6f39edff123b2a -> {
               Optional<ResourceKey<LootTable>> local1_1_med6f39edff123b2a = arg0_med6f39edff123b2a.getLootTable();
               if (local1_1_med6f39edff123b2a.isEmpty()) {
                  return Collections.emptyList();
               }

               List<Item> local2_3_med6f39edff123b2a = new ArrayList<>();

               try {
                  ServerLevel local3_4_med6f39edff123b2a = BlockOptionalMeta.ServerLevelStub.fastCreate();
                  LootParams.Builder local4_5_med6f39edff123b2a = new LootParams.Builder(local3_4_med6f39edff123b2a)
                     .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                     .withParameter(LootContextParams.BLOCK_STATE, arg0_med6f39edff123b2a.defaultBlockState())
                     .withParameter(LootContextParams.TOOL, new ItemStack(Items.NETHERITE_PICKAXE, 1));
                  getDrops(arg0_med6f39edff123b2a, local4_5_med6f39edff123b2a).stream().map(ItemStack::getItem).forEach(local2_3_med6f39edff123b2a::add);
               } catch (Throwable var5) {
               }

               if (local2_3_med6f39edff123b2a.isEmpty()) {
                  Item local3_9_med6f39edff123b2a = arg0_med6f39edff123b2a.asItem();
                  if (local3_9_med6f39edff123b2a != Items.AIR) {
                     local2_3_med6f39edff123b2a.add(local3_9_med6f39edff123b2a);
                  }
               }

               return local2_3_med6f39edff123b2a;
            }
         );
   }

   public Set<BlockState> getAllBlockStates() {
      return this.blockstates;
   }

   private static Set<BlockState> getStates(@Nonnull Block arg0_m4e0546fe54eabf08, @Nonnull Map<Property<?>, ?> arg1_m4e0546fe54eabf08) {
      return arg0_m4e0546fe54eabf08.getStateDefinition()
         .getPossibleStates()
         .stream()
         .filter(
            arg1_m03c5e2edde59e6f8 -> arg1_m4e0546fe54eabf08.entrySet()
               .stream()
               .allMatch(arg1_mf50af46b110e2cdd -> arg1_m03c5e2edde59e6f8.getValue(arg1_mf50af46b110e2cdd.getKey()) == arg1_mf50af46b110e2cdd.getValue())
         )
         .collect(Collectors.toSet());
   }

   private static List<ItemStack> getDrops(Block arg0_mfbd6e1be3afb390c, LootParams.Builder arg1_mfbd6e1be3afb390c) {
      Optional<ResourceKey<LootTable>> local2_1_mfbd6e1be3afb390c = arg0_mfbd6e1be3afb390c.getLootTable();
      if (local2_1_mfbd6e1be3afb390c.isEmpty()) {
         return Collections.emptyList();
      }

      LootParams local3_3_mfbd6e1be3afb390c = arg1_mfbd6e1be3afb390c.withParameter(LootContextParams.BLOCK_STATE, arg0_mfbd6e1be3afb390c.defaultBlockState())
         .create(LootContextParamSets.BLOCK);
      BlockOptionalMeta.ServerLevelStub local4_4_mfbd6e1be3afb390c = (BlockOptionalMeta.ServerLevelStub)local3_3_mfbd6e1be3afb390c.getLevel();
      LootTable local5_5_mfbd6e1be3afb390c = local4_4_mfbd6e1be3afb390c.holder().getLootTable(local2_1_mfbd6e1be3afb390c.get());
      return local5_5_mfbd6e1be3afb390c.invokeGetRandomItems(new LootContext.Builder(local3_3_mfbd6e1be3afb390c).withOptionalRandomSeed(1L).create(null));
   }

   private static ImmutableSet<Integer> getStackHashes(Set<BlockState> arg0_me5f02b6b6657c98c) {
      return ImmutableSet.copyOf(
         arg0_me5f02b6b6657c98c.stream()
            .flatMap(
               arg0_m4c248e328c91d402 -> drops(arg0_m4c248e328c91d402.getBlock())
                  .stream()
                  .map(arg0_m069ad05650c4dade -> new ItemStack(arg0_m069ad05650c4dade, 1))
            )
            .map(arg0_m88004b1d4047dd49 -> arg0_m88004b1d4047dd49.getBaritoneHash())
            .toArray(Integer[]::new)
      );
   }

   public BlockOptionalMeta(@Nonnull String arg0_m07efa8c6e44d45cb) {
      Matcher local2_1_m07efa8c6e44d45cb = PATTERN.matcher(arg0_m07efa8c6e44d45cb);
      if (!local2_1_m07efa8c6e44d45cb.find()) {
         throw new IllegalArgumentException("invalid block selector");
      }

      this.block = BlockUtils.stringToBlockRequired(local2_1_m07efa8c6e44d45cb.group("id"));
      String local3_3_m07efa8c6e44d45cb = local2_1_m07efa8c6e44d45cb.group("properties");
      Map<Property<?>, ?> local4_7_m07efa8c6e44d45cb = local3_3_m07efa8c6e44d45cb != null && !local3_3_m07efa8c6e44d45cb.equals("")
         ? parseProperties(this.block, local3_3_m07efa8c6e44d45cb)
         : Collections.emptyMap();
      this.propertiesDescription = local3_3_m07efa8c6e44d45cb == null ? "{}" : "{" + local3_3_m07efa8c6e44d45cb.replace("=", ":") + "}";
      this.blockstates = getStates(this.block, local4_7_m07efa8c6e44d45cb);
      this.stateHashes = getStateHashes(this.blockstates);
      this.stackHashes = getStackHashes(this.blockstates);
   }

   @Override
   public String toString() {
      return String.format("BlockOptionalMeta{block=%s,properties=%s}", this.block, this.propertiesDescription);
   }

   public BlockOptionalMeta(@Nonnull Block arg0_maf8217032952ec80) {
      this.block = arg0_maf8217032952ec80;
      this.propertiesDescription = "{}";
      this.blockstates = getStates(arg0_maf8217032952ec80, Collections.emptyMap());
      this.stateHashes = getStateHashes(this.blockstates);
      this.stackHashes = getStackHashes(this.blockstates);
   }

   public boolean matches(@Nonnull BlockState arg0_m8ed5567e3e22e93f) {
      Block local2_1_m8ed5567e3e22e93f = arg0_m8ed5567e3e22e93f.getBlock();
      return local2_1_m8ed5567e3e22e93f == this.block && this.stateHashes.contains(arg0_m8ed5567e3e22e93f.hashCode());
   }

   public Block getBlock() {
      return this.block;
   }

   public boolean matches(ItemStack arg0_m9ed8dba231ee7c4e) {
      int local2_1_m9ed8dba231ee7c4e = arg0_m9ed8dba231ee7c4e.getBaritoneHash();
      local2_1_m9ed8dba231ee7c4e -= arg0_m9ed8dba231ee7c4e.getDamageValue();
      return this.stackHashes.contains(local2_1_m9ed8dba231ee7c4e);
   }

   private static ImmutableSet<Integer> getStateHashes(Set<BlockState> arg0_m59425f201cb3c87e) {
      return ImmutableSet.copyOf(arg0_m59425f201cb3c87e.stream().map(Object::hashCode).toArray(Integer[]::new));
   }

   private static Map<Property<?>, ?> parseProperties(Block arg0_m29096c03a68a0ef7, String arg1_m29096c03a68a0ef7) {
      Builder<Property<?>, Object> local2_1_m29096c03a68a0ef7 = ImmutableMap.builder();

      for (String local6_3_m29096c03a68a0ef7 : arg1_m29096c03a68a0ef7.split(",")) {
         String[] local7_4_m29096c03a68a0ef7 = local6_3_m29096c03a68a0ef7.split("=");
         if (local7_4_m29096c03a68a0ef7.length != 2) {
            throw new IllegalArgumentException(String.format("\"%s\" is not a valid property-value pair", local6_3_m29096c03a68a0ef7));
         }

         String local8_6_m29096c03a68a0ef7 = local7_4_m29096c03a68a0ef7[0];
         String local9_7_m29096c03a68a0ef7 = local7_4_m29096c03a68a0ef7[1];
         Property<?> local10_8_m29096c03a68a0ef7 = arg0_m29096c03a68a0ef7.getStateDefinition().getProperty(local8_6_m29096c03a68a0ef7);
         Comparable<?> local11_9_m29096c03a68a0ef7 = (Comparable<?>)castToIProperty(local10_8_m29096c03a68a0ef7)
            .getValue(local9_7_m29096c03a68a0ef7)
            .orElseThrow(
               () -> new IllegalArgumentException(
                  String.format("\"%s\" is not a valid value for %s on %s", local9_7_m29096c03a68a0ef7, local10_8_m29096c03a68a0ef7, arg0_m29096c03a68a0ef7)
               )
            );
         local2_1_m29096c03a68a0ef7.put(local10_8_m29096c03a68a0ef7, local11_9_m29096c03a68a0ef7);
      }

      return local2_1_m29096c03a68a0ef7.build();
   }

   public boolean matches(@Nonnull Block arg0_m06c38ab9c2e14458) {
      return arg0_m06c38ab9c2e14458 == this.block;
   }

   private static <C extends Comparable<C>, P extends Property<C>> P castToIProperty(Object arg0_m1c98ead99e5fa4ce) {
      return (P)arg0_m1c98ead99e5fa4ce;
   }

   public Set<Integer> stackHashes() {
      return this.stackHashes;
   }

   private static VanillaPackResources getVanillaServerPack() {
      if (getVanillaServerPack == null) {
         getVanillaServerPack = Arrays.stream(ServerPacksSource.class.getDeclaredMethods())
            .filter(arg0_mb96d4bb6a5e8ac56 -> arg0_mb96d4bb6a5e8ac56.getReturnType() == VanillaPackResources.class)
            .findFirst()
            .orElseThrow();
         getVanillaServerPack.setAccessible(true);
      }

      try {
         return (VanillaPackResources)getVanillaServerPack.invoke(null);
      } catch (Exception local0_3_m0e30f0322531ea5f) {
         local0_3_m0e30f0322531ea5f.printStackTrace();
         return null;
      }
   }

   public BlockState getAnyBlockState() {
      return this.blockstates.size() > 0 ? this.blockstates.iterator().next() : null;
   }

   public static class ServerLevelStub extends ServerLevel {
      private static Minecraft client = Minecraft.getInstance();
      private static Unsafe unsafe = getUnsafe();
      private static CompletableFuture<RegistryAccess> registryAccess;

      public static CompletableFuture<RegistryAccess> load() {
         CloseableResourceManager local0_0_med9efd6c2a66b6de = new MultiPackResourceManager(
            PackType.SERVER_DATA, List.of(ServerPacksSource.createVanillaPackSource())
         );
         LayeredRegistryAccess<RegistryLayer> local1_1_med9efd6c2a66b6de = RegistryLayer.createRegistryAccess();
         List<Registry.PendingTags<?>> local2_2_med9efd6c2a66b6de = TagLoader.loadTagsForExistingRegistries(
            local0_0_med9efd6c2a66b6de, local1_1_med9efd6c2a66b6de.getLayer(RegistryLayer.STATIC)
         );
         List<HolderLookup.RegistryLookup<?>> local3_3_med9efd6c2a66b6de = TagLoader.buildUpdatedLookups(
            local1_1_med9efd6c2a66b6de.getAccessForLoading(RegistryLayer.WORLDGEN), local2_2_med9efd6c2a66b6de
         );
         List<RegistryDataLoader.RegistryData<?>> local4_4_med9efd6c2a66b6de = RegistryDataLoader.WORLDGEN_REGISTRIES
            .stream()
            .filter(
               arg0_m6e09e7d2e9d1b35f -> arg0_m6e09e7d2e9d1b35f.key() != Registries.PAINTING_VARIANT && arg0_m6e09e7d2e9d1b35f.key() != Registries.WOLF_VARIANT
            )
            .collect(Collectors.toList());
         LayeredRegistryAccess<RegistryLayer> local5_5_med9efd6c2a66b6de = local1_1_med9efd6c2a66b6de.replaceFrom(
            RegistryLayer.WORLDGEN, RegistryDataLoader.load(local0_0_med9efd6c2a66b6de, local3_3_med9efd6c2a66b6de, local4_4_med9efd6c2a66b6de)
         );
         return ReloadableServerRegistries.reload(local5_5_med9efd6c2a66b6de, local2_2_med9efd6c2a66b6de, local0_0_med9efd6c2a66b6de, Minecraft.getInstance())
            .thenApply(arg0_me883ddeaba7a27e8 -> arg0_me883ddeaba7a27e8.layers().compositeAccess());
      }

      @Override
      public FeatureFlagSet enabledFeatures() {
         assert client.level != null;
         return client.level.enabledFeatures();
      }

      public static Unsafe getUnsafe() {
         try {
            Field local0_1_m1598975b238a36cc = Unsafe.class.getDeclaredField("theUnsafe");
            local0_1_m1598975b238a36cc.setAccessible(true);
            return (Unsafe)local0_1_m1598975b238a36cc.get(null);
         } catch (Exception local0_4_m1598975b238a36cc) {
            throw new RuntimeException(local0_4_m1598975b238a36cc);
         }
      }

      public ServerLevelStub(
         MinecraftServer arg0_m6e256573cb1e5a13,
         Executor arg1_m6e256573cb1e5a13,
         LevelStorageSource.LevelStorageAccess arg2_m6e256573cb1e5a13,
         ServerLevelData arg3_m6e256573cb1e5a13,
         ResourceKey<Level> arg4_m6e256573cb1e5a13,
         LevelStem arg5_m6e256573cb1e5a13,
         ChunkProgressListener arg6_m6e256573cb1e5a13,
         boolean arg7_m6e256573cb1e5a13,
         long arg8_m6e256573cb1e5a13,
         List<CustomSpawner> arg9_m6e256573cb1e5a13,
         boolean arg10_m6e256573cb1e5a13,
         @Nullable RandomSequences arg11_m6e256573cb1e5a13
      ) {
         super(
            arg0_m6e256573cb1e5a13,
            arg1_m6e256573cb1e5a13,
            arg2_m6e256573cb1e5a13,
            arg3_m6e256573cb1e5a13,
            arg4_m6e256573cb1e5a13,
            arg5_m6e256573cb1e5a13,
            arg6_m6e256573cb1e5a13,
            arg7_m6e256573cb1e5a13,
            arg8_m6e256573cb1e5a13,
            arg9_m6e256573cb1e5a13,
            arg10_m6e256573cb1e5a13,
            arg11_m6e256573cb1e5a13
         );
      }

      @Override
      public RegistryAccess registryAccess() {
         if (registryAccess == null) {
            registryAccess = load();
         }

         return registryAccess.join();
      }

      public static BlockOptionalMeta.ServerLevelStub fastCreate() {
         try {
            return (BlockOptionalMeta.ServerLevelStub)unsafe.allocateInstance(BlockOptionalMeta.ServerLevelStub.class);
         } catch (InstantiationException local0_3_mae9eb16df943d55e) {
            throw new RuntimeException(local0_3_mae9eb16df943d55e);
         }
      }

      public ReloadableServerRegistries.Holder holder() {
         return new ReloadableServerRegistries.Holder(this.registryAccess().freeze());
      }
   }
}
