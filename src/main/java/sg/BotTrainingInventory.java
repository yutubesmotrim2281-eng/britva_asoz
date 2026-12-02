package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class BotTrainingInventory {
   private static final double doubleValue = 12.0;
   private static final int intValue2 = 20;
   private static final int intValue4 = 3600;
   private static final int intValue7 = 2;
   private ItemStack[] originalInventory;
   private int originalSelectedSlot;
   private final List<sg.BotTrainingInventory.Worn> equipmentModifiers = new ArrayList<>();
   private int useCooldownTicks;
   private int consumeTicks;
   private Item consumedItem;
   private Vec3 pearlPosition;
   private Vec3 pearlVelocity;
   private ThrownEnderpearl visualPearl;
   private Vec3 predictedPearlLanding;
   private int predictedPearlTicks;
   private static final float APPLE_SATURATION = 1.2F;
   private static final float CARROT_SATURATION = 0.6F;
   private static final float POTION_SATURATION = 0.4F;
   private static final double PEARL_LAUNCH_SPEED = 1.5;
   private static final int VISUAL_PEARL_ENTITY_ID = 2147479403;
   private static final double PREDICTION_DRAG_X = 0.99;
   private static final double PREDICTION_GRAVITY = 0.03;
   private static final double PREDICTION_DRAG_Y = 0.99;
   private static final double PREDICTION_DRAG_Z = 0.99;
   private static final double MAX_PREDICTED_PEARL_DISTANCE = 48.0;
   private static final double PEARL_DRAG_X = 0.99;
   private static final double PEARL_GRAVITY = 0.03;
   private static final double PEARL_DRAG_Y = 0.99;
   private static final double PEARL_DRAG_Z = 0.99;
   private static final double MAX_PEARL_DISTANCE_TO_PLAYER = 48.0;
   private static final double PEARL_LANDING_Y_OFFSET = 0.6;
   private static final double ARENA_FLOOR_MARGIN = 0.2;
   private static final double ARENA_HEADROOM = 2.0;

   private void applyKitEquipmentModifiers(LocalPlayer player, sg.CombatTrainingSession.Kit kit) {
      this.restoreEquipmentModifiers(player);
      this.applyEquipmentModifiers(player, EquipmentSlot.MAINHAND, new ItemStack(kit.sword()));
      this.applyEquipmentModifiers(player, EquipmentSlot.HEAD, new ItemStack(kit.helmet()));
      this.applyEquipmentModifiers(player, EquipmentSlot.CHEST, new ItemStack(kit.chest()));
      this.applyEquipmentModifiers(player, EquipmentSlot.LEGS, new ItemStack(kit.legs()));
      this.applyEquipmentModifiers(player, EquipmentSlot.FEET, new ItemStack(kit.boots()));
   }

   Vec3 predictedPearlLanding() {
      return this.pearlPosition == null ? null : this.predictedPearlLanding;
   }

   private void stopConsumption(LocalPlayer player) {
      this.consumeTicks = 0;
      this.consumedItem = null;
      if (player.isUsingItem()) {
         player.stopUsingItem();
      }
   }

   void resetPearl() {
      if (this.visualPearl != null) {
         this.visualPearl.discard();
         this.visualPearl = null;
      }

      this.pearlPosition = null;
      this.pearlVelocity = null;
      this.predictedPearlLanding = null;
      this.predictedPearlTicks = 0;
      this.useCooldownTicks = 0;
   }

   int remainingPearlTicks() {
      return this.pearlPosition == null ? 0 : Math.max(0, this.predictedPearlTicks);
   }

   void installKit(LocalPlayer player, sg.CombatTrainingSession.Kit kit) {
      Inventory inventory = player.getInventory();
      if (this.originalInventory == null) {
         this.originalInventory = new ItemStack[inventory.getContainerSize()];

         for (int slot = 0; slot < this.originalInventory.length; slot++) {
            this.originalInventory[slot] = inventory.getItem(slot).copy();
         }

         this.originalSelectedSlot = inventory.selected;
      }

      for (int slotToClear = 0; slotToClear < inventory.getContainerSize(); slotToClear++) {
         inventory.setItem(slotToClear, ItemStack.EMPTY);
      }

      inventory.setItem(0, withGlint(new ItemStack(kit.sword())));
      inventory.setItem(1, new ItemStack(Items.ENDER_PEARL, 16));
      inventory.setItem(2, new ItemStack(Items.GOLDEN_APPLE, 16));
      inventory.setItem(3, new ItemStack(Items.CARROT, 64));
      inventory.setItem(4, speedPotions(10));
      player.setItemSlot(EquipmentSlot.HEAD, withGlint(new ItemStack(kit.helmet())));
      player.setItemSlot(EquipmentSlot.CHEST, withGlint(new ItemStack(kit.chest())));
      player.setItemSlot(EquipmentSlot.LEGS, withGlint(new ItemStack(kit.legs())));
      player.setItemSlot(EquipmentSlot.FEET, withGlint(new ItemStack(kit.boots())));
      inventory.selected = 0;
      this.useCooldownTicks = 0;
      this.consumeTicks = 0;
      this.consumedItem = null;
      this.resetPearl();
      this.applyKitEquipmentModifiers(player, kit);
   }

   private void tickPearl(sg.CombatTrainingSession controller, LocalPlayer player) {
      Vec3 previousPosition = this.pearlPosition;
      if (this.predictedPearlTicks > 0) {
         this.predictedPearlTicks--;
      }

      this.pearlVelocity = new Vec3(this.pearlVelocity.x * PEARL_DRAG_X, (this.pearlVelocity.y - PEARL_GRAVITY) * PEARL_DRAG_Y, this.pearlVelocity.z * PEARL_DRAG_Z);
      Vec3 nextPosition = this.pearlPosition.add(this.pearlVelocity);
      BlockHitResult hit = player.level()
         .clip(new ClipContext(this.pearlPosition, nextPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
      boolean collided = hit.getType() != HitResult.Type.MISS;
      this.pearlPosition = collided ? hit.getLocation() : nextPosition;
      if (this.visualPearl != null) {
         this.visualPearl.setPos(this.pearlPosition.x, this.pearlPosition.y, this.pearlPosition.z);
         this.visualPearl.xOld = previousPosition.x;
         this.visualPearl.yOld = previousPosition.y;
         this.visualPearl.zOld = previousPosition.z;
         this.visualPearl.xo = previousPosition.x;
         this.visualPearl.yo = previousPosition.y;
         this.visualPearl.zo = previousPosition.z;
         this.visualPearl.setDeltaMovement(Vec3.ZERO);
      }

      if (collided || !(this.pearlPosition.distanceTo(player.position()) < MAX_PEARL_DISTANCE_TO_PLAYER)) {
         Vec3 landing = this.pearlPosition.add(0.0, PEARL_LANDING_Y_OFFSET, 0.0);
         if (controller.getRoom() != null) {
            AABB arenaBounds = controller.getRoom().arenaBounds();
            landing = new Vec3(
               Math.max(arenaBounds.minX + 1.0, Math.min(arenaBounds.maxX - 1.0, landing.x)),
               Math.max(arenaBounds.minY + ARENA_FLOOR_MARGIN, Math.min(arenaBounds.maxY - ARENA_HEADROOM, landing.y)),
               Math.max(arenaBounds.minZ + 1.0, Math.min(arenaBounds.maxZ - 1.0, landing.z))
            );
         }

         player.setDeltaMovement(Vec3.ZERO);
         player.setPos(landing.x, landing.y, landing.z);
         player.xOld = landing.x;
         player.yOld = landing.y;
         player.zOld = landing.z;
         player.xo = landing.x;
         player.yo = landing.y;
         player.zo = landing.z;
         player.fallDistance = 0.0F;
         player.level()
            .playLocalSound(
               landing.x,
               landing.y,
               landing.z,
               SoundEvents.ENDERMAN_TELEPORT,
               SoundSource.PLAYERS,
               1.0F,
               1.0F,
               false
            );
         this.pearlPosition = null;
         this.pearlVelocity = null;
         this.predictedPearlLanding = null;
         this.predictedPearlTicks = 0;
         if (this.visualPearl != null) {
            this.visualPearl.discard();
            this.visualPearl = null;
         }
      }
   }

   private void predictPearlLanding(LocalPlayer player, Vec3 startPosition, Vec3 initialVelocity) {
      Vec3 position = startPosition;
      Vec3 velocity = initialVelocity;

      for (int ticks = 1; ticks <= 200; ticks++) {
         velocity = new Vec3(
            velocity.x * PREDICTION_DRAG_X, (velocity.y - PREDICTION_GRAVITY) * PREDICTION_DRAG_Y, velocity.z * PREDICTION_DRAG_Z
         );
         Vec3 nextPosition = position.add(velocity);
         BlockHitResult hit = player.level()
            .clip(
               new ClipContext(
                  position, nextPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
               )
            );
         if (hit.getType() != HitResult.Type.MISS) {
            this.predictedPearlLanding = hit.getLocation();
            this.predictedPearlTicks = ticks;
            return;
         }

         position = nextPosition;
         if (position.distanceTo(startPosition) >= MAX_PREDICTED_PEARL_DISTANCE) {
            this.predictedPearlLanding = position;
            this.predictedPearlTicks = ticks;
            return;
         }
      }

      this.predictedPearlLanding = position;
      this.predictedPearlTicks = 200;
   }

   void tick(sg.CombatTrainingSession controller, LocalPlayer player) {
      if (this.useCooldownTicks > 0) {
         this.useCooldownTicks--;
      }

      if (this.pearlPosition != null) {
         this.tickPearl(controller, player);
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.screen == null && this.originalInventory != null) {
            ItemStack heldStack = player.getMainHandItem();
            boolean usePressed = minecraft.options.keyUse.isDown();
            if (this.consumeTicks > 0) {
               if (!usePressed || heldStack.getItem() != this.consumedItem || heldStack.isEmpty()) {
                  this.stopConsumption(player);
               } else if (--this.consumeTicks <= 0) {
                  this.finishConsumption(controller, player, heldStack);
               }
            } else if (usePressed && this.useCooldownTicks <= 0) {
               if (heldStack.is(Items.ENDER_PEARL)) {
                  this.launchPearl(controller, player);
                  heldStack.shrink(1);
                  this.useCooldownTicks = 20;
               } else if (!heldStack.is(Items.CARROT) || player.getFoodData().getFoodLevel() < 20) {
                  if (heldStack.is(Items.GOLDEN_APPLE)
                     || heldStack.is(Items.CARROT)
                     || heldStack.is(Items.POTION)) {
                     this.consumedItem = heldStack.getItem();
                     this.consumeTicks = heldStack.getUseDuration(player);
                     player.startUsingItem(InteractionHand.MAIN_HAND);
                  }
               }
            } else {
               if (!usePressed) {
                  this.stopConsumption(player);
               }
            }
         }
      }
   }

   private void finishConsumption(sg.CombatTrainingSession controller, LocalPlayer player, ItemStack stack) {
      if (stack.is(Items.GOLDEN_APPLE)) {
         sg.CombatTrainingSession.applyEffectAndModifiers(player, MobEffects.REGENERATION, 100, 1);
         sg.CombatTrainingSession.applyEffectAndModifiers(player, MobEffects.ABSORPTION, 2400, 0);
         player.getFoodData().eat(4, APPLE_SATURATION);
      } else if (stack.is(Items.CARROT)) {
         player.getFoodData().eat(3, CARROT_SATURATION);
      } else if (stack.is(Items.POTION)) {
         sg.CombatTrainingSession.replaceEffectAndModifiers(player, MobEffects.MOVEMENT_SPEED, 3600, 2);
         controller.scheduleSpeedEffectExpiry();
         player.getFoodData().eat(2, POTION_SATURATION);
      }

      player.level()
         .playLocalSound(
            player.getX(),
            player.getY(),
            player.getZ(),
            stack.is(Items.POTION) ? SoundEvents.GENERIC_DRINK.value() : SoundEvents.PLAYER_BURP,
            SoundSource.PLAYERS,
            1.0F,
            1.0F,
            false
         );
      stack.shrink(1);
      this.stopConsumption(player);
      this.useCooldownTicks = 6;
   }

   private void applyEquipmentModifiers(LocalPlayer player, EquipmentSlot slot, ItemStack stack) {
      stack.forEachModifier(slot, (attribute, modifier) -> {
         AttributeInstance instance = player.getAttributes().getInstance(attribute);
         if (instance != null) {
            AttributeModifier previousModifier = instance.getModifier(modifier.id());
            instance.removeModifier(modifier.id());
            instance.addTransientModifier(modifier);
            this.equipmentModifiers.add(new sg.BotTrainingInventory.Worn(attribute, modifier.id(), previousModifier));
         }
      });
   }

   void restoreInventory(LocalPlayer player) {
      this.resetPearl();
      this.restoreEquipmentModifiers(player);
      if (this.originalInventory != null) {
         Inventory inventory = player.getInventory();

         for (int slot = 0;
            slot < this.originalInventory.length && slot < inventory.getContainerSize();
            slot++
         ) {
            inventory.setItem(slot, this.originalInventory[slot]);
         }

         inventory.selected = Math.max(0, Math.min(Inventory.getSelectionSize() - 1, this.originalSelectedSlot));
         this.originalInventory = null;
         this.stopConsumption(player);
      }
   }

   boolean usePearl(sg.CombatTrainingSession controller, LocalPlayer player) {
      if (this.originalInventory == null) {
         return false;
      }

      if (this.pearlPosition == null && this.useCooldownTicks <= 0 && this.consumeTicks <= 0) {
         Inventory inventory = player.getInventory();
         int pearlSlot = -1;

         for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(Items.ENDER_PEARL)) {
               pearlSlot = slot;
               break;
            }
         }

         if (pearlSlot < 0) {
            return false;
         }

         this.launchPearl(controller, player);
         inventory.getItem(pearlSlot).shrink(1);
         this.useCooldownTicks = 20;
         return true;
      } else {
         return false;
      }
   }

   private void launchPearl(sg.CombatTrainingSession controller, LocalPlayer player) {
      Vec3 eyePosition = player.getEyePosition();
      Vec3 lookDirection = player.getLookAngle();
      this.pearlPosition = eyePosition;
      this.pearlVelocity = lookDirection.scale(PEARL_LAUNCH_SPEED);
      this.predictPearlLanding(player, eyePosition, this.pearlVelocity);

      try {
         this.visualPearl = new ThrownEnderpearl(player.level(), player, new ItemStack(Items.ENDER_PEARL));
         this.visualPearl.setId(VISUAL_PEARL_ENTITY_ID);
         this.visualPearl.setPos(eyePosition.x, eyePosition.y, eyePosition.z);
         this.visualPearl.setNoGravity(true);
         ((ClientLevel)player.level()).addEntity(this.visualPearl);
      } catch (Throwable ignoredVisualPearlError) {
         this.visualPearl = null;
      }

      player.swing(InteractionHand.MAIN_HAND);
      player.level()
         .playLocalSound(
            eyePosition.x,
            eyePosition.y,
            eyePosition.z,
            SoundEvents.ENDER_PEARL_THROW,
            SoundSource.PLAYERS,
            1.0F,
            1.0F,
            false
         );
   }

   private static ItemStack withGlint(ItemStack stack) {
      stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
      return stack;
   }

   void restoreEquipmentModifiers(LocalPlayer player) {
      for (int modifierIndex = this.equipmentModifiers.size() - 1; modifierIndex >= 0; modifierIndex--) {
         sg.BotTrainingInventory.Worn worn = this.equipmentModifiers.get(modifierIndex);
         AttributeInstance instance = player.getAttributes().getInstance(worn.attribute());
         if (instance != null) {
            instance.removeModifier(worn.id());
            if (worn.before() != null) {
               instance.addTransientModifier(worn.before());
            }
         }
      }

      this.equipmentModifiers.clear();
   }

   private static ItemStack speedPotions(int count) {
      ItemStack stack = new ItemStack(Items.POTION, count);
      stack.set(
         DataComponents.POTION_CONTENTS,
         new PotionContents(Optional.empty(), Optional.empty(), List.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 3600, 2)), Optional.empty())
      );
      return stack;
   }

   private record Worn(Holder<Attribute> attribute, ResourceLocation id, AttributeModifier before) {
   }
}
