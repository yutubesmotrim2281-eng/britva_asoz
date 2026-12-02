package sg;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.entity.Entity;

public final class SimulatedEntityPacketFilter {
   public static boolean shouldSuppress(Entity entity, Packet<?> packet) {
      return !sg.NeuroBoostCoordinator.isControlledPlayer(entity)
         ? false
         : packet instanceof ServerboundMovePlayerPacket
            || packet instanceof ServerboundMoveVehiclePacket
            || packet instanceof ServerboundPlayerInputPacket
            || packet instanceof ServerboundPlayerActionPacket
            || packet instanceof ServerboundPlayerCommandPacket
            || packet instanceof ServerboundPlayerAbilitiesPacket
            || packet instanceof ServerboundSwingPacket
            || packet instanceof ServerboundInteractPacket
            || packet instanceof ServerboundUseItemPacket
            || packet instanceof ServerboundUseItemOnPacket
            || packet instanceof ServerboundSetCarriedItemPacket
            || packet instanceof ServerboundContainerClickPacket
            || packet instanceof ServerboundContainerButtonClickPacket
            || packet instanceof ServerboundSetCreativeModeSlotPacket
            || packet instanceof ServerboundPickItemFromBlockPacket
            || packet instanceof ServerboundPickItemFromEntityPacket
            || packet instanceof ServerboundPlaceRecipePacket;
   }

   private SimulatedEntityPacketFilter() {
   }
}
