package net.minecraft.network.protocol.game;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ServerboundInteractPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundInteractPacket> STREAM_CODEC = Packet.codec(
      ServerboundInteractPacket::write, ServerboundInteractPacket::new
   );
   public final int entityId;
   private final ServerboundInteractPacket.Action action;
   private final boolean usingSecondaryAction;
   static final ServerboundInteractPacket.Action ATTACK_ACTION = new ServerboundInteractPacket.Action() {
      @Override
      public void write(FriendlyByteBuf var1) {
      }

      @Override
      public void dispatch(ServerboundInteractPacket.Handler var1) {
         var1.onAttack();
      }

      @Override
      public ServerboundInteractPacket.ActionType getType() {
         return ServerboundInteractPacket.ActionType.ATTACK;
      }
   };

   public boolean isUsingSecondaryAction() {
      return this.usingSecondaryAction;
   }

   private ServerboundInteractPacket(int arg0_mde8a3b77665640e7, boolean arg1_mde8a3b77665640e7, ServerboundInteractPacket.Action arg2_mde8a3b77665640e7) {
      this.entityId = arg0_mde8a3b77665640e7;
      this.action = arg2_mde8a3b77665640e7;
      this.usingSecondaryAction = arg1_mde8a3b77665640e7;
   }

   public void dispatch(ServerboundInteractPacket.Handler arg0_m5bc52c215f38930f) {
      this.action.dispatch(arg0_m5bc52c215f38930f);
   }

   @Override
   public PacketType<ServerboundInteractPacket> type() {
      return GamePacketTypes.SERVERBOUND_INTERACT;
   }

   public void handle(ServerGamePacketListener arg0_m432fbf62ad3a8c0d) {
      arg0_m432fbf62ad3a8c0d.handleInteract(this);
   }

   private ServerboundInteractPacket(FriendlyByteBuf arg0_m5ef8b4bcc692f5cc) {
      this.entityId = arg0_m5ef8b4bcc692f5cc.readVarInt();
      ServerboundInteractPacket.ActionType local2_1_m5ef8b4bcc692f5cc = arg0_m5ef8b4bcc692f5cc.readEnum(ServerboundInteractPacket.ActionType.class);
      this.action = local2_1_m5ef8b4bcc692f5cc.reader.apply(arg0_m5ef8b4bcc692f5cc);
      this.usingSecondaryAction = arg0_m5ef8b4bcc692f5cc.readBoolean();
   }

   public static ServerboundInteractPacket createInteractionPacket(
      Entity arg0_m3dade5993194000f, boolean arg1_m3dade5993194000f, InteractionHand arg2_m3dade5993194000f, Vec3 arg3_m3dade5993194000f
   ) {
      return new ServerboundInteractPacket(
         arg0_m3dade5993194000f.getId(),
         arg1_m3dade5993194000f,
         new ServerboundInteractPacket.InteractionAtLocationAction(arg2_m3dade5993194000f, arg3_m3dade5993194000f)
      );
   }

   private void write(FriendlyByteBuf arg0_m6f3e2a7665df55ca) {
      arg0_m6f3e2a7665df55ca.writeVarInt(this.entityId);
      arg0_m6f3e2a7665df55ca.writeEnum(this.action.getType());
      this.action.write(arg0_m6f3e2a7665df55ca);
      arg0_m6f3e2a7665df55ca.writeBoolean(this.usingSecondaryAction);
   }

   public static ServerboundInteractPacket createAttackPacket(Entity arg0_m6c1609a9df54e319, boolean arg1_m6c1609a9df54e319) {
      return new ServerboundInteractPacket(arg0_m6c1609a9df54e319.getId(), arg1_m6c1609a9df54e319, ATTACK_ACTION);
   }

   public static ServerboundInteractPacket createInteractionPacket(
      Entity arg0_m5a5c7e43b49678a0, boolean arg1_m5a5c7e43b49678a0, InteractionHand arg2_m5a5c7e43b49678a0
   ) {
      return new ServerboundInteractPacket(
         arg0_m5a5c7e43b49678a0.getId(), arg1_m5a5c7e43b49678a0, new ServerboundInteractPacket.InteractionAction(arg2_m5a5c7e43b49678a0)
      );
   }

   @Nullable
   public Entity getTarget(ServerLevel arg0_mf36c972b1060ab38) {
      return arg0_mf36c972b1060ab38.getEntityOrPart(this.entityId);
   }

   interface Action {
      void dispatch(ServerboundInteractPacket.Handler var1);

      void write(FriendlyByteBuf var1);

      ServerboundInteractPacket.ActionType getType();
   }

   enum ActionType {
      INTERACT(ServerboundInteractPacket.InteractionAction::new),
      ATTACK(var0 -> ServerboundInteractPacket.ATTACK_ACTION),
      INTERACT_AT(ServerboundInteractPacket.InteractionAtLocationAction::new);

      final Function<FriendlyByteBuf, ServerboundInteractPacket.Action> reader;

      ActionType(Function<FriendlyByteBuf, ServerboundInteractPacket.Action> var3) {
         this.reader = var3;
      }
   }

   public interface Handler {
      void onInteraction(InteractionHand var1, Vec3 var2);

      void onInteraction(InteractionHand var1);

      void onAttack();
   }

   static class InteractionAction implements ServerboundInteractPacket.Action {
      private final InteractionHand hand;

      @Override
      public void write(FriendlyByteBuf var1) {
         var1.writeEnum(this.hand);
      }

      @Override
      public void dispatch(ServerboundInteractPacket.Handler var1) {
         var1.onInteraction(this.hand);
      }

      InteractionAction(InteractionHand var1) {
         this.hand = var1;
      }

      private InteractionAction(FriendlyByteBuf var1) {
         this.hand = var1.readEnum(InteractionHand.class);
      }

      @Override
      public ServerboundInteractPacket.ActionType getType() {
         return ServerboundInteractPacket.ActionType.INTERACT;
      }
   }

   static class InteractionAtLocationAction implements ServerboundInteractPacket.Action {
      private final InteractionHand hand;
      private final Vec3 location;

      InteractionAtLocationAction(InteractionHand var1, Vec3 var2) {
         this.hand = var1;
         this.location = var2;
      }

      @Override
      public void dispatch(ServerboundInteractPacket.Handler var1) {
         var1.onInteraction(this.hand, this.location);
      }

      @Override
      public ServerboundInteractPacket.ActionType getType() {
         return ServerboundInteractPacket.ActionType.INTERACT_AT;
      }

      private InteractionAtLocationAction(FriendlyByteBuf var1) {
         this.location = new Vec3(var1.readFloat(), var1.readFloat(), var1.readFloat());
         this.hand = var1.readEnum(InteractionHand.class);
      }

      @Override
      public void write(FriendlyByteBuf var1) {
         var1.writeFloat((float)this.location.x);
         var1.writeFloat((float)this.location.y);
         var1.writeFloat((float)this.location.z);
         var1.writeEnum(this.hand);
      }
   }
}
