import java.util.*;

public class Tokenizer {
    enum TokenType { 
        KEYWORD, IDENTIFIER, DELIMITER, OPERATOR, LITERAL, SPECIAL_CHARACTER 
    }

    private static final Set<String> knownKeywords = new HashSet<>(Arrays.asList(
        "int", "double", "boolean", "long"
    ));

    private static final Set<Character> delimiters = new HashSet<>(Arrays.asList('(', ')', ';', ','));
    private static final Set<Character> specialCharacters = new HashSet<>(Arrays.asList('[', ']'));

    public static List<Pair<String, TokenType>> tokenize(String functionDeclaration) {
        List<Pair<String, TokenType>> tokens = new ArrayList<>();
        String[] parts = functionDeclaration.split("\\s+|(?=[();,\\[\\]])|(?<=[();,\\]])");

        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (knownKeywords.contains(part)) {
                tokens.add(new Pair<>(part, TokenType.KEYWORD));
            } else if (delimiters.contains(part.charAt(0))) {
                tokens.add(new Pair<>(part, TokenType.DELIMITER));
            } else if (specialCharacters.contains(part.charAt(0))) {
                tokens.add(new Pair<>(part, TokenType.SPECIAL_CHARACTER));
            } else if (part.matches("\\d+")) {
                tokens.add(new Pair<>(part, TokenType.LITERAL));
            } else {
                tokens.add(new Pair<>(part, TokenType.IDENTIFIER));
            }
        }
        return tokens;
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
            System.out.println("Function: " + function);
            List<Pair<String, TokenType>> tokens = tokenize(function);
            tokens.forEach(token -> System.out.println(token.getKey() + " -> " + token.getValue()));
            System.out.println("--------------------");
        }
    }

    public static class Pair<K, V> {
        private final K key;
        private final V value;
    
        public Pair(K key, V value) {
            this.key = key;
            this.value = value;
        }
    
        public K getKey() { return key; }
        public V getValue() { return value; }
    }
    
}