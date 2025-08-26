import java.util.*;
import java.util.regex.*;

public class FunctionInterpreter {
    public static Object execute(String functionCall) {
   
        List<String> tokens = tokenize(functionCall);

        parseFunction(tokens, functionCall);

        Pattern pattern = Pattern.compile("(\\w+)\\s+(\\w+)\\((.*)\\);");
        Matcher matcher = pattern.matcher(functionCall);

        if (!matcher.matches()) {
            return "❌ Invalid function format.";
        }

        String functionName = matcher.group(2);
        String[] argsArray = matcher.group(3).split(",");
        List<Object> arguments = new ArrayList<>();

        for (String arg : argsArray) {
            arg = arg.trim();
            if (arg.matches("\\d+")) {
                arguments.add(Integer.parseInt(arg));
            } else if (arg.matches("\\d+\\.\\d+")) {
                arguments.add(Double.parseDouble(arg));
            } else {
                return "❌ Invalid argument: " + arg;
            }
        }

        return executeFunction(functionName, arguments);
    }

    private static List<String> tokenize(String functionCall) {
        List<String> tokens = new ArrayList<>();
        String[] parts = functionCall.split("\\s+|(?=[();,])|(?<=[();,])");
        for (String part : parts) {
            if (!part.isEmpty()) tokens.add(part);
        }
        return tokens;
    }

    private static void parseFunction(List<String> tokens, String functionCall) {
        Set<String> allowedFunctions = Set.of(
            "sy_add", "sy_subtract", "sy_multiply", "sy_divide", "sy_modulus",
            "sy_power", "sy_square", "sy_cube", "sy_squareRoot", "sy_cubeRoot",
            "sy_isPerfectCube", "sy_isPerfectSquare", "sy_sumOfDigits", "sy_productOfDigits",
            "sy_factorial", "sy_nCr", "sy_nPr", "sy_gcd", "sy_lcm", "sy_isPrime",
            "sy_sin", "sy_cos", "sy_tan", "sy_sec", "sy_cosec", "sy_cot",
            "sy_degreesToRadians", "sy_radiansToDegrees", "sy_log", "sy_logBase10",
            "sy_exponent", "sy_antilog10", "sy_areaOfCircle", "sy_circumferenceOfCircle",
            "sy_areaOfTriangle", "sy_perimeterOfTriangle", "sy_areaOfRectangle", 
            "sy_perimeterOfRectangle", "sy_areaOfSquare", "sy_perimeterOfSquare",
            "sy_ceil", "sy_floor", "sy_round", "sy_absolute", "sy_min", "sy_max","sy_mean","sy_median","sy_mode",
            "sy_standardDeviation"
        );
        
        Set<String> allowedTypes = Set.of("int", "double");
    
        Iterator<String> iter = tokens.iterator();
        if (!iter.hasNext() || !allowedTypes.contains(iter.next()))
            throw new RuntimeException("Invalid return type");
    
        String functionName = iter.hasNext() ? iter.next() : "";
        
        if (!allowedFunctions.contains(functionName))
            throw new RuntimeException("❌ Unknown function: " + functionName);
    
        if (!iter.hasNext() || !iter.next().equals("("))
            throw new RuntimeException("Missing '('");
    
        while (iter.hasNext()) {
            String token = iter.next();
            if (token.equals(")")) break;
        }
    
        if (!iter.hasNext() || !iter.next().equals(";"))
            throw new RuntimeException("Missing ';'");
    }
    

