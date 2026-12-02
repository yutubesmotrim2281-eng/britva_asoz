package baritone.api.event.listener;

import baritone.api.event.events.BlockChangeEvent;
import baritone.api.event.events.BlockInteractEvent;
import baritone.api.event.events.ChatEvent;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.PathEvent;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.RenderEvent;
import baritone.api.event.events.RotationMoveEvent;
import baritone.api.event.events.SprintStateEvent;
import baritone.api.event.events.TabCompleteEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.event.events.WorldEvent;

public interface AbstractGameEventListener extends IGameEventListener {
   @Override
   default void onPlayerRotationMove(RotationMoveEvent arg0_m51fd865b62e02d6c) {
   }

   @Override
   default void onSendPacket(PacketEvent arg0_md8fd1d1bb8a62dea) {
   }

   @Override
   default void onPreTabComplete(TabCompleteEvent arg0_m57d1d3b4bcb357b4) {
   }

   @Override
   default void onBlockChange(BlockChangeEvent arg0_m6017724a78c74bcd) {
   }

   @Override
   default void onChunkEvent(ChunkEvent arg0_m385449cbc4df8351) {
   }

   @Override
   default void onSendChatMessage(ChatEvent arg0_meea89fba8fa9baf5) {
   }

   @Override
   default void onReceivePacket(PacketEvent arg0_m086c132f223e06aa) {
   }

   @Override
   default void onBlockInteract(BlockInteractEvent arg0_mdddd840645389c44) {
   }

   @Override
   default void onPlayerSprintState(SprintStateEvent arg0_md90aafa8ef98f6d3) {
   }

   @Override
   default void onPostTick(TickEvent arg0_m89502ced10aae7e4) {
   }

   @Override
   default void onWorldEvent(WorldEvent arg0_mb1987b4d198b28bf) {
   }

   @Override
   default void onTick(TickEvent arg0_m6e5e73db26721686) {
   }

   @Override
   default void onPlayerUpdate(PlayerUpdateEvent arg0_m5c9119f0412ee0fd) {
   }

   @Override
   default void onPathEvent(PathEvent arg0_m23cf2c5d9c4cb8b6) {
   }

   @Override
   default void onPlayerDeath() {
   }

   @Override
   default void onRenderPass(RenderEvent arg0_m4d0cec23c042ff2f) {
   }
}
