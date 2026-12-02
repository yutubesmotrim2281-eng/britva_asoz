package net.minecraft.client.resources.model;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.io.Reader;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SpecialBlockModelRenderer;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class ModelManager implements AutoCloseable, PreparableReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter MODEL_LISTER = FileToIdConverter.json("models");
   private static final Map<ResourceLocation, ResourceLocation> VANILLA_ATLASES = Map.of(
      Sheets.BANNER_SHEET,
      ResourceLocation.withDefaultNamespace("banner_patterns"),
      Sheets.BED_SHEET,
      ResourceLocation.withDefaultNamespace("beds"),
      Sheets.CHEST_SHEET,
      ResourceLocation.withDefaultNamespace("chests"),
      Sheets.SHIELD_SHEET,
      ResourceLocation.withDefaultNamespace("shield_patterns"),
      Sheets.SIGN_SHEET,
      ResourceLocation.withDefaultNamespace("signs"),
      Sheets.SHULKER_SHEET,
      ResourceLocation.withDefaultNamespace("shulker_boxes"),
      Sheets.ARMOR_TRIMS_SHEET,
      ResourceLocation.withDefaultNamespace("armor_trims"),
      Sheets.DECORATED_POT_SHEET,
      ResourceLocation.withDefaultNamespace("decorated_pot"),
      TextureAtlas.LOCATION_BLOCKS,
      ResourceLocation.withDefaultNamespace("blocks")
   );
   private Map<ModelResourceLocation, BakedModel> bakedBlockStateModels = Map.of();
   private Map<ResourceLocation, ItemModel> bakedItemStackModels = Map.of();
   private Map<ResourceLocation, ClientItem.Properties> itemProperties = Map.of();
   private final AtlasSet atlases;
   private final BlockModelShaper blockModelShaper;
   private final BlockColors blockColors;
   private EntityModelSet entityModelSet = EntityModelSet.EMPTY;
   private SpecialBlockModelRenderer specialBlockModelRenderer = SpecialBlockModelRenderer.EMPTY;
   private int maxMipmapLevels;
   private BakedModel missingModel;
   private ItemModel missingItemModel;
   private Object2IntMap<BlockState> modelGroups = Object2IntMaps.emptyMap();

   public ItemModel getItemModel(ResourceLocation arg0_m56995044fd315cc6) {
      return this.bakedItemStackModels.getOrDefault(arg0_m56995044fd315cc6, this.missingItemModel);
   }

   private static Object2IntMap<BlockState> buildModelGroups(BlockColors arg0_m64d504977e09c628, BlockStateModelLoader.LoadedModels arg1_m64d504977e09c628) {
      return ModelGroupCollector.build(arg0_m64d504977e09c628, arg1_m64d504977e09c628);
   }

   public Supplier<SpecialBlockModelRenderer> specialBlockModelRenderer() {
      return () -> this.specialBlockModelRenderer;
   }

   @Override
   public void close() {
      this.atlases.close();
   }

   public boolean requiresRender(BlockState arg0_m27a1e339be34d7b0, BlockState arg1_m27a1e339be34d7b0) {
      if (arg0_m27a1e339be34d7b0 == arg1_m27a1e339be34d7b0) {
         return false;
      }

      int local3_2_m27a1e339be34d7b0 = this.modelGroups.getInt(arg0_m27a1e339be34d7b0);
      if (local3_2_m27a1e339be34d7b0 != -1) {
         int local4_3_m27a1e339be34d7b0 = this.modelGroups.getInt(arg1_m27a1e339be34d7b0);
         if (local3_2_m27a1e339be34d7b0 == local4_3_m27a1e339be34d7b0) {
            FluidState local5_4_m27a1e339be34d7b0 = arg0_m27a1e339be34d7b0.getFluidState();
            FluidState local6_5_m27a1e339be34d7b0 = arg1_m27a1e339be34d7b0.getFluidState();
            return local5_4_m27a1e339be34d7b0 != local6_5_m27a1e339be34d7b0;
         }
      }

      return true;
   }

   private static CompletableFuture<Map<ResourceLocation, UnbakedModel>> loadBlockModels(
      ResourceManager arg0_me3ecda22149924f9, Executor arg1_me3ecda22149924f9
   ) {
      return CompletableFuture.<Map<ResourceLocation, Resource>>supplyAsync(
            () -> MODEL_LISTER.listMatchingResources(arg0_me3ecda22149924f9), arg1_me3ecda22149924f9
         )
         .thenCompose(
            arg1_m86c677b124c19a44 -> {
               List<CompletableFuture<Pair<ResourceLocation, BlockModel>>> local2_1_m86c677b124c19a44 = new ArrayList<>(arg1_m86c677b124c19a44.size());

               for (Entry<ResourceLocation, Resource> local4_3_m86c677b124c19a44 : arg1_m86c677b124c19a44.entrySet()) {
                  local2_1_m86c677b124c19a44.add(CompletableFuture.supplyAsync(() -> {
                     ResourceLocation local1_1_m5b561d5cb9a9d4ff = MODEL_LISTER.fileToId(local4_3_m86c677b124c19a44.getKey());

                     try (Reader local3_2_m5b561d5cb9a9d4ff = local4_3_m86c677b124c19a44.getValue().openAsReader()) {
                        return Pair.of(local1_1_m5b561d5cb9a9d4ff, BlockModel.fromStream(local3_2_m5b561d5cb9a9d4ff));
                     } catch (Exception local2_12_m5b561d5cb9a9d4ff) {
                        LOGGER.error("Failed to load model {}", local4_3_m86c677b124c19a44.getKey(), local2_12_m5b561d5cb9a9d4ff);
                        return null;
                     }
                  }, arg1_me3ecda22149924f9));
               }

               return Util.sequence(local2_1_m86c677b124c19a44)
                  .thenApply(
                     arg0_m1e221992cc99b6a3 -> arg0_m1e221992cc99b6a3.stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toUnmodifiableMap(Pair::getFirst, Pair::getSecond))
                  );
            }
         );
   }

   public BakedModel getModel(ModelResourceLocation arg0_m552c4975e83fb861) {
      return this.bakedBlockStateModels.getOrDefault(arg0_m552c4975e83fb861, this.missingModel);
   }

   private static Map<BlockState, BakedModel> createBlockStateToModelDispatch(
      Map<ModelResourceLocation, BakedModel> arg0_m794285a088f0ae80, BakedModel arg1_m794285a088f0ae80
   ) {
      Map<BlockState, BakedModel> local2_1_m794285a088f0ae80 = new IdentityHashMap<>();

      for (Block local4_3_m794285a088f0ae80 : BuiltInRegistries.BLOCK) {
         local4_3_m794285a088f0ae80.getStateDefinition().getPossibleStates().forEach(arg3_m7e3ac0744b6b189c -> {
            ResourceLocation local4_1_m7e3ac0744b6b189c = arg3_m7e3ac0744b6b189c.getBlock().builtInRegistryHolder().key().location();
            ModelResourceLocation local5_2_m7e3ac0744b6b189c = BlockModelShaper.stateToModelLocation(local4_1_m7e3ac0744b6b189c, arg3_m7e3ac0744b6b189c);
            BakedModel local6_3_m7e3ac0744b6b189c = arg0_m794285a088f0ae80.get(local5_2_m7e3ac0744b6b189c);
            if (local6_3_m7e3ac0744b6b189c == null) {
               LOGGER.warn("Missing model for variant: '{}'", local5_2_m7e3ac0744b6b189c);
               local2_1_m794285a088f0ae80.putIfAbsent(arg3_m7e3ac0744b6b189c, arg1_m794285a088f0ae80);
            } else {
               local2_1_m794285a088f0ae80.put(arg3_m7e3ac0744b6b189c, local6_3_m7e3ac0744b6b189c);
            }
         });
      }

      return local2_1_m794285a088f0ae80;
   }

   private static ModelDiscovery discoverModelDependencies(
      UnbakedModel arg0_mc583c0caa4388bfd,
      Map<ResourceLocation, UnbakedModel> arg1_mc583c0caa4388bfd,
      BlockStateModelLoader.LoadedModels arg2_mc583c0caa4388bfd,
      ClientItemInfoLoader.LoadedClientInfos arg3_mc583c0caa4388bfd
   ) {
      ModelDiscovery local4_1_mc583c0caa4388bfd = new ModelDiscovery(arg1_mc583c0caa4388bfd, arg0_mc583c0caa4388bfd);
      arg2_mc583c0caa4388bfd.forResolving().forEach(local4_1_mc583c0caa4388bfd::addRoot);
      arg3_mc583c0caa4388bfd.contents().values().forEach(arg1_m2e426a0ed37ca60f -> local4_1_mc583c0caa4388bfd.addRoot(arg1_m2e426a0ed37ca60f.model()));
      local4_1_mc583c0caa4388bfd.registerSpecialModels();
      local4_1_mc583c0caa4388bfd.discoverDependencies();
      return local4_1_mc583c0caa4388bfd;
   }

   public void updateMaxMipLevel(int arg0_m09d1add0fbf3ee27) {
      this.maxMipmapLevels = arg0_m09d1add0fbf3ee27;
   }

   public BakedModel getMissingModel() {
      return this.missingModel;
   }

   public Supplier<EntityModelSet> entityModels() {
      return () -> this.entityModelSet;
   }

   private void apply(ModelManager.ReloadState arg0_m1703b888861d2690, ProfilerFiller arg1_m1703b888861d2690) {
      arg1_m1703b888861d2690.push("upload");
      arg0_m1703b888861d2690.atlasPreparations.values().forEach(AtlasSet.StitchResult::upload);
      ModelBakery.BakingResult local3_1_m1703b888861d2690 = arg0_m1703b888861d2690.bakedModels;
      this.bakedBlockStateModels = local3_1_m1703b888861d2690.blockStateModels();
      this.bakedItemStackModels = local3_1_m1703b888861d2690.itemStackModels();
      this.itemProperties = local3_1_m1703b888861d2690.itemProperties();
      this.modelGroups = arg0_m1703b888861d2690.modelGroups;
      this.missingModel = local3_1_m1703b888861d2690.missingModel();
      this.missingItemModel = local3_1_m1703b888861d2690.missingItemModel();
      arg1_m1703b888861d2690.popPush("cache");
      this.blockModelShaper.replaceCache(arg0_m1703b888861d2690.modelCache);
      this.specialBlockModelRenderer = arg0_m1703b888861d2690.specialBlockModelRenderer;
      this.entityModelSet = arg0_m1703b888861d2690.entityModelSet;
      arg1_m1703b888861d2690.pop();
   }

   @Override
   public final CompletableFuture<Void> reload(
      PreparableReloadListener.PreparationBarrier arg0_m6da0b376ff8c3f4a,
      ResourceManager arg1_m6da0b376ff8c3f4a,
      Executor arg2_m6da0b376ff8c3f4a,
      Executor arg3_m6da0b376ff8c3f4a
   ) {
      UnbakedModel local5_1_m6da0b376ff8c3f4a = MissingBlockModel.missingModel();
      CompletableFuture<EntityModelSet> local6_2_m6da0b376ff8c3f4a = CompletableFuture.supplyAsync(EntityModelSet::vanilla, arg2_m6da0b376ff8c3f4a);
      CompletableFuture<SpecialBlockModelRenderer> local7_3_m6da0b376ff8c3f4a = local6_2_m6da0b376ff8c3f4a.thenApplyAsync(
         SpecialBlockModelRenderer::vanilla, arg2_m6da0b376ff8c3f4a
      );
      CompletableFuture<Map<ResourceLocation, UnbakedModel>> local8_4_m6da0b376ff8c3f4a = loadBlockModels(arg1_m6da0b376ff8c3f4a, arg2_m6da0b376ff8c3f4a);
      CompletableFuture<BlockStateModelLoader.LoadedModels> local9_5_m6da0b376ff8c3f4a = BlockStateModelLoader.loadBlockStates(
         local5_1_m6da0b376ff8c3f4a, arg1_m6da0b376ff8c3f4a, arg2_m6da0b376ff8c3f4a
      );
      CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> local10_6_m6da0b376ff8c3f4a = ClientItemInfoLoader.scheduleLoad(
         arg1_m6da0b376ff8c3f4a, arg2_m6da0b376ff8c3f4a
      );
      CompletableFuture<ModelDiscovery> local11_7_m6da0b376ff8c3f4a = CompletableFuture.allOf(
            local8_4_m6da0b376ff8c3f4a, local9_5_m6da0b376ff8c3f4a, local10_6_m6da0b376ff8c3f4a
         )
         .thenApplyAsync(
            arg4_m19df989fdc479c5e -> discoverModelDependencies(
               local5_1_m6da0b376ff8c3f4a, local8_4_m6da0b376ff8c3f4a.join(), local9_5_m6da0b376ff8c3f4a.join(), local10_6_m6da0b376ff8c3f4a.join()
            ),
            arg2_m6da0b376ff8c3f4a
         );
      CompletableFuture<Object2IntMap<BlockState>> local12_8_m6da0b376ff8c3f4a = local9_5_m6da0b376ff8c3f4a.thenApplyAsync(
         arg0_mff63b6c75ea02f20 -> buildModelGroups(this.blockColors, arg0_mff63b6c75ea02f20), arg2_m6da0b376ff8c3f4a
      );
      Map<ResourceLocation, CompletableFuture<AtlasSet.StitchResult>> local13_9_m6da0b376ff8c3f4a = this.atlases
         .scheduleLoad(arg1_m6da0b376ff8c3f4a, this.maxMipmapLevels, arg2_m6da0b376ff8c3f4a);
      return CompletableFuture.allOf(
            Stream.concat(
                  local13_9_m6da0b376ff8c3f4a.values().stream(),
                  Stream.of(
                     local11_7_m6da0b376ff8c3f4a,
                     local12_8_m6da0b376ff8c3f4a,
                     local9_5_m6da0b376ff8c3f4a,
                     local10_6_m6da0b376ff8c3f4a,
                     local6_2_m6da0b376ff8c3f4a,
                     local7_3_m6da0b376ff8c3f4a
                  )
               )
               .toArray(CompletableFuture[]::new)
         )
         .thenApplyAsync(
            arg8_m876a6e13331c7dba -> {
               Map<ResourceLocation, AtlasSet.StitchResult> local9_1_m876a6e13331c7dba = local13_9_m6da0b376ff8c3f4a.entrySet()
                  .stream()
                  .collect(Collectors.toMap(Entry::getKey, arg0_mf2de5a1fa0f43877 -> arg0_mf2de5a1fa0f43877.getValue().join()));
               ModelDiscovery local10_2_m876a6e13331c7dba = local11_7_m6da0b376ff8c3f4a.join();
               Object2IntMap<BlockState> local11_3_m876a6e13331c7dba = local12_8_m6da0b376ff8c3f4a.join();
               Set<ResourceLocation> local12_4_m876a6e13331c7dba = local10_2_m876a6e13331c7dba.getUnreferencedModels();
               if (!local12_4_m876a6e13331c7dba.isEmpty()) {
                  LOGGER.debug(
                     "Unreferenced models: \n{}",
                     local12_4_m876a6e13331c7dba.stream()
                        .sorted()
                        .map(arg0_m5a8aaba2968d1bdb -> "\t" + arg0_m5a8aaba2968d1bdb + "\n")
                        .collect(Collectors.joining())
                  );
               }

               ModelBakery local13_6_m876a6e13331c7dba = new ModelBakery(
                  local6_2_m6da0b376ff8c3f4a.join(),
                  local9_5_m6da0b376ff8c3f4a.join().plainModels(),
                  local10_6_m6da0b376ff8c3f4a.join().contents(),
                  local10_2_m876a6e13331c7dba.getReferencedModels(),
                  local5_1_m6da0b376ff8c3f4a
               );
               return loadModels(
                  Profiler.get(),
                  local9_1_m876a6e13331c7dba,
                  local13_6_m876a6e13331c7dba,
                  local11_3_m876a6e13331c7dba,
                  local6_2_m6da0b376ff8c3f4a.join(),
                  local7_3_m6da0b376ff8c3f4a.join()
               );
            },
            arg2_m6da0b376ff8c3f4a
         )
         .thenCompose(
            arg0_m079745558178cb39 -> arg0_m079745558178cb39.readyForUpload
               .thenApply(arg1_m7b5d78b2a55fb049 -> (ModelManager.ReloadState)arg0_m079745558178cb39)
         )
         .thenCompose(arg0_m6da0b376ff8c3f4a::wait)
         .thenAcceptAsync(arg0_m600caacdc2cdd2e8 -> this.apply(arg0_m600caacdc2cdd2e8, Profiler.get()), arg3_m6da0b376ff8c3f4a);
   }

   public ModelManager(TextureManager arg0_m83e6d284b55cf1de, BlockColors arg1_m83e6d284b55cf1de, int arg2_m83e6d284b55cf1de) {
      this.blockColors = arg1_m83e6d284b55cf1de;
      this.maxMipmapLevels = arg2_m83e6d284b55cf1de;
      this.blockModelShaper = new BlockModelShaper(this);
      this.atlases = new AtlasSet(VANILLA_ATLASES, arg0_m83e6d284b55cf1de);
   }

   private static ModelManager.ReloadState loadModels(
      ProfilerFiller arg0_m8c6f37616be94c48,
      final Map<ResourceLocation, AtlasSet.StitchResult> arg1_m8c6f37616be94c48,
      ModelBakery arg2_m8c6f37616be94c48,
      Object2IntMap<BlockState> arg3_m8c6f37616be94c48,
      EntityModelSet arg4_m8c6f37616be94c48,
      SpecialBlockModelRenderer arg5_m8c6f37616be94c48
   ) {
      arg0_m8c6f37616be94c48.push("baking");
      final Multimap<String, Material> local6_1_m8c6f37616be94c48 = HashMultimap.create();
      final Multimap<String, String> local7_2_m8c6f37616be94c48 = HashMultimap.create();
      final TextureAtlasSprite local8_3_m8c6f37616be94c48 = arg1_m8c6f37616be94c48.get(TextureAtlas.LOCATION_BLOCKS).missing();
      ModelBakery.BakingResult local9_4_m8c6f37616be94c48 = arg2_m8c6f37616be94c48.bakeModels(new ModelBakery.TextureGetter() {
         @Override
         public TextureAtlasSprite get(ModelDebugName var1, Material var2) {
            AtlasSet.StitchResult var3 = arg1_m8c6f37616be94c48.get(var2.atlasLocation());
            TextureAtlasSprite var4 = var3.getSprite(var2.texture());
            if (var4 != null) {
               return var4;
            }

            local6_1_m8c6f37616be94c48.put(var1.get(), var2);
            return var3.missing();
         }

         @Override
         public TextureAtlasSprite reportMissingReference(ModelDebugName var1, String var2) {
            local7_2_m8c6f37616be94c48.put(var1.get(), var2);
            return local8_3_m8c6f37616be94c48;
         }
      });
      local6_1_m8c6f37616be94c48.asMap()
         .forEach(
            (arg0_m3c267a834e683e6e, arg1_m3c267a834e683e6e) -> LOGGER.warn(
               "Missing textures in model {}:\n{}",
               arg0_m3c267a834e683e6e,
               arg1_m3c267a834e683e6e.stream()
                  .sorted(Material.COMPARATOR)
                  .map(arg0_mda1691bf26da3b66 -> "    " + arg0_mda1691bf26da3b66.atlasLocation() + ":" + arg0_mda1691bf26da3b66.texture())
                  .collect(Collectors.joining("\n"))
            )
         );
      local7_2_m8c6f37616be94c48.asMap()
         .forEach(
            (arg0_mf72883324a6d14b3, arg1_mf72883324a6d14b3) -> LOGGER.warn(
               "Missing texture references in model {}:\n{}",
               arg0_mf72883324a6d14b3,
               arg1_mf72883324a6d14b3.stream().sorted().map(arg0_m16c971a2b2eb860f -> "    " + arg0_m16c971a2b2eb860f).collect(Collectors.joining("\n"))
            )
         );
      arg0_m8c6f37616be94c48.popPush("dispatch");
      Map<BlockState, BakedModel> local10_5_m8c6f37616be94c48 = createBlockStateToModelDispatch(
         local9_4_m8c6f37616be94c48.blockStateModels(), local9_4_m8c6f37616be94c48.missingModel()
      );
      CompletableFuture<Void> local11_6_m8c6f37616be94c48 = CompletableFuture.allOf(
         arg1_m8c6f37616be94c48.values().stream().map(AtlasSet.StitchResult::readyForUpload).toArray(CompletableFuture[]::new)
      );
      arg0_m8c6f37616be94c48.pop();
      return new ModelManager.ReloadState(
         local9_4_m8c6f37616be94c48,
         arg3_m8c6f37616be94c48,
         local10_5_m8c6f37616be94c48,
         arg1_m8c6f37616be94c48,
         arg4_m8c6f37616be94c48,
         arg5_m8c6f37616be94c48,
         local11_6_m8c6f37616be94c48
      );
   }

   public BlockModelShaper getBlockModelShaper() {
      return this.blockModelShaper;
   }

   public TextureAtlas getAtlas(ResourceLocation arg0_md8709813090b4cce) {
      return this.atlases.getAtlas(arg0_md8709813090b4cce);
   }

   public ClientItem.Properties getItemProperties(ResourceLocation arg0_mef9929792b1b8973) {
      return this.itemProperties.getOrDefault(arg0_mef9929792b1b8973, ClientItem.Properties.DEFAULT);
   }

   @OnlyIn(Dist.CLIENT)
   record ReloadState(
      ModelBakery.BakingResult bakedModels,
      Object2IntMap<BlockState> modelGroups,
      Map<BlockState, BakedModel> modelCache,
      Map<ResourceLocation, AtlasSet.StitchResult> atlasPreparations,
      EntityModelSet entityModelSet,
      SpecialBlockModelRenderer specialBlockModelRenderer,
      CompletableFuture<Void> readyForUpload
   ) {
   }
}
