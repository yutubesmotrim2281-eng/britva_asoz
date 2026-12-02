package britva.client.module.impl.combat;

import britva.client.event.Subscribe;
import britva.client.event.impl.EntityRaytraceEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import net.minecraft.world.entity.LivingEntity;

public class NoEntityTrace extends Module {
   private static final String MODULE_NAME = "NoEntityTrace";
   private static final String DESCRIPTION = "Позволяет открывать сундуки сквозь игроков";
   private static final String ALIAS_ZERO_HITBOXES = "нулевые хитбоксы";
   private static final String ALIAS_HITBOXES = "хитбоксы";
   private static final String ALIAS_LOOT_THROUGH_PLAYERS = "лутать сквозь игроков";
   private static final String ALIAS_AUTOMYST_RUSSIAN = "автомист";
   private static final String ALIAS_AUTOMYST = "Automyst";

   public NoEntityTrace() {
      super(MODULE_NAME, Category.Combat, -1, DESCRIPTION);
      this.addSearchAliases(ALIAS_ZERO_HITBOXES, ALIAS_HITBOXES, ALIAS_LOOT_THROUGH_PLAYERS, ALIAS_AUTOMYST_RUSSIAN, ALIAS_AUTOMYST);
   }

   @Subscribe
   public void onEntityRaytrace(EntityRaytraceEvent event) {
      if (event.getEntity() instanceof LivingEntity entity) {
         event.cancel();
      }
   }
}
