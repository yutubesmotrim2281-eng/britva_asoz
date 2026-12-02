package net.minecraft.world.level.block.entity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

public abstract class ContainerOpenersCounter {
   private static final int CHECK_TICK_DELAY = 5;
   private int openCount;
   private double maxInteractionRange;

   private List<Player> getPlayersWithContainerOpen(Level arg0_m50a006afca5bbc04, BlockPos arg1_m50a006afca5bbc04) {
      double local3_1_m50a006afca5bbc04 = this.maxInteractionRange + 4.0;
      AABB local5_2_m50a006afca5bbc04 = new AABB(arg1_m50a006afca5bbc04).inflate(local3_1_m50a006afca5bbc04);
      return arg0_m50a006afca5bbc04.getEntities(EntityTypeTest.forClass(Player.class), local5_2_m50a006afca5bbc04, this::isOwnContainer);
   }

   protected abstract boolean isOwnContainer(Player var1);

   protected abstract void openerCountChanged(Level var1, BlockPos var2, BlockState var3, int var4, int var5);

   public void decrementOpeners(Player arg0_m1600ad533ae80e29, Level arg1_m1600ad533ae80e29, BlockPos arg2_m1600ad533ae80e29, BlockState arg3_m1600ad533ae80e29) {
      int local5_1_m1600ad533ae80e29 = this.openCount--;
      if (this.openCount == 0) {
         this.onClose(arg1_m1600ad533ae80e29, arg2_m1600ad533ae80e29, arg3_m1600ad533ae80e29);
         arg1_m1600ad533ae80e29.gameEvent(arg0_m1600ad533ae80e29, GameEvent.CONTAINER_CLOSE, arg2_m1600ad533ae80e29);
         this.maxInteractionRange = 0.0;
      }

      this.openerCountChanged(arg1_m1600ad533ae80e29, arg2_m1600ad533ae80e29, arg3_m1600ad533ae80e29, local5_1_m1600ad533ae80e29, this.openCount);
   }

   protected abstract void onOpen(Level var1, BlockPos var2, BlockState var3);

   public void recheckOpeners(Level arg0_m885026ba54d935ec, BlockPos arg1_m885026ba54d935ec, BlockState arg2_m885026ba54d935ec) {
      List<Player> local4_1_m885026ba54d935ec = this.getPlayersWithContainerOpen(arg0_m885026ba54d935ec, arg1_m885026ba54d935ec);
      this.maxInteractionRange = 0.0;

      for (Player local6_3_m885026ba54d935ec : local4_1_m885026ba54d935ec) {
         this.maxInteractionRange = Math.max(local6_3_m885026ba54d935ec.blockInteractionRange(), this.maxInteractionRange);
      }

      int local5_6_m885026ba54d935ec = local4_1_m885026ba54d935ec.size();
      int local6_7_m885026ba54d935ec = this.openCount;
      if (local6_7_m885026ba54d935ec != local5_6_m885026ba54d935ec) {
         boolean local7_10_m885026ba54d935ec = local5_6_m885026ba54d935ec != 0;
         boolean local8_13_m885026ba54d935ec = local6_7_m885026ba54d935ec != 0;
         if (local7_10_m885026ba54d935ec && !local8_13_m885026ba54d935ec) {
            this.onOpen(arg0_m885026ba54d935ec, arg1_m885026ba54d935ec, arg2_m885026ba54d935ec);
            arg0_m885026ba54d935ec.gameEvent(null, GameEvent.CONTAINER_OPEN, arg1_m885026ba54d935ec);
         } else if (!local7_10_m885026ba54d935ec) {
            this.onClose(arg0_m885026ba54d935ec, arg1_m885026ba54d935ec, arg2_m885026ba54d935ec);
            arg0_m885026ba54d935ec.gameEvent(null, GameEvent.CONTAINER_CLOSE, arg1_m885026ba54d935ec);
         }

         this.openCount = local5_6_m885026ba54d935ec;
      }

      this.openerCountChanged(arg0_m885026ba54d935ec, arg1_m885026ba54d935ec, arg2_m885026ba54d935ec, local6_7_m885026ba54d935ec, local5_6_m885026ba54d935ec);
      if (local5_6_m885026ba54d935ec > 0) {
         scheduleRecheck(arg0_m885026ba54d935ec, arg1_m885026ba54d935ec, arg2_m885026ba54d935ec);
      }
   }

   private static void scheduleRecheck(Level arg0_mafc0b726b27431f3, BlockPos arg1_mafc0b726b27431f3, BlockState arg2_mafc0b726b27431f3) {
      arg0_mafc0b726b27431f3.scheduleTick(arg1_mafc0b726b27431f3, arg2_mafc0b726b27431f3.getBlock(), 5);
   }

   public int getOpenerCount() {
      return this.openCount;
   }

   public void incrementOpeners(Player arg0_mc6665f7e2bc76975, Level arg1_mc6665f7e2bc76975, BlockPos arg2_mc6665f7e2bc76975, BlockState arg3_mc6665f7e2bc76975) {
      int local5_1_mc6665f7e2bc76975 = this.openCount++;
      if (local5_1_mc6665f7e2bc76975 == 0) {
         this.onOpen(arg1_mc6665f7e2bc76975, arg2_mc6665f7e2bc76975, arg3_mc6665f7e2bc76975);
         arg1_mc6665f7e2bc76975.gameEvent(arg0_mc6665f7e2bc76975, GameEvent.CONTAINER_OPEN, arg2_mc6665f7e2bc76975);
         scheduleRecheck(arg1_mc6665f7e2bc76975, arg2_mc6665f7e2bc76975, arg3_mc6665f7e2bc76975);
      }

      this.openerCountChanged(arg1_mc6665f7e2bc76975, arg2_mc6665f7e2bc76975, arg3_mc6665f7e2bc76975, local5_1_mc6665f7e2bc76975, this.openCount);
      this.maxInteractionRange = Math.max(arg0_mc6665f7e2bc76975.blockInteractionRange(), this.maxInteractionRange);
   }

   protected abstract void onClose(Level var1, BlockPos var2, BlockState var3);
}
