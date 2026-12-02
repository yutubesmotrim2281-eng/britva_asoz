package net.minecraft.server.level;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Unit;
import net.minecraft.world.level.ChunkPos;

public class TicketType<T> {
   private final String name;
   private final Comparator<T> comparator;
   private final long timeout;
   public static final TicketType<Unit> START = create("start", (arg0_meffa8755653a81e4, arg1_meffa8755653a81e4) -> 0);
   public static final TicketType<Unit> DRAGON = create("dragon", (arg0_m024e1ca195d27e0a, arg1_m024e1ca195d27e0a) -> 0);
   public static final TicketType<ChunkPos> PLAYER = create("player", Comparator.comparingLong(ChunkPos::toLong));
   public static final TicketType<ChunkPos> FORCED = create("forced", Comparator.comparingLong(ChunkPos::toLong));
   public static final TicketType<BlockPos> PORTAL = create("portal", Vec3i::compareTo, 300);
   public static final TicketType<ChunkPos> ENDER_PEARL = create("ender_pearl", Comparator.comparingLong(ChunkPos::toLong), 40);
   public static final TicketType<ChunkPos> UNKNOWN = create("unknown", Comparator.comparingLong(ChunkPos::toLong), 1);

   public Comparator<T> getComparator() {
      return this.comparator;
   }

   public long timeout() {
      return this.timeout;
   }

   public static <T> TicketType<T> create(String arg0_m2c8f26a55d7681c8, Comparator<T> arg1_m2c8f26a55d7681c8, int arg2_m2c8f26a55d7681c8) {
      return new TicketType<>(arg0_m2c8f26a55d7681c8, arg1_m2c8f26a55d7681c8, arg2_m2c8f26a55d7681c8);
   }

   protected TicketType(String arg0_ma269e5a5b72f648d, Comparator<T> arg1_ma269e5a5b72f648d, long arg2_ma269e5a5b72f648d) {
      this.name = arg0_ma269e5a5b72f648d;
      this.comparator = arg1_ma269e5a5b72f648d;
      this.timeout = arg2_ma269e5a5b72f648d;
   }

   public static <T> TicketType<T> create(String arg0_m98e9809bd0bfb804, Comparator<T> arg1_m98e9809bd0bfb804) {
      return new TicketType<>(arg0_m98e9809bd0bfb804, arg1_m98e9809bd0bfb804, 0L);
   }

   @Override
   public String toString() {
      return this.name;
   }
}
