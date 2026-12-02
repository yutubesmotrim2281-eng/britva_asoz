package net.minecraft.server.level;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundMoveMinecartPacket;
import net.minecraft.network.protocol.game.ClientboundProjectilePowerPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class ServerEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int TOLERANCE_LEVEL_ROTATION = 1;
   private static final double TOLERANCE_LEVEL_POSITION = 7.6293945E-6F;
   public static final int FORCED_POS_UPDATE_PERIOD = 60;
   private static final int FORCED_TELEPORT_PERIOD = 400;
   private final ServerLevel level;
   private final Entity entity;
   private final int updateInterval;
   private final boolean trackDelta;
   private final Consumer<Packet<?>> broadcast;
   private final VecDeltaCodec positionCodec = new VecDeltaCodec();
   private byte lastSentYRot;
   private byte lastSentXRot;
   private byte lastSentYHeadRot;
   private Vec3 lastSentMovement;
   private int tickCount;
   private int teleportDelay;
   private List<Entity> lastPassengers = Collections.emptyList();
   private boolean wasRiding;
   private boolean wasOnGround;
   @Nullable
   private List<SynchedEntityData.DataValue<?>> trackedDataValues;

   private void broadcastAndSend(Packet<?> arg0_mdb54a4a597e149c4) {
      this.broadcast.accept(arg0_mdb54a4a597e149c4);
      if (this.entity instanceof ServerPlayer) {
         ((ServerPlayer)this.entity).connection.send(arg0_mdb54a4a597e149c4);
      }
   }

   public ServerEntity(
      ServerLevel arg0_m57152146b01387ef,
      Entity arg1_m57152146b01387ef,
      int arg2_m57152146b01387ef,
      boolean arg3_m57152146b01387ef,
      Consumer<Packet<?>> arg4_m57152146b01387ef
   ) {
      this.level = arg0_m57152146b01387ef;
      this.broadcast = arg4_m57152146b01387ef;
      this.entity = arg1_m57152146b01387ef;
      this.updateInterval = arg2_m57152146b01387ef;
      this.trackDelta = arg3_m57152146b01387ef;
      this.positionCodec.setBase(arg1_m57152146b01387ef.trackingPosition());
      this.lastSentMovement = arg1_m57152146b01387ef.getDeltaMovement();
      this.lastSentYRot = Mth.packDegrees(arg1_m57152146b01387ef.getYRot());
      this.lastSentXRot = Mth.packDegrees(arg1_m57152146b01387ef.getXRot());
      this.lastSentYHeadRot = Mth.packDegrees(arg1_m57152146b01387ef.getYHeadRot());
      this.wasOnGround = arg1_m57152146b01387ef.onGround();
      this.trackedDataValues = arg1_m57152146b01387ef.getEntityData().getNonDefaultValues();
   }

   private static Stream<Entity> removedPassengers(List<Entity> arg0_m70b2acef22c003db, List<Entity> arg1_m70b2acef22c003db) {
      return arg1_m70b2acef22c003db.stream().filter(arg1_mb353d74f69e5d488 -> !arg0_m70b2acef22c003db.contains(arg1_mb353d74f69e5d488));
   }

   public float getLastSentXRot() {
      return Mth.unpackDegrees(this.lastSentXRot);
   }

   private void sendDirtyEntityData() {
      SynchedEntityData local1_1_m524d29f60ca48a29 = this.entity.getEntityData();
      List<SynchedEntityData.DataValue<?>> local2_2_m524d29f60ca48a29 = local1_1_m524d29f60ca48a29.packDirty();
      if (local2_2_m524d29f60ca48a29 != null) {
         this.trackedDataValues = local1_1_m524d29f60ca48a29.getNonDefaultValues();
         this.broadcastAndSend(new ClientboundSetEntityDataPacket(this.entity.getId(), local2_2_m524d29f60ca48a29));
      }

      if (this.entity instanceof LivingEntity) {
         Set<AttributeInstance> local3_4_m524d29f60ca48a29 = ((LivingEntity)this.entity).getAttributes().getAttributesToSync();
         if (!local3_4_m524d29f60ca48a29.isEmpty()) {
            this.broadcastAndSend(new ClientboundUpdateAttributesPacket(this.entity.getId(), local3_4_m524d29f60ca48a29));
         }

         local3_4_m524d29f60ca48a29.clear();
      }
   }

   public void removePairing(ServerPlayer arg0_m40ea04f094b80a73) {
      this.entity.stopSeenByPlayer(arg0_m40ea04f094b80a73);
      arg0_m40ea04f094b80a73.connection.send(new ClientboundRemoveEntitiesPacket(this.entity.getId()));
   }

   public float getLastSentYRot() {
      return Mth.unpackDegrees(this.lastSentYRot);
   }

   public void sendChanges() {
      List<Entity> local1_1_m6ffece6a06a57ddd = this.entity.getPassengers();
      if (!local1_1_m6ffece6a06a57ddd.equals(this.lastPassengers)) {
         this.broadcast.accept(new ClientboundSetPassengersPacket(this.entity));
         removedPassengers(local1_1_m6ffece6a06a57ddd, this.lastPassengers)
            .forEach(
               arg0_mc98fbebe49f78aca -> {
                  if (arg0_mc98fbebe49f78aca instanceof ServerPlayer local1_1_mc98fbebe49f78aca) {
                     local1_1_mc98fbebe49f78aca.connection
                        .teleport(
                           local1_1_mc98fbebe49f78aca.getX(),
                           local1_1_mc98fbebe49f78aca.getY(),
                           local1_1_mc98fbebe49f78aca.getZ(),
                           local1_1_mc98fbebe49f78aca.getYRot(),
                           local1_1_mc98fbebe49f78aca.getXRot()
                        );
                  }
               }
            );
         this.lastPassengers = local1_1_m6ffece6a06a57ddd;
      }

      if (this.entity instanceof ItemFrame local2_3_m6ffece6a06a57ddd && this.tickCount % 10 == 0) {
         ItemStack local3_4_m6ffece6a06a57ddd = local2_3_m6ffece6a06a57ddd.getItem();
         if (local3_4_m6ffece6a06a57ddd.getItem() instanceof MapItem) {
            MapId local4_5_m6ffece6a06a57ddd = local3_4_m6ffece6a06a57ddd.get(DataComponents.MAP_ID);
            MapItemSavedData local5_6_m6ffece6a06a57ddd = MapItem.getSavedData(local4_5_m6ffece6a06a57ddd, this.level);
            if (local5_6_m6ffece6a06a57ddd != null) {
               for (ServerPlayer local7_8_m6ffece6a06a57ddd : this.level.players()) {
                  local5_6_m6ffece6a06a57ddd.tickCarriedBy(local7_8_m6ffece6a06a57ddd, local3_4_m6ffece6a06a57ddd);
                  Packet<?> local8_9_m6ffece6a06a57ddd = local5_6_m6ffece6a06a57ddd.getUpdatePacket(local4_5_m6ffece6a06a57ddd, local7_8_m6ffece6a06a57ddd);
                  if (local8_9_m6ffece6a06a57ddd != null) {
                     local7_8_m6ffece6a06a57ddd.connection.send(local8_9_m6ffece6a06a57ddd);
                  }
               }
            }
         }

         this.sendDirtyEntityData();
      }

      if (this.tickCount % this.updateInterval == 0 || this.entity.hasImpulse || this.entity.getEntityData().isDirty()) {
         byte local2_14_m6ffece6a06a57ddd = Mth.packDegrees(this.entity.getYRot());
         byte local3_15_m6ffece6a06a57ddd = Mth.packDegrees(this.entity.getXRot());
         boolean local4_19_m6ffece6a06a57ddd = Math.abs(local2_14_m6ffece6a06a57ddd - this.lastSentYRot) >= 1
            || Math.abs(local3_15_m6ffece6a06a57ddd - this.lastSentXRot) >= 1;
         if (this.entity.isPassenger()) {
            if (local4_19_m6ffece6a06a57ddd) {
               this.broadcast
                  .accept(
                     new ClientboundMoveEntityPacket.Rot(this.entity.getId(), local2_14_m6ffece6a06a57ddd, local3_15_m6ffece6a06a57ddd, this.entity.onGround())
                  );
               this.lastSentYRot = local2_14_m6ffece6a06a57ddd;
               this.lastSentXRot = local3_15_m6ffece6a06a57ddd;
            }

            this.positionCodec.setBase(this.entity.trackingPosition());
            this.sendDirtyEntityData();
            this.wasRiding = true;
         } else if (this.entity instanceof AbstractMinecart local5_22_m6ffece6a06a57ddd
            && local5_22_m6ffece6a06a57ddd.getBehavior() instanceof NewMinecartBehavior local6_23_m6ffece6a06a57ddd) {
            this.handleMinecartPosRot(local6_23_m6ffece6a06a57ddd, local2_14_m6ffece6a06a57ddd, local3_15_m6ffece6a06a57ddd, local4_19_m6ffece6a06a57ddd);
         } else {
            this.teleportDelay++;
            Vec3 local5_25_m6ffece6a06a57ddd = this.entity.trackingPosition();
            boolean local6_28_m6ffece6a06a57ddd = this.positionCodec.delta(local5_25_m6ffece6a06a57ddd).lengthSqr() >= 7.6293945E-6F;
            Packet<?> local7_29_m6ffece6a06a57ddd = null;
            boolean local8_33_m6ffece6a06a57ddd = local6_28_m6ffece6a06a57ddd || this.tickCount % 60 == 0;
            boolean local9_34_m6ffece6a06a57ddd = false;
            boolean local10_35_m6ffece6a06a57ddd = false;
            long local11_36_m6ffece6a06a57ddd = this.positionCodec.encodeX(local5_25_m6ffece6a06a57ddd);
            long local13_37_m6ffece6a06a57ddd = this.positionCodec.encodeY(local5_25_m6ffece6a06a57ddd);
            long local15_38_m6ffece6a06a57ddd = this.positionCodec.encodeZ(local5_25_m6ffece6a06a57ddd);
            boolean local17_42_m6ffece6a06a57ddd = local11_36_m6ffece6a06a57ddd < -32768L
               || local11_36_m6ffece6a06a57ddd > 32767L
               || local13_37_m6ffece6a06a57ddd < -32768L
               || local13_37_m6ffece6a06a57ddd > 32767L
               || local15_38_m6ffece6a06a57ddd < -32768L
               || local15_38_m6ffece6a06a57ddd > 32767L;
            if (local17_42_m6ffece6a06a57ddd || this.teleportDelay > 400 || this.wasRiding || this.wasOnGround != this.entity.onGround()) {
               this.wasOnGround = this.entity.onGround();
               this.teleportDelay = 0;
               local7_29_m6ffece6a06a57ddd = ClientboundEntityPositionSyncPacket.of(this.entity);
               local9_34_m6ffece6a06a57ddd = true;
               local10_35_m6ffece6a06a57ddd = true;
            } else if ((!local8_33_m6ffece6a06a57ddd || !local4_19_m6ffece6a06a57ddd) && !(this.entity instanceof AbstractArrow)) {
               if (local8_33_m6ffece6a06a57ddd) {
                  local7_29_m6ffece6a06a57ddd = new ClientboundMoveEntityPacket.Pos(
                     this.entity.getId(),
                     (short)local11_36_m6ffece6a06a57ddd,
                     (short)local13_37_m6ffece6a06a57ddd,
                     (short)local15_38_m6ffece6a06a57ddd,
                     this.entity.onGround()
                  );
                  local9_34_m6ffece6a06a57ddd = true;
               } else if (local4_19_m6ffece6a06a57ddd) {
                  local7_29_m6ffece6a06a57ddd = new ClientboundMoveEntityPacket.Rot(
                     this.entity.getId(), local2_14_m6ffece6a06a57ddd, local3_15_m6ffece6a06a57ddd, this.entity.onGround()
                  );
                  local10_35_m6ffece6a06a57ddd = true;
               }
            } else {
               local7_29_m6ffece6a06a57ddd = new ClientboundMoveEntityPacket.PosRot(
                  this.entity.getId(),
                  (short)local11_36_m6ffece6a06a57ddd,
                  (short)local13_37_m6ffece6a06a57ddd,
                  (short)local15_38_m6ffece6a06a57ddd,
                  local2_14_m6ffece6a06a57ddd,
                  local3_15_m6ffece6a06a57ddd,
                  this.entity.onGround()
               );
               local9_34_m6ffece6a06a57ddd = true;
               local10_35_m6ffece6a06a57ddd = true;
            }

            if (this.entity.hasImpulse || this.trackDelta || this.entity instanceof LivingEntity && ((LivingEntity)this.entity).isFallFlying()) {
               Vec3 local18_50_m6ffece6a06a57ddd = this.entity.getDeltaMovement();
               double local19_51_m6ffece6a06a57ddd = local18_50_m6ffece6a06a57ddd.distanceToSqr(this.lastSentMovement);
               if (local19_51_m6ffece6a06a57ddd > 1.0E-7 || local19_51_m6ffece6a06a57ddd > 0.0 && local18_50_m6ffece6a06a57ddd.lengthSqr() == 0.0) {
                  this.lastSentMovement = local18_50_m6ffece6a06a57ddd;
                  if (this.entity instanceof AbstractHurtingProjectile local21_53_m6ffece6a06a57ddd) {
                     this.broadcast
                        .accept(
                           new ClientboundBundlePacket(
                              List.of(
                                 new ClientboundSetEntityMotionPacket(this.entity.getId(), this.lastSentMovement),
                                 new ClientboundProjectilePowerPacket(local21_53_m6ffece6a06a57ddd.getId(), local21_53_m6ffece6a06a57ddd.accelerationPower)
                              )
                           )
                        );
                  } else {
                     this.broadcast.accept(new ClientboundSetEntityMotionPacket(this.entity.getId(), this.lastSentMovement));
                  }
               }
            }

            if (local7_29_m6ffece6a06a57ddd != null) {
               this.broadcast.accept(local7_29_m6ffece6a06a57ddd);
            }

            this.sendDirtyEntityData();
            if (local9_34_m6ffece6a06a57ddd) {
               this.positionCodec.setBase(local5_25_m6ffece6a06a57ddd);
            }

            if (local10_35_m6ffece6a06a57ddd) {
               this.lastSentYRot = local2_14_m6ffece6a06a57ddd;
               this.lastSentXRot = local3_15_m6ffece6a06a57ddd;
            }

            this.wasRiding = false;
         }

         byte local5_60_m6ffece6a06a57ddd = Mth.packDegrees(this.entity.getYHeadRot());
         if (Math.abs(local5_60_m6ffece6a06a57ddd - this.lastSentYHeadRot) >= 1) {
            this.broadcast.accept(new ClientboundRotateHeadPacket(this.entity, local5_60_m6ffece6a06a57ddd));
            this.lastSentYHeadRot = local5_60_m6ffece6a06a57ddd;
         }

         this.entity.hasImpulse = false;
      }

      this.tickCount++;
      if (this.entity.hurtMarked) {
         this.entity.hurtMarked = false;
         this.broadcastAndSend(new ClientboundSetEntityMotionPacket(this.entity));
      }
   }

   public Vec3 getPositionBase() {
      return this.positionCodec.getBase();
   }

   public float getLastSentYHeadRot() {
      return Mth.unpackDegrees(this.lastSentYHeadRot);
   }

   public void sendPairingData(ServerPlayer arg0_mb2f7e6178609e0fb, Consumer<Packet<ClientGamePacketListener>> arg1_mb2f7e6178609e0fb) {
      if (this.entity.isRemoved()) {
         LOGGER.warn("Fetching packet for removed entity {}", this.entity);
      }

      Packet<ClientGamePacketListener> local3_2_mb2f7e6178609e0fb = this.entity.getAddEntityPacket(this);
      arg1_mb2f7e6178609e0fb.accept(local3_2_mb2f7e6178609e0fb);
      if (this.trackedDataValues != null) {
         arg1_mb2f7e6178609e0fb.accept(new ClientboundSetEntityDataPacket(this.entity.getId(), this.trackedDataValues));
      }

      boolean local4_4_mb2f7e6178609e0fb = this.trackDelta;
      if (this.entity instanceof LivingEntity) {
         Collection<AttributeInstance> local5_5_mb2f7e6178609e0fb = ((LivingEntity)this.entity).getAttributes().getSyncableAttributes();
         if (!local5_5_mb2f7e6178609e0fb.isEmpty()) {
            arg1_mb2f7e6178609e0fb.accept(new ClientboundUpdateAttributesPacket(this.entity.getId(), local5_5_mb2f7e6178609e0fb));
         }

         if (((LivingEntity)this.entity).isFallFlying()) {
            local4_4_mb2f7e6178609e0fb = true;
         }
      }

      if (local4_4_mb2f7e6178609e0fb && !(this.entity instanceof LivingEntity)) {
         arg1_mb2f7e6178609e0fb.accept(new ClientboundSetEntityMotionPacket(this.entity.getId(), this.lastSentMovement));
      }

      if (this.entity instanceof LivingEntity local5_9_mb2f7e6178609e0fb) {
         List<Pair<EquipmentSlot, ItemStack>> local6_10_mb2f7e6178609e0fb = Lists.newArrayList();

         for (EquipmentSlot local8_12_mb2f7e6178609e0fb : EquipmentSlot.VALUES) {
            ItemStack local9_13_mb2f7e6178609e0fb = local5_9_mb2f7e6178609e0fb.getItemBySlot(local8_12_mb2f7e6178609e0fb);
            if (!local9_13_mb2f7e6178609e0fb.isEmpty()) {
               local6_10_mb2f7e6178609e0fb.add(Pair.of(local8_12_mb2f7e6178609e0fb, local9_13_mb2f7e6178609e0fb.copy()));
            }
         }

         if (!local6_10_mb2f7e6178609e0fb.isEmpty()) {
            arg1_mb2f7e6178609e0fb.accept(new ClientboundSetEquipmentPacket(this.entity.getId(), local6_10_mb2f7e6178609e0fb));
         }
      }

      if (!this.entity.getPassengers().isEmpty()) {
         arg1_mb2f7e6178609e0fb.accept(new ClientboundSetPassengersPacket(this.entity));
      }

      if (this.entity.isPassenger()) {
         arg1_mb2f7e6178609e0fb.accept(new ClientboundSetPassengersPacket(this.entity.getVehicle()));
      }

      if (this.entity instanceof Leashable local5_19_mb2f7e6178609e0fb && local5_19_mb2f7e6178609e0fb.isLeashed()) {
         arg1_mb2f7e6178609e0fb.accept(new ClientboundSetEntityLinkPacket(this.entity, local5_19_mb2f7e6178609e0fb.getLeashHolder()));
      }
   }

   private void handleMinecartPosRot(
      NewMinecartBehavior arg0_m54abb291bbe93d2e, byte arg1_m54abb291bbe93d2e, byte arg2_m54abb291bbe93d2e, boolean arg3_m54abb291bbe93d2e
   ) {
      this.sendDirtyEntityData();
      if (arg0_m54abb291bbe93d2e.lerpSteps.isEmpty()) {
         Vec3 local5_1_m54abb291bbe93d2e = this.entity.getDeltaMovement();
         double local6_2_m54abb291bbe93d2e = local5_1_m54abb291bbe93d2e.distanceToSqr(this.lastSentMovement);
         Vec3 local8_3_m54abb291bbe93d2e = this.entity.trackingPosition();
         boolean local9_6_m54abb291bbe93d2e = this.positionCodec.delta(local8_3_m54abb291bbe93d2e).lengthSqr() >= 7.6293945E-6F;
         boolean local10_10_m54abb291bbe93d2e = local9_6_m54abb291bbe93d2e || this.tickCount % 60 == 0;
         if (local10_10_m54abb291bbe93d2e || arg3_m54abb291bbe93d2e || local6_2_m54abb291bbe93d2e > 1.0E-7) {
            this.broadcast
               .accept(
                  new ClientboundMoveMinecartPacket(
                     this.entity.getId(),
                     List.of(
                        new NewMinecartBehavior.MinecartStep(
                           this.entity.position(), this.entity.getDeltaMovement(), this.entity.getYRot(), this.entity.getXRot(), 1.0F
                        )
                     )
                  )
               );
         }
      } else {
         this.broadcast.accept(new ClientboundMoveMinecartPacket(this.entity.getId(), List.copyOf(arg0_m54abb291bbe93d2e.lerpSteps)));
         arg0_m54abb291bbe93d2e.lerpSteps.clear();
      }

      this.lastSentYRot = arg1_m54abb291bbe93d2e;
      this.lastSentXRot = arg2_m54abb291bbe93d2e;
      this.positionCodec.setBase(this.entity.position());
   }

   public void addPairing(ServerPlayer arg0_mfcec67ebadec7820) {
      List<Packet<? super ClientGamePacketListener>> local2_1_mfcec67ebadec7820 = new ArrayList<>();
      this.sendPairingData(arg0_mfcec67ebadec7820, local2_1_mfcec67ebadec7820::add);
      arg0_mfcec67ebadec7820.connection.send(new ClientboundBundlePacket(local2_1_mfcec67ebadec7820));
      this.entity.startSeenByPlayer(arg0_mfcec67ebadec7820);
   }

   public Vec3 getLastSentMovement() {
      return this.lastSentMovement;
   }
}
