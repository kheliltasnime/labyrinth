import java.io.*;
import java.util.*;

class Dictionary {
    private List<String> words;

    public Dictionary(String filename) {
        words = new ArrayList<>();
        loadWords(filename);
    }

    // Charger les mots à partir du fichier texte
    private void loadWords(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                words.add(line.trim().toUpperCase()); // Mettre les mots en majuscules
            }
        } catch (IOException e) {
            System.out.println("Erreur lors du chargement du dictionnaire : " + e.getMessage());
        }
    }

    public List<String> getWords() {
        return words;
    }

    public int getMaxWordLength() {
        return words.stream().mapToInt(String::length).max().orElse(5); // Taille minimale 5x5
    }
}
