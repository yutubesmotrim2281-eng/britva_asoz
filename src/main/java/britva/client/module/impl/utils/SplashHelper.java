package britva.client.module.impl.utils;

import britva.client.BritvaClient;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.MotionEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.KeybindSetting;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
import org.lwjgl.glfw.GLFW;
import sg.RadialSelectionWheel;
import sg.ItemStackInspector;

public class SplashHelper extends Module {
   public static SplashHelper INSTANCE;
   private final KeybindSetting assassinKeybind;
   private final KeybindSetting wrathKeybind;
   private final KeybindSetting paladinKeybind;
   private final KeybindSetting sleepKeybind;
   private final KeybindSetting holyWaterKeybind;
   private final KeybindSetting radiationKeybind;
   private final KeybindSetting popperKeybind;
   private final SplashHelper.Bind[] itemBinds;
   private static final int ж6 = 0;
   private static final int жг = 1;
   private static final int жл = 2;
   private static final int жХ = 3;
   private static final int жЦ = 4;
   private static final int жъ = 5;
   private static final int жя = 6;
   private int stage;
   private int itemContainerSlot;
   private int bundleItemIndex;
   private SplashHelper.Kind activeKind;
   private int waitTicks;
   private boolean busy;
   private final Random random;
   private static final String MODULE_NAME = "SplashHelper";
   private static final String ASSASSIN_LABEL = "Ассасин";
   private static final String WRATH_LABEL = "Гнев";
   private static final String PALADIN_LABEL = "Паладин";
   private static final String SLEEP_LABEL = "Снотворное";
   private static final String HOLY_WATER_LABEL = "Святая вода";
   private static final String RADIATION_LABEL = "Радиация";
   private static final String POPPER_LABEL = "Хлопушка";
   private static final String BUKKIT_VALUES_KEY = "PublicBukkitValues";
   private static final String FT_ITEM_ID_KEY = "minecraft:ftid";
   private static final String DONATION_ITEM_ID_KEY = "minecraft:don-item";
   private static final String BEGIN_EMPTY_SLOT_MESSAGE = "Освободите хотя бы 1 слот в инвентаре";
   private static final double MIN_STAGE_WAIT_TICKS = 0.1;
   private static final String CARRIED_EMPTY_SLOT_MESSAGE = "Освободите хотя бы 1 слот в инвентаре";

   private void beginPotionUse(SplashHelper.Bind bind) {
      SplashHelper.Found found = this.findPotion(bind.kind);
      if (found == null) {
         this.resetPotionUse();
      } else if (found.index() >= 0 && this.findEmptyInventorySlot(this.getFoundStack(found)) == -1) {
         ClientChat.send(BEGIN_EMPTY_SLOT_MESSAGE);
         this.resetPotionUse();
      } else {
         this.activeKind = bind.kind;
         this.itemContainerSlot = found.slot();
         this.bundleItemIndex = found.index();
         this.busy = true;
         this.waitTicks = 0;
         this.stage = 1;
      }
   }

