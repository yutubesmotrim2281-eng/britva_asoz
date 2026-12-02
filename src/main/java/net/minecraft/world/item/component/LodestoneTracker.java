package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public record LodestoneTracker(Optional<GlobalPos> target, boolean tracked) {
   public static final Codec<LodestoneTracker> CODEC = RecordCodecBuilder.create(
      arg0_mcf6e6eb6dec2f6d2 -> arg0_mcf6e6eb6dec2f6d2.group(
            GlobalPos.CODEC.optionalFieldOf("target").forGetter(LodestoneTracker::target),
            Codec.BOOL.optionalFieldOf("tracked", true).forGetter(LodestoneTracker::tracked)
         )
         .apply(arg0_mcf6e6eb6dec2f6d2, LodestoneTracker::new)
   );
   public static final StreamCodec<ByteBuf, LodestoneTracker> STREAM_CODEC = StreamCodec.composite(
      GlobalPos.STREAM_CODEC.apply(ByteBufCodecs::optional), LodestoneTracker::target, ByteBufCodecs.BOOL, LodestoneTracker::tracked, LodestoneTracker::new
   );

   public LodestoneTracker tick(ServerLevel arg0_mefacd7fde99090f4) {
      if (this.tracked && !this.target.isEmpty()) {
         if (this.target.get().dimension() != arg0_mefacd7fde99090f4.dimension()) {
            return this;
         }

         BlockPos local2_2_mefacd7fde99090f4 = this.target.get().pos();
         return arg0_mefacd7fde99090f4.isInWorldBounds(local2_2_mefacd7fde99090f4)
               && arg0_mefacd7fde99090f4.getPoiManager().existsAtPosition(PoiTypes.LODESTONE, local2_2_mefacd7fde99090f4)
            ? this
            : new LodestoneTracker(Optional.empty(), true);
      } else {
         return this;
      }
   }
}
