package baritone.command.defaults;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.cache.IWaypoint;
import baritone.api.cache.IWorldData;
import baritone.api.cache.Waypoint;
import baritone.api.command.Command;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.ForWaypoints;
import baritone.api.command.datatypes.RelativeBlockPos;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.helpers.Paginator;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

public class WaypointsCommand extends Command {
   private Map<IWorldData, List<IWaypoint>> deletedWaypoints = new HashMap<>();

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The waypoint command allows you to manage Baritone's waypoints.",
         "",
         "Waypoints can be used to mark positions for later. Waypoints are each given a tag and an optional name.",
         "",
         "Note that the info, delete, and goal commands let you specify a waypoint by tag. If there is more than one waypoint with a certain tag, then they will let you select which waypoint you mean.",
         "",
         "Missing arguments for the save command use the USER tag, creating an unnamed waypoint and your current position as defaults.",
         "",
         "Usage:",
         "> wp [l/list] - List all waypoints.",
         "> wp <l/list> <tag> - List all waypoints by tag.",
         "> wp <s/save> - Save an unnamed USER waypoint at your current position",
         "> wp <s/save> [tag] [name] [pos] - Save a waypoint with the specified tag, name and position.",
         "> wp <i/info/show> <tag/name> - Show info on a waypoint by tag or name.",
         "> wp <d/delete> <tag/name> - Delete a waypoint by tag or name.",
         "> wp <restore> <n> - Restore the last n deleted waypoints.",
         "> wp <c/clear> <tag> - Delete all waypoints with the specified tag.",
         "> wp <g/goal> <tag/name> - Set a goal to a waypoint by tag or name.",
         "> wp <goto> <tag/name> - Set a goal to a waypoint by tag or name and start pathing."
      );
   }

   @Override
   public void execute(String arg0_mae56960652313590, IArgConsumer arg1_mae56960652313590) throws CommandException {
      WaypointsCommand.Action local3_3_mae56960652313590 = arg1_mae56960652313590.hasAny()
         ? WaypointsCommand.Action.getByName(arg1_mae56960652313590.getString())
         : WaypointsCommand.Action.LIST;
      if (local3_3_mae56960652313590 == null) {
         throw new CommandInvalidTypeException(arg1_mae56960652313590.consumed(), "an action");
      }

      BiFunction<IWaypoint, WaypointsCommand.Action, Component> local4_5_mae56960652313590 = (arg1_m4dd1b2f6f4dc9ba4, arg2_m4dd1b2f6f4dc9ba4) -> {
         MutableComponent local3_1_m4dd1b2f6f4dc9ba4 = Component.literal("");
         MutableComponent local4_2_m4dd1b2f6f4dc9ba4 = Component.literal(arg1_m4dd1b2f6f4dc9ba4.getTag().name() + " ");
         local4_2_m4dd1b2f6f4dc9ba4.setStyle(local4_2_m4dd1b2f6f4dc9ba4.getStyle().withColor(ChatFormatting.GRAY));
         String local5_3_m4dd1b2f6f4dc9ba4 = arg1_m4dd1b2f6f4dc9ba4.getName();
         MutableComponent local6_6_m4dd1b2f6f4dc9ba4 = Component.literal(!local5_3_m4dd1b2f6f4dc9ba4.isEmpty() ? local5_3_m4dd1b2f6f4dc9ba4 : "<empty>");
         local6_6_m4dd1b2f6f4dc9ba4.setStyle(
            local6_6_m4dd1b2f6f4dc9ba4.getStyle().withColor(!local5_3_m4dd1b2f6f4dc9ba4.isEmpty() ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY)
         );
         MutableComponent local7_9_m4dd1b2f6f4dc9ba4 = Component.literal(" @ " + new Date(arg1_m4dd1b2f6f4dc9ba4.getCreationTimestamp()));
         local7_9_m4dd1b2f6f4dc9ba4.setStyle(local7_9_m4dd1b2f6f4dc9ba4.getStyle().withColor(ChatFormatting.DARK_GRAY));
         local3_1_m4dd1b2f6f4dc9ba4.append(local4_2_m4dd1b2f6f4dc9ba4);
         local3_1_m4dd1b2f6f4dc9ba4.append(local6_6_m4dd1b2f6f4dc9ba4);
         local3_1_m4dd1b2f6f4dc9ba4.append(local7_9_m4dd1b2f6f4dc9ba4);
         local3_1_m4dd1b2f6f4dc9ba4.setStyle(
            local3_1_m4dd1b2f6f4dc9ba4.getStyle()
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to select")))
               .withClickEvent(
                  new ClickEvent(
                     ClickEvent.Action.RUN_COMMAND,
                     String.format(
                        "%s%s %s %s @ %d",
                        IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                        arg0_mae56960652313590,
                        arg2_m4dd1b2f6f4dc9ba4.names[0],
                        arg1_m4dd1b2f6f4dc9ba4.getTag().getName(),
                        arg1_m4dd1b2f6f4dc9ba4.getCreationTimestamp()
                     )
                  )
               )
         );
         return local3_1_m4dd1b2f6f4dc9ba4;
      };
      Function<IWaypoint, Component> local5_6_mae56960652313590 = arg2_m901d472f36729b18 -> local4_5_mae56960652313590.apply(
         arg2_m901d472f36729b18, local3_3_mae56960652313590 == WaypointsCommand.Action.LIST ? WaypointsCommand.Action.INFO : local3_3_mae56960652313590
      );
      if (local3_3_mae56960652313590 == WaypointsCommand.Action.LIST) {
         IWaypoint.Tag local6_9_mae56960652313590 = arg1_mae56960652313590.hasAny() ? IWaypoint.Tag.getByName(arg1_mae56960652313590.peekString()) : null;
         if (local6_9_mae56960652313590 != null) {
            arg1_mae56960652313590.get();
         }

         IWaypoint[] local7_13_mae56960652313590 = local6_9_mae56960652313590 != null
            ? ForWaypoints.getWaypointsByTag(this.baritone, local6_9_mae56960652313590)
            : ForWaypoints.getWaypoints(this.baritone);
         if (local7_13_mae56960652313590.length <= 0) {
            arg1_mae56960652313590.requireMax(0);
            throw new CommandInvalidStateException(local6_9_mae56960652313590 != null ? "No waypoints found by that tag" : "No waypoints found");
         }

         arg1_mae56960652313590.requireMax(1);
         Paginator.paginate(
            arg1_mae56960652313590,
            local7_13_mae56960652313590,
            () -> this.logDirect(
               local6_9_mae56960652313590 != null ? String.format("All waypoints by tag %s:", local6_9_mae56960652313590.name()) : "All waypoints:"
            ),
            local5_6_mae56960652313590,
            String.format(
               "%s%s %s%s",
               IBaritoneChatControl.FORCE_COMMAND_PREFIX,
               arg0_mae56960652313590,
               local3_3_mae56960652313590.names[0],
               local6_9_mae56960652313590 != null ? " " + local6_9_mae56960652313590.getName() : ""
            )
         );
      } else if (local3_3_mae56960652313590 == WaypointsCommand.Action.SAVE) {
         IWaypoint.Tag local6_24_mae56960652313590 = arg1_mae56960652313590.hasAny() ? IWaypoint.Tag.getByName(arg1_mae56960652313590.peekString()) : null;
         if (local6_24_mae56960652313590 == null) {
            local6_24_mae56960652313590 = IWaypoint.Tag.USER;
         } else {
            arg1_mae56960652313590.get();
         }

         String local7_30_mae56960652313590 = !arg1_mae56960652313590.hasExactlyOne() && !arg1_mae56960652313590.hasExactly(4)
            ? ""
            : arg1_mae56960652313590.getString();
         BetterBlockPos local8_33_mae56960652313590 = arg1_mae56960652313590.hasAny()
            ? arg1_mae56960652313590.getDatatypePost(RelativeBlockPos.INSTANCE, this.ctx.playerFeet())
            : this.ctx.playerFeet();
         arg1_mae56960652313590.requireMax(0);
         IWaypoint local9_34_mae56960652313590 = new Waypoint(local7_30_mae56960652313590, local6_24_mae56960652313590, local8_33_mae56960652313590);
         ForWaypoints.waypoints(this.baritone).addWaypoint(local9_34_mae56960652313590);
         MutableComponent local10_35_mae56960652313590 = Component.literal("Waypoint added: ");
         local10_35_mae56960652313590.setStyle(local10_35_mae56960652313590.getStyle().withColor(ChatFormatting.GRAY));
         local10_35_mae56960652313590.append(local4_5_mae56960652313590.apply(local9_34_mae56960652313590, WaypointsCommand.Action.INFO));
         this.logDirect(local10_35_mae56960652313590);
      } else if (local3_3_mae56960652313590 == WaypointsCommand.Action.CLEAR) {
         arg1_mae56960652313590.requireMax(1);
         String local6_38_mae56960652313590 = arg1_mae56960652313590.getString();
         IWaypoint.Tag local7_39_mae56960652313590 = IWaypoint.Tag.getByName(local6_38_mae56960652313590);
         if (local7_39_mae56960652313590 == null) {
            throw new CommandInvalidStateException("Invalid tag, \"" + local6_38_mae56960652313590 + "\"");
         }

         IWaypoint[] local8_41_mae56960652313590 = ForWaypoints.getWaypointsByTag(this.baritone, local7_39_mae56960652313590);

         for (IWaypoint local12_43_mae56960652313590 : local8_41_mae56960652313590) {
            ForWaypoints.waypoints(this.baritone).removeWaypoint(local12_43_mae56960652313590);
         }

         this.deletedWaypoints
            .computeIfAbsent(this.baritone.getWorldProvider().getCurrentWorld(), arg0_m2725ac59fbb9be2e -> new ArrayList<>())
            .addAll(Arrays.asList(local8_41_mae56960652313590));
         MutableComponent local9_46_mae56960652313590 = Component.literal(
            String.format("Cleared %d waypoints, click to restore them", local8_41_mae56960652313590.length)
         );
         local9_46_mae56960652313590.setStyle(
            local9_46_mae56960652313590.getStyle()
               .withClickEvent(
                  new ClickEvent(
                     ClickEvent.Action.RUN_COMMAND,
                     String.format(
                        "%s%s restore @ %s",
                        IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                        arg0_mae56960652313590,
                        Stream.of(local8_41_mae56960652313590)
                           .map(arg0_m5ac6945d811cd3fa -> Long.toString(arg0_m5ac6945d811cd3fa.getCreationTimestamp()))
                           .collect(Collectors.joining(" "))
                     )
                  )
               )
         );
         this.logDirect(local9_46_mae56960652313590);
      } else if (local3_3_mae56960652313590 == WaypointsCommand.Action.RESTORE) {
         List<IWaypoint> local6_49_mae56960652313590 = new ArrayList<>();
         List<IWaypoint> local7_50_mae56960652313590 = this.deletedWaypoints
            .getOrDefault(this.baritone.getWorldProvider().getCurrentWorld(), Collections.emptyList());
         if (!arg1_mae56960652313590.peekString().equals("@")) {
            arg1_mae56960652313590.requireExactly(1);
            int local8_58_mae56960652313590 = local7_50_mae56960652313590.size();
            int local9_59_mae56960652313590 = Math.min(local8_58_mae56960652313590, arg1_mae56960652313590.getAs(Integer.class));
            local6_49_mae56960652313590 = new ArrayList<>(
               local7_50_mae56960652313590.subList(local8_58_mae56960652313590 - local9_59_mae56960652313590, local8_58_mae56960652313590)
            );
         } else {
            arg1_mae56960652313590.get();

            while (arg1_mae56960652313590.hasAny()) {
               long local8_52_mae56960652313590 = arg1_mae56960652313590.getAs(Long.class);

               for (IWaypoint local11_54_mae56960652313590 : local7_50_mae56960652313590) {
                  if (local11_54_mae56960652313590.getCreationTimestamp() == local8_52_mae56960652313590) {
                     local6_49_mae56960652313590.add(local11_54_mae56960652313590);
                     break;
                  }
               }
            }
         }

         local6_49_mae56960652313590.forEach(ForWaypoints.waypoints(this.baritone)::addWaypoint);
         local7_50_mae56960652313590.removeIf(local6_49_mae56960652313590::contains);
         this.logDirect(String.format("Restored %d waypoints", local6_49_mae56960652313590.size()));
      } else {
         IWaypoint[] local6_63_mae56960652313590 = arg1_mae56960652313590.getDatatypeFor(ForWaypoints.INSTANCE);
         IWaypoint local7_64_mae56960652313590 = null;
         if (arg1_mae56960652313590.hasAny() && arg1_mae56960652313590.peekString().equals("@")) {
            arg1_mae56960652313590.requireExactly(2);
            arg1_mae56960652313590.get();
            long local8_65_mae56960652313590 = arg1_mae56960652313590.getAs(Long.class);

            for (IWaypoint local13_67_mae56960652313590 : local6_63_mae56960652313590) {
               if (local13_67_mae56960652313590.getCreationTimestamp() == local8_65_mae56960652313590) {
                  local7_64_mae56960652313590 = local13_67_mae56960652313590;
                  break;
               }
            }

            if (local7_64_mae56960652313590 == null) {
               throw new CommandInvalidStateException("Timestamp was specified but no waypoint was found");
            }
         } else {
            switch (local6_63_mae56960652313590.length) {
               case 0:
                  throw new CommandInvalidStateException("No waypoints found");
               case 1:
                  local7_64_mae56960652313590 = local6_63_mae56960652313590[0];
            }
         }

         if (local7_64_mae56960652313590 == null) {
            arg1_mae56960652313590.requireMax(1);
            Paginator.paginate(
               arg1_mae56960652313590,
               local6_63_mae56960652313590,
               () -> this.logDirect("Multiple waypoints were found:"),
               local5_6_mae56960652313590,
               String.format(
                  "%s%s %s %s",
                  IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                  arg0_mae56960652313590,
                  local3_3_mae56960652313590.names[0],
                  arg1_mae56960652313590.consumedString()
               )
            );
         } else if (local3_3_mae56960652313590 == WaypointsCommand.Action.INFO) {
            this.logDirect(local5_6_mae56960652313590.apply(local7_64_mae56960652313590));
            this.logDirect(String.format("Position: %s", local7_64_mae56960652313590.getLocation()));
            MutableComponent local8_76_mae56960652313590 = Component.literal("Click to delete this waypoint");
            local8_76_mae56960652313590.setStyle(
               local8_76_mae56960652313590.getStyle()
                  .withClickEvent(
                     new ClickEvent(
                        ClickEvent.Action.RUN_COMMAND,
                        String.format(
                           "%s%s delete %s @ %d",
                           IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                           arg0_mae56960652313590,
                           local7_64_mae56960652313590.getTag().getName(),
                           local7_64_mae56960652313590.getCreationTimestamp()
                        )
                     )
                  )
            );
            MutableComponent local9_77_mae56960652313590 = Component.literal("Click to set goal to this waypoint");
            local9_77_mae56960652313590.setStyle(
               local9_77_mae56960652313590.getStyle()
                  .withClickEvent(
                     new ClickEvent(
                        ClickEvent.Action.RUN_COMMAND,
                        String.format(
                           "%s%s goal %s @ %d",
                           IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                           arg0_mae56960652313590,
                           local7_64_mae56960652313590.getTag().getName(),
                           local7_64_mae56960652313590.getCreationTimestamp()
                        )
                     )
                  )
            );
            MutableComponent local10_78_mae56960652313590 = Component.literal("Click to show a command to recreate this waypoint");
            local10_78_mae56960652313590.setStyle(
               local10_78_mae56960652313590.getStyle()
                  .withClickEvent(
                     new ClickEvent(
                        ClickEvent.Action.SUGGEST_COMMAND,
                        String.format(
                           "%s%s save %s %s %s %s %s",
                           Baritone.settings().prefix.value,
                           arg0_mae56960652313590,
                           local7_64_mae56960652313590.getTag().getName(),
                           local7_64_mae56960652313590.getName(),
                           local7_64_mae56960652313590.getLocation().x,
                           local7_64_mae56960652313590.getLocation().y,
                           local7_64_mae56960652313590.getLocation().z
                        )
                     )
                  )
            );
            MutableComponent local11_79_mae56960652313590 = Component.literal("Click to return to the waypoints list");
            local11_79_mae56960652313590.setStyle(
               local11_79_mae56960652313590.getStyle()
                  .withClickEvent(
                     new ClickEvent(
                        ClickEvent.Action.RUN_COMMAND, String.format("%s%s list", IBaritoneChatControl.FORCE_COMMAND_PREFIX, arg0_mae56960652313590)
                     )
                  )
            );
            this.logDirect(local8_76_mae56960652313590);
            this.logDirect(local9_77_mae56960652313590);
            this.logDirect(local10_78_mae56960652313590);
            this.logDirect(local11_79_mae56960652313590);
         } else if (local3_3_mae56960652313590 == WaypointsCommand.Action.DELETE) {
            ForWaypoints.waypoints(this.baritone).removeWaypoint(local7_64_mae56960652313590);
            this.deletedWaypoints
               .computeIfAbsent(this.baritone.getWorldProvider().getCurrentWorld(), arg0_m2d8dbef6538c0559 -> new ArrayList<>())
               .add(local7_64_mae56960652313590);
            MutableComponent local8_82_mae56960652313590 = Component.literal("That waypoint has successfully been deleted, click to restore it");
            local8_82_mae56960652313590.setStyle(
               local8_82_mae56960652313590.getStyle()
                  .withClickEvent(
                     new ClickEvent(
                        ClickEvent.Action.RUN_COMMAND,
                        String.format(
                           "%s%s restore @ %s",
                           IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                           arg0_mae56960652313590,
                           local7_64_mae56960652313590.getCreationTimestamp()
                        )
                     )
                  )
            );
            this.logDirect(local8_82_mae56960652313590);
         } else if (local3_3_mae56960652313590 == WaypointsCommand.Action.GOAL) {
            Goal local8_85_mae56960652313590 = new GoalBlock(local7_64_mae56960652313590.getLocation());
            this.baritone.getCustomGoalProcess().setGoal(local8_85_mae56960652313590);
            this.logDirect(String.format("Goal: %s", local8_85_mae56960652313590));
         } else if (local3_3_mae56960652313590 == WaypointsCommand.Action.GOTO) {
            Goal local8_88_mae56960652313590 = new GoalBlock(local7_64_mae56960652313590.getLocation());
            this.baritone.getCustomGoalProcess().setGoalAndPath(local8_88_mae56960652313590);
            this.logDirect(String.format("Going to: %s", local8_88_mae56960652313590));
         }
      }
   }

   @Override
   public String getShortDesc() {
      return "Manage waypoints";
   }

   public WaypointsCommand(IBaritone arg0_m40871c8ea7d41291) {
      super(arg0_m40871c8ea7d41291, "waypoints", "waypoint", "wp");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m482b59fe5e243ac0, IArgConsumer arg1_m482b59fe5e243ac0) throws CommandException {
      if (arg1_m482b59fe5e243ac0.hasAny()) {
         if (arg1_m482b59fe5e243ac0.hasExactlyOne()) {
            return new TabCompleteHelper()
               .append(WaypointsCommand.Action.getAllNames())
               .sortAlphabetically()
               .filterPrefix(arg1_m482b59fe5e243ac0.getString())
               .stream();
         }

         WaypointsCommand.Action local3_2_m482b59fe5e243ac0 = WaypointsCommand.Action.getByName(arg1_m482b59fe5e243ac0.getString());
         if (arg1_m482b59fe5e243ac0.hasExactlyOne()) {
            if (local3_2_m482b59fe5e243ac0 != WaypointsCommand.Action.LIST
               && local3_2_m482b59fe5e243ac0 != WaypointsCommand.Action.SAVE
               && local3_2_m482b59fe5e243ac0 != WaypointsCommand.Action.CLEAR) {
               if (local3_2_m482b59fe5e243ac0 == WaypointsCommand.Action.RESTORE) {
                  return Stream.empty();
               }

               return arg1_m482b59fe5e243ac0.tabCompleteDatatype(ForWaypoints.INSTANCE);
            }

            return new TabCompleteHelper().append(IWaypoint.Tag.getAllNames()).sortAlphabetically().filterPrefix(arg1_m482b59fe5e243ac0.getString()).stream();
         }

         if (arg1_m482b59fe5e243ac0.has(3) && local3_2_m482b59fe5e243ac0 == WaypointsCommand.Action.SAVE) {
            arg1_m482b59fe5e243ac0.get();
            arg1_m482b59fe5e243ac0.get();
            return arg1_m482b59fe5e243ac0.tabCompleteDatatype(RelativeBlockPos.INSTANCE);
         }
      }

      return Stream.empty();
   }

   private enum Action {
      LIST("list", "get", "l"),
      CLEAR("clear", "c"),
      SAVE("save", "s"),
      INFO("info", "show", "i"),
      DELETE("delete", "d"),
      RESTORE("restore"),
      GOAL("goal", "g"),
      GOTO("goto");

      private final String[] names;

      Action(String... arg2_mec58009b159f42f6) {
         this.names = arg2_mec58009b159f42f6;
      }

      public static WaypointsCommand.Action getByName(String arg0_m717ee63be927f51e) {
         for (WaypointsCommand.Action local4_2_m717ee63be927f51e : values()) {
            for (String local8_4_m717ee63be927f51e : local4_2_m717ee63be927f51e.names) {
               if (local8_4_m717ee63be927f51e.equalsIgnoreCase(arg0_m717ee63be927f51e)) {
                  return local4_2_m717ee63be927f51e;
               }
            }
         }

         return null;
      }

      public static String[] getAllNames() {
         Set<String> local0_0_mf554d72b3af5b967 = new HashSet<>();

         for (WaypointsCommand.Action local4_2_mf554d72b3af5b967 : values()) {
            local0_0_mf554d72b3af5b967.addAll(Arrays.asList(local4_2_mf554d72b3af5b967.names));
         }

         return local0_0_mf554d72b3af5b967.toArray(new String[0]);
      }
   }
}
