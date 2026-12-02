package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.RelativeFile;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.command.exception.CommandInvalidTypeException;
import com.google.gson.JsonSyntaxException;
import java.io.File;
import java.nio.file.NoSuchFileException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ExploreFilterCommand extends Command {
   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "Apply an explore filter before using explore, which tells the explore process which chunks have been explored/not explored.",
         "",
         "The JSON file will follow this format: [{\"x\":0,\"z\":0},...]",
         "",
         "If 'invert' is specified, the chunks listed will be considered NOT explored, rather than explored.",
         "",
         "Usage:",
         "> explorefilter <path> [invert] - Load the JSON file referenced by the specified path. If invert is specified, it must be the literal word 'invert'."
      );
   }

   public ExploreFilterCommand(IBaritone arg0_ma49b6a19f77ea8e6) {
      super(arg0_ma49b6a19f77ea8e6, "explorefilter");
   }

   @Override
   public String getShortDesc() {
      return "Explore chunks from a json";
   }

   @Override
   public Stream<String> tabComplete(String arg0_m091fd4129004dc94, IArgConsumer arg1_m091fd4129004dc94) throws CommandException {
      return arg1_m091fd4129004dc94.hasExactlyOne()
         ? RelativeFile.tabComplete(arg1_m091fd4129004dc94, RelativeFile.gameDir(this.ctx.minecraft()))
         : Stream.empty();
   }

   @Override
   public void execute(String arg0_ma10b3d9351e510e7, IArgConsumer arg1_ma10b3d9351e510e7) throws CommandException {
      arg1_ma10b3d9351e510e7.requireMax(2);
      File local3_1_ma10b3d9351e510e7 = arg1_ma10b3d9351e510e7.getDatatypePost(
         RelativeFile.INSTANCE, this.ctx.minecraft().gameDirectory.getAbsoluteFile().getParentFile()
      );
      boolean local4_2_ma10b3d9351e510e7 = false;
      if (arg1_ma10b3d9351e510e7.hasAny()) {
         if (!arg1_ma10b3d9351e510e7.getString().equalsIgnoreCase("invert")) {
            throw new CommandInvalidTypeException(arg1_ma10b3d9351e510e7.consumed(), "either \"invert\" or nothing");
         }

         local4_2_ma10b3d9351e510e7 = true;
      }

      try {
         this.baritone.getExploreProcess().applyJsonFilter(local3_1_ma10b3d9351e510e7.toPath().toAbsolutePath(), local4_2_ma10b3d9351e510e7);
      } catch (NoSuchFileException local5_7_ma10b3d9351e510e7) {
         throw new CommandInvalidStateException("File not found");
      } catch (JsonSyntaxException local5_9_ma10b3d9351e510e7) {
         throw new CommandInvalidStateException("Invalid JSON syntax");
      } catch (Exception local5_11_ma10b3d9351e510e7) {
         throw new IllegalStateException(local5_11_ma10b3d9351e510e7);
      }

      this.logDirect(String.format("Explore filter applied. Inverted: %s", Boolean.toString(local4_2_ma10b3d9351e510e7)));
   }
}
