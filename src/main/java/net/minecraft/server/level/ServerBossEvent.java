package net.minecraft.server.level;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;

public class ServerBossEvent extends BossEvent {
   private final Set<ServerPlayer> players = Sets.newHashSet();
   private final Set<ServerPlayer> unmodifiablePlayers = Collections.unmodifiableSet(this.players);
   private boolean visible = true;

   @Override
   public void setColor(BossEvent.BossBarColor arg0_m2065eacd670d0b98) {
      if (arg0_m2065eacd670d0b98 != this.color) {
         super.setColor(arg0_m2065eacd670d0b98);
         this.broadcast(ClientboundBossEventPacket::createUpdateStylePacket);
      }
   }

   @Override
   public void setName(Component arg0_m80d6af85743b7fd7) {
      if (!Objects.equal(arg0_m80d6af85743b7fd7, this.name)) {
         super.setName(arg0_m80d6af85743b7fd7);
         this.broadcast(ClientboundBossEventPacket::createUpdateNamePacket);
      }
   }

   @Override
   public void setProgress(float arg0_m7ff64fcecea18a80) {
      if (arg0_m7ff64fcecea18a80 != this.progress) {
         super.setProgress(arg0_m7ff64fcecea18a80);
         this.broadcast(ClientboundBossEventPacket::createUpdateProgressPacket);
      }
   }

   public void addPlayer(ServerPlayer arg0_m566c3408426f0b02) {
      if (this.players.add(arg0_m566c3408426f0b02) && this.visible) {
         arg0_m566c3408426f0b02.connection.send(ClientboundBossEventPacket.createAddPacket(this));
      }
   }

   public void removeAllPlayers() {
      if (!this.players.isEmpty()) {
         for (ServerPlayer local2_2_m104395f49a4ccbf3 : Lists.newArrayList(this.players)) {
            this.removePlayer(local2_2_m104395f49a4ccbf3);
         }
      }
   }

   public void setVisible(boolean arg0_mb2f1e76375078101) {
      if (arg0_mb2f1e76375078101 != this.visible) {
         this.visible = arg0_mb2f1e76375078101;

         for (ServerPlayer local3_2_mb2f1e76375078101 : this.players) {
            local3_2_mb2f1e76375078101.connection
               .send(arg0_mb2f1e76375078101 ? ClientboundBossEventPacket.createAddPacket(this) : ClientboundBossEventPacket.createRemovePacket(this.getId()));
         }
      }
   }

   public void removePlayer(ServerPlayer arg0_m309d10cee33dca08) {
      if (this.players.remove(arg0_m309d10cee33dca08) && this.visible) {
         arg0_m309d10cee33dca08.connection.send(ClientboundBossEventPacket.createRemovePacket(this.getId()));
      }
   }

   @Override
   public BossEvent setCreateWorldFog(boolean arg0_m137c3a50df5ff07f) {
      if (arg0_m137c3a50df5ff07f != this.createWorldFog) {
         super.setCreateWorldFog(arg0_m137c3a50df5ff07f);
         this.broadcast(ClientboundBossEventPacket::createUpdatePropertiesPacket);
      }

      return this;
   }

   private void broadcast(Function<BossEvent, ClientboundBossEventPacket> arg0_m711957194878edb3) {
      if (this.visible) {
         ClientboundBossEventPacket local2_1_m711957194878edb3 = arg0_m711957194878edb3.apply(this);

         for (ServerPlayer local4_3_m711957194878edb3 : this.players) {
            local4_3_m711957194878edb3.connection.send(local2_1_m711957194878edb3);
         }
      }
   }

   @Override
   public BossEvent setPlayBossMusic(boolean arg0_m0e51d1713dcf6056) {
      if (arg0_m0e51d1713dcf6056 != this.playBossMusic) {
         super.setPlayBossMusic(arg0_m0e51d1713dcf6056);
         this.broadcast(ClientboundBossEventPacket::createUpdatePropertiesPacket);
      }

      return this;
   }

   @Override
   public BossEvent setDarkenScreen(boolean arg0_m2ab1fa8e32c5cde6) {
      if (arg0_m2ab1fa8e32c5cde6 != this.darkenScreen) {
         super.setDarkenScreen(arg0_m2ab1fa8e32c5cde6);
         this.broadcast(ClientboundBossEventPacket::createUpdatePropertiesPacket);
      }

      return this;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public Collection<ServerPlayer> getPlayers() {
      return this.unmodifiablePlayers;
   }

   public ServerBossEvent(Component arg0_mdc16c850b57734aa, BossEvent.BossBarColor arg1_mdc16c850b57734aa, BossEvent.BossBarOverlay arg2_mdc16c850b57734aa) {
      super(Mth.createInsecureUUID(), arg0_mdc16c850b57734aa, arg1_mdc16c850b57734aa, arg2_mdc16c850b57734aa);
   }

   @Override
   public void setOverlay(BossEvent.BossBarOverlay arg0_m909dd7ffa4d35ba5) {
      if (arg0_m909dd7ffa4d35ba5 != this.overlay) {
         super.setOverlay(arg0_m909dd7ffa4d35ba5);
         this.broadcast(ClientboundBossEventPacket::createUpdateStylePacket);
      }
   }
}
