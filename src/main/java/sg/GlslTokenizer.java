package sg;

import java.util.ArrayList;
import java.util.List;

final class GlslTokenizer {
   static final int IDENTIFIER_TOKEN = 0;
   static final int NUMBER_TOKEN = 1;
   static final int OPERATOR_TOKEN = 2;
   static final int WHITESPACE_TOKEN = 3;
   static final int NEWLINE_TOKEN = 4;
   static final int COMMENT_TOKEN = 5;
   static final int STRING_TOKEN = 6;
   private static final String[] OPERATORS = new String[]{
      sg.GlslTokenizer.ELLIPSIS_OPERATOR,
      sg.GlslTokenizer.LEFT_SHIFT_ASSIGN_OPERATOR,
      sg.GlslTokenizer.RIGHT_SHIFT_ASSIGN_OPERATOR,
      sg.GlslTokenizer.TOKEN_PASTE_OPERATOR,
      sg.GlslTokenizer.LOGICAL_AND_OPERATOR,
      sg.GlslTokenizer.LOGICAL_OR_OPERATOR,
      sg.GlslTokenizer.LOGICAL_XOR_OPERATOR,
      sg.GlslTokenizer.EQUAL_OPERATOR,
      sg.GlslTokenizer.NOT_EQUAL_OPERATOR,
      sg.GlslTokenizer.LESS_OR_EQUAL_OPERATOR,
      sg.GlslTokenizer.GREATER_OR_EQUAL_OPERATOR,
      sg.GlslTokenizer.LEFT_SHIFT_OPERATOR,
      sg.GlslTokenizer.RIGHT_SHIFT_OPERATOR,
      sg.GlslTokenizer.INCREMENT_OPERATOR,
      sg.GlslTokenizer.DECREMENT_OPERATOR,
      sg.GlslTokenizer.ADD_ASSIGN_OPERATOR,
      sg.GlslTokenizer.SUBTRACT_ASSIGN_OPERATOR,
      sg.GlslTokenizer.MULTIPLY_ASSIGN_OPERATOR,
      sg.GlslTokenizer.DIVIDE_ASSIGN_OPERATOR,
      sg.GlslTokenizer.REMAINDER_ASSIGN_OPERATOR,
      sg.GlslTokenizer.BITWISE_AND_ASSIGN_OPERATOR,
      sg.GlslTokenizer.BITWISE_OR_ASSIGN_OPERATOR,
      sg.GlslTokenizer.BITWISE_XOR_ASSIGN_OPERATOR
   };
   private static final String NORMALIZED_NEWLINE = "\n";
   private static final String BLOCK_COMMENT_END = "*/";
   private static final String ELLIPSIS_OPERATOR = "...";
   private static final String LEFT_SHIFT_ASSIGN_OPERATOR = "<<=";
   private static final String RIGHT_SHIFT_ASSIGN_OPERATOR = ">>=";
   private static final String TOKEN_PASTE_OPERATOR = "##";
   private static final String LOGICAL_AND_OPERATOR = "&&";
   private static final String LOGICAL_OR_OPERATOR = "||";
   private static final String LOGICAL_XOR_OPERATOR = "^^";
   private static final String EQUAL_OPERATOR = "==";
   private static final String NOT_EQUAL_OPERATOR = "!=";
   private static final String LESS_OR_EQUAL_OPERATOR = "<=";
   private static final String GREATER_OR_EQUAL_OPERATOR = ">=";
   private static final String LEFT_SHIFT_OPERATOR = "<<";
   private static final String RIGHT_SHIFT_OPERATOR = ">>";
   private static final String INCREMENT_OPERATOR = "++";
   private static final String DECREMENT_OPERATOR = "--";
   private static final String ADD_ASSIGN_OPERATOR = "+=";
   private static final String SUBTRACT_ASSIGN_OPERATOR = "-=";
   private static final String MULTIPLY_ASSIGN_OPERATOR = "*=";
   private static final String DIVIDE_ASSIGN_OPERATOR = "/=";
   private static final String REMAINDER_ASSIGN_OPERATOR = "%=";
   private static final String BITWISE_AND_ASSIGN_OPERATOR = "&=";
   private static final String BITWISE_OR_ASSIGN_OPERATOR = "|=";
   private static final String BITWISE_XOR_ASSIGN_OPERATOR = "^=";

   static boolean isIdentifierPart(char character) {
      return isIdentifierStart(character) || isDigit(character);
   }

   static List<sg.GlslTokenizer.Token> trim(List<sg.GlslTokenizer.Token> tokens) {
      int startIndex = 0;
      int endIndex = tokens.size();

      while (startIndex < endIndex && tokens.get(startIndex).blank()) {
         startIndex++;
      }

      while (endIndex > startIndex && tokens.get(endIndex - 1).blank()) {
         endIndex--;
      }

      return new ArrayList<>(tokens.subList(startIndex, endIndex));
   }

   private static boolean isHorizontalWhitespace(char character) {
      return character == ' ' || character == '\t' || character == '\f' || character == 11;
   }

   private static boolean isDigit(char character) {
      return character >= '0' && character <= '9';
   }

