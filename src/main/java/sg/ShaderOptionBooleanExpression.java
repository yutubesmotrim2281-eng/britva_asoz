package sg;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Predicate;

final class ShaderOptionBooleanExpression {
   private static final String TRUE_TOKEN = "true";
   private static final String ONE_TOKEN = "1";
   private static final String FALSE_TOKEN = "false";
   private static final String ZERO_TOKEN = "0";

   private static void reduceOperators(Deque<Character> operators, Deque<Boolean> values, boolean stopAtParenthesis) {
      boolean value = values.pop();

      while (!operators.isEmpty() && (!stopAtParenthesis || operators.peek() != '(')) {
         value = applyOperator(operators.pop(), value, values);
      }

      if (!operators.isEmpty() && operators.peek() == '(') {
         operators.pop();
         if (!operators.isEmpty() && operators.peek() == '!') {
            operators.pop();
            value = !value;
         }
      }

      values.push(value);
   }

   private static boolean evaluateToken(String token, Predicate<String> optionEnabled, Deque<Character> operators) {
      String trimmedToken = token.trim();
      boolean value;
      if (trimmedToken.equals(TRUE_TOKEN) || trimmedToken.equals(ONE_TOKEN)) {
         value = true;
      } else if (!trimmedToken.equals(FALSE_TOKEN) && !trimmedToken.equals(ZERO_TOKEN)) {
         value = optionEnabled.test(trimmedToken);
      } else {
         value = false;
      }

      if (!operators.isEmpty() && operators.peek() == '!') {
         operators.pop();
         return !value;
      } else {
         return value;
      }
   }

   private ShaderOptionBooleanExpression() {
   }

   static boolean evaluate(String expression, Predicate<String> optionEnabled) {
      try {
         StringBuilder token = new StringBuilder();
         Deque<Character> operators = new ArrayDeque<>();
         Deque<Boolean> values = new ArrayDeque<>();

         for (int index = 0; index < expression.length(); index++) {
            char character = expression.charAt(index);
            switch (character) {
               case ' ':
                  break;
               case '!':
                  operators.push('!');
                  break;
               case '&':
                  if (token.length() > 0) {
                     values.push(
                        evaluateToken(token.toString(), optionEnabled, operators)
                     );
                     token = new StringBuilder();
                  }

                  if (operators.isEmpty() || operators.peek() != '&') {
                     operators.push('(');
                  }

                  index++;
                  operators.push('&');
                  break;
               case '(':
                  operators.push('(');
                  break;
               case ')':
                  if (token.length() > 0) {
                     values.push(
                        evaluateToken(token.toString(), optionEnabled, operators)
                     );
                     token = new StringBuilder();
                  }

                  if (!operators.isEmpty() && operators.peek() == '&') {
                     reduceOperators(operators, values, true);
                  }

                  reduceOperators(operators, values, true);
                  break;
               case '|':
                  if (token.length() > 0) {
                     values.push(
                        evaluateToken(token.toString(), optionEnabled, operators)
                     );
                     token = new StringBuilder();
                  }

                  if (!operators.isEmpty() && operators.peek() == '&') {
                     reduceOperators(operators, values, true);
                  }

                  index++;
                  operators.push('|');
                  break;
               default:
                  token.append(character);
            }
         }

         if (token.length() > 0) {
            values.push(evaluateToken(token.toString(), optionEnabled, operators));
         }

         reduceOperators(operators, values, false);
         boolean result = values.pop();
         return values.isEmpty() && operators.isEmpty() ? result : true;
      } catch (RuntimeException malformedExpression) {
         return true;
      }
   }

   private static boolean applyOperator(char operator, boolean right, Deque<Boolean> values) {
      switch (operator) {
         case '!':
            return !right;
         case '&':
            return values.pop() && right;
         case '|':
            return values.pop() || right;
         default:
            return right;
      }
   }
}