   private static List<MobEffectInstance> effectsForKind(SplashHelper.Kind kind) {
      return switch (kind) {
         case ASSASSIN -> List.of(
            new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 3),
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 6000, 2),
            new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 0),
            new MobEffectInstance(MobEffects.HARM, 1, 1)
         );
         case WRATH -> List.of(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 4), new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 3));
         case PALADIN -> List.of(
            new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 12000, 0),
            new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 12000, 0),
            new MobEffectInstance(MobEffects.HEALTH_BOOST, 1200, 2),
            new MobEffectInstance(MobEffects.INVISIBILITY, 18000, 0)
         );
         case SLEEP -> List.of(
            new MobEffectInstance(MobEffects.WEAKNESS, 1800, 1),
            new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 200, 1),
            new MobEffectInstance(MobEffects.WITHER, 1800, 2),
            new MobEffectInstance(MobEffects.BLINDNESS, 200, 0)
         );
         case HOLY -> List.of(
            new MobEffectInstance(MobEffects.REGENERATION, 900, 1),
            new MobEffectInstance(MobEffects.INVISIBILITY, 12000, 1),
            new MobEffectInstance(MobEffects.HEAL, 1, 1)
         );
         case RADIATION -> List.of(
            new MobEffectInstance(MobEffects.POISON, 1200, 1),
            new MobEffectInstance(MobEffects.WITHER, 1200, 1),
            new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1800, 2),
            new MobEffectInstance(MobEffects.HUNGER, 1200, 4),
            new MobEffectInstance(MobEffects.GLOWING, 2400, 0)
         );
         case POPPER -> List.of(
            new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 9),
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 4),
            new MobEffectInstance(MobEffects.BLINDNESS, 100, 9),
            new MobEffectInstance(MobEffects.GLOWING, 3600, 0)
         );
      };
   }

   public static boolean isKeybindDown(KeybindSetting keybind) {
      int key = keybind.getKey();
      long windowHandle = Minecraft.getInstance().getWindow().getWindow();
      if (BritvaClient.isTextInputActive()) {
         return false;
      }

      if (key >= 0) {
         return InputConstants.isKeyDown(windowHandle, key);
      }

      return switch (key) {
         case -100 -> GLFW.glfwGetMouseButton(windowHandle, 0) == 1;
         case -99 -> GLFW.glfwGetMouseButton(windowHandle, 1) == 1;
         case -98 -> GLFW.glfwGetMouseButton(windowHandle, 2) == 1;
         case -97 -> GLFW.glfwGetMouseButton(windowHandle, 3) == 1;
         case -96 -> GLFW.glfwGetMouseButton(windowHandle, 4) == 1;
         case -95 -> GLFW.glfwGetMouseButton(windowHandle, 5) == 1;
         case -94 -> GLFW.glfwGetMouseButton(windowHandle, 6) == 1;
         case -93 -> GLFW.glfwGetMouseButton(windowHandle, 7) == 1;
         default -> false;
      };
   }

   private List<SplashHelper.Bind> findBindsForKey(int key) {
      List<SplashHelper.Bind> matchingBinds = new ArrayList<>();

      for (SplashHelper.Bind bind : this.itemBinds) {
         if (bind.keybind.isBound() && bind.keybind.getKey() == key) {
            matchingBinds.add(bind);
         }
      }

      return matchingBinds;
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      this.resetPotionUse();

      for (SplashHelper.Bind bind : this.itemBinds) {
         bind.wasDown = false;
      }
   }

   public static boolean matchesPotionKind(ItemStack stack, SplashHelper.Kind kind) {
      if (stack != null && !stack.isEmpty() && stack.is(Items.SPLASH_POTION)) {
         String customPotionId = readCustomPotionId(stack);
         if (customPotionId != null && kind.customPotionId != null) {
            return customPotionId.equals(kind.customPotionId);
         } else {
            return customPotionId != null && isKnownPotionId(customPotionId) ? false : matchesPotionEffects(stack, kind);
         }
      } else {
         return false;
      }
   }

   private void swapWithSelectedHotbar(int slot) {
      mc.gameMode
         .handleInventoryMouseClick(mc.player.containerMenu.containerId, slot, mc.player.getInventory().selected, ClickType.SWAP, mc.player);
   }

   private void pickupSlot(int slot, int button) {
      mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, slot, button, ClickType.PICKUP, mc.player);
   }

   private void sendRandomPickupAllPacket() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      ItemStack randomStack = BuiltInRegistries.ITEM.byId(this.random.nextInt(100)).getDefaultInstance();
      this.sendPacket(
         new ServerboundContainerClickPacket(
            menu.containerId,
            menu.getStateId(),
            0,
            0,
            ClickType.PICKUP_ALL,
            randomStack,
            Int2ObjectMaps.singleton(0, randomStack)
         )
      );
   }

   private void useMainHand() {
      mc.gameMode
         .startPrediction(
            mc.level,
            sequence -> new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, sequence, mc.player.getYRot(), mc.player.getXRot())
         );
      mc.player.swing(InteractionHand.MAIN_HAND);
   }

   private int findEmptyInventorySlot(ItemStack carriedStack) {
      AbstractContainerMenu menu = mc.player.containerMenu;

      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         Slot slot = menu.slots.get(slotIndex);
         if (slot.container == mc.player.getInventory()
            && slot.getItem().isEmpty()
            && slot.mayPlace(carriedStack)) {
            return slotIndex;
         }
      }

      return -1;
   }

   public SplashHelper() {
      super(MODULE_NAME, Category.Utils, -1, "");
      this.assassinKeybind = new KeybindSetting(ASSASSIN_LABEL, "", -1);
      this.wrathKeybind = new KeybindSetting(WRATH_LABEL, "", -1);
      this.paladinKeybind = new KeybindSetting(PALADIN_LABEL, "", -1);
      this.sleepKeybind = new KeybindSetting(SLEEP_LABEL, "", -1);
      this.holyWaterKeybind = new KeybindSetting(HOLY_WATER_LABEL, "", -1);
      this.radiationKeybind = new KeybindSetting(RADIATION_LABEL, "", -1);
      this.popperKeybind = new KeybindSetting(POPPER_LABEL, "", -1);
      this.itemBinds = new SplashHelper.Bind[]{
         new SplashHelper.Bind(this.assassinKeybind, SplashHelper.Kind.ASSASSIN),
         new SplashHelper.Bind(this.wrathKeybind, SplashHelper.Kind.WRATH),
         new SplashHelper.Bind(this.paladinKeybind, SplashHelper.Kind.PALADIN),
         new SplashHelper.Bind(this.sleepKeybind, SplashHelper.Kind.SLEEP),
         new SplashHelper.Bind(this.holyWaterKeybind, SplashHelper.Kind.HOLY),
         new SplashHelper.Bind(this.radiationKeybind, SplashHelper.Kind.RADIATION),
         new SplashHelper.Bind(this.popperKeybind, SplashHelper.Kind.POPPER)
      };
      this.stage = 0;
      this.itemContainerSlot = -1;
      this.bundleItemIndex = -1;
      this.waitTicks = 0;
      this.busy = false;
      this.random = new Random();

      for (SplashHelper.Bind bind : this.itemBinds) {
         bind.keybind.setIcon(createPotionIcon(bind.kind));
      }

      this.addSettings(this.assassinKeybind, this.wrathKeybind, this.paladinKeybind, this.sleepKeybind, this.holyWaterKeybind, this.radiationKeybind, this.popperKeybind);
      INSTANCE = this;
   }

   private void advancePotionUse() {
      if (mc.level != null && mc.player != null) {
         switch (this.stage) {
            case 1:
               if (this.waitTicks++ < MIN_STAGE_WAIT_TICKS) {
                  return;
               }

               this.stage = this.bundleItemIndex >= 0 ? 2 : 5;
               break;
            case 2:
               this.selectBundleItem(this.itemContainerSlot, this.bundleItemIndex);
               this.stage = 3;
               break;
            case 3:
               this.pickupSlot(this.itemContainerSlot, 1);
               this.stage = 4;
               break;
            case 4:
               ItemStack carriedStack = mc.player.containerMenu.getCarried();
               if (!matchesPotionKind(carriedStack, this.activeKind)) {
                  if (!carriedStack.isEmpty()) {
                     this.pickupSlot(this.itemContainerSlot, 0);
                  }

                  this.resetPotionUse();
                  return;
               }

               int emptySlot = this.findEmptyInventorySlot(carriedStack);
               if (emptySlot == -1) {
                  this.pickupSlot(this.itemContainerSlot, 0);
                  ClientChat.send(CARRIED_EMPTY_SLOT_MESSAGE);
                  this.resetPotionUse();
                  return;
               }

               this.pickupSlot(emptySlot, 0);
               this.itemContainerSlot = emptySlot;
               this.bundleItemIndex = -1;
               this.stage = 5;
               break;
            case 5:
               this.swapWithSelectedHotbar(this.itemContainerSlot);
               this.useMainHand();
               this.stage = 6;
               break;
            case 6:
               this.swapWithSelectedHotbar(this.itemContainerSlot);
               this.sendRandomPickupAllPacket();
               this.resetPotionUse();
         }
      } else {
         this.resetPotionUse();
      }
   }

   private static boolean isKnownPotionId(String customPotionId) {
      for (SplashHelper.Kind kind : SplashHelper.Kind.values()) {
         if (customPotionId.equals(kind.customPotionId)) {
            return true;
         }
      }

      return false;
   }

   private void sendPacket(Packet<?> packet) {
      if (mc.player != null && mc.player.connection != null) {
         mc.player.connection.send(packet);
      }
   }

   private ItemStack getFoundStack(SplashHelper.Found found) {
      ItemStack containerStack = mc.player.containerMenu.slots.get(found.slot()).getItem();
      if (found.index() < 0) {
         return containerStack;
      }

      BundleContents bundleContents = containerStack.get(DataComponents.BUNDLE_CONTENTS);
      return bundleContents != null && found.index() < bundleContents.size()
         ? bundleContents.getItemUnsafe(found.index())
         : ItemStack.EMPTY;
   }

   private List<SplashHelper.Bind> filterAvailableBinds(List<SplashHelper.Bind> binds) {
      List<SplashHelper.Bind> availableBinds = new ArrayList<>();

      for (SplashHelper.Bind bind : binds) {
         SplashHelper.Found found = this.findPotion(bind.kind);
         if (found != null) {
            this.refreshBindIcon(bind, found);
            availableBinds.add(bind);
         }
      }

      return availableBinds;
   }

   private void selectBundleItem(int containerSlot, int bundleItemIndex) {
      ItemStack bundleStack = mc.player.containerMenu.slots.get(containerSlot).getItem();
      BundleItem.toggleSelectedItem(bundleStack, -1);
      this.sendPacket(new ServerboundSelectBundleItemPacket(containerSlot, -1));
      BundleItem.toggleSelectedItem(bundleStack, bundleItemIndex);
      this.sendPacket(new ServerboundSelectBundleItemPacket(containerSlot, bundleItemIndex));
   }

   private void refreshBindIcon(SplashHelper.Bind bind, SplashHelper.Found found) {
      ItemStack stack = this.getFoundStack(found);
      if (!stack.isEmpty()) {
         bind.keybind.setIcon(stack.copy());
      }
   }

   private SplashHelper.Found findPotion(SplashHelper.Kind kind) {
      AbstractContainerMenu menu = mc.player.containerMenu;

      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         if (matchesPotionKind(menu.slots.get(slotIndex).getItem(), kind)) {
            return new SplashHelper.Found(slotIndex, -1);
         }
      }

      for (int slotIndex = 0; slotIndex < menu.slots.size(); slotIndex++) {
         ItemStack containerStack = menu.slots.get(slotIndex).getItem();
         if (containerStack.getItem() instanceof BundleItem) {
            BundleContents bundleContents = containerStack.get(DataComponents.BUNDLE_CONTENTS);
            if (bundleContents != null && !bundleContents.isEmpty()) {
               for (int bundleIndex = 0; bundleIndex < bundleContents.size(); bundleIndex++) {
                  if (matchesPotionKind(bundleContents.getItemUnsafe(bundleIndex), kind)) {
                     return new SplashHelper.Found(slotIndex, bundleIndex);
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean matchesPotionEffects(ItemStack stack, SplashHelper.Kind kind) {
      PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
      if (potionContents == null) {
         return false;
      }

      boolean hasStrengthAmplifier3 = false;
      boolean hasSpeedAmplifier2 = false;
      boolean hasHaste = false;
      boolean hasHarmAmplifier1 = false;
      boolean hasStrengthAmplifierAtLeast4 = false;
      boolean hasSlownessAmplifierAtLeast3 = false;
      boolean hasResistance = false;
      boolean hasFireResistance = false;
      boolean hasHealthBoostAmplifierAtLeast2 = false;
      boolean hasInvisibility = false;
      boolean hasWeaknessAmplifierAtLeast1 = false;
      boolean hasMiningFatigueAmplifierAtLeast1 = false;
      boolean hasWitherAmplifierAtLeast2 = false;
      boolean hasBlindness = false;
      boolean hasRegenerationAmplifierAtLeast1 = false;
      boolean hasInvisibilityAmplifierAtLeast1 = false;
      boolean hasHealAmplifierAtLeast1 = false;
      boolean hasPoisonAmplifierAtLeast1 = false;
      boolean hasWitherAmplifierAtLeast1 = false;
      boolean hasSlownessAmplifierAtLeast2 = false;
      boolean hasHungerAmplifierAtLeast4 = false;
      boolean hasGlowing = false;
      boolean hasSlownessAmplifierAtLeast9 = false;
      boolean hasSpeedAmplifierAtLeast4 = false;
      boolean hasBlindnessAmplifierAtLeast9 = false;

      for (MobEffectInstance effectInstance : potionContents.customEffects()) {
         MobEffect effect = effectInstance.getEffect().value();
         int amplifier = effectInstance.getAmplifier();
         if (effect == MobEffects.DAMAGE_BOOST.value() && amplifier == 3) {
            hasStrengthAmplifier3 = true;
         }

         if (effect == MobEffects.MOVEMENT_SPEED.value() && amplifier == 2) {
            hasSpeedAmplifier2 = true;
         }

         if (effect == MobEffects.DIG_SPEED.value()) {
            hasHaste = true;
         }

         if (effect == MobEffects.HARM.value() && amplifier == 1) {
            hasHarmAmplifier1 = true;
         }

         if (effect == MobEffects.DAMAGE_BOOST.value() && amplifier >= 4) {
            hasStrengthAmplifierAtLeast4 = true;
         }

         if (effect == MobEffects.MOVEMENT_SLOWDOWN.value() && amplifier >= 3) {
            hasSlownessAmplifierAtLeast3 = true;
         }

         if (effect == MobEffects.DAMAGE_RESISTANCE.value()) {
            hasResistance = true;
         }

         if (effect == MobEffects.FIRE_RESISTANCE.value()) {
            hasFireResistance = true;
         }

         if (effect == MobEffects.HEALTH_BOOST.value() && amplifier >= 2) {
            hasHealthBoostAmplifierAtLeast2 = true;
         }

         if (effect == MobEffects.INVISIBILITY.value()) {
            hasInvisibility = true;
         }

         if (effect == MobEffects.WEAKNESS.value() && amplifier >= 1) {
            hasWeaknessAmplifierAtLeast1 = true;
         }

         if (effect == MobEffects.DIG_SLOWDOWN.value() && amplifier >= 1) {
            hasMiningFatigueAmplifierAtLeast1 = true;
         }

         if (effect == MobEffects.WITHER.value() && amplifier >= 2) {
            hasWitherAmplifierAtLeast2 = true;
         }

         if (effect == MobEffects.BLINDNESS.value()) {
            hasBlindness = true;
         }

         if (effect == MobEffects.REGENERATION.value() && amplifier >= 1) {
            hasRegenerationAmplifierAtLeast1 = true;
         }

         if (effect == MobEffects.INVISIBILITY.value() && amplifier >= 1) {
            hasInvisibilityAmplifierAtLeast1 = true;
         }

         if (effect == MobEffects.HEAL.value() && amplifier >= 1) {
            hasHealAmplifierAtLeast1 = true;
         }

         if (effect == MobEffects.POISON.value() && amplifier >= 1) {
            hasPoisonAmplifierAtLeast1 = true;
         }

         if (effect == MobEffects.WITHER.value() && amplifier >= 1) {
            hasWitherAmplifierAtLeast1 = true;
         }

         if (effect == MobEffects.MOVEMENT_SLOWDOWN.value() && amplifier >= 2) {
            hasSlownessAmplifierAtLeast2 = true;
         }

         if (effect == MobEffects.HUNGER.value() && amplifier >= 4) {
            hasHungerAmplifierAtLeast4 = true;
         }

         if (effect == MobEffects.GLOWING.value()) {
            hasGlowing = true;
         }

         if (effect == MobEffects.MOVEMENT_SLOWDOWN.value() && amplifier >= 9) {
            hasSlownessAmplifierAtLeast9 = true;
         }

         if (effect == MobEffects.MOVEMENT_SPEED.value() && amplifier >= 4) {
            hasSpeedAmplifierAtLeast4 = true;
         }

         if (effect == MobEffects.BLINDNESS.value() && amplifier >= 9) {
            hasBlindnessAmplifierAtLeast9 = true;
         }
      }
      return switch (kind) {
         case ASSASSIN -> hasStrengthAmplifier3 && hasSpeedAmplifier2 && hasHaste && hasHarmAmplifier1;
         case WRATH -> hasStrengthAmplifierAtLeast4 && hasSlownessAmplifierAtLeast3;
         case PALADIN -> hasResistance && hasFireResistance && hasHealthBoostAmplifierAtLeast2 && hasInvisibility;
         case SLEEP -> hasWeaknessAmplifierAtLeast1 && hasMiningFatigueAmplifierAtLeast1 && hasWitherAmplifierAtLeast2 && hasBlindness;
         case HOLY -> hasRegenerationAmplifierAtLeast1 && hasInvisibilityAmplifierAtLeast1 && hasHealAmplifierAtLeast1;
         case RADIATION -> hasPoisonAmplifierAtLeast1
            && hasWitherAmplifierAtLeast1
            && hasSlownessAmplifierAtLeast2
            && hasHungerAmplifierAtLeast4
            && hasGlowing;
         case POPPER -> hasSlownessAmplifierAtLeast9 && hasSpeedAmplifierAtLeast4 && hasBlindnessAmplifierAtLeast9 && hasGlowing;
      };
   }

   public boolean isBusy() {
      return this.busy;
   }

   private static String readCustomPotionId(ItemStack stack) {
      CompoundTag tag = sg.ItemStackInspector.customData(stack);
      if (tag == null) {
         return null;
      }

      CompoundTag bukkitValues = tag.getCompound(BUKKIT_VALUES_KEY);
      String customPotionId = bukkitValues.getString(FT_ITEM_ID_KEY);
      if (customPotionId.isEmpty()) {
         customPotionId = bukkitValues.getString(DONATION_ITEM_ID_KEY);
      }

      return customPotionId.isEmpty() ? null : customPotionId;
   }

   private void resetPotionUse() {
      this.stage = 0;
      this.itemContainerSlot = -1;
      this.bundleItemIndex = -1;
      this.activeKind = null;
      this.waitTicks = 0;
      this.busy = false;
   }

   private void openSelectionWheel(int key, List<SplashHelper.Bind> binds) {
      List<sg.RadialSelectionWheel.Entry> entries = new ArrayList<>();

      for (SplashHelper.Bind bind : binds) {
         entries.add(new sg.RadialSelectionWheel.Entry(bind.keybind.getIcon(), bind.keybind.getName()));
      }

      sg.RadialSelectionWheel.getInstance().open(key, entries, selectedIndex -> {
         if (this.stage == 0 && selectedIndex >= 0 && selectedIndex < binds.size()) {
            this.beginPotionUse(binds.get(selectedIndex));
         }
      });
   }

   private static ItemStack createPotionIcon(SplashHelper.Kind kind) {
      ItemStack iconStack = new ItemStack(Items.SPLASH_POTION);
      iconStack.set(
         DataComponents.POTION_CONTENTS,
         new PotionContents(Optional.empty(), Optional.ofNullable(kind.color), effectsForKind(kind), Optional.empty())
      );
      return iconStack;
   }

   @Subscribe
   public void onMotion(MotionEvent event) {
      if (mc.player != null) {
         if (!sg.RadialSelectionWheel.getInstance().isOpen()) {
            if (mc.screen != null) {
               if (this.stage != 0 && this.stage != 4 && this.stage != 6) {
                  this.resetPotionUse();
               }
            } else if (this.stage != 0) {
               this.advancePotionUse();
            } else {
               for (SplashHelper.Bind bind : this.itemBinds) {
                  boolean keyDown = bind.keybind.isBound()
                     && bind.keybind.getKey() != 0
                     && isKeybindDown(bind.keybind);
                  if (keyDown && !bind.wasDown) {
                     List<SplashHelper.Bind> matchingBinds = this.findBindsForKey(bind.keybind.getKey());
                     List<SplashHelper.Bind> availableBinds = this.filterAvailableBinds(matchingBinds);
                     if (availableBinds.size() >= 2) {
                        this.openSelectionWheel(bind.keybind.getKey(), availableBinds);
                     } else if (availableBinds.size() == 1) {
                        this.beginPotionUse(availableBinds.get(0));
                     }

                     for (SplashHelper.Bind matchingBind : matchingBinds) {
                        matchingBind.wasDown = true;
                     }

                     return;
                  }

                  bind.wasDown = keyDown;
               }
            }
         }
      }
   }

   private static class Bind {
      final KeybindSetting keybind;
      final SplashHelper.Kind kind;
      boolean wasDown = false;

      Bind(KeybindSetting keybind, SplashHelper.Kind kind) {
         this.keybind = keybind;
         this.kind = kind;
      }
   }

   private record Found(int slot, int index) {
   }

   public enum Kind {
      ASSASSIN("Ассасин", "potion-assassin", 3355443),
      WRATH("Гнев", "potion-rage", 10040115),
      PALADIN("Паладин", "potion-paladin", 65535),
      SLEEP("Снотворное", "potion-drowsiness", 255),
      HOLY("Святая вода", "potion-holy-water", 16777215),
      RADIATION("Радиация", "potion-radiation", 3329330),
      POPPER("Хлопушка", "potion-popper", 16738740);

      private final String displayName;
      private final String customPotionId;
      private final Integer color;

      Kind(String displayName, String customPotionId, Integer color) {
         this.displayName = displayName;
         this.customPotionId = customPotionId;
         this.color = color;
      }

      public String getDisplayName() {
         return this.displayName;
      }
   }
}
