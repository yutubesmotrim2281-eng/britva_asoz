package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;

final class ShaderExpressionEngine {
   static final int BOOLEAN_TYPE = 0;
   static final int INTEGER_TYPE = 1;
   static final int FLOAT_TYPE = 2;
   private static final Random RANDOM = new Random();
   private static final String[][] BINARY_OPERATORS = new String[][]{
      {sg.ShaderExpressionEngine.LOGICAL_OR_OPERATOR},
      {sg.ShaderExpressionEngine.LOGICAL_AND_OPERATOR},
      {sg.ShaderExpressionEngine.EQUAL_OPERATOR, sg.ShaderExpressionEngine.NOT_EQUAL_OPERATOR},
      {sg.ShaderExpressionEngine.LESS_THAN_OPERATOR, sg.ShaderExpressionEngine.GREATER_THAN_OPERATOR, sg.ShaderExpressionEngine.LESS_OR_EQUAL_OPERATOR, sg.ShaderExpressionEngine.GREATER_OR_EQUAL_OPERATOR},
      {sg.ShaderExpressionEngine.ADD_OPERATOR, sg.ShaderExpressionEngine.SUBTRACT_OPERATOR},
      {sg.ShaderExpressionEngine.MULTIPLY_OPERATOR, sg.ShaderExpressionEngine.DIVIDE_OPERATOR, sg.ShaderExpressionEngine.REMAINDER_OPERATOR}
   };
   private static final String LOGICAL_OR_OPERATOR = "||";
   private static final String LOGICAL_AND_OPERATOR = "&&";
   private static final String EQUAL_OPERATOR = "==";
   private static final String NOT_EQUAL_OPERATOR = "!=";
   private static final String LESS_THAN_OPERATOR = "<";
   private static final String GREATER_THAN_OPERATOR = ">";
   private static final String LESS_OR_EQUAL_OPERATOR = "<=";
   private static final String GREATER_OR_EQUAL_OPERATOR = ">=";
   private static final String ADD_OPERATOR = "+";
   private static final String SUBTRACT_OPERATOR = "-";
   private static final String MULTIPLY_OPERATOR = "*";
   private static final String DIVIDE_OPERATOR = "/";
   private static final String REMAINDER_OPERATOR = "%";

   private ShaderExpressionEngine() {
   }

   static sg.ShaderExpressionEngine.Node parse(String expression) {
      List<sg.GlslTokenizer.Token> expressionTokens = new ArrayList<>();

      for (sg.GlslTokenizer.Token token : sg.GlslTokenizer.tokenize(expression)) {
         if (!token.blank()) {
            expressionTokens.add(token);
         }
      }

      sg.ShaderExpressionEngine.Parser parser = new sg.ShaderExpressionEngine.Parser(expressionTokens);
      return parser.parse();
   }

   private static final class Access extends sg.ShaderExpressionEngine.Node {
      private final sg.ShaderExpressionEngine.Node source;
      private final int[] componentIndices;

      @Override
      sg.ShaderExpressionEngine.Value evaluate(sg.ShaderExpressionEngine.Scope scope) {
         sg.ShaderExpressionEngine.Value sourceValue = this.source.evaluate(scope);
         double[] selectedComponents = new double[this.componentIndices.length];

         for (int componentIndex = 0; componentIndex < selectedComponents.length; componentIndex++) {
            selectedComponents[componentIndex] = sourceValue.component(this.componentIndices[componentIndex]);
         }

         return new sg.ShaderExpressionEngine.Value(sourceValue.type == 0 ? 2 : sourceValue.type, selectedComponents);
      }

      @Override
      void collectVariables(List<String> variables) {
         this.source.collectVariables(variables);
      }

      Access(sg.ShaderExpressionEngine.Node source, int[] componentIndices) {
         this.source = source;
         this.componentIndices = componentIndices;
      }
   }

   private static final class Binary extends sg.ShaderExpressionEngine.Node {
      private final String operator;
      private final sg.ShaderExpressionEngine.Node left;
      private final sg.ShaderExpressionEngine.Node right;
      private static final String LOGICAL_AND_OPERATOR = "&&";
      private static final String LOGICAL_OR_OPERATOR = "||";
      private static final String EQUAL_OPERATOR = "==";
      private static final String NOT_EQUAL_OPERATOR = "!=";
      private static final String LESS_THAN_OPERATOR = "<";
      private static final String GREATER_THAN_OPERATOR = ">";
      private static final String LESS_OR_EQUAL_OPERATOR = "<=";
      private static final String GREATER_OR_EQUAL_OPERATOR = ">=";
      private static final String INTEGER_DIVISION_EXCLUSION_OPERATOR = "/";
      private static final String ADD_OPERATOR = "+";
      private static final String SUBTRACT_OPERATOR = "-";
      private static final String MULTIPLY_OPERATOR = "*";
      private static final String DIVIDE_OPERATOR = "/";
      private static final String REMAINDER_OPERATOR = "%";

      @Override
      void collectVariables(List<String> variables) {
         this.left.collectVariables(variables);
         this.right.collectVariables(variables);
      }

      Binary(String operator, sg.ShaderExpressionEngine.Node left, sg.ShaderExpressionEngine.Node right) {
         this.operator = operator;
         this.left = left;
         this.right = right;
      }

