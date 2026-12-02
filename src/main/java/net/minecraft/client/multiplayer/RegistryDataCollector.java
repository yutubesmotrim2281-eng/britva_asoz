package net.minecraft.client.multiplayer;

import britva.client.bot.BotSessionManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.BotDebugLog;

@OnlyIn(Dist.CLIENT)
public class RegistryDataCollector {
   @Nullable
   private RegistryDataCollector.ContentsCollector contentsCollector;
   @Nullable
   private RegistryDataCollector.TagCollector tagCollector;

   private static <T> Registry.PendingTags<T> resolveRegistryTags(
      RegistryAccess.Frozen arg0_m0de8758cee987099,
      ResourceKey<? extends Registry<? extends T>> arg1_m0de8758cee987099,
      TagNetworkSerialization.NetworkPayload arg2_m0de8758cee987099
   ) {
      Registry<T> local3_1_m0de8758cee987099 = arg0_m0de8758cee987099.lookupOrThrow(arg1_m0de8758cee987099);
      return local3_1_m0de8758cee987099.prepareTagReload(arg2_m0de8758cee987099.resolve(local3_1_m0de8758cee987099));
   }

   private RegistryAccess loadNewElementsAndTags(
      ResourceProvider arg0_m6d03e781a41df8ef, RegistryDataCollector.ContentsCollector arg1_m6d03e781a41df8ef, boolean arg2_m6d03e781a41df8ef
   ) {
      LayeredRegistryAccess<ClientRegistryLayer> local4_1_m6d03e781a41df8ef = ClientRegistryLayer.createRegistryAccess();
      RegistryAccess.Frozen local5_2_m6d03e781a41df8ef = local4_1_m6d03e781a41df8ef.getAccessForLoading(ClientRegistryLayer.REMOTE);
      Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> local6_3_m6d03e781a41df8ef = new HashMap<>();
      arg1_m6d03e781a41df8ef.elements
         .forEach(
            (arg1_m6e2f8cbe73073488, arg2_m6e2f8cbe73073488) -> local6_3_m6d03e781a41df8ef.put(
               (ResourceKey<? extends Registry<?>>)arg1_m6e2f8cbe73073488,
               new RegistryDataLoader.NetworkedRegistryData(
                  (List<RegistrySynchronization.PackedRegistryEntry>)arg2_m6e2f8cbe73073488, TagNetworkSerialization.NetworkPayload.EMPTY
               )
            )
         );
      List<Registry.PendingTags<?>> local7_4_m6d03e781a41df8ef = new ArrayList<>();
      if (this.tagCollector != null) {
         this.tagCollector
            .forEach(
               (arg4_m2ea2dc99819b65d4, arg5_m2ea2dc99819b65d4) -> {
                  if (!arg5_m2ea2dc99819b65d4.isEmpty()) {
                     if (RegistrySynchronization.isNetworkable((ResourceKey<? extends Registry<?>>)arg4_m2ea2dc99819b65d4)) {
                        local6_3_m6d03e781a41df8ef.compute(
                           (ResourceKey<? extends Registry<?>>)arg4_m2ea2dc99819b65d4,
                           (arg1_ma98f0793be0b1d66, arg2_ma98f0793be0b1d66) -> {
                              List<RegistrySynchronization.PackedRegistryEntry> local3_3_ma98f0793be0b1d66 = arg2_ma98f0793be0b1d66 != null
                                 ? arg2_ma98f0793be0b1d66.elements()
                                 : List.of();
                              return new RegistryDataLoader.NetworkedRegistryData(local3_3_ma98f0793be0b1d66, arg5_m2ea2dc99819b65d4);
                           }
                        );
                     } else if (!arg2_m6d03e781a41df8ef) {
                        local7_4_m6d03e781a41df8ef.add(
                           resolveRegistryTags(local5_2_m6d03e781a41df8ef, (ResourceKey<? extends Registry<?>>)arg4_m2ea2dc99819b65d4, arg5_m2ea2dc99819b65d4)
                        );
                     }
                  }
               }
            );
      }

      List<HolderLookup.RegistryLookup<?>> local8_6_m6d03e781a41df8ef = TagLoader.buildUpdatedLookups(local5_2_m6d03e781a41df8ef, local7_4_m6d03e781a41df8ef);

      RegistryAccess.Frozen local9_7_m6d03e781a41df8ef;
      try {
         local9_7_m6d03e781a41df8ef = RegistryDataLoader.load(
               local6_3_m6d03e781a41df8ef, arg0_m6d03e781a41df8ef, local8_6_m6d03e781a41df8ef, RegistryDataLoader.SYNCHRONIZED_REGISTRIES
            )
            .freeze();
      } catch (Exception local10_9_m6d03e781a41df8ef) {
         CrashReport local11_10_m6d03e781a41df8ef = CrashReport.forThrowable(local10_9_m6d03e781a41df8ef, "Network Registry Load");
         addCrashDetails(local11_10_m6d03e781a41df8ef, local6_3_m6d03e781a41df8ef, local7_4_m6d03e781a41df8ef);
         throw new ReportedException(local11_10_m6d03e781a41df8ef);
      }

      RegistryAccess local10_12_m6d03e781a41df8ef = local4_1_m6d03e781a41df8ef.replaceFrom(ClientRegistryLayer.REMOTE, local9_7_m6d03e781a41df8ef)
         .compositeAccess();
      boolean local11_13_m6d03e781a41df8ef = false;

      try {
         local11_13_m6d03e781a41df8ef = ClientPacketListener.britvaTagsBound && BotSessionManager.getInstance().isContextSwapped();
      } catch (Throwable var14) {
      }

      if (local11_13_m6d03e781a41df8ef) {
         sg.BotDebugLog.log("tags", "теги от фонового аккаунта пропущены (конфигурация)");
      } else {
         local7_4_m6d03e781a41df8ef.forEach(Registry.PendingTags::apply);
         ClientPacketListener.britvaTagsBound = true;
      }

      return local10_12_m6d03e781a41df8ef;
   }

