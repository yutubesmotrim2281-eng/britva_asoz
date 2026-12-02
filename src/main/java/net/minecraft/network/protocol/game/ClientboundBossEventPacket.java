package net.minecraft.network.protocol.game;

import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.BossEvent;

public class ClientboundBossEventPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundBossEventPacket> STREAM_CODEC = Packet.codec(
      ClientboundBossEventPacket::write, ClientboundBossEventPacket::new
   );
   private static final int FLAG_DARKEN = 1;
   private static final int FLAG_MUSIC = 2;
   private static final int FLAG_FOG = 4;
   private final UUID id;
   private final ClientboundBossEventPacket.Operation operation;
   static final ClientboundBossEventPacket.Operation REMOVE_OPERATION = new ClientboundBossEventPacket.Operation() {
      @Override
      public void dispatch(UUID var1, ClientboundBossEventPacket.Handler var2) {
         var2.remove(var1);
      }

      @Override
      public void write(RegistryFriendlyByteBuf var1) {
      }

      @Override
      public ClientboundBossEventPacket.OperationType getType() {
         return ClientboundBossEventPacket.OperationType.REMOVE;
      }
   };

   public Component getName() {
      if (this.operation instanceof ClientboundBossEventPacket.AddOperation local1_1_m34b7e63c91c9a354) {
         return local1_1_m34b7e63c91c9a354.getName();
      } else {
         return this.operation instanceof ClientboundBossEventPacket.UpdateNameOperation local1_3_m34b7e63c91c9a354 ? local1_3_m34b7e63c91c9a354.name() : null;
      }
   }

   private ClientboundBossEventPacket(RegistryFriendlyByteBuf arg0_m18c9b0575e2c8c9e) {
      this.id = arg0_m18c9b0575e2c8c9e.readUUID();
      ClientboundBossEventPacket.OperationType local2_1_m18c9b0575e2c8c9e = arg0_m18c9b0575e2c8c9e.readEnum(ClientboundBossEventPacket.OperationType.class);
      this.operation = local2_1_m18c9b0575e2c8c9e.reader.decode(arg0_m18c9b0575e2c8c9e);
   }

   private void write(RegistryFriendlyByteBuf arg0_m7b641768f9674fd3) {
      arg0_m7b641768f9674fd3.writeUUID(this.id);
      arg0_m7b641768f9674fd3.writeEnum(this.operation.getType());
      this.operation.write(arg0_m7b641768f9674fd3);
   }

   public void handle(ClientGamePacketListener arg0_m3ccf2d51314cf590) {
      arg0_m3ccf2d51314cf590.handleBossUpdate(this);
   }

   public static ClientboundBossEventPacket createAddPacket(BossEvent arg0_m9968872574079474) {
      return new ClientboundBossEventPacket(arg0_m9968872574079474.getId(), new ClientboundBossEventPacket.AddOperation(arg0_m9968872574079474));
   }

   public ClientboundBossEventPacket.OperationType getOperation() {
      return this.operation.getType();
   }

   public static ClientboundBossEventPacket createUpdateStylePacket(BossEvent arg0_m8bd8f046c33df3fe) {
      return new ClientboundBossEventPacket(
         arg0_m8bd8f046c33df3fe.getId(),
         new ClientboundBossEventPacket.UpdateStyleOperation(arg0_m8bd8f046c33df3fe.getColor(), arg0_m8bd8f046c33df3fe.getOverlay())
      );
   }

   public static ClientboundBossEventPacket createUpdateNamePacket(BossEvent arg0_m3c2e229822183ffe) {
      return new ClientboundBossEventPacket(
         arg0_m3c2e229822183ffe.getId(), new ClientboundBossEventPacket.UpdateNameOperation(arg0_m3c2e229822183ffe.getName())
      );
   }

   public UUID getUniqueId() {
      return this.id;
   }

   public void dispatch(ClientboundBossEventPacket.Handler arg0_m295d805a105bf4e6) {
      this.operation.dispatch(this.id, arg0_m295d805a105bf4e6);
   }

   public static ClientboundBossEventPacket createRemovePacket(UUID arg0_m8a739db9337cdf13) {
      return new ClientboundBossEventPacket(arg0_m8a739db9337cdf13, REMOVE_OPERATION);
   }

   private ClientboundBossEventPacket(UUID arg0_m98aeea5f440d8e41, ClientboundBossEventPacket.Operation arg1_m98aeea5f440d8e41) {
      this.id = arg0_m98aeea5f440d8e41;
      this.operation = arg1_m98aeea5f440d8e41;
   }

   @Override
   public PacketType<ClientboundBossEventPacket> type() {
      return GamePacketTypes.CLIENTBOUND_BOSS_EVENT;
   }

   static int encodeProperties(boolean arg0_mdcc21f668c74c44f, boolean arg1_mdcc21f668c74c44f, boolean arg2_mdcc21f668c74c44f) {
      int local3_1_mdcc21f668c74c44f = 0;
      if (arg0_mdcc21f668c74c44f) {
         local3_1_mdcc21f668c74c44f |= 1;
      }

      if (arg1_mdcc21f668c74c44f) {
         local3_1_mdcc21f668c74c44f |= 2;
      }

      if (arg2_mdcc21f668c74c44f) {
         local3_1_mdcc21f668c74c44f |= 4;
      }

      return local3_1_mdcc21f668c74c44f;
   }

   public static ClientboundBossEventPacket createUpdatePropertiesPacket(BossEvent arg0_mbd10e1e63a2aeb08) {
      return new ClientboundBossEventPacket(
         arg0_mbd10e1e63a2aeb08.getId(),
         new ClientboundBossEventPacket.UpdatePropertiesOperation(
            arg0_mbd10e1e63a2aeb08.shouldDarkenScreen(), arg0_mbd10e1e63a2aeb08.shouldPlayBossMusic(), arg0_mbd10e1e63a2aeb08.shouldCreateWorldFog()
         )
      );
   }

   public static ClientboundBossEventPacket createUpdateProgressPacket(BossEvent arg0_m748de2f8fbc90902) {
      return new ClientboundBossEventPacket(
         arg0_m748de2f8fbc90902.getId(), new ClientboundBossEventPacket.UpdateProgressOperation(arg0_m748de2f8fbc90902.getProgress())
      );
   }

   static class AddOperation implements ClientboundBossEventPacket.Operation {
      private final Component name;
      private final float progress;
      private final BossEvent.BossBarColor color;
      private final BossEvent.BossBarOverlay overlay;
      private final boolean darkenScreen;
      private final boolean playMusic;
      private final boolean createWorldFog;

      @Override
      public void write(RegistryFriendlyByteBuf arg0_m3345ab61f494cba3) {
         ComponentSerialization.TRUSTED_STREAM_CODEC.encode(arg0_m3345ab61f494cba3, this.name);
         arg0_m3345ab61f494cba3.writeFloat(this.progress);
         arg0_m3345ab61f494cba3.writeEnum(this.color);
         arg0_m3345ab61f494cba3.writeEnum(this.overlay);
         arg0_m3345ab61f494cba3.writeByte(ClientboundBossEventPacket.encodeProperties(this.darkenScreen, this.playMusic, this.createWorldFog));
      }

      @Override
      public void dispatch(UUID arg0_m6a678a6bc4cec256, ClientboundBossEventPacket.Handler arg1_m6a678a6bc4cec256) {
         arg1_m6a678a6bc4cec256.add(
            arg0_m6a678a6bc4cec256, this.name, this.progress, this.color, this.overlay, this.darkenScreen, this.playMusic, this.createWorldFog
         );
      }

      public Component getName() {
         return this.name;
      }

      @Override
      public ClientboundBossEventPacket.OperationType getType() {
         return ClientboundBossEventPacket.OperationType.ADD;
      }

      AddOperation(BossEvent arg0_m25d33013c761bf66) {
         this.name = arg0_m25d33013c761bf66.getName();
         this.progress = arg0_m25d33013c761bf66.getProgress();
         this.color = arg0_m25d33013c761bf66.getColor();
         this.overlay = arg0_m25d33013c761bf66.getOverlay();
         this.darkenScreen = arg0_m25d33013c761bf66.shouldDarkenScreen();
         this.playMusic = arg0_m25d33013c761bf66.shouldPlayBossMusic();
         this.createWorldFog = arg0_m25d33013c761bf66.shouldCreateWorldFog();
      }

      private AddOperation(RegistryFriendlyByteBuf arg0_mf00f16d86d470f60) {
         this.name = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(arg0_mf00f16d86d470f60);
         this.progress = arg0_mf00f16d86d470f60.readFloat();
         this.color = arg0_mf00f16d86d470f60.readEnum(BossEvent.BossBarColor.class);
         this.overlay = arg0_mf00f16d86d470f60.readEnum(BossEvent.BossBarOverlay.class);
         int local2_1_mf00f16d86d470f60 = arg0_mf00f16d86d470f60.readUnsignedByte();
         this.darkenScreen = (local2_1_mf00f16d86d470f60 & 1) > 0;
         this.playMusic = (local2_1_mf00f16d86d470f60 & 2) > 0;
         this.createWorldFog = (local2_1_mf00f16d86d470f60 & 4) > 0;
      }
   }

   public interface Handler {
      default void remove(UUID arg0_m7634e4b5195217fb) {
      }

      default void updateProgress(UUID arg0_m786ea19004c711f9, float arg1_m786ea19004c711f9) {
      }

      default void updateStyle(UUID arg0_ma148518de656a5a6, BossEvent.BossBarColor arg1_ma148518de656a5a6, BossEvent.BossBarOverlay arg2_ma148518de656a5a6) {
      }

      default void add(
         UUID arg0_m345d44c3aa9dbd81,
         Component arg1_m345d44c3aa9dbd81,
         float arg2_m345d44c3aa9dbd81,
         BossEvent.BossBarColor arg3_m345d44c3aa9dbd81,
         BossEvent.BossBarOverlay arg4_m345d44c3aa9dbd81,
         boolean arg5_m345d44c3aa9dbd81,
         boolean arg6_m345d44c3aa9dbd81,
         boolean arg7_m345d44c3aa9dbd81
      ) {
      }

      default void updateName(UUID arg0_me2bec7632e18bf8a, Component arg1_me2bec7632e18bf8a) {
      }

      default void updateProperties(UUID arg0_m3009c7c10824122d, boolean arg1_m3009c7c10824122d, boolean arg2_m3009c7c10824122d, boolean arg3_m3009c7c10824122d) {
      }
   }

   public interface Operation {
      void dispatch(UUID var1, ClientboundBossEventPacket.Handler var2);

      ClientboundBossEventPacket.OperationType getType();

      void write(RegistryFriendlyByteBuf var1);
   }

   public enum OperationType {
      ADD(ClientboundBossEventPacket.AddOperation::new),
      REMOVE(var0 -> ClientboundBossEventPacket.REMOVE_OPERATION),
      UPDATE_PROGRESS(ClientboundBossEventPacket.UpdateProgressOperation::new),
      UPDATE_NAME(ClientboundBossEventPacket.UpdateNameOperation::new),
      UPDATE_STYLE(ClientboundBossEventPacket.UpdateStyleOperation::new),
      UPDATE_PROPERTIES(ClientboundBossEventPacket.UpdatePropertiesOperation::new);

      final StreamDecoder<RegistryFriendlyByteBuf, ClientboundBossEventPacket.Operation> reader;

      OperationType(StreamDecoder<RegistryFriendlyByteBuf, ClientboundBossEventPacket.Operation> var3) {
         this.reader = var3;
      }
   }

   record UpdateNameOperation(Component name) implements ClientboundBossEventPacket.Operation {
      @Override
      public void dispatch(UUID var1, ClientboundBossEventPacket.Handler var2) {
         var2.updateName(var1, this.name);
      }

      private UpdateNameOperation(RegistryFriendlyByteBuf var1) {
         this(ComponentSerialization.TRUSTED_STREAM_CODEC.decode(var1));
      }

      @Override
      public void write(RegistryFriendlyByteBuf var1) {
         ComponentSerialization.TRUSTED_STREAM_CODEC.encode(var1, this.name);
      }

      @Override
      public ClientboundBossEventPacket.OperationType getType() {
         return ClientboundBossEventPacket.OperationType.UPDATE_NAME;
      }
   }

   record UpdateProgressOperation(float progress) implements ClientboundBossEventPacket.Operation {
      @Override
      public ClientboundBossEventPacket.OperationType getType() {
         return ClientboundBossEventPacket.OperationType.UPDATE_PROGRESS;
      }

      @Override
      public void write(RegistryFriendlyByteBuf arg0_m4bcff1d4f0df2fd3) {
         arg0_m4bcff1d4f0df2fd3.writeFloat(this.progress);
      }

      private UpdateProgressOperation(RegistryFriendlyByteBuf arg0_m0baca559b14cfe2b) {
         this(arg0_m0baca559b14cfe2b.readFloat());
      }

      @Override
      public void dispatch(UUID arg0_me9e7552b6ffcc779, ClientboundBossEventPacket.Handler arg1_me9e7552b6ffcc779) {
         arg1_me9e7552b6ffcc779.updateProgress(arg0_me9e7552b6ffcc779, this.progress);
      }
   }

   static class UpdatePropertiesOperation implements ClientboundBossEventPacket.Operation {
      private final boolean darkenScreen;
      private final boolean playMusic;
      private final boolean createWorldFog;

      @Override
      public void dispatch(UUID arg0_m982ecd5d27f4e233, ClientboundBossEventPacket.Handler arg1_m982ecd5d27f4e233) {
         arg1_m982ecd5d27f4e233.updateProperties(arg0_m982ecd5d27f4e233, this.darkenScreen, this.playMusic, this.createWorldFog);
      }

      UpdatePropertiesOperation(boolean arg0_me9abc23cac3cddd4, boolean arg1_me9abc23cac3cddd4, boolean arg2_me9abc23cac3cddd4) {
         this.darkenScreen = arg0_me9abc23cac3cddd4;
         this.playMusic = arg1_me9abc23cac3cddd4;
         this.createWorldFog = arg2_me9abc23cac3cddd4;
      }

      @Override
      public ClientboundBossEventPacket.OperationType getType() {
         return ClientboundBossEventPacket.OperationType.UPDATE_PROPERTIES;
      }

      @Override
      public void write(RegistryFriendlyByteBuf arg0_m5c317baa5cfe66df) {
         arg0_m5c317baa5cfe66df.writeByte(ClientboundBossEventPacket.encodeProperties(this.darkenScreen, this.playMusic, this.createWorldFog));
      }

      private UpdatePropertiesOperation(RegistryFriendlyByteBuf arg0_m3578ef1cb200ce8b) {
         int local2_1_m3578ef1cb200ce8b = arg0_m3578ef1cb200ce8b.readUnsignedByte();
         this.darkenScreen = (local2_1_m3578ef1cb200ce8b & 1) > 0;
         this.playMusic = (local2_1_m3578ef1cb200ce8b & 2) > 0;
         this.createWorldFog = (local2_1_m3578ef1cb200ce8b & 4) > 0;
      }
   }

   static class UpdateStyleOperation implements ClientboundBossEventPacket.Operation {
      private final BossEvent.BossBarColor color;
      private final BossEvent.BossBarOverlay overlay;

      private UpdateStyleOperation(RegistryFriendlyByteBuf var1) {
         this.color = var1.readEnum(BossEvent.BossBarColor.class);
         this.overlay = var1.readEnum(BossEvent.BossBarOverlay.class);
      }

      @Override
      public void write(RegistryFriendlyByteBuf var1) {
         var1.writeEnum(this.color);
         var1.writeEnum(this.overlay);
      }

      @Override
      public void dispatch(UUID var1, ClientboundBossEventPacket.Handler var2) {
         var2.updateStyle(var1, this.color, this.overlay);
      }

      UpdateStyleOperation(BossEvent.BossBarColor var1, BossEvent.BossBarOverlay var2) {
         this.color = var1;
         this.overlay = var2;
      }

      @Override
      public ClientboundBossEventPacket.OperationType getType() {
         return ClientboundBossEventPacket.OperationType.UPDATE_STYLE;
      }
   }
}
