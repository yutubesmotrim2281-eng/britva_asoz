package net.minecraft.world.entity.animal;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class MushroomCow extends Cow implements Shearable, VariantHolder<MushroomCow.Variant> {
   private static final EntityDataAccessor<String> DATA_TYPE = SynchedEntityData.defineId(MushroomCow.class, EntityDataSerializers.STRING);
   private static final int MUTATE_CHANCE = 1024;
   private static final String TAG_STEW_EFFECTS = "stew_effects";
   @Nullable
   private SuspiciousStewEffects stewEffects;
   @Nullable
   private UUID lastLightningBoltUUID;

   public MushroomCow(EntityType<? extends MushroomCow> arg0_m850be53cc9ec82b0, Level arg1_m850be53cc9ec82b0) {
      super(arg0_m850be53cc9ec82b0, arg1_m850be53cc9ec82b0);
   }

   private Optional<SuspiciousStewEffects> getEffectsFromItemStack(ItemStack arg0_mb24c3ef0b38394fc) {
      SuspiciousEffectHolder local2_1_mb24c3ef0b38394fc = SuspiciousEffectHolder.tryGet(arg0_mb24c3ef0b38394fc.getItem());
      return local2_1_mb24c3ef0b38394fc != null ? Optional.of(local2_1_mb24c3ef0b38394fc.getSuspiciousEffects()) : Optional.empty();
   }

   @Override
   public void thunderHit(ServerLevel arg0_m7ff8191b0e6ae648, LightningBolt arg1_m7ff8191b0e6ae648) {
      UUID local3_1_m7ff8191b0e6ae648 = arg1_m7ff8191b0e6ae648.getUUID();
      if (!local3_1_m7ff8191b0e6ae648.equals(this.lastLightningBoltUUID)) {
         this.setVariant(this.getVariant() == MushroomCow.Variant.RED ? MushroomCow.Variant.BROWN : MushroomCow.Variant.RED);
         this.lastLightningBoltUUID = local3_1_m7ff8191b0e6ae648;
         this.playSound(SoundEvents.MOOSHROOM_CONVERT, 2.0F, 1.0F);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_me8df34f48d34c33f) {
      super.defineSynchedData(arg0_me8df34f48d34c33f);
      arg0_me8df34f48d34c33f.define(DATA_TYPE, MushroomCow.Variant.RED.type);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_me504d3763ea2795b, InteractionHand arg1_me504d3763ea2795b) {
      ItemStack local3_1_me504d3763ea2795b = arg0_me504d3763ea2795b.getItemInHand(arg1_me504d3763ea2795b);
      if (local3_1_me504d3763ea2795b.is(Items.BOWL) && !this.isBaby()) {
         boolean local4_2_me504d3763ea2795b = false;
         ItemStack local5_3_me504d3763ea2795b;
         if (this.stewEffects != null) {
            local4_2_me504d3763ea2795b = true;
            local5_3_me504d3763ea2795b = new ItemStack(Items.SUSPICIOUS_STEW);
            local5_3_me504d3763ea2795b.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, this.stewEffects);
            this.stewEffects = null;
         } else {
            local5_3_me504d3763ea2795b = new ItemStack(Items.MUSHROOM_STEW);
         }

         ItemStack local6_6_me504d3763ea2795b = ItemUtils.createFilledResult(
            local3_1_me504d3763ea2795b, arg0_me504d3763ea2795b, local5_3_me504d3763ea2795b, false
         );
         arg0_me504d3763ea2795b.setItemInHand(arg1_me504d3763ea2795b, local6_6_me504d3763ea2795b);
         SoundEvent local7_7_me504d3763ea2795b;
         if (local4_2_me504d3763ea2795b) {
            local7_7_me504d3763ea2795b = SoundEvents.MOOSHROOM_MILK_SUSPICIOUSLY;
         } else {
            local7_7_me504d3763ea2795b = SoundEvents.MOOSHROOM_MILK;
         }

         this.playSound(local7_7_me504d3763ea2795b, 1.0F, 1.0F);
         return InteractionResult.SUCCESS;
      } else if (local3_1_me504d3763ea2795b.is(Items.SHEARS) && this.readyForShearing()) {
         if (this.level() instanceof ServerLevel local4_11_me504d3763ea2795b) {
            this.shear(local4_11_me504d3763ea2795b, SoundSource.PLAYERS, local3_1_me504d3763ea2795b);
            this.gameEvent(GameEvent.SHEAR, arg0_me504d3763ea2795b);
            local3_1_me504d3763ea2795b.hurtAndBreak(1, arg0_me504d3763ea2795b, getSlotForHand(arg1_me504d3763ea2795b));
         }

         return InteractionResult.SUCCESS;
      } else if (this.getVariant() == MushroomCow.Variant.BROWN) {
         Optional<SuspiciousStewEffects> local4_14_me504d3763ea2795b = this.getEffectsFromItemStack(local3_1_me504d3763ea2795b);
         if (local4_14_me504d3763ea2795b.isEmpty()) {
            return super.mobInteract(arg0_me504d3763ea2795b, arg1_me504d3763ea2795b);
         }

         if (this.stewEffects != null) {
            for (int local5_16_me504d3763ea2795b = 0; local5_16_me504d3763ea2795b < 2; local5_16_me504d3763ea2795b++) {
               this.level()
                  .addParticle(
                     ParticleTypes.SMOKE,
                     this.getX() + this.random.nextDouble() / 2.0,
                     this.getY(0.5),
                     this.getZ() + this.random.nextDouble() / 2.0,
                     0.0,
                     this.random.nextDouble() / 5.0,
                     0.0
                  );
            }
         } else {
            local3_1_me504d3763ea2795b.consume(1, arg0_me504d3763ea2795b);

            for (int local5_19_me504d3763ea2795b = 0; local5_19_me504d3763ea2795b < 4; local5_19_me504d3763ea2795b++) {
               this.level()
                  .addParticle(
                     ParticleTypes.EFFECT,
                     this.getX() + this.random.nextDouble() / 2.0,
                     this.getY(0.5),
                     this.getZ() + this.random.nextDouble() / 2.0,
                     0.0,
                     this.random.nextDouble() / 5.0,
                     0.0
                  );
            }

            this.stewEffects = local4_14_me504d3763ea2795b.get();
            this.playSound(SoundEvents.MOOSHROOM_EAT, 2.0F, 1.0F);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(arg0_me504d3763ea2795b, arg1_me504d3763ea2795b);
      }
   }

   @Nullable
   public MushroomCow getBreedOffspring(ServerLevel arg0_m0e3ec0e95703f87c, AgeableMob arg1_m0e3ec0e95703f87c) {
      MushroomCow local3_1_m0e3ec0e95703f87c = EntityType.MOOSHROOM.create(arg0_m0e3ec0e95703f87c, EntitySpawnReason.BREEDING);
      if (local3_1_m0e3ec0e95703f87c != null) {
         local3_1_m0e3ec0e95703f87c.setVariant(this.getOffspringVariant((MushroomCow)arg1_m0e3ec0e95703f87c));
      }

      return local3_1_m0e3ec0e95703f87c;
   }

   @Override
   public void shear(ServerLevel arg0_m4e079653dde752ad, SoundSource arg1_m4e079653dde752ad, ItemStack arg2_m4e079653dde752ad) {
      arg0_m4e079653dde752ad.playSound(null, this, SoundEvents.MOOSHROOM_SHEAR, arg1_m4e079653dde752ad, 1.0F, 1.0F);
      this.convertTo(
         EntityType.COW,
         ConversionParams.single(this, false, false),
         arg2_m5a40a8930a7457d5 -> {
            arg0_m4e079653dde752ad.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(0.5), this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            this.dropFromShearingLootTable(
               arg0_m4e079653dde752ad,
               BuiltInLootTables.SHEAR_MOOSHROOM,
               arg2_m4e079653dde752ad,
               (arg0_m4c00b2d4cd0a1534, arg1_m4c00b2d4cd0a1534) -> {
                  for (int local3_1_m4c00b2d4cd0a1534 = 0; local3_1_m4c00b2d4cd0a1534 < arg1_m4c00b2d4cd0a1534.getCount(); local3_1_m4c00b2d4cd0a1534++) {
                     arg0_m4c00b2d4cd0a1534.addFreshEntity(
                        new ItemEntity(this.level(), this.getX(), this.getY(1.0), this.getZ(), arg1_m4c00b2d4cd0a1534.copyWithCount(1))
                     );
                  }
               }
            );
         }
      );
   }

   public MushroomCow.Variant getVariant() {
      return MushroomCow.Variant.byName(this.entityData.get(DATA_TYPE));
   }

   @Override
   public boolean readyForShearing() {
      return this.isAlive() && !this.isBaby();
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_md47ea4c5e833a5a7) {
      super.addAdditionalSaveData(arg0_md47ea4c5e833a5a7);
      arg0_md47ea4c5e833a5a7.putString("Type", this.getVariant().getSerializedName());
      if (this.stewEffects != null) {
         SuspiciousStewEffects.CODEC
            .encodeStart(NbtOps.INSTANCE, this.stewEffects)
            .ifSuccess(arg1_m4e162342f12466d7 -> arg0_md47ea4c5e833a5a7.put("stew_effects", arg1_m4e162342f12466d7));
      }
   }

   public static boolean checkMushroomSpawnRules(
      EntityType<MushroomCow> arg0_m41601460c1bf2245,
      LevelAccessor arg1_m41601460c1bf2245,
      EntitySpawnReason arg2_m41601460c1bf2245,
      BlockPos arg3_m41601460c1bf2245,
      RandomSource arg4_m41601460c1bf2245
   ) {
      return arg1_m41601460c1bf2245.getBlockState(arg3_m41601460c1bf2245.below()).is(BlockTags.MOOSHROOMS_SPAWNABLE_ON)
         && isBrightEnoughToSpawn(arg1_m41601460c1bf2245, arg3_m41601460c1bf2245);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m4cc2ee3401d5a6fd) {
      super.readAdditionalSaveData(arg0_m4cc2ee3401d5a6fd);
      this.setVariant(MushroomCow.Variant.byName(arg0_m4cc2ee3401d5a6fd.getString("Type")));
      if (arg0_m4cc2ee3401d5a6fd.contains("stew_effects", 9)) {
         SuspiciousStewEffects.CODEC
            .parse(NbtOps.INSTANCE, arg0_m4cc2ee3401d5a6fd.get("stew_effects"))
            .ifSuccess(arg0_m962104f75892cb95 -> this.stewEffects = arg0_m962104f75892cb95);
      }
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m3790ea5abe900484, LevelReader arg1_m3790ea5abe900484) {
      return arg1_m3790ea5abe900484.getBlockState(arg0_m3790ea5abe900484.below()).is(Blocks.MYCELIUM)
         ? 10.0F
         : arg1_m3790ea5abe900484.getPathfindingCostFromLightLevels(arg0_m3790ea5abe900484);
   }

   private MushroomCow.Variant getOffspringVariant(MushroomCow arg0_md4a234010f102fd5) {
      MushroomCow.Variant local2_1_md4a234010f102fd5 = this.getVariant();
      MushroomCow.Variant local3_2_md4a234010f102fd5 = arg0_md4a234010f102fd5.getVariant();
      MushroomCow.Variant local4_5_md4a234010f102fd5;
      if (local2_1_md4a234010f102fd5 == local3_2_md4a234010f102fd5 && this.random.nextInt(1024) == 0) {
         local4_5_md4a234010f102fd5 = local2_1_md4a234010f102fd5 == MushroomCow.Variant.BROWN ? MushroomCow.Variant.RED : MushroomCow.Variant.BROWN;
      } else {
         local4_5_md4a234010f102fd5 = this.random.nextBoolean() ? local2_1_md4a234010f102fd5 : local3_2_md4a234010f102fd5;
      }

      return local4_5_md4a234010f102fd5;
   }

   public void setVariant(MushroomCow.Variant arg0_m90dd720fe2beae8f) {
      this.entityData.set(DATA_TYPE, arg0_m90dd720fe2beae8f.type);
   }

   public enum Variant implements StringRepresentable {
      RED("red", Blocks.RED_MUSHROOM.defaultBlockState()),
      BROWN("brown", Blocks.BROWN_MUSHROOM.defaultBlockState());

      public static final StringRepresentable.EnumCodec<MushroomCow.Variant> CODEC = StringRepresentable.fromEnum(MushroomCow.Variant::values);
      final String type;
      private final BlockState blockState;

      Variant(String var3, BlockState var4) {
         this.type = var3;
         this.blockState = var4;
      }

      public BlockState getBlockState() {
         return this.blockState;
      }

      @Override
      public String getSerializedName() {
         return this.type;
      }

      static MushroomCow.Variant byName(String var0) {
         return CODEC.byName(var0, RED);
      }
   }
}