      @Override
      sg.ShaderExpressionEngine.Value evaluate(sg.ShaderExpressionEngine.Scope scope) {
         sg.ShaderExpressionEngine.Value leftValue = this.left.evaluate(scope);
         if (this.operator.equals(LOGICAL_AND_OPERATOR)) {
            return sg.ShaderExpressionEngine.Value.ofBoolean(leftValue.booleanValue() && this.right.evaluate(scope).booleanValue());
         }

         if (this.operator.equals(LOGICAL_OR_OPERATOR)) {
            return sg.ShaderExpressionEngine.Value.ofBoolean(leftValue.booleanValue() || this.right.evaluate(scope).booleanValue());
         }

         sg.ShaderExpressionEngine.Value rightValue = this.right.evaluate(scope);
         switch (this.operator) {
            case EQUAL_OPERATOR:
               return sg.ShaderExpressionEngine.Value.ofBoolean(leftValue.scalar() == rightValue.scalar());
            case NOT_EQUAL_OPERATOR:
               return sg.ShaderExpressionEngine.Value.ofBoolean(leftValue.scalar() != rightValue.scalar());
            case LESS_THAN_OPERATOR:
               return sg.ShaderExpressionEngine.Value.ofBoolean(leftValue.scalar() < rightValue.scalar());
            case GREATER_THAN_OPERATOR:
               return sg.ShaderExpressionEngine.Value.ofBoolean(leftValue.scalar() > rightValue.scalar());
            case LESS_OR_EQUAL_OPERATOR:
               return sg.ShaderExpressionEngine.Value.ofBoolean(leftValue.scalar() <= rightValue.scalar());
            case GREATER_OR_EQUAL_OPERATOR:
               return sg.ShaderExpressionEngine.Value.ofBoolean(leftValue.scalar() >= rightValue.scalar());
            default:
               int componentCount = Math.max(leftValue.componentCount(), rightValue.componentCount());
               boolean integerResult = leftValue.type == 1 && rightValue.type == 1 && !this.operator.equals(INTEGER_DIVISION_EXCLUSION_OPERATOR);
               double[] resultComponents = new double[componentCount];

               for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
                  double leftComponent = leftValue.component(componentIndex);
                  double rightComponent = rightValue.component(componentIndex);

                  resultComponents[componentIndex] = switch (this.operator) {
                     case ADD_OPERATOR -> leftComponent + rightComponent;
                     case SUBTRACT_OPERATOR -> leftComponent - rightComponent;
                     case MULTIPLY_OPERATOR -> leftComponent * rightComponent;
                     case DIVIDE_OPERATOR -> rightComponent == 0.0 ? 0.0 : leftComponent / rightComponent;
                     case REMAINDER_OPERATOR -> rightComponent == 0.0
                        ? 0.0
                        : (
                           integerResult
                              ? (long)leftComponent % (long)rightComponent
                              : leftComponent % rightComponent
                        );
                     default -> 0.0;
                  };
               }

               return new sg.ShaderExpressionEngine.Value(integerResult ? 1 : 2, resultComponents);
         }
      }
   }

   private static final class Call extends sg.ShaderExpressionEngine.Node {
      private final String function;
      private final List<sg.ShaderExpressionEngine.Node> arguments;
      private final sg.ShaderExpressionEngine.Smooth smoother = new sg.ShaderExpressionEngine.Smooth();
      private static final String FUNCTION_IF = "if";
      private static final String FUNCTION_SMOOTH = "smooth";
      private static final String FUNCTION_SIN = "sin";
      private static final String FUNCTION_COS = "cos";
      private static final String FUNCTION_TAN = "tan";
      private static final String FUNCTION_ASIN = "asin";
      private static final String FUNCTION_ACOS = "acos";
      private static final String FUNCTION_ATAN = "atan";
      private static final String FUNCTION_ATAN2 = "atan2";
      private static final String FUNCTION_TORAD = "torad";
      private static final String FUNCTION_RADIANS = "radians";
      private static final String FUNCTION_TODEG = "todeg";
      private static final String FUNCTION_DEGREES = "degrees";
      private static final String FUNCTION_POW = "pow";
      private static final String FUNCTION_EXP = "exp";
      private static final String FUNCTION_EXP2 = "exp2";
      private static final String FUNCTION_EXP10 = "exp10";
      private static final String FUNCTION_LOG = "log";
      private static final String FUNCTION_LOG2 = "log2";
      private static final String FUNCTION_LOG10 = "log10";
      private static final String FUNCTION_SQRT = "sqrt";
      private static final String FUNCTION_ABS = "abs";
      private static final String FUNCTION_SIGN = "sign";
      private static final String FUNCTION_SIGNUM = "signum";
      private static final String FUNCTION_FLOOR = "floor";
      private static final String FUNCTION_CEIL = "ceil";
      private static final String FUNCTION_FRAC = "frac";
      private static final String FUNCTION_MIN = "min";
      private static final String FUNCTION_MAX = "max";
      private static final String FUNCTION_CLAMP = "clamp";
      private static final String FUNCTION_MIX = "mix";
      private static final String FUNCTION_ROUND = "round";
      private static final String FUNCTION_FRACT = "fract";
      private static final String FUNCTION_MOD = "mod";
      private static final String FUNCTION_STEP = "step";
      private static final String FUNCTION_SMOOTHSTEP = "smoothstep";
      private static final String FUNCTION_INVERSESQRT = "inversesqrt";
      private static final String FUNCTION_LENGTH = "length";
      private static final String FUNCTION_DISTANCE = "distance";
      private static final String FUNCTION_DOT = "dot";
      private static final String FUNCTION_NORMALIZE = "normalize";
      private static final String FUNCTION_CROSS = "cross";
      private static final String FUNCTION_EDGE = "edge";
      private static final String FUNCTION_FMOD = "fmod";
      private static final String FUNCTION_RANDOM = "random";
      private static final String FUNCTION_RANDOM_INT = "randomInt";
      private static final String FUNCTION_BETWEEN = "between";
      private static final String FUNCTION_EQUALS = "equals";
      private static final String FUNCTION_IN = "in";
      private static final String FUNCTION_VEC2 = "vec2";
      private static final String FUNCTION_VEC3 = "vec3";
      private static final String FUNCTION_VEC4 = "vec4";
      private static final String FUNCTION_IVEC2 = "ivec2";
      private static final String FUNCTION_IVEC3 = "ivec3";
      private static final String FUNCTION_IVEC4 = "ivec4";
      private static final String FUNCTION_BVEC2 = "bvec2";
      private static final String FUNCTION_BVEC3 = "bvec3";
      private static final String FUNCTION_BVEC4 = "bvec4";
      private static final double EXP2_BASE = 2.0;
      private static final double EXP10_BASE = 10.0;
      private static final double LOG2_BASE = 2.0;
      private static final double SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0;
      private static final double SMOOTHSTEP_QUADRATIC_COEFFICIENT = 2.0;

      Call(String function, List<sg.ShaderExpressionEngine.Node> arguments) {
         this.function = function;
         this.arguments = arguments;
      }

      @Override
      sg.ShaderExpressionEngine.Value evaluate(sg.ShaderExpressionEngine.Scope scope) {
         if (this.function.equals(FUNCTION_IF)) {
            for (int conditionIndex = 0; conditionIndex + 1 < this.arguments.size(); conditionIndex += 2) {
               if (this.arguments.get(conditionIndex).evaluate(scope).booleanValue()) {
                  return this.arguments.get(conditionIndex + 1).evaluate(scope);
               }
            }

            return this.arguments.get(this.arguments.size() - 1).evaluate(scope);
         } else {
            if (this.function.equals(FUNCTION_SMOOTH)) {
               return this.evaluateSmooth(scope);
            }

            List<sg.ShaderExpressionEngine.Value> argumentValues = new ArrayList<>(this.arguments.size());

            for (sg.ShaderExpressionEngine.Node argument : this.arguments) {
               argumentValues.add(argument.evaluate(scope));
            }

            return this.evaluateFunction(argumentValues);
         }
      }

      private sg.ShaderExpressionEngine.Value evaluateSmooth(sg.ShaderExpressionEngine.Scope scope) {
         int valueArgumentIndex = this.arguments.size() != 2 && this.arguments.size() != 4 ? 0 : 1;
         if (this.arguments.size() == 3 && this.arguments.get(0) instanceof sg.ShaderExpressionEngine.Constant) {
            valueArgumentIndex = 1;
         }

         sg.ShaderExpressionEngine.Value targetValue = this.arguments.get(valueArgumentIndex).evaluate(scope);
         float riseTime = this.arguments.size() > valueArgumentIndex + 1
            ? (float)this.arguments.get(valueArgumentIndex + 1).evaluate(scope).scalar()
            : 1.0F;
         float fallTime = this.arguments.size() > valueArgumentIndex + 2
            ? (float)this.arguments.get(valueArgumentIndex + 2).evaluate(scope).scalar()
            : riseTime;
         return sg.ShaderExpressionEngine.Value.ofFloat(
            this.smoother.update((float)targetValue.scalar(), riseTime, fallTime, scope.frameTime())
         );
      }

      private static double dot(sg.ShaderExpressionEngine.Value left, sg.ShaderExpressionEngine.Value right) {
         double dotProduct = 0.0;

         for (int componentIndex = 0;
            componentIndex < Math.max(left.componentCount(), right.componentCount());
            componentIndex++
         ) {
            dotProduct += left.component(componentIndex) * right.component(componentIndex);
         }

         return dotProduct;
      }

      private sg.ShaderExpressionEngine.Value mapComponents(sg.ShaderExpressionEngine.Value value, DoubleUnaryOperator operation) {
         double[] resultComponents = new double[value.componentCount()];

         for (int componentIndex = 0; componentIndex < resultComponents.length; componentIndex++) {
            resultComponents[componentIndex] = operation.applyAsDouble(value.component(componentIndex));
         }

         return new sg.ShaderExpressionEngine.Value(value.type == 0 ? 2 : value.type, resultComponents);
      }

      @Override
      void collectVariables(List<String> variables) {
         for (sg.ShaderExpressionEngine.Node argument : this.arguments) {
            argument.collectVariables(variables);
         }
      }

      private sg.ShaderExpressionEngine.Value evaluateFunction(List<sg.ShaderExpressionEngine.Value> argumentValues) {
         double firstScalar = argumentValues.isEmpty() ? 0.0 : argumentValues.get(0).scalar();
         double secondScalar = argumentValues.size() > 1 ? argumentValues.get(1).scalar() : 0.0;
         double thirdScalar = argumentValues.size() > 2 ? argumentValues.get(2).scalar() : 0.0;
         switch (this.function) {
            case FUNCTION_SIN:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.sin(firstScalar));
            case FUNCTION_COS:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.cos(firstScalar));
            case FUNCTION_TAN:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.tan(firstScalar));
            case FUNCTION_ASIN:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.asin(firstScalar));
            case FUNCTION_ACOS:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.acos(firstScalar));
            case FUNCTION_ATAN:
               return sg.ShaderExpressionEngine.Value.ofFloat(
                  argumentValues.size() > 1
                     ? Math.atan2(firstScalar, secondScalar)
                     : Math.atan(firstScalar)
               );
            case FUNCTION_ATAN2:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.atan2(firstScalar, secondScalar));
            case FUNCTION_TORAD:
            case FUNCTION_RADIANS:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.toRadians(firstScalar));
            case FUNCTION_TODEG:
            case FUNCTION_DEGREES:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.toDegrees(firstScalar));
            case FUNCTION_POW:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.pow(firstScalar, secondScalar));
            case FUNCTION_EXP:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.exp(firstScalar));
            case FUNCTION_EXP2:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.pow(EXP2_BASE, firstScalar));
            case FUNCTION_EXP10:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.pow(EXP10_BASE, firstScalar));
            case FUNCTION_LOG:
               return sg.ShaderExpressionEngine.Value.ofFloat(
                  argumentValues.size() > 1
                     ? Math.log(secondScalar) / Math.log(firstScalar)
                     : Math.log(firstScalar)
               );
            case FUNCTION_LOG2:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.log(firstScalar) / Math.log(LOG2_BASE));
            case FUNCTION_LOG10:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.log10(firstScalar));
            case FUNCTION_SQRT:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.sqrt(firstScalar));
            case FUNCTION_ABS:
               return this.mapComponents(argumentValues.get(0), Math::abs);
            case FUNCTION_SIGN:
            case FUNCTION_SIGNUM:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.signum(firstScalar));
            case FUNCTION_FLOOR:
               return this.mapComponents(argumentValues.get(0), Math::floor);
            case FUNCTION_CEIL:
               return this.mapComponents(argumentValues.get(0), Math::ceil);
            case FUNCTION_FRAC:
               return this.mapComponents(argumentValues.get(0), component -> component - Math.floor(component));
            case FUNCTION_MIN:
               return this.minOrMax(argumentValues, true);
            case FUNCTION_MAX:
               return this.minOrMax(argumentValues, false);
            case FUNCTION_CLAMP:
               return this.combineComponents(
                  argumentValues,
                  clampComponents -> Math.max(clampComponents[1], Math.min(clampComponents[2], clampComponents[0]))
               );
            case FUNCTION_MIX:
               return this.combineComponents(
                  argumentValues,
                  mixComponents -> mixComponents[0] + (mixComponents[1] - mixComponents[0]) * mixComponents[2]
               );
            case FUNCTION_ROUND:
               return this.mapComponents(argumentValues.get(0), component -> Math.round(component));
            case FUNCTION_FRACT:
               return this.mapComponents(argumentValues.get(0), component -> component - Math.floor(component));
            case FUNCTION_MOD:
               return this.combineComponents(
                  argumentValues,
                  modComponents -> modComponents[1] == 0.0
                     ? 0.0
                     : modComponents[0] - modComponents[1] * Math.floor(modComponents[0] / modComponents[1])
               );
            case FUNCTION_STEP:
               return this.combineComponents(argumentValues, stepComponents -> stepComponents[1] < stepComponents[0] ? 0.0 : 1.0);
            case FUNCTION_SMOOTHSTEP:
               return this.combineComponents(
                  argumentValues,
                  smoothstepComponents -> {
                     double edgeRange = smoothstepComponents[1] - smoothstepComponents[0];
                     double normalizedPosition = edgeRange == 0.0
                        ? (smoothstepComponents[2] < smoothstepComponents[0] ? 0.0 : 1.0)
                        : Math.max(0.0, Math.min(1.0, (smoothstepComponents[2] - smoothstepComponents[0]) / edgeRange));
                     return normalizedPosition * normalizedPosition * (SMOOTHSTEP_CUBIC_COEFFICIENT - SMOOTHSTEP_QUADRATIC_COEFFICIENT * normalizedPosition);
                  }
               );
            case FUNCTION_INVERSESQRT:
               return this.mapComponents(
                  argumentValues.get(0), component -> component <= 0.0 ? 0.0 : 1.0 / Math.sqrt(component)
               );
            case FUNCTION_LENGTH:
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.sqrt(dot(argumentValues.get(0), argumentValues.get(0))));
            case FUNCTION_DISTANCE:
               sg.ShaderExpressionEngine.Value difference = this.combineComponents(
                  argumentValues, distanceComponents -> distanceComponents[0] - distanceComponents[1]
               );
               return sg.ShaderExpressionEngine.Value.ofFloat(Math.sqrt(dot(difference, difference)));
            case FUNCTION_DOT:
               return sg.ShaderExpressionEngine.Value.ofFloat(dot(argumentValues.get(0), argumentValues.get(1)));
            case FUNCTION_NORMALIZE:
               double vectorLength = Math.sqrt(dot(argumentValues.get(0), argumentValues.get(0)));
               return this.mapComponents(
                  argumentValues.get(0),
                  component -> vectorLength == 0.0 ? 0.0 : component / vectorLength
               );
            case FUNCTION_CROSS:
               sg.ShaderExpressionEngine.Value leftVector = argumentValues.get(0);
               sg.ShaderExpressionEngine.Value rightVector = argumentValues.get(1);
               return sg.ShaderExpressionEngine.Value.ofVector(
                  leftVector.component(1) * rightVector.component(2)
                     - leftVector.component(2) * rightVector.component(1),
                  leftVector.component(2) * rightVector.component(0)
                     - leftVector.component(0) * rightVector.component(2),
                  leftVector.component(0) * rightVector.component(1)
                     - leftVector.component(1) * rightVector.component(0)
               );
            case FUNCTION_EDGE:
               return sg.ShaderExpressionEngine.Value.ofFloat(secondScalar < firstScalar ? 0.0 : 1.0);
            case FUNCTION_FMOD:
               return sg.ShaderExpressionEngine.Value.ofFloat(
                  secondScalar == 0.0
                     ? 0.0
                     : (firstScalar % secondScalar + secondScalar) % secondScalar
               );
            case FUNCTION_RANDOM:
               return sg.ShaderExpressionEngine.Value.ofFloat(
                  argumentValues.size() > 1
                     ? firstScalar + sg.ShaderExpressionEngine.RANDOM.nextDouble() * (secondScalar - firstScalar)
                     : sg.ShaderExpressionEngine.RANDOM.nextDouble()
               );
            case FUNCTION_RANDOM_INT:
               return sg.ShaderExpressionEngine.Value.ofInteger(
                  argumentValues.size() > 1
                     ? (long)(
                        firstScalar
                           + sg.ShaderExpressionEngine.RANDOM.nextInt((int)Math.max(1.0, secondScalar - firstScalar))
                     )
                     : sg.ShaderExpressionEngine.RANDOM.nextInt((int)Math.max(1.0, firstScalar))
               );
            case FUNCTION_BETWEEN:
               return sg.ShaderExpressionEngine.Value.ofBoolean(
                  firstScalar >= secondScalar && firstScalar <= thirdScalar
               );
            case FUNCTION_EQUALS:
               return sg.ShaderExpressionEngine.Value.ofBoolean(
                  argumentValues.size() > 2
                     ? Math.abs(firstScalar - secondScalar) <= thirdScalar
                     : firstScalar == secondScalar
               );
            case FUNCTION_IN:
               for (int argumentIndex = 1; argumentIndex < argumentValues.size(); argumentIndex++) {
                  if (argumentValues.get(argumentIndex).scalar() == firstScalar) {
                     return sg.ShaderExpressionEngine.Value.ofBoolean(true);
                  }
               }

               return sg.ShaderExpressionEngine.Value.ofBoolean(false);
            case FUNCTION_VEC2:
            case FUNCTION_VEC3:
            case FUNCTION_VEC4:
            case FUNCTION_IVEC2:
            case FUNCTION_IVEC3:
            case FUNCTION_IVEC4:
            case FUNCTION_BVEC2:
            case FUNCTION_BVEC3:
            case FUNCTION_BVEC4:
               double[] vectorComponents = new double[argumentValues.size()];

               for (int componentIndex = 0;
                  componentIndex < vectorComponents.length;
                  componentIndex++
               ) {
                  vectorComponents[componentIndex] = argumentValues.get(componentIndex).scalar();
               }

               return sg.ShaderExpressionEngine.Value.ofVector(vectorComponents);
            default:
               throw new IllegalStateException("Неизвестная функция " + this.function);
         }
      }

      private sg.ShaderExpressionEngine.Value combineComponents(List<sg.ShaderExpressionEngine.Value> argumentValues, ToDoubleFunction<double[]> componentOperation) {
         int componentCount = 1;

         for (sg.ShaderExpressionEngine.Value argumentValue : argumentValues) {
            componentCount = Math.max(componentCount, argumentValue.componentCount());
         }

         double[] resultComponents = new double[componentCount];
         double[] argumentComponents = new double[argumentValues.size()];

         for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
            for (int argumentIndex = 0; argumentIndex < argumentComponents.length; argumentIndex++) {
               argumentComponents[argumentIndex] = argumentValues.get(argumentIndex).component(componentIndex);
            }

            resultComponents[componentIndex] = componentOperation.applyAsDouble(argumentComponents);
         }

         return componentCount == 1
            ? sg.ShaderExpressionEngine.Value.ofFloat(resultComponents[0])
            : sg.ShaderExpressionEngine.Value.ofVector(resultComponents);
      }

      private sg.ShaderExpressionEngine.Value minOrMax(List<sg.ShaderExpressionEngine.Value> argumentValues, boolean minimum) {
         boolean allIntegers = true;
         double extremeValue = argumentValues.get(0).scalar();

         for (sg.ShaderExpressionEngine.Value argumentValue : argumentValues) {
            allIntegers &= argumentValue.type == 1;
            extremeValue = minimum
               ? Math.min(extremeValue, argumentValue.scalar())
               : Math.max(extremeValue, argumentValue.scalar());
         }

         return allIntegers
            ? sg.ShaderExpressionEngine.Value.ofInteger((long)extremeValue)
            : sg.ShaderExpressionEngine.Value.ofFloat(extremeValue);
      }
   }

   private static final class Constant extends sg.ShaderExpressionEngine.Node {
      private final sg.ShaderExpressionEngine.Value value;

      Constant(sg.ShaderExpressionEngine.Value value) {
         this.value = value;
      }

      @Override
      sg.ShaderExpressionEngine.Value evaluate(sg.ShaderExpressionEngine.Scope scope) {
         return this.value;
      }
   }

   private static final class Indexed extends sg.ShaderExpressionEngine.Node {
      private final sg.ShaderExpressionEngine.Node source;
      private final int index;

      @Override
      sg.ShaderExpressionEngine.Value evaluate(sg.ShaderExpressionEngine.Scope scope) {
         sg.ShaderExpressionEngine.Value sourceValue = this.source.evaluate(scope);
         int matrixDimension = sourceValue.components.length == 16
            ? 4
            : (sourceValue.components.length == 9 ? 3 : 0);
         if (matrixDimension == 0) {
            return new sg.ShaderExpressionEngine.Value(2, sourceValue.component(this.index));
         }

         double[] columnComponents = new double[matrixDimension];

         for (int componentIndex = 0; componentIndex < matrixDimension; componentIndex++) {
            columnComponents[componentIndex] = sourceValue.component(
               this.index * matrixDimension + componentIndex
            );
         }

         return new sg.ShaderExpressionEngine.Value(2, columnComponents);
      }

      Indexed(sg.ShaderExpressionEngine.Node source, int index) {
         this.source = source;
         this.index = index;
      }

      @Override
      void collectVariables(List<String> variables) {
         this.source.collectVariables(variables);
      }
   }

   abstract static class Node {
      abstract sg.ShaderExpressionEngine.Value evaluate(sg.ShaderExpressionEngine.Scope scope);

      void collectVariables(List<String> variables) {
      }
   }

   private static final class Parser {
      private final List<sg.GlslTokenizer.Token> tokens;
      private int position;
      private static final String UNARY_MINUS_TOKEN = "-";
      private static final String NEGATE_OPERATOR_TOKEN = "-";
      private static final String LOGICAL_NOT_TOKEN = "!";
      private static final String LOGICAL_NOT_OPERATOR_TOKEN = "!";
      private static final String UNARY_PLUS_TOKEN = "+";
      private static final String NUMERIC_POSTFIX_DOT_PREFIX = ".";
      private static final String POSTFIX_DOT_TOKEN = ".";
      private static final String DEFAULT_SWIZZLE_COMPONENT = "x";
      private static final String INDEX_COMPONENT_SEPARATOR_REGEX = "\\.";
      private static final String EMPTY_EXPRESSION_MESSAGE = "Пустое выражение";
      private static final String GROUP_OPEN_TOKEN = "(";
      private static final String GROUP_CLOSE_TOKEN = ")";
      private static final String FUNCTION_OPEN_TOKEN = "(";
      private static final String EMPTY_ARGUMENT_LIST_CLOSE_TOKEN = ")";
      private static final String ARGUMENT_SEPARATOR_TOKEN = ",";
      private static final String ARGUMENT_LIST_CLOSE_TOKEN = ")";
      private static final String SWIZZLE_Y_COMPONENT = "y";
      private static final String SWIZZLE_G_COMPONENT = "g";
      private static final String SWIZZLE_T_COMPONENT = "t";
      private static final String SWIZZLE_ONE_COMPONENT = "1";
      private static final String SWIZZLE_Z_COMPONENT = "z";
      private static final String SWIZZLE_B_COMPONENT = "b";
      private static final String SWIZZLE_P_COMPONENT = "p";
      private static final String SWIZZLE_TWO_COMPONENT = "2";
      private static final String SWIZZLE_W_COMPONENT = "w";
      private static final String SWIZZLE_A_COMPONENT = "a";
      private static final String SWIZZLE_Q_COMPONENT = "q";
      private static final String SWIZZLE_THREE_COMPONENT = "3";

      private boolean match(String expectedToken) {
         if (this.position < this.tokens.size() && this.tokens.get(this.position).is(expectedToken)) {
            this.position++;
            return true;
         } else {
            return false;
         }
      }

      private sg.ShaderExpressionEngine.Node parsePostfix() {
         sg.ShaderExpressionEngine.Node expression = this.parsePrimary();

         while (this.position < this.tokens.size()) {
            sg.GlslTokenizer.Token postfixToken = this.tokens.get(this.position);
            if (postfixToken.type() == 1 && postfixToken.text().startsWith(NUMERIC_POSTFIX_DOT_PREFIX)) {
               this.position++;
               expression = parseIndices(expression, postfixToken.text().substring(1));
            } else {
               if (!this.match(POSTFIX_DOT_TOKEN)) {
                  break;
               }

               sg.GlslTokenizer.Token componentToken = this.tokens.get(this.position);
               this.position++;
               if (componentToken.type() == 1) {
                  expression = parseIndices(expression, componentToken.text());
               } else {
                  String swizzle = componentToken.text();
                  int[] componentIndices = new int[Math.max(1, swizzle.length())];

                  for (int componentIndex = 0; componentIndex < componentIndices.length; componentIndex++) {
                     componentIndices[componentIndex] = swizzleComponentIndex(
                        swizzle.length() == 0 ? DEFAULT_SWIZZLE_COMPONENT : String.valueOf(swizzle.charAt(componentIndex))
                     );
                  }

                  expression = new sg.ShaderExpressionEngine.Access(expression, componentIndices);
               }
            }
         }

         return expression;
      }

      private sg.ShaderExpressionEngine.Node parseBinary(int precedenceLevel) {
         if (precedenceLevel >= sg.ShaderExpressionEngine.BINARY_OPERATORS.length) {
            return this.parseUnary();
         }

         sg.ShaderExpressionEngine.Node leftExpression = this.parseBinary(precedenceLevel + 1);

         while (true) {
            String operator = null;
            if (this.position < this.tokens.size()) {
               for (String candidateOperator : sg.ShaderExpressionEngine.BINARY_OPERATORS[precedenceLevel]) {
                  if (this.tokens.get(this.position).is(candidateOperator)) {
                     operator = candidateOperator;
                     break;
                  }
               }
            }

            if (operator == null) {
               return leftExpression;
            }

            this.position++;
            leftExpression = new sg.ShaderExpressionEngine.Binary(
               operator, leftExpression, this.parseBinary(precedenceLevel + 1)
            );
         }
      }

      private sg.ShaderExpressionEngine.Node parseUnary() {
         if (this.match(UNARY_MINUS_TOKEN)) {
            return new sg.ShaderExpressionEngine.Unary(NEGATE_OPERATOR_TOKEN, this.parseUnary());
         } else if (this.match(LOGICAL_NOT_TOKEN)) {
            return new sg.ShaderExpressionEngine.Unary(LOGICAL_NOT_OPERATOR_TOKEN, this.parseUnary());
         } else {
            return this.match(UNARY_PLUS_TOKEN) ? this.parseUnary() : this.parsePostfix();
         }
      }

      private static sg.ShaderExpressionEngine.Node parseIndices(sg.ShaderExpressionEngine.Node source, String indexExpression) {
         sg.ShaderExpressionEngine.Node indexedExpression = source;

         for (String indexText : indexExpression.split(INDEX_COMPONENT_SEPARATOR_REGEX, -1)) {
            if (!indexText.isEmpty()) {
               try {
                  indexedExpression = new sg.ShaderExpressionEngine.Indexed(indexedExpression, Integer.parseInt(indexText));
               } catch (NumberFormatException invalidIndex) {
                  return indexedExpression;
               }
            }
         }

         return indexedExpression;
      }

      Parser(List<sg.GlslTokenizer.Token> tokens) {
         this.tokens = tokens;
      }

      private sg.ShaderExpressionEngine.Node parsePrimary() {
         if (this.position >= this.tokens.size()) {
            throw new IllegalStateException(EMPTY_EXPRESSION_MESSAGE);
         }

         sg.GlslTokenizer.Token token = this.tokens.get(this.position);
         if (token.is(GROUP_OPEN_TOKEN)) {
            this.position++;
            sg.ShaderExpressionEngine.Node groupedExpression = this.parse();
            this.match(GROUP_CLOSE_TOKEN);
            return groupedExpression;
         }

         if (token.type() == 1) {
            this.position++;
            String numberText = token.text();
            boolean integerLiteral = numberText.indexOf(46) < 0
               && numberText.indexOf(101) < 0
               && numberText.indexOf(69) < 0;
            double numericValue = sg.GlslPreprocessor.parseNumber(numberText);
            return new sg.ShaderExpressionEngine.Constant(
               integerLiteral
                  ? sg.ShaderExpressionEngine.Value.ofInteger((long)numericValue)
                  : sg.ShaderExpressionEngine.Value.ofFloat(numericValue)
            );
         }

         if (token.type() == 0) {
            this.position++;
            if (!this.match(FUNCTION_OPEN_TOKEN)) {
               return new sg.ShaderExpressionEngine.Variable(token.text());
            }

            List<sg.ShaderExpressionEngine.Node> arguments = new ArrayList<>();
            if (!this.match(EMPTY_ARGUMENT_LIST_CLOSE_TOKEN)) {
               do {
                  arguments.add(this.parse());
               } while (this.match(ARGUMENT_SEPARATOR_TOKEN));

               this.match(ARGUMENT_LIST_CLOSE_TOKEN);
            }

            return new sg.ShaderExpressionEngine.Call(token.text(), arguments);
         } else {
            throw new IllegalStateException("Неожиданный символ " + token.text());
         }
      }

      private static int swizzleComponentIndex(String componentName) {
         switch (componentName) {
            case SWIZZLE_Y_COMPONENT:
            case SWIZZLE_G_COMPONENT:
            case SWIZZLE_T_COMPONENT:
            case SWIZZLE_ONE_COMPONENT:
               return 1;
            case SWIZZLE_Z_COMPONENT:
            case SWIZZLE_B_COMPONENT:
            case SWIZZLE_P_COMPONENT:
            case SWIZZLE_TWO_COMPONENT:
               return 2;
            case SWIZZLE_W_COMPONENT:
            case SWIZZLE_A_COMPONENT:
            case SWIZZLE_Q_COMPONENT:
            case SWIZZLE_THREE_COMPONENT:
               return 3;
            default:
               return 0;
         }
      }

      sg.ShaderExpressionEngine.Node parse() {
         return this.parseBinary(0);
      }
   }

   interface Scope {
      float frameTime();

      sg.ShaderExpressionEngine.Value lookup(String variableName);
   }

   private static final class Smooth {
      private static final double LN_TWO = Math.log(sg.ShaderExpressionEngine.Smooth.HALF_LIFE_LOG_BASE);
      private float value;
      private boolean initialized;
      private static final float SMOOTH_TIME_SCALE = 0.1F;
      private static final double HALF_LIFE_LOG_BASE = 2.0;

      float update(float target, float riseTime, float fallTime, float frameTime) {
         if (this.initialized && !sg.MenuWorldManager.isMenuWorld(Minecraft.getInstance().level)) {
            float smoothingTime = target > this.value ? riseTime : fallTime;
            if (smoothingTime <= 0.0F) {
               this.value = target;
               return this.value;
            } else {
               float decayRate = (float)(1.0 / (smoothingTime * SMOOTH_TIME_SCALE / LN_TWO));
               float blendFactor = 1.0F - (float)Math.exp(-decayRate * frameTime);
               this.value = this.value + (target - this.value) * blendFactor;
               return this.value;
            }
         } else {
            this.initialized = true;
            this.value = target;
            return this.value;
         }
      }
   }

   private static final class Unary extends sg.ShaderExpressionEngine.Node {
      private final String operator;
      private final sg.ShaderExpressionEngine.Node operand;
      private static final String LOGICAL_NOT_OPERATOR = "!";

      @Override
      void collectVariables(List<String> variables) {
         this.operand.collectVariables(variables);
      }

      @Override
      sg.ShaderExpressionEngine.Value evaluate(sg.ShaderExpressionEngine.Scope scope) {
         sg.ShaderExpressionEngine.Value operandValue = this.operand.evaluate(scope);
         if (this.operator.equals(LOGICAL_NOT_OPERATOR)) {
            return sg.ShaderExpressionEngine.Value.ofBoolean(!operandValue.booleanValue());
         }

         double[] negatedComponents = new double[operandValue.componentCount()];

         for (int componentIndex = 0; componentIndex < negatedComponents.length; componentIndex++) {
            negatedComponents[componentIndex] = -operandValue.component(componentIndex);
         }

         return new sg.ShaderExpressionEngine.Value(operandValue.type, negatedComponents);
      }

      Unary(String operator, sg.ShaderExpressionEngine.Node operand) {
         this.operator = operator;
         this.operand = operand;
      }
   }

   static final class Value {
      final int type;
      final double[] components;

      float[] toFloatArray(int componentCount) {
         float[] floatComponents = new float[componentCount];

         for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
            floatComponents[componentIndex] = (float)(
               componentIndex < this.components.length ? this.components[componentIndex] : 0.0
            );
         }

         return floatComponents;
      }

      double component(int index) {
         return index < this.components.length
            ? this.components[index]
            : this.components[this.components.length - 1];
      }

      double scalar() {
         return this.components.length == 0 ? 0.0 : this.components[0];
      }

      Value(int type, double... components) {
         this.type = type;
         this.components = components;
      }

      int componentCount() {
         return this.components.length;
      }

      static sg.ShaderExpressionEngine.Value ofInteger(long value) {
         return new sg.ShaderExpressionEngine.Value(1, value);
      }

      boolean booleanValue() {
         return this.scalar() != 0.0;
      }

      static sg.ShaderExpressionEngine.Value ofVector(double... components) {
         return new sg.ShaderExpressionEngine.Value(2, components);
      }

      static sg.ShaderExpressionEngine.Value ofFloat(double value) {
         return new sg.ShaderExpressionEngine.Value(2, value);
      }

      static sg.ShaderExpressionEngine.Value ofBoolean(boolean value) {
         return new sg.ShaderExpressionEngine.Value(0, value ? 1.0 : 0.0);
      }
   }

   private static final class Variable extends sg.ShaderExpressionEngine.Node {
      private final String name;

      Variable(String name) {
         this.name = name;
      }

      @Override
      void collectVariables(List<String> variables) {
         variables.add(this.name);
      }

      @Override
      sg.ShaderExpressionEngine.Value evaluate(sg.ShaderExpressionEngine.Scope scope) {
         sg.ShaderExpressionEngine.Value value = scope.lookup(this.name);
         if (value == null) {
            throw new IllegalStateException("Неизвестная переменная " + this.name);
         } else {
            return value;
         }
      }
   }
}
