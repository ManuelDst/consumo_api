

import java.util.Optional;
import java.util.Scanner;

public class main {

    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            PokemonDao dao = new PokemonDao("pokemon.db");
            PokeApiClient api = new PokeApiClient();

            System.out.println("=== Pokédex ===");
            System.out.println("Inserisci il nome o l'id di un Pokémon ('esci' per terminare).");

            while (true) {
                System.out.print("\n> ");
                if (!in.hasNextLine()) break;
                String key = in.nextLine().trim();

                if (key.equalsIgnoreCase("esci")) break;
                if (key.isEmpty()) continue;

                try {
                    // 1) Cerca nel database locale
                    Optional<Pokemon> cached = dao.find(key);
                    if (cached.isPresent()) {
                        System.out.println("[Fonte: database locale]");
                        System.out.println(cached.get());
                        continue;
                    }

                    // 2) Non presente: interroga PokéAPI
                    System.out.println("[Non in cache: interrogo PokéAPI...]");
                    Optional<Pokemon> remote = api.fetch(key);

                    if (remote.isEmpty()) {
                        System.out.println("Pokémon '" + key + "' non trovato.");
                        continue;
                    }

                    // 3) Salva per le ricerche future e mostra
                    dao.save(remote.get());
                    System.out.println("[Fonte: PokéAPI - salvato nel database]");
                    System.out.println(remote.get());

                } catch (java.io.IOException e) {
                    System.out.println("Errore di rete: " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Operazione interrotta.");
                    break;
                } catch (java.sql.SQLException e) {
                    System.out.println("Errore database: " + e.getMessage());
                }
            }
            System.out.println("Arrivederci!");
        } catch (java.sql.SQLException e) {
            System.err.println("Impossibile inizializzare il database: " + e.getMessage());
        }
    }
}