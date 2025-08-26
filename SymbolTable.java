import java.util.ArrayList;

public class SymbolTable {
    ArrayList<SymbolTableEntry> symbolTable = new ArrayList<>();

    public SymbolTable() {
        // Example entries
        symbolTable.add(new SymbolTableEntry(1, "sy_add", "a, b", "int", "global", "0x100"));
        symbolTable.add(new SymbolTableEntry(2, "sy_subtract", "a, b", "int", "global", "0x104"));
        symbolTable.add(new SymbolTableEntry(3, "sy_multiply", "a, b", "int", "global", "0x108"));
        symbolTable.add(new SymbolTableEntry(4, "sy_divide", "a, b", "double", "global", "0x10C"));
        symbolTable.add(new SymbolTableEntry(5, "sy_modulus", "a, b", "int", "global", "0x110"));
        symbolTable.add(new SymbolTableEntry(6, "sy_power", "base, exponent", "double", "global", "0x114"));
        symbolTable.add(new SymbolTableEntry(7, "sy_mean", "values", "double[]", "global", "0x118"));
        symbolTable.add(new SymbolTableEntry(8, "sy_median", "values", "double[]", "global", "0x11C"));
        symbolTable.add(new SymbolTableEntry(9, "sy_mode", "values", "double[]", "global", "0x120"));
        symbolTable.add(new SymbolTableEntry(10, "sy_standardDeviation", "values", "double[]", "global", "0x124"));
    }
}
