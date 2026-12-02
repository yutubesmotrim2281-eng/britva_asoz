package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.properties.StructureMode;

public class ServerboundSetStructureBlockPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundSetStructureBlockPacket> STREAM_CODEC = Packet.codec(
      ServerboundSetStructureBlockPacket::write, ServerboundSetStructureBlockPacket::new
   );
   private static final int FLAG_IGNORE_ENTITIES = 1;
   private static final int FLAG_SHOW_AIR = 2;
   private static final int FLAG_SHOW_BOUNDING_BOX = 4;
   private final BlockPos pos;
   private final StructureBlockEntity.UpdateType updateType;
   private final StructureMode mode;
   private final String name;
   private final BlockPos offset;
   private final Vec3i size;
   private final Mirror mirror;
   private final Rotation rotation;
   private final String data;
   private final boolean ignoreEntities;
   private final boolean showAir;
   private final boolean showBoundingBox;
   private final float integrity;
   private final long seed;

   public BlockPos getOffset() {
      return this.offset;
   }

   private void write(FriendlyByteBuf arg0_m855f017d27ceee48) {
      arg0_m855f017d27ceee48.writeBlockPos(this.pos);
      arg0_m855f017d27ceee48.writeEnum(this.updateType);
      arg0_m855f017d27ceee48.writeEnum(this.mode);
      arg0_m855f017d27ceee48.writeUtf(this.name);
      arg0_m855f017d27ceee48.writeByte(this.offset.getX());
      arg0_m855f017d27ceee48.writeByte(this.offset.getY());
      arg0_m855f017d27ceee48.writeByte(this.offset.getZ());
      arg0_m855f017d27ceee48.writeByte(this.size.getX());
      arg0_m855f017d27ceee48.writeByte(this.size.getY());
      arg0_m855f017d27ceee48.writeByte(this.size.getZ());
      arg0_m855f017d27ceee48.writeEnum(this.mirror);
      arg0_m855f017d27ceee48.writeEnum(this.rotation);
      arg0_m855f017d27ceee48.writeUtf(this.data);
      arg0_m855f017d27ceee48.writeFloat(this.integrity);
      arg0_m855f017d27ceee48.writeVarLong(this.seed);
      int local2_1_m855f017d27ceee48 = 0;
      if (this.ignoreEntities) {
         local2_1_m855f017d27ceee48 |= 1;
      }

      if (this.showAir) {
         local2_1_m855f017d27ceee48 |= 2;
      }

      if (this.showBoundingBox) {
         local2_1_m855f017d27ceee48 |= 4;
      }

      arg0_m855f017d27ceee48.writeByte(local2_1_m855f017d27ceee48);
   }

   public Rotation getRotation() {
      return this.rotation;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   private ServerboundSetStructureBlockPacket(FriendlyByteBuf arg0_m02dcd4e8a6036da9) {
      this.pos = arg0_m02dcd4e8a6036da9.readBlockPos();
      this.updateType = arg0_m02dcd4e8a6036da9.readEnum(StructureBlockEntity.UpdateType.class);
      this.mode = arg0_m02dcd4e8a6036da9.readEnum(StructureMode.class);
      this.name = arg0_m02dcd4e8a6036da9.readUtf();
      int local2_1_m02dcd4e8a6036da9 = 48;
      this.offset = new BlockPos(
         Mth.clamp(arg0_m02dcd4e8a6036da9.readByte(), -48, 48),
         Mth.clamp(arg0_m02dcd4e8a6036da9.readByte(), -48, 48),
         Mth.clamp(arg0_m02dcd4e8a6036da9.readByte(), -48, 48)
      );
      int local3_2_m02dcd4e8a6036da9 = 48;
      this.size = new Vec3i(
         Mth.clamp(arg0_m02dcd4e8a6036da9.readByte(), 0, 48),
         Mth.clamp(arg0_m02dcd4e8a6036da9.readByte(), 0, 48),
         Mth.clamp(arg0_m02dcd4e8a6036da9.readByte(), 0, 48)
      );
      this.mirror = arg0_m02dcd4e8a6036da9.readEnum(Mirror.class);
      this.rotation = arg0_m02dcd4e8a6036da9.readEnum(Rotation.class);
      this.data = arg0_m02dcd4e8a6036da9.readUtf(128);
      this.integrity = Mth.clamp(arg0_m02dcd4e8a6036da9.readFloat(), 0.0F, 1.0F);
      this.seed = arg0_m02dcd4e8a6036da9.readVarLong();
      int local4_3_m02dcd4e8a6036da9 = arg0_m02dcd4e8a6036da9.readByte();
      this.ignoreEntities = (local4_3_m02dcd4e8a6036da9 & 1) != 0;
      this.showAir = (local4_3_m02dcd4e8a6036da9 & 2) != 0;
      this.showBoundingBox = (local4_3_m02dcd4e8a6036da9 & 4) != 0;
   }

   public boolean isShowAir() {
      return this.showAir;
   }

   public float getIntegrity() {
      return this.integrity;
   }

   public long getSeed() {
      return this.seed;
   }

   public Mirror getMirror() {
      return this.mirror;
   }

   public void handle(ServerGamePacketListener arg0_m23e1e41b894509b3) {
      arg0_m23e1e41b894509b3.handleSetStructureBlock(this);
   }

   public boolean isShowBoundingBox() {
      return this.showBoundingBox;
   }

   public ServerboundSetStructureBlockPacket(
      BlockPos arg0_m76aa95a931bc2c4a,
      StructureBlockEntity.UpdateType arg1_m76aa95a931bc2c4a,
      StructureMode arg2_m76aa95a931bc2c4a,
      String arg3_m76aa95a931bc2c4a,
      BlockPos arg4_m76aa95a931bc2c4a,
      Vec3i arg5_m76aa95a931bc2c4a,
      Mirror arg6_m76aa95a931bc2c4a,
      Rotation arg7_m76aa95a931bc2c4a,
      String arg8_m76aa95a931bc2c4a,
      boolean arg9_m76aa95a931bc2c4a,
      boolean arg10_m76aa95a931bc2c4a,
      boolean arg11_m76aa95a931bc2c4a,
      float arg12_m76aa95a931bc2c4a,
      long arg13_m76aa95a931bc2c4a
   ) {
      this.pos = arg0_m76aa95a931bc2c4a;
      this.updateType = arg1_m76aa95a931bc2c4a;
      this.mode = arg2_m76aa95a931bc2c4a;
      this.name = arg3_m76aa95a931bc2c4a;
      this.offset = arg4_m76aa95a931bc2c4a;
      this.size = arg5_m76aa95a931bc2c4a;
      this.mirror = arg6_m76aa95a931bc2c4a;
      this.rotation = arg7_m76aa95a931bc2c4a;
      this.data = arg8_m76aa95a931bc2c4a;
      this.ignoreEntities = arg9_m76aa95a931bc2c4a;
      this.showAir = arg10_m76aa95a931bc2c4a;
      this.showBoundingBox = arg11_m76aa95a931bc2c4a;
      this.integrity = arg12_m76aa95a931bc2c4a;
      this.seed = arg13_m76aa95a931bc2c4a;
   }

   public StructureMode getMode() {
      return this.mode;
   }

   public Vec3i getSize() {
      return this.size;
   }

   public boolean isIgnoreEntities() {
      return this.ignoreEntities;
   }

   @Override
   public PacketType<ServerboundSetStructureBlockPacket> type() {
      return GamePacketTypes.SERVERBOUND_SET_STRUCTURE_BLOCK;
   }

   public String getData() {
      return this.data;
   }

   public String getName() {
      return this.name;
   }

   public StructureBlockEntity.UpdateType getUpdateType() {
      return this.updateType;
   }
}
