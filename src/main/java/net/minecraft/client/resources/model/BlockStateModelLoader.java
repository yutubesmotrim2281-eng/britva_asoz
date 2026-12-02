package net.minecraft.client.resources.model;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.UnbakedBlockStateModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class BlockStateModelLoader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter BLOCKSTATE_LISTER = FileToIdConverter.json("blockstates");
   private static final String FRAME_MAP_PROPERTY = "map";
   private static final String FRAME_MAP_PROPERTY_TRUE = "map=true";
   private static final String FRAME_MAP_PROPERTY_FALSE = "map=false";
   private static final StateDefinition<Block, BlockState> ITEM_FRAME_FAKE_DEFINITION = new StateDefinition.Builder<Block, BlockState>(Blocks.AIR)
      .add(BooleanProperty.create("map"))
      .create(Block::defaultBlockState, BlockState::new);
   private static final ResourceLocation GLOW_ITEM_FRAME_LOCATION = ResourceLocation.withDefaultNamespace("glow_item_frame");
   private static final ResourceLocation ITEM_FRAME_LOCATION = ResourceLocation.withDefaultNamespace("item_frame");
   private static final Map<ResourceLocation, StateDefinition<Block, BlockState>> STATIC_DEFINITIONS = Map.of(
      ITEM_FRAME_LOCATION, ITEM_FRAME_FAKE_DEFINITION, GLOW_ITEM_FRAME_LOCATION, ITEM_FRAME_FAKE_DEFINITION
   );
   public static final ModelResourceLocation GLOW_MAP_FRAME_LOCATION = new ModelResourceLocation(GLOW_ITEM_FRAME_LOCATION, "map=true");
   public static final ModelResourceLocation GLOW_FRAME_LOCATION = new ModelResourceLocation(GLOW_ITEM_FRAME_LOCATION, "map=false");
   public static final ModelResourceLocation MAP_FRAME_LOCATION = new ModelResourceLocation(ITEM_FRAME_LOCATION, "map=true");
   public static final ModelResourceLocation FRAME_LOCATION = new ModelResourceLocation(ITEM_FRAME_LOCATION, "map=false");

   public static CompletableFuture<BlockStateModelLoader.LoadedModels> loadBlockStates(UnbakedModel var0, ResourceManager var1, Executor var2) {
      java.util.function.Function<net.minecraft.resources.ResourceLocation,net.minecraft.world.level.block.state.StateDefinition<net.minecraft.world.level.block.Block,net.minecraft.world.level.block.state.BlockState>> var3 = definitionLocationToBlockMapper();
      return CompletableFuture.<Map<ResourceLocation, List<Resource>>>supplyAsync(() -> BLOCKSTATE_LISTER.listMatchingResourceStacks(var1), var2)
         .thenCompose(var3x -> {
            ArrayList<CompletableFuture<BlockStateModelLoader.LoadedModels>> var4 = new ArrayList<>(var3x.size());

            for (java.util.Map.Entry<net.minecraft.resources.ResourceLocation,java.util.List<net.minecraft.server.packs.resources.Resource>> var6 : var3x.entrySet()) {
               var4.add(CompletableFuture.supplyAsync(() -> {
                  ResourceLocation var3xx = BLOCKSTATE_LISTER.fileToId((ResourceLocation)var6.getKey());
                  StateDefinition<Block, BlockState> var4x = var3.apply(var3xx);
                  if (var4x == null) {
                     LOGGER.debug("Discovered unknown block state definition {}, ignoring", var3xx);
                     return null;
                  }

                  List<Resource> var5 = var6.getValue();
                  ArrayList<BlockStateModelLoader.LoadedBlockModelDefinition> var6x = new ArrayList<>(var5.size());

                  for (Resource var8 : var5) {
                     try (BufferedReader var9 = var8.openAsReader()) {
                        JsonObject var10 = GsonHelper.parse(var9);
                        BlockModelDefinition var11 = BlockModelDefinition.fromJsonElement(var10);
                        var6x.add(new BlockStateModelLoader.LoadedBlockModelDefinition(var8.sourcePackId(), var11));
                     } catch (Exception var15) {
                        LOGGER.error("Failed to load blockstate definition {} from pack {}", var3xx, var8.sourcePackId(), var15);
                     }
                  }

                  try {
                     return loadBlockStateDefinitionStack(var3xx, var4x, var6x, var0);
                  } catch (Exception var12) {
                     LOGGER.error("Failed to load blockstate definition {}", var3xx, var12);
                     return null;
                  }
               }, var2));
            }

            return Util.sequence(var4).thenApply(var0xx -> {
               HashMap var1xx = new HashMap();

               for (BlockStateModelLoader.LoadedModels var3xx : var0xx) {
                  if (var3xx != null) {
                     var1xx.putAll(var3xx.models());
                  }
               }

               return new BlockStateModelLoader.LoadedModels(var1xx);
            });
         });
   }

   private static Function<ResourceLocation, StateDefinition<Block, BlockState>> definitionLocationToBlockMapper() {
      java.util.HashMap<net.minecraft.resources.ResourceLocation,net.minecraft.world.level.block.state.StateDefinition<net.minecraft.world.level.block.Block,net.minecraft.world.level.block.state.BlockState>> var0 = new HashMap<>(STATIC_DEFINITIONS);

      for (Block var2 : BuiltInRegistries.BLOCK) {
         var0.put(var2.builtInRegistryHolder().key().location(), var2.getStateDefinition());
      }

      return var0::get;
   }

   private static BlockStateModelLoader.LoadedModels loadBlockStateDefinitionStack(
      ResourceLocation var0, StateDefinition<Block, BlockState> var1, List<BlockStateModelLoader.LoadedBlockModelDefinition> var2, UnbakedModel var3
   ) {
      HashMap var4 = new HashMap();

      for (BlockStateModelLoader.LoadedBlockModelDefinition var6 : var2) {
         var6.contents.instantiate(var1, var0 + "/" + var6.source).forEach((var2x, var3x) -> {
            ModelResourceLocation var4x = BlockModelShaper.stateToModelLocation(var0, var2x);
            var4.put(var4x, new BlockStateModelLoader.LoadedModel(var2x, var3x));
         });
      }

      return new BlockStateModelLoader.LoadedModels(var4);
   }

   @OnlyIn(Dist.CLIENT)
   record LoadedBlockModelDefinition(String source, BlockModelDefinition contents) {
   }

   @OnlyIn(Dist.CLIENT)
   public record LoadedModel(BlockState state, UnbakedBlockStateModel model) {
   }

   @OnlyIn(Dist.CLIENT)
   public record LoadedModels(Map<ModelResourceLocation, BlockStateModelLoader.LoadedModel> models) {
      public Map<ModelResourceLocation, UnbakedBlockStateModel> plainModels() {
         return Maps.transformValues(this.models, BlockStateModelLoader.LoadedModel::model);
      }

      public Stream<ResolvableModel> forResolving() {
         return this.models.values().stream().map(BlockStateModelLoader.LoadedModel::model);
      }
   }
}
