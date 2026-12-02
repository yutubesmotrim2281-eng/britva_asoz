package net.minecraft.server.level;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.SortedArraySet;
import net.minecraft.world.level.ChunkPos;

public class TickingTracker extends ChunkTracker {
   public static final int MAX_LEVEL = 33;
   private static final int INITIAL_TICKET_LIST_CAPACITY = 4;
   protected final Long2ByteMap chunks = new Long2ByteOpenHashMap();
   private final Long2ObjectOpenHashMap<SortedArraySet<Ticket<?>>> tickets = new Long2ObjectOpenHashMap<>();

   private int getTicketLevelAt(SortedArraySet<Ticket<?>> arg0_m2653c453f6c920b7) {
      return arg0_m2653c453f6c920b7.isEmpty() ? 34 : arg0_m2653c453f6c920b7.first().getTicketLevel();
   }

   public <T> void removeTicket(TicketType<T> arg0_m2ea66f5633b3e2ef, ChunkPos arg1_m2ea66f5633b3e2ef, int arg2_m2ea66f5633b3e2ef, T arg3_m2ea66f5633b3e2ef) {
      Ticket<T> local5_1_m2ea66f5633b3e2ef = new Ticket<>(arg0_m2ea66f5633b3e2ef, arg2_m2ea66f5633b3e2ef, arg3_m2ea66f5633b3e2ef);
      this.removeTicket(arg1_m2ea66f5633b3e2ef.toLong(), local5_1_m2ea66f5633b3e2ef);
   }

   public void runAllUpdates() {
      this.runUpdates(Integer.MAX_VALUE);
   }

   public String getTicketDebugString(long arg0_m6c81d960fe52fe76) {
      SortedArraySet<Ticket<?>> local3_1_m6c81d960fe52fe76 = this.tickets.get(arg0_m6c81d960fe52fe76);
      return local3_1_m6c81d960fe52fe76 != null && !local3_1_m6c81d960fe52fe76.isEmpty() ? local3_1_m6c81d960fe52fe76.first().toString() : "no_ticket";
   }

   public void removeTicket(long arg0_m321f53a6769c075f, Ticket<?> arg1_m321f53a6769c075f) {
      SortedArraySet<Ticket<?>> local4_1_m321f53a6769c075f = this.getTickets(arg0_m321f53a6769c075f);
      local4_1_m321f53a6769c075f.remove(arg1_m321f53a6769c075f);
      if (local4_1_m321f53a6769c075f.isEmpty()) {
         this.tickets.remove(arg0_m321f53a6769c075f);
      }

      this.update(arg0_m321f53a6769c075f, this.getTicketLevelAt(local4_1_m321f53a6769c075f), false);
   }

   public void replacePlayerTicketsLevel(int arg0_m4edf793e72eddd95) {
      List<Pair<Ticket<ChunkPos>, Long>> local2_1_m4edf793e72eddd95 = new ArrayList<>();

      for (Entry<SortedArraySet<Ticket<?>>> local4_3_m4edf793e72eddd95 : this.tickets.long2ObjectEntrySet()) {
         for (Ticket<?> local6_5_m4edf793e72eddd95 : local4_3_m4edf793e72eddd95.getValue()) {
            if (local6_5_m4edf793e72eddd95.getType() == TicketType.PLAYER) {
               local2_1_m4edf793e72eddd95.add(Pair.of((Ticket<ChunkPos>)local6_5_m4edf793e72eddd95, local4_3_m4edf793e72eddd95.getLongKey()));
            }
         }
      }

      for (Pair<Ticket<ChunkPos>, Long> local4_10_m4edf793e72eddd95 : local2_1_m4edf793e72eddd95) {
         Long local5_11_m4edf793e72eddd95 = local4_10_m4edf793e72eddd95.getSecond();
         Ticket<ChunkPos> local6_12_m4edf793e72eddd95 = local4_10_m4edf793e72eddd95.getFirst();
         this.removeTicket(local5_11_m4edf793e72eddd95, local6_12_m4edf793e72eddd95);
         ChunkPos local7_13_m4edf793e72eddd95 = new ChunkPos(local5_11_m4edf793e72eddd95);
         TicketType<ChunkPos> local8_14_m4edf793e72eddd95 = local6_12_m4edf793e72eddd95.getType();
         this.addTicket(local8_14_m4edf793e72eddd95, local7_13_m4edf793e72eddd95, arg0_m4edf793e72eddd95, local7_13_m4edf793e72eddd95);
      }
   }

   public TickingTracker() {
      super(34, 16, 256);
      this.chunks.defaultReturnValue((byte)33);
   }

   public void addTicket(long arg0_m374dc829f2c58b25, Ticket<?> arg1_m374dc829f2c58b25) {
      SortedArraySet<Ticket<?>> local4_1_m374dc829f2c58b25 = this.getTickets(arg0_m374dc829f2c58b25);
      int local5_2_m374dc829f2c58b25 = this.getTicketLevelAt(local4_1_m374dc829f2c58b25);
      local4_1_m374dc829f2c58b25.add(arg1_m374dc829f2c58b25);
      if (arg1_m374dc829f2c58b25.getTicketLevel() < local5_2_m374dc829f2c58b25) {
         this.update(arg0_m374dc829f2c58b25, arg1_m374dc829f2c58b25.getTicketLevel(), true);
      }
   }

   public LongSet getTickingChunks() {
      return this.chunks.keySet();
   }

   public int getLevel(ChunkPos arg0_mf6a085b60bf860e7) {
      return this.getLevel(arg0_mf6a085b60bf860e7.toLong());
   }

   @Override
   protected void setLevel(long arg0_m258734f04f2e7d65, int arg1_m258734f04f2e7d65) {
      if (arg1_m258734f04f2e7d65 >= 33) {
         this.chunks.remove(arg0_m258734f04f2e7d65);
      } else {
         this.chunks.put(arg0_m258734f04f2e7d65, (byte)arg1_m258734f04f2e7d65);
      }
   }

   private SortedArraySet<Ticket<?>> getTickets(long arg0_md8e45520b71bef0c) {
      return this.tickets.computeIfAbsent(arg0_md8e45520b71bef0c, arg0_ma25dbc8c193257c3 -> SortedArraySet.create(4));
   }

   @Override
   protected int getLevelFromSource(long arg0_m6d44152abc57de1e) {
      SortedArraySet<Ticket<?>> local3_1_m6d44152abc57de1e = this.tickets.get(arg0_m6d44152abc57de1e);
      return local3_1_m6d44152abc57de1e != null && !local3_1_m6d44152abc57de1e.isEmpty()
         ? local3_1_m6d44152abc57de1e.first().getTicketLevel()
         : Integer.MAX_VALUE;
   }

   @Override
   protected int getLevel(long arg0_mee3751a22139871a) {
      return this.chunks.get(arg0_mee3751a22139871a);
   }

   public <T> void addTicket(TicketType<T> arg0_m1ee30819dfd5df79, ChunkPos arg1_m1ee30819dfd5df79, int arg2_m1ee30819dfd5df79, T arg3_m1ee30819dfd5df79) {
      this.addTicket(arg1_m1ee30819dfd5df79.toLong(), new Ticket<>(arg0_m1ee30819dfd5df79, arg2_m1ee30819dfd5df79, arg3_m1ee30819dfd5df79));
   }
}
