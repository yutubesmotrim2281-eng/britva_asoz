package net.minecraft.network.chat;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.util.FormattedCharSequence;

public class MutableComponent implements Component {
   private final ComponentContents contents;
   private final List<Component> siblings;
   private Style style;
   private FormattedCharSequence visualOrderText = FormattedCharSequence.EMPTY;
   @Nullable
   private Language decomposedWith;

   public MutableComponent append(Component arg0_mc65a2066ec9ce0a7) {
      this.siblings.add(arg0_mc65a2066ec9ce0a7);
      return this;
   }

   @Override
   public List<Component> getSiblings() {
      return this.siblings;
   }

   MutableComponent(ComponentContents arg0_mcb6c72b4c0efd070, List<Component> arg1_mcb6c72b4c0efd070, Style arg2_mcb6c72b4c0efd070) {
      this.contents = arg0_mcb6c72b4c0efd070;
      this.siblings = arg1_mcb6c72b4c0efd070;
      this.style = arg2_mcb6c72b4c0efd070;
   }

   public static MutableComponent create(ComponentContents arg0_m1043a16557d638b8) {
      return new MutableComponent(arg0_m1043a16557d638b8, Lists.newArrayList(), Style.EMPTY);
   }

   @Override
   public boolean equals(Object arg0_m8c69e291a1808fad) {
      if (this == arg0_m8c69e291a1808fad) {
         return true;
      } else {
         return arg0_m8c69e291a1808fad instanceof MutableComponent local2_2_m8c69e291a1808fad
            ? this.contents.equals(local2_2_m8c69e291a1808fad.contents)
               && this.style.equals(local2_2_m8c69e291a1808fad.style)
               && this.siblings.equals(local2_2_m8c69e291a1808fad.siblings)
            : false;
      }
   }

   public MutableComponent withColor(int arg0_mca3cb8b7771f4377) {
      this.setStyle(this.getStyle().withColor(arg0_mca3cb8b7771f4377));
      return this;
   }

   public MutableComponent withStyle(ChatFormatting... arg0_m7476ad40be004133) {
      this.setStyle(this.getStyle().applyFormats(arg0_m7476ad40be004133));
      return this;
   }

   @Override
   public Style getStyle() {
      return this.style;
   }

   @Override
   public ComponentContents getContents() {
      return this.contents;
   }

   @Override
   public String toString() {
      StringBuilder local1_1_mb0b794ae5e320fd9 = new StringBuilder(this.contents.toString());
      boolean local2_4_mb0b794ae5e320fd9 = !this.style.isEmpty();
      boolean local3_7_mb0b794ae5e320fd9 = !this.siblings.isEmpty();
      if (local2_4_mb0b794ae5e320fd9 || local3_7_mb0b794ae5e320fd9) {
         local1_1_mb0b794ae5e320fd9.append('[');
         if (local2_4_mb0b794ae5e320fd9) {
            local1_1_mb0b794ae5e320fd9.append("style=");
            local1_1_mb0b794ae5e320fd9.append(this.style);
         }

         if (local2_4_mb0b794ae5e320fd9 && local3_7_mb0b794ae5e320fd9) {
            local1_1_mb0b794ae5e320fd9.append(", ");
         }

         if (local3_7_mb0b794ae5e320fd9) {
            local1_1_mb0b794ae5e320fd9.append("siblings=");
            local1_1_mb0b794ae5e320fd9.append(this.siblings);
         }

         local1_1_mb0b794ae5e320fd9.append(']');
      }

      return local1_1_mb0b794ae5e320fd9.toString();
   }

   public MutableComponent withStyle(UnaryOperator<Style> arg0_m0f6ef356859c3a98) {
      this.setStyle(arg0_m0f6ef356859c3a98.apply(this.getStyle()));
      return this;
   }

   public MutableComponent append(String arg0_m4cff94194e1cc1bc) {
      return arg0_m4cff94194e1cc1bc.isEmpty() ? this : this.append(Component.literal(arg0_m4cff94194e1cc1bc));
   }

   public MutableComponent withStyle(Style arg0_m8ac767846b295253) {
      this.setStyle(arg0_m8ac767846b295253.applyTo(this.getStyle()));
      return this;
   }

   public MutableComponent setStyle(Style arg0_mdbb65ce73b1de6d7) {
      this.style = arg0_mdbb65ce73b1de6d7;
      return this;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.contents, this.style, this.siblings);
   }

   public MutableComponent withStyle(ChatFormatting arg0_me8380bbc2ebfdadc) {
      this.setStyle(this.getStyle().applyFormat(arg0_me8380bbc2ebfdadc));
      return this;
   }

   @Override
   public FormattedCharSequence getVisualOrderText() {
      Language local1_1_md60c3549bfa5178f = Language.getInstance();
      if (this.decomposedWith != local1_1_md60c3549bfa5178f) {
         this.visualOrderText = local1_1_md60c3549bfa5178f.getVisualOrder(this);
         this.decomposedWith = local1_1_md60c3549bfa5178f;
      }

      return this.visualOrderText;
   }
}
