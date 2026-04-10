import java.util.*;	

public class ExpressionCalculator {

    // Check balanced parentheses
    public static boolean isBalanced(String expr) {
        Stack<Character> stack = new Stack<>();

        for (char ch : expr.toCharArray()) {
            if (ch == '(') stack.push(ch);
            else if (ch == ')') {
                if (stack.isEmpty()) return false;
                stack.pop();
            }
        }
        return stack.isEmpty();
    }

    // Operator precedence
    public static int precedence(char op) {
        switch (op) {
            case '+':
            case '-': return 1;
            case '*':
            case '/': return 2;
            case '^': return 3;
        }
        return -1;
    }

    // Convert infix to postfix
    public static List<String> infixToPostfix(String expr) {
        List<String> output = new ArrayList<>();
        Stack<Character> stack = new Stack<>();

        int i = 0;

        while (i < expr.length()) {
            char ch = expr.charAt(i);

            // Skip spaces
            if (ch == ' ') {
                i++;
                continue;
            }

            // If number (multi-digit or decimal)
            if (Character.isDigit(ch) || ch == '.') {
                StringBuilder num = new StringBuilder();

                while (i < expr.length() &&
                      (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    num.append(expr.charAt(i));
                    i++;
                }

                output.add(num.toString());
                continue;
            }

            // '('
            if (ch == '(') {
                stack.push(ch);
            }

            // ')'
            else if (ch == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    output.add(String.valueOf(stack.pop()));
                }
                if (stack.isEmpty()) {
                    throw new RuntimeException("Mismatched parentheses");
                }
                stack.pop();
            }

            // Operator
            else {
                while (!stack.isEmpty() &&
                       precedence(ch) <= precedence(stack.peek())) {
                    output.add(String.valueOf(stack.pop()));
                }
                stack.push(ch);
            }

            i++;
        }

        // Remaining operators
        while (!stack.isEmpty()) {
            if (stack.peek() == '(') {
                throw new RuntimeException("Mismatched parentheses");
            }
            output.add(String.valueOf(stack.pop()));
        }

        return output;
    }

    // Evaluate postfix
    public static double evaluatePostfix(List<String> postfix) {
        Stack<Double> stack = new Stack<>();

        for (String token : postfix) {

            // If number
            if (token.matches("\\d+(\\.\\d+)?")) {
                stack.push(Double.parseDouble(token));
            }

            // Operator
            else {
                if (stack.size() < 2) {
                    throw new RuntimeException("Invalid Expression");
                }

                double b = stack.pop();
                double a = stack.pop();

                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/":
                        if (b == 0) throw new ArithmeticException("Divide by zero");
                        stack.push(a / b);
                        break;
                    case "^": stack.push(Math.pow(a, b)); break;
                    default:
                        throw new RuntimeException("Unknown operator: " + token);
                }
            }
        }

        if (stack.size() != 1) {
            throw new RuntimeException("Invalid Expression");
        }

        return stack.pop();
    }

    // Main
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter expression: ");
            String expr = sc.nextLine();

            if (!isBalanced(expr)) {
                throw new RuntimeException("Unbalanced parentheses");
            }

            List<String> postfix = infixToPostfix(expr);

            System.out.println("Postfix: " + postfix);

            double result = evaluatePostfix(postfix);

            System.out.println("Result: " + result);

        } catch (ArithmeticException e) {
            System.out.println("Math Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
