package phase4;

/**
 * Evaluates arithmetic expressions using array-backed value and operator stacks.
 */
public class ExpressionEvaluator {
    private ExpressionEvaluator() {
    }

    public static double evaluate(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("Expression cannot be empty.");
        }

        double[] values = new double[expression.length() + 1];
        char[] operators = new char[expression.length() + 1];
        int valueCount = 0;
        int operatorCount = 0;
        boolean expectsValue = true;

        for (int index = 0; index < expression.length();) {
            char character = expression.charAt(index);
            if (Character.isWhitespace(character)) {
                index++;
                continue;
            }

            if (expectsValue) {
                if (character == '(') {
                    operators[operatorCount++] = '(';
                    index++;
                    continue;
                }
                if (character == '+' || character == '-') {
                    operators[operatorCount++] = character == '-' ? 'n' : 'p';
                    index++;
                    continue;
                }
                if (Character.isDigit(character) || character == '.') {
                    int numberStart = index;
                    boolean hasDigit = false;
                    boolean hasDecimalPoint = false;
                    while (index < expression.length()) {
                        char numberCharacter = expression.charAt(index);
                        if (Character.isDigit(numberCharacter)) {
                            hasDigit = true;
                            index++;
                        } else if (numberCharacter == '.' && !hasDecimalPoint) {
                            hasDecimalPoint = true;
                            index++;
                        } else {
                            break;
                        }
                    }
                    if (!hasDigit) {
                        throw new IllegalArgumentException("A number is required.");
                    }

                    String numberText = expression.substring(numberStart, index);
                    double number;
                    try {
                        number = Double.parseDouble(numberText);
                    } catch (NumberFormatException exception) {
                        throw new IllegalArgumentException("Invalid number: " + numberText);
                    }
                    if (!Double.isFinite(number)) {
                        throw new IllegalArgumentException("Number is outside the supported range.");
                    }

                    values[valueCount++] = number;
                    while (operatorCount > 0
                            && (operators[operatorCount - 1] == 'n'
                            || operators[operatorCount - 1] == 'p')) {
                        char unaryOperator = operators[--operatorCount];
                        values[valueCount - 1] = unaryOperator == 'n'
                                ? -values[valueCount - 1]
                                : values[valueCount - 1];
                        ensureFinite(values[valueCount - 1]);
                    }
                    expectsValue = false;
                    continue;
                }
                throw new IllegalArgumentException("Missing operand.");
            }

            if (character == ')') {
                while (operatorCount > 0 && operators[operatorCount - 1] != '(') {
                    valueCount = applyOperator(values, valueCount, operators[--operatorCount]);
                }
                if (operatorCount == 0) {
                    throw new IllegalArgumentException("Mismatched closing parenthesis.");
                }
                operatorCount--;
                while (operatorCount > 0
                        && (operators[operatorCount - 1] == 'n'
                        || operators[operatorCount - 1] == 'p')) {
                    char unaryOperator = operators[--operatorCount];
                    values[valueCount - 1] = unaryOperator == 'n'
                            ? -values[valueCount - 1]
                            : values[valueCount - 1];
                    ensureFinite(values[valueCount - 1]);
                }
                index++;
                continue;
            }

            if (character == '+' || character == '-' || character == '*'
                    || character == '/') {
                while (operatorCount > 0
                        && operators[operatorCount - 1] != '('
                        && precedence(operators[operatorCount - 1])
                        >= precedence(character)) {
                    valueCount = applyOperator(
                            values, valueCount, operators[--operatorCount]);
                }
                operators[operatorCount++] = character;
                expectsValue = true;
                index++;
                continue;
            }

            if (character == '(') {
                throw new IllegalArgumentException("Missing operator before parenthesis.");
            }
            throw new IllegalArgumentException("Unsupported character: " + character);
        }

        if (expectsValue) {
            throw new IllegalArgumentException("Expression is missing an operand.");
        }

        while (operatorCount > 0) {
            char operator = operators[--operatorCount];
            if (operator == '(') {
                throw new IllegalArgumentException("Mismatched opening parenthesis.");
            }
            if (operator == 'n' || operator == 'p') {
                throw new IllegalArgumentException("Expression is missing a value.");
            }
            valueCount = applyOperator(values, valueCount, operator);
        }

        if (valueCount != 1) {
            throw new IllegalArgumentException("Malformed expression.");
        }
        ensureFinite(values[0]);
        return values[0];
    }

    private static int applyOperator(double[] values, int valueCount, char operator) {
        if (valueCount < 2) {
            throw new IllegalArgumentException("Missing operand.");
        }
        double right = values[--valueCount];
        double left = values[--valueCount];
        double result;

        switch (operator) {
            case '+':
                result = left + right;
                break;
            case '-':
                result = left - right;
                break;
            case '*':
                result = left * right;
                break;
            case '/':
                if (right == 0.0) {
                    throw new IllegalArgumentException("Division by zero.");
                }
                result = left / right;
                break;
            default:
                throw new IllegalArgumentException("Invalid operator.");
        }
        ensureFinite(result);
        values[valueCount++] = result;
        return valueCount;
    }

    private static int precedence(char operator) {
        if (operator == '*' || operator == '/') {
            return 2;
        }
        if (operator == '+' || operator == '-') {
            return 1;
        }
        return 0;
    }

    private static void ensureFinite(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Result is outside the supported finite range.");
        }
    }
}
