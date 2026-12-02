package britva.client.screen.changelog;

import britva.client.api.MinecraftAccess;
import britva.client.module.impl.player.AutoLooter;
import britva.client.render.GuiTransform;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import sg.ChangelogPanel;
import sg.ClientChangelog;
import sg.MenuWorldManager;
import sg.FpvDroneController;
import sg.ClientConsoleLog;
import sg.UiRenderer;
import sg.HudRenderCoordinator;

public final class ChangelogScreen extends Screen {
   private static final int QUIET_PERIOD_TICKS = 20;
   private static final int MAX_OPEN_ATTEMPTS = 3;
   private static boolean suppressedForSession;
   private static int openAttempts;
   private static int quietTicks;
   private final sg.ChangelogPanel renderer;
   private boolean confirmButtonPressed;
   private boolean draggingThumb;
   private boolean closing;
   private static final String TITLE = "Что нового";
   private static final String CURRENT_VERSION = "2.1";
   private static final String STATE_FILE_NAME = "changelog.json";
   private static final String SEEN_KEY_EXISTS = "seen";
   private static final String SEEN_KEY_READ = "seen";
   private static final String SEEN_KEY_WRITE = "seen";
   private static final String DISMISSED_VERSION = "2.1";
   private static final float ALPHA_SCALE = 255.0F;
   private static final String RENDERER_NOT_READY_MESSAGE = "changelog: движок худа не готов — окно закрыто, откроется, когда он поднимется";
   private static final String RETRY_MESSAGE = "покажу снова, как станет тихо";
   private static final String SUPPRESSED_MESSAGE = "в этом запуске больше не покажу";
   private static final double MOUSE_X_SCALE = 2.0;
   private static final double MOUSE_Y_SCALE = 2.0;
   private static final String NOT_NULL_MESSAGE_FORMAT = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
   private static final String GRAPHICS_PARAMETER_NAME = "g";
   private static final String NOT_NULL_OWNER = "britva/client/screen/changelog/ChangelogScreen";
   private static final String RENDER_METHOD_NAME = "render";
   private static final String RENDER_BACKGROUND_METHOD_NAME = "renderBackground";

   private float mouseX() {
      return (float)(this.minecraft.mouseHandler.xpos() / MOUSE_X_SCALE);
   }

   private static File stateFile() {
      return new File(MinecraftAccess.clientDirectory, STATE_FILE_NAME);
   }

   @Override
   public void renderBackground(
      @NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick
   ) {
      if (graphics == null) {
         throwNotNullViolation(1);
      }
   }

