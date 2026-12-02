package net.minecraft.world.entity.boss.enderdragon;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.dimension.end.EndDragonFight;

public class EndCrystal extends Entity {
   private static final EntityDataAccessor<Optional<BlockPos>> DATA_BEAM_TARGET = SynchedEntityData.defineId(
      EndCrystal.class, EntityDataSerializers.OPTIONAL_BLOCK_POS
   );
   private static final EntityDataAccessor<Boolean> DATA_SHOW_BOTTOM = SynchedEntityData.defineId(EndCrystal.class, EntityDataSerializers.BOOLEAN);
   public int time;

   public void setShowBottom(boolean arg0_m7c88f6d2a246a0aa) {
      this.getEntityData().set(DATA_SHOW_BOTTOM, arg0_m7c88f6d2a246a0aa);
   }

   @Override
   public final boolean hurtClient(DamageSource arg0_mecd1f61e957f17ec) {
      return this.isInvulnerableToBase(arg0_mecd1f61e957f17ec) ? false : !(arg0_mecd1f61e957f17ec.getEntity() instanceof EnderDragon);
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.END_CRYSTAL);
   }

   public void setBeamTarget(@Nullable BlockPos arg0_m815effe4b976b025) {
      this.getEntityData().set(DATA_BEAM_TARGET, Optional.ofNullable(arg0_m815effe4b976b025));
   }

   @Override
   public void tick() {
      this.time++;
      this.applyEffectsFromBlocks();
      this.handlePortal();
      if (this.level() instanceof ServerLevel) {
         BlockPos local1_1_m6d3fb02b92ca3c05 = this.blockPosition();
         if (((ServerLevel)this.level()).getDragonFight() != null && this.level().getBlockState(local1_1_m6d3fb02b92ca3c05).isAir()) {
            this.level().setBlockAndUpdate(local1_1_m6d3fb02b92ca3c05, BaseFireBlock.getState(this.level(), local1_1_m6d3fb02b92ca3c05));
         }
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m9a4afb87578d296b) {
      if (this.getBeamTarget() != null) {
         arg0_m9a4afb87578d296b.put("beam_target", NbtUtils.writeBlockPos(this.getBeamTarget()));
      }

      arg0_m9a4afb87578d296b.putBoolean("ShowBottom", this.showsBottom());
   }

   @Override
   public void kill(ServerLevel arg0_m28751bf27373c090) {
      this.onDestroyedBy(arg0_m28751bf27373c090, this.damageSources().generic());
      super.kill(arg0_m28751bf27373c090);
   }

   @Nullable
   public BlockPos getBeamTarget() {
      return this.getEntityData().get(DATA_BEAM_TARGET).orElse(null);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m79f7b0929fe24f91) {
      NbtUtils.readBlockPos(arg0_m79f7b0929fe24f91, "beam_target").ifPresent(this::setBeamTarget);
      if (arg0_m79f7b0929fe24f91.contains("ShowBottom", 1)) {
         this.setShowBottom(arg0_m79f7b0929fe24f91.getBoolean("ShowBottom"));
      }
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_mc3f0cbd00a817cf1) {
      return super.shouldRenderAtSqrDistance(arg0_mc3f0cbd00a817cf1) || this.getBeamTarget() != null;
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m622b122f407cc0c3, DamageSource arg1_m622b122f407cc0c3, float arg2_m622b122f407cc0c3) {
      if (this.isInvulnerableToBase(arg1_m622b122f407cc0c3)) {
         return false;
      }

      if (arg1_m622b122f407cc0c3.getEntity() instanceof EnderDragon) {
         return false;
      }

      if (!this.isRemoved()) {
         this.remove(Entity.RemovalReason.KILLED);
         if (!arg1_m622b122f407cc0c3.is(DamageTypeTags.IS_EXPLOSION)) {
            DamageSource local4_5_m622b122f407cc0c3 = arg1_m622b122f407cc0c3.getEntity() != null
               ? this.damageSources().explosion(this, arg1_m622b122f407cc0c3.getEntity())
               : null;
            arg0_m622b122f407cc0c3.explode(
               this, local4_5_m622b122f407cc0c3, null, this.getX(), this.getY(), this.getZ(), 6.0F, false, Level.ExplosionInteraction.BLOCK
            );
         }

         this.onDestroyedBy(arg0_m622b122f407cc0c3, arg1_m622b122f407cc0c3);
      }

      return true;
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.NONE;
   }

   public EndCrystal(EntityType<? extends EndCrystal> arg0_m6b2b9abfa2110d65, Level arg1_m6b2b9abfa2110d65) {
      super(arg0_m6b2b9abfa2110d65, arg1_m6b2b9abfa2110d65);
      this.blocksBuilding = true;
      this.time = this.random.nextInt(100000);
   }

   public EndCrystal(Level arg0_mf5769792df1f505c, double arg1_mf5769792df1f505c, double arg2_mf5769792df1f505c, double arg3_mf5769792df1f505c) {
      this(EntityType.END_CRYSTAL, arg0_mf5769792df1f505c);
      this.setPos(arg1_mf5769792df1f505c, arg2_mf5769792df1f505c, arg3_mf5769792df1f505c);
   }

   private void onDestroyedBy(ServerLevel arg0_m540fb0538d815e69, DamageSource arg1_m540fb0538d815e69) {
      EndDragonFight local3_1_m540fb0538d815e69 = arg0_m540fb0538d815e69.getDragonFight();
      if (local3_1_m540fb0538d815e69 != null) {
         local3_1_m540fb0538d815e69.onCrystalDestroyed(this, arg1_m540fb0538d815e69);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mf7dde3ab296c8fa7) {
      arg0_mf7dde3ab296c8fa7.define(DATA_BEAM_TARGET, Optional.empty());
      arg0_mf7dde3ab296c8fa7.define(DATA_SHOW_BOTTOM, true);
   }

   @Override
   public boolean isPickable() {
      return true;
   }

   public boolean showsBottom() {
      return this.getEntityData().get(DATA_SHOW_BOTTOM);
   }
}
