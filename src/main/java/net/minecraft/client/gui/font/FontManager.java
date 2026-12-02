package net.minecraft.client.gui.font;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.providers.GlyphProviderDefinition;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.DependencySorter;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class FontManager implements AutoCloseable, PreparableReloadListener {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final String FONTS_PATH = "fonts.json";
   public static final ResourceLocation MISSING_FONT = ResourceLocation.withDefaultNamespace("missing");
   private static final FileToIdConverter FONT_DEFINITIONS = FileToIdConverter.json("font");
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   private final FontSet missingFontSet;
   private final List<GlyphProvider> providersToClose = new ArrayList<>();
   private final Map<ResourceLocation, FontSet> fontSets = new HashMap<>();
   private final TextureManager textureManager;
   @Nullable
   private volatile FontSet lastFontSetCache;

   public FontManager(TextureManager arg0_m199113d746deb93e) {
      this.textureManager = arg0_m199113d746deb93e;
      this.missingFontSet = Util.make(
         new FontSet(arg0_m199113d746deb93e, MISSING_FONT),
         arg0_m9149e5bfb774c8d7 -> arg0_m9149e5bfb774c8d7.reload(List.of(createFallbackProvider()), Set.of())
      );
   }

   private Map<ResourceLocation, List<GlyphProvider.Conditional>> resolveProviders(List<FontManager.UnresolvedBuilderBundle> arg0_mc95293943fb6ae48) {
      Map<ResourceLocation, List<GlyphProvider.Conditional>> local2_1_mc95293943fb6ae48 = new HashMap<>();
      DependencySorter<ResourceLocation, FontManager.UnresolvedBuilderBundle> local3_2_mc95293943fb6ae48 = new DependencySorter<>();
      arg0_mc95293943fb6ae48.forEach(arg1_m1b6f7028248f5523 -> local3_2_mc95293943fb6ae48.addEntry(arg1_m1b6f7028248f5523.fontId, arg1_m1b6f7028248f5523));
      local3_2_mc95293943fb6ae48.orderByDependencies(
         (arg1_mb0e097a4e9367065, arg2_mb0e097a4e9367065) -> arg2_mb0e097a4e9367065.resolve(local2_1_mc95293943fb6ae48::get)
            .ifPresent(
               arg2_m8ed09ee6aa39c78b -> local2_1_mc95293943fb6ae48.put(arg1_mb0e097a4e9367065, (List<GlyphProvider.Conditional>)arg2_m8ed09ee6aa39c78b)
            )
      );
      return local2_1_mc95293943fb6ae48;
   }

   @Override
   public void close() {
      this.fontSets.values().forEach(FontSet::close);
      this.providersToClose.forEach(GlyphProvider::close);
      this.missingFontSet.close();
   }

   private void apply(FontManager.Preparation arg0_m683fd83da536194e, ProfilerFiller arg1_m683fd83da536194e) {
      arg1_m683fd83da536194e.push("closing");
      this.lastFontSetCache = null;
      this.fontSets.values().forEach(FontSet::close);
      this.fontSets.clear();
      this.providersToClose.forEach(GlyphProvider::close);
      this.providersToClose.clear();
      Set<FontOption> local3_1_m683fd83da536194e = getFontOptions(Minecraft.getInstance().options);
      arg1_m683fd83da536194e.popPush("reloading");
      arg0_m683fd83da536194e.fontSets().forEach((arg1_m80f176f9e470e075, arg2_m80f176f9e470e075) -> {
         FontSet local4_1_m80f176f9e470e075 = new FontSet(this.textureManager, arg1_m80f176f9e470e075);
         local4_1_m80f176f9e470e075.reload(Lists.reverse((List<GlyphProvider.Conditional>)arg2_m80f176f9e470e075), local3_1_m683fd83da536194e);
         this.fontSets.put(arg1_m80f176f9e470e075, local4_1_m80f176f9e470e075);
      });
      this.providersToClose.addAll(arg0_m683fd83da536194e.allProviders);
      arg1_m683fd83da536194e.pop();
      if (!this.fontSets.containsKey(Minecraft.DEFAULT_FONT)) {
         throw new IllegalStateException("Default font failed to load");
      }
   }

   private CompletableFuture<FontManager.Preparation> prepare(ResourceManager arg0_mc3e0b421b52d41dd, Executor arg1_mc3e0b421b52d41dd) {
      List<CompletableFuture<FontManager.UnresolvedBuilderBundle>> local3_1_mc3e0b421b52d41dd = new ArrayList<>();

      for (Entry<ResourceLocation, List<Resource>> local5_3_mc3e0b421b52d41dd : FONT_DEFINITIONS.listMatchingResourceStacks(arg0_mc3e0b421b52d41dd).entrySet()) {
         ResourceLocation local6_4_mc3e0b421b52d41dd = FONT_DEFINITIONS.fileToId(local5_3_mc3e0b421b52d41dd.getKey());
         local3_1_mc3e0b421b52d41dd.add(
            CompletableFuture.supplyAsync(
               () -> {
                  List<Pair<FontManager.BuilderId, GlyphProviderDefinition.Conditional>> local5_1_ma4c622d236f1e603 = loadResourceStack(
                     local5_3_mc3e0b421b52d41dd.getValue(), local6_4_mc3e0b421b52d41dd
                  );
                  FontManager.UnresolvedBuilderBundle local6_2_ma4c622d236f1e603 = new FontManager.UnresolvedBuilderBundle(local6_4_mc3e0b421b52d41dd);

                  for (Pair<FontManager.BuilderId, GlyphProviderDefinition.Conditional> local8_4_ma4c622d236f1e603 : local5_1_ma4c622d236f1e603) {
                     FontManager.BuilderId local9_5_ma4c622d236f1e603 = local8_4_ma4c622d236f1e603.getFirst();
                     FontOption.Filter local10_6_ma4c622d236f1e603 = local8_4_ma4c622d236f1e603.getSecond().filter();
                     local8_4_ma4c622d236f1e603.getSecond()
                        .definition()
                        .unpack()
                        .ifLeft(
                           arg5_mef049efc4e72aaf6 -> {
                              CompletableFuture<Optional<GlyphProvider>> local7_1_mef049efc4e72aaf6 = this.safeLoad(
                                 local9_5_ma4c622d236f1e603, arg5_mef049efc4e72aaf6, arg0_mc3e0b421b52d41dd, arg1_mc3e0b421b52d41dd
                              );
                              local6_2_ma4c622d236f1e603.add(local9_5_ma4c622d236f1e603, local10_6_ma4c622d236f1e603, local7_1_mef049efc4e72aaf6);
                           }
                        )
                        .ifRight(
                           arg3_md243e07354e48d25 -> local6_2_ma4c622d236f1e603.add(
                              local9_5_ma4c622d236f1e603, local10_6_ma4c622d236f1e603, arg3_md243e07354e48d25
                           )
                        );
                  }

                  return local6_2_ma4c622d236f1e603;
               },
               arg1_mc3e0b421b52d41dd
            )
         );
      }

      return Util.sequence(local3_1_mc3e0b421b52d41dd)
         .thenCompose(
            arg1_m0e4d12b33c038c2f -> {
               List<CompletableFuture<Optional<GlyphProvider>>> local3_1_m0e4d12b33c038c2f = arg1_m0e4d12b33c038c2f.stream()
                  .flatMap(FontManager.UnresolvedBuilderBundle::listBuilders)
                  .collect(Util.toMutableList());
               GlyphProvider.Conditional local4_2_m0e4d12b33c038c2f = createFallbackProvider();
               local3_1_m0e4d12b33c038c2f.add(CompletableFuture.completedFuture(Optional.of(local4_2_m0e4d12b33c038c2f.provider())));
               return Util.sequence(local3_1_m0e4d12b33c038c2f)
                  .thenCompose(
                     arg3_m09441e1b70ce411e -> {
                        Map<ResourceLocation, List<GlyphProvider.Conditional>> local5_1_m09441e1b70ce411e = this.resolveProviders(arg1_m0e4d12b33c038c2f);
                        CompletableFuture<?>[] local6_2_m09441e1b70ce411e = local5_1_m09441e1b70ce411e.values()
                           .stream()
                           .map(
                              arg2_m687eedb16e5ee3eb -> CompletableFuture.runAsync(
                                 () -> this.finalizeProviderLoading(arg2_m687eedb16e5ee3eb, local4_2_m0e4d12b33c038c2f), arg1_mc3e0b421b52d41dd
                              )
                           )
                           .toArray(CompletableFuture[]::new);
                        return CompletableFuture.allOf(local6_2_m09441e1b70ce411e).thenApply(arg2_m41044febeb8b09be -> {
                           List<GlyphProvider> local3_1_m41044febeb8b09be = arg3_m09441e1b70ce411e.stream().flatMap(Optional::stream).toList();
                           return new FontManager.Preparation(local5_1_m09441e1b70ce411e, local3_1_m41044febeb8b09be);
                        });
                     }
                  );
            }
         );
   }

   private FontSet getFontSetRaw(ResourceLocation arg0_m191bfee89a90fef4) {
      return this.fontSets.getOrDefault(arg0_m191bfee89a90fef4, this.missingFontSet);
   }

   public Font createFontFilterFishy() {
      return new Font(this::getFontSetCached, true);
   }

   private CompletableFuture<Optional<GlyphProvider>> safeLoad(
      FontManager.BuilderId arg0_m973eab0b037f9ee7,
      GlyphProviderDefinition.Loader arg1_m973eab0b037f9ee7,
      ResourceManager arg2_m973eab0b037f9ee7,
      Executor arg3_m973eab0b037f9ee7
   ) {
      return CompletableFuture.supplyAsync(() -> {
         try {
            return Optional.of(arg1_m973eab0b037f9ee7.load(arg2_m973eab0b037f9ee7));
         } catch (Exception local3_3_m6c96f596770e044b) {
            LOGGER.warn("Failed to load builder {}, rejecting", arg0_m973eab0b037f9ee7, local3_3_m6c96f596770e044b);
            return Optional.empty();
         }
      }, arg3_m973eab0b037f9ee7);
   }

   private static List<Pair<FontManager.BuilderId, GlyphProviderDefinition.Conditional>> loadResourceStack(
      List<Resource> arg0_mf60c37d2d18001c3, ResourceLocation arg1_mf60c37d2d18001c3
   ) {
      List<Pair<FontManager.BuilderId, GlyphProviderDefinition.Conditional>> local2_1_mf60c37d2d18001c3 = new ArrayList<>();

      for (Resource local4_3_mf60c37d2d18001c3 : arg0_mf60c37d2d18001c3) {
         try (Reader local5_4_mf60c37d2d18001c3 = local4_3_mf60c37d2d18001c3.openAsReader()) {
            JsonElement local6_5_mf60c37d2d18001c3 = GSON.fromJson(local5_4_mf60c37d2d18001c3, JsonElement.class);
            FontManager.FontDefinitionFile local7_6_mf60c37d2d18001c3 = FontManager.FontDefinitionFile.CODEC
               .parse(JsonOps.INSTANCE, local6_5_mf60c37d2d18001c3)
               .getOrThrow(JsonParseException::new);
            List<GlyphProviderDefinition.Conditional> local8_7_mf60c37d2d18001c3 = local7_6_mf60c37d2d18001c3.providers;

            for (int local9_8_mf60c37d2d18001c3 = local8_7_mf60c37d2d18001c3.size() - 1; local9_8_mf60c37d2d18001c3 >= 0; local9_8_mf60c37d2d18001c3--) {
               FontManager.BuilderId local10_9_mf60c37d2d18001c3 = new FontManager.BuilderId(
                  arg1_mf60c37d2d18001c3, local4_3_mf60c37d2d18001c3.sourcePackId(), local9_8_mf60c37d2d18001c3
               );
               local2_1_mf60c37d2d18001c3.add(Pair.of(local10_9_mf60c37d2d18001c3, local8_7_mf60c37d2d18001c3.get(local9_8_mf60c37d2d18001c3)));
            }
         } catch (Exception local5_19_mf60c37d2d18001c3) {
            LOGGER.warn(
               "Unable to load font '{}' in {} in resourcepack: '{}'",
               arg1_mf60c37d2d18001c3,
               "fonts.json",
               local4_3_mf60c37d2d18001c3.sourcePackId(),
               local5_19_mf60c37d2d18001c3
            );
         }
      }

      return local2_1_mf60c37d2d18001c3;
   }

   public Font createFont() {
      return new Font(this::getFontSetCached, false);
   }

   private void finalizeProviderLoading(List<GlyphProvider.Conditional> arg0_m678ff6d626466c10, GlyphProvider.Conditional arg1_m678ff6d626466c10) {
      arg0_m678ff6d626466c10.add(0, arg1_m678ff6d626466c10);
      IntSet local3_1_m678ff6d626466c10 = new IntOpenHashSet();

      for (GlyphProvider.Conditional local5_3_m678ff6d626466c10 : arg0_m678ff6d626466c10) {
         local3_1_m678ff6d626466c10.addAll(local5_3_m678ff6d626466c10.provider().getSupportedGlyphs());
      }

      local3_1_m678ff6d626466c10.forEach(arg1_mf8a9ae57f0e7384e -> {
         if (arg1_mf8a9ae57f0e7384e != 32) {
            for (GlyphProvider.Conditional local3_2_mf8a9ae57f0e7384e : Lists.reverse(arg0_m678ff6d626466c10)) {
               if (local3_2_mf8a9ae57f0e7384e.provider().getGlyph(arg1_mf8a9ae57f0e7384e) != null) {
                  break;
               }
            }
         }
      });
   }

   private static GlyphProvider.Conditional createFallbackProvider() {
      return new GlyphProvider.Conditional(new AllMissingGlyphProvider(), FontOption.Filter.ALWAYS_PASS);
   }

   private FontSet getFontSetCached(ResourceLocation arg0_meeced47f2b4a576e) {
      FontSet local2_1_meeced47f2b4a576e = this.lastFontSetCache;
      if (local2_1_meeced47f2b4a576e != null && arg0_meeced47f2b4a576e.equals(local2_1_meeced47f2b4a576e.name())) {
         return local2_1_meeced47f2b4a576e;
      }

      FontSet local3_3_meeced47f2b4a576e = this.getFontSetRaw(arg0_meeced47f2b4a576e);
      this.lastFontSetCache = local3_3_meeced47f2b4a576e;
      return local3_3_meeced47f2b4a576e;
   }

   @Override
   public CompletableFuture<Void> reload(
      PreparableReloadListener.PreparationBarrier arg0_m94260f2ae294f40b,
      ResourceManager arg1_m94260f2ae294f40b,
      Executor arg2_m94260f2ae294f40b,
      Executor arg3_m94260f2ae294f40b
   ) {
      return this.prepare(arg1_m94260f2ae294f40b, arg2_m94260f2ae294f40b)
         .thenCompose(arg0_m94260f2ae294f40b::wait)
         .thenAcceptAsync(arg0_m25a64577c6f23f2b -> this.apply(arg0_m25a64577c6f23f2b, Profiler.get()), arg3_m94260f2ae294f40b);
   }

   public void updateOptions(Options arg0_m127a3157282bca67) {
      Set<FontOption> local2_1_m127a3157282bca67 = getFontOptions(arg0_m127a3157282bca67);

      for (FontSet local4_3_m127a3157282bca67 : this.fontSets.values()) {
         local4_3_m127a3157282bca67.reload(local2_1_m127a3157282bca67);
      }
   }

   private static Set<FontOption> getFontOptions(Options arg0_mca2cf205c81bef2a) {
      Set<FontOption> local1_1_mca2cf205c81bef2a = EnumSet.noneOf(FontOption.class);
      if (arg0_mca2cf205c81bef2a.forceUnicodeFont().get()) {
         local1_1_mca2cf205c81bef2a.add(FontOption.UNIFORM);
      }

      if (arg0_mca2cf205c81bef2a.japaneseGlyphVariants().get()) {
         local1_1_mca2cf205c81bef2a.add(FontOption.JAPANESE_VARIANTS);
      }

      return local1_1_mca2cf205c81bef2a;
   }

   @OnlyIn(Dist.CLIENT)
   record BuilderId(ResourceLocation fontId, String pack, int index) {
      @Override
      public String toString() {
         return "(" + this.fontId + ": builder #" + this.index + " from pack " + this.pack + ")";
      }
   }

   @OnlyIn(Dist.CLIENT)
   record BuilderResult(FontManager.BuilderId id, FontOption.Filter filter, Either<CompletableFuture<Optional<GlyphProvider>>, ResourceLocation> result) {
      private GlyphProvider.Conditional mergeFilters(GlyphProvider.Conditional var1) {
         return new GlyphProvider.Conditional(var1.provider(), this.filter.merge(var1.filter()));
      }

      public Optional<List<GlyphProvider.Conditional>> resolve(Function<ResourceLocation, List<GlyphProvider.Conditional>> var1) {
         return this.result
            .map(
               var1x -> var1x.join().map(var1xx -> List.of(new GlyphProvider.Conditional(var1xx, this.filter))),
               var2 -> {
                  List<GlyphProvider.Conditional> var3 = var1.apply(var2);
                  if (var3 == null) {
                     FontManager.LOGGER
                        .warn(
                           "Can't find font {} referenced by builder {}, either because it's missing, failed to load or is part of loading cycle",
                           var2,
                           this.id
                        );
                     return Optional.empty();
                  } else {
                     return Optional.of(var3.stream().map(this::mergeFilters).toList());
                  }
               }
            );
      }
   }

   @OnlyIn(Dist.CLIENT)
   record FontDefinitionFile(List<GlyphProviderDefinition.Conditional> providers) {
      public static final Codec<FontManager.FontDefinitionFile> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(GlyphProviderDefinition.Conditional.CODEC.listOf().fieldOf("providers").forGetter(FontManager.FontDefinitionFile::providers))
            .apply(var0, FontManager.FontDefinitionFile::new)
      );
   }

   @OnlyIn(Dist.CLIENT)
   record Preparation(Map<ResourceLocation, List<GlyphProvider.Conditional>> fontSets, List<GlyphProvider> allProviders) {
   }

   @OnlyIn(Dist.CLIENT)
   record UnresolvedBuilderBundle(ResourceLocation fontId, List<FontManager.BuilderResult> builders, Set<ResourceLocation> dependencies)
      implements DependencySorter.Entry<ResourceLocation> {
      public void add(FontManager.BuilderId var1, FontOption.Filter var2, GlyphProviderDefinition.Reference var3) {
         this.builders.add(new FontManager.BuilderResult(var1, var2, Either.right(var3.id())));
         this.dependencies.add(var3.id());
      }

      public void add(FontManager.BuilderId var1, FontOption.Filter var2, CompletableFuture<Optional<GlyphProvider>> var3) {
         this.builders.add(new FontManager.BuilderResult(var1, var2, Either.left(var3)));
      }

      private Stream<CompletableFuture<Optional<GlyphProvider>>> listBuilders() {
         return this.builders.stream().flatMap(var0 -> var0.result.left().stream());
      }

      @Override
      public void visitRequiredDependencies(Consumer<ResourceLocation> var1) {
         this.dependencies.forEach(var1);
      }

      public UnresolvedBuilderBundle(ResourceLocation var1) {
         this(var1, new ArrayList<>(), new HashSet<>());
      }

      @Override
      public void visitOptionalDependencies(Consumer<ResourceLocation> var1) {
      }

      public Optional<List<GlyphProvider.Conditional>> resolve(Function<ResourceLocation, List<GlyphProvider.Conditional>> var1) {
         ArrayList var2 = new ArrayList();

         for (FontManager.BuilderResult var4 : this.builders) {
            java.util.Optional<java.util.List<com.mojang.blaze3d.font.GlyphProvider.Conditional>> var5 = var4.resolve(var1);
            if (!var5.isPresent()) {
               return Optional.empty();
            }

            var2.addAll((Collection)var5.get());
         }

         return Optional.of(var2);
      }
   }
}
