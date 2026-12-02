package net.minecraft.network.protocol.game;

import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.NumberFormatTypes;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class ClientboundSetObjectivePacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetObjectivePacket> STREAM_CODEC = Packet.codec(
      ClientboundSetObjectivePacket::write, ClientboundSetObjectivePacket::new
   );
   public static final int METHOD_ADD = 0;
   public static final int METHOD_REMOVE = 1;
   public static final int METHOD_CHANGE = 2;
   private final String objectiveName;
   private final Component displayName;
   private final ObjectiveCriteria.RenderType renderType;
   private final Optional<NumberFormat> numberFormat;
   private final int method;

   public String getObjectiveName() {
      return this.objectiveName;
   }

   public Component getDisplayName() {
      return this.displayName;
   }

   public void handle(ClientGamePacketListener arg0_m88bc0382d8b4ba3a) {
      arg0_m88bc0382d8b4ba3a.handleAddObjective(this);
   }

   public ObjectiveCriteria.RenderType getRenderType() {
      return this.renderType;
   }

   private void write(RegistryFriendlyByteBuf arg0_mc41298b88b6cfe5f) {
      arg0_mc41298b88b6cfe5f.writeUtf(this.objectiveName);
      arg0_mc41298b88b6cfe5f.writeByte(this.method);
      if (this.method == 0 || this.method == 2) {
         ComponentSerialization.TRUSTED_STREAM_CODEC.encode(arg0_mc41298b88b6cfe5f, this.displayName);
         arg0_mc41298b88b6cfe5f.writeEnum(this.renderType);
         NumberFormatTypes.OPTIONAL_STREAM_CODEC.encode(arg0_mc41298b88b6cfe5f, this.numberFormat);
      }
   }

   private ClientboundSetObjectivePacket(RegistryFriendlyByteBuf arg0_m64e3043e1a517825) {
      this.objectiveName = arg0_m64e3043e1a517825.readUtf();
      this.method = arg0_m64e3043e1a517825.readByte();
      if (this.method != 0 && this.method != 2) {
         this.displayName = CommonComponents.EMPTY;
         this.renderType = ObjectiveCriteria.RenderType.INTEGER;
         this.numberFormat = Optional.empty();
      } else {
         this.displayName = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(arg0_m64e3043e1a517825);
         this.renderType = arg0_m64e3043e1a517825.readEnum(ObjectiveCriteria.RenderType.class);
         this.numberFormat = NumberFormatTypes.OPTIONAL_STREAM_CODEC.decode(arg0_m64e3043e1a517825);
      }
   }

   public int getMethod() {
      return this.method;
   }

   public ClientboundSetObjectivePacket(Objective arg0_m0c5503328d2ae5af, int arg1_m0c5503328d2ae5af) {
      this.objectiveName = arg0_m0c5503328d2ae5af.getName();
      this.displayName = arg0_m0c5503328d2ae5af.getDisplayName();
      this.renderType = arg0_m0c5503328d2ae5af.getRenderType();
      this.numberFormat = Optional.ofNullable(arg0_m0c5503328d2ae5af.numberFormat());
      this.method = arg1_m0c5503328d2ae5af;
   }

   public Optional<NumberFormat> getNumberFormat() {
      return this.numberFormat;
   }

   @Override
   public PacketType<ClientboundSetObjectivePacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_OBJECTIVE;
   }
}
