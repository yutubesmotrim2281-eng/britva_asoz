package net.minecraft.world.entity.vehicle;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class MinecartTNT extends AbstractMinecart {
   private static final byte EVENT_PRIME = 10;
   private static final String TAG_EXPLOSION_POWER = "explosion_power";
   private static final String TAG_EXPLOSION_SPEED_FACTOR = "explosion_speed_factor";
   private static final String TAG_FUSE = "fuse";
   private static final float DEFAULT_EXPLOSION_POWER_BASE = 4.0F;
   private static final float DEFAULT_EXPLOSION_SPEED_FACTOR = 1.0F;
   private int fuse = -1;
   private float explosionPowerBase = 4.0F;
   private float explosionSpeedFactor = 1.0F;

   @Override
   public BlockState getDefaultDisplayBlockState() {
      return Blocks.TNT.defaultBlockState();
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m346b0ed86804a442) {
      super.addAdditionalSaveData(arg0_m346b0ed86804a442);
      arg0_m346b0ed86804a442.putInt("fuse", this.fuse);
      if (this.explosionPowerBase != 4.0F) {
         arg0_m346b0ed86804a442.putFloat("explosion_power", this.explosionPowerBase);
      }

      if (this.explosionSpeedFactor != 1.0F) {
         arg0_m346b0ed86804a442.putFloat("explosion_speed_factor", this.explosionSpeedFactor);
      }
   }

   public boolean isPrimed() {
      return this.fuse > -1;
   }

   @Override
   public boolean causeFallDamage(float arg0_m679d05c2abf423b4, float arg1_m679d05c2abf423b4, DamageSource arg2_m679d05c2abf423b4) {
      if (arg0_m679d05c2abf423b4 >= 3.0F) {
         float local4_1_m679d05c2abf423b4 = arg0_m679d05c2abf423b4 / 10.0F;
         this.explode(local4_1_m679d05c2abf423b4 * local4_1_m679d05c2abf423b4);
      }

      return super.causeFallDamage(arg0_m679d05c2abf423b4, arg1_m679d05c2abf423b4, arg2_m679d05c2abf423b4);
   }

   protected void explode(@Nullable DamageSource arg0_me5ed2b8e6cee3901, double arg1_me5ed2b8e6cee3901) {
      if (this.level() instanceof ServerLevel local4_1_me5ed2b8e6cee3901) {
         double local5_2_me5ed2b8e6cee3901 = Math.min(Math.sqrt(arg1_me5ed2b8e6cee3901), 5.0);
         local4_1_me5ed2b8e6cee3901.explode(
            this,
            arg0_me5ed2b8e6cee3901,
            null,
            this.getX(),
            this.getY(),
            this.getZ(),
            (float)(this.explosionPowerBase + this.explosionSpeedFactor * this.random.nextDouble() * 1.5 * local5_2_me5ed2b8e6cee3901),
            false,
            Level.ExplosionInteraction.TNT
         );
         this.discard();
      }
   }

   public MinecartTNT(EntityType<? extends MinecartTNT> arg0_md85f7798b260719a, Level arg1_md85f7798b260719a) {
      super(arg0_md85f7798b260719a, arg1_md85f7798b260719a);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_me235e4f3766a98e0, DamageSource arg1_me235e4f3766a98e0, float arg2_me235e4f3766a98e0) {
      if (arg1_me235e4f3766a98e0.getDirectEntity() instanceof Projectile local4_1_me235e4f3766a98e0 && local4_1_me235e4f3766a98e0.isOnFire()) {
         DamageSource local5_2_me235e4f3766a98e0 = this.damageSources().explosion(this, arg1_me235e4f3766a98e0.getEntity());
         this.explode(local5_2_me235e4f3766a98e0, local4_1_me235e4f3766a98e0.getDeltaMovement().lengthSqr());
      }

      return super.hurtServer(arg0_me235e4f3766a98e0, arg1_me235e4f3766a98e0, arg2_me235e4f3766a98e0);
   }

   public int getFuse() {
      return this.fuse;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.fuse > 0) {
         this.fuse--;
         this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 0.0, 0.0, 0.0);
      } else if (this.fuse == 0) {
         this.explode(this.getDeltaMovement().horizontalDistanceSqr());
      }

      if (this.horizontalCollision) {
         double local1_3_mf635167a07d8cc7c = this.getDeltaMovement().horizontalDistanceSqr();
         if (local1_3_mf635167a07d8cc7c >= 0.01F) {
            this.explode(local1_3_mf635167a07d8cc7c);
         }
      }
   }

   protected void explode(double arg0_m1c3cfe83bf15318c) {
      this.explode(null, arg0_m1c3cfe83bf15318c);
   }

   @Override
   public float getBlockExplosionResistance(
      Explosion arg0_m914adb5b6a45ed42,
      BlockGetter arg1_m914adb5b6a45ed42,
      BlockPos arg2_m914adb5b6a45ed42,
      BlockState arg3_m914adb5b6a45ed42,
      FluidState arg4_m914adb5b6a45ed42,
      float arg5_m914adb5b6a45ed42
   ) {
      return this.isPrimed()
            && (arg3_m914adb5b6a45ed42.is(BlockTags.RAILS) || arg1_m914adb5b6a45ed42.getBlockState(arg2_m914adb5b6a45ed42.above()).is(BlockTags.RAILS))
         ? 0.0F
         : super.getBlockExplosionResistance(
            arg0_m914adb5b6a45ed42, arg1_m914adb5b6a45ed42, arg2_m914adb5b6a45ed42, arg3_m914adb5b6a45ed42, arg4_m914adb5b6a45ed42, arg5_m914adb5b6a45ed42
         );
   }

   public void primeFuse() {
      this.fuse = 80;
      if (!this.level().isClientSide) {
         this.level().broadcastEntityEvent(this, (byte)10);
         if (!this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.TNT_MINECART);
   }

   @Override
   public boolean shouldBlockExplode(
      Explosion arg0_mdf3ba555c376bb6d,
      BlockGetter arg1_mdf3ba555c376bb6d,
      BlockPos arg2_mdf3ba555c376bb6d,
      BlockState arg3_mdf3ba555c376bb6d,
      float arg4_mdf3ba555c376bb6d
   ) {
      return this.isPrimed()
            && (arg3_mdf3ba555c376bb6d.is(BlockTags.RAILS) || arg1_mdf3ba555c376bb6d.getBlockState(arg2_mdf3ba555c376bb6d.above()).is(BlockTags.RAILS))
         ? false
         : super.shouldBlockExplode(arg0_mdf3ba555c376bb6d, arg1_mdf3ba555c376bb6d, arg2_mdf3ba555c376bb6d, arg3_mdf3ba555c376bb6d, arg4_mdf3ba555c376bb6d);
   }

   @Override
   public void activateMinecart(int arg0_m04e20ad8c9c7b804, int arg1_m04e20ad8c9c7b804, int arg2_m04e20ad8c9c7b804, boolean arg3_m04e20ad8c9c7b804) {
      if (arg3_m04e20ad8c9c7b804 && this.fuse < 0) {
         this.primeFuse();
      }
   }

   private static boolean damageSourceIgnitesTnt(DamageSource arg0_mc0f8c79dc87cc0ba) {
      return arg0_mc0f8c79dc87cc0ba.is(DamageTypeTags.IS_FIRE) || arg0_mc0f8c79dc87cc0ba.is(DamageTypeTags.IS_EXPLOSION);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_mc623ec406b7260f2) {
      super.readAdditionalSaveData(arg0_mc623ec406b7260f2);
      if (arg0_mc623ec406b7260f2.contains("fuse", 99)) {
         this.fuse = arg0_mc623ec406b7260f2.getInt("fuse");
      }

      if (arg0_mc623ec406b7260f2.contains("explosion_power", 99)) {
         this.explosionPowerBase = Mth.clamp(arg0_mc623ec406b7260f2.getFloat("explosion_power"), 0.0F, 128.0F);
      }

      if (arg0_mc623ec406b7260f2.contains("explosion_speed_factor", 99)) {
         this.explosionSpeedFactor = Mth.clamp(arg0_mc623ec406b7260f2.getFloat("explosion_speed_factor"), 0.0F, 128.0F);
      }
   }

   @Override
   public void handleEntityEvent(byte arg0_m685a8d12336d96ef) {
      if (arg0_m685a8d12336d96ef == 10) {
         this.primeFuse();
      } else {
         super.handleEntityEvent(arg0_m685a8d12336d96ef);
      }
   }

   @Override
   protected Item getDropItem() {
      return Items.TNT_MINECART;
   }

   @Override
   boolean shouldSourceDestroy(DamageSource arg0_mdba9344f1b7b3f8d) {
      return damageSourceIgnitesTnt(arg0_mdba9344f1b7b3f8d);
   }

   @Override
   public void destroy(ServerLevel arg0_m17edfcfe9bfd0002, DamageSource arg1_m17edfcfe9bfd0002) {
      double local3_1_m17edfcfe9bfd0002 = this.getDeltaMovement().horizontalDistanceSqr();
      if (!damageSourceIgnitesTnt(arg1_m17edfcfe9bfd0002) && !(local3_1_m17edfcfe9bfd0002 >= 0.01F)) {
         this.destroy(arg0_m17edfcfe9bfd0002, this.getDropItem());
      } else if (this.fuse < 0) {
         this.primeFuse();
         this.fuse = this.random.nextInt(20) + this.random.nextInt(20);
      }
   }
}
