package britva.client.module.impl.combat;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public class NoFriendDamage extends Module {
   private static final String MODULE_NAME = "NoFriendDamage";
   private static final String DESCRIPTION = "Отменяет удары по друзьям";
   private static final String ALIAS_DAMAGE = "damage";
   private static final String ALIAS_FRIENDS_RUSSIAN = "друзья";
   private static final String ALIAS_FRIEND = "friend";

   private static boolean isAttackPacket(ServerboundInteractPacket packet) {
      final boolean[] attack = new boolean[]{false};
      packet.dispatch(new ServerboundInteractPacket.Handler() {
         @Override
         public void onAttack() {
            attack[0] = true;
         }

         @Override
         public void onInteraction(InteractionHand hand) {
         }

         @Override
         public void onInteraction(InteractionHand hand, Vec3 location) {
         }
      });
      return attack[0];
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isSend()) {
         if (event.getPacket() instanceof ServerboundInteractPacket packet) {
            if (mc.level != null) {
               if (isAttackPacket(packet)) {
                  if (mc.level.getEntity(packet.entityId) instanceof RemotePlayer target) {
                     if (BritvaClient.getInstance().getFriendManager().isFriend(target.getGameProfile().getName())) {
                        event.setCancelled(true);
                     }
                  }
               }
            }
         }
      }
   }

   public NoFriendDamage() {
      super(MODULE_NAME, Category.Combat, -1, DESCRIPTION);
      this.addSearchAliases(ALIAS_DAMAGE, ALIAS_FRIENDS_RUSSIAN, ALIAS_FRIEND);
   }
}
