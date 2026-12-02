package net.minecraft.server.gui;

import java.util.Vector;
import javax.swing.JList;
import net.minecraft.server.MinecraftServer;

public class PlayerListComponent extends JList<String> {
   private final MinecraftServer server;
   private int tickCount;

   public PlayerListComponent(MinecraftServer arg0_m9afcbc15d8a8d2d2) {
      this.server = arg0_m9afcbc15d8a8d2d2;
      arg0_m9afcbc15d8a8d2d2.addTickable(this::tick);
   }

   public void tick() {
      if (this.tickCount++ % 20 == 0) {
         Vector<String> local1_1_mb990db8bb1dd15e5 = new Vector<>();

         for (int local2_2_mb990db8bb1dd15e5 = 0; local2_2_mb990db8bb1dd15e5 < this.server.getPlayerList().getPlayers().size(); local2_2_mb990db8bb1dd15e5++) {
            local1_1_mb990db8bb1dd15e5.add(this.server.getPlayerList().getPlayers().get(local2_2_mb990db8bb1dd15e5).getGameProfile().getName());
         }

         this.setListData(local1_1_mb990db8bb1dd15e5);
      }
   }
}
