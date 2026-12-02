package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import sg.ItemStackInspector;

public class PunisherTalismanEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Талисман Карателя";
   private static final String ATTRIBUTE_CHECK_NAME = "attribute";
   private static final double ATTACK_DAMAGE_MODIFIER = 6.0;
   private static final double ARMOR_MODIFIER = -2.0;
   private static final double MAX_HEALTH_MODIFIER = -2.0;

   public PunisherTalismanEntry() {
      super(Items.TOTEM_OF_UNDYING, DISPLAY_NAME, null, false, true);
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
