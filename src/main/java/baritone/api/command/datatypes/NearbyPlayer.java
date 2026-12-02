package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public enum NearbyPlayer implements IDatatypeFor<Player> {
   INSTANCE;

   public Player get(IDatatypeContext arg0_m184486f57c2e90ce) throws CommandException {
      String local2_1_m184486f57c2e90ce = arg0_m184486f57c2e90ce.getConsumer().getString();
      return getPlayers(arg0_m184486f57c2e90ce)
         .stream()
         .filter(arg1_m860e4364ec4acef1 -> arg1_m860e4364ec4acef1.getName().getString().equalsIgnoreCase(local2_1_m184486f57c2e90ce))
         .findFirst()
         .orElse(null);
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m76da33f5012c8d84) throws CommandException {
      return new TabCompleteHelper()
         .append(getPlayers(arg0_m76da33f5012c8d84).stream().map(Player::getName).map(Component::getString))
         .filterPrefix(arg0_m76da33f5012c8d84.getConsumer().getString())
         .sortAlphabetically()
         .stream();
   }

   private static List<? extends Player> getPlayers(IDatatypeContext arg0_m2cd16272ba285e25) {
      return arg0_m2cd16272ba285e25.getBaritone().getPlayerContext().world().players();
   }
}