   static List<sg.GlslTokenizer.Token> tokenize(String source) {
      List<sg.GlslTokenizer.Token> tokens = new ArrayList<>();
      int length = source.length();
      int position = 0;

      while (position < length) {
         char character = source.charAt(position);
         int tokenStart = position;
         if (character == '\n' || character == '\r') {
            position += character == '\r'
                  && position + 1 < length
                  && source.charAt(position + 1) == '\n'
               ? 2
               : 1;
            tokens.add(new sg.GlslTokenizer.Token(4, NORMALIZED_NEWLINE));
         } else if (isHorizontalWhitespace(character)) {
            while (position < length && isHorizontalWhitespace(source.charAt(position))) {
               position++;
            }

            tokens.add(
               new sg.GlslTokenizer.Token(3, source.substring(tokenStart, position))
            );
         } else if (character == '/'
            && position + 1 < length
            && source.charAt(position + 1) == '/') {
            while (
               position < length
                  && source.charAt(position) != '\n'
                  && source.charAt(position) != '\r'
            ) {
               position++;
            }

            tokens.add(
               new sg.GlslTokenizer.Token(5, source.substring(tokenStart, position))
            );
         } else if (character == '/'
            && position + 1 < length
            && source.charAt(position + 1) == '*') {
            int commentEnd = source.indexOf(BLOCK_COMMENT_END, position + 2);
            position = commentEnd < 0 ? length : commentEnd + 2;
            tokens.add(
               new sg.GlslTokenizer.Token(5, source.substring(tokenStart, position))
            );
         } else if (character == '"') {
            position++;

            while (
               position < length
                  && source.charAt(position) != '"'
                  && source.charAt(position) != '\n'
                  && source.charAt(position) != '\r'
            ) {
               position += source.charAt(position) == '\\'
                     && position + 1 < length
                  ? 2
                  : 1;
            }

            if (position < length && source.charAt(position) == '"') {
               position++;
            }

            tokens.add(
               new sg.GlslTokenizer.Token(
                  6, source.substring(tokenStart, Math.min(position, length))
               )
            );
         } else if (isIdentifierStart(character)) {
            while (position < length && isIdentifierPart(source.charAt(position))) {
               position++;
            }

            tokens.add(
               new sg.GlslTokenizer.Token(0, source.substring(tokenStart, position))
            );
         } else if (isDigit(character)
            || character == '.'
               && position + 1 < length
               && isDigit(source.charAt(position + 1))) {
            boolean hexadecimal = character == '0'
               && position + 1 < length
               && (source.charAt(position + 1) == 'x' || source.charAt(position + 1) == 'X');
            position++;

            while (true) {
               if (position < length) {
                  char numberCharacter = source.charAt(position);
                  char previousCharacter = source.charAt(position - 1);
                  if (isIdentifierPart(numberCharacter) || numberCharacter == '.') {
                     position++;
                     continue;
                  }

                  if ((numberCharacter == '+' || numberCharacter == '-')
                     && !hexadecimal
                     && (previousCharacter == 'e' || previousCharacter == 'E')) {
                     position++;
                     continue;
                  }
               }

               tokens.add(
                  new sg.GlslTokenizer.Token(1, source.substring(tokenStart, position))
               );
               break;
            }
         } else {
            String operator = null;
            String[] operators = OPERATORS;
            int operatorCount = operators.length;
            int operatorIndex = 0;

            while (true) {
               if (operatorIndex < operatorCount) {
                  String candidateOperator = operators[operatorIndex];
                  if (!source.startsWith(candidateOperator, position)) {
                     operatorIndex++;
                     continue;
                  }

                  operator = candidateOperator;
               }

               if (operator == null) {
                  operator = String.valueOf(character);
               }

               position += operator.length();
               tokens.add(new sg.GlslTokenizer.Token(2, operator));
               break;
            }
         }
      }

      return tokens;
   }

   private GlslTokenizer() {
   }

   static String join(List<sg.GlslTokenizer.Token> tokens) {
      StringBuilder source = new StringBuilder();

      for (sg.GlslTokenizer.Token token : tokens) {
         source.append(token.text());
      }

      return source.toString();
   }

   static int skipBlankForward(List<sg.GlslTokenizer.Token> tokens, int startIndex) {
      int index = startIndex;

      while (index < tokens.size() && tokens.get(index).blank()) {
         index++;
      }

      return index;
   }

   static int skipBlankBackward(List<sg.GlslTokenizer.Token> tokens, int startIndex) {
      int index = startIndex;

      while (index >= 0 && tokens.get(index).blank()) {
         index--;
      }

      return index;
   }

   static boolean isIdentifierStart(char character) {
      return character >= 'a' && character <= 'z'
         || character >= 'A' && character <= 'Z'
         || character == '_';
   }

   record Token(int type, String text) {
      boolean isIdent(String name) {
         return this.type == 0 && this.text.equals(name);
      }

      boolean is(String operator) {
         return this.type == 2 && this.text.equals(operator);
      }

      boolean blank() {
         return this.type == 3 || this.type == 4 || this.type == 5;
      }
   }
}
