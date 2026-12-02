package net.minecraft.world.entity.animal;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class TropicalFish extends AbstractSchoolingFish implements VariantHolder<TropicalFish.Pattern> {
   public static final String BUCKET_VARIANT_TAG = "BucketVariantTag";
   private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(TropicalFish.class, EntityDataSerializers.INT);
   public static final List<TropicalFish.Variant> COMMON_VARIANTS = List.of(
      new TropicalFish.Variant(TropicalFish.Pattern.STRIPEY, DyeColor.ORANGE, DyeColor.GRAY),
      new TropicalFish.Variant(TropicalFish.Pattern.FLOPPER, DyeColor.GRAY, DyeColor.GRAY),
      new TropicalFish.Variant(TropicalFish.Pattern.FLOPPER, DyeColor.GRAY, DyeColor.BLUE),
      new TropicalFish.Variant(TropicalFish.Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.GRAY),
      new TropicalFish.Variant(TropicalFish.Pattern.SUNSTREAK, DyeColor.BLUE, DyeColor.GRAY),
      new TropicalFish.Variant(TropicalFish.Pattern.KOB, DyeColor.ORANGE, DyeColor.WHITE),
      new TropicalFish.Variant(TropicalFish.Pattern.SPOTTY, DyeColor.PINK, DyeColor.LIGHT_BLUE),
      new TropicalFish.Variant(TropicalFish.Pattern.BLOCKFISH, DyeColor.PURPLE, DyeColor.YELLOW),
      new TropicalFish.Variant(TropicalFish.Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.RED),
      new TropicalFish.Variant(TropicalFish.Pattern.SPOTTY, DyeColor.WHITE, DyeColor.YELLOW),
      new TropicalFish.Variant(TropicalFish.Pattern.GLITTER, DyeColor.WHITE, DyeColor.GRAY),
      new TropicalFish.Variant(TropicalFish.Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.ORANGE),
      new TropicalFish.Variant(TropicalFish.Pattern.DASHER, DyeColor.CYAN, DyeColor.PINK),
      new TropicalFish.Variant(TropicalFish.Pattern.BRINELY, DyeColor.LIME, DyeColor.LIGHT_BLUE),
      new TropicalFish.Variant(TropicalFish.Pattern.BETTY, DyeColor.RED, DyeColor.WHITE),
      new TropicalFish.Variant(TropicalFish.Pattern.SNOOPER, DyeColor.GRAY, DyeColor.RED),
      new TropicalFish.Variant(TropicalFish.Pattern.BLOCKFISH, DyeColor.RED, DyeColor.WHITE),
      new TropicalFish.Variant(TropicalFish.Pattern.FLOPPER, DyeColor.WHITE, DyeColor.YELLOW),
      new TropicalFish.Variant(TropicalFish.Pattern.KOB, DyeColor.RED, DyeColor.WHITE),
      new TropicalFish.Variant(TropicalFish.Pattern.SUNSTREAK, DyeColor.GRAY, DyeColor.WHITE),
      new TropicalFish.Variant(TropicalFish.Pattern.DASHER, DyeColor.CYAN, DyeColor.YELLOW),
      new TropicalFish.Variant(TropicalFish.Pattern.FLOPPER, DyeColor.YELLOW, DyeColor.YELLOW)
   );
   private boolean isSchool = true;

   private void setPackedVariant(int arg0_mb7ca560c954f451a) {
      this.entityData.set(DATA_ID_TYPE_VARIANT, arg0_mb7ca560c954f451a);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mcd84a4aad55e3dad) {
      return SoundEvents.TROPICAL_FISH_HURT;
   }

   public TropicalFish.Pattern getVariant() {
      return getPattern(this.getPackedVariant());
   }

   public static String getPredefinedName(int arg0_mf9d93919c218329e) {
      return "entity.minecraft.tropical_fish.predefined." + arg0_mf9d93919c218329e;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m18a0b4c4486e213b) {
      super.readAdditionalSaveData(arg0_m18a0b4c4486e213b);
      this.setPackedVariant(arg0_m18a0b4c4486e213b.getInt("Variant"));
   }

   public static boolean checkTropicalFishSpawnRules(
      EntityType<TropicalFish> arg0_meef868126eafcdca,
      LevelAccessor arg1_meef868126eafcdca,
      EntitySpawnReason arg2_meef868126eafcdca,
      BlockPos arg3_meef868126eafcdca,
      RandomSource arg4_meef868126eafcdca
   ) {
      return arg1_meef868126eafcdca.getFluidState(arg3_meef868126eafcdca.below()).is(FluidTags.WATER)
         && arg1_meef868126eafcdca.getBlockState(arg3_meef868126eafcdca.above()).is(Blocks.WATER)
         && (
            arg1_meef868126eafcdca.getBiome(arg3_meef868126eafcdca).is(BiomeTags.ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT)
               || WaterAnimal.checkSurfaceWaterAnimalSpawnRules(
                  arg0_meef868126eafcdca, arg1_meef868126eafcdca, arg2_meef868126eafcdca, arg3_meef868126eafcdca, arg4_meef868126eafcdca
               )
         );
   }

   @Override
   public ItemStack getBucketItemStack() {
      return new ItemStack(Items.TROPICAL_FISH_BUCKET);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.TROPICAL_FISH_DEATH;
   }

   public static TropicalFish.Pattern getPattern(int arg0_mbff20fc88402781e) {
      return TropicalFish.Pattern.byId(arg0_mbff20fc88402781e & 65535);
   }

   public void setVariant(TropicalFish.Pattern arg0_mb20d7956abf64c78) {
      int local2_1_mb20d7956abf64c78 = this.getPackedVariant();
      DyeColor local3_2_mb20d7956abf64c78 = getBaseColor(local2_1_mb20d7956abf64c78);
      DyeColor local4_3_mb20d7956abf64c78 = getPatternColor(local2_1_mb20d7956abf64c78);
      this.setPackedVariant(packVariant(arg0_mb20d7956abf64c78, local3_2_mb20d7956abf64c78, local4_3_mb20d7956abf64c78));
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_me9c96878a5296b2b,
      DifficultyInstance arg1_me9c96878a5296b2b,
      EntitySpawnReason arg2_me9c96878a5296b2b,
      @Nullable SpawnGroupData arg3_me9c96878a5296b2b
   ) {
      arg3_me9c96878a5296b2b = super.finalizeSpawn(arg0_me9c96878a5296b2b, arg1_me9c96878a5296b2b, arg2_me9c96878a5296b2b, arg3_me9c96878a5296b2b);
      RandomSource local5_1_me9c96878a5296b2b = arg0_me9c96878a5296b2b.getRandom();
      TropicalFish.Variant local6_3_me9c96878a5296b2b;
      if (arg3_me9c96878a5296b2b instanceof TropicalFish.TropicalFishGroupData local7_2_me9c96878a5296b2b) {
         local6_3_me9c96878a5296b2b = local7_2_me9c96878a5296b2b.variant;
      } else if (local5_1_me9c96878a5296b2b.nextFloat() < 0.9) {
         local6_3_me9c96878a5296b2b = Util.getRandom(COMMON_VARIANTS, local5_1_me9c96878a5296b2b);
         arg3_me9c96878a5296b2b = new TropicalFish.TropicalFishGroupData(this, local6_3_me9c96878a5296b2b);
      } else {
         this.isSchool = false;
         TropicalFish.Pattern[] local8_7_me9c96878a5296b2b = TropicalFish.Pattern.values();
         DyeColor[] local9_8_me9c96878a5296b2b = DyeColor.values();
         TropicalFish.Pattern local10_9_me9c96878a5296b2b = Util.getRandom(local8_7_me9c96878a5296b2b, local5_1_me9c96878a5296b2b);
         DyeColor local11_10_me9c96878a5296b2b = Util.getRandom(local9_8_me9c96878a5296b2b, local5_1_me9c96878a5296b2b);
         DyeColor local12_11_me9c96878a5296b2b = Util.getRandom(local9_8_me9c96878a5296b2b, local5_1_me9c96878a5296b2b);
         local6_3_me9c96878a5296b2b = new TropicalFish.Variant(local10_9_me9c96878a5296b2b, local11_10_me9c96878a5296b2b, local12_11_me9c96878a5296b2b);
      }

      this.setPackedVariant(local6_3_me9c96878a5296b2b.getPackedId());
      return arg3_me9c96878a5296b2b;
   }

   @Override
   public void loadFromBucketTag(CompoundTag arg0_m9f041ceaba0b0a3c) {
      super.loadFromBucketTag(arg0_m9f041ceaba0b0a3c);
      if (arg0_m9f041ceaba0b0a3c.contains("BucketVariantTag", 3)) {
         this.setPackedVariant(arg0_m9f041ceaba0b0a3c.getInt("BucketVariantTag"));
      }
   }

   public static DyeColor getPatternColor(int arg0_mbbfc532cf88d83e4) {
      return DyeColor.byId(arg0_mbbfc532cf88d83e4 >> 24 & 0xFF);
   }

   static int packVariant(TropicalFish.Pattern arg0_m4718cc910cff2c55, DyeColor arg1_m4718cc910cff2c55, DyeColor arg2_m4718cc910cff2c55) {
      return arg0_m4718cc910cff2c55.getPackedId() & 65535 | (arg1_m4718cc910cff2c55.getId() & 0xFF) << 16 | (arg2_m4718cc910cff2c55.getId() & 0xFF) << 24;
   }

   public DyeColor getPatternColor() {
      return getPatternColor(this.getPackedVariant());
   }

   @Override
   protected SoundEvent getFlopSound() {
      return SoundEvents.TROPICAL_FISH_FLOP;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.TROPICAL_FISH_AMBIENT;
   }

   public static DyeColor getBaseColor(int arg0_m2574a5f875d1f9ac) {
      return DyeColor.byId(arg0_m2574a5f875d1f9ac >> 16 & 0xFF);
   }

   @Override
   public boolean isMaxGroupSizeReached(int arg0_md1e93b8868cfb1c5) {
      return !this.isSchool;
   }

   private int getPackedVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m6084d90b744cc7eb) {
      super.addAdditionalSaveData(arg0_m6084d90b744cc7eb);
      arg0_m6084d90b744cc7eb.putInt("Variant", this.getPackedVariant());
   }

   public DyeColor getBaseColor() {
      return getBaseColor(this.getPackedVariant());
   }

   public TropicalFish(EntityType<? extends TropicalFish> arg0_m2ac86e5fc03ad45d, Level arg1_m2ac86e5fc03ad45d) {
      super(arg0_m2ac86e5fc03ad45d, arg1_m2ac86e5fc03ad45d);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m3b2048ecae60b971) {
      super.defineSynchedData(arg0_m3b2048ecae60b971);
      arg0_m3b2048ecae60b971.define(DATA_ID_TYPE_VARIANT, 0);
   }

   @Override
   public void saveToBucketTag(ItemStack arg0_m6e84a51bb0c8a190) {
      super.saveToBucketTag(arg0_m6e84a51bb0c8a190);
      CustomData.update(
         DataComponents.BUCKET_ENTITY_DATA,
         arg0_m6e84a51bb0c8a190,
         arg0_ma8fd233eb0b758bb -> arg0_ma8fd233eb0b758bb.putInt("BucketVariantTag", this.getPackedVariant())
      );
   }

   public enum Base {
      SMALL(0),
      LARGE(1);

      final int id;

      Base(int arg2_mabec0c07677b4123) {
         this.id = arg2_mabec0c07677b4123;
      }
   }

   public enum Pattern implements StringRepresentable {
      KOB("kob", TropicalFish.Base.SMALL, 0),
      SUNSTREAK("sunstreak", TropicalFish.Base.SMALL, 1),
      SNOOPER("snooper", TropicalFish.Base.SMALL, 2),
      DASHER("dasher", TropicalFish.Base.SMALL, 3),
      BRINELY("brinely", TropicalFish.Base.SMALL, 4),
      SPOTTY("spotty", TropicalFish.Base.SMALL, 5),
      FLOPPER("flopper", TropicalFish.Base.LARGE, 0),
      STRIPEY("stripey", TropicalFish.Base.LARGE, 1),
      GLITTER("glitter", TropicalFish.Base.LARGE, 2),
      BLOCKFISH("blockfish", TropicalFish.Base.LARGE, 3),
      BETTY("betty", TropicalFish.Base.LARGE, 4),
      CLAYFISH("clayfish", TropicalFish.Base.LARGE, 5);

      public static final Codec<TropicalFish.Pattern> CODEC = StringRepresentable.fromEnum(TropicalFish.Pattern::values);
      private static final IntFunction<TropicalFish.Pattern> BY_ID = ByIdMap.sparse(TropicalFish.Pattern::getPackedId, values(), KOB);
      private final String name;
      private final Component displayName;
      private final TropicalFish.Base base;
      private final int packedId;

      Pattern(String arg2_m29c8cc1a93bbddc3, TropicalFish.Base arg3_m29c8cc1a93bbddc3, int arg4_m29c8cc1a93bbddc3) {
         this.name = arg2_m29c8cc1a93bbddc3;
         this.base = arg3_m29c8cc1a93bbddc3;
         this.packedId = arg3_m29c8cc1a93bbddc3.id | arg4_m29c8cc1a93bbddc3 << 8;
         this.displayName = Component.translatable("entity.minecraft.tropical_fish.type." + this.name);
      }

      public static TropicalFish.Pattern byId(int arg0_m1731ca50b43ea5f2) {
         return BY_ID.apply(arg0_m1731ca50b43ea5f2);
      }

      public TropicalFish.Base base() {
         return this.base;
      }

      public int getPackedId() {
         return this.packedId;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public Component displayName() {
         return this.displayName;
      }
   }

   static class TropicalFishGroupData extends AbstractSchoolingFish.SchoolSpawnGroupData {
      final TropicalFish.Variant variant;

      TropicalFishGroupData(TropicalFish var1, TropicalFish.Variant var2) {
         super(var1);
         this.variant = var2;
      }
   }

   public record Variant(TropicalFish.Pattern pattern, DyeColor baseColor, DyeColor patternColor) {
      public static final Codec<TropicalFish.Variant> CODEC = Codec.INT.xmap(TropicalFish.Variant::new, TropicalFish.Variant::getPackedId);

      public int getPackedId() {
         return TropicalFish.packVariant(this.pattern, this.baseColor, this.patternColor);
      }

      public Variant(int arg0_m1f3935f41dad8241) {
         this(
            TropicalFish.getPattern(arg0_m1f3935f41dad8241),
            TropicalFish.getBaseColor(arg0_m1f3935f41dad8241),
            TropicalFish.getPatternColor(arg0_m1f3935f41dad8241)
         );
      }
   }
}
