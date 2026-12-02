package net.minecraft.world.entity.item;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.portal.TeleportTransition;

public class PrimedTnt extends Entity implements TraceableEntity {
   private static final EntityDataAccessor<Integer> DATA_FUSE_ID = SynchedEntityData.defineId(PrimedTnt.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE_ID = SynchedEntityData.defineId(PrimedTnt.class, EntityDataSerializers.BLOCK_STATE);
   private static final int DEFAULT_FUSE_TIME = 80;
   private static final float DEFAULT_EXPLOSION_POWER = 4.0F;
   private static final String TAG_BLOCK_STATE = "block_state";
   public static final String TAG_FUSE = "fuse";
   private static final String TAG_EXPLOSION_POWER = "explosion_power";
   private static final ExplosionDamageCalculator USED_PORTAL_DAMAGE_CALCULATOR = new ExplosionDamageCalculator() {
      @Override
      public boolean shouldBlockExplode(
         Explosion arg0_m886e7005f20accaf,
         BlockGetter arg1_m886e7005f20accaf,
         BlockPos arg2_m886e7005f20accaf,
         BlockState arg3_m886e7005f20accaf,
         float arg4_m886e7005f20accaf
      ) {
         return arg3_m886e7005f20accaf.is(Blocks.NETHER_PORTAL)
            ? false
            : super.shouldBlockExplode(arg0_m886e7005f20accaf, arg1_m886e7005f20accaf, arg2_m886e7005f20accaf, arg3_m886e7005f20accaf, arg4_m886e7005f20accaf);
      }

      @Override
      public Optional<Float> getBlockExplosionResistance(
         Explosion arg0_m1c55c82a137d47a5,
         BlockGetter arg1_m1c55c82a137d47a5,
         BlockPos arg2_m1c55c82a137d47a5,
         BlockState arg3_m1c55c82a137d47a5,
         FluidState arg4_m1c55c82a137d47a5
      ) {
         return arg3_m1c55c82a137d47a5.is(Blocks.NETHER_PORTAL)
            ? Optional.empty()
            : super.getBlockExplosionResistance(
               arg0_m1c55c82a137d47a5, arg1_m1c55c82a137d47a5, arg2_m1c55c82a137d47a5, arg3_m1c55c82a137d47a5, arg4_m1c55c82a137d47a5
            );
      }
   };
   @Nullable
   private LivingEntity owner;
   private boolean usedPortal;
   private float explosionPower = 4.0F;

   @Nullable
   @Override
   public Entity teleport(TeleportTransition arg0_m59558eb23317d0ae) {
      Entity local2_1_m59558eb23317d0ae = super.teleport(arg0_m59558eb23317d0ae);
      if (local2_1_m59558eb23317d0ae instanceof PrimedTnt local3_2_m59558eb23317d0ae) {
         local3_2_m59558eb23317d0ae.setUsedPortal(true);
      }

      return local2_1_m59558eb23317d0ae;
   }

   @Nullable
   public LivingEntity getOwner() {
      return this.owner;
   }

   public void setBlockState(BlockState arg0_mb4b121f07d139866) {
      this.entityData.set(DATA_BLOCK_STATE_ID, arg0_mb4b121f07d139866);
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m0a4c65b113528961, DamageSource arg1_m0a4c65b113528961, float arg2_m0a4c65b113528961) {
      return false;
   }

   public int getFuse() {
      return this.entityData.get(DATA_FUSE_ID);
   }

   public BlockState getBlockState() {
      return this.entityData.get(DATA_BLOCK_STATE_ID);
   }

   @Override
   protected double getDefaultGravity() {
      return 0.04;
   }

   @Override
   public void tick() {
      this.handlePortal();
      this.applyGravity();
      this.move(MoverType.SELF, this.getDeltaMovement());
      this.applyEffectsFromBlocks();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
      }

      int local1_2_mbc3ce90f031300da = this.getFuse() - 1;
      this.setFuse(local1_2_mbc3ce90f031300da);
      if (local1_2_mbc3ce90f031300da <= 0) {
         this.discard();
         if (!this.level().isClientSide) {
            this.explode();
         }
      } else {
         this.updateInWaterStateAndDoFluidPushing();
         if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 0.0, 0.0, 0.0);
         }
      }
   }

   private void explode() {
      this.level()
         .explode(
            this,
            Explosion.getDefaultDamageSource(this.level(), this),
            this.usedPortal ? USED_PORTAL_DAMAGE_CALCULATOR : null,
            this.getX(),
            this.getY(0.0625),
            this.getZ(),
            this.explosionPower,
            false,
            Level.ExplosionInteraction.TNT
         );
   }

   private void setUsedPortal(boolean arg0_m27a8fb7897bf6f99) {
      this.usedPortal = arg0_m27a8fb7897bf6f99;
   }

   public PrimedTnt(EntityType<? extends PrimedTnt> arg0_m06db050fd7d58847, Level arg1_m06db050fd7d58847) {
      super(arg0_m06db050fd7d58847, arg1_m06db050fd7d58847);
      this.blocksBuilding = true;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m79f259782f508c2f) {
      this.setFuse(arg0_m79f259782f508c2f.getShort("fuse"));
      if (arg0_m79f259782f508c2f.contains("block_state", 10)) {
         this.setBlockState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), arg0_m79f259782f508c2f.getCompound("block_state")));
      }

      if (arg0_m79f259782f508c2f.contains("explosion_power", 99)) {
         this.explosionPower = Mth.clamp(arg0_m79f259782f508c2f.getFloat("explosion_power"), 0.0F, 128.0F);
      }
   }

   @Override
   public boolean isPickable() {
      return !this.isRemoved();
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.NONE;
   }

   @Override
   public void restoreFrom(Entity arg0_m13dc01b0483b78d8) {
      super.restoreFrom(arg0_m13dc01b0483b78d8);
      if (arg0_m13dc01b0483b78d8 instanceof PrimedTnt local2_1_m13dc01b0483b78d8) {
         this.owner = local2_1_m13dc01b0483b78d8.owner;
      }
   }

   public PrimedTnt(
      Level arg0_m1a74603e958e7869,
      double arg1_m1a74603e958e7869,
      double arg2_m1a74603e958e7869,
      double arg3_m1a74603e958e7869,
      @Nullable LivingEntity arg4_m1a74603e958e7869
   ) {
      this(EntityType.TNT, arg0_m1a74603e958e7869);
      this.setPos(arg1_m1a74603e958e7869, arg2_m1a74603e958e7869, arg3_m1a74603e958e7869);
      double local9_1_m1a74603e958e7869 = arg0_m1a74603e958e7869.random.nextDouble() * (float) (Math.PI * 2);
      this.setDeltaMovement(-Math.sin(local9_1_m1a74603e958e7869) * 0.02, 0.2F, -Math.cos(local9_1_m1a74603e958e7869) * 0.02);
      this.setFuse(80);
      this.xo = arg1_m1a74603e958e7869;
      this.yo = arg2_m1a74603e958e7869;
      this.zo = arg3_m1a74603e958e7869;
      this.owner = arg4_m1a74603e958e7869;
   }

   public void setFuse(int arg0_mbcfa9936cd11ff35) {
      this.entityData.set(DATA_FUSE_ID, arg0_mbcfa9936cd11ff35);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mecdd0be0e26ec73e) {
      arg0_mecdd0be0e26ec73e.define(DATA_FUSE_ID, 80);
      arg0_mecdd0be0e26ec73e.define(DATA_BLOCK_STATE_ID, Blocks.TNT.defaultBlockState());
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_mfbab7388a6756941) {
      arg0_mfbab7388a6756941.putShort("fuse", (short)this.getFuse());
      arg0_mfbab7388a6756941.put("block_state", NbtUtils.writeBlockState(this.getBlockState()));
      if (this.explosionPower != 4.0F) {
         arg0_mfbab7388a6756941.putFloat("explosion_power", this.explosionPower);
      }
   }
}
