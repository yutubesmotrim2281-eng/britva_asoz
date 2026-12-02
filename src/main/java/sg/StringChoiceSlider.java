package sg;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class StringChoiceSlider extends AbstractSliderButton {
   private final String label;
   private final List<String> choices;
   private final Function<String, String> formatter;
   private final Consumer<String> onChanged;
   private int selectedIndex;

   @Override
   public void updateMessage() {
      this.setMessage(Component.literal(this.label + ": " + this.formatter.apply(this.choices.get(this.selectedIndex))));
   }

   public StringChoiceSlider(
      String label,
      List<String> choices,
      String selected,
      Function<String, String> formatter,
      Consumer<String> onChanged
   ) {
      super(0, 0, 150, 20, Component.empty(), 0.0);
      this.label = label;
      this.choices = choices;
      this.formatter = formatter;
      this.onChanged = onChanged;
      this.selectedIndex = Math.max(0, choices.indexOf(selected));
      this.value = choices.size() <= 1 ? 0.0 : (double)this.selectedIndex / (choices.size() - 1);
      this.updateMessage();
   }

   @Override
   protected void applyValue() {
      int newIndex = this.choices.size() <= 1 ? 0 : Mth.clamp((int)Math.round(this.value * (this.choices.size() - 1)), 0, this.choices.size() - 1);
      if (newIndex != this.selectedIndex) {
         this.selectedIndex = newIndex;
         this.onChanged.accept(this.choices.get(newIndex));
      }
   }
}
