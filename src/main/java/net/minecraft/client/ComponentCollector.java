package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.FormattedText;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ComponentCollector {
   private final List<FormattedText> parts = Lists.newArrayList();

   @Nullable
   public FormattedText getResult() {
      if (this.parts.isEmpty()) {
         return null;
      } else {
         return this.parts.size() == 1 ? this.parts.get(0) : FormattedText.composite(this.parts);
      }
   }

   public FormattedText getResultOrEmpty() {
      FormattedText var1 = this.getResult();
      return var1 != null ? var1 : FormattedText.EMPTY;
   }

   public void append(FormattedText var1) {
      this.parts.add(var1);
   }

   public void reset() {
      this.parts.clear();
   }
}
