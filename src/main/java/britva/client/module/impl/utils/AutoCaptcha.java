package britva.client.module.impl.utils;

import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSessionManager;
import britva.client.captcha.CaptchaRecognizer;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import javax.imageio.ImageIO;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class AutoCaptcha extends Module {
   private static final int Дт = 128;
   private static final int Д7 = 180;
   private static final long Iй = 900L;
   private static final long Iв = 600L;
   private static final int Дщ = 4;
   private static final double к3 = 250.0;
   private static final int ДЖ = 2;
   private CaptchaRecognizer recognizer;
   private boolean modelLoadFailed;
   private final Map<Object, AutoCaptcha.State> statesBySession = Collections.synchronizedMap(new WeakHashMap<>());
   private static final String MODULE_NAME = "AutoCaptcha";
   private static final String MODULE_DESCRIPTION = "Капча BotFilter";
   private static final String RUSSIAN_CAPTCHA_SEARCH_ALIAS = "капча";
   private static final String CAPTCHA_SEARCH_ALIAS = "captcha";
   private static final String BOTFILTER_SEARCH_ALIAS = "botfilter";
   private static final String MAP_SEARCH_ALIAS = "карта";
   private static final double MIN_CAPTCHA_ROOM_HEIGHT = 250.0;
   private static final double BARRIER_SAMPLE_OFFSET = 0.5;
   private static final String CAPTCHA_PROMPT_FRAGMENT = "введите номер с картинки";
   private static final String ACCEPTED_FRAGMENT = "проверка пройдена";
   private static final String WELCOME_FRAGMENT = "приятной игры";
   private static final String WRONG_CODE_FRAGMENT = "неверн";
   private static final String INCORRECT_CODE_FRAGMENT = "неправильн";
   private static final long REQUEST_DELAY_MILLIS = 900L;
   private static final String MODEL_LOAD_FAILURE_MESSAGE = "§c[AutoCaptcha] Модель не загрузилась — выключаюсь.";
   private static final long RETRY_DELAY_MILLIS = 600L;
   private static final String UNREADABLE_CAPTCHA_MESSAGE = "§c[AutoCaptcha] Прочитать не вышло, жду следующую капчу.";
   private static final String REJECTED_SHEET_NAME_FORMAT = "wrong_c%02d_%s_%d";
   private static final float CONFIDENCE_PERCENT_SCALE = 100.0F;
   private static final int INITIAL_MIN_COLUMN = Integer.MAX_VALUE;
   private static final int INITIAL_MAX_COLUMN = Integer.MIN_VALUE;
   private static final int INITIAL_MIN_ROW = Integer.MAX_VALUE;
   private static final int INITIAL_MAX_ROW = Integer.MIN_VALUE;
   private static final int RGB_MASK = 16777215;
   private static final String CAPTCHA_DIRECTORY = "captcha";
   private static final String HARD_CAPTCHAS_DIRECTORY = "hard";
   private static final int SAVED_RGB_MASK = 16777215;
   private static final String IMAGE_FORMAT = "png";

   @Override
   public void migrateSessionState(Object previousSessionKey, Object newSessionKey) {
      AutoCaptcha.State state = this.statesBySession.remove(previousSessionKey);
      if (state != null) {
         this.statesBySession.put(newSessionKey, state);
      }
   }

   private File hardCaptchasDirectory() {
      File directory = new File(new File(MinecraftAccess.clientDirectory, CAPTCHA_DIRECTORY), HARD_CAPTCHAS_DIRECTORY);
      if (!directory.exists()) {
         directory.mkdirs();
      }

      return directory;
   }

   private CaptchaRecognizer getRecognizer() {
      if (this.recognizer == null && !this.modelLoadFailed) {
         this.recognizer = CaptchaRecognizer.load();
         this.modelLoadFailed = this.recognizer == null;
      }

      return this.recognizer;
   }

   @Override
   public void onOwnerRevoked() {
      this.statesBySession.remove(BotSessionManager.getInstance().getCurrentOwnerKey());
   }

   private void saveSheet(AutoCaptcha.Sheet sheet, String fileStem) {
      int width = sheet.width();
      int height = sheet.height();
      BufferedImage image = new BufferedImage(width, height, 1);

      for (int y = 0; y < height; y++) {
         for (int x = 0; x < width; x++) {
            image.setRGB(
               x,
               y,
               MapColor.getColorFromPackedId(
                     sheet.pixels()[y * width + x] & 255
                  )
                  & SAVED_RGB_MASK
            );
         }
      }

      File imageFile = new File(this.hardCaptchasDirectory(), fileStem + ".png");

      try {
         ImageIO.write(image, IMAGE_FORMAT, imageFile);
      } catch (Exception writeFailure) {
         ClientChat.send("§c[AutoCaptcha] " + imageFile.getName() + " не записался: " + writeFailure);
      }
   }

   private void updateCaptchaState() {
      AutoCaptcha.State state = this.getState();
      long nowMillis = System.currentTimeMillis();
      if (state.acceptedPending) {
         state.acceptedPending = false;
         this.handleAttemptResult(state, true);
      }

      if (state.rejectedPending) {
         state.rejectedPending = false;
         this.handleAttemptResult(state, false);
      }

      if (!this.isInCaptchaRoom()) {
         state.requestPending = false;
         state.scheduledAtMillis = 0L;
         state.retryCount = 0;
      } else {
         if (state.requestPending) {
            state.requestPending = false;
            state.scheduledAtMillis = nowMillis + REQUEST_DELAY_MILLIS;
            state.retryCount = 0;
         }

         if (state.scheduledAtMillis != 0L && nowMillis >= state.scheduledAtMillis) {
            state.scheduledAtMillis = 0L;
            this.submitCaptcha(state, nowMillis);
         }
      }
   }

   private AutoCaptcha.State getState() {
      return this.statesBySession.computeIfAbsent(BotSessionManager.getInstance().getCurrentOwnerKey(), sessionKey -> new AutoCaptcha.State());
   }

   public AutoCaptcha() {
      super(MODULE_NAME, Category.Utils, -1, MODULE_DESCRIPTION);
      this.addSearchAliases(RUSSIAN_CAPTCHA_SEARCH_ALIAS, CAPTCHA_SEARCH_ALIAS, BOTFILTER_SEARCH_ALIAS, MAP_SEARCH_ALIAS);
      this.setSessionScoped(true);
   }

   private void handleAttemptResult(AutoCaptcha.State state, boolean accepted) {
      String code = state.submittedCode;
      AutoCaptcha.Sheet sheet = state.submittedSheet;
      float confidence = state.submittedConfidence;
      state.submittedCode = null;
      state.submittedSheet = null;
      if (code != null) {
         if (!accepted && sheet != null) {
            this.saveSheet(
               sheet,
               String.format(Locale.ROOT, REJECTED_SHEET_NAME_FORMAT, Math.round(confidence * CONFIDENCE_PERCENT_SCALE), code, System.currentTimeMillis())
            );
         }

         ClientChat.send(
            accepted
               ? "§a[AutoCaptcha] Код §f" + code + "§a принят."
               : "§e[AutoCaptcha] Код " + code + " не подошёл — жду следующую капчу."
         );
      }
   }

   private void submitCaptcha(AutoCaptcha.State state, long nowMillis) {
      AutoCaptcha.Sheet sheet = this.findCaptchaSheet();
      String code = "";
      if (sheet != null) {
         CaptchaRecognizer recognizer = this.getRecognizer();
         if (recognizer == null) {
            ClientChat.send(MODEL_LOAD_FAILURE_MESSAGE);
            BotSessionManager.getInstance().revokeCurrentModule(this);
            return;
         }

         code = recognizer.recognize(
            this.toRgbPixels(sheet.pixels()), sheet.width(), sheet.height()
         );
      }

      if (code.isEmpty()) {
         if (++state.retryCount < 4) {
            state.scheduledAtMillis = nowMillis + RETRY_DELAY_MILLIS;
         } else {
            ClientChat.send(UNREADABLE_CAPTCHA_MESSAGE);
            if (sheet != null) {
               this.saveSheet(sheet, "unread_" + nowMillis);
            }
         }
      } else {
         state.submittedCode = code;
         state.submittedSheet = sheet;
         state.submittedConfidence = this.getConfidence();
         if (mc.player != null && mc.player.connection != null) {
            mc.player.connection.sendChat(code);
         }

         ClientChat.send("§7[AutoCaptcha] отправил §f" + code);
      }
   }

   private float getConfidence() {
      return this.recognizer == null ? 0.0F : this.recognizer.getConfidence();
   }

   @Override
   public void onOwnerGranted() {
      this.statesBySession.remove(BotSessionManager.getInstance().getCurrentOwnerKey());
   }

   private boolean isInCaptchaRoom() {
      LocalPlayer player = mc.player;
      if (player != null && mc.level != null) {
         if (player.getY() <= MIN_CAPTCHA_ROOM_HEIGHT) {
            return false;
         }

         double feetY = player.getBoundingBox().minY;

         for (int depth = 1; depth <= 2; depth++) {
            BlockPos position = BlockPos.containing(
               player.getX(), feetY - depth + BARRIER_SAMPLE_OFFSET, player.getZ()
            );
            if (mc.level.getBlockState(position).is(Blocks.BARRIER)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private byte[] getMapPixels(MapId mapId) {
      if (mapId != null && mc.level != null) {
         MapItemSavedData mapData = mc.level.getMapData(mapId);
         return mapData != null && mapData.colors != null && mapData.colors.length >= 16384
            ? mapData.colors
            : null;
      } else {
         return null;
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.level != null && mc.player != null) {
         this.updateCaptchaState();
      }
   }

   private boolean isDarkMapPixel(byte packedMapColor) {
      int packedColor = packedMapColor & 255;
      if (packedColor >> 2 == 0) {
         return false;
      }

      int rgb = MapColor.getColorFromPackedId(packedColor);
      int red = rgb >> 16 & 0xFF;
      int green = rgb >> 8 & 0xFF;
      int blue = rgb & 0xFF;
      return (red * 30 + green * 59 + blue * 11) / 100 <= 180;
   }

   private void copyMapTile(
      byte[] sheetPixels, int sheetWidth, int tileColumn, int tileRow, byte[] tilePixels
   ) {
      for (int tileY = 0; tileY < 128; tileY++) {
         System.arraycopy(
            tilePixels,
            tileY * 128,
            sheetPixels,
            (tileRow * 128 + tileY) * sheetWidth + tileColumn * 128,
            128
         );
      }
   }

   private int countTileSeamMatches(byte[] sheetPixels, int sheetWidth, int sheetHeight, int tileColumns, int tileRows) {
      int matches = 0;

      for (int tileRow = 0; tileRow < tileRows; tileRow++) {
         for (int tileColumn = 0; tileColumn + 1 < tileColumns; tileColumn++) {
            int seamX = tileColumn * 128 + 128 - 1;

            for (int pixelY = tileRow * 128;
               pixelY < (tileRow + 1) * 128;
               pixelY++
            ) {
               if (this.isDarkMapPixel(sheetPixels[pixelY * sheetWidth + seamX])
                  == this.isDarkMapPixel(sheetPixels[pixelY * sheetWidth + seamX + 1])) {
                  matches++;
               }
            }
         }
      }

      for (int horizontalSeamRow = 0; horizontalSeamRow + 1 < tileRows; horizontalSeamRow++) {
         int seamY = horizontalSeamRow * 128 + 128 - 1;

         for (int pixelX = 0; pixelX < sheetWidth; pixelX++) {
            if (this.isDarkMapPixel(sheetPixels[seamY * sheetWidth + pixelX])
               == this.isDarkMapPixel(sheetPixels[(seamY + 1) * sheetWidth + pixelX])) {
               matches++;
            }
         }
      }

      return matches;
   }

   private byte[] rotateMapTile(byte[] pixels, int rotation, boolean clockwise) {
      byte[] rotatedPixels = pixels;
      int quarterTurns = clockwise ? rotation : (4 - rotation) % 4;

      for (int turn = 0; turn < quarterTurns; turn++) {
         byte[] nextPixels = new byte[16384];

         for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
               nextPixels[y * 128 + x] = rotatedPixels[x
                     * 128
                  + (127 - y)];
            }
         }

         rotatedPixels = nextPixels;
      }

      return rotatedPixels == pixels ? (byte[])pixels.clone() : rotatedPixels;
   }

   private MapId getMapId(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.get(DataComponents.MAP_ID) : null;
   }

   private AutoCaptcha.Sheet findCaptchaSheet() {
      if (mc.level != null && mc.player != null) {
         Direction facing = Direction.fromYRot(mc.player.getYRot()).getOpposite();
         Map<Integer, List<ItemFrame>> framesByWallDepth = new HashMap<>();

         for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof ItemFrame frame
               && frame.getDirection() == facing
               && this.getMapPixels(this.getMapId(frame.getItem())) != null) {
               BlockPos position = frame.blockPosition();
               int wallDepth = facing.getStepX() * position.getX()
                  + facing.getStepZ() * position.getZ();
               framesByWallDepth.computeIfAbsent(wallDepth, missingWallDepth -> new ArrayList<>())
                  .add(frame);
            }
         }

         List<ItemFrame> largestWall = null;

         for (List<ItemFrame> wallFrames : framesByWallDepth.values()) {
            if (largestWall == null || wallFrames.size() > largestWall.size()) {
               largestWall = wallFrames;
            }
         }

         return largestWall != null && !largestWall.isEmpty()
            ? this.assembleSheet(largestWall, facing)
            : null;
      } else {
         return null;
      }
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive()) {
         if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
            String chatText = chatPacket.content().getString().toLowerCase(Locale.ROOT);
            AutoCaptcha.State state = this.getState();
            if (chatText.contains(CAPTCHA_PROMPT_FRAGMENT)) {
               state.requestPending = true;
            } else if (chatText.contains(ACCEPTED_FRAGMENT) || chatText.contains(WELCOME_FRAGMENT)) {
               state.acceptedPending = true;
            } else if (chatText.contains(WRONG_CODE_FRAGMENT) || chatText.contains(INCORRECT_CODE_FRAGMENT)) {
               state.rejectedPending = true;
            }
         }
      }
   }

   private int[] toRgbPixels(byte[] mapPixels) {
      int[] rgbPixels = new int[mapPixels.length];

      for (int index = 0; index < rgbPixels.length; index++) {
         rgbPixels[index] = MapColor.getColorFromPackedId(mapPixels[index] & 255) & RGB_MASK;
      }

      return rgbPixels;
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.statesBySession.clear();
      if (this.recognizer != null) {
         this.recognizer.close();
         this.recognizer = null;
         this.modelLoadFailed = false;
      }
   }

   private AutoCaptcha.Sheet assembleSheet(List<ItemFrame> frames, Direction facing) {
      Direction columnDirection = facing.getCounterClockWise();
      int minColumn = INITIAL_MIN_COLUMN;
      int maxColumn = INITIAL_MAX_COLUMN;
      int minY = INITIAL_MIN_ROW;
      int maxY = INITIAL_MAX_ROW;

      for (ItemFrame boundsFrame : frames) {
         BlockPos boundsPosition = boundsFrame.blockPosition();
         int column = columnDirection.getStepX() * boundsPosition.getX()
            + columnDirection.getStepZ() * boundsPosition.getZ();
         minColumn = Math.min(minColumn, column);
         maxColumn = Math.max(maxColumn, column);
         minY = Math.min(minY, boundsPosition.getY());
         maxY = Math.max(maxY, boundsPosition.getY());
      }

      int columns = maxColumn - minColumn + 1;
      int rows = maxY - minY + 1;
      if (columns > 0 && rows > 0 && columns * rows <= 64) {
         int width = columns * 128;
         int height = rows * 128;
         byte[] clockwisePixels = new byte[width * height];
         byte[] counterClockwisePixels = new byte[width * height];

         for (ItemFrame frame : frames) {
            byte[] mapPixels = this.getMapPixels(this.getMapId(frame.getItem()));
            if (mapPixels != null) {
               BlockPos position = frame.blockPosition();
               int tileColumn = columnDirection.getStepX() * position.getX()
                  + columnDirection.getStepZ() * position.getZ()
                  - minColumn;
               int tileRow = maxY - position.getY();
               int rotation = frame.getRotation() % 4;
               this.copyMapTile(
                  clockwisePixels,
                  width,
                  tileColumn,
                  tileRow,
                  this.rotateMapTile(mapPixels, rotation, true)
               );
               this.copyMapTile(
                  counterClockwisePixels,
                  width,
                  tileColumn,
                  tileRow,
                  this.rotateMapTile(mapPixels, rotation, false)
               );
            }
         }

         int clockwiseMatches = this.countTileSeamMatches(
            clockwisePixels, width, height, columns, rows
         );
         int counterClockwiseMatches = this.countTileSeamMatches(
            counterClockwisePixels, width, height, columns, rows
         );
         byte[] pixels = clockwiseMatches >= counterClockwiseMatches
            ? clockwisePixels
            : counterClockwisePixels;
         return new AutoCaptcha.Sheet(
            pixels,
            width,
            height,
            columns,
            rows,
            frames.size(),
            facing.getName()
         );
      } else {
         return null;
      }
   }

   private record Sheet(byte[] pixels, int width, int height, int cols, int rows, int tiles, String facing) {
   }

   private static final class State {
      volatile boolean requestPending;
      volatile boolean acceptedPending;
      volatile boolean rejectedPending;
      long scheduledAtMillis;
      int retryCount;
      String submittedCode;
      AutoCaptcha.Sheet submittedSheet;
      float submittedConfidence;
   }
}
