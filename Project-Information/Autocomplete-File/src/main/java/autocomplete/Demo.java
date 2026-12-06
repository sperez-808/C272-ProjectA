
package autocomplete;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Demo {

    public static void main(String[] args) throws IOException {

        // Load the real word-frequency dataset.
        List<DatasetReader.WordCount> words =
                DatasetReader.readWordCounts(
                        Path.of("data", "count_1w.txt"),
                        Integer.MAX_VALUE
                );

        // Create both dictionary implementations.
        Dictionary hash = new Solution1();
        Dictionary avl = new Solution2();

        System.out.println("Loading dictionaries...");

        // Populate both with identical words and frequencies.
        for (DatasetReader.WordCount word : words) {
            hash.add(word.word(), word.count());
            avl.add(word.word(), word.count());
        }

        System.out.println("\n================================");
        System.out.println(" AUTOCOMPLETE & SPELL CHECKER");
        System.out.println("================================");
        System.out.println("Dictionary loaded: " + hash.size() + " words");
        System.out.println("\nCommands:");
        System.out.println("spell <word>");
        System.out.println("frequency <word>");
        System.out.println("autocomplete <prefix>");
        System.out.println("compare <prefix>");
        System.out.println("exit");

        Scanner input = new Scanner(System.in);

        while (true) {

            System.out.print("\n> ");
            String line = input.nextLine().trim();

            if (line.equalsIgnoreCase("exit")) {
                System.out.println("Thank you!");
                break;
            }

            String[] parts = line.split("\\s+");

            if (parts.length < 2) {
                System.out.println("Please enter a command and a word/prefix.");
                continue;
            }

            String command = parts[0].toLowerCase();
            String value = parts[1].toLowerCase();

            switch (command) {

                case "spell":
                    System.out.println("HASH MAP: " +
                            (hash.contains(value) ? "Correctly spelled" : "Not found"));

                    System.out.println("AVL TREE: " +
                            (avl.contains(value) ? "Correctly spelled" : "Not found"));
                    break;

                case "frequency":
                    System.out.println("HASH MAP: " + hash.frequency(value));
                    System.out.println("AVL TREE: " + avl.frequency(value));
                    break;

                case "autocomplete":
                    System.out.println("\nSuggestions:");
                    for (String word : avl.complete(value, 5)) {
                        System.out.println(word + " (" + avl.frequency(word) + ")");
                    }
                    break;

                case "compare":
                    List<String> hashResults = hash.complete(value, 5);
                    List<String> avlResults = avl.complete(value, 5);

                    System.out.println("\nHASH MAP:");
                    for (String word : hashResults) {
                        System.out.println(word + " (" + hash.frequency(word) + ")");
                    }

                    System.out.println("\nAVL TREE:");
                    for (String word : avlResults) {
                        System.out.println(word + " (" + avl.frequency(word) + ")");
                    }

                    System.out.println("\nIdentical results: " +
                            hashResults.equals(avlResults));
                    break;

                default:
                    System.out.println("Unknown command. Try again.");
            }
        }

        input.close();
    }
}
