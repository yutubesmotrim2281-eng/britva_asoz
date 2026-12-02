package sg;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class GlslPreprocessor {
   private static final String[] DIRECTIVES = new String[]{
      sg.GlslPreprocessor.string4,
      sg.GlslPreprocessor.string34,
      sg.GlslPreprocessor.string40,
      sg.GlslPreprocessor.string23,
      sg.GlslPreprocessor.string24,
      sg.GlslPreprocessor.string51,
      sg.GlslPreprocessor.string53,
      sg.GlslPreprocessor.string30,
      sg.GlslPreprocessor.string13,
      sg.GlslPreprocessor.string54,
      sg.GlslPreprocessor.string45,
      sg.GlslPreprocessor.string5,
      sg.GlslPreprocessor.string50,
      sg.GlslPreprocessor.string15,
      sg.GlslPreprocessor.string26
   };
   private static final String Йу = "BRITVA_PASSTHROUGH_BACKSLASH";
   private static final sg.GlslTokenizer.Token SPACE_TOKEN = new sg.GlslTokenizer.Token(3, sg.GlslPreprocessor.string9);
   private static final String[][] BINARY_OPERATORS = new String[][]{
      {sg.GlslPreprocessor.string11},
      {sg.GlslPreprocessor.string7},
      {sg.GlslPreprocessor.string46},
      {sg.GlslPreprocessor.string28},
      {sg.GlslPreprocessor.string21},
      {sg.GlslPreprocessor.string6, sg.GlslPreprocessor.string3},
      {sg.GlslPreprocessor.string55, sg.GlslPreprocessor.string27, sg.GlslPreprocessor.string25, sg.GlslPreprocessor.string43},
      {sg.GlslPreprocessor.string19, sg.GlslPreprocessor.string18},
      {sg.GlslPreprocessor.string32, sg.GlslPreprocessor.string12},
      {sg.GlslPreprocessor.string14, sg.GlslPreprocessor.string52, sg.GlslPreprocessor.string20}
   };
   private final Map<String, sg.GlslPreprocessor.Macro> macros = new HashMap<>();
   private final Deque<sg.GlslPreprocessor.ConditionalFrame> conditions = new ArrayDeque<>();
   private final List<String> preservedDirectives = new ArrayList<>();
   private final StringBuilder output = new StringBuilder();
   private static final String Й3 = "BRITVA_PROPERTY_LINE_";
   private static final String string61 = "\\R";
   private static final String string75 = "#";
   private static final String string76 = "BRITVA_PROPERTY_LINE_";
   private static final String string77 = "\\R";
   private static final String string79 = "BRITVA_PROPERTY_LINE_";
   private static final String string58 = "BRITVA_PROPERTY_LINE_";
   private static final String string73 = "\\\r\n";
   private static final String string74 = "\\\n";
   private static final String string60 = "#";
   private static final String string66 = "Незакрытый #if";
   private static final String string78 = "//";
   private static final String string59 = "[\\\\\\s]+$";
   private static final String string65 = "if";
   private static final String string71 = "ifdef";
   private static final String string67 = "ifndef";
   private static final String string63 = "elif";
   private static final String string69 = "else";
   private static final String string64 = "endif";
   private static final String string62 = "define";
   private static final String string72 = "undef";
   private static final String string68 = "version";
   private static final String string70 = "extension";
   private static final String string48 = "error";
   private static final String string29 = "(";
   private static final String string10 = ")";
   private static final String string = "...";
   private static final String string56 = "__VA_ARGS__";
   private static final String string16 = "(";
   private static final String string41 = "(";
   private static final String string39 = ")";
   private static final String string44 = ",";
   private static final String string38 = "#";
   private static final String string33 = "##";
   private static final String string22 = "##";
   private static final String string49 = "__VA_ARGS__";
   private static final String string36 = ",";
   private static final String string8 = "defined";
   private static final String string17 = "(";
   private static final String string2 = "1";
   private static final String string47 = "0";
   private static final String string31 = " ";
   private static final String string42 = "0x";
   private static final String string35 = "0X";
   private static final String string37 = "uUlL";
   private static final String string57 = "uUlLfF";
   private static final String string4 = "define";
   private static final String string34 = "elif";
   private static final String string40 = "else";
   private static final String string23 = "endif";
   private static final String string24 = "error";
   private static final String string51 = "if";
   private static final String string53 = "ifdef";
   private static final String string30 = "ifndef";
   private static final String string13 = "include";
   private static final String string54 = "line";
   private static final String string45 = "pragma";
   private static final String string5 = "undef";
   private static final String string50 = "warning";
   private static final String string15 = "include_next";
   private static final String string26 = "import";
   private static final String string9 = " ";
   private static final String string11 = "||";
   private static final String string7 = "&&";
   private static final String string46 = "|";
   private static final String string28 = "^";
   private static final String string21 = "&";
   private static final String string6 = "==";
   private static final String string3 = "!=";
   private static final String string55 = "<";
   private static final String string27 = ">";
   private static final String string25 = "<=";
   private static final String string43 = ">=";
   private static final String string19 = "<<";
   private static final String string18 = ">>";
   private static final String string32 = "+";
   private static final String string12 = "-";
   private static final String string14 = "*";
   private static final String string52 = "/";
   private static final String string20 = "%";

   private void flushTokens(List<sg.GlslTokenizer.Token> pendingTokens) {
      if (!pendingTokens.isEmpty()) {
         List<sg.GlslTokenizer.Token> tokens = new ArrayList<>(pendingTokens);
         pendingTokens.clear();

         for (sg.GlslTokenizer.Token token : this.expandMacros(tokens, Set.of())) {
            if (token.type() == 5 && token.text().startsWith(string78)) {
               this.output.append(token.text().replaceAll(string59, ""));
            } else {
               this.output.append(token.text());
            }
         }
      }
   }

   private void defineMacro(List<sg.GlslTokenizer.Token> tokens) {
      int tokenIndex = sg.GlslTokenizer.skipBlankForward(tokens, 0);
      if (tokenIndex < tokens.size() && tokens.get(tokenIndex).type() == 0) {
         String name = tokens.get(tokenIndex).text();
         tokenIndex++;
         List<String> parameters = null;
         if (tokenIndex < tokens.size() && tokens.get(tokenIndex).is(string29)) {
            parameters = new ArrayList<>();
            tokenIndex++;

            for (;
               tokenIndex < tokens.size() && !tokens.get(tokenIndex).is(string10);
               tokenIndex++
            ) {
               sg.GlslTokenizer.Token parameterToken = tokens.get(tokenIndex);
               if (parameterToken.type() == 0) {
                  parameters.add(parameterToken.text());
               } else if (parameterToken.is(string)) {
                  parameters.add(string56);
               }
            }

            tokenIndex++;
         }

         List<sg.GlslTokenizer.Token> replacement = new ArrayList<>();

         for (int replacementIndex = tokenIndex;
            replacementIndex < tokens.size();
            replacementIndex++
         ) {
            sg.GlslTokenizer.Token replacementToken = tokens.get(replacementIndex);
            replacement.add(replacementToken.type() == 5 ? SPACE_TOKEN : replacementToken);
         }

         this.macros.put(name, new sg.GlslPreprocessor.Macro(parameters, sg.GlslTokenizer.trim(replacement)));
      }
   }

   private static Set<String> withDisabledMacro(Set<String> disabledMacros, String name) {
      Set<String> result = new HashSet<>(disabledMacros);
      result.add(name);
      return result;
   }

   private void processDirective(List<sg.GlslTokenizer.Token> tokens) {
      int directiveIndex = sg.GlslTokenizer.skipBlankForward(tokens, 0);
      if (directiveIndex < tokens.size()) {
         String directive = tokens.get(directiveIndex).text();
         List<sg.GlslTokenizer.Token> arguments = new ArrayList<>(
            tokens.subList(directiveIndex + 1, tokens.size())
         );
         switch (directive) {
            case string65:
               this.pushConditional(this.isActive() && this.evaluateCondition(arguments));
               break;
            case string71:
               this.pushConditional(this.isActive() && this.macros.containsKey(firstTokenText(arguments)));
               break;
            case string67:
               this.pushConditional(this.isActive() && !this.macros.containsKey(firstTokenText(arguments)));
               break;
            case string63:
               sg.GlslPreprocessor.ConditionalFrame elifFrame = this.requireConditional(directive);
               if (elifFrame.parentActive) {
                  if (elifFrame.branchTaken) {
                     elifFrame.active = false;
                  } else {
                     elifFrame.active = this.evaluateCondition(arguments);
                     elifFrame.branchTaken = elifFrame.active;
                  }
               }
               break;
            case string69:
               sg.GlslPreprocessor.ConditionalFrame elseFrame = this.requireConditional(directive);
               if (elseFrame.parentActive) {
                  elseFrame.active = !elseFrame.branchTaken;
                  elseFrame.branchTaken = true;
               }
               break;
            case string64:
               this.requireConditional(directive);
               this.conditions.pop();
               break;
            default:
               if (this.isActive()) {
                  this.processActiveDirective(directive, arguments);
               }
         }
      }
   }

   static double parseNumber(String text) {
      String numericText = text;

      try {
         if (!numericText.startsWith(string42) && !numericText.startsWith(string35)) {
            while (!numericText.isEmpty() && string57.indexOf(numericText.charAt(numericText.length() - 1)) >= 0) {
               numericText = numericText.substring(0, numericText.length() - 1);
            }

            if (numericText.isEmpty()) {
               return 0.0;
            } else {
               return numericText.indexOf(46) < 0 && numericText.indexOf(101) < 0 && numericText.indexOf(69) < 0
                  ? Long.parseLong(numericText)
                  : Double.parseDouble(numericText);
            }
         } else {
            while (!numericText.isEmpty() && string37.indexOf(numericText.charAt(numericText.length() - 1)) >= 0) {
               numericText = numericText.substring(0, numericText.length() - 1);
            }

            return Long.parseLong(numericText.substring(2), 16);
         }
      } catch (NumberFormatException invalidNumber) {
         return 0.0;
      }
   }

   private void pushConditional(boolean condition) {
      boolean parentActive = this.isActive();
      this.conditions.push(new sg.GlslPreprocessor.ConditionalFrame(parentActive, parentActive && condition, condition));
   }

   static String preprocessProperties(String source, Map<String, String> defines) {
      StringBuilder conditionalSource = new StringBuilder();
      List<String> propertyLines = new ArrayList<>();
      String[] lines = source.split(string61);

      for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
         String line = lines[lineIndex].trim();
         if (!line.isBlank()) {
            if (!line.startsWith(string75)) {
               conditionalSource.append(string76).append(propertyLines.size()).append('\n');
               propertyLines.add(line);
            } else if (isDirective(line)) {
               StringBuilder continuedDirective = new StringBuilder(line);

               while (
                  continuedDirective.charAt(continuedDirective.length() - 1) == '\\'
                     && lineIndex + 1 < lines.length
               ) {
                  continuedDirective.setLength(continuedDirective.length() - 1);
                  continuedDirective.append(lines[++lineIndex].trim());
               }

               conditionalSource.append(continuedDirective).append('\n');
            }
         }
      }

      sg.GlslPreprocessor preprocessor = new sg.GlslPreprocessor(defines);
      String processedSource = preprocessor.processSource(conditionalSource.toString());
      StringBuilder result = new StringBuilder();

      for (String processedLine : processedSource.split(string77)) {
         String marker = processedLine.trim();
         if (marker.startsWith(string79)) {
            try {
               result.append(
                     propertyLines.get(Integer.parseInt(marker.substring(string58.length()).trim()))
                  )
                  .append('\n');
            } catch (NumberFormatException | IndexOutOfBoundsException invalidPropertyMarker) {
            }
         }
      }

      return result.toString();
   }

   private static List<sg.GlslTokenizer.Token> macroArgument(
      sg.GlslPreprocessor.Macro macro, List<List<sg.GlslTokenizer.Token>> arguments, String parameterName
   ) {
      int parameterIndex = macro.parameterIndex(parameterName);
      if (parameterIndex < 0) {
         return List.of();
      }

      if (string49.equals(parameterName)) {
         List<sg.GlslTokenizer.Token> variadicTokens = new ArrayList<>();

         for (int argumentIndex = parameterIndex;
            argumentIndex < arguments.size();
            argumentIndex++
         ) {
            if (argumentIndex > parameterIndex) {
               variadicTokens.add(new sg.GlslTokenizer.Token(2, string36));
            }

            variadicTokens.addAll(arguments.get(argumentIndex));
         }

         return variadicTokens;
      } else {
         return parameterIndex < arguments.size() ? arguments.get(parameterIndex) : List.of();
      }
   }

   private sg.GlslPreprocessor.ConditionalFrame requireConditional(String directive) {
      sg.GlslPreprocessor.ConditionalFrame frame = this.conditions.peek();
      if (frame == null) {
         throw new IllegalStateException("#" + directive + " без #if");
      } else {
         return frame;
      }
   }

   private static String firstTokenText(List<sg.GlslTokenizer.Token> tokens) {
      int tokenIndex = sg.GlslTokenizer.skipBlankForward(tokens, 0);
      return tokenIndex < tokens.size() ? tokens.get(tokenIndex).text() : "";
   }

   static String preprocess(String source, Map<String, String> defines) {
      sg.GlslPreprocessor preprocessor = new sg.GlslPreprocessor(defines);
      String processedSource = preprocessor.processSource(source);
      StringBuilder result = new StringBuilder();

      for (String directive : preprocessor.preservedDirectives) {
         result.append(directive).append('\n');
      }

      return result.append(processedSource).append('\n').toString();
   }

   private static void pasteTokens(List<sg.GlslTokenizer.Token> result, List<sg.GlslTokenizer.Token> tokens) {
      while (!result.isEmpty() && result.get(result.size() - 1).blank()) {
         result.remove(result.size() - 1);
      }

      if (!result.isEmpty() && !tokens.isEmpty()) {
         sg.GlslTokenizer.Token previousToken = result.remove(result.size() - 1);
         result.addAll(sg.GlslTokenizer.tokenize(previousToken.text() + tokens.get(0).text()));
         result.addAll(tokens.subList(1, tokens.size()));
      } else {
         result.addAll(tokens);
      }
   }

   private boolean isActive() {
      sg.GlslPreprocessor.ConditionalFrame frame = this.conditions.peek();
      return frame == null || frame.active;
   }

   private boolean evaluateCondition(List<sg.GlslTokenizer.Token> tokens) {
      List<sg.GlslTokenizer.Token> definedTokens = new ArrayList<>();
      int tokenCount = tokens.size();
      int tokenIndex = 0;

      while (tokenIndex < tokenCount) {
         sg.GlslTokenizer.Token token = tokens.get(tokenIndex);
         if (token.isIdent(string8)) {
            int nameIndex = sg.GlslTokenizer.skipBlankForward(tokens, tokenIndex + 1);
            boolean parenthesized = nameIndex < tokenCount
               && tokens.get(nameIndex).is(string17);
            if (parenthesized) {
               nameIndex = sg.GlslTokenizer.skipBlankForward(tokens, nameIndex + 1);
            }

            String name = nameIndex < tokenCount
               ? tokens.get(nameIndex).text()
               : "";
            if (parenthesized) {
               nameIndex = sg.GlslTokenizer.skipBlankForward(tokens, nameIndex + 1);
            }

            definedTokens.add(new sg.GlslTokenizer.Token(1, this.macros.containsKey(name) ? string2 : string47));
            tokenIndex = nameIndex + 1;
         } else {
            definedTokens.add(token);
            tokenIndex++;
         }
      }

      List<sg.GlslTokenizer.Token> expressionTokens = new ArrayList<>();

      for (sg.GlslTokenizer.Token expandedToken : this.expandMacros(definedTokens, Set.of())) {
         if (!expandedToken.blank()) {
            expressionTokens.add(expandedToken);
         }
      }

      return new sg.GlslPreprocessor.ExpressionEvaluator(expressionTokens).evaluate() != 0.0;
   }

   private void processActiveDirective(String directive, List<sg.GlslTokenizer.Token> tokens) {
      switch (directive) {
         case string62:
            this.defineMacro(tokens);
            break;
         case string72:
            this.macros.remove(firstTokenText(tokens));
            break;
         case string68:
         case string70:
            this.preservedDirectives.add(("#" + directive + " " + joinDirectiveTokens(tokens)).trim());
            break;
         case string48:
            throw new IllegalStateException("#error " + joinDirectiveTokens(tokens).trim());
      }
   }

   private static String joinDirectiveTokens(List<sg.GlslTokenizer.Token> tokens) {
      StringBuilder result = new StringBuilder();

      for (sg.GlslTokenizer.Token token : tokens) {
         result.append(token.type() == 5 ? string31 : token.text());
      }

      return result.toString();
   }

   private static boolean isDirective(String line) {
      for (String directive : DIRECTIVES) {
         if (line.startsWith("#" + directive)) {
            return true;
         }
      }

      return false;
   }

   private List<sg.GlslTokenizer.Token> substituteMacro(
      sg.GlslPreprocessor.Macro macro, List<List<sg.GlslTokenizer.Token>> arguments, Set<String> disabledMacros
   ) {
      List<sg.GlslTokenizer.Token> replacement = macro.replacement;
      List<sg.GlslTokenizer.Token> result = new ArrayList<>();
      int tokenCount = replacement.size();

      for (int tokenIndex = 0; tokenIndex < tokenCount; tokenIndex++) {
         sg.GlslTokenizer.Token token = replacement.get(tokenIndex);
         int nextIndex = sg.GlslTokenizer.skipBlankForward(replacement, tokenIndex + 1);
         if (token.is(string38)
            && nextIndex < tokenCount
            && macro.parameterIndex(replacement.get(nextIndex).text()) >= 0) {
            List<sg.GlslTokenizer.Token> stringizedTokens = macroArgument(
               macro, arguments, replacement.get(nextIndex).text()
            );
            result.add(new sg.GlslTokenizer.Token(6, "\"" + sg.GlslTokenizer.join(sg.GlslTokenizer.trim(stringizedTokens)) + "\""));
            tokenIndex = nextIndex;
         } else if (token.is(string33)) {
            if (nextIndex < tokenCount) {
               sg.GlslTokenizer.Token nextToken = replacement.get(nextIndex);
               List<sg.GlslTokenizer.Token> pastedTokens = macro.parameterIndex(nextToken.text()) >= 0
                  ? sg.GlslTokenizer.trim(macroArgument(macro, arguments, nextToken.text()))
                  : List.of(nextToken);
               pasteTokens(result, pastedTokens);
               tokenIndex = nextIndex;
            }
         } else if (macro.parameterIndex(token.text()) >= 0) {
            List<sg.GlslTokenizer.Token> argumentTokens = macroArgument(macro, arguments, token.text());
            boolean followedByPaste = nextIndex < tokenCount
               && replacement.get(nextIndex).is(string22);
            result.addAll(
               followedByPaste ? sg.GlslTokenizer.trim(argumentTokens) : this.expandMacros(argumentTokens, disabledMacros)
            );
         } else {
            result.add(token);
         }
      }

      return result;
   }

   private String processSource(String source) {
      List<sg.GlslTokenizer.Token> tokens = sg.GlslTokenizer.tokenize(
         source.replace(string73, "").replace(string74, "")
      );
      List<sg.GlslTokenizer.Token> pendingTokens = new ArrayList<>();
      int tokenCount = tokens.size();
      int lineStartIndex = 0;

      while (lineStartIndex < tokenCount) {
         int lineEndIndex = lineStartIndex;

         while (lineEndIndex < tokenCount && tokens.get(lineEndIndex).type() != 4) {
            lineEndIndex++;
         }

         int directiveIndex = lineStartIndex;

         while (
            directiveIndex < lineEndIndex
               && (
                  tokens.get(directiveIndex).type() == 3
                     || tokens.get(directiveIndex).type() == 5
               )
         ) {
            directiveIndex++;
         }

         if (directiveIndex < lineEndIndex && tokens.get(directiveIndex).is(string60)) {
            this.flushTokens(pendingTokens);
            this.processDirective(new ArrayList<>(tokens.subList(directiveIndex + 1, lineEndIndex)));
         } else if (this.isActive()) {
            pendingTokens.addAll(
               tokens.subList(lineStartIndex, Math.min(lineEndIndex + 1, tokenCount))
            );
         }

         lineStartIndex = lineEndIndex + 1;
      }

      this.flushTokens(pendingTokens);
      if (!this.conditions.isEmpty()) {
         throw new IllegalStateException(string66);
      } else {
         return this.output.toString();
      }
   }

   private GlslPreprocessor(Map<String, String> defines) {
      defines.forEach(
         (name, value) -> this.macros
            .put(name, new sg.GlslPreprocessor.Macro(null, sg.GlslTokenizer.trim(sg.GlslTokenizer.tokenize(value))))
      );
   }

   private List<sg.GlslTokenizer.Token> expandMacros(List<sg.GlslTokenizer.Token> tokens, Set<String> disabledMacros) {
      List<sg.GlslTokenizer.Token> result = new ArrayList<>(tokens.size());
      int tokenCount = tokens.size();
      int tokenIndex = 0;

      label77:
      while (tokenIndex < tokenCount) {
         sg.GlslTokenizer.Token token = tokens.get(tokenIndex);
         sg.GlslPreprocessor.Macro macro = token.type() == 0
               && !disabledMacros.contains(token.text())
            ? this.macros.get(token.text())
            : null;
         if (macro == null) {
            result.add(token);
            tokenIndex++;
         } else if (macro.parameters == null) {
            result.addAll(this.expandMacros(macro.replacement, withDisabledMacro(disabledMacros, token.text())));
            tokenIndex++;
         } else {
            int openingParenthesisIndex = sg.GlslTokenizer.skipBlankForward(tokens, tokenIndex + 1);
            if (openingParenthesisIndex < tokenCount && tokens.get(openingParenthesisIndex).is(string16)) {
               List<List<sg.GlslTokenizer.Token>> arguments = new ArrayList<>();
               List<sg.GlslTokenizer.Token> argumentTokens = new ArrayList<>();
               int nesting = 0;
               int argumentIndex = openingParenthesisIndex + 1;
               boolean closed = false;

               while (argumentIndex < tokenCount) {
                  sg.GlslTokenizer.Token argumentToken = tokens.get(argumentIndex);
                  if (argumentToken.is(string41)) {
                     nesting++;
                     argumentTokens.add(argumentToken);
                  } else if (argumentToken.is(string39)) {
                     if (nesting == 0) {
                        closed = true;
                        if (!closed) {
                           result.add(token);
                           tokenIndex++;
                        } else {
                           arguments.add(argumentTokens);
                           if (macro.parameters.isEmpty()
                              && arguments.size() == 1
                              && sg.GlslTokenizer.trim(arguments.get(0)).isEmpty()) {
                              arguments.clear();
                           }

                           result.addAll(
                              this.expandMacros(
                                 this.substituteMacro(macro, arguments, disabledMacros),
                                 withDisabledMacro(disabledMacros, token.text())
                              )
                           );
                           tokenIndex = argumentIndex + 1;
                        }
                        continue label77;
                     }

                     nesting--;
                     argumentTokens.add(argumentToken);
                  } else if (argumentToken.is(string44) && nesting == 0) {
                     arguments.add(argumentTokens);
                     argumentTokens = new ArrayList<>();
                  } else {
                     argumentTokens.add(argumentToken);
                  }

                  argumentIndex++;
               }
               break;
            } else {
               result.add(token);
               tokenIndex++;
            }
         }
      }

      return result;
   }

   private static final class ConditionalFrame {
      final boolean parentActive;
      boolean active;
      boolean branchTaken;

      ConditionalFrame(boolean parentActive, boolean active, boolean branchTaken) {
         this.parentActive = parentActive;
         this.active = active;
         this.branchTaken = branchTaken;
      }
   }

   private static final class ExpressionEvaluator {
      private final List<sg.GlslTokenizer.Token> tokens;
      private int position;
      private static final String string10 = "?";
      private static final String string = ":";
      private static final String string24 = "!";
      private static final String string17 = "-";
      private static final String string21 = "+";
      private static final String string19 = "~";
      private static final long BITWISE_COMPLEMENT_MASK = -1L;
      private static final String string29 = "(";
      private static final String string2 = ")";
      private static final String string18 = "(";
      private static final String string20 = "(";
      private static final String string12 = ")";
      private static final String string13 = "||";
      private static final String string26 = "&&";
      private static final String string27 = "|";
      private static final String string16 = "^";
      private static final String string8 = "&";
      private static final String string28 = "==";
      private static final String string22 = "!=";
      private static final String string3 = "<";
      private static final String string25 = ">";
      private static final String string9 = "<=";
      private static final String string14 = ">=";
      private static final String string6 = "<<";
      private static final String string7 = ">>";
      private static final String string5 = "+";
      private static final String string23 = "-";
      private static final String string15 = "*";
      private static final String string11 = "/";
      private static final String string4 = "%";

      private boolean match(String text) {
         if (this.position < this.tokens.size() && this.tokens.get(this.position).is(text)) {
            this.position++;
            return true;
         } else {
            return false;
         }
      }

      private double parseConditional() {
         double condition = this.parseBinary(0);
         if (this.match(string10)) {
            double whenTrue = this.parseConditional();
            this.match(string);
            double whenFalse = this.parseConditional();
            return condition != 0.0 ? whenTrue : whenFalse;
         } else {
            return condition;
         }
      }

      private static double applyBinary(String operator, double left, double right) {
         switch (operator) {
            case string13:
               return left == 0.0 && right == 0.0 ? 0.0 : 1.0;
            case string26:
               return left != 0.0 && right != 0.0 ? 1.0 : 0.0;
            case string27:
               return (long)left | (long)right;
            case string16:
               return (long)left ^ (long)right;
            case string8:
               return (long)left & (long)right;
            case string28:
               return left == right ? 1.0 : 0.0;
            case string22:
               return left != right ? 1.0 : 0.0;
            case string3:
               return left < right ? 1.0 : 0.0;
            case string25:
               return left > right ? 1.0 : 0.0;
            case string9:
               return left <= right ? 1.0 : 0.0;
            case string14:
               return left >= right ? 1.0 : 0.0;
            case string6:
               return (long)left << (int)((long)right);
            case string7:
               return (long)left >> (int)((long)right);
            case string5:
               return left + right;
            case string23:
               return left - right;
            case string15:
               return left * right;
            case string11:
               return right == 0.0 ? 0.0 : left / right;
            case string4:
               return right == 0.0 ? 0.0 : (long)left % (long)right;
            default:
               return 0.0;
         }
      }

      ExpressionEvaluator(List<sg.GlslTokenizer.Token> tokens) {
         this.tokens = tokens;
      }

      private double parseUnary() {
         if (this.match(string24)) {
            return this.parseUnary() == 0.0 ? 1.0 : 0.0;
         } else if (this.match(string17)) {
            return -this.parseUnary();
         } else if (this.match(string21)) {
            return this.parseUnary();
         } else {
            return this.match(string19) ? (long)this.parseUnary() ^ BITWISE_COMPLEMENT_MASK : this.parsePrimary();
         }
      }

      private double parsePrimary() {
         if (this.position >= this.tokens.size()) {
            return 0.0;
         }

         sg.GlslTokenizer.Token token = this.tokens.get(this.position);
         if (token.is(string29)) {
            this.position++;
            double value = this.parseConditional();
            this.match(string2);
            return value;
         }

         if (token.type() == 1) {
            this.position++;
            return sg.GlslPreprocessor.parseNumber(token.text());
         }

         this.position++;
         if (this.position < this.tokens.size() && this.tokens.get(this.position).is(string18)) {
            int nesting = 0;

            while (this.position < this.tokens.size()) {
               sg.GlslTokenizer.Token skippedToken = this.tokens.get(this.position);
               this.position++;
               if (skippedToken.is(string20)) {
                  nesting++;
               } else if (skippedToken.is(string12)) {
                  if (--nesting == 0) {
                     break;
                  }
               }
            }
         }

         return 0.0;
      }

      private String peekOperator(String[] operators) {
         if (this.position < this.tokens.size()) {
            sg.GlslTokenizer.Token token = this.tokens.get(this.position);

            for (String operator : operators) {
               if (token.is(operator)) {
                  return operator;
               }
            }
         }

         return null;
      }

      double evaluate() {
         return this.tokens.isEmpty() ? 0.0 : this.parseConditional();
      }

      private double parseBinary(int precedence) {
         if (precedence >= sg.GlslPreprocessor.BINARY_OPERATORS.length) {
            return this.parseUnary();
         }

         double left = this.parseBinary(precedence + 1);

         while (true) {
            String operator = this.peekOperator(sg.GlslPreprocessor.BINARY_OPERATORS[precedence]);
            if (operator == null) {
               return left;
            }

            this.position++;
            left = applyBinary(operator, left, this.parseBinary(precedence + 1));
         }
      }
   }

   private static final class Macro {
      final List<String> parameters;
      final List<sg.GlslTokenizer.Token> replacement;

      Macro(List<String> parameters, List<sg.GlslTokenizer.Token> replacement) {
         this.parameters = parameters;
         this.replacement = replacement;
      }

      int parameterIndex(String name) {
         return this.parameters == null ? -1 : this.parameters.indexOf(name);
      }
   }
}
