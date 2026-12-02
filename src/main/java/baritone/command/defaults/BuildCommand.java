package baritone.command.defaults;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.RelativeBlockPos;
import baritone.api.command.datatypes.RelativeFile;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.utils.BetterBlockPos;
import baritone.utils.schematic.SchematicSystem;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Stream;
import org.apache.commons.io.FilenameUtils;

public class BuildCommand extends Command {
   private final File schematicsDir;

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "Build a schematic from a file.",
         "",
         "Usage:",
         "> build <filename> - Loads and builds '<filename>.schematic'",
         "> build <filename> <x> <y> <z> - Custom position"
      );
   }

   @Override
   public void execute(String arg0_md901b7cbe1d261aa, IArgConsumer arg1_md901b7cbe1d261aa) throws CommandException {
      File local3_1_md901b7cbe1d261aa = arg1_md901b7cbe1d261aa.getDatatypePost(RelativeFile.INSTANCE, this.schematicsDir).getAbsoluteFile();
      File local4_2_md901b7cbe1d261aa = local3_1_md901b7cbe1d261aa;
      if (FilenameUtils.getExtension(local4_2_md901b7cbe1d261aa.getAbsolutePath()).isEmpty()) {
         local4_2_md901b7cbe1d261aa = new File(local4_2_md901b7cbe1d261aa.getAbsolutePath() + "." + Baritone.settings().schematicFallbackExtension.value);
      }

      if (!local4_2_md901b7cbe1d261aa.exists()) {
         if (local3_1_md901b7cbe1d261aa.exists()) {
            throw new CommandInvalidStateException(
               String.format(
                  "Cannot load %s because I do not know which schematic format that is. Please rename the file to include the correct file extension.",
                  local4_2_md901b7cbe1d261aa
               )
            );
         } else {
            throw new CommandInvalidStateException("Cannot find " + local4_2_md901b7cbe1d261aa);
         }
      } else {
         if (!SchematicSystem.INSTANCE.getByFile(local4_2_md901b7cbe1d261aa).isPresent()) {
            StringJoiner local5_6_md901b7cbe1d261aa = new StringJoiner(", ");
            SchematicSystem.INSTANCE.getFileExtensions().forEach(local5_6_md901b7cbe1d261aa::add);
            throw new CommandInvalidStateException(
               String.format("Unsupported schematic format. Reckognized file extensions are: %s", local5_6_md901b7cbe1d261aa)
            );
         }

         BetterBlockPos local5_8_md901b7cbe1d261aa = this.ctx.playerFeet();
         BetterBlockPos local6_9_md901b7cbe1d261aa;
         if (arg1_md901b7cbe1d261aa.hasAny()) {
            arg1_md901b7cbe1d261aa.requireMax(3);
            local6_9_md901b7cbe1d261aa = arg1_md901b7cbe1d261aa.getDatatypePost(RelativeBlockPos.INSTANCE, local5_8_md901b7cbe1d261aa);
         } else {
            arg1_md901b7cbe1d261aa.requireMax(0);
            local6_9_md901b7cbe1d261aa = local5_8_md901b7cbe1d261aa;
         }

         boolean local7_12_md901b7cbe1d261aa = this.baritone
            .getBuilderProcess()
            .build(local4_2_md901b7cbe1d261aa.getName(), local4_2_md901b7cbe1d261aa, local6_9_md901b7cbe1d261aa);
         if (!local7_12_md901b7cbe1d261aa) {
            throw new CommandInvalidStateException("Couldn't load the schematic. Either your schematic is corrupt or this is a bug.");
         }

         this.logDirect(String.format("Successfully loaded schematic for building\nOrigin: %s", local6_9_md901b7cbe1d261aa));
      }
   }

   @Override
   public String getShortDesc() {
      return "Build a schematic";
   }

   @Override
   public Stream<String> tabComplete(String arg0_m3b1bef05fc7e0286, IArgConsumer arg1_m3b1bef05fc7e0286) throws CommandException {
      if (arg1_m3b1bef05fc7e0286.hasExactlyOne()) {
         return RelativeFile.tabComplete(arg1_m3b1bef05fc7e0286, this.schematicsDir);
      } else if (arg1_m3b1bef05fc7e0286.has(2)) {
         arg1_m3b1bef05fc7e0286.get();
         return arg1_m3b1bef05fc7e0286.tabCompleteDatatype(RelativeBlockPos.INSTANCE);
      } else {
         return Stream.empty();
      }
   }

   public BuildCommand(IBaritone arg0_mbfae4c4bd5d31b47) {
      super(arg0_mbfae4c4bd5d31b47, "build");
      this.schematicsDir = new File(arg0_mbfae4c4bd5d31b47.getPlayerContext().minecraft().gameDirectory, "schematics");
   }
}