   public void appendContents(
      ResourceKey<? extends Registry<?>> arg0_m90f8a8fc7355ae40, List<RegistrySynchronization.PackedRegistryEntry> arg1_m90f8a8fc7355ae40
   ) {
      if (this.contentsCollector == null) {
         this.contentsCollector = new RegistryDataCollector.ContentsCollector();
      }

      this.contentsCollector.append(arg0_m90f8a8fc7355ae40, arg1_m90f8a8fc7355ae40);
   }

   private static void addCrashDetails(
      CrashReport arg0_mbebc473e8b3057c1,
      Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> arg1_mbebc473e8b3057c1,
      List<Registry.PendingTags<?>> arg2_mbebc473e8b3057c1
   ) {
      CrashReportCategory local3_1_mbebc473e8b3057c1 = arg0_mbebc473e8b3057c1.addCategory("Received Elements and Tags");
      local3_1_mbebc473e8b3057c1.setDetail(
         "Dynamic Registries",
         () -> arg1_mbebc473e8b3057c1.entrySet()
            .stream()
            .sorted(Comparator.comparing(arg0_mcaa3bbb8ce27cf46 -> arg0_mcaa3bbb8ce27cf46.getKey().location()))
            .map(
               arg0_mff7267ea748a29f3 -> String.format(
                  Locale.ROOT,
                  "\n\t\t%s: elements=%d tags=%d",
                  arg0_mff7267ea748a29f3.getKey().location(),
                  arg0_mff7267ea748a29f3.getValue().elements().size(),
                  arg0_mff7267ea748a29f3.getValue().tags().size()
               )
            )
            .collect(Collectors.joining())
      );
      local3_1_mbebc473e8b3057c1.setDetail(
         "Static Registries",
         () -> arg2_mbebc473e8b3057c1.stream()
            .sorted(Comparator.comparing(arg0_m576a5e446ef08343 -> arg0_m576a5e446ef08343.key().location()))
            .map(
               arg0_m9dbdf7dc0e5ec6cb -> String.format(Locale.ROOT, "\n\t\t%s: tags=%d", arg0_m9dbdf7dc0e5ec6cb.key().location(), arg0_m9dbdf7dc0e5ec6cb.size())
            )
            .collect(Collectors.joining())
      );
   }

