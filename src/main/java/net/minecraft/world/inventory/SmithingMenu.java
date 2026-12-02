package net.minecraft.world.inventory;

import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SmithingMenu extends ItemCombinerMenu {
   public static final int TEMPLATE_SLOT = 0;
   public static final int BASE_SLOT = 1;
   public static final int ADDITIONAL_SLOT = 2;
   public static final int RESULT_SLOT = 3;
   public static final int TEMPLATE_SLOT_X_PLACEMENT = 8;
   public static final int BASE_SLOT_X_PLACEMENT = 26;
   public static final int ADDITIONAL_SLOT_X_PLACEMENT = 44;
   private static final int RESULT_SLOT_X_PLACEMENT = 98;
   public static final int SLOT_Y_PLACEMENT = 48;
   private final Level level;
   private final RecipePropertySet baseItemTest;
   private final RecipePropertySet templateItemTest;
   private final RecipePropertySet additionItemTest;
   private final DataSlot hasRecipeError = DataSlot.standalone();

   private SmithingRecipeInput createRecipeInput() {
      return new SmithingRecipeInput(this.inputSlots.getItem(0), this.inputSlots.getItem(1), this.inputSlots.getItem(2));
   }

   private List<ItemStack> getRelevantItems() {
      return List.of(this.inputSlots.getItem(0), this.inputSlots.getItem(1), this.inputSlots.getItem(2));
   }

   public SmithingMenu(int arg0_m0d7f448267bdfeef, Inventory arg1_m0d7f448267bdfeef, ContainerLevelAccess arg2_m0d7f448267bdfeef) {
      this(arg0_m0d7f448267bdfeef, arg1_m0d7f448267bdfeef, arg2_m0d7f448267bdfeef, arg1_m0d7f448267bdfeef.player.level());
   }

   private static ItemCombinerMenuSlotDefinition createInputSlotDefinitions(RecipeAccess arg0_m02ac6eaab26a0508) {
      RecipePropertySet local1_1_m02ac6eaab26a0508 = arg0_m02ac6eaab26a0508.propertySet(RecipePropertySet.SMITHING_BASE);
      RecipePropertySet local2_2_m02ac6eaab26a0508 = arg0_m02ac6eaab26a0508.propertySet(RecipePropertySet.SMITHING_TEMPLATE);
      RecipePropertySet local3_3_m02ac6eaab26a0508 = arg0_m02ac6eaab26a0508.propertySet(RecipePropertySet.SMITHING_ADDITION);
      return ItemCombinerMenuSlotDefinition.create()
         .withSlot(0, 8, 48, local2_2_m02ac6eaab26a0508::test)
         .withSlot(1, 26, 48, local1_1_m02ac6eaab26a0508::test)
         .withSlot(2, 44, 48, local3_3_m02ac6eaab26a0508::test)
         .withResultSlot(3, 98, 48)
         .build();
   }

   @Override
   public void createResult() {
      SmithingRecipeInput local1_1_m515a6ebf72eccca1 = this.createRecipeInput();
      Optional<RecipeHolder<SmithingRecipe>> local2_3_m515a6ebf72eccca1;
      if (this.level instanceof ServerLevel local3_2_m515a6ebf72eccca1) {
         local2_3_m515a6ebf72eccca1 = local3_2_m515a6ebf72eccca1.recipeAccess()
            .getRecipeFor(RecipeType.SMITHING, local1_1_m515a6ebf72eccca1, local3_2_m515a6ebf72eccca1);
      } else {
         local2_3_m515a6ebf72eccca1 = Optional.empty();
      }

      local2_3_m515a6ebf72eccca1.ifPresentOrElse(arg1_m7914bf7a190f6c67 -> {
         ItemStack local3_1_m7914bf7a190f6c67 = arg1_m7914bf7a190f6c67.value().assemble(local1_1_m515a6ebf72eccca1, this.level.registryAccess());
         this.resultSlots.setRecipeUsed((RecipeHolder<?>)arg1_m7914bf7a190f6c67);
         this.resultSlots.setItem(0, local3_1_m7914bf7a190f6c67);
      }, () -> {
         this.resultSlots.setRecipeUsed(null);
         this.resultSlots.setItem(0, ItemStack.EMPTY);
      });
   }

   @Override
   public void slotsChanged(Container arg0_m87526e27673591e9) {
      super.slotsChanged(arg0_m87526e27673591e9);
      if (this.level instanceof ServerLevel) {
         boolean local2_3_m87526e27673591e9 = this.getSlot(0).hasItem()
            && this.getSlot(1).hasItem()
            && this.getSlot(2).hasItem()
            && !this.getSlot(this.getResultSlot()).hasItem();
         this.hasRecipeError.set(local2_3_m87526e27673591e9 ? 1 : 0);
      }
   }

   public SmithingMenu(int arg0_m461ccb1f125c953b, Inventory arg1_m461ccb1f125c953b) {
      this(arg0_m461ccb1f125c953b, arg1_m461ccb1f125c953b, ContainerLevelAccess.NULL);
   }

   private void shrinkStackInSlot(int arg0_mef8d22748927bca6) {
      ItemStack local2_1_mef8d22748927bca6 = this.inputSlots.getItem(arg0_mef8d22748927bca6);
      if (!local2_1_mef8d22748927bca6.isEmpty()) {
         local2_1_mef8d22748927bca6.shrink(1);
         this.inputSlots.setItem(arg0_mef8d22748927bca6, local2_1_mef8d22748927bca6);
      }
   }

   private SmithingMenu(int arg0_m58005a2c40d32078, Inventory arg1_m58005a2c40d32078, ContainerLevelAccess arg2_m58005a2c40d32078, Level arg3_m58005a2c40d32078) {
      super(
         MenuType.SMITHING,
         arg0_m58005a2c40d32078,
         arg1_m58005a2c40d32078,
         arg2_m58005a2c40d32078,
         createInputSlotDefinitions(arg3_m58005a2c40d32078.recipeAccess())
      );
      this.level = arg3_m58005a2c40d32078;
      this.baseItemTest = arg3_m58005a2c40d32078.recipeAccess().propertySet(RecipePropertySet.SMITHING_BASE);
      this.templateItemTest = arg3_m58005a2c40d32078.recipeAccess().propertySet(RecipePropertySet.SMITHING_TEMPLATE);
      this.additionItemTest = arg3_m58005a2c40d32078.recipeAccess().propertySet(RecipePropertySet.SMITHING_ADDITION);
      this.addDataSlot(this.hasRecipeError).set(0);
   }

   @Override
   public boolean canTakeItemForPickAll(ItemStack arg0_m1f7c224a25986d1a, Slot arg1_m1f7c224a25986d1a) {
      return arg1_m1f7c224a25986d1a.container != this.resultSlots && super.canTakeItemForPickAll(arg0_m1f7c224a25986d1a, arg1_m1f7c224a25986d1a);
   }

   @Override
   protected boolean isValidBlock(BlockState arg0_m204b92b76894e3cd) {
      return arg0_m204b92b76894e3cd.is(Blocks.SMITHING_TABLE);
   }

   @Override
   public boolean canMoveIntoInputSlots(ItemStack arg0_m281dfeb627461fc6) {
      if (this.templateItemTest.test(arg0_m281dfeb627461fc6) && !this.getSlot(0).hasItem()) {
         return true;
      } else {
         return this.baseItemTest.test(arg0_m281dfeb627461fc6) && !this.getSlot(1).hasItem()
            ? true
            : this.additionItemTest.test(arg0_m281dfeb627461fc6) && !this.getSlot(2).hasItem();
      }
   }

   @Override
   protected void onTake(Player arg0_me2c5775629b87165, ItemStack arg1_me2c5775629b87165) {
      arg1_me2c5775629b87165.onCraftedBy(arg0_me2c5775629b87165.level(), arg0_me2c5775629b87165, arg1_me2c5775629b87165.getCount());
      this.resultSlots.awardUsedRecipes(arg0_me2c5775629b87165, this.getRelevantItems());
      this.shrinkStackInSlot(0);
      this.shrinkStackInSlot(1);
      this.shrinkStackInSlot(2);
      this.access.execute((arg0_m75e88b290762a200, arg1_m75e88b290762a200) -> arg0_m75e88b290762a200.levelEvent(1044, arg1_m75e88b290762a200, 0));
   }

   public boolean hasRecipeError() {
      return this.hasRecipeError.get() > 0;
   }
}
