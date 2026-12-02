package net.minecraft.server.players;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class SleepStatus {
   private int activePlayers;
   private int sleepingPlayers;

   public boolean update(List<ServerPlayer> arg0_m134c15dc9bdbb628) {
      int local2_1_m134c15dc9bdbb628 = this.activePlayers;
      int local3_2_m134c15dc9bdbb628 = this.sleepingPlayers;
      this.activePlayers = 0;
      this.sleepingPlayers = 0;

      for (ServerPlayer local5_4_m134c15dc9bdbb628 : arg0_m134c15dc9bdbb628) {
         if (!local5_4_m134c15dc9bdbb628.isSpectator()) {
            this.activePlayers++;
            if (local5_4_m134c15dc9bdbb628.isSleeping()) {
               this.sleepingPlayers++;
            }
         }
      }

      return (local3_2_m134c15dc9bdbb628 > 0 || this.sleepingPlayers > 0)
         && (local2_1_m134c15dc9bdbb628 != this.activePlayers || local3_2_m134c15dc9bdbb628 != this.sleepingPlayers);
   }

   public int amountSleeping() {
      return this.sleepingPlayers;
   }

   public void removeAllSleepers() {
      this.sleepingPlayers = 0;
   }

   public boolean areEnoughDeepSleeping(int arg0_me61fc6c60018005d, List<ServerPlayer> arg1_me61fc6c60018005d) {
      int local3_1_me61fc6c60018005d = (int)arg1_me61fc6c60018005d.stream().filter(Player::isSleepingLongEnough).count();
      return local3_1_me61fc6c60018005d >= this.sleepersNeeded(arg0_me61fc6c60018005d);
   }

   public int sleepersNeeded(int arg0_m238c283f4e664761) {
      return Math.max(1, Mth.ceil(this.activePlayers * arg0_m238c283f4e664761 / 100.0F));
   }

   public boolean areEnoughSleeping(int arg0_m84ba113b5584d890) {
      return this.sleepingPlayers >= this.sleepersNeeded(arg0_m84ba113b5584d890);
   }
}
