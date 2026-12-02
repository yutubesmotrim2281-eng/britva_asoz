package net.minecraft.world.entity.boss;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.item.ItemStack;

public class EnderDragonPart extends Entity {
   public final EnderDragon parentMob;
   public final String name;
   private final EntityDimensions size;

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m1935b4797f150da3) {
   }

   @Override
   public boolean is(Entity arg0_md6a00a5374da371e) {
      return this == arg0_md6a00a5374da371e || this.parentMob == arg0_md6a00a5374da371e;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m6aff05f0724780f2) {
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }

   public EnderDragonPart(EnderDragon arg0_m64e58947f908b3f7, String arg1_m64e58947f908b3f7, float arg2_m64e58947f908b3f7, float arg3_m64e58947f908b3f7) {
      super(arg0_m64e58947f908b3f7.getType(), arg0_m64e58947f908b3f7.level());
      this.size = EntityDimensions.scalable(arg2_m64e58947f908b3f7, arg3_m64e58947f908b3f7);
      this.refreshDimensions();
      this.parentMob = arg0_m64e58947f908b3f7;
      this.name = arg1_m64e58947f908b3f7;
   }

   @Override
   public EntityDimensions getDimensions(Pose arg0_mc2bd702a7ff27561) {
      return this.size;
   }

   @Nullable
   @Override
   public ItemStack getPickResult() {
      return this.parentMob.getPickResult();
   }

   @Override
   public boolean isPickable() {
      return true;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m900329b1dcf8f1e4) {
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m45f3cacba363fdae, DamageSource arg1_m45f3cacba363fdae, float arg2_m45f3cacba363fdae) {
      return this.isInvulnerableToBase(arg1_m45f3cacba363fdae)
         ? false
         : this.parentMob.hurt(arg0_m45f3cacba363fdae, this, arg1_m45f3cacba363fdae, arg2_m45f3cacba363fdae);
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_me7fc656317267a6d) {
      throw new UnsupportedOperationException();
   }
}
