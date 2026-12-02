package net.minecraft.stats;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookRemovePacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookSettingsPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.slf4j.Logger;
import net.minecraft.ResourceLocationException;

public class ServerRecipeBook extends RecipeBook {
   public static final String RECIPE_BOOK_TAG = "recipeBook";
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ServerRecipeBook.DisplayResolver displayResolver;
   @VisibleForTesting
   protected final Set<ResourceKey<Recipe<?>>> known = Sets.newIdentityHashSet();
   @VisibleForTesting
   protected final Set<ResourceKey<Recipe<?>>> highlight = Sets.newIdentityHashSet();

   public void removeHighlight(ResourceKey<Recipe<?>> arg0_mbd58ffe2038ae407) {
      this.highlight.remove(arg0_mbd58ffe2038ae407);
   }

   public CompoundTag toNbt() {
      CompoundTag local1_1_ma65c1b07ee5dbdcc = new CompoundTag();
      this.getBookSettings().write(local1_1_ma65c1b07ee5dbdcc);
      ListTag local2_2_ma65c1b07ee5dbdcc = new ListTag();

      for (ResourceKey<Recipe<?>> local4_4_ma65c1b07ee5dbdcc : this.known) {
         local2_2_ma65c1b07ee5dbdcc.add(StringTag.valueOf(local4_4_ma65c1b07ee5dbdcc.location().toString()));
      }

      local1_1_ma65c1b07ee5dbdcc.put("recipes", local2_2_ma65c1b07ee5dbdcc);
      ListTag local3_7_ma65c1b07ee5dbdcc = new ListTag();

      for (ResourceKey<Recipe<?>> local5_9_ma65c1b07ee5dbdcc : this.highlight) {
         local3_7_ma65c1b07ee5dbdcc.add(StringTag.valueOf(local5_9_ma65c1b07ee5dbdcc.location().toString()));
      }

      local1_1_ma65c1b07ee5dbdcc.put("toBeDisplayed", local3_7_ma65c1b07ee5dbdcc);
      return local1_1_ma65c1b07ee5dbdcc;
   }

   public int addRecipes(Collection<RecipeHolder<?>> arg0_mf9322779890bf2ae, ServerPlayer arg1_mf9322779890bf2ae) {
      List<ClientboundRecipeBookAddPacket.Entry> local3_1_mf9322779890bf2ae = new ArrayList<>();

      for (RecipeHolder<?> local5_3_mf9322779890bf2ae : arg0_mf9322779890bf2ae) {
         ResourceKey<Recipe<?>> local6_4_mf9322779890bf2ae = local5_3_mf9322779890bf2ae.id();
         if (!this.known.contains(local6_4_mf9322779890bf2ae) && !local5_3_mf9322779890bf2ae.value().isSpecial()) {
            this.add(local6_4_mf9322779890bf2ae);
            this.addHighlight(local6_4_mf9322779890bf2ae);
            this.displayResolver
               .displaysForRecipe(
                  local6_4_mf9322779890bf2ae,
                  arg2_m13d1224dd48119d5 -> local3_1_mf9322779890bf2ae.add(
                     new ClientboundRecipeBookAddPacket.Entry(arg2_m13d1224dd48119d5, local5_3_mf9322779890bf2ae.value().showNotification(), true)
                  )
               );
            CriteriaTriggers.RECIPE_UNLOCKED.trigger(arg1_mf9322779890bf2ae, local5_3_mf9322779890bf2ae);
         }
      }

      if (!local3_1_mf9322779890bf2ae.isEmpty()) {
         arg1_mf9322779890bf2ae.connection.send(new ClientboundRecipeBookAddPacket(local3_1_mf9322779890bf2ae, false));
      }

      return local3_1_mf9322779890bf2ae.size();
   }

   public void copyOverData(ServerRecipeBook arg0_m2c15cad6ecb47886) {
      this.known.clear();
      this.highlight.clear();
      this.bookSettings.replaceFrom(arg0_m2c15cad6ecb47886.bookSettings);
      this.known.addAll(arg0_m2c15cad6ecb47886.known);
      this.highlight.addAll(arg0_m2c15cad6ecb47886.highlight);
   }

   public int removeRecipes(Collection<RecipeHolder<?>> arg0_m9e93fb7d8260d3d4, ServerPlayer arg1_m9e93fb7d8260d3d4) {
      List<RecipeDisplayId> local3_1_m9e93fb7d8260d3d4 = Lists.newArrayList();

      for (RecipeHolder<?> local5_3_m9e93fb7d8260d3d4 : arg0_m9e93fb7d8260d3d4) {
         ResourceKey<Recipe<?>> local6_4_m9e93fb7d8260d3d4 = local5_3_m9e93fb7d8260d3d4.id();
         if (this.known.contains(local6_4_m9e93fb7d8260d3d4)) {
            this.remove(local6_4_m9e93fb7d8260d3d4);
            this.displayResolver
               .displaysForRecipe(local6_4_m9e93fb7d8260d3d4, arg1_meb3fa490b689c4db -> local3_1_m9e93fb7d8260d3d4.add(arg1_meb3fa490b689c4db.id()));
         }
      }

      if (!local3_1_m9e93fb7d8260d3d4.isEmpty()) {
         arg1_m9e93fb7d8260d3d4.connection.send(new ClientboundRecipeBookRemovePacket(local3_1_m9e93fb7d8260d3d4));
      }

      return local3_1_m9e93fb7d8260d3d4.size();
   }

