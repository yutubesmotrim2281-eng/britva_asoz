package baritone.command.defaults;

import baritone.KeepName;
import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.EntityClassById;
import baritone.api.command.datatypes.IDatatypeFor;
import baritone.api.command.datatypes.NearbyPlayer;
import baritone.api.command.exception.CommandErrorMessageException;
import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class FollowCommand extends Command {
   @Override
   public String getShortDesc() {
      return "Follow entity things";
   }

   public FollowCommand(IBaritone arg0_m955caa90c40c73f9) {
      super(arg0_m955caa90c40c73f9, "follow");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The follow command tells Baritone to follow certain kinds of entities.",
         "",
         "Usage:",
         "> follow entities - Follows all entities.",
         "> follow entity <entity1> <entity2> <...> - Follow certain entities (for example 'skeleton', 'horse' etc.)",
         "> follow players - Follow players",
         "> follow player <username1> <username2> <...> - Follow certain players"
      );
   }

   @Override
   public Stream<String> tabComplete(String arg0_md42660d6adaca1cb, IArgConsumer arg1_md42660d6adaca1cb) throws CommandException {
      if (arg1_md42660d6adaca1cb.hasExactlyOne()) {
         return new TabCompleteHelper()
            .append(FollowCommand.FollowGroup.class)
            .append(FollowCommand.FollowList.class)
            .filterPrefix(arg1_md42660d6adaca1cb.getString())
            .stream();
      }

      IDatatypeFor local3_2_md42660d6adaca1cb;
      try {
         local3_2_md42660d6adaca1cb = arg1_md42660d6adaca1cb.getEnum(FollowCommand.FollowList.class).datatype;
      } catch (NullPointerException local4_4_md42660d6adaca1cb) {
         return Stream.empty();
      }

      while (arg1_md42660d6adaca1cb.has(2)) {
         if (arg1_md42660d6adaca1cb.peekDatatypeOrNull(local3_2_md42660d6adaca1cb) == null) {
            return Stream.empty();
         }

         arg1_md42660d6adaca1cb.get();
      }

      return arg1_md42660d6adaca1cb.tabCompleteDatatype(local3_2_md42660d6adaca1cb);
   }

   @Override
   public void execute(String arg0_md2d0e672a95e11ef, IArgConsumer arg1_md2d0e672a95e11ef) throws CommandException {
      arg1_md2d0e672a95e11ef.requireMin(1);
      List<Entity> local5_1_md2d0e672a95e11ef = new ArrayList<>();
      List<EntityType> local6_2_md2d0e672a95e11ef = new ArrayList<>();
      FollowCommand.FollowGroup local3_3_md2d0e672a95e11ef;
      if (arg1_md2d0e672a95e11ef.hasExactlyOne()) {
         this.baritone.getFollowProcess().follow((local3_3_md2d0e672a95e11ef = arg1_md2d0e672a95e11ef.getEnum(FollowCommand.FollowGroup.class)).filter);
      } else {
         arg1_md2d0e672a95e11ef.requireMin(2);
         local3_3_md2d0e672a95e11ef = null;
         FollowCommand.FollowList local4_6_md2d0e672a95e11ef = arg1_md2d0e672a95e11ef.getEnum(FollowCommand.FollowList.class);

         while (arg1_md2d0e672a95e11ef.hasAny()) {
            Object local7_7_md2d0e672a95e11ef = arg1_md2d0e672a95e11ef.getDatatypeFor(local4_6_md2d0e672a95e11ef.datatype);
            if (local7_7_md2d0e672a95e11ef instanceof EntityType) {
               local6_2_md2d0e672a95e11ef.add((EntityType)local7_7_md2d0e672a95e11ef);
            } else if (local7_7_md2d0e672a95e11ef != null) {
               local5_1_md2d0e672a95e11ef.add((Entity)local7_7_md2d0e672a95e11ef);
            }
         }

         this.baritone
            .getFollowProcess()
            .follow(
               local6_2_md2d0e672a95e11ef.isEmpty()
                  ? local5_1_md2d0e672a95e11ef::contains
                  : arg1_md93f4219681a32d3 -> local6_2_md2d0e672a95e11ef.stream()
                     .anyMatch(arg1_mc8223cb3c5a1b219 -> arg1_md93f4219681a32d3.getType().equals(arg1_mc8223cb3c5a1b219))
            );
      }

      if (local3_3_md2d0e672a95e11ef != null) {
         this.logDirect(String.format("Following all %s", local3_3_md2d0e672a95e11ef.name().toLowerCase(Locale.US)));
      } else if (local6_2_md2d0e672a95e11ef.isEmpty()) {
         if (local5_1_md2d0e672a95e11ef.isEmpty()) {
            throw new FollowCommand.NoEntitiesException();
         }

         this.logDirect("Following these entities:");
         local5_1_md2d0e672a95e11ef.stream().map(Entity::toString).forEach(this::logDirect);
      } else {
         this.logDirect("Following these types of entities:");
         local6_2_md2d0e672a95e11ef.stream()
            .map(BuiltInRegistries.ENTITY_TYPE::getKey)
            .map(Objects::requireNonNull)
            .map(ResourceLocation::toString)
            .forEach(this::logDirect);
      }
   }

   @KeepName
   private enum FollowGroup {
      ENTITIES(LivingEntity.class::isInstance),
      PLAYERS(Player.class::isInstance);

      final Predicate<Entity> filter;

      FollowGroup(Predicate<Entity> arg2_m25b1811f450cc237) {
         this.filter = arg2_m25b1811f450cc237;
      }
   }

   @KeepName
   private enum FollowList {
      ENTITY(EntityClassById.INSTANCE),
      PLAYER(NearbyPlayer.INSTANCE);

      final IDatatypeFor datatype;

      FollowList(IDatatypeFor arg2_m5eb2baea23aee132) {
         this.datatype = arg2_m5eb2baea23aee132;
      }
   }

   public static class NoEntitiesException extends CommandErrorMessageException {
      protected NoEntitiesException() {
         super("No valid entities in range!");
      }
   }
}