   private void loadOnlyTags(
      RegistryDataCollector.TagCollector arg0_m2ce3413b418289b5, RegistryAccess.Frozen arg1_m2ce3413b418289b5, boolean arg2_m2ce3413b418289b5
   ) {
      arg0_m2ce3413b418289b5.forEach((arg2_mf1fabc137021379f, arg3_mf1fabc137021379f) -> {
         if (arg2_m2ce3413b418289b5 || RegistrySynchronization.isNetworkable((ResourceKey<? extends Registry<?>>)arg2_mf1fabc137021379f)) {
            resolveRegistryTags(arg1_m2ce3413b418289b5, (ResourceKey<? extends Registry<?>>)arg2_mf1fabc137021379f, arg3_mf1fabc137021379f).apply();
         }
      });
   }

   public RegistryAccess.Frozen collectGameRegistries(
      ResourceProvider arg0_m9dc31f9ed85f0a0c, RegistryAccess.Frozen arg1_m9dc31f9ed85f0a0c, boolean arg2_m9dc31f9ed85f0a0c
   ) {
      RegistryAccess local4_1_m9dc31f9ed85f0a0c;
      if (this.contentsCollector != null) {
         local4_1_m9dc31f9ed85f0a0c = this.loadNewElementsAndTags(arg0_m9dc31f9ed85f0a0c, this.contentsCollector, arg2_m9dc31f9ed85f0a0c);
      } else {
         if (this.tagCollector != null) {
            this.loadOnlyTags(this.tagCollector, arg1_m9dc31f9ed85f0a0c, !arg2_m9dc31f9ed85f0a0c);
         }

         local4_1_m9dc31f9ed85f0a0c = arg1_m9dc31f9ed85f0a0c;
      }

      return local4_1_m9dc31f9ed85f0a0c.freeze();
   }

   public void appendTags(Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> arg0_m30454337bc00b6f0) {
      if (this.tagCollector == null) {
         this.tagCollector = new RegistryDataCollector.TagCollector();
      }

      arg0_m30454337bc00b6f0.forEach(this.tagCollector::append);
   }

   @OnlyIn(Dist.CLIENT)
   static class ContentsCollector {
      final Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>> elements = new HashMap<>();

      public void append(ResourceKey<? extends Registry<?>> var1, List<RegistrySynchronization.PackedRegistryEntry> var2) {
         java.util.List<net.minecraft.core.RegistrySynchronization.PackedRegistryEntry> var3 = this.elements.computeIfAbsent(var1, var0 -> new ArrayList<>());
         if (!var3.isEmpty() && !var2.isEmpty()) {
            HashSet var4 = new HashSet(var2.size());

            for (RegistrySynchronization.PackedRegistryEntry var6 : var2) {
               var4.add(var6.id());
            }

            var3.removeIf(var1x -> var4.contains(var1x.id()));
         }

         var3.addAll(var2);
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class TagCollector {
      private final Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> tags = new HashMap<>();

      public void forEach(BiConsumer<? super ResourceKey<? extends Registry<?>>, ? super TagNetworkSerialization.NetworkPayload> var1) {
         this.tags.forEach(var1);
      }

      public void append(ResourceKey<? extends Registry<?>> var1, TagNetworkSerialization.NetworkPayload var2) {
         this.tags.put(var1, var2);
      }
   }
}
