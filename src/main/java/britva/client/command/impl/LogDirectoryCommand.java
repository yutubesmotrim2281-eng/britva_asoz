package britva.client.command.impl;

import britva.client.api.MinecraftAccess;
import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.File;
import java.util.List;

public final class LogDirectoryCommand implements MinecraftAccess, ClientCommand {
   private static final String COMMAND_NAME = "dir";
   private static final String DESCRIPTION = "папка с логами клиента";
   private static final String USAGE = ".dir";
   private static final String OS_NAME_PROPERTY = "os.name";
   private static final String WINDOWS_MARKER = "win";
   private static final String WINDOWS_OPEN_COMMAND = "explorer.exe";
   private static final String MAC_MARKER = "mac";
   private static final String MAC_OPEN_COMMAND = "open";
   private static final String LINUX_OPEN_COMMAND = "xdg-open";
   private static final String SUGGESTED_USAGE = ".dir";

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      if (!context.has(0)) {
         suggestions.add(SUGGESTED_USAGE);
      }
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   private static boolean openDirectory(File directory) {
      try {
         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.OPEN)) {
            Desktop.getDesktop().open(directory);
            return true;
         }
      } catch (Exception desktopOpenFailure) {
      }

      try {
         String osName = System.getProperty(OS_NAME_PROPERTY).toLowerCase();
         String absolutePath = directory.getAbsolutePath();
         if (osName.contains(WINDOWS_MARKER)) {
            new ProcessBuilder(WINDOWS_OPEN_COMMAND, absolutePath).start();
         } else if (osName.contains(MAC_MARKER)) {
            new ProcessBuilder(MAC_OPEN_COMMAND, absolutePath).start();
         } else {
            new ProcessBuilder(LINUX_OPEN_COMMAND, absolutePath).start();
         }

         return true;
      } catch (Exception processOpenFailure) {
         return false;
      }
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   @Override
   public void execute(CommandContext context) {
      File directory = clientDirectory;
      if (!directory.exists() && !directory.mkdirs()) {
         context.fail("Не смог создать папку: " + directory.getAbsolutePath());
      } else if (!openDirectory(directory)) {
         context.fail("Не смог открыть папку, вот путь: " + directory.getAbsolutePath());
      } else {
         context.ok("Открыл: " + directory.getAbsolutePath());
      }
   }
}
