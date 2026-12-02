package com.mojang.blaze3d.preprocessor;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class GlslPreprocessor {
   private static final String C_COMMENT = "/\\*(?:[^*]|\\*+[^*/])*\\*+/";
   private static final String LINE_COMMENT = "//[^\\v]*";
   private static final Pattern REGEX_MOJ_IMPORT = Pattern.compile(
      "(#(?:/\\*(?:[^*]|\\*+[^*/])*\\*+/|\\h)*moj_import(?:/\\*(?:[^*]|\\*+[^*/])*\\*+/|\\h)*(?:\"(.*)\"|<(.*)>))"
   );
   private static final Pattern REGEX_VERSION = Pattern.compile("(#(?:/\\*(?:[^*]|\\*+[^*/])*\\*+/|\\h)*version(?:/\\*(?:[^*]|\\*+[^*/])*\\*+/|\\h)*(\\d+))\\b");
   private static final Pattern REGEX_ENDS_WITH_WHITESPACE = Pattern.compile("(?:^|\\v)(?:\\s|/\\*(?:[^*]|\\*+[^*/])*\\*+/|(//[^\\v]*))*\\z");

   private static boolean isDirectiveEnabled(String arg0_m31335636bd640ba0, Matcher arg1_m31335636bd640ba0) {
      return !isDirectiveDisabled(arg0_m31335636bd640ba0, arg1_m31335636bd640ba0, 0);
   }

   private static boolean isDirectiveDisabled(String arg0_m9c506717ea45a521, Matcher arg1_m9c506717ea45a521, int arg2_m9c506717ea45a521) {
      int local3_1_m9c506717ea45a521 = arg1_m9c506717ea45a521.start() - arg2_m9c506717ea45a521;
      if (local3_1_m9c506717ea45a521 == 0) {
         return false;
      }

      Matcher local4_3_m9c506717ea45a521 = REGEX_ENDS_WITH_WHITESPACE.matcher(
         arg0_m9c506717ea45a521.substring(arg2_m9c506717ea45a521, arg1_m9c506717ea45a521.start())
      );
      if (!local4_3_m9c506717ea45a521.find()) {
         return true;
      }

      int local5_5_m9c506717ea45a521 = local4_3_m9c506717ea45a521.end(1);
      return local5_5_m9c506717ea45a521 == arg1_m9c506717ea45a521.start();
   }

   public List<String> process(String arg0_mf78c3aae0d93d67b) {
      GlslPreprocessor.Context local2_1_mf78c3aae0d93d67b = new GlslPreprocessor.Context();
      List<String> local3_2_mf78c3aae0d93d67b = this.processImports(arg0_mf78c3aae0d93d67b, local2_1_mf78c3aae0d93d67b, "");
      local3_2_mf78c3aae0d93d67b.set(0, this.setVersion(local3_2_mf78c3aae0d93d67b.get(0), local2_1_mf78c3aae0d93d67b.glslVersion));
      return local3_2_mf78c3aae0d93d67b;
   }

   @Nullable
   public abstract String applyImport(boolean var1, String var2);

   private String processVersions(String arg0_m27512fc2f4fc9094, GlslPreprocessor.Context arg1_m27512fc2f4fc9094) {
      Matcher local3_1_m27512fc2f4fc9094 = REGEX_VERSION.matcher(arg0_m27512fc2f4fc9094);
      if (local3_1_m27512fc2f4fc9094.find() && isDirectiveEnabled(arg0_m27512fc2f4fc9094, local3_1_m27512fc2f4fc9094)) {
         arg1_m27512fc2f4fc9094.glslVersion = Math.max(arg1_m27512fc2f4fc9094.glslVersion, Integer.parseInt(local3_1_m27512fc2f4fc9094.group(2)));
         return arg0_m27512fc2f4fc9094.substring(0, local3_1_m27512fc2f4fc9094.start(1))
            + "/*"
            + arg0_m27512fc2f4fc9094.substring(local3_1_m27512fc2f4fc9094.start(1), local3_1_m27512fc2f4fc9094.end(1))
            + "*/"
            + arg0_m27512fc2f4fc9094.substring(local3_1_m27512fc2f4fc9094.end(1));
      } else {
         return arg0_m27512fc2f4fc9094;
      }
   }

   private String setVersion(String arg0_mf8c9fcbf11a71d91, int arg1_mf8c9fcbf11a71d91) {
      Matcher local3_1_mf8c9fcbf11a71d91 = REGEX_VERSION.matcher(arg0_mf8c9fcbf11a71d91);
      return local3_1_mf8c9fcbf11a71d91.find() && isDirectiveEnabled(arg0_mf8c9fcbf11a71d91, local3_1_mf8c9fcbf11a71d91)
         ? arg0_mf8c9fcbf11a71d91.substring(0, local3_1_mf8c9fcbf11a71d91.start(2))
            + Math.max(arg1_mf8c9fcbf11a71d91, Integer.parseInt(local3_1_mf8c9fcbf11a71d91.group(2)))
            + arg0_mf8c9fcbf11a71d91.substring(local3_1_mf8c9fcbf11a71d91.end(2))
         : arg0_mf8c9fcbf11a71d91;
   }

   private List<String> processImports(String arg0_m5b59a99f9e0f3193, GlslPreprocessor.Context arg1_m5b59a99f9e0f3193, String arg2_m5b59a99f9e0f3193) {
      int local4_1_m5b59a99f9e0f3193 = arg1_m5b59a99f9e0f3193.sourceId;
      int local5_2_m5b59a99f9e0f3193 = 0;
      String local6_3_m5b59a99f9e0f3193 = "";
      List<String> local7_4_m5b59a99f9e0f3193 = Lists.newArrayList();
      Matcher local8_5_m5b59a99f9e0f3193 = REGEX_MOJ_IMPORT.matcher(arg0_m5b59a99f9e0f3193);

      while (local8_5_m5b59a99f9e0f3193.find()) {
         if (!isDirectiveDisabled(arg0_m5b59a99f9e0f3193, local8_5_m5b59a99f9e0f3193, local5_2_m5b59a99f9e0f3193)) {
            String local9_6_m5b59a99f9e0f3193 = local8_5_m5b59a99f9e0f3193.group(2);
            boolean local10_9_m5b59a99f9e0f3193 = local9_6_m5b59a99f9e0f3193 != null;
            if (!local10_9_m5b59a99f9e0f3193) {
               local9_6_m5b59a99f9e0f3193 = local8_5_m5b59a99f9e0f3193.group(3);
            }

            if (local9_6_m5b59a99f9e0f3193 != null) {
               String local11_11_m5b59a99f9e0f3193 = arg0_m5b59a99f9e0f3193.substring(local5_2_m5b59a99f9e0f3193, local8_5_m5b59a99f9e0f3193.start(1));
               String local12_12_m5b59a99f9e0f3193 = arg2_m5b59a99f9e0f3193 + local9_6_m5b59a99f9e0f3193;
               String local13_13_m5b59a99f9e0f3193 = this.applyImport(local10_9_m5b59a99f9e0f3193, local12_12_m5b59a99f9e0f3193);
               if (!Strings.isNullOrEmpty(local13_13_m5b59a99f9e0f3193)) {
                  if (!StringUtil.endsWithNewLine(local13_13_m5b59a99f9e0f3193)) {
                     local13_13_m5b59a99f9e0f3193 = local13_13_m5b59a99f9e0f3193 + System.lineSeparator();
                  }

                  arg1_m5b59a99f9e0f3193.sourceId++;
                  int local14_15_m5b59a99f9e0f3193 = arg1_m5b59a99f9e0f3193.sourceId;
                  List<String> local15_18_m5b59a99f9e0f3193 = this.processImports(
                     local13_13_m5b59a99f9e0f3193,
                     arg1_m5b59a99f9e0f3193,
                     local10_9_m5b59a99f9e0f3193 ? FileUtil.getFullResourcePath(local12_12_m5b59a99f9e0f3193) : ""
                  );
                  local15_18_m5b59a99f9e0f3193.set(
                     0,
                     String.format(
                        Locale.ROOT,
                        "#line %d %d\n%s",
                        0,
                        local14_15_m5b59a99f9e0f3193,
                        this.processVersions(local15_18_m5b59a99f9e0f3193.get(0), arg1_m5b59a99f9e0f3193)
                     )
                  );
                  if (!StringUtil.isBlank(local11_11_m5b59a99f9e0f3193)) {
                     local7_4_m5b59a99f9e0f3193.add(local11_11_m5b59a99f9e0f3193);
                  }

                  local7_4_m5b59a99f9e0f3193.addAll(local15_18_m5b59a99f9e0f3193);
               } else {
                  String local14_24_m5b59a99f9e0f3193 = local10_9_m5b59a99f9e0f3193
                     ? String.format(Locale.ROOT, "/*#moj_import \"%s\"*/", local9_6_m5b59a99f9e0f3193)
                     : String.format(Locale.ROOT, "/*#moj_import <%s>*/", local9_6_m5b59a99f9e0f3193);
                  local7_4_m5b59a99f9e0f3193.add(local6_3_m5b59a99f9e0f3193 + local11_11_m5b59a99f9e0f3193 + local14_24_m5b59a99f9e0f3193);
               }

               int local14_26_m5b59a99f9e0f3193 = StringUtil.lineCount(arg0_m5b59a99f9e0f3193.substring(0, local8_5_m5b59a99f9e0f3193.end(1)));
               local6_3_m5b59a99f9e0f3193 = String.format(Locale.ROOT, "#line %d %d", local14_26_m5b59a99f9e0f3193, local4_1_m5b59a99f9e0f3193);
               local5_2_m5b59a99f9e0f3193 = local8_5_m5b59a99f9e0f3193.end(1);
            }
         }
      }

      String local9_29_m5b59a99f9e0f3193 = arg0_m5b59a99f9e0f3193.substring(local5_2_m5b59a99f9e0f3193);
      if (!StringUtil.isBlank(local9_29_m5b59a99f9e0f3193)) {
         local7_4_m5b59a99f9e0f3193.add(local6_3_m5b59a99f9e0f3193 + local9_29_m5b59a99f9e0f3193);
      }

      return local7_4_m5b59a99f9e0f3193;
   }

   public static String injectDefines(String arg0_me956d9ebd7b0b38b, ShaderDefines arg1_me956d9ebd7b0b38b) {
      if (arg1_me956d9ebd7b0b38b.isEmpty()) {
         return arg0_me956d9ebd7b0b38b;
      }

      int local2_2_me956d9ebd7b0b38b = arg0_me956d9ebd7b0b38b.indexOf(10);
      int local3_3_me956d9ebd7b0b38b = local2_2_me956d9ebd7b0b38b + 1;
      return arg0_me956d9ebd7b0b38b.substring(0, local3_3_me956d9ebd7b0b38b)
         + arg1_me956d9ebd7b0b38b.asSourceDirectives()
         + "#line 1 0\n"
         + arg0_me956d9ebd7b0b38b.substring(local3_3_me956d9ebd7b0b38b);
   }

   @OnlyIn(Dist.CLIENT)
   static final class Context {
      int glslVersion;
      int sourceId;
   }
}
