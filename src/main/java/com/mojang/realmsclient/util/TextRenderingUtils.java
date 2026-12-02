package com.mojang.realmsclient.util;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TextRenderingUtils {
   private TextRenderingUtils() {
   }

   public static List<String> split(String arg0_me7f0421e936a1751, String arg1_me7f0421e936a1751) {
      if (arg1_me7f0421e936a1751.isEmpty()) {
         throw new IllegalArgumentException("Delimiter cannot be the empty string");
      }

      List<String> local2_2_me7f0421e936a1751 = Lists.newArrayList();
      int local3_3_me7f0421e936a1751 = 0;

      int local4_4_me7f0421e936a1751;
      while ((local4_4_me7f0421e936a1751 = arg0_me7f0421e936a1751.indexOf(arg1_me7f0421e936a1751, local3_3_me7f0421e936a1751)) != -1) {
         if (local4_4_me7f0421e936a1751 > local3_3_me7f0421e936a1751) {
            local2_2_me7f0421e936a1751.add(arg0_me7f0421e936a1751.substring(local3_3_me7f0421e936a1751, local4_4_me7f0421e936a1751));
         }

         local2_2_me7f0421e936a1751.add(arg1_me7f0421e936a1751);
         local3_3_me7f0421e936a1751 = local4_4_me7f0421e936a1751 + arg1_me7f0421e936a1751.length();
      }

      if (local3_3_me7f0421e936a1751 < arg0_me7f0421e936a1751.length()) {
         local2_2_me7f0421e936a1751.add(arg0_me7f0421e936a1751.substring(local3_3_me7f0421e936a1751));
      }

      return local2_2_me7f0421e936a1751;
   }

   @VisibleForTesting
   protected static List<String> lineBreak(String arg0_m479517402a23338c) {
      return Arrays.asList(arg0_m479517402a23338c.split("\\n"));
   }

   public static List<TextRenderingUtils.Line> decompose(String arg0_m058a90b3f59b0143, TextRenderingUtils.LineSegment... arg1_m058a90b3f59b0143) {
      return decompose(arg0_m058a90b3f59b0143, Arrays.asList(arg1_m058a90b3f59b0143));
   }

   private static List<TextRenderingUtils.Line> decompose(String arg0_mf0472a89fb9e736d, List<TextRenderingUtils.LineSegment> arg1_mf0472a89fb9e736d) {
      List<String> local2_1_mf0472a89fb9e736d = lineBreak(arg0_mf0472a89fb9e736d);
      return insertLinks(local2_1_mf0472a89fb9e736d, arg1_mf0472a89fb9e736d);
   }

   private static List<TextRenderingUtils.Line> insertLinks(List<String> arg0_m3462c30100ee570a, List<TextRenderingUtils.LineSegment> arg1_m3462c30100ee570a) {
      int local2_1_m3462c30100ee570a = 0;
      List<TextRenderingUtils.Line> local3_2_m3462c30100ee570a = Lists.newArrayList();

      for (String local5_4_m3462c30100ee570a : arg0_m3462c30100ee570a) {
         List<TextRenderingUtils.LineSegment> local6_5_m3462c30100ee570a = Lists.newArrayList();

         for (String local8_7_m3462c30100ee570a : split(local5_4_m3462c30100ee570a, "%link")) {
            if ("%link".equals(local8_7_m3462c30100ee570a)) {
               local6_5_m3462c30100ee570a.add(arg1_m3462c30100ee570a.get(local2_1_m3462c30100ee570a++));
            } else {
               local6_5_m3462c30100ee570a.add(TextRenderingUtils.LineSegment.text(local8_7_m3462c30100ee570a));
            }
         }

         local3_2_m3462c30100ee570a.add(new TextRenderingUtils.Line(local6_5_m3462c30100ee570a));
      }

      return local3_2_m3462c30100ee570a;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Line {
      public final List<TextRenderingUtils.LineSegment> segments;

      @Override
      public int hashCode() {
         return Objects.hash(this.segments);
      }

      @Override
      public String toString() {
         return "Line{segments=" + this.segments + "}";
      }

      @Override
      public boolean equals(Object arg0_me8b591df622f7fd7) {
         if (this == arg0_me8b591df622f7fd7) {
            return true;
         } else if (arg0_me8b591df622f7fd7 != null && this.getClass() == arg0_me8b591df622f7fd7.getClass()) {
            TextRenderingUtils.Line local2_2_me8b591df622f7fd7 = (TextRenderingUtils.Line)arg0_me8b591df622f7fd7;
            return Objects.equals(this.segments, local2_2_me8b591df622f7fd7.segments);
         } else {
            return false;
         }
      }

      Line(TextRenderingUtils.LineSegment... arg0_ma2cfd177206aee04) {
         this(Arrays.asList(arg0_ma2cfd177206aee04));
      }

      Line(List<TextRenderingUtils.LineSegment> arg0_m33a315f943831407) {
         this.segments = arg0_m33a315f943831407;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class LineSegment {
      private final String fullText;
      @Nullable
      private final String linkTitle;
      @Nullable
      private final String linkUrl;

      @VisibleForTesting
      protected static TextRenderingUtils.LineSegment text(String arg0_m736be63762b7e976) {
         return new TextRenderingUtils.LineSegment(arg0_m736be63762b7e976);
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.fullText, this.linkTitle, this.linkUrl);
      }

      public static TextRenderingUtils.LineSegment link(String arg0_m88e5f16513c10303, String arg1_m88e5f16513c10303) {
         return new TextRenderingUtils.LineSegment(null, arg0_m88e5f16513c10303, arg1_m88e5f16513c10303);
      }

      public boolean isLink() {
         return this.linkTitle != null;
      }

      private LineSegment(String arg0_m53efd46bcc114dc2, @Nullable String arg1_m53efd46bcc114dc2, @Nullable String arg2_m53efd46bcc114dc2) {
         this.fullText = arg0_m53efd46bcc114dc2;
         this.linkTitle = arg1_m53efd46bcc114dc2;
         this.linkUrl = arg2_m53efd46bcc114dc2;
      }

      @Override
      public boolean equals(Object arg0_m7b270bffe738800d) {
         if (this == arg0_m7b270bffe738800d) {
            return true;
         } else if (arg0_m7b270bffe738800d != null && this.getClass() == arg0_m7b270bffe738800d.getClass()) {
            TextRenderingUtils.LineSegment local2_2_m7b270bffe738800d = (TextRenderingUtils.LineSegment)arg0_m7b270bffe738800d;
            return Objects.equals(this.fullText, local2_2_m7b270bffe738800d.fullText)
               && Objects.equals(this.linkTitle, local2_2_m7b270bffe738800d.linkTitle)
               && Objects.equals(this.linkUrl, local2_2_m7b270bffe738800d.linkUrl);
         } else {
            return false;
         }
      }

      public String renderedText() {
         return this.isLink() ? this.linkTitle : this.fullText;
      }

      public String getLinkUrl() {
         if (!this.isLink()) {
            throw new IllegalStateException("Not a link: " + this);
         } else {
            return this.linkUrl;
         }
      }

      @Override
      public String toString() {
         return "Segment{fullText='" + this.fullText + "', linkTitle='" + this.linkTitle + "', linkUrl='" + this.linkUrl + "'}";
      }

      private LineSegment(String arg0_m8e161b2e217f9fbf) {
         this.fullText = arg0_m8e161b2e217f9fbf;
         this.linkTitle = null;
         this.linkUrl = null;
      }
   }
}