    private static Object executeFunction(String functionName, List<Object> args) {
        switch (functionName) {
            case "sy_add":
                return (int) args.get(0) + (int) args.get(1);
            case "sy_subtract":
                return (int) args.get(0) - (int) args.get(1);
            case "sy_multiply":
                return (int) args.get(0) * (int) args.get(1);
            case "sy_divide":
                return (double) args.get(1) == 0 ? "Error: Division by zero!" : ((Number) args.get(0)).doubleValue() / ((Number) args.get(1)).doubleValue();
            case "sy_modulus":
                return (int) args.get(0) % (int) args.get(1);
            case "sy_power":
                return Math.pow(((Number) args.get(0)).doubleValue(), ((Number) args.get(1)).doubleValue());
            case "sy_square":
                return (int) args.get(0) * (int) args.get(0);
            case "sy_cube":
                return (int) args.get(0) * (int) args.get(0) * (int) args.get(0);
            case "sy_squareRoot":
                return Math.sqrt(((Number) args.get(0)).doubleValue());
            case "sy_cubeRoot":
                return Math.cbrt(((Number) args.get(0)).doubleValue());
            case "sy_isPerfectCube":
                int cubeRoot = (int) Math.round(Math.cbrt((int) args.get(0)));
                return cubeRoot * cubeRoot * cubeRoot == (int) args.get(0);
            case "sy_isPerfectSquare":
                int squareRoot = (int) Math.round(Math.sqrt((int) args.get(0)));
                return squareRoot * squareRoot == (int) args.get(0);
            case "sy_sumOfDigits":
                return sumOfDigits((int) args.get(0));
            case "sy_productOfDigits":
                return productOfDigits((int) args.get(0));
            case "sy_factorial":
                return factorial((int) args.get(0));
            case "sy_nCr":
                int n = (int) args.get(0);
                int r = (int) args.get(1);
                return factorial(n) / (factorial(r) * factorial(n - r));
            case "sy_nPr":
                n = (int) args.get(0);
                r = (int) args.get(1);
                return factorial(n) / factorial(n - r);
            case "sy_gcd":
                return gcd((int) args.get(0), (int) args.get(1));
            case "sy_lcm":
                return ((int) args.get(0) * (int) args.get(1)) / gcd((int) args.get(0), (int) args.get(1));
            case "sy_isPrime":
                return isPrime((int) args.get(0));
            case "sy_sin":
                return Math.sin(Math.toRadians(((Number) args.get(0)).doubleValue()));
            case "sy_cos":
                return Math.cos(Math.toRadians(((Number) args.get(0)).doubleValue()));
            case "sy_tan":
                return Math.tan(Math.toRadians(((Number) args.get(0)).doubleValue()));
            case "sy_sec":
                return 1 / Math.cos(Math.toRadians(((Number) args.get(0)).doubleValue()));
            case "sy_cosec":
                return 1 / Math.sin(Math.toRadians(((Number) args.get(0)).doubleValue()));
            case "sy_cot":
                return 1 / Math.tan(Math.toRadians(((Number) args.get(0)).doubleValue()));
            case "sy_degreesToRadians":
                return Math.toRadians(((Number) args.get(0)).doubleValue());
            case "sy_radiansToDegrees":
                return Math.toDegrees(((Number) args.get(0)).doubleValue());
            case "sy_log":
                return Math.log(((Number) args.get(0)).doubleValue());
            case "sy_logBase10":
                return Math.log10(((Number) args.get(0)).doubleValue());
            case "sy_exponent":
                return Math.exp(((Number) args.get(0)).doubleValue());
            case "sy_antilog10":
                return Math.pow(10, ((Number) args.get(0)).doubleValue());
            case "sy_areaOfCircle":
                return Math.PI * Math.pow(((Number) args.get(0)).doubleValue(), 2);
            case "sy_circumferenceOfCircle":
                return 2 * Math.PI * ((Number) args.get(0)).doubleValue();
            case "sy_areaOfTriangle":
                return 0.5 * ((Number) args.get(0)).doubleValue() * ((Number) args.get(1)).doubleValue();
            case "sy_perimeterOfTriangle":
                return ((Number) args.get(0)).doubleValue() + ((Number) args.get(1)).doubleValue() + ((Number) args.get(2)).doubleValue();
            case "sy_areaOfRectangle":
                return ((Number) args.get(0)).doubleValue() * ((Number) args.get(1)).doubleValue();
            case "sy_perimeterOfRectangle":
                return 2 * (((Number) args.get(0)).doubleValue() + ((Number) args.get(1)).doubleValue());
            case "sy_areaOfSquare":
                return Math.pow(((Number) args.get(0)).doubleValue(), 2);
            case "sy_perimeterOfSquare":
                return 4 * ((Number) args.get(0)).doubleValue();
            case "sy_ceil":
                return Math.ceil(((Number) args.get(0)).doubleValue());
            case "sy_floor":
                return Math.floor(((Number) args.get(0)).doubleValue());
            case "sy_round":
                return Math.round(((Number) args.get(0)).doubleValue());
            case "sy_absolute":
                return Math.abs(((Number) args.get(0)).doubleValue());
            case "sy_min":
                return Math.min((int) args.get(0), (int) args.get(1));
            case "sy_max":
                return Math.max((int) args.get(0), (int) args.get(1));
            case "sy_mean":
                return sy_mean(args.stream().mapToDouble(o -> ((Number) o).doubleValue()).toArray());
            case "sy_median":
                return sy_median(args.stream().mapToDouble(o -> ((Number) o).doubleValue()).toArray());
            case "sy_mode":
                return sy_mode(args.stream().mapToDouble(o -> ((Number) o).doubleValue()).toArray());
            case "sy_standardDeviation":
                return sy_standardDeviation(args.stream().mapToDouble(o -> ((Number) o).doubleValue()).toArray());
            
            default:
                return "❌ Error: Function not implemented!";
                
        }

        
    }
    private static int sumOfDigits(int num) {
        int sum = 0;
        while (num > 0) {
            sum += num % 10;
            num /= 10;
        }
        return sum;
    }
    
    private static int productOfDigits(int num) {
        int product = 1;
        while (num > 0) {
            product *= num % 10;
            num /= 10;
        }
        return product;
    }
    
    private static long factorial(int n) {
        if (n == 0) return 1;
        return n * factorial(n - 1);
    }
    
    private static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }
    
    private static boolean isPrime(int num) {
        if (num < 2) return false;
        for (int i = 2; i <= Math.sqrt(num); i++) {
            if (num % i == 0) return false;
        }
        return true;
    }
    private static double sy_mean(double[] values) {
        double sum = 0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.length;
    }
    
    private static double sy_median(double[] values) {
        Arrays.sort(values);
        int n = values.length;
        if (n % 2 == 0) {
            return (values[n / 2 - 1] + values[n / 2]) / 2.0;
        } else {
            return values[n / 2];
        }
    }
    
    private static double sy_mode(double[] values) {
        Map<Double, Integer> freqMap = new HashMap<>();
        for (double value : values) {
            freqMap.put(value, freqMap.getOrDefault(value, 0) + 1);
        }
        
        double mode = values[0];
        int maxCount = 0;
        for (Map.Entry<Double, Integer> entry : freqMap.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mode = entry.getKey();
            }
        }
        
        return mode;
    }
    
    private static double sy_standardDeviation(double[] values) {
        double mean = sy_mean(values);
        double sumSquaredDiffs = 0;
        
        for (double value : values) {
            sumSquaredDiffs += Math.pow(value - mean, 2);
        }
        
        return Math.sqrt(sumSquaredDiffs / values.length);
    }
    
}