package it.pokedex;

public record Pokemon(int id, String name, String type1, String type2) {

    @Override
    public String toString() {
        return """
                ----------------------------
                ID:     %d
                Nome:   %s
                Tipo 1: %s
                Tipo 2: %s
                ----------------------------""".formatted(
                id,
                capitalize(name),
                type1,
                type2 == null ? "-" : type2);
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}