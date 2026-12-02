package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap.Entry;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, StackedContentsCompatible, RecipeCraftingHolder {
   protected static final int SLOT_INPUT = 0;
   protected static final int SLOT_FUEL = 1;
   protected static final int SLOT_RESULT = 2;
   public static final int DATA_LIT_TIME = 0;
   private static final int[] SLOTS_FOR_UP = new int[]{0};
   private static final int[] SLOTS_FOR_DOWN = new int[]{2, 1};
   private static final int[] SLOTS_FOR_SIDES = new int[]{1};
   public static final int DATA_LIT_DURATION = 1;
   public static final int DATA_COOKING_PROGRESS = 2;
   public static final int DATA_COOKING_TOTAL_TIME = 3;
   public static final int NUM_DATA_VALUES = 4;
   public static final int BURN_TIME_STANDARD = 200;
   public static final int BURN_COOL_SPEED = 2;
   protected NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
   int litTimeRemaining;
   int litTotalTime;
   int cookingTimer;
   int cookingTotalTime;
   protected final ContainerData dataAccess = new ContainerData() {
      @Override
      public int get(int arg0_ma7f8ef57e06e9dd0) {
         switch (arg0_ma7f8ef57e06e9dd0) {
            case 0:
               return AbstractFurnaceBlockEntity.this.litTimeRemaining;
            case 1:
               return AbstractFurnaceBlockEntity.this.litTotalTime;
            case 2:
               return AbstractFurnaceBlockEntity.this.cookingTimer;
            case 3:
               return AbstractFurnaceBlockEntity.this.cookingTotalTime;
            default:
               return 0;
         }
      }

      @Override
      public int getCount() {
         return 4;
      }

      @Override
      public void set(int arg0_m49c221d6033535fc, int arg1_m49c221d6033535fc) {
         switch (arg0_m49c221d6033535fc) {
            case 0:
               AbstractFurnaceBlockEntity.this.litTimeRemaining = arg1_m49c221d6033535fc;
               break;
            case 1:
               AbstractFurnaceBlockEntity.this.litTotalTime = arg1_m49c221d6033535fc;
               break;
            case 2:
               AbstractFurnaceBlockEntity.this.cookingTimer = arg1_m49c221d6033535fc;
               break;
            case 3:
               AbstractFurnaceBlockEntity.this.cookingTotalTime = arg1_m49c221d6033535fc;
         }
      }
   };
   private final Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> recipesUsed = new Reference2IntOpenHashMap<>();
   private final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> quickCheck;

   @Override
   public void setItem(int arg0_m0d93bfc1d4fe5953, ItemStack arg1_m0d93bfc1d4fe5953) {
      ItemStack local3_1_m0d93bfc1d4fe5953 = this.items.get(arg0_m0d93bfc1d4fe5953);
      boolean local4_4_m0d93bfc1d4fe5953 = !arg1_m0d93bfc1d4fe5953.isEmpty()
         && ItemStack.isSameItemSameComponents(local3_1_m0d93bfc1d4fe5953, arg1_m0d93bfc1d4fe5953);
      this.items.set(arg0_m0d93bfc1d4fe5953, arg1_m0d93bfc1d4fe5953);
      arg1_m0d93bfc1d4fe5953.limitSize(this.getMaxStackSize(arg1_m0d93bfc1d4fe5953));
      if (arg0_m0d93bfc1d4fe5953 == 0 && !local4_4_m0d93bfc1d4fe5953 && this.level instanceof ServerLevel local5_5_m0d93bfc1d4fe5953) {
         this.cookingTotalTime = getTotalCookTime(local5_5_m0d93bfc1d4fe5953, this);
         this.cookingTimer = 0;
         this.setChanged();
      }
   }

   @Override
   public boolean canPlaceItemThroughFace(int arg0_mbb209aa0d3efed94, ItemStack arg1_mbb209aa0d3efed94, @Nullable Direction arg2_mbb209aa0d3efed94) {
      return this.canPlaceItem(arg0_mbb209aa0d3efed94, arg1_mbb209aa0d3efed94);
   }

   public void awardUsedRecipesAndPopExperience(ServerPlayer arg0_mbbeb2d796b482aa3) {
      List<RecipeHolder<?>> local2_1_mbbeb2d796b482aa3 = this.getRecipesToAwardAndPopExperience(
         arg0_mbbeb2d796b482aa3.serverLevel(), arg0_mbbeb2d796b482aa3.position()
      );
      arg0_mbbeb2d796b482aa3.awardRecipes(local2_1_mbbeb2d796b482aa3);

      for (RecipeHolder<?> local4_3_mbbeb2d796b482aa3 : local2_1_mbbeb2d796b482aa3) {
         if (local4_3_mbbeb2d796b482aa3 != null) {
            arg0_mbbeb2d796b482aa3.triggerRecipeCrafted(local4_3_mbbeb2d796b482aa3, this.items);
         }
      }

      this.recipesUsed.clear();
   }

   public static void serverTick(
      ServerLevel arg0_m1afef2a096d4aa2e, BlockPos arg1_m1afef2a096d4aa2e, BlockState arg2_m1afef2a096d4aa2e, AbstractFurnaceBlockEntity arg3_m1afef2a096d4aa2e
   ) {
      boolean local4_1_m1afef2a096d4aa2e = arg3_m1afef2a096d4aa2e.isLit();
      boolean local5_2_m1afef2a096d4aa2e = false;
      if (arg3_m1afef2a096d4aa2e.isLit()) {
         arg3_m1afef2a096d4aa2e.litTimeRemaining--;
      }

      ItemStack local6_4_m1afef2a096d4aa2e = arg3_m1afef2a096d4aa2e.items.get(1);
      ItemStack local7_5_m1afef2a096d4aa2e = arg3_m1afef2a096d4aa2e.items.get(0);
      boolean local8_8_m1afef2a096d4aa2e = !local7_5_m1afef2a096d4aa2e.isEmpty();
      boolean local9_11_m1afef2a096d4aa2e = !local6_4_m1afef2a096d4aa2e.isEmpty();
      if (arg3_m1afef2a096d4aa2e.isLit() || local9_11_m1afef2a096d4aa2e && local8_8_m1afef2a096d4aa2e) {
         SingleRecipeInput local10_13_m1afef2a096d4aa2e = new SingleRecipeInput(local7_5_m1afef2a096d4aa2e);
         RecipeHolder<? extends AbstractCookingRecipe> local11_14_m1afef2a096d4aa2e;
         if (local8_8_m1afef2a096d4aa2e) {
            local11_14_m1afef2a096d4aa2e = arg3_m1afef2a096d4aa2e.quickCheck.getRecipeFor(local10_13_m1afef2a096d4aa2e, arg0_m1afef2a096d4aa2e).orElse(null);
         } else {
            local11_14_m1afef2a096d4aa2e = null;
         }

         int local12_17_m1afef2a096d4aa2e = arg3_m1afef2a096d4aa2e.getMaxStackSize();
         if (!arg3_m1afef2a096d4aa2e.isLit()
            && canBurn(
               arg0_m1afef2a096d4aa2e.registryAccess(),
               local11_14_m1afef2a096d4aa2e,
               local10_13_m1afef2a096d4aa2e,
               arg3_m1afef2a096d4aa2e.items,
               local12_17_m1afef2a096d4aa2e
            )) {
            arg3_m1afef2a096d4aa2e.litTimeRemaining = arg3_m1afef2a096d4aa2e.getBurnDuration(arg0_m1afef2a096d4aa2e.fuelValues(), local6_4_m1afef2a096d4aa2e);
            arg3_m1afef2a096d4aa2e.litTotalTime = arg3_m1afef2a096d4aa2e.litTimeRemaining;
            if (arg3_m1afef2a096d4aa2e.isLit()) {
               local5_2_m1afef2a096d4aa2e = true;
               if (local9_11_m1afef2a096d4aa2e) {
                  Item local13_18_m1afef2a096d4aa2e = local6_4_m1afef2a096d4aa2e.getItem();
                  local6_4_m1afef2a096d4aa2e.shrink(1);
                  if (local6_4_m1afef2a096d4aa2e.isEmpty()) {
                     arg3_m1afef2a096d4aa2e.items.set(1, local13_18_m1afef2a096d4aa2e.getCraftingRemainder());
                  }
               }
            }
         }

         if (arg3_m1afef2a096d4aa2e.isLit()
            && canBurn(
               arg0_m1afef2a096d4aa2e.registryAccess(),
               local11_14_m1afef2a096d4aa2e,
               local10_13_m1afef2a096d4aa2e,
               arg3_m1afef2a096d4aa2e.items,
               local12_17_m1afef2a096d4aa2e
            )) {
            arg3_m1afef2a096d4aa2e.cookingTimer++;
            if (arg3_m1afef2a096d4aa2e.cookingTimer == arg3_m1afef2a096d4aa2e.cookingTotalTime) {
               arg3_m1afef2a096d4aa2e.cookingTimer = 0;
               arg3_m1afef2a096d4aa2e.cookingTotalTime = getTotalCookTime(arg0_m1afef2a096d4aa2e, arg3_m1afef2a096d4aa2e);
               if (burn(
                  arg0_m1afef2a096d4aa2e.registryAccess(),
                  local11_14_m1afef2a096d4aa2e,
                  local10_13_m1afef2a096d4aa2e,
                  arg3_m1afef2a096d4aa2e.items,
                  local12_17_m1afef2a096d4aa2e
               )) {
                  arg3_m1afef2a096d4aa2e.setRecipeUsed(local11_14_m1afef2a096d4aa2e);
               }

               local5_2_m1afef2a096d4aa2e = true;
            }
         } else {
            arg3_m1afef2a096d4aa2e.cookingTimer = 0;
         }
      } else if (!arg3_m1afef2a096d4aa2e.isLit() && arg3_m1afef2a096d4aa2e.cookingTimer > 0) {
         arg3_m1afef2a096d4aa2e.cookingTimer = Mth.clamp(arg3_m1afef2a096d4aa2e.cookingTimer - 2, 0, arg3_m1afef2a096d4aa2e.cookingTotalTime);
      }

      if (local4_1_m1afef2a096d4aa2e != arg3_m1afef2a096d4aa2e.isLit()) {
         local5_2_m1afef2a096d4aa2e = true;
         arg2_m1afef2a096d4aa2e = arg2_m1afef2a096d4aa2e.setValue(AbstractFurnaceBlock.LIT, arg3_m1afef2a096d4aa2e.isLit());
         arg0_m1afef2a096d4aa2e.setBlock(arg1_m1afef2a096d4aa2e, arg2_m1afef2a096d4aa2e, 3);
      }

      if (local5_2_m1afef2a096d4aa2e) {
         setChanged(arg0_m1afef2a096d4aa2e, arg1_m1afef2a096d4aa2e, arg2_m1afef2a096d4aa2e);
      }
   }

   protected int getBurnDuration(FuelValues arg0_mbcd91b28060fb5d6, ItemStack arg1_mbcd91b28060fb5d6) {
      return arg0_mbcd91b28060fb5d6.burnDuration(arg1_mbcd91b28060fb5d6);
   }

   @Override
   public void setRecipeUsed(@Nullable RecipeHolder<?> arg0_m8bb7bb5e828d154e) {
      if (arg0_m8bb7bb5e828d154e != null) {
         ResourceKey<Recipe<?>> local2_1_m8bb7bb5e828d154e = arg0_m8bb7bb5e828d154e.id();
         this.recipesUsed.addTo(local2_1_m8bb7bb5e828d154e, 1);
      }
   }

   @Override
   protected void setItems(NonNullList<ItemStack> arg0_m5d762b938e6b7528) {
      this.items = arg0_m5d762b938e6b7528;
   }

   @Nullable
   @Override
   public RecipeHolder<?> getRecipeUsed() {
      return null;
   }

   @Override
   public int[] getSlotsForFace(Direction arg0_mb261e1ef5420a286) {
      if (arg0_mb261e1ef5420a286 == Direction.DOWN) {
         return SLOTS_FOR_DOWN;
      } else {
         return arg0_mb261e1ef5420a286 == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
      }
   }

   @Override
   public int getContainerSize() {
      return this.items.size();
   }

   private static boolean canBurn(
      RegistryAccess arg0_mef367bb58de98952,
      @Nullable RecipeHolder<? extends AbstractCookingRecipe> arg1_mef367bb58de98952,
      SingleRecipeInput arg2_mef367bb58de98952,
      NonNullList<ItemStack> arg3_mef367bb58de98952,
      int arg4_mef367bb58de98952
   ) {
      if (!arg3_mef367bb58de98952.get(0).isEmpty() && arg1_mef367bb58de98952 != null) {
         ItemStack local5_1_mef367bb58de98952 = arg1_mef367bb58de98952.value().assemble(arg2_mef367bb58de98952, arg0_mef367bb58de98952);
         if (local5_1_mef367bb58de98952.isEmpty()) {
            return false;
         } else {
            ItemStack local6_3_mef367bb58de98952 = arg3_mef367bb58de98952.get(2);
            if (local6_3_mef367bb58de98952.isEmpty()) {
               return true;
            } else if (!ItemStack.isSameItemSameComponents(local6_3_mef367bb58de98952, local5_1_mef367bb58de98952)) {
               return false;
            } else {
               return local6_3_mef367bb58de98952.getCount() < arg4_mef367bb58de98952
                     && local6_3_mef367bb58de98952.getCount() < local6_3_mef367bb58de98952.getMaxStackSize()
                  ? true
                  : local6_3_mef367bb58de98952.getCount() < local5_1_mef367bb58de98952.getMaxStackSize();
            }
         }
      } else {
         return false;
      }
   }

   public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(ServerLevel arg0_m7debec1400f9e11b, Vec3 arg1_m7debec1400f9e11b) {
      List<RecipeHolder<?>> local3_1_m7debec1400f9e11b = Lists.newArrayList();

      for (Entry<ResourceKey<Recipe<?>>> local5_3_m7debec1400f9e11b : this.recipesUsed.reference2IntEntrySet()) {
         arg0_m7debec1400f9e11b.recipeAccess()
            .byKey(local5_3_m7debec1400f9e11b.getKey())
            .ifPresent(
               arg4_m6b8e91b110eb59c0 -> {
                  local3_1_m7debec1400f9e11b.add((RecipeHolder<?>)arg4_m6b8e91b110eb59c0);
                  createExperience(
                     arg0_m7debec1400f9e11b,
                     arg1_m7debec1400f9e11b,
                     local5_3_m7debec1400f9e11b.getIntValue(),
                     ((AbstractCookingRecipe)arg4_m6b8e91b110eb59c0.value()).experience()
                  );
               }
            );
      }

      return local3_1_m7debec1400f9e11b;
   }

   @Override
   public void awardUsedRecipes(Player arg0_m6c3ade51b530f725, List<ItemStack> arg1_m6c3ade51b530f725) {
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_mf7e9fce2038fcfa5, HolderLookup.Provider arg1_mf7e9fce2038fcfa5) {
      super.loadAdditional(arg0_mf7e9fce2038fcfa5, arg1_mf7e9fce2038fcfa5);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(arg0_mf7e9fce2038fcfa5, this.items, arg1_mf7e9fce2038fcfa5);
      this.cookingTimer = arg0_mf7e9fce2038fcfa5.getShort("cooking_time_spent");
      this.cookingTotalTime = arg0_mf7e9fce2038fcfa5.getShort("cooking_total_time");
      this.litTimeRemaining = arg0_mf7e9fce2038fcfa5.getShort("lit_time_remaining");
      this.litTotalTime = arg0_mf7e9fce2038fcfa5.getShort("lit_total_time");
      CompoundTag local3_1_mf7e9fce2038fcfa5 = arg0_mf7e9fce2038fcfa5.getCompound("RecipesUsed");

      for (String local5_3_mf7e9fce2038fcfa5 : local3_1_mf7e9fce2038fcfa5.getAllKeys()) {
         this.recipesUsed
            .put(
               ResourceKey.create(Registries.RECIPE, ResourceLocation.parse(local5_3_mf7e9fce2038fcfa5)),
               local3_1_mf7e9fce2038fcfa5.getInt(local5_3_mf7e9fce2038fcfa5)
            );
      }
   }

   @Override
   public void fillStackedContents(StackedItemContents arg0_m6ff82dbf73e189c3) {
      for (ItemStack local3_2_m6ff82dbf73e189c3 : this.items) {
         arg0_m6ff82dbf73e189c3.accountStack(local3_2_m6ff82dbf73e189c3);
      }
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   private boolean isLit() {
      return this.litTimeRemaining > 0;
   }

   private static int getTotalCookTime(ServerLevel arg0_md28d7ad5112ad649, AbstractFurnaceBlockEntity arg1_md28d7ad5112ad649) {
      SingleRecipeInput local2_1_md28d7ad5112ad649 = new SingleRecipeInput(arg1_md28d7ad5112ad649.getItem(0));
      return arg1_md28d7ad5112ad649.quickCheck
         .getRecipeFor(local2_1_md28d7ad5112ad649, arg0_md28d7ad5112ad649)
         .map(arg0_m4a9a9b976192def0 -> arg0_m4a9a9b976192def0.value().cookingTime())
         .orElse(200);
   }

   private static void createExperience(
      ServerLevel arg0_m194bb04017a5c6ca, Vec3 arg1_m194bb04017a5c6ca, int arg2_m194bb04017a5c6ca, float arg3_m194bb04017a5c6ca
   ) {
      int local4_1_m194bb04017a5c6ca = Mth.floor(arg2_m194bb04017a5c6ca * arg3_m194bb04017a5c6ca);
      float local5_2_m194bb04017a5c6ca = Mth.frac(arg2_m194bb04017a5c6ca * arg3_m194bb04017a5c6ca);
      if (local5_2_m194bb04017a5c6ca != 0.0F && Math.random() < local5_2_m194bb04017a5c6ca) {
         local4_1_m194bb04017a5c6ca++;
      }

      ExperienceOrb.award(arg0_m194bb04017a5c6ca, arg1_m194bb04017a5c6ca, local4_1_m194bb04017a5c6ca);
   }

   protected AbstractFurnaceBlockEntity(
      BlockEntityType<?> arg0_mc5082409b67a9b22,
      BlockPos arg1_mc5082409b67a9b22,
      BlockState arg2_mc5082409b67a9b22,
      RecipeType<? extends AbstractCookingRecipe> arg3_mc5082409b67a9b22
   ) {
      super(arg0_mc5082409b67a9b22, arg1_mc5082409b67a9b22, arg2_mc5082409b67a9b22);
      this.quickCheck = RecipeManager.createCheck(arg3_mc5082409b67a9b22);
   }

   @Override
   public boolean canTakeItemThroughFace(int arg0_m2452dd84ad352a8e, ItemStack arg1_m2452dd84ad352a8e, Direction arg2_m2452dd84ad352a8e) {
      return arg2_m2452dd84ad352a8e == Direction.DOWN && arg0_m2452dd84ad352a8e == 1
         ? arg1_m2452dd84ad352a8e.is(Items.WATER_BUCKET) || arg1_m2452dd84ad352a8e.is(Items.BUCKET)
         : true;
   }

   @Override
   public boolean canPlaceItem(int arg0_m3eaceeabdebd447a, ItemStack arg1_m3eaceeabdebd447a) {
      if (arg0_m3eaceeabdebd447a == 2) {
         return false;
      }

      if (arg0_m3eaceeabdebd447a != 1) {
         return true;
      }

      ItemStack local3_3_m3eaceeabdebd447a = this.items.get(1);
      return this.level.fuelValues().isFuel(arg1_m3eaceeabdebd447a) || arg1_m3eaceeabdebd447a.is(Items.BUCKET) && !local3_3_m3eaceeabdebd447a.is(Items.BUCKET);
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_mdbe1990fe4a7d731, HolderLookup.Provider arg1_mdbe1990fe4a7d731) {
      super.saveAdditional(arg0_mdbe1990fe4a7d731, arg1_mdbe1990fe4a7d731);
      arg0_mdbe1990fe4a7d731.putShort("cooking_time_spent", (short)this.cookingTimer);
      arg0_mdbe1990fe4a7d731.putShort("cooking_total_time", (short)this.cookingTotalTime);
      arg0_mdbe1990fe4a7d731.putShort("lit_time_remaining", (short)this.litTimeRemaining);
      arg0_mdbe1990fe4a7d731.putShort("lit_total_time", (short)this.litTotalTime);
      ContainerHelper.saveAllItems(arg0_mdbe1990fe4a7d731, this.items, arg1_mdbe1990fe4a7d731);
      CompoundTag local3_1_mdbe1990fe4a7d731 = new CompoundTag();
      this.recipesUsed
         .forEach(
            (arg1_m7134c1ba1d375b4d, arg2_m7134c1ba1d375b4d) -> local3_1_mdbe1990fe4a7d731.putInt(
               arg1_m7134c1ba1d375b4d.location().toString(), arg2_m7134c1ba1d375b4d
            )
         );
      arg0_mdbe1990fe4a7d731.put("RecipesUsed", local3_1_mdbe1990fe4a7d731);
   }

   private static boolean burn(
      RegistryAccess arg0_m6e1e671a50c91508,
      @Nullable RecipeHolder<? extends AbstractCookingRecipe> arg1_m6e1e671a50c91508,
      SingleRecipeInput arg2_m6e1e671a50c91508,
      NonNullList<ItemStack> arg3_m6e1e671a50c91508,
      int arg4_m6e1e671a50c91508
   ) {
      if (arg1_m6e1e671a50c91508 != null
         && canBurn(arg0_m6e1e671a50c91508, arg1_m6e1e671a50c91508, arg2_m6e1e671a50c91508, arg3_m6e1e671a50c91508, arg4_m6e1e671a50c91508)) {
         ItemStack local5_1_m6e1e671a50c91508 = arg3_m6e1e671a50c91508.get(0);
         ItemStack local6_2_m6e1e671a50c91508 = arg1_m6e1e671a50c91508.value().assemble(arg2_m6e1e671a50c91508, arg0_m6e1e671a50c91508);
         ItemStack local7_3_m6e1e671a50c91508 = arg3_m6e1e671a50c91508.get(2);
         if (local7_3_m6e1e671a50c91508.isEmpty()) {
            arg3_m6e1e671a50c91508.set(2, local6_2_m6e1e671a50c91508.copy());
         } else if (ItemStack.isSameItemSameComponents(local7_3_m6e1e671a50c91508, local6_2_m6e1e671a50c91508)) {
            local7_3_m6e1e671a50c91508.grow(1);
         }

         if (local5_1_m6e1e671a50c91508.is(Blocks.WET_SPONGE.asItem())
            && !arg3_m6e1e671a50c91508.get(1).isEmpty()
            && arg3_m6e1e671a50c91508.get(1).is(Items.BUCKET)) {
            arg3_m6e1e671a50c91508.set(1, new ItemStack(Items.WATER_BUCKET));
         }

         local5_1_m6e1e671a50c91508.shrink(1);
         return true;
      } else {
         return false;
      }
   }
}
