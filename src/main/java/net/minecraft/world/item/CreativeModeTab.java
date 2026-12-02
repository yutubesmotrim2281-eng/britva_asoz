package net.minecraft.world.item;

import java.util.Collection;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.ItemLike;

public class CreativeModeTab {
   static final ResourceLocation DEFAULT_BACKGROUND = createTextureLocation("items");
   private final Component displayName;
   ResourceLocation backgroundTexture = DEFAULT_BACKGROUND;
   boolean canScroll = true;
   boolean showTitle = true;
   boolean alignedRight = false;
   private final CreativeModeTab.Row row;
   private final int column;
   private final CreativeModeTab.Type type;
   @Nullable
   private ItemStack iconItemStack;
   private Collection<ItemStack> displayItems = ItemStackLinkedSet.createTypeAndComponentsSet();
   private Set<ItemStack> displayItemsSearchTab = ItemStackLinkedSet.createTypeAndComponentsSet();
   private final Supplier<ItemStack> iconGenerator;
   private final CreativeModeTab.DisplayItemsGenerator displayItemsGenerator;

   public boolean isAlignedRight() {
      return this.alignedRight;
   }

   public int column() {
      return this.column;
   }

   public Collection<ItemStack> getDisplayItems() {
      return this.displayItems;
   }

   CreativeModeTab(
      CreativeModeTab.Row arg0_mc168e4a302f0664e,
      int arg1_mc168e4a302f0664e,
      CreativeModeTab.Type arg2_mc168e4a302f0664e,
      Component arg3_mc168e4a302f0664e,
      Supplier<ItemStack> arg4_mc168e4a302f0664e,
      CreativeModeTab.DisplayItemsGenerator arg5_mc168e4a302f0664e
   ) {
      this.row = arg0_mc168e4a302f0664e;
      this.column = arg1_mc168e4a302f0664e;
      this.displayName = arg3_mc168e4a302f0664e;
      this.iconGenerator = arg4_mc168e4a302f0664e;
      this.displayItemsGenerator = arg5_mc168e4a302f0664e;
      this.type = arg2_mc168e4a302f0664e;
   }

   public Collection<ItemStack> getSearchTabDisplayItems() {
      return this.displayItemsSearchTab;
   }

   public ResourceLocation getBackgroundTexture() {
      return this.backgroundTexture;
   }

   public static CreativeModeTab.Builder builder(CreativeModeTab.Row arg0_m8344b78476a48253, int arg1_m8344b78476a48253) {
      return new CreativeModeTab.Builder(arg0_m8344b78476a48253, arg1_m8344b78476a48253);
   }

   public CreativeModeTab.Type getType() {
      return this.type;
   }

   public boolean showTitle() {
      return this.showTitle;
   }

   public boolean contains(ItemStack arg0_m64295f282480ce32) {
      return this.displayItemsSearchTab.contains(arg0_m64295f282480ce32);
   }

   public Component getDisplayName() {
      return this.displayName;
   }

   public boolean hasAnyItems() {
      return !this.displayItems.isEmpty();
   }

   public CreativeModeTab.Row row() {
      return this.row;
   }

   public ItemStack getIconItem() {
      if (this.iconItemStack == null) {
         this.iconItemStack = this.iconGenerator.get();
      }

      return this.iconItemStack;
   }

   public boolean canScroll() {
      return this.canScroll;
   }

   public boolean shouldDisplay() {
      return this.type != CreativeModeTab.Type.CATEGORY || this.hasAnyItems();
   }

   public static ResourceLocation createTextureLocation(String arg0_m54678d3a94812338) {
      return ResourceLocation.withDefaultNamespace("textures/gui/container/creative_inventory/tab_" + arg0_m54678d3a94812338 + ".png");
   }

