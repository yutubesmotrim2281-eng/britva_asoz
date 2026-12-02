package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import sg.ItemStackInspector;

public class TitanSphereEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Сфера Титана";
   private static final String TEXTURE_PROFILE = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDM1NDQ1NTE5MiwKICAicHJvZmlsZUlkIiA6ICJkOTcwYzEzZTM4YWI0NzlhOTY1OGM1ZDQ1MjZkMTM0YiIsCiAgInByb2ZpbGVOYW1lIiA6ICJDcmltcHlMYWNlODUxMjciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODFlOTY5ODQ1OGI3ODQxYzk2YWU0ZjI0ZWM4NGFlMDE3MjQxMDA2NDFjNTY0ZTJhN2IxODVmNDA2ZThlZDIzIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=";
   private static final String ATTRIBUTE_CHECK_NAME = "attribute";
   private static final double ATTACK_DAMAGE_MODIFIER = 6.0;
   private static final double ARMOR_MODIFIER = -2.0;
   private static final double MAX_HEALTH_MODIFIER = -2.0;

   public TitanSphereEntry() {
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
