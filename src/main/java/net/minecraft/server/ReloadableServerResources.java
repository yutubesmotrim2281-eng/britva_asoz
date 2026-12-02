package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleReloadInstance;
import net.minecraft.util.Unit;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeManager;
import org.slf4j.Logger;

public class ReloadableServerResources {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final CompletableFuture<Unit> DATA_RELOAD_INITIAL_TASK = CompletableFuture.completedFuture(Unit.INSTANCE);
   private final ReloadableServerRegistries.Holder fullRegistryHolder;
   private final Commands commands;
   private final RecipeManager recipes;
   private final ServerAdvancementManager advancements;
   private final ServerFunctionLibrary functionLibrary;
   private final List<Registry.PendingTags<?>> postponedTags;

   public Commands getCommands() {
      return this.commands;
   }

   public static CompletableFuture<ReloadableServerResources> loadResources(
      ResourceManager arg0_mbfb39ce48394bdce,
      LayeredRegistryAccess<RegistryLayer> arg1_mbfb39ce48394bdce,
      List<Registry.PendingTags<?>> arg2_mbfb39ce48394bdce,
      FeatureFlagSet arg3_mbfb39ce48394bdce,
      Commands.CommandSelection arg4_mbfb39ce48394bdce,
      int arg5_mbfb39ce48394bdce,
      Executor arg6_mbfb39ce48394bdce,
      Executor arg7_mbfb39ce48394bdce
   ) {
      return ReloadableServerRegistries.reload(arg1_mbfb39ce48394bdce, arg2_mbfb39ce48394bdce, arg0_mbfb39ce48394bdce, arg6_mbfb39ce48394bdce)
         .thenCompose(
            arg7_m5d8c926c430f1cd6 -> {
               ReloadableServerResources local8_1_m5d8c926c430f1cd6 = new ReloadableServerResources(
                  arg7_m5d8c926c430f1cd6.layers(),
                  arg7_m5d8c926c430f1cd6.lookupWithUpdatedTags(),
                  arg3_mbfb39ce48394bdce,
                  arg4_mbfb39ce48394bdce,
                  arg2_mbfb39ce48394bdce,
                  arg5_mbfb39ce48394bdce
               );
               return SimpleReloadInstance.create(
                     arg0_mbfb39ce48394bdce,
                     local8_1_m5d8c926c430f1cd6.listeners(),
                     arg6_mbfb39ce48394bdce,
                     arg7_mbfb39ce48394bdce,
                     DATA_RELOAD_INITIAL_TASK,
                     LOGGER.isDebugEnabled()
                  )
                  .done()
                  .thenApply(arg1_m2a9d2ea272cff59d -> local8_1_m5d8c926c430f1cd6);
            }
         );
   }

   public RecipeManager getRecipeManager() {
      return this.recipes;
   }

   private ReloadableServerResources(
      LayeredRegistryAccess<RegistryLayer> arg0_mac8c60a003bcc434,
      HolderLookup.Provider arg1_mac8c60a003bcc434,
      FeatureFlagSet arg2_mac8c60a003bcc434,
      Commands.CommandSelection arg3_mac8c60a003bcc434,
      List<Registry.PendingTags<?>> arg4_mac8c60a003bcc434,
      int arg5_mac8c60a003bcc434
   ) {
      this.fullRegistryHolder = new ReloadableServerRegistries.Holder(arg0_mac8c60a003bcc434.compositeAccess());
      this.postponedTags = arg4_mac8c60a003bcc434;
      this.recipes = new RecipeManager(arg1_mac8c60a003bcc434);
      this.commands = new Commands(arg3_mac8c60a003bcc434, CommandBuildContext.simple(arg1_mac8c60a003bcc434, arg2_mac8c60a003bcc434));
      this.advancements = new ServerAdvancementManager(arg1_mac8c60a003bcc434);
      this.functionLibrary = new ServerFunctionLibrary(arg5_mac8c60a003bcc434, this.commands.getDispatcher());
   }

   public ReloadableServerRegistries.Holder fullRegistries() {
      return this.fullRegistryHolder;
   }

   public ServerAdvancementManager getAdvancements() {
      return this.advancements;
   }

   public ServerFunctionLibrary getFunctionLibrary() {
      return this.functionLibrary;
   }

   public List<PreparableReloadListener> listeners() {
      return List.of(this.recipes, this.functionLibrary, this.advancements);
   }

   public void updateStaticRegistryTags() {
      this.postponedTags.forEach(Registry.PendingTags::apply);
   }
}
