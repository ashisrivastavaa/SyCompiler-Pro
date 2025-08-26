public class SymbolTableEntry {
    int index;
    String name;
    String identifier;
    String type;
    String scope;
    String address;

    public SymbolTableEntry(int index, String name, String identifier, String type, String scope, String address) {
        this.index = index;
        this.name = name;
        this.identifier = identifier;
        this.type = type;
        this.scope = scope;
        this.address = address;
    }
}