package net.minecraft.network.protocol.game;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public record CommonPlayerSpawnInfo(
   Holder<DimensionType> dimensionType,
   ResourceKey<Level> dimension,
   long seed,
   GameType gameType,
   @Nullable GameType previousGameType,
   boolean isDebug,
   boolean isFlat,
   Optional<GlobalPos> lastDeathLocation,
   int portalCooldown,
   int seaLevel
) {
   public void write(RegistryFriendlyByteBuf arg0_me1dc650266fe1c8e) {
      DimensionType.STREAM_CODEC.encode(arg0_me1dc650266fe1c8e, this.dimensionType);
      arg0_me1dc650266fe1c8e.writeResourceKey(this.dimension);
      arg0_me1dc650266fe1c8e.writeLong(this.seed);
      arg0_me1dc650266fe1c8e.writeByte(this.gameType.getId());
      arg0_me1dc650266fe1c8e.writeByte(GameType.getNullableId(this.previousGameType));
      arg0_me1dc650266fe1c8e.writeBoolean(this.isDebug);
      arg0_me1dc650266fe1c8e.writeBoolean(this.isFlat);
      arg0_me1dc650266fe1c8e.writeOptional(this.lastDeathLocation, FriendlyByteBuf::writeGlobalPos);
      arg0_me1dc650266fe1c8e.writeVarInt(this.portalCooldown);
      arg0_me1dc650266fe1c8e.writeVarInt(this.seaLevel);
   }

   public CommonPlayerSpawnInfo(RegistryFriendlyByteBuf arg0_md4cb03a7705fc5a8) {
      this(
         DimensionType.STREAM_CODEC.decode(arg0_md4cb03a7705fc5a8),
         arg0_md4cb03a7705fc5a8.readResourceKey(Registries.DIMENSION),
         arg0_md4cb03a7705fc5a8.readLong(),
         GameType.byId(arg0_md4cb03a7705fc5a8.readByte()),
         GameType.byNullableId(arg0_md4cb03a7705fc5a8.readByte()),
         arg0_md4cb03a7705fc5a8.readBoolean(),
         arg0_md4cb03a7705fc5a8.readBoolean(),
         arg0_md4cb03a7705fc5a8.readOptional(FriendlyByteBuf::readGlobalPos),
         arg0_md4cb03a7705fc5a8.readVarInt(),
         arg0_md4cb03a7705fc5a8.readVarInt()
      );
   }
}