   public ServerRecipeBook(ServerRecipeBook.DisplayResolver arg0_me1566129e95df825) {
      this.displayResolver = arg0_me1566129e95df825;
   }

   public boolean contains(ResourceKey<Recipe<?>> arg0_mb8876771ccf693b9) {
      return this.known.contains(arg0_mb8876771ccf693b9);
   }

   public void sendInitialRecipeBook(ServerPlayer arg0_m82fcd6f803e4ed05) {
      arg0_m82fcd6f803e4ed05.connection.send(new ClientboundRecipeBookSettingsPacket(this.getBookSettings()));
      List<ClientboundRecipeBookAddPacket.Entry> local2_1_m82fcd6f803e4ed05 = new ArrayList<>(this.known.size());

      for (ResourceKey<Recipe<?>> local4_3_m82fcd6f803e4ed05 : this.known) {
         this.displayResolver
            .displaysForRecipe(
               local4_3_m82fcd6f803e4ed05,
               arg2_m393e6c254054ee20 -> local2_1_m82fcd6f803e4ed05.add(
                  new ClientboundRecipeBookAddPacket.Entry(arg2_m393e6c254054ee20, false, this.highlight.contains(local4_3_m82fcd6f803e4ed05))
               )
            );
      }

      arg0_m82fcd6f803e4ed05.connection.send(new ClientboundRecipeBookAddPacket(local2_1_m82fcd6f803e4ed05, true));
   }

   private void addHighlight(ResourceKey<Recipe<?>> arg0_m98b8ff1a0d5273bf) {
      this.highlight.add(arg0_m98b8ff1a0d5273bf);
   }

   public void remove(ResourceKey<Recipe<?>> arg0_me438b7f68c3ea6b3) {
      this.known.remove(arg0_me438b7f68c3ea6b3);
      this.highlight.remove(arg0_me438b7f68c3ea6b3);
   }

   public void add(ResourceKey<Recipe<?>> arg0_m54eaa0f2e001a071) {
      this.known.add(arg0_m54eaa0f2e001a071);
   }

   public void fromNbt(CompoundTag arg0_m51c005b74807c84d, Predicate<ResourceKey<Recipe<?>>> arg1_m51c005b74807c84d) {
      this.setBookSettings(RecipeBookSettings.read(arg0_m51c005b74807c84d));
      ListTag local3_1_m51c005b74807c84d = arg0_m51c005b74807c84d.getList("recipes", 8);
      this.loadRecipes(local3_1_m51c005b74807c84d, this::add, arg1_m51c005b74807c84d);
      ListTag local4_2_m51c005b74807c84d = arg0_m51c005b74807c84d.getList("toBeDisplayed", 8);
      this.loadRecipes(local4_2_m51c005b74807c84d, this::addHighlight, arg1_m51c005b74807c84d);
   }

   private void loadRecipes(
      ListTag arg0_mf630f0f8d8079702, Consumer<ResourceKey<Recipe<?>>> arg1_mf630f0f8d8079702, Predicate<ResourceKey<Recipe<?>>> arg2_mf630f0f8d8079702
   ) {
      for (int local4_1_mf630f0f8d8079702 = 0; local4_1_mf630f0f8d8079702 < arg0_mf630f0f8d8079702.size(); local4_1_mf630f0f8d8079702++) {
         String local5_2_mf630f0f8d8079702 = arg0_mf630f0f8d8079702.getString(local4_1_mf630f0f8d8079702);

         try {
            ResourceKey<Recipe<?>> local6_3_mf630f0f8d8079702 = ResourceKey.create(Registries.RECIPE, ResourceLocation.parse(local5_2_mf630f0f8d8079702));
            if (!arg2_mf630f0f8d8079702.test(local6_3_mf630f0f8d8079702)) {
               LOGGER.error("Tried to load unrecognized recipe: {} removed now.", local6_3_mf630f0f8d8079702);
            } else {
               arg1_mf630f0f8d8079702.accept(local6_3_mf630f0f8d8079702);
            }
         } catch (net.minecraft.ResourceLocationException local6_7_mf630f0f8d8079702) {
            LOGGER.error("Tried to load improperly formatted recipe: {} removed now.", local5_2_mf630f0f8d8079702);
         }
      }
   }

   @FunctionalInterface
   public interface DisplayResolver {
      void displaysForRecipe(ResourceKey<Recipe<?>> var1, Consumer<RecipeDisplayEntry> var2);
   }
}
