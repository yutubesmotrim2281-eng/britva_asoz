package net.minecraft.world.entity.ai.village.poi;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.util.VisibleForDebug;

public class PoiRecord {
   private final BlockPos pos;
   private final Holder<PoiType> poiType;
   private int freeTickets;
   private final Runnable setDirty;

   @Override
   public boolean equals(Object arg0_m63da84b78f1b2691) {
      if (this == arg0_m63da84b78f1b2691) {
         return true;
      } else {
         return arg0_m63da84b78f1b2691 != null && this.getClass() == arg0_m63da84b78f1b2691.getClass()
            ? Objects.equals(this.pos, ((PoiRecord)arg0_m63da84b78f1b2691).pos)
            : false;
      }
   }

   @Deprecated
   @net.minecraft.util.VisibleForDebug
   public int getFreeTickets() {
      return this.freeTickets;
   }

   public boolean hasSpace() {
      return this.freeTickets > 0;
   }

   PoiRecord(BlockPos arg0_m4f0dd811da25cb3d, Holder<PoiType> arg1_m4f0dd811da25cb3d, int arg2_m4f0dd811da25cb3d, Runnable arg3_m4f0dd811da25cb3d) {
      this.pos = arg0_m4f0dd811da25cb3d.immutable();
      this.poiType = arg1_m4f0dd811da25cb3d;
      this.freeTickets = arg2_m4f0dd811da25cb3d;
      this.setDirty = arg3_m4f0dd811da25cb3d;
   }

   @Override
   public int hashCode() {
      return this.pos.hashCode();
   }

   public Holder<PoiType> getPoiType() {
      return this.poiType;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   protected boolean acquireTicket() {
      if (this.freeTickets <= 0) {
         return false;
      }

      this.freeTickets--;
      this.setDirty.run();
      return true;
   }

   public PoiRecord(BlockPos arg0_m34079ef7e023204b, Holder<PoiType> arg1_m34079ef7e023204b, Runnable arg2_m34079ef7e023204b) {
      this(arg0_m34079ef7e023204b, arg1_m34079ef7e023204b, arg1_m34079ef7e023204b.value().maxTickets(), arg2_m34079ef7e023204b);
   }

   public boolean isOccupied() {
      return this.freeTickets != this.poiType.value().maxTickets();
   }

   public PoiRecord.Packed pack() {
      return new PoiRecord.Packed(this.pos, this.poiType, this.freeTickets);
   }

   protected boolean releaseTicket() {
      if (this.freeTickets >= this.poiType.value().maxTickets()) {
         return false;
      }

      this.freeTickets++;
      this.setDirty.run();
      return true;
   }

   public record Packed(BlockPos pos, Holder<PoiType> poiType, int freeTickets) {
      public static final Codec<PoiRecord.Packed> CODEC = RecordCodecBuilder.create(
         arg0_m15135d958c4dfd9d -> arg0_m15135d958c4dfd9d.group(
               BlockPos.CODEC.fieldOf("pos").forGetter(PoiRecord.Packed::pos),
               RegistryFixedCodec.create(Registries.POINT_OF_INTEREST_TYPE).fieldOf("type").forGetter(PoiRecord.Packed::poiType),
               Codec.INT.fieldOf("free_tickets").orElse(0).forGetter(PoiRecord.Packed::freeTickets)
            )
            .apply(arg0_m15135d958c4dfd9d, PoiRecord.Packed::new)
      );

      public PoiRecord unpack(Runnable arg0_m8f52fcfab0c2c0ce) {
         return new PoiRecord(this.pos, this.poiType, this.freeTickets, arg0_m8f52fcfab0c2c0ce);
      }
   }
}
