package net.minecraft.world.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;

public class Marker extends Entity {
   private static final String DATA_TAG = "data";
   private CompoundTag data = new CompoundTag();

   @Override
   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }

   @Override
   public void tick() {
   }

   @Override
   public boolean isIgnoringBlockTriggers() {
      return true;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m2cde0093d41f8d0a) {
      this.data = arg0_m2cde0093d41f8d0a.getCompound("data");
   }

   @Override
   protected void addPassenger(Entity arg0_md4008c7a39453844) {
      throw new IllegalStateException("Should never addPassenger without checking couldAcceptPassenger()");
   }

   public Marker(EntityType<?> arg0_m5c2a92f661228ac2, Level arg1_m5c2a92f661228ac2) {
      super(arg0_m5c2a92f661228ac2, arg1_m5c2a92f661228ac2);
      this.noPhysics = true;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_md46ed37ecbe566f3) {
      arg0_md46ed37ecbe566f3.put("data", this.data.copy());
   }

   @Override
   protected boolean couldAcceptPassenger() {
      return false;
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_mf5fcc10e661268cd) {
      throw new IllegalStateException("Markers should never be sent");
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m2c4a7a03555eac0e, DamageSource arg1_m2c4a7a03555eac0e, float arg2_m2c4a7a03555eac0e) {
      return false;
   }

   @Override
   protected boolean canAddPassenger(Entity arg0_m4a1ed21fda269d5c) {
      return false;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_meeb648571a53b5f6) {
   }
}
