package net.minecraft.world.inventory;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.inventory.FurnaceMenu;

public class MenuType<T extends AbstractContainerMenu> implements FeatureElement {
   public static final MenuType<ChestMenu> GENERIC_9x1 = register("generic_9x1", ChestMenu::oneRow);
   public static final MenuType<ChestMenu> GENERIC_9x2 = register("generic_9x2", ChestMenu::twoRows);
   public static final MenuType<ChestMenu> GENERIC_9x3 = register("generic_9x3", ChestMenu::threeRows);
   public static final MenuType<ChestMenu> GENERIC_9x4 = register("generic_9x4", ChestMenu::fourRows);
   public static final MenuType<ChestMenu> GENERIC_9x5 = register("generic_9x5", ChestMenu::fiveRows);
   public static final MenuType<ChestMenu> GENERIC_9x6 = register("generic_9x6", ChestMenu::sixRows);
   public static final MenuType<DispenserMenu> GENERIC_3x3 = register("generic_3x3", DispenserMenu::new);
   public static final MenuType<CrafterMenu> CRAFTER_3x3 = register("crafter_3x3", CrafterMenu::new);
   public static final MenuType<AnvilMenu> ANVIL = register("anvil", AnvilMenu::new);
   public static final MenuType<BeaconMenu> BEACON = register("beacon", BeaconMenu::new);
   public static final MenuType<net.minecraft.world.inventory.BlastFurnaceMenu> BLAST_FURNACE = register("blast_furnace", net.minecraft.world.inventory.BlastFurnaceMenu::new);
   public static final MenuType<BrewingStandMenu> BREWING_STAND = register("brewing_stand", BrewingStandMenu::new);
   public static final MenuType<CraftingMenu> CRAFTING = register("crafting", CraftingMenu::new);
   public static final MenuType<EnchantmentMenu> ENCHANTMENT = register("enchantment", EnchantmentMenu::new);
   public static final MenuType<net.minecraft.world.inventory.FurnaceMenu> FURNACE = register("furnace", net.minecraft.world.inventory.FurnaceMenu::new);
   public static final MenuType<GrindstoneMenu> GRINDSTONE = register("grindstone", GrindstoneMenu::new);
   public static final MenuType<HopperMenu> HOPPER = register("hopper", HopperMenu::new);
   public static final MenuType<LecternMenu> LECTERN = register(
      "lectern", (arg0_mb17278b0e606bf81, arg1_mb17278b0e606bf81) -> new LecternMenu(arg0_mb17278b0e606bf81)
   );
   public static final MenuType<LoomMenu> LOOM = register("loom", LoomMenu::new);
   public static final MenuType<MerchantMenu> MERCHANT = register("merchant", MerchantMenu::new);
   public static final MenuType<ShulkerBoxMenu> SHULKER_BOX = register("shulker_box", ShulkerBoxMenu::new);
   public static final MenuType<SmithingMenu> SMITHING = register("smithing", SmithingMenu::new);
   public static final MenuType<net.minecraft.world.inventory.SmokerMenu> SMOKER = register("smoker", net.minecraft.world.inventory.SmokerMenu::new);
   public static final MenuType<CartographyTableMenu> CARTOGRAPHY_TABLE = register("cartography_table", CartographyTableMenu::new);
   public static final MenuType<StonecutterMenu> STONECUTTER = register("stonecutter", StonecutterMenu::new);
   private final FeatureFlagSet requiredFeatures;
   private final MenuType.MenuSupplier<T> constructor;

   @Override
   public FeatureFlagSet requiredFeatures() {
      return this.requiredFeatures;
   }

   public T create(int arg0_me2b0460ac582f22f, Inventory arg1_me2b0460ac582f22f) {
      return this.constructor.create(arg0_me2b0460ac582f22f, arg1_me2b0460ac582f22f);
   }

   private MenuType(MenuType.MenuSupplier<T> arg0_m50eb005ca20dbaf6, FeatureFlagSet arg1_m50eb005ca20dbaf6) {
      this.constructor = arg0_m50eb005ca20dbaf6;
      this.requiredFeatures = arg1_m50eb005ca20dbaf6;
   }

   private static <T extends AbstractContainerMenu> MenuType<T> register(
      String arg0_mc5491e2ada6495c2, MenuType.MenuSupplier<T> arg1_mc5491e2ada6495c2, FeatureFlag... arg2_mc5491e2ada6495c2
   ) {
      return Registry.register(
         BuiltInRegistries.MENU, arg0_mc5491e2ada6495c2, new MenuType<>(arg1_mc5491e2ada6495c2, FeatureFlags.REGISTRY.subset(arg2_mc5491e2ada6495c2))
      );
   }

   private static <T extends AbstractContainerMenu> MenuType<T> register(String arg0_mf0a8aae2a6db0a97, MenuType.MenuSupplier<T> arg1_mf0a8aae2a6db0a97) {
      return Registry.register(BuiltInRegistries.MENU, arg0_mf0a8aae2a6db0a97, new MenuType<>(arg1_mf0a8aae2a6db0a97, FeatureFlags.VANILLA_SET));
   }

   interface MenuSupplier<T extends AbstractContainerMenu> {
      T create(int var1, Inventory var2);
   }
}
