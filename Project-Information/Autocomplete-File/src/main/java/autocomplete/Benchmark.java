package autocomplete;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Supplier;
import java.util.ArrayList;
//for turning into a csv export
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class Benchmark {

    private static final int WARMUP_RUNS = 5;
    private static final int MEASURED_RUNS = 7;

    private static final int[] SIZES = {
        100,
        1_000,
        5_000,
        10_000,
        100_000,
        333_333
    };
    private static PrintWriter csv;
    private static int currentSize;

    public static void main(String[] args) throws IOException {

        Path datasetPath = Path.of("data", "count_1w.txt");

        List<DatasetReader.WordCount> allWords =
            DatasetReader.readWordCounts(
                datasetPath, Integer.MAX_VALUE
            );

        System.out.println(
            "Total dataset words: " + allWords.size()
        );

        //load the Gutenberg book for lookup testing
        List<String> bookWords = DatasetReader.readBookWords(
            Path.of("data", "book.txt")
        );

        System.out.println(
            "Book words loaded: " + bookWords.size()
        );

        csv = new PrintWriter("benchmark_results.csv", StandardCharsets.UTF_8);
        csv.println("size,solution,workload,run,time_ns");

        PrintWriter memoryCsv = new PrintWriter("memory_results.csv", StandardCharsets.UTF_8);
        memoryCsv.println("size,solution,memory_bytes,bytes_per_element");

        PrintWriter structureCsv = new PrintWriter("structure_results.csv", StandardCharsets.UTF_8);
        structureCsv.println("size,solution,metric,value");


        //prefixes for auocomplete testing
        List<String> prefixes = Arrays.asList("a", "b", "c", "s", "t","th", "re", "un", "pre", "con","auto", "inter", "trans", "comp","xyz", "zzzz");

        // Benchmark each input size
        for (int n : SIZES) {

            if (n > allWords.size()) {
                System.out.println(
                    "Skipping " + n +
                    " because the dataset is too small."
                );
                continue;
            }

            List<DatasetReader.WordCount> words =
                allWords.subList(0, n);

                currentSize = n;

            System.out.println();
            System.out.println("======================");
            System.out.println("INPUT SIZE: " + n);
            System.out.println("======================");

            benchmarkBuild(
                "Solution1 (Hash Map)",
                Solution1::new,
                words
            );

            benchmarkBuild(
                "Solution2 (AVL Tree)",
                Solution2::new,
                words
            );

            long hashMemory = measureMemory(Solution1::new, words);
            long avlMemory = measureMemory(Solution2::new, words);

            memoryCsv.printf("%d,HashMap,%d,%.2f%n", n, hashMemory, (double) hashMemory / n);
            memoryCsv.printf("%d,AVLTree,%d,%.2f%n", n, avlMemory, (double) avlMemory / n);
            System.out.printf("Hash Map memory: %d bytes (%.2f bytes/element)%n",hashMemory, (double) hashMemory / n);
            System.out.printf("AVL Tree memory: %d bytes (%.2f bytes/element)%n",avlMemory, (double) avlMemory / n);

            // Build dictionaries for lookup testing
            Dictionary hash = new Solution1();
            Dictionary avl = new Solution2();

            for (DatasetReader.WordCount wc : words) {
                hash.add(wc.word(), wc.count());
                avl.add(wc.word(), wc.count());
            }

            int maxChain = ((Solution1) hash).maxChainLength();
            int avlHeight = ((Solution2) avl).treeHeight();

            structureCsv.printf("%d,HashMap,max_chain_length,%d%n",n, maxChain);

            structureCsv.printf("%d,AVLTree,tree_height,%d%n",n, avlHeight);

            System.out.println("Hash Map maximum chain length: " + maxChain);
            System.out.println("AVL Tree height: " + avlHeight);


            // Measure book-word lookups
            System.out.println(
                "---- Spell-check Lookup test -----"
            );

            benchmarkLookups(
                "Solution1 Hash Map -- Spell-check",
                hash,
                bookWords
            );

            benchmarkLookups(
                "Solution2 AVL Tree -- Spell-check",
                avl,
                bookWords
            );
            //autocomplete workload
            System.out.println("---- Autocomplete Prefix Test ----");

            benchmarkAutocomplete(
                "Solution1 Hash Map -- Autocomplete", hash, prefixes
            );
            benchmarkAutocomplete("Solution2 AVL Tree -- Autocomplete", avl, prefixes
            );
            for (String prefix : prefixes) {
                List<String> hashResults = hash.complete(prefix, 5);
                List<String> avlResults = avl.complete(prefix, 5);
                if (!hashResults.equals(avlResults)) {
                    throw new IllegalStateException(
                        "Autocomplete mismatch for prefix: " + prefix
                        + "\nHash Map: " + hashResults
                        + "\nAVL Tree: " + avlResults
                    );
                }
            }
            System.out.println("Autocomplete results match for all prefixes.");


            // Stress workload: sorted insertions and missing lookups
            System.out.println("---- Stress Test ----");

            benchmarkStress(
                "Solution1 Hash Map -- Stress",
                Solution1::new,
                words
            );

            benchmarkStress(
                "Solution2 AVL Tree -- Stress",
                Solution2::new,
                words
            );
        }

        csv.close();
        memoryCsv.close();
        structureCsv.close();
        System.out.println();
        System.out.println("Results saved to benchmark_results.csv");
        System.out.println("Memory results saved to memory_results.csv");
    }

    // Measures how long it takes to build a dictionary
    private static void benchmarkBuild(
            String name,
            Supplier<Dictionary> factory,
            List<DatasetReader.WordCount> words) {

            long[] times = new long[MEASURED_RUNS];

            for (int run = 0;
                run < WARMUP_RUNS + MEASURED_RUNS;
                run++) {

                // Fresh dictionary for each run
                Dictionary dict = factory.get();

                long start = System.nanoTime();

                for (DatasetReader.WordCount wc : words) {
                    dict.add(wc.word(), wc.count());
                }

                long elapsed = System.nanoTime() - start;

                // Check correctness after insertion
                if (dict.size() != words.size()) {
                    throw new IllegalStateException(
                    "Unexpected dictionary size: " +
                    dict.size()
                );
            }

                //ignore warm-up results
                if (run >= WARMUP_RUNS) {
                    int measuredRun = run - WARMUP_RUNS;
                    times[measuredRun] = elapsed;
                    csv.printf(
                    "%d,%s,%s,%d,%d%n",
                    currentSize,
                    name.startsWith("Solution1") ? "HashMap" : "AVLTree",
                    "build", measuredRun + 1, elapsed
                );
            }
        }

        Arrays.sort(times);

        double minMs = times[0] / 1_000_000.0;
        double medianMs = times[MEASURED_RUNS / 2] / 1_000_000.0;
        double maxMs = times[MEASURED_RUNS - 1] / 1_000_000.0;

        System.out.println();
        System.out.println(name);
        System.out.println("Warm-up runs: " + WARMUP_RUNS);
        System.out.println("Measured runs: " + MEASURED_RUNS);

        System.out.printf("Minimum: %.4f ms%n", minMs);
        System.out.printf("Median:  %.4f ms%n", medianMs);
        System.out.printf("Maximum: %.4f ms%n", maxMs);
    }

    // Measures lookup latency and throughput
    private static void benchmarkLookups(
        String name,
        Dictionary dict,
        List<String> queries) {

        long[] times = new long[MEASURED_RUNS];
        long expectedChecksum = -1;

        for (int run = 0;
            run < WARMUP_RUNS + MEASURED_RUNS; run++) {
            long checksum = 0;
            long start = System.nanoTime();

            // Check each word in the book
            for (String word : queries) {
                if (dict.contains(word)) {
                    checksum++;
                }
            }

            long elapsed = System.nanoTime() - start;

            // Verify that every run gives the same result
            if (expectedChecksum == -1) {
                expectedChecksum = checksum;
            } else if (checksum != expectedChecksum) {
                throw new IllegalStateException(
                    "Lookup results changed between runs"
                );
            }

            // Ignore warm-up runs
            if (run >= WARMUP_RUNS) {
                int measuredRun = run - WARMUP_RUNS;
                times[measuredRun] = elapsed;
                csv.printf(
                    "%d,%s,%s,%d,%d%n",
                    currentSize,
                    name.startsWith("Solution1") ? "HashMap" : "AVLTree",
                    "spellcheck", measuredRun + 1, elapsed
                );
            }
        }

        Arrays.sort(times);

        double minMs =  times[0] / 1_000_000.0;
        double medianMs =times[MEASURED_RUNS / 2] / 1_000_000.0;
        double maxMs = times[MEASURED_RUNS - 1] / 1_000_000.0;
        double nsPerLookup = (double) times[MEASURED_RUNS / 2] / queries.size();    
        double lookupsPerSecond = queries.size() * 1_000_000_000.0 / times[MEASURED_RUNS / 2];

        System.out.println();
        System.out.println(name);
        System.out.println("Words found: " + expectedChecksum);
        System.out.println("Warm-up runs: " + WARMUP_RUNS);
        System.out.println("Measured runs: " + MEASURED_RUNS);

        System.out.printf("Minimum: %.4f ms%n", minMs);
        System.out.printf("Median:  %.4f ms%n", medianMs);
        System.out.printf("Maximum: %.4f ms%n", maxMs);
        System.out.printf("Latency: %.2f ns/lookup%n", nsPerLookup);
        System.out.printf("Throughput: %.2f lookups/second%n", lookupsPerSecond);
    }

    private static void benchmarkAutocomplete(
        String name,
        Dictionary dict,
        List<String> prefixes) {

        long[] times = new long[MEASURED_RUNS];
        long expectedChecksum = -1;

    final int k = 5;

        for (int run = 0;
            run < WARMUP_RUNS + MEASURED_RUNS;
            run++) {

            long checksum = 0;
            long start = System.nanoTime();

            for (String prefix : prefixes) {
                List<String> suggestions = dict.complete(prefix, k);

                checksum += suggestions.size();

                for (String suggestion : suggestions) {
                    checksum += suggestion.length();
                }
            }

            long elapsed = System.nanoTime() - start;

            // Check that results remain consistent
            if (expectedChecksum == -1) {
                expectedChecksum = checksum;
            } else if (checksum != expectedChecksum) {
                throw new IllegalStateException(
                    "Autocomplete results changed between runs"
                );
            }

            if (run >= WARMUP_RUNS) {
                int measuredRun = run - WARMUP_RUNS;
                times [measuredRun] = elapsed;
                csv.printf( "%d,%s,%s,%d,%d%n", currentSize,
                name.startsWith("Solution1") ? "HashMap" : "AVLTree",
                "autocomplete", measuredRun + 1, elapsed
            );
            }
        }

        Arrays.sort(times);

        double minMs = times[0] / 1_000_000.0;
        double medianMs = times[MEASURED_RUNS / 2] / 1_000_000.0;
        double maxMs = times[MEASURED_RUNS - 1] / 1_000_000.0;
        double nsPerQuery = (double) times[MEASURED_RUNS / 2] / prefixes.size();
        double queriesPerSecond = prefixes.size() * 1_000_000_000.0 / times[MEASURED_RUNS / 2];

        System.out.println();
        System.out.println(name);
        System.out.println("Checksum: " + expectedChecksum);
        System.out.println("Warm-up runs: " + WARMUP_RUNS);
        System.out.println("Measured runs: " + MEASURED_RUNS);

        System.out.printf("Minimum: %.4f ms%n", minMs);
        System.out.printf("Median:  %.4f ms%n", medianMs);
        System.out.printf("Maximum: %.4f ms%n", maxMs);
        System.out.printf("Latency: %.2f ns/query%n", nsPerQuery);
        System.out.printf("Throughput: %.2f queries/second%n",queriesPerSecond);
    }
        private static void benchmarkStress(
            String name,
            Supplier<Dictionary> factory,
            List<DatasetReader.WordCount> words) {

            // Copy the dataset so the original order is unchanged
            List<DatasetReader.WordCount> sortedWords =
            new ArrayList<>(words);

            // Sort words alphabetically
            sortedWords.sort(
            (a, b) -> a.word().compareTo(b.word())
        );

        //prepare missing words before timing test
        List<String> missingWords = new ArrayList<>();

        for (DatasetReader.WordCount wc : sortedWords) {
            missingWords.add(wc.word() + "#");
        }

        long[] insertTimes = new long[MEASURED_RUNS];
        long[] lookupTimes = new long[MEASURED_RUNS];

        long expectedChecksum = -1;

        for (int run = 0;   
            run < WARMUP_RUNS + MEASURED_RUNS;
            run++) {

            // Create a fresh dictionary for every run
            Dictionary dict = factory.get();

            // Stress test 1: sorted insertions
            long insertStart = System.nanoTime();

            for (DatasetReader.WordCount wc : sortedWords) {
                dict.add(wc.word(), wc.count());
            }

            long insertElapsed = System.nanoTime() - insertStart;

            if (dict.size() != sortedWords.size()) {
                throw new IllegalStateException(
                    "Incorrect dictionary size"
                );
            }

            // Stress test 2: missing-word lookups
            long checksum = 0;
            long lookupStart = System.nanoTime();

            for (String missingWord : missingWords) {
                if (dict.contains(missingWord)) {
                    checksum++;
                }
            }

            long lookupElapsed =System.nanoTime() - lookupStart;

            if (checksum != 0) {
                throw new IllegalStateException(
                    "Unexpected matching word in stress test"
                );
            }

            if (expectedChecksum == -1) {
                expectedChecksum = checksum;
            } else if (checksum != expectedChecksum) {
                throw new IllegalStateException(
                    "Stress lookup results changed"
                );
            }

            // Ignore warm-up runs
            if (run >= WARMUP_RUNS) {
                int index = run - WARMUP_RUNS;
                insertTimes[index] = insertElapsed;
                lookupTimes[index] = lookupElapsed;

                csv.printf(
                    "%d,%s,%s,%d,%d%n", currentSize,
                    name.startsWith("Solution1") ? "HashMap" : "AVLTree",
                    "sorted_insert", index + 1, insertElapsed
                );

                csv.printf(
                    "%d,%s,%s,%d,%d%n", currentSize,
                    name.startsWith("Solution1") ? "HashMap" : "AVLTree",
                     "missing_lookup", index + 1, lookupElapsed
                );
            }
        }

        Arrays.sort(insertTimes);
        Arrays.sort(lookupTimes);

        double insertMedianMs = insertTimes[MEASURED_RUNS / 2] / 1_000_000.0;
        double lookupMedianMs =lookupTimes[MEASURED_RUNS / 2] / 1_000_000.0;
        double lookupNsPerOp = (double) lookupTimes[MEASURED_RUNS / 2] / sortedWords.size();
        double lookupThroughput = sortedWords.size() * 1_000_000_000.0 / lookupTimes[MEASURED_RUNS / 2];

        System.out.println();
        System.out.println(name);
        System.out.println("Warm-up runs: " + WARMUP_RUNS);
        System.out.println("Measured runs: " + MEASURED_RUNS);
        System.out.println("Missing words found: " + expectedChecksum);

        System.out.printf(
             "Sorted insertion median: %.4f ms%n",
            insertMedianMs
        );

        System.out.printf(
             "Missing lookup median: %.4f ms%n",
            lookupMedianMs
        );

        System.out.printf(
            "Missing lookup latency: %.2f ns/op%n",
            lookupNsPerOp
        );

        System.out.printf(
            "Missing lookup throughput: %.2f ops/second%n",
            lookupThroughput
        );
    }

        private static long usedMemory() {
            Runtime rt = Runtime.getRuntime();
            for (int i = 0; i < 3; i++) {
            System.gc();
        }
        
        return rt.totalMemory() - rt.freeMemory();
    }

    private static long measureMemory(Supplier<Dictionary> factory, 
    List<DatasetReader.WordCount> words) {
        long before = usedMemory();
        Dictionary dict = factory.get();

        for (DatasetReader.WordCount wc : words) {
            dict.add(wc.word(), wc.count());
        }

        long after = usedMemory();

        if(dict.size() != words.size()) {
            throw new IllegalStateException("Incorrect dictionary size");
        }

        long memory = after-before;
        java.lang.ref.Reference.reachabilityFence(dict);
        return memory;
    }

}
