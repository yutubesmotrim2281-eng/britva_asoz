package net.minecraft.world.entity.monster;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class ZombieVillager extends Zombie implements VillagerDataHolder {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final EntityDataAccessor<Boolean> DATA_CONVERTING_ID = SynchedEntityData.defineId(ZombieVillager.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<VillagerData> DATA_VILLAGER_DATA = SynchedEntityData.defineId(
      ZombieVillager.class, EntityDataSerializers.VILLAGER_DATA
   );
   private static final int VILLAGER_CONVERSION_WAIT_MIN = 3600;
   private static final int VILLAGER_CONVERSION_WAIT_MAX = 6000;
   private static final int MAX_SPECIAL_BLOCKS_COUNT = 14;
   private static final int SPECIAL_BLOCK_RADIUS = 4;
   private int villagerConversionTime;
   @Nullable
   private UUID conversionStarter;
   @Nullable
   private Tag gossips;
   @Nullable
   private MerchantOffers tradeOffers;
   private int villagerXp;

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m86f163ec20df34b2) {
      super.addAdditionalSaveData(arg0_m86f163ec20df34b2);
      VillagerData.CODEC
         .encodeStart(NbtOps.INSTANCE, this.getVillagerData())
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_mc21052fa3d055530 -> arg0_m86f163ec20df34b2.put("VillagerData", arg1_mc21052fa3d055530));
      if (this.tradeOffers != null) {
         arg0_m86f163ec20df34b2.put(
            "Offers", MerchantOffers.CODEC.encodeStart(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), this.tradeOffers).getOrThrow()
         );
      }

      if (this.gossips != null) {
         arg0_m86f163ec20df34b2.put("Gossips", this.gossips);
      }

      arg0_m86f163ec20df34b2.putInt("ConversionTime", this.isConverting() ? this.villagerConversionTime : -1);
      if (this.conversionStarter != null) {
         arg0_m86f163ec20df34b2.putUUID("ConversionPlayer", this.conversionStarter);
      }

      arg0_m86f163ec20df34b2.putInt("Xp", this.villagerXp);
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m700993ae734b151a) {
      return !this.isConverting() && this.villagerXp == 0;
   }

   @Override
   public SoundEvent getAmbientSound() {
      return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
   }

   private void finishConversion(ServerLevel arg0_m7133344928dfe7b9) {
      this.convertTo(
         EntityType.VILLAGER,
         ConversionParams.single(this, false, false),
         arg1_mb25086282164b5ae -> {
            for (EquipmentSlot local4_2_mb25086282164b5ae : this.dropPreservedEquipment(
               arg0_m7133344928dfe7b9,
               arg0_me81d697976189460 -> !EnchantmentHelper.has(arg0_me81d697976189460, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)
            )) {
               SlotAccess local5_3_mb25086282164b5ae = arg1_mb25086282164b5ae.getSlot(local4_2_mb25086282164b5ae.getIndex() + 300);
               local5_3_mb25086282164b5ae.set(this.getItemBySlot(local4_2_mb25086282164b5ae));
            }

            arg1_mb25086282164b5ae.setVillagerData(this.getVillagerData());
            if (this.gossips != null) {
               arg1_mb25086282164b5ae.setGossips(this.gossips);
            }

            if (this.tradeOffers != null) {
               arg1_mb25086282164b5ae.setOffers(this.tradeOffers.copy());
            }

            arg1_mb25086282164b5ae.setVillagerXp(this.villagerXp);
            arg1_mb25086282164b5ae.finalizeSpawn(
               arg0_m7133344928dfe7b9,
               arg0_m7133344928dfe7b9.getCurrentDifficultyAt(arg1_mb25086282164b5ae.blockPosition()),
               EntitySpawnReason.CONVERSION,
               null
            );
            arg1_mb25086282164b5ae.refreshBrain(arg0_m7133344928dfe7b9);
            if (this.conversionStarter != null) {
               Player local3_8_mb25086282164b5ae = arg0_m7133344928dfe7b9.getPlayerByUUID(this.conversionStarter);
               if (local3_8_mb25086282164b5ae instanceof ServerPlayer) {
                  CriteriaTriggers.CURED_ZOMBIE_VILLAGER.trigger((ServerPlayer)local3_8_mb25086282164b5ae, this, arg1_mb25086282164b5ae);
                  arg0_m7133344928dfe7b9.onReputationEvent(ReputationEventType.ZOMBIE_VILLAGER_CURED, local3_8_mb25086282164b5ae, arg1_mb25086282164b5ae);
               }
            }

            arg1_mb25086282164b5ae.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            if (!this.isSilent()) {
               arg0_m7133344928dfe7b9.levelEvent(null, 1027, this.blockPosition(), 0);
            }
         }
      );
   }

   @Override
   public SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_VILLAGER_STEP;
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m43ad9e0b7b19b1b2, InteractionHand arg1_m43ad9e0b7b19b1b2) {
      ItemStack local3_1_m43ad9e0b7b19b1b2 = arg0_m43ad9e0b7b19b1b2.getItemInHand(arg1_m43ad9e0b7b19b1b2);
      if (local3_1_m43ad9e0b7b19b1b2.is(Items.GOLDEN_APPLE)) {
         if (this.hasEffect(MobEffects.WEAKNESS)) {
            local3_1_m43ad9e0b7b19b1b2.consume(1, arg0_m43ad9e0b7b19b1b2);
            if (!this.level().isClientSide) {
               this.startConverting(arg0_m43ad9e0b7b19b1b2.getUUID(), this.random.nextInt(2401) + 3600);
            }

            return InteractionResult.SUCCESS_SERVER;
         } else {
            return InteractionResult.CONSUME;
         }
      } else {
         return super.mobInteract(arg0_m43ad9e0b7b19b1b2, arg1_m43ad9e0b7b19b1b2);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m8b2972986d274c14) {
      super.defineSynchedData(arg0_m8b2972986d274c14);
      arg0_m8b2972986d274c14.define(DATA_CONVERTING_ID, false);
      arg0_m8b2972986d274c14.define(DATA_VILLAGER_DATA, new VillagerData(VillagerType.PLAINS, VillagerProfession.NONE, 1));
   }

   @Override
   public SoundEvent getDeathSound() {
      return SoundEvents.ZOMBIE_VILLAGER_DEATH;
   }

   @Override
   public void setVillagerData(VillagerData arg0_mab42086ef8e14f70) {
      VillagerData local2_1_mab42086ef8e14f70 = this.getVillagerData();
      if (local2_1_mab42086ef8e14f70.getProfession() != arg0_mab42086ef8e14f70.getProfession()) {
         this.tradeOffers = null;
      }

      this.entityData.set(DATA_VILLAGER_DATA, arg0_mab42086ef8e14f70);
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide && this.isAlive() && this.isConverting()) {
         int local1_1_m0041cd10e73c7c80 = this.getConversionProgress();
         this.villagerConversionTime -= local1_1_m0041cd10e73c7c80;
         if (this.villagerConversionTime <= 0) {
            this.finishConversion((ServerLevel)this.level());
         }
      }

      super.tick();
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m8afb54ea456cbf52) {
      super.readAdditionalSaveData(arg0_m8afb54ea456cbf52);
      if (arg0_m8afb54ea456cbf52.contains("VillagerData", 10)) {
         DataResult<VillagerData> local2_1_m8afb54ea456cbf52 = VillagerData.CODEC
            .parse(new Dynamic<>(NbtOps.INSTANCE, arg0_m8afb54ea456cbf52.get("VillagerData")));
         local2_1_m8afb54ea456cbf52.resultOrPartial(LOGGER::error).ifPresent(this::setVillagerData);
      }

      if (arg0_m8afb54ea456cbf52.contains("Offers")) {
         MerchantOffers.CODEC
            .parse(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), arg0_m8afb54ea456cbf52.get("Offers"))
            .resultOrPartial(Util.prefix("Failed to load offers: ", LOGGER::warn))
            .ifPresent(arg0_m79bc3ff9782330e4 -> this.tradeOffers = arg0_m79bc3ff9782330e4);
      }

      if (arg0_m8afb54ea456cbf52.contains("Gossips", 9)) {
         this.gossips = arg0_m8afb54ea456cbf52.getList("Gossips", 10);
      }

      if (arg0_m8afb54ea456cbf52.contains("ConversionTime", 99) && arg0_m8afb54ea456cbf52.getInt("ConversionTime") > -1) {
         this.startConverting(
            arg0_m8afb54ea456cbf52.hasUUID("ConversionPlayer") ? arg0_m8afb54ea456cbf52.getUUID("ConversionPlayer") : null,
            arg0_m8afb54ea456cbf52.getInt("ConversionTime")
         );
      }

      if (arg0_m8afb54ea456cbf52.contains("Xp", 3)) {
         this.villagerXp = arg0_m8afb54ea456cbf52.getInt("Xp");
      }
   }

   public void setGossips(Tag arg0_m157f6e7ff0e1c7ed) {
      this.gossips = arg0_m157f6e7ff0e1c7ed;
   }

   @Override
   protected ItemStack getSkull() {
      return ItemStack.EMPTY;
   }

   @Override
   protected boolean convertsInWater() {
      return false;
   }

   public boolean isConverting() {
      return this.getEntityData().get(DATA_CONVERTING_ID);
   }

   @Override
   public void handleEntityEvent(byte arg0_m397c894c19eaa9ce) {
      if (arg0_m397c894c19eaa9ce == 16) {
         if (!this.isSilent()) {
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getEyeY(),
                  this.getZ(),
                  SoundEvents.ZOMBIE_VILLAGER_CURE,
                  this.getSoundSource(),
                  1.0F + this.random.nextFloat(),
                  this.random.nextFloat() * 0.7F + 0.3F,
                  false
               );
         }
      } else {
         super.handleEntityEvent(arg0_m397c894c19eaa9ce);
      }
   }

   @Override
   public float getVoicePitch() {
      return this.isBaby()
         ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 2.0F
         : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
   }

   @Override
   public SoundEvent getHurtSound(DamageSource arg0_m099d7a66dac182d6) {
      return SoundEvents.ZOMBIE_VILLAGER_HURT;
   }

   public void setVillagerXp(int arg0_mb3b659cf6aee644c) {
      this.villagerXp = arg0_mb3b659cf6aee644c;
   }

   public void setTradeOffers(MerchantOffers arg0_m6e2dd6c35da242aa) {
      this.tradeOffers = arg0_m6e2dd6c35da242aa;
   }

   public ZombieVillager(EntityType<? extends ZombieVillager> arg0_md0112ea43576f5ef, Level arg1_md0112ea43576f5ef) {
      super(arg0_md0112ea43576f5ef, arg1_md0112ea43576f5ef);
      BuiltInRegistries.VILLAGER_PROFESSION
         .getRandom(this.random)
         .ifPresent(arg0_m8b43286a28a79d5c -> this.setVillagerData(this.getVillagerData().setProfession(arg0_m8b43286a28a79d5c.value())));
   }

   public int getVillagerXp() {
      return this.villagerXp;
   }

   @Override
   public VillagerData getVillagerData() {
      return this.entityData.get(DATA_VILLAGER_DATA);
   }

   private void startConverting(@Nullable UUID arg0_mc7e767f01018ab7c, int arg1_mc7e767f01018ab7c) {
      this.conversionStarter = arg0_mc7e767f01018ab7c;
      this.villagerConversionTime = arg1_mc7e767f01018ab7c;
      this.getEntityData().set(DATA_CONVERTING_ID, true);
      this.removeEffect(MobEffects.WEAKNESS);
      this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, arg1_mc7e767f01018ab7c, Math.min(this.level().getDifficulty().getId() - 1, 0)));
      this.level().broadcastEntityEvent(this, (byte)16);
   }

   @VisibleForTesting
   public void setVillagerConversionTime(int arg0_mf5a2e9027e6d01d7) {
      this.villagerConversionTime = arg0_mf5a2e9027e6d01d7;
   }

   private int getConversionProgress() {
      int local1_1_m74e00a51ab761440 = 1;
      if (this.random.nextFloat() < 0.01F) {
         int local2_2_m74e00a51ab761440 = 0;
         BlockPos.MutableBlockPos local3_3_m74e00a51ab761440 = new BlockPos.MutableBlockPos();

         for (int local4_4_m74e00a51ab761440 = (int)this.getX() - 4;
            local4_4_m74e00a51ab761440 < (int)this.getX() + 4 && local2_2_m74e00a51ab761440 < 14;
            local4_4_m74e00a51ab761440++
         ) {
            for (int local5_5_m74e00a51ab761440 = (int)this.getY() - 4;
               local5_5_m74e00a51ab761440 < (int)this.getY() + 4 && local2_2_m74e00a51ab761440 < 14;
               local5_5_m74e00a51ab761440++
            ) {
               for (int local6_6_m74e00a51ab761440 = (int)this.getZ() - 4;
                  local6_6_m74e00a51ab761440 < (int)this.getZ() + 4 && local2_2_m74e00a51ab761440 < 14;
                  local6_6_m74e00a51ab761440++
               ) {
                  BlockState local7_7_m74e00a51ab761440 = this.level()
                     .getBlockState(local3_3_m74e00a51ab761440.set(local4_4_m74e00a51ab761440, local5_5_m74e00a51ab761440, local6_6_m74e00a51ab761440));
                  if (local7_7_m74e00a51ab761440.is(Blocks.IRON_BARS) || local7_7_m74e00a51ab761440.getBlock() instanceof BedBlock) {
                     if (this.random.nextFloat() < 0.3F) {
                        local1_1_m74e00a51ab761440++;
                     }

                     local2_2_m74e00a51ab761440++;
                  }
               }
            }
         }
      }

      return local1_1_m74e00a51ab761440;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m3e8b908b2c384719,
      DifficultyInstance arg1_m3e8b908b2c384719,
      EntitySpawnReason arg2_m3e8b908b2c384719,
      @Nullable SpawnGroupData arg3_m3e8b908b2c384719
   ) {
      this.setVillagerData(this.getVillagerData().setType(VillagerType.byBiome(arg0_m3e8b908b2c384719.getBiome(this.blockPosition()))));
      return super.finalizeSpawn(arg0_m3e8b908b2c384719, arg1_m3e8b908b2c384719, arg2_m3e8b908b2c384719, arg3_m3e8b908b2c384719);
   }
}