   public void buildContents(CreativeModeTab.ItemDisplayParameters arg0_ma477b8df0b780245) {
      CreativeModeTab.ItemDisplayBuilder local2_1_ma477b8df0b780245 = new CreativeModeTab.ItemDisplayBuilder(this, arg0_ma477b8df0b780245.enabledFeatures);
      ResourceKey<CreativeModeTab> local3_2_ma477b8df0b780245 = BuiltInRegistries.CREATIVE_MODE_TAB
         .getResourceKey(this)
         .orElseThrow(() -> new IllegalStateException("Unregistered creative tab: " + this));
      this.displayItemsGenerator.accept(arg0_ma477b8df0b780245, local2_1_ma477b8df0b780245);
      this.displayItems = local2_1_ma477b8df0b780245.tabContents;
      this.displayItemsSearchTab = local2_1_ma477b8df0b780245.searchTabContents;
   }

   public static class Builder {
      private static final CreativeModeTab.DisplayItemsGenerator EMPTY_GENERATOR = (arg0_mcd0a91e8e3631585, arg1_mcd0a91e8e3631585) -> {};
      private final CreativeModeTab.Row row;
      private final int column;
      private Component displayName = Component.empty();
      private Supplier<ItemStack> iconGenerator = () -> ItemStack.EMPTY;
      private CreativeModeTab.DisplayItemsGenerator displayItemsGenerator = EMPTY_GENERATOR;
      private boolean canScroll = true;
      private boolean showTitle = true;
      private boolean alignedRight = false;
      private CreativeModeTab.Type type = CreativeModeTab.Type.CATEGORY;
      private ResourceLocation backgroundTexture = CreativeModeTab.DEFAULT_BACKGROUND;

      public CreativeModeTab.Builder title(Component arg0_m73a59629bcc743f4) {
         this.displayName = arg0_m73a59629bcc743f4;
         return this;
      }

      public CreativeModeTab.Builder hideTitle() {
         this.showTitle = false;
         return this;
      }

      public CreativeModeTab.Builder alignedRight() {
         this.alignedRight = true;
         return this;
      }

      public Builder(CreativeModeTab.Row arg0_mc4755ca615d869e4, int arg1_mc4755ca615d869e4) {
         this.row = arg0_mc4755ca615d869e4;
         this.column = arg1_mc4755ca615d869e4;
      }

      protected CreativeModeTab.Builder type(CreativeModeTab.Type arg0_m1751ea0ef62e727a) {
         this.type = arg0_m1751ea0ef62e727a;
         return this;
      }

      public CreativeModeTab build() {
         if ((this.type == CreativeModeTab.Type.HOTBAR || this.type == CreativeModeTab.Type.INVENTORY) && this.displayItemsGenerator != EMPTY_GENERATOR) {
            throw new IllegalStateException("Special tabs can't have display items");
         }

         CreativeModeTab local1_3_m89d0fefea6c33b3f = new CreativeModeTab(
            this.row, this.column, this.type, this.displayName, this.iconGenerator, this.displayItemsGenerator
         );
         local1_3_m89d0fefea6c33b3f.alignedRight = this.alignedRight;
         local1_3_m89d0fefea6c33b3f.showTitle = this.showTitle;
         local1_3_m89d0fefea6c33b3f.canScroll = this.canScroll;
         local1_3_m89d0fefea6c33b3f.backgroundTexture = this.backgroundTexture;
         return local1_3_m89d0fefea6c33b3f;
      }

      public CreativeModeTab.Builder backgroundTexture(ResourceLocation arg0_mdfa6db2d44fb6e89) {
         this.backgroundTexture = arg0_mdfa6db2d44fb6e89;
         return this;
      }

      public CreativeModeTab.Builder icon(Supplier<ItemStack> arg0_m1bae88f53cbb8e5c) {
         this.iconGenerator = arg0_m1bae88f53cbb8e5c;
         return this;
      }

      public CreativeModeTab.Builder displayItems(CreativeModeTab.DisplayItemsGenerator arg0_m7f270ae60a6d722e) {
         this.displayItemsGenerator = arg0_m7f270ae60a6d722e;
         return this;
      }

      public CreativeModeTab.Builder noScrollBar() {
         this.canScroll = false;
         return this;
      }
   }

