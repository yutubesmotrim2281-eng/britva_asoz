package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import sg.ItemStackInspector;

public class AresSphereEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Сфера Ареса";
   private static final String TEXTURE_PROFILE = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDM0Mzc3NDI1NSwKICAicHJvZmlsZUlkIiA6ICJhYWMxYjA2OWNkMjE0NWE2ODNlNzQxNzE4MDcxMGU4MiIsCiAgInByb2ZpbGVOYW1lIiA6ICJqdXNhbXUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzE2YWRjNmJhZmNiNTdmZDcwN2RlZTdkZDZhNzM2ZmUxMjY3MTFkNTNhMWZkNmNlNzg5ZGE0MWIzYmUxM2YyYSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9";
   private static final String LORE_CHECK_NAME = "lore";
   private static final String NAME_CHECK_LABEL = "name";
   private static final String ATTRIBUTE_CHECK_NAME = "attribute";
   private static final double ATTACK_DAMAGE_MODIFIER = 6.0;
   private static final double ARMOR_MODIFIER = -2.0;
   private static final double MAX_HEALTH_MODIFIER = -2.0;
   private static final String REQUIRED_CUSTOM_NAME = "[★] Сфера Ареса";
   private static final String REQUIRED_LORE_FRAGMENT = "Дух Ареса пылает внутри,";

   public AresSphereEntry() {
      super(Items.PLAYER_HEAD, DISPLAY_NAME, TEXTURE_PROFILE, false);
      this.addNamedCheck(LORE_CHECK_NAME, stack -> sg.ItemStackInspector.containsLoreText(stack, REQUIRED_LORE_FRAGMENT));
      this.addNamedCheck(NAME_CHECK_LABEL, stack -> sg.ItemStackInspector.customNameContains(stack, REQUIRED_CUSTOM_NAME));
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
