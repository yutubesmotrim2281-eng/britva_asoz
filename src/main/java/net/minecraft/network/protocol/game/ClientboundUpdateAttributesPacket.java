package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class ClientboundUpdateAttributesPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateAttributesPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      ClientboundUpdateAttributesPacket::getEntityId,
      ClientboundUpdateAttributesPacket.AttributeSnapshot.STREAM_CODEC.apply(ByteBufCodecs.list()),
      ClientboundUpdateAttributesPacket::getValues,
      ClientboundUpdateAttributesPacket::new
   );
   private final int entityId;
   private final List<ClientboundUpdateAttributesPacket.AttributeSnapshot> attributes;

   private ClientboundUpdateAttributesPacket(int arg0_mdb7bc39db8946863, List<ClientboundUpdateAttributesPacket.AttributeSnapshot> arg1_mdb7bc39db8946863) {
      this.entityId = arg0_mdb7bc39db8946863;
      this.attributes = arg1_mdb7bc39db8946863;
   }

   @Override
   public PacketType<ClientboundUpdateAttributesPacket> type() {
      return GamePacketTypes.CLIENTBOUND_UPDATE_ATTRIBUTES;
   }

   public ClientboundUpdateAttributesPacket(int arg0_m4f010d5af385f5f9, Collection<AttributeInstance> arg1_m4f010d5af385f5f9) {
      this.entityId = arg0_m4f010d5af385f5f9;
      this.attributes = Lists.newArrayList();

      for (AttributeInstance local4_2_m4f010d5af385f5f9 : arg1_m4f010d5af385f5f9) {
         this.attributes
            .add(
               new ClientboundUpdateAttributesPacket.AttributeSnapshot(
                  local4_2_m4f010d5af385f5f9.getAttribute(), local4_2_m4f010d5af385f5f9.getBaseValue(), local4_2_m4f010d5af385f5f9.getModifiers()
               )
            );
      }
   }

   public int getEntityId() {
      return this.entityId;
   }

   public List<ClientboundUpdateAttributesPacket.AttributeSnapshot> getValues() {
      return this.attributes;
   }

   public void handle(ClientGamePacketListener arg0_m3d63c657563d15f0) {
      arg0_m3d63c657563d15f0.handleUpdateAttributes(this);
   }

   public record AttributeSnapshot(Holder<Attribute> attribute, double base, Collection<AttributeModifier> modifiers) {
      public static final StreamCodec<ByteBuf, AttributeModifier> MODIFIER_STREAM_CODEC = StreamCodec.composite(
         ResourceLocation.STREAM_CODEC,
         AttributeModifier::id,
         ByteBufCodecs.DOUBLE,
         AttributeModifier::amount,
         AttributeModifier.Operation.STREAM_CODEC,
         AttributeModifier::operation,
         AttributeModifier::new
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateAttributesPacket.AttributeSnapshot> STREAM_CODEC = StreamCodec.composite(
         Attribute.STREAM_CODEC,
         ClientboundUpdateAttributesPacket.AttributeSnapshot::attribute,
         ByteBufCodecs.DOUBLE,
         ClientboundUpdateAttributesPacket.AttributeSnapshot::base,
         MODIFIER_STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)),
         ClientboundUpdateAttributesPacket.AttributeSnapshot::modifiers,
         ClientboundUpdateAttributesPacket.AttributeSnapshot::new
      );
   }
}
