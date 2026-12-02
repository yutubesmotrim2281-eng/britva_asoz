package net.minecraft.world.entity.animal.horse;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public abstract class AbstractChestedHorse extends AbstractHorse {
   private static final EntityDataAccessor<Boolean> DATA_ID_CHEST = SynchedEntityData.defineId(AbstractChestedHorse.class, EntityDataSerializers.BOOLEAN);
   private final EntityDimensions babyDimensions;

   @Override
   public int getInventoryColumns() {
      return this.hasChest() ? 5 : 0;
   }

   @Override
   protected void randomizeAttributes(RandomSource arg0_mee3e5a6f560b058b) {
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(generateMaxHealth(arg0_mee3e5a6f560b058b::nextInt));
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_mb4d31a4f5d11d4a0) {
      return this.isBaby() ? this.babyDimensions : super.getDefaultDimensions(arg0_mb4d31a4f5d11d4a0);
   }

   protected AbstractChestedHorse(EntityType<? extends AbstractChestedHorse> arg0_m427e4a428ba07dca, Level arg1_m427e4a428ba07dca) {
      super(arg0_m427e4a428ba07dca, arg1_m427e4a428ba07dca);
      this.canGallop = false;
      this.babyDimensions = arg0_m427e4a428ba07dca.getDimensions()
         .withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0F, arg0_m427e4a428ba07dca.getHeight() - 0.15625F, 0.0F))
         .scale(0.5F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m5c7d198d01750d5a) {
      super.defineSynchedData(arg0_m5c7d198d01750d5a);
      arg0_m5c7d198d01750d5a.define(DATA_ID_CHEST, false);
   }

   protected void playChestEquipsSound() {
      this.playSound(SoundEvents.DONKEY_CHEST, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
   }

   @Override
   public SlotAccess getSlot(int arg0_m256936c36f114dd4) {
      return arg0_m256936c36f114dd4 == 499 ? new SlotAccess() {
         @Override
         public ItemStack get() {
            return AbstractChestedHorse.this.hasChest() ? new ItemStack(Items.CHEST) : ItemStack.EMPTY;
         }

         @Override
         public boolean set(ItemStack var1) {
            if (var1.isEmpty()) {
               if (AbstractChestedHorse.this.hasChest()) {
                  AbstractChestedHorse.this.setChest(false);
                  AbstractChestedHorse.this.createInventory();
               }

               return true;
            } else if (var1.is(Items.CHEST)) {
               if (!AbstractChestedHorse.this.hasChest()) {
                  AbstractChestedHorse.this.setChest(true);
                  AbstractChestedHorse.this.createInventory();
               }

               return true;
            } else {
               return false;
            }
         }
      } : super.getSlot(arg0_m256936c36f114dd4);
   }

   public boolean hasChest() {
      return this.entityData.get(DATA_ID_CHEST);
   }

   @Override
   protected void dropEquipment(ServerLevel arg0_m56443007ea70a6ed) {
      super.dropEquipment(arg0_m56443007ea70a6ed);
      if (this.hasChest()) {
         this.spawnAtLocation(arg0_m56443007ea70a6ed, Blocks.CHEST);
         this.setChest(false);
      }
   }

   public void setChest(boolean arg0_m7871a3dac2a1f351) {
      this.entityData.set(DATA_ID_CHEST, arg0_m7871a3dac2a1f351);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m2cad33b5e0b6e3bd) {
      super.readAdditionalSaveData(arg0_m2cad33b5e0b6e3bd);
      this.setChest(arg0_m2cad33b5e0b6e3bd.getBoolean("ChestedHorse"));
      this.createInventory();
      if (this.hasChest()) {
         ListTag local2_1_m2cad33b5e0b6e3bd = arg0_m2cad33b5e0b6e3bd.getList("Items", 10);

         for (int local3_2_m2cad33b5e0b6e3bd = 0; local3_2_m2cad33b5e0b6e3bd < local2_1_m2cad33b5e0b6e3bd.size(); local3_2_m2cad33b5e0b6e3bd++) {
            CompoundTag local4_3_m2cad33b5e0b6e3bd = local2_1_m2cad33b5e0b6e3bd.getCompound(local3_2_m2cad33b5e0b6e3bd);
            int local5_4_m2cad33b5e0b6e3bd = local4_3_m2cad33b5e0b6e3bd.getByte("Slot") & 255;
            if (local5_4_m2cad33b5e0b6e3bd < this.inventory.getContainerSize() - 1) {
               this.inventory
                  .setItem(local5_4_m2cad33b5e0b6e3bd + 1, ItemStack.parse(this.registryAccess(), local4_3_m2cad33b5e0b6e3bd).orElse(ItemStack.EMPTY));
            }
         }
      }

      this.syncSaddleToClients();
   }

   private void equipChest(Player arg0_m33b3a91e6c38f312, ItemStack arg1_m33b3a91e6c38f312) {
      this.setChest(true);
      this.playChestEquipsSound();
      arg1_m33b3a91e6c38f312.consume(1, arg0_m33b3a91e6c38f312);
      this.createInventory();
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc749b3ebdab3c7fe) {
      super.addAdditionalSaveData(arg0_mc749b3ebdab3c7fe);
      arg0_mc749b3ebdab3c7fe.putBoolean("ChestedHorse", this.hasChest());
      if (this.hasChest()) {
         ListTag local2_1_mc749b3ebdab3c7fe = new ListTag();

         for (int local3_2_mc749b3ebdab3c7fe = 1; local3_2_mc749b3ebdab3c7fe < this.inventory.getContainerSize(); local3_2_mc749b3ebdab3c7fe++) {
            ItemStack local4_3_mc749b3ebdab3c7fe = this.inventory.getItem(local3_2_mc749b3ebdab3c7fe);
            if (!local4_3_mc749b3ebdab3c7fe.isEmpty()) {
               CompoundTag local5_4_mc749b3ebdab3c7fe = new CompoundTag();
               local5_4_mc749b3ebdab3c7fe.putByte("Slot", (byte)(local3_2_mc749b3ebdab3c7fe - 1));
               local2_1_mc749b3ebdab3c7fe.add(local4_3_mc749b3ebdab3c7fe.save(this.registryAccess(), local5_4_mc749b3ebdab3c7fe));
            }
         }

         arg0_mc749b3ebdab3c7fe.put("Items", local2_1_mc749b3ebdab3c7fe);
      }
   }

   @Override
   public InteractionResult mobInteract(Player arg0_ma44e83f131f3aa7c, InteractionHand arg1_ma44e83f131f3aa7c) {
      boolean local3_3_ma44e83f131f3aa7c = !this.isBaby() && this.isTamed() && arg0_ma44e83f131f3aa7c.isSecondaryUseActive();
      if (!this.isVehicle() && !local3_3_ma44e83f131f3aa7c) {
         ItemStack local4_4_ma44e83f131f3aa7c = arg0_ma44e83f131f3aa7c.getItemInHand(arg1_ma44e83f131f3aa7c);
         if (!local4_4_ma44e83f131f3aa7c.isEmpty()) {
            if (this.isFood(local4_4_ma44e83f131f3aa7c)) {
               return this.fedFood(arg0_ma44e83f131f3aa7c, local4_4_ma44e83f131f3aa7c);
            }

            if (!this.isTamed()) {
               this.makeMad();
               return InteractionResult.SUCCESS;
            }

            if (!this.hasChest() && local4_4_ma44e83f131f3aa7c.is(Items.CHEST)) {
               this.equipChest(arg0_ma44e83f131f3aa7c, local4_4_ma44e83f131f3aa7c);
               return InteractionResult.SUCCESS;
            }
         }

         return super.mobInteract(arg0_ma44e83f131f3aa7c, arg1_ma44e83f131f3aa7c);
      } else {
         return super.mobInteract(arg0_ma44e83f131f3aa7c, arg1_ma44e83f131f3aa7c);
      }
   }

   public static AttributeSupplier.Builder createBaseChestedHorseAttributes() {
      return createBaseHorseAttributes().add(Attributes.MOVEMENT_SPEED, 0.175F).add(Attributes.JUMP_STRENGTH, 0.5);
   }
}