   @Override
   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double dragX, double dragY
   ) {
      if (this.draggingThumb) {
         this.renderer.dragScrollbarTo(this.mouseY());
      }

      return true;
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.closing) {
         switch (keyCode) {
            case 264:
               this.renderer.scrollLines(1);
               break;
            case 265:
               this.renderer.scrollLines(-1);
               break;
            case 266:
               this.renderer.scrollPages(-1);
               break;
            case 267:
               this.renderer.scrollPages(1);
               break;
            case 268:
               this.renderer.scrollToEnd(false);
               break;
            case 269:
               this.renderer.scrollToEnd(true);
               break;
            default:
               return super.keyPressed(keyCode, scanCode, modifiers);
         }
      }

      return true;
   }

   public static boolean isOpen() {
      return Minecraft.getInstance().screen instanceof ChangelogScreen;
   }

   private static sg.ChangelogPanel.Notes loadUnseenNotes() {
      String currentVersion = CURRENT_VERSION;
      String seenVersion = readSeenVersion();
      if (currentVersion.equals(seenVersion)) {
         return null;
      }

      sg.ChangelogPanel.Notes notes = sg.ChangelogPanel.parseVersionNotes(sg.ClientChangelog.getMarkdown(), currentVersion);
      if (notes == null) {
         sg.ClientConsoleLog.info("changelog: у версии " + currentVersion + " нет раздела в Changelog — окно не показано");
      }

      return notes;
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.closing && button == 0) {
         float scaledMouseY = this.mouseY();
         switch (this.renderer.hitTest(this.mouseX(), scaledMouseY)) {
            case CLOSE:
               this.dismiss();
               break;
            case BUTTON:
               if (this.renderer.canAcknowledge()) {
                  this.confirmButtonPressed = true;
               } else {
                  this.renderer.pulseButton();
               }
               break;
            case THUMB:
               this.draggingThumb = true;
               this.renderer.beginScrollbarDrag(scaledMouseY);
               break;
            case TRACK:
               this.renderer.scrollTrackAt(scaledMouseY);
         }

         return true;
      } else {
         return true;
      }
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button != 0) {
         return true;
      }

      if (this.draggingThumb) {
         this.draggingThumb = false;
         this.renderer.endScrollbarDrag();
      }

      if (this.confirmButtonPressed) {
         this.confirmButtonPressed = false;
         if (!this.closing && this.renderer.hitTest(this.mouseX(), this.mouseY()) == sg.ChangelogPanel.Part.BUTTON && this.renderer.canAcknowledge()) {
            this.dismiss();
         }
      }

      return true;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
      if (!this.closing) {
         this.renderer.onMouseWheel(verticalScroll);
      }

      return true;
   }

   public static void maybeOpenAfterQuietPeriod() {
      if (!suppressedForSession && openAttempts < 3) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null
            && minecraft.player != null
            && minecraft.getConnection() != null
            && minecraft.screen == null
            && minecraft.getOverlay() == null
            && !sg.MenuWorldManager.isRenderingMenuWorld()
            && !isPresentationBlocked()) {
            if (++quietTicks >= 20 && sg.UiRenderer.ensureInitialized()) {
               quietTicks = 0;
               sg.ChangelogPanel.Notes notes = loadUnseenNotes();
               if (notes == null) {
                  suppressedForSession = true;
               } else {
                  openAttempts++;
                  minecraft.setScreen(new ChangelogScreen(notes));
               }
            }
         } else {
            quietTicks = 0;
         }
      }
   }

   @Override
   public void removed() {
      if (!this.closing) {
         sg.ClientConsoleLog.info("changelog: окно перебил другой экран — " + (openAttempts < 3 ? RETRY_MESSAGE : SUPPRESSED_MESSAGE) + " (открывалось " + openAttempts + " из 3)");
      }
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (graphics == null) {
         throwNotNullViolation(0);
      }

      if (this.minecraft != null) {
         if (this.closing && this.renderer.isCloseFinished()) {
            this.minecraft.setScreen(null);
         } else {
            int backdropAlpha = Math.round(this.renderer.getMaximumDimAlpha() * ALPHA_SCALE);
            if (backdropAlpha > 0) {
               graphics.fill(0, 0, this.width, this.height, backdropAlpha << 24);
            }

            if (!sg.HudRenderCoordinator.beginOverlayPass(graphics)) {
               sg.ClientConsoleLog.error(RENDERER_NOT_READY_MESSAGE);
               this.closing = true;
               this.minecraft.setScreen(null);
            } else {
               GuiTransform.push();

               try {
                  this.renderer.setButtonPressed(this.confirmButtonPressed);
                  this.renderer
                     .render(
                        sg.HudRenderCoordinator.BACKEND, this.minecraft.getWindow().getWidth() / 2.0F, this.minecraft.getWindow().getHeight() / 2.0F, this.mouseX(), this.mouseY()
                     );
               } finally {
                  GuiTransform.pop();
                  sg.HudRenderCoordinator.endPass();
               }
            }
         }
      }
   }

   private ChangelogScreen(sg.ChangelogPanel.Notes notes) {
      super(Component.literal(TITLE));
      this.renderer = new sg.ChangelogPanel(notes);
   }

   private static void writeSeenVersion(String version) {
      File stateFile = stateFile();

      try {
         File parentDirectory = stateFile.getParentFile();
         if (parentDirectory != null) {
            parentDirectory.mkdirs();
         }

         JsonObject json = new JsonObject();
         json.addProperty(SEEN_KEY_WRITE, version);
         Files.writeString(stateFile.toPath(), json.toString(), StandardCharsets.UTF_8);
      } catch (Throwable writeFailure) {
         sg.ClientConsoleLog.error("changelog: " + stateFile.getName() + " не записан: " + writeFailure);
      }
   }

   private static String readSeenVersion() {
      File stateFile = stateFile();
      if (!stateFile.isFile()) {
         return null;
      }

      try {
         JsonElement json = JsonParser.parseString(Files.readString(stateFile.toPath(), StandardCharsets.UTF_8));
         if (json.isJsonObject() && json.getAsJsonObject().has(SEEN_KEY_EXISTS)) {
            return json.getAsJsonObject().get(SEEN_KEY_READ).getAsString();
         }
      } catch (Throwable readFailure) {
         sg.ClientConsoleLog.error("changelog: " + stateFile.getName() + " не прочитан: " + readFailure);
      }

      return null;
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   private void dismiss() {
      if (!this.closing) {
         this.closing = true;
         suppressedForSession = true;
         this.confirmButtonPressed = false;
         this.draggingThumb = false;
         this.renderer.beginClose();
         writeSeenVersion(DISMISSED_VERSION);
      }
   }

   private static boolean isPresentationBlocked() {
      if (sg.FpvDroneController.isCameraOwner()) {
         return true;
      }

      try {
         AutoLooter autoLooter = AutoLooter.INSTANCE.get();
         return autoLooter != null && autoLooter.isEnabled();
      } catch (Throwable moduleLookupFailure) {
         return false;
      }
   }

   private float mouseY() {
      return (float)(this.minecraft.mouseHandler.ypos() / MOUSE_Y_SCALE);
   }

   private static void throwNotNullViolation(int parameterIndex) {
      String messageFormat = NOT_NULL_MESSAGE_FORMAT;
      Object[] arguments = new Object[]{GRAPHICS_PARAMETER_NAME, NOT_NULL_OWNER, null};
      switch (parameterIndex) {
         case 0:
         default:
            arguments[2] = RENDER_METHOD_NAME;
            break;
         case 1:
            arguments[2] = RENDER_BACKGROUND_METHOD_NAME;
      }

      throw new IllegalArgumentException(String.format(messageFormat, arguments));
   }
}
