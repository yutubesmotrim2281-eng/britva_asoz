package net.minecraft.server.level;

import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.Set;

public final class PlayerMap {
   private final Object2BooleanMap<ServerPlayer> players = new Object2BooleanOpenHashMap<>();

   public void removePlayer(ServerPlayer arg0_m34c1e352b0991fb7) {
      this.players.removeBoolean(arg0_m34c1e352b0991fb7);
   }

   public void addPlayer(ServerPlayer arg0_m239fd232fc10a61f, boolean arg1_m239fd232fc10a61f) {
      this.players.put(arg0_m239fd232fc10a61f, arg1_m239fd232fc10a61f);
   }

   public boolean ignored(ServerPlayer arg0_m61f497c0ebe65397) {
      return this.players.getBoolean(arg0_m61f497c0ebe65397);
   }

   public void ignorePlayer(ServerPlayer arg0_mba2f8fed49dd97f6) {
      this.players.replace(arg0_mba2f8fed49dd97f6, true);
   }

   public Set<ServerPlayer> getAllPlayers() {
      return this.players.keySet();
   }

   public void unIgnorePlayer(ServerPlayer arg0_mabcd58ada50de139) {
      this.players.replace(arg0_mabcd58ada50de139, false);
   }

   public boolean ignoredOrUnknown(ServerPlayer arg0_mcf16a6ccff30ae19) {
      return this.players.getOrDefault(arg0_mcf16a6ccff30ae19, true);
   }
}
