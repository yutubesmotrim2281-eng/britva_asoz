package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import sg.ItemStackInspector;

public class IcarusSphereEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Сфера Икара";
   private static final String TEXTURE_PROFILE = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODU4MjQ5MSwKICAicHJvZmlsZUlkIiA6ICJhZWNkODIxZTQyYzE0ZDJlOThmNTA1OTg1MWI5OWMzNyIsCiAgInByb2ZpbGVOYW1lIiA6ICJSb2RyaVgyMDc1IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2M2ODAzZTZkNTY2N2EyZDYxMDYyOGJjM2IzMmY4NjNjZGE0OTVjNDY1NjE2ZGU2NTVjYjMyOTkzM2I2MWFmNzciLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==";
   private static final String ATTRIBUTE_CHECK_NAME = "attribute";
   private static final double ATTACK_DAMAGE_MODIFIER = 6.0;
   private static final double ARMOR_MODIFIER = -2.0;
   private static final double MAX_HEALTH_MODIFIER = -2.0;

   public IcarusSphereEntry() {
      super(Items.PLAYER_HEAD, DISPLAY_NAME, TEXTURE_PROFILE, false);
      this.addNamedCheck(
         ATTRIBUTE_CHECK_NAME,
         stack -> sg.ItemStackInspector.attributes(stack, EquipmentSlot.OFFHAND)
            .require(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_MODIFIER, AttributeModifier.Operation.ADD_VALUE)
            .require(Attributes.ARMOR, ARMOR_MODIFIER, AttributeModifier.Operation.ADD_VALUE)
            .require(Attributes.MAX_HEALTH, MAX_HEALTH_MODIFIER, AttributeModifier.Operation.ADD_VALUE)
            .matchesAll()
      );
   }
}
