public class StatMetaPrinter {

    public static String generateMeta(String funcName, String[] tac, String[] ast, String[][] symbolTable) {
        StringBuilder meta = new StringBuilder();
        meta.append("Function: ").append(funcName).append("\n");
        meta.append("🔹 TAC:\n");
        for (String line : tac) {
            meta.append("  ").append(line).append("\n");
        }

        meta.append("🔹 AST:\n");
        for (String line : ast) {
            meta.append("  ").append(line).append("\n");
        }

        meta.append("🔹 Symbol Table:\n");
        meta.append("  %-10s | %-10s\n");
        meta.append("  ------------------------\n");
        for (String[] row : symbolTable) {
            meta.append(String.format("  %-10s | %-10s\n", row[0], row[1]));
        }
        return meta.toString();
    }

    public static void printMeta(String funcName, String[] tac, String[] ast, String[][] symbolTable) {
        System.out.println(generateMeta(funcName, tac, ast, symbolTable));
    }
}