   @FunctionalInterface
   public interface DisplayItemsGenerator {
      void accept(CreativeModeTab.ItemDisplayParameters var1, CreativeModeTab.Output var2);
   }

   static class ItemDisplayBuilder implements CreativeModeTab.Output {
      public final Collection<ItemStack> tabContents = ItemStackLinkedSet.createTypeAndComponentsSet();
      public final Set<ItemStack> searchTabContents = ItemStackLinkedSet.createTypeAndComponentsSet();
      private final CreativeModeTab tab;
      private final FeatureFlagSet featureFlagSet;

      public ItemDisplayBuilder(CreativeModeTab arg0_m5802413357d0e957, FeatureFlagSet arg1_m5802413357d0e957) {
         this.tab = arg0_m5802413357d0e957;
         this.featureFlagSet = arg1_m5802413357d0e957;
      }

      @Override
      public void accept(ItemStack arg0_m92da0eca563882e0, CreativeModeTab.TabVisibility arg1_m92da0eca563882e0) {
         if (arg0_m92da0eca563882e0.getCount() != 1) {
            throw new IllegalArgumentException("Stack size must be exactly 1");
         }

         boolean local3_4_m92da0eca563882e0 = this.tabContents.contains(arg0_m92da0eca563882e0)
            && arg1_m92da0eca563882e0 != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY;
         if (local3_4_m92da0eca563882e0) {
            throw new IllegalStateException(
               "Accidentally adding the same item stack twice "
                  + arg0_m92da0eca563882e0.getDisplayName().getString()
                  + " to a Creative Mode Tab: "
                  + this.tab.getDisplayName().getString()
            );
         }

         if (arg0_m92da0eca563882e0.getItem().isEnabled(this.featureFlagSet)) {
            switch (arg1_m92da0eca563882e0) {
               case PARENT_AND_SEARCH_TABS:
                  this.tabContents.add(arg0_m92da0eca563882e0);
                  this.searchTabContents.add(arg0_m92da0eca563882e0);
                  break;
               case PARENT_TAB_ONLY:
                  this.tabContents.add(arg0_m92da0eca563882e0);
                  break;
               case SEARCH_TAB_ONLY:
                  this.searchTabContents.add(arg0_m92da0eca563882e0);
            }
         }
      }
   }

   public record ItemDisplayParameters(FeatureFlagSet enabledFeatures, boolean hasPermissions, HolderLookup.Provider holders) {
      public boolean needsUpdate(FeatureFlagSet arg0_mf4ae9bffaf93dfe5, boolean arg1_mf4ae9bffaf93dfe5, HolderLookup.Provider arg2_mf4ae9bffaf93dfe5) {
         return !this.enabledFeatures.equals(arg0_mf4ae9bffaf93dfe5) || this.hasPermissions != arg1_mf4ae9bffaf93dfe5 || this.holders != arg2_mf4ae9bffaf93dfe5;
      }
   }

   public interface Output {
      void accept(ItemStack var1, CreativeModeTab.TabVisibility var2);

      default void accept(ItemLike var1, CreativeModeTab.TabVisibility var2) {
         this.accept(new ItemStack(var1), var2);
      }

      default void accept(ItemStack var1) {
         this.accept(var1, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
      }

      default void accept(ItemLike var1) {
         this.accept(new ItemStack(var1), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
      }

      default void acceptAll(Collection<ItemStack> var1) {
         this.acceptAll(var1, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
      }

      default void acceptAll(Collection<ItemStack> var1, CreativeModeTab.TabVisibility var2) {
         var1.forEach(var2x -> this.accept(var2x, var2));
      }
   }

   public enum Row {
      TOP,
      BOTTOM;
   }

   protected enum TabVisibility {
      PARENT_AND_SEARCH_TABS,
      PARENT_TAB_ONLY,
      SEARCH_TAB_ONLY;
   }

   public enum Type {
      CATEGORY,
      INVENTORY,
      HOTBAR,
      SEARCH;
   }
}
