package net.minecraft.world.scores;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class Objective {
   private final Scoreboard scoreboard;
   private final String name;
   private final ObjectiveCriteria criteria;
   private Component displayName;
   private Component formattedDisplayName;
   private ObjectiveCriteria.RenderType renderType;
   private boolean displayAutoUpdate;
   @Nullable
   private NumberFormat numberFormat;

   public boolean displayAutoUpdate() {
      return this.displayAutoUpdate;
   }

   public void setDisplayName(Component arg0_m45bb3d9a140e270c) {
      this.displayName = arg0_m45bb3d9a140e270c;
      this.formattedDisplayName = this.createFormattedDisplayName();
      this.scoreboard.onObjectiveChanged(this);
   }

   public String getName() {
      return this.name;
   }

   public Scoreboard getScoreboard() {
      return this.scoreboard;
   }

   public ObjectiveCriteria getCriteria() {
      return this.criteria;
   }

   public Component getDisplayName() {
      return this.displayName;
   }

   @Nullable
   public NumberFormat numberFormat() {
      return this.numberFormat;
   }

   public void setDisplayAutoUpdate(boolean arg0_ma1766038f043d247) {
      this.displayAutoUpdate = arg0_ma1766038f043d247;
      this.scoreboard.onObjectiveChanged(this);
   }

   public Component getFormattedDisplayName() {
      return this.formattedDisplayName;
   }

   public void setNumberFormat(@Nullable NumberFormat arg0_mf915525e3905bc96) {
      this.numberFormat = arg0_mf915525e3905bc96;
      this.scoreboard.onObjectiveChanged(this);
   }

   public NumberFormat numberFormatOrDefault(NumberFormat arg0_m178ce3d748911cae) {
      return Objects.requireNonNullElse(this.numberFormat, arg0_m178ce3d748911cae);
   }

   public void setRenderType(ObjectiveCriteria.RenderType arg0_mf6a2cde733108038) {
      this.renderType = arg0_mf6a2cde733108038;
      this.scoreboard.onObjectiveChanged(this);
   }

   private Component createFormattedDisplayName() {
      return ComponentUtils.wrapInSquareBrackets(
         this.displayName
            .copy()
            .withStyle(
               arg0_m293272af7fd825ae -> arg0_m293272af7fd825ae.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(this.name)))
            )
      );
   }

   public Objective(
      Scoreboard arg0_m8742381765b8628d,
      String arg1_m8742381765b8628d,
      ObjectiveCriteria arg2_m8742381765b8628d,
      Component arg3_m8742381765b8628d,
      ObjectiveCriteria.RenderType arg4_m8742381765b8628d,
      boolean arg5_m8742381765b8628d,
      @Nullable NumberFormat arg6_m8742381765b8628d
   ) {
      this.scoreboard = arg0_m8742381765b8628d;
      this.name = arg1_m8742381765b8628d;
      this.criteria = arg2_m8742381765b8628d;
      this.displayName = arg3_m8742381765b8628d;
      this.formattedDisplayName = this.createFormattedDisplayName();
      this.renderType = arg4_m8742381765b8628d;
      this.displayAutoUpdate = arg5_m8742381765b8628d;
      this.numberFormat = arg6_m8742381765b8628d;
   }

   public ObjectiveCriteria.RenderType getRenderType() {
      return this.renderType;
   }
}
