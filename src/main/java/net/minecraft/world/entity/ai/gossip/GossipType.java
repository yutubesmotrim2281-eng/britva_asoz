package net.minecraft.world.entity.ai.gossip;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum GossipType implements StringRepresentable {
   MAJOR_NEGATIVE("major_negative", -5, 100, 10, 10),
   MINOR_NEGATIVE("minor_negative", -1, 200, 20, 20),
   MINOR_POSITIVE("minor_positive", 1, 25, 1, 5),
   MAJOR_POSITIVE("major_positive", 5, 20, 0, 20),
   TRADING("trading", 1, 25, 2, 20);

   public static final int REPUTATION_CHANGE_PER_EVENT = 25;
   public static final int REPUTATION_CHANGE_PER_EVERLASTING_MEMORY = 20;
   public static final int REPUTATION_CHANGE_PER_TRADE = 2;
   public final String id;
   public final int weight;
   public final int max;
   public final int decayPerDay;
   public final int decayPerTransfer;
   public static final Codec<GossipType> CODEC = StringRepresentable.fromEnum(GossipType::values);

   GossipType(String arg2_mf91f89fc0ee59d87, int arg3_mf91f89fc0ee59d87, int arg4_mf91f89fc0ee59d87, int arg5_mf91f89fc0ee59d87, int arg6_mf91f89fc0ee59d87) {
      this.id = arg2_mf91f89fc0ee59d87;
      this.weight = arg3_mf91f89fc0ee59d87;
      this.max = arg4_mf91f89fc0ee59d87;
      this.decayPerDay = arg5_mf91f89fc0ee59d87;
      this.decayPerTransfer = arg6_mf91f89fc0ee59d87;
   }

   @Override
   public String getSerializedName() {
      return this.id;
   }
}
