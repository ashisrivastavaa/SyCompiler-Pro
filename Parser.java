import java.util.List;
import java.util.Set;
import java.util.Arrays;

public class Parser {
    private List<String> tokens;
    private int current = 0;
    private String functionDeclaration;

    private static final Set<String> ALLOWED_FUNCTIONS = Set.of(
        "sy_add", "sy_subtract", "sy_multiply", "sy_divide", "sy_modulus", "sy_power", 
        "sy_square", "sy_cube", "sy_squareRoot", "sy_cubeRoot", "sy_isPerfectSquare", 
        "sy_isPerfectCube", "sy_sumOfDigits", "sy_productOfDigits", "sy_factorial",
        "sy_nCr", "sy_nPr", "sy_gcd", "sy_lcm", "sy_isPrime", "sy_sin", "sy_cos", 
        "sy_tan", "sy_sec", "sy_cosec", "sy_cot", "sy_degreesToRadians", "sy_radiansToDegrees",
        "sy_log", "sy_logBase10", "sy_exponent", "sy_antilog10", "sy_areaOfCircle", 
        "sy_circumferenceOfCircle", "sy_areaOfTriangle", "sy_perimeterOfTriangle", 
        "sy_areaOfRectangle", "sy_perimeterOfRectangle", "sy_areaOfSquare", 
        "sy_perimeterOfSquare", "sy_ceil", "sy_floor", "sy_round", "sy_absolute",
        "sy_min", "sy_max", "sy_mean", "sy_median", "sy_mode", "sy_standardDeviation"
    );

    private static final Set<String> ALLOWED_TYPES = Set.of(
        "int", "double", "boolean", "long", "double[]"
    );

    public Parser(List<String> tokens, String functionDeclaration) {
        this.tokens = tokens;
        this.functionDeclaration = functionDeclaration;
    }

    private String consume() {
        return current < tokens.size() ? tokens.get(current++) : null;
    }

    private String lookahead() {
        return current < tokens.size() ? tokens.get(current) : null;
    }

    private boolean match(String expected) {
        if (expected.equals(lookahead())) {
            consume();
            return true;
        }
        return false;
    }

    public void parseFunction() {
        System.out.println("Parsing: " + functionDeclaration);
        parseReturnType();
        parseFunctionName();
        match("(");
        parseParamList();
        match(")");
        match(";");
        System.out.println("✅ Valid function declaration: " + functionDeclaration);
    }

    private void parseReturnType() {
        String token = consume();
        if (!ALLOWED_TYPES.contains(token)) {
            throw new RuntimeException("❌ Invalid return type: " + token);
        }
    }

    private void parseFunctionName() {
        String token = consume();
        if (!ALLOWED_FUNCTIONS.contains(token)) {
            throw new RuntimeException("❌ Function " + token + " is not a valid predefined function.");
        }
    }

    private void parseParamList() {
        if (lookahead().equals(")")) return;
        parseParam();
        while (match(",")) parseParam();
    }

    private void parseParam() {
        String type = consume();
        if (!ALLOWED_TYPES.contains(type)) {
            throw new RuntimeException("❌ Invalid parameter type: " + type);
        }
        String paramName = consume();
        if (!paramName.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            throw new RuntimeException("❌ Invalid parameter name: " + paramName);
        }
    }

    public static void main(String[] args) {
        List<String> functionDeclarations = Arrays.asList(
            "int sy_add(int a, int b);",
            "int sy_subtract(int a, int b);",
            "int sy_multiply(int a, int b);",
            "double sy_divide(double a, double b);",
            "int sy_modulus(int a, int b);",
            "double sy_power(double base, double exponent);",
            "int sy_square(int a);",
            "int sy_cube(int a);",
            "double sy_squareRoot(double a);",
            "double sy_cubeRoot(double a);",
            "boolean sy_isPerfectCube(int a);",
            "boolean sy_isPerfectSquare(int a);",
            "int sy_sumOfDigits(int a);",
            "int sy_productOfDigits(int a);",
            "long sy_factorial(int n);",
            "int sy_nCr(int n, int r);",
            "int sy_nPr(int n, int r);",
            "int sy_gcd(int a, int b);",
            "int sy_lcm(int a, int b);",
            "boolean sy_isPrime(int a);",
            "double sy_sin(double angle);",
            "double sy_cos(double angle);",
            "double sy_tan(double angle);",
            "double sy_sec(double angle);",
            "double sy_cosec(double angle);",
            "double sy_cot(double angle);",
            "double sy_degreesToRadians(double degrees);",
            "double sy_radiansToDegrees(double radians);",
            "double sy_log(double value);",
            "double sy_logBase10(double value);",
            "double sy_exponent(double value);",
            "double sy_antilog10(double value);",
            "double sy_areaOfCircle(double radius);",
            "double sy_circumferenceOfCircle(double radius);",
            "double sy_areaOfTriangle(double base, double height);",
            "double sy_perimeterOfTriangle(double side1, double side2, double side3);",
            "double sy_areaOfRectangle(double length, double width);",
            "double sy_perimeterOfRectangle(double length, double width);",
            "double sy_areaOfSquare(double side);",
            "double sy_perimeterOfSquare(double side);",
            "double sy_ceil(double value);",
            "double sy_floor(double value);",
            "double sy_round(double value);",
            "double sy_absolute(double value);",
            "int sy_min(int a, int b);",
            "int sy_max(int a, int b);",
            "double sy_mean(double[] values);",
            "double sy_median(double[] values);",
            "double sy_mode(double[] values);",
            "double sy_standardDeviation(double[] values);"
        );

        for (String function : functionDeclarations) {
            List<String> tokens = List.of(function.split("\\s+|(?=[();,])|(?<=[();,])"));
            try {
                new Parser(tokens, function).parseFunction();
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}