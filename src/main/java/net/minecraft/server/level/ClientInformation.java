package net.minecraft.server.level;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Player;

public record ClientInformation(
   String language,
   int viewDistance,
   ChatVisiblity chatVisibility,
   boolean chatColors,
   int modelCustomisation,
   HumanoidArm mainHand,
   boolean textFilteringEnabled,
   boolean allowsListing,
   ParticleStatus particleStatus
) {
   public static final int MAX_LANGUAGE_LENGTH = 16;

   public ClientInformation(FriendlyByteBuf arg0_m0e841a09144f4c58) {
      this(
         arg0_m0e841a09144f4c58.readUtf(16),
         arg0_m0e841a09144f4c58.readByte(),
         arg0_m0e841a09144f4c58.readEnum(ChatVisiblity.class),
         arg0_m0e841a09144f4c58.readBoolean(),
         arg0_m0e841a09144f4c58.readUnsignedByte(),
         arg0_m0e841a09144f4c58.readEnum(HumanoidArm.class),
         arg0_m0e841a09144f4c58.readBoolean(),
         arg0_m0e841a09144f4c58.readBoolean(),
         arg0_m0e841a09144f4c58.readEnum(ParticleStatus.class)
      );
   }

   public static ClientInformation createDefault() {
      return new ClientInformation("en_us", 2, ChatVisiblity.FULL, true, 0, Player.DEFAULT_MAIN_HAND, false, false, ParticleStatus.ALL);
   }

   public void write(FriendlyByteBuf arg0_m9484310c959827d7) {
      arg0_m9484310c959827d7.writeUtf(this.language);
      arg0_m9484310c959827d7.writeByte(this.viewDistance);
      arg0_m9484310c959827d7.writeEnum(this.chatVisibility);
      arg0_m9484310c959827d7.writeBoolean(this.chatColors);
      arg0_m9484310c959827d7.writeByte(this.modelCustomisation);
      arg0_m9484310c959827d7.writeEnum(this.mainHand);
      arg0_m9484310c959827d7.writeBoolean(this.textFilteringEnabled);
      arg0_m9484310c959827d7.writeBoolean(this.allowsListing);
      arg0_m9484310c959827d7.writeEnum(this.particleStatus);
   }
}
