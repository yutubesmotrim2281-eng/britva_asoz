package baritone.behavior;

import baritone.Baritone;
import baritone.api.cache.IWaypoint;
import baritone.api.cache.Waypoint;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.event.events.BlockInteractEvent;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.utils.BlockStateInterface;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public class WaypointBehavior extends Behavior {
   public WaypointBehavior(Baritone arg0_m2808ebc752335999) {
      super(arg0_m2808ebc752335999);
   }

   @Override
   public void onBlockInteract(BlockInteractEvent arg0_m47258a952b54910c) {
      if (Baritone.settings().doBedWaypoints.value) {
         if (arg0_m47258a952b54910c.getType() == BlockInteractEvent.Type.USE) {
            BetterBlockPos local2_2_m47258a952b54910c = BetterBlockPos.from(arg0_m47258a952b54910c.getPos());
            BlockState local3_3_m47258a952b54910c = BlockStateInterface.get(this.ctx, local2_2_m47258a952b54910c);
            if (local3_3_m47258a952b54910c.getBlock() instanceof BedBlock) {
               if (local3_3_m47258a952b54910c.getValue(BedBlock.PART) == BedPart.FOOT) {
                  local2_2_m47258a952b54910c = local2_2_m47258a952b54910c.relative(local3_3_m47258a952b54910c.getValue(BedBlock.FACING));
               }

               Set<IWaypoint> local4_5_m47258a952b54910c = this.baritone.getWorldProvider().getCurrentWorld().getWaypoints().getByTag(IWaypoint.Tag.BED);
               boolean local5_6_m47258a952b54910c = local4_5_m47258a952b54910c.stream()
                  .map(IWaypoint::getLocation)
                  .filter(local2_2_m47258a952b54910c::equals)
                  .findFirst()
                  .isPresent();
               if (!local5_6_m47258a952b54910c) {
                  this.baritone
                     .getWorldProvider()
                     .getCurrentWorld()
                     .getWaypoints()
                     .addWaypoint(new Waypoint("bed", IWaypoint.Tag.BED, local2_2_m47258a952b54910c));
               }
            }
         }
      }
   }

   @Override
   public void onPlayerDeath() {
      if (Baritone.settings().doDeathWaypoints.value) {
         Waypoint local1_2_mcc4235577478e967 = new Waypoint("death", IWaypoint.Tag.DEATH, this.ctx.playerFeet());
         this.baritone.getWorldProvider().getCurrentWorld().getWaypoints().addWaypoint(local1_2_mcc4235577478e967);
         MutableComponent local2_3_mcc4235577478e967 = Component.literal("Death position saved.");
         local2_3_mcc4235577478e967.setStyle(
            local2_3_mcc4235577478e967.getStyle()
               .withColor(ChatFormatting.WHITE)
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to goto death")))
               .withClickEvent(
                  new ClickEvent(
                     ClickEvent.Action.RUN_COMMAND,
                     String.format(
                        "%s%s goto %s @ %d",
                        IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                        "wp",
                        local1_2_mcc4235577478e967.getTag().getName(),
                        local1_2_mcc4235577478e967.getCreationTimestamp()
                     )
                  )
               )
         );
         Helper.HELPER.logDirect(local2_3_mcc4235577478e967);
      }
   }
}
