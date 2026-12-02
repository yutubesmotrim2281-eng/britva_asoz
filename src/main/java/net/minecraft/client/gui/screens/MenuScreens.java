package net.minecraft.client.gui.screens;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.client.gui.screens.inventory.BlastFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.gui.screens.inventory.CartographyTableScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.DispenserScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.client.gui.screens.inventory.SmokerScreen;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class MenuScreens {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> SCREENS = Maps.newHashMap();

   @Nullable
   private static <T extends AbstractContainerMenu> MenuScreens.ScreenConstructor<T, ?> getConstructor(MenuType<T> arg0_md2450958271b4209) {
      return (MenuScreens.ScreenConstructor<T, ?>)SCREENS.get(arg0_md2450958271b4209);
   }

   public static <T extends AbstractContainerMenu> void create(
      MenuType<T> arg0_m137400873e7a95f3, Minecraft arg1_m137400873e7a95f3, int arg2_m137400873e7a95f3, Component arg3_m137400873e7a95f3
   ) {
      MenuScreens.ScreenConstructor<T, ?> local4_1_m137400873e7a95f3 = getConstructor(arg0_m137400873e7a95f3);
      if (local4_1_m137400873e7a95f3 == null) {
         LOGGER.warn("Failed to create screen for menu type: {}", BuiltInRegistries.MENU.getKey(arg0_m137400873e7a95f3));
      } else {
         local4_1_m137400873e7a95f3.fromPacket(arg3_m137400873e7a95f3, arg0_m137400873e7a95f3, arg1_m137400873e7a95f3, arg2_m137400873e7a95f3);
      }
   }

   private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(
      MenuType<? extends M> arg0_m76a9b4634903c901, MenuScreens.ScreenConstructor<M, U> arg1_m76a9b4634903c901
   ) {
      MenuScreens.ScreenConstructor<?, ?> local2_1_m76a9b4634903c901 = SCREENS.put(arg0_m76a9b4634903c901, arg1_m76a9b4634903c901);
      if (local2_1_m76a9b4634903c901 != null) {
         throw new IllegalStateException("Duplicate registration for " + BuiltInRegistries.MENU.getKey(arg0_m76a9b4634903c901));
      }
   }

   static {
      register(MenuType.GENERIC_9x1, ContainerScreen::new);
      register(MenuType.GENERIC_9x2, ContainerScreen::new);
      register(MenuType.GENERIC_9x3, ContainerScreen::new);
      register(MenuType.GENERIC_9x4, ContainerScreen::new);
      register(MenuType.GENERIC_9x5, ContainerScreen::new);
      register(MenuType.GENERIC_9x6, ContainerScreen::new);
      register(MenuType.GENERIC_3x3, DispenserScreen::new);
      register(MenuType.CRAFTER_3x3, CrafterScreen::new);
      register(MenuType.ANVIL, AnvilScreen::new);
      register(MenuType.BEACON, BeaconScreen::new);
      register(MenuType.BLAST_FURNACE, BlastFurnaceScreen::new);
      register(MenuType.BREWING_STAND, BrewingStandScreen::new);
      register(MenuType.CRAFTING, CraftingScreen::new);
      register(MenuType.ENCHANTMENT, EnchantmentScreen::new);
      register(MenuType.FURNACE, FurnaceScreen::new);
      register(MenuType.GRINDSTONE, GrindstoneScreen::new);
      register(MenuType.HOPPER, HopperScreen::new);
      register(MenuType.LECTERN, LecternScreen::new);
      register(MenuType.LOOM, LoomScreen::new);
      register(MenuType.MERCHANT, MerchantScreen::new);
      register(MenuType.SHULKER_BOX, ShulkerBoxScreen::new);
      register(MenuType.SMITHING, SmithingScreen::new);
      register(MenuType.SMOKER, SmokerScreen::new);
      register(MenuType.CARTOGRAPHY_TABLE, CartographyTableScreen::new);
      register(MenuType.STONECUTTER, StonecutterScreen::new);
   }

   public static boolean selfTest() {
      boolean local0_0_m97f5f86b9249b9bf = false;

      for (MenuType<?> local2_2_m97f5f86b9249b9bf : BuiltInRegistries.MENU) {
         if (!SCREENS.containsKey(local2_2_m97f5f86b9249b9bf)) {
            LOGGER.debug("Menu {} has no matching screen", BuiltInRegistries.MENU.getKey(local2_2_m97f5f86b9249b9bf));
            local0_0_m97f5f86b9249b9bf = true;
         }
      }

      return local0_0_m97f5f86b9249b9bf;
   }

   @OnlyIn(Dist.CLIENT)
   interface ScreenConstructor<T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> {
      U create(T var1, Inventory var2, Component var3);

      default void fromPacket(
         Component arg0_mb7d534a93f2acb44, MenuType<T> arg1_mb7d534a93f2acb44, Minecraft arg2_mb7d534a93f2acb44, int arg3_mb7d534a93f2acb44
      ) {
         U local5_1_mb7d534a93f2acb44 = this.create(
            arg1_mb7d534a93f2acb44.create(arg3_mb7d534a93f2acb44, arg2_mb7d534a93f2acb44.player.getInventory()),
            arg2_mb7d534a93f2acb44.player.getInventory(),
            arg0_mb7d534a93f2acb44
         );
         arg2_mb7d534a93f2acb44.player.containerMenu = local5_1_mb7d534a93f2acb44.getMenu();
         arg2_mb7d534a93f2acb44.setScreen(local5_1_mb7d534a93f2acb44);
      }
   }
}
