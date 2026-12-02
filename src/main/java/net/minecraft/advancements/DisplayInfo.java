package net.minecraft.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class DisplayInfo {
   public static final Codec<DisplayInfo> CODEC = RecordCodecBuilder.create(
      arg0_m91c0bb1f7edca1ff -> arg0_m91c0bb1f7edca1ff.group(
            ItemStack.STRICT_CODEC.fieldOf("icon").forGetter(DisplayInfo::getIcon),
            ComponentSerialization.CODEC.fieldOf("title").forGetter(DisplayInfo::getTitle),
            ComponentSerialization.CODEC.fieldOf("description").forGetter(DisplayInfo::getDescription),
            ResourceLocation.CODEC.optionalFieldOf("background").forGetter(DisplayInfo::getBackground),
            AdvancementType.CODEC.optionalFieldOf("frame", AdvancementType.TASK).forGetter(DisplayInfo::getType),
            Codec.BOOL.optionalFieldOf("show_toast", true).forGetter(DisplayInfo::shouldShowToast),
            Codec.BOOL.optionalFieldOf("announce_to_chat", true).forGetter(DisplayInfo::shouldAnnounceChat),
            Codec.BOOL.optionalFieldOf("hidden", false).forGetter(DisplayInfo::isHidden)
         )
         .apply(arg0_m91c0bb1f7edca1ff, DisplayInfo::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, DisplayInfo> STREAM_CODEC = StreamCodec.ofMember(
      DisplayInfo::serializeToNetwork, DisplayInfo::fromNetwork
   );
   private final Component title;
   private final Component description;
   private final ItemStack icon;
   private final Optional<ResourceLocation> background;
   private final AdvancementType type;
   private final boolean showToast;
   private final boolean announceChat;
   private final boolean hidden;
   private float x;
   private float y;

   public Optional<ResourceLocation> getBackground() {
      return this.background;
   }

   public void setLocation(float arg0_m64e2090271ac6620, float arg1_m64e2090271ac6620) {
      this.x = arg0_m64e2090271ac6620;
      this.y = arg1_m64e2090271ac6620;
   }

   public AdvancementType getType() {
      return this.type;
   }

   public boolean shouldAnnounceChat() {
      return this.announceChat;
   }

   public float getX() {
      return this.x;
   }

   private static DisplayInfo fromNetwork(RegistryFriendlyByteBuf arg0_m673f39d036129fa6) {
      Component local1_1_m673f39d036129fa6 = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(arg0_m673f39d036129fa6);
      Component local2_2_m673f39d036129fa6 = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(arg0_m673f39d036129fa6);
      ItemStack local3_3_m673f39d036129fa6 = ItemStack.STREAM_CODEC.decode(arg0_m673f39d036129fa6);
      AdvancementType local4_4_m673f39d036129fa6 = arg0_m673f39d036129fa6.readEnum(AdvancementType.class);
      int local5_5_m673f39d036129fa6 = arg0_m673f39d036129fa6.readInt();
      Optional<ResourceLocation> local6_8_m673f39d036129fa6 = (local5_5_m673f39d036129fa6 & 1) != 0
         ? Optional.of(arg0_m673f39d036129fa6.readResourceLocation())
         : Optional.empty();
      boolean local7_11_m673f39d036129fa6 = (local5_5_m673f39d036129fa6 & 2) != 0;
      boolean local8_14_m673f39d036129fa6 = (local5_5_m673f39d036129fa6 & 4) != 0;
      DisplayInfo local9_15_m673f39d036129fa6 = new DisplayInfo(
         local3_3_m673f39d036129fa6,
         local1_1_m673f39d036129fa6,
         local2_2_m673f39d036129fa6,
         local6_8_m673f39d036129fa6,
         local4_4_m673f39d036129fa6,
         local7_11_m673f39d036129fa6,
         false,
         local8_14_m673f39d036129fa6
      );
      local9_15_m673f39d036129fa6.setLocation(arg0_m673f39d036129fa6.readFloat(), arg0_m673f39d036129fa6.readFloat());
      return local9_15_m673f39d036129fa6;
   }

   public Component getDescription() {
      return this.description;
   }

   public float getY() {
      return this.y;
   }

   public ItemStack getIcon() {
      return this.icon;
   }

   public boolean shouldShowToast() {
      return this.showToast;
   }

   public boolean isHidden() {
      return this.hidden;
   }

   private void serializeToNetwork(RegistryFriendlyByteBuf arg0_m40f762fc4b2f68d8) {
      ComponentSerialization.TRUSTED_STREAM_CODEC.encode(arg0_m40f762fc4b2f68d8, this.title);
      ComponentSerialization.TRUSTED_STREAM_CODEC.encode(arg0_m40f762fc4b2f68d8, this.description);
      ItemStack.STREAM_CODEC.encode(arg0_m40f762fc4b2f68d8, this.icon);
      arg0_m40f762fc4b2f68d8.writeEnum(this.type);
      int local2_1_m40f762fc4b2f68d8 = 0;
      if (this.background.isPresent()) {
         local2_1_m40f762fc4b2f68d8 |= 1;
      }

      if (this.showToast) {
         local2_1_m40f762fc4b2f68d8 |= 2;
      }

      if (this.hidden) {
         local2_1_m40f762fc4b2f68d8 |= 4;
      }

      arg0_m40f762fc4b2f68d8.writeInt(local2_1_m40f762fc4b2f68d8);
      this.background.ifPresent(arg0_m40f762fc4b2f68d8::writeResourceLocation);
      arg0_m40f762fc4b2f68d8.writeFloat(this.x);
      arg0_m40f762fc4b2f68d8.writeFloat(this.y);
   }

   public Component getTitle() {
      return this.title;
   }

   public DisplayInfo(
      ItemStack arg0_m65645e90cc7b9477,
      Component arg1_m65645e90cc7b9477,
      Component arg2_m65645e90cc7b9477,
      Optional<ResourceLocation> arg3_m65645e90cc7b9477,
      AdvancementType arg4_m65645e90cc7b9477,
      boolean arg5_m65645e90cc7b9477,
      boolean arg6_m65645e90cc7b9477,
      boolean arg7_m65645e90cc7b9477
   ) {
      this.title = arg1_m65645e90cc7b9477;
      this.description = arg2_m65645e90cc7b9477;
      this.icon = arg0_m65645e90cc7b9477;
      this.background = arg3_m65645e90cc7b9477;
      this.type = arg4_m65645e90cc7b9477;
      this.showToast = arg5_m65645e90cc7b9477;
      this.announceChat = arg6_m65645e90cc7b9477;
      this.hidden = arg7_m65645e90cc7b9477;
   }
}
