package sg;

import britva.client.chat.ClientChat;
import britva.client.command.impl.MemeSoundCommand;
import britva.client.event.Subscribe;
import britva.client.event.impl.RenderEvent;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class MemeCardRoulette {
   public static final sg.MemeCardRoulette INSTANCE = new sg.MemeCardRoulette();
   private static final String[] LABELS = new String[]{
      sg.MemeCardRoulette.BRITVA_USER_LABEL, sg.MemeCardRoulette.GAY_LABEL, sg.MemeCardRoulette.WEATHERVANE_LABEL, sg.MemeCardRoulette.PIONEER_LABEL, sg.MemeCardRoulette.PATRICK_LABEL, sg.MemeCardRoulette.BRITVA_OWNER_LABEL
   };
   private static final int Бж = 6;
   private static final float чШ = 64.0F;
   private static final float чд = 24.0F;
   private static final float Ьч = 200.0F;
   private static final float ЬЬ = 5.0F;
   private static final float ЬБ = 6.0F;
   private static final long чO = 500L;
   private static final long чф = 800L;
   private static final long чы = 350L;
   private static final long чь = 700L;
   private static final long ч必 = 5000L;
   private static final long ч0 = 500L;
   private sg.MemeCardRoulette.Phase phase = sg.MemeCardRoulette.Phase.IDLE;
   private long phaseStartedMillis = 0L;
   private long lastEliminationMillis = 0L;
   private final sg.MemeCardRoulette.Card[] cards = new sg.MemeCardRoulette.Card[6];
   private int remainingCards = 0;
   private int winnerIndex = -1;
   private static final float HUD_CENTER_X_DIVISOR = 4.0F;
   private static final float HUD_CENTER_Y_DIVISOR = 4.0F;
   private static final float APPEAR_DURATION_MILLIS_FLOAT = 500.0F;
   private static final float ELIMINATION_FADE_MILLIS_FLOAT = 350.0F;
   private static final long ELIMINATION_INTERVAL_MILLIS = 800L;
   private static final long WINNER_START_DELAY_MILLIS = 350L;
   private static final String RESULT_CHAT_MESSAGE = "Скиньте в наш дискорд, что вам выпало";
   private static final long WINNER_MOVE_DURATION_MILLIS = 700L;
   private static final long HOLD_DURATION_MILLIS = 5000L;
   private static final long OUTRO_DURATION_MILLIS = 500L;
   private static final float LAYOUT_FONT_SIZE = 14.0F;
   private static final float LAYOUT_LABEL_PADDING = 10.0F;
   private static final float LAYOUT_MIN_CARD_WIDTH = 64.0F;
   private static final float TOTAL_CARD_GAP_WIDTH = 120.0F;
   private static final float LAYOUT_IMAGE_WIDTH = 64.0F;
   private static final float LAYOUT_IMAGE_HALF_HEIGHT = 32.0F;
   private static final float CARD_GAP = 24.0F;
   private static final float CARD_VISIBLE_ALPHA_THRESHOLD = 0.001F;
   private static final float CARD_IMAGE_SIZE = 64.0F;
   private static final float WINNER_MOVE_DURATION_MILLIS_FLOAT = 700.0F;
   private static final float WINNER_START_SIZE = 64.0F;
   private static final float WINNER_END_SIZE = 200.0F;
   private static final float WINNER_START_WIDTH = 64.0F;
   private static final float WINNER_START_HEIGHT = 64.0F;
   private static final float WINNER_PERCENT = 100.0F;
   private static final float HELD_WINNER_SIZE = 200.0F;
   private static final float OUTRO_DURATION_MILLIS_FLOAT = 500.0F;
   private static final float OUTRO_WINNER_SIZE = 200.0F;
   private static final float DRAW_ALPHA_THRESHOLD = 0.001F;
   private static final float MAX_ALPHA = 255.0F;
   private static final float CARD_FONT_SIZE = 14.0F;
   private static final float LABEL_HORIZONTAL_PADDING = 10.0F;
   private static final float LABEL_VERTICAL_PADDING = 10.0F;
   private static final float LABEL_IMAGE_GAP = 6.0F;
   private static final float MIN_CARD_SCALE = 0.6F;
   private static final float ALPHA_CARD_SCALE_RANGE = 0.4F;
   private static final float LABEL_CORNER_RADIUS = 3.0F;
   private static final float LABEL_BACKGROUND_ALPHA = 170.0F;
   private static final float LABEL_TEXT_PADDING_X = 5.0F;
   private static final double PERCENT_MILLIS_PER_SECOND = 1000.0;
   private static final double PERCENT_SINE_NORMALIZATION = 2.0;
   private static final double PERCENT_SCALE = 100.0;
   private static final String BRITVA_USER_LABEL = "Ты бритва юзер на";
   private static final String GAY_LABEL = "Ты гей на";
   private static final String WEATHERVANE_LABEL = "Ты флюгер на";
   private static final String PIONEER_LABEL = "Ты пионер на";
   private static final String PATRICK_LABEL = "Ты патрик на";
   private static final String BRITVA_OWNER_LABEL = "Ты владелец бритвы на";

   private void setPhase(sg.MemeCardRoulette.Phase phase) {
      this.phase = phase;
      this.phaseStartedMillis = System.currentTimeMillis();
   }

   private int remainingCardIndex() {
      for (sg.MemeCardRoulette.Card card : this.cards) {
         if (card.active) {
            return card.index;
         }
      }

      return 0;
   }

   private static float easeOutCubic(float progress) {
      float remainingProgress = 1.0F - progress;
      return 1.0F - remainingProgress * remainingProgress * remainingProgress;
   }

   private void drawCards(GuiGraphics graphics, long nowMillis) {
      for (sg.MemeCardRoulette.Card card : this.cards) {
         if (!(card.alpha <= CARD_VISIBLE_ALPHA_THRESHOLD) || card.active) {
            this.drawCard(
               graphics,
               card,
               card.x,
               card.y,
               CARD_IMAGE_SIZE,
               card.alpha,
               this.cardPercent(card, nowMillis)
            );
         }
      }
   }

   public void stop() {
      this.phase = sg.MemeCardRoulette.Phase.IDLE;
      this.winnerIndex = -1;
      this.remainingCards = 0;
      MemeSoundCommand.cardRouletteActive = false;
   }

   private void eliminateRandomCard(long nowMillis) {
      int selectedActiveIndex = (int)(Math.random() * this.remainingCards);

      for (sg.MemeCardRoulette.Card card : this.cards) {
         if (card.active) {
            if (selectedActiveIndex == 0) {
               card.active = false;
               card.eliminatedMillis = nowMillis;
               card.percentOverride = 0;
               this.remainingCards--;
               return;
            }

            selectedActiveIndex--;
         }
      }
   }

   private static float lerp(float start, float end, float progress) {
      return start + (end - start) * progress;
   }

   private int cardPercent(sg.MemeCardRoulette.Card card, long nowMillis) {
      if (card.percentOverride >= 0) {
         return card.percentOverride;
      }

      double wave = Math.sin(nowMillis / PERCENT_MILLIS_PER_SECOND * card.sineFrequency + card.sinePhase);
      double normalizedWave = (wave + 1.0) / PERCENT_SINE_NORMALIZATION;
      return (int)Math.round(normalizedWave * PERCENT_SCALE);
   }

   private long phaseElapsedMillis() {
      return System.currentTimeMillis() - this.phaseStartedMillis;
   }

   private static float clamp01(float value) {
      return value < 0.0F ? 0.0F : (value > 1.0F ? 1.0F : value);
   }

   @Subscribe
   public void onHudRender(RenderEvent.HudRenderEvent.HudElementsRenderEvent event) {
      if (this.phase != sg.MemeCardRoulette.Phase.IDLE) {
         GuiGraphics graphics = event.getGraphics();
         long nowMillis = System.currentTimeMillis();
         Window window = Minecraft.getInstance().getWindow();
         float centerX = window.getScreenWidth() / HUD_CENTER_X_DIVISOR;
         float centerY = window.getScreenHeight() / HUD_CENTER_Y_DIVISOR;
         this.updatePhases(nowMillis);
         this.layoutCards(centerX, centerY);
         GuiTransform.withoutTransform(() -> {
            switch (this.phase) {
               case APPEAR:
               case ELIMINATING:
                  this.drawCards(graphics, nowMillis);
                  break;
               case WINNER_MOVE:
               case HOLD:
               case OUTRO:
                  this.drawWinner(graphics, centerX, centerY);
            }
         });
      }
   }

   private void drawWinner(GuiGraphics graphics, float centerX, float centerY) {
      sg.MemeCardRoulette.Card winner = this.cards[this.winnerIndex];
      long nowMillis = System.currentTimeMillis();
      float size;
      float x;
      float y;
      float alpha;
      int percent;
      if (this.phase == sg.MemeCardRoulette.Phase.WINNER_MOVE) {
         float moveProgress = easeOutCubic(clamp01((float)this.phaseElapsedMillis() / WINNER_MOVE_DURATION_MILLIS_FLOAT));
         size = lerp(WINNER_START_SIZE, WINNER_END_SIZE, moveProgress);
         float targetX = centerX - size / 2.0F;
         float targetY = centerY - size / 2.0F;
         float startX = winner.x - (size - WINNER_START_WIDTH) / 2.0F;
         float startY = winner.y - (size - WINNER_START_HEIGHT) / 2.0F;
         x = lerp(startX, targetX, moveProgress);
         y = lerp(startY, targetY, moveProgress);
         alpha = 1.0F;
         percent = Math.round(lerp(this.cardPercent(winner, nowMillis), WINNER_PERCENT, moveProgress));
      } else if (this.phase == sg.MemeCardRoulette.Phase.HOLD) {
         size = HELD_WINNER_SIZE;
         x = centerX - size / 2.0F;
         y = centerY - size / 2.0F;
         alpha = 1.0F;
         percent = 100;
      } else {
         float outroProgress = clamp01((float)this.phaseElapsedMillis() / OUTRO_DURATION_MILLIS_FLOAT);
         size = OUTRO_WINNER_SIZE;
         x = centerX - size / 2.0F;
         y = centerY - size / 2.0F;
         alpha = 1.0F - easeInCubic(outroProgress);
         percent = 100;
      }

      this.drawCard(
         graphics,
         winner,
         x,
         y,
         size,
         alpha,
         percent
      );
   }

   public boolean isActive() {
      return this.phase != sg.MemeCardRoulette.Phase.IDLE;
   }

   private static float easeInCubic(float progress) {
      return progress * progress * progress;
   }

   private void layoutCards(float centerX, float centerY) {
      FontRenderer font = Fonts.V8.get(LAYOUT_FONT_SIZE);
      float[] cardWidths = new float[6];
      float totalWidth = 0.0F;

      for (int cardIndex = 0; cardIndex < 6; cardIndex++) {
         String label = LABELS[cardIndex] + " 100%";
         float labelWidth = font.stringWidth(label) + LAYOUT_LABEL_PADDING;
         cardWidths[cardIndex] = Math.max(LAYOUT_MIN_CARD_WIDTH, labelWidth);
         totalWidth += cardWidths[cardIndex];
      }

      totalWidth += TOTAL_CARD_GAP_WIDTH;
      float nextX = centerX - totalWidth / 2.0F;

      for (int cardIndex = 0; cardIndex < 6; cardIndex++) {
         this.cards[cardIndex].layoutWidth = cardWidths[cardIndex];
         this.cards[cardIndex].x = nextX + (cardWidths[cardIndex] - LAYOUT_IMAGE_WIDTH) / 2.0F;
         this.cards[cardIndex].y = centerY - LAYOUT_IMAGE_HALF_HEIGHT;
         nextX += cardWidths[cardIndex] + CARD_GAP;
      }
   }

   public boolean start() {
      if (this.phase != sg.MemeCardRoulette.Phase.IDLE) {
         return false;
      }

      this.remainingCards = 6;
      this.winnerIndex = -1;

      for (int cardIndex = 0; cardIndex < 6; cardIndex++) {
         this.cards[cardIndex] = new sg.MemeCardRoulette.Card(cardIndex);
      }

      MemeSoundCommand.cardRouletteActive = true;
      this.setPhase(sg.MemeCardRoulette.Phase.APPEAR);
      return true;
   }

   private void drawCard(
      GuiGraphics graphics,
      sg.MemeCardRoulette.Card card,
      float x,
      float y,
      float size,
      float alpha,
      int percent
   ) {
      if (!(alpha <= DRAW_ALPHA_THRESHOLD)) {
         int alphaByte = Math.round(MAX_ALPHA * alpha);
         String label = LABELS[card.index] + " " + percent + "%";
         FontRenderer font = Fonts.V8.get(CARD_FONT_SIZE);
         float textWidth = font.stringWidth(label);
         float textHeight = font.fontHeight();
         float labelWidth = textWidth + LABEL_HORIZONTAL_PADDING;
         float labelHeight = textHeight + LABEL_VERTICAL_PADDING;
         float centerX = x + size / 2.0F;
         float labelX = centerX - labelWidth / 2.0F;
         float labelY = y - LABEL_IMAGE_GAP - labelHeight;
         float scaleOriginX = centerX;
         float scaleOriginY = y + size / 2.0F;
         float scale = MIN_CARD_SCALE + ALPHA_CARD_SCALE_RANGE * alpha;
         GuiTransform.pushScale(scaleOriginX, scaleOriginY, scale);

         try {
            sg.ShaderGuiDrawing.Rounded.draw(
               labelX,
               Math.round(labelY),
               labelWidth,
               labelHeight,
               LABEL_CORNER_RADIUS,
               ColorUtils.argb(29, 29, 29, Math.round(LABEL_BACKGROUND_ALPHA * alpha))
            );
            font.drawString(
               label,
               labelX + LABEL_TEXT_PADDING_X,
               labelY + (labelHeight - textHeight) / 2.0F,
               ColorUtils.argb(255, 255, 255, alphaByte)
            );
            String imagePath = "image/" + (card.index + 1) + ".png";
            sg.ShaderGuiDrawing.Texture.draw(
               imagePath,
               x,
               y,
               size,
               size,
               ColorUtils.argb(255, 255, 255, alphaByte)
            );
         } finally {
            GuiTransform.pop();
         }
      }
   }

   private MemeCardRoulette() {
   }

   private void updatePhases(long nowMillis) {
      switch (this.phase) {
         case APPEAR:
            float appearProgress = clamp01((float)this.phaseElapsedMillis() / APPEAR_DURATION_MILLIS_FLOAT);
            float appearAlpha = easeOutCubic(appearProgress);

            for (sg.MemeCardRoulette.Card card : this.cards) {
               if (card.active) {
                  card.alpha = appearAlpha;
               }
            }

            if (appearProgress >= 1.0F) {
               this.setPhase(sg.MemeCardRoulette.Phase.ELIMINATING);
               this.lastEliminationMillis = nowMillis;
            }
            break;
         case ELIMINATING:
            for (sg.MemeCardRoulette.Card card : this.cards) {
               if (!card.active && card.eliminatedMillis >= 0L) {
                  float eliminationProgress = clamp01((float)(nowMillis - card.eliminatedMillis) / ELIMINATION_FADE_MILLIS_FLOAT);
                  card.alpha = 1.0F - easeInCubic(eliminationProgress);
               }
            }

            if (this.remainingCards > 1 && nowMillis - this.lastEliminationMillis >= ELIMINATION_INTERVAL_MILLIS) {
               this.eliminateRandomCard(nowMillis);
               this.lastEliminationMillis = nowMillis;
            }

            if (this.remainingCards == 1 && nowMillis - this.lastEliminationMillis >= WINNER_START_DELAY_MILLIS) {
               this.winnerIndex = this.remainingCardIndex();
               this.cards[this.winnerIndex].percentOverride = -1;
               ClientChat.send(RESULT_CHAT_MESSAGE);
               this.setPhase(sg.MemeCardRoulette.Phase.WINNER_MOVE);
            }
            break;
         case WINNER_MOVE:
            if (this.phaseElapsedMillis() >= WINNER_MOVE_DURATION_MILLIS) {
               this.setPhase(sg.MemeCardRoulette.Phase.HOLD);
            }
            break;
         case HOLD:
            if (this.phaseElapsedMillis() >= HOLD_DURATION_MILLIS) {
               this.setPhase(sg.MemeCardRoulette.Phase.OUTRO);
            }
            break;
         case OUTRO:
            if (this.phaseElapsedMillis() >= OUTRO_DURATION_MILLIS) {
               this.stop();
            }
      }
   }

   private static final class Card {
      final int index;
      boolean active = true;
      float alpha = 0.0F;
      long eliminatedMillis;
      int percentOverride;
      final float sinePhase;
      final float sineFrequency;
      float x;
      float y;
      float layoutWidth;
      private static final long NOT_ELIMINATED_MILLIS = -1L;
      private static final double SINE_PHASE_PI = Math.PI;
      private static final double SINE_PHASE_PI_MULTIPLIER = 2.0;
      private static final float MIN_SINE_FREQUENCY = 0.6F;
      private static final float SINE_FREQUENCY_RANGE = 1.2F;

      Card(int index) {
         this.eliminatedMillis = NOT_ELIMINATED_MILLIS;
         this.percentOverride = -1;
         this.index = index;
         this.sinePhase = (float)(Math.random() * SINE_PHASE_PI * SINE_PHASE_PI_MULTIPLIER);
         this.sineFrequency = MIN_SINE_FREQUENCY + (float)Math.random() * SINE_FREQUENCY_RANGE;
      }
   }

   private enum Phase {
      IDLE,
      APPEAR,
      ELIMINATING,
      WINNER_MOVE,
      HOLD,
      OUTRO;
   }
}
