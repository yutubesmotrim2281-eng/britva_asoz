package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.BlockById;
import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.utils.BetterBlockPos;
import baritone.cache.CachedChunk;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;

public class FindCommand extends Command {
   @Override
   public void execute(String arg0_ma563194a22a2a192, IArgConsumer arg1_ma563194a22a2a192) throws CommandException {
      arg1_ma563194a22a2a192.requireMin(1);
      List<Block> local3_1_ma563194a22a2a192 = new ArrayList<>();

      while (arg1_ma563194a22a2a192.hasAny()) {
         local3_1_ma563194a22a2a192.add(arg1_ma563194a22a2a192.getDatatypeFor(BlockById.INSTANCE));
      }

      BetterBlockPos local4_3_ma563194a22a2a192 = this.ctx.playerFeet();
      Component[] local5_4_ma563194a22a2a192 = local3_1_ma563194a22a2a192.stream()
         .flatMap(
            arg1_m37b47e22d083df61 -> this.ctx
               .worldData()
               .getCachedWorld()
               .getLocationsOf(
                  BuiltInRegistries.BLOCK.getKey(arg1_m37b47e22d083df61).getPath(),
                  Integer.MAX_VALUE,
                  local4_3_ma563194a22a2a192.x,
                  local4_3_ma563194a22a2a192.y,
                  4
               )
               .stream()
         )
         .map(BetterBlockPos::new)
         .map(this::positionToComponent)
         .toArray(Component[]::new);
      if (local5_4_ma563194a22a2a192.length > 0) {
         Arrays.asList(local5_4_ma563194a22a2a192).forEach(arg1_m101f96ff43bbf770 -> this.logDirect(arg1_m101f96ff43bbf770));
      } else {
         this.logDirect("No positions known, are you sure the blocks are cached?");
      }
   }

   @Override
   public Stream<String> tabComplete(String arg0_m94fd6c5b5ab94878, IArgConsumer arg1_m94fd6c5b5ab94878) throws CommandException {
      return new TabCompleteHelper()
         .append(CachedChunk.BLOCKS_TO_KEEP_TRACK_OF.stream().map(BuiltInRegistries.BLOCK::getKey).map(Object::toString))
         .filterPrefixNamespaced(arg1_m94fd6c5b5ab94878.getString())
         .sortAlphabetically()
         .stream();
   }

   private Component positionToComponent(BetterBlockPos arg0_m558b7693565a2d26) {
      String local2_1_m558b7693565a2d26 = String.format("%s %s %s", arg0_m558b7693565a2d26.x, arg0_m558b7693565a2d26.y, arg0_m558b7693565a2d26.z);
      String local3_2_m558b7693565a2d26 = String.format("%sgoal %s", IBaritoneChatControl.FORCE_COMMAND_PREFIX, local2_1_m558b7693565a2d26);
      MutableComponent local4_3_m558b7693565a2d26 = Component.literal(arg0_m558b7693565a2d26.toString());
      MutableComponent local5_4_m558b7693565a2d26 = Component.literal("Click to set goal to this position");
      local4_3_m558b7693565a2d26.setStyle(
         local4_3_m558b7693565a2d26.getStyle()
            .withColor(ChatFormatting.GRAY)
            .withInsertion(local2_1_m558b7693565a2d26)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, local3_2_m558b7693565a2d26))
            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, local5_4_m558b7693565a2d26))
      );
      return local4_3_m558b7693565a2d26;
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The find command searches through Baritone's cache and attempts to find the location of the block.",
         "Tab completion will suggest only cached blocks and uncached blocks can not be found.",
         "",
         "Usage:",
         "> find <block> [...] - Try finding the listed blocks"
      );
   }

   public FindCommand(IBaritone arg0_m926eae934d88c1cd) {
      super(arg0_m926eae934d88c1cd, "find");
   }

   @Override
   public String getShortDesc() {
      return "Find positions of a certain block";
   }
}
