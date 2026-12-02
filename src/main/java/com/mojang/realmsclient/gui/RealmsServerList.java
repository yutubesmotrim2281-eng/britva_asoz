package com.mojang.realmsclient.gui;

import com.mojang.realmsclient.dto.RealmsServer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsServerList implements Iterable<RealmsServer> {
   private final Minecraft minecraft;
   private final Set<RealmsServer> removedServers = new HashSet<>();
   private List<RealmsServer> servers = List.of();

   public void updateServersList(List<RealmsServer> arg0_m9e4843400b1683f2) {
      List<RealmsServer> local2_1_m9e4843400b1683f2 = new ArrayList<>(arg0_m9e4843400b1683f2);
      local2_1_m9e4843400b1683f2.sort(new RealmsServer.McoServerComparator(this.minecraft.getUser().getName()));
      boolean local3_2_m9e4843400b1683f2 = local2_1_m9e4843400b1683f2.removeAll(this.removedServers);
      if (!local3_2_m9e4843400b1683f2) {
         this.removedServers.clear();
      }

      this.servers = local2_1_m9e4843400b1683f2;
   }

   public void removeItem(RealmsServer arg0_m8e5a46beed74fe68) {
      this.servers.remove(arg0_m8e5a46beed74fe68);
      this.removedServers.add(arg0_m8e5a46beed74fe68);
   }

   public RealmsServerList(Minecraft arg0_mbec39b94fb80fe85) {
      this.minecraft = arg0_mbec39b94fb80fe85;
   }

   public boolean isEmpty() {
      return this.servers.isEmpty();
   }

   @Override
   public Iterator<RealmsServer> iterator() {
      return this.servers.iterator();
   }
}
