# C272-ProjectA: Autocomplete and Spell-Checking Service

**Course:** COMP 272 — Data Structures II  
**Institution:** Loyola University Chicago  
**Semester:** Fall 2026  
**Application:** Application A — Autocomplete and Spell-Checking Service

## 1. Project Overview

This project implements and experimentally compares two dictionary data structures for an autocomplete and spell-checking service:

- **Solution 1 — Chained Hash Map:** Uses separate chaining to provide efficient exact-word lookups.
- **Solution 2 — AVL Tree:** Uses a self-balancing binary search tree to provide ordered word retrieval and efficient prefix searches.

Both solutions implement the same `Dictionary` interface and support the following operations:

- `contains(word)`
- `frequency(word)`
- `complete(prefix, k)`
- `add(word, count)`
- `remove(word)`
- `size()`

The project evaluates execution time, memory consumption, scalability, structural characteristics, and compliance with the application's nonfunctional requirements.

## 2. Software Requirements

- Java Development Kit (JDK) 17 or later
- Apache Maven
- Python 3
- pandas
- matplotlib
- Maximum JVM heap allocation of 2 GB for performance evaluation

JUnit Jupiter 5.11.4 is automatically downloaded through Maven.

## 3. Project Structure

```text
C272-ProjectA/
├── README.md
└── Project-Information/
    ├── Application-A-Description.md
    ├── Overall-Project-Description.md
    └── Autocomplete-File/
        ├── pom.xml
        ├── data/
        ├── src/
        │   ├── main/java/autocomplete/
        │   │   ├── Dictionary.java
        │   │   ├── DatasetReader.java
        │   │   ├── ChainHashMap.java
        │   │   ├── Solution1.java
        │   │   ├── Solution2.java
        │   │   └── Benchmark.java
        │   └── test/java/autocomplete/
        │       ├── DictionaryTest.java
        │       ├── Solution1Test.java
        │       └── Solution2Test.java
        ├── benchmark_results.csv
        ├── memory_results.csv
        ├── structure_results.csv
        └── plot_results.py
```

Generated results tables and graphs are also stored in the `Autocomplete-File` directory.

## 4. Dataset Preparation

### 4.1 English Word-Frequency Dataset

The dictionary uses Peter Norvig's English word-frequency dataset, containing approximately 333,333 words and their associated frequency counts.

Source: https://norvig.com/ngrams/

Direct download: https://norvig.com/ngrams/count_1w.txt

Each line contains a word and its frequency count, separated by a tab. Frequency counts are stored using Java's `long` data type.

### 4.2 Project Gutenberg Texts

Literary texts from Project Gutenberg provide realistic spell-checking workloads.

Texts collected for this project include:

- *The Odyssey* — Homer
- *Metamorphosis* — Franz Kafka
- *Wuthering Heights* — Emily Brontë

Source: https://www.gutenberg.org/

The current benchmark reads *Metamorphosis* from `data/book.txt`.

Download the Plain Text UTF-8 edition from:

https://www.gutenberg.org/ebooks/5200

### 4.3 Download and Setup

From the root project directory, run:

```bash
cd Project-Information/Autocomplete-File
mkdir -p data
curl -L https://norvig.com/ngrams/count_1w.txt -o data/count_1w.txt
curl -L https://www.gutenberg.org/cache/epub/5200/pg5200.txt -o data/book.txt
```

The required dataset files should be located at:

```text
Autocomplete-File/data/count_1w.txt
Autocomplete-File/data/book.txt
```

The dataset files are downloaded separately rather than included in the final submission archive.

### 4.4 Data Normalization

The `DatasetReader` class handles dataset preparation by:

- Removing UTF-8 byte order marks when present.
- Skipping malformed word-frequency records.
- Excluding Project Gutenberg headers and footers.
- Converting book text to lowercase.
- Replacing punctuation, apostrophes, hyphens, digits, and other characters outside `a-z` with spaces.
- Splitting the normalized text into individual words.

This normalization policy keeps the literary query workload comparable to the word-frequency dataset.

## 5. Building and Running the Tests

All commands should be executed from:

```text
Project-Information/Autocomplete-File
```

Verify the Java and Maven installations:

```bash
java -version
mvn -version
```

Compile the project:

```bash
mvn clean compile
```

Run the complete JUnit test suite:

```bash
mvn test
```

The shared test suite evaluates both dictionary implementations using the same correctness requirements.

Test coverage includes:

- Word insertion, retrieval, and removal.
- Duplicate-key frequency replacement.
- Prefix completion and frequency ranking.
- Alphabetical tie-breaking.
- Empty prefixes and other boundary conditions.
- Sorted insertions.
- Randomized operations compared against Java's `TreeMap`.
- Dataset-based correctness tests.
- Misspelled words.
- Multiple dictionary sizes.

Maven stores its test reports in `target/surefire-reports/`.

## 6. Running the Application Demo

The dictionary implementations can be demonstrated interactively using JShell.

Compile the project and start JShell:

```bash
mvn compile
jshell --class-path target/classes
```

Enter the following commands into JShell to load the full dataset into both implementations:

```java
import autocomplete.*;
import java.nio.file.Path;

var words = DatasetReader.readWordCounts(Path.of("data/count_1w.txt"), Integer.MAX_VALUE);

Dictionary hash = new Solution1();
Dictionary avl = new Solution2();

for (var w : words) {
    hash.add(w.word(), w.count());
    avl.add(w.word(), w.count());
}
```

Compare dictionary sizes:

```java
hash.size();
avl.size();
```

Demonstrate spell checking:

```java
hash.contains("computer");
avl.contains("computer");

hash.contains("computerrr");
avl.contains("computerrr");
```

Demonstrate frequency retrieval:

```java
hash.frequency("computer");
avl.frequency("computer");
```

Demonstrate ranked autocomplete:

```java
hash.complete("comp", 10);
avl.complete("comp", 10);

hash.complete("pre", 10);
avl.complete("pre", 10);
```

Verify that both solutions return identical autocomplete results:

```java
hash.complete("comp", 10).equals(avl.complete("comp", 10));
```

Exit JShell:

```java
/exit
```

## 7. Running the Benchmarks

The `Benchmark.java` class evaluates both dictionary implementations under identical workloads.

Compile and execute the benchmark:

```bash
mvn clean compile
java -Xmx2g -cp target/classes autocomplete.Benchmark
```

### 7.1 Experimental Configuration

The benchmark evaluates the following dictionary sizes:

- 100 words
- 1,000 words
- 5,000 words
- 10,000 words
- 100,000 words
- 333,333 words

Each timed workload uses five warm-up runs and seven measured runs. Execution time is measured using `System.nanoTime()`.

The benchmark uses the first n records of the word-frequency dataset for each input size.

### 7.2 Benchmark Workloads

| Workload | Description |
|---|---|
| Dictionary construction | Measures insertion of dataset entries into a new dictionary |
| Spell checking | Measures exact-word lookups using Project Gutenberg text |
| Autocomplete | Measures completion across 16 predefined prefixes, with k = 5 |
| Sorted insertion | Measures insertion of alphabetically sorted words |
| Missing-word lookup | Measures unsuccessful searches using modified dictionary words |
| Memory consumption | Estimates heap memory consumed by each dictionary |
| Structural measurements | Records maximum hash chain length and AVL tree height |

The benchmark also performs correctness checks to ensure consistent results across repeated runs and matching autocomplete results between both solutions.

## 8. Raw Experimental Results

Running the benchmark generates the following CSV files:

| File | Contents |
|---|---|
| `benchmark_results.csv` | Individual timing measurements for both solutions |
| `memory_results.csv` | Memory consumption and bytes per element |
| `structure_results.csv` | Maximum hash chain length and AVL tree height |

The original CSV files are included with the submission so that the reported results can be reproduced without rerunning the Java benchmarks.

Rerunning the benchmark overwrites these files. Preserve a copy of the original results if exact reproduction of the submitted measurements is required.

## 9. Reproducing Tables and Graphs

Install the required Python packages:

```bash
python3 -m venv .venv
source .venv/bin/activate
python3 -m pip install pandas matplotlib
```

From the `Autocomplete-File` directory, run:

```bash
python3 plot_results.py
```

The plotting script reads the three raw CSV files, calculates summary statistics, and generates the following tables and graphs:

| Measurement | Results Table | Graph |
|---|---|---|
| Dictionary construction | `build_time_table.csv` | `build_time_graph.png` |
| Spell checking | `spellcheck_table.csv` | `spellcheck_graph.png` |
| Autocomplete | `autocomplete_table.csv` | `autocomplete_graph.png` |
| Sorted insertion | `sorted_insertion_table.csv` | `sorted_insertion_graph.png` |
| Missing-word lookup | `missing_lookup_table.csv` | `missing_lookup_graph.png` |
| Memory consumption | `memory_usage_table.csv` | `memory_usage_graph.png` |
| Structural measurements | `structure_results_table.csv` | `structure_results_graph.png` |

Close each displayed graph to allow the script to continue generating the remaining results.

The script calculates minimum, median, and maximum execution times for timed workloads, as well as latency and throughput where applicable.

The spell-checking calculations assume 22,377 book-word queries per run, while the autocomplete calculations assume 16 prefix queries per run. If the workloads are modified, these constants must be updated accordingly.

Actual benchmark measurements may vary depending on hardware, Java version, garbage collection, operating system activity, and other environmental factors.

## 10. Implementation Sources

The implementations were adapted from the data structures provided in COMP 272:

- `ChainHashMap.java`
- `BinarySearchTree.java`
- `AVLTree.java`

The original implementations were extended to support the functional requirements of the autocomplete and spell-checking service, including frequency storage, ranked prefix completion, duplicate-key replacement, and structural instrumentation.

## 11. References

- COMP 272/400C course materials and project instructions, Loyola University Chicago, Fall 2026.
- Peter Norvig, English Word-Frequency Dataset: https://norvig.com/ngrams/
- Project Gutenberg: https://www.gutenberg.org/
- Java SE 17 Documentation: https://docs.oracle.com/en/java/javase/17/docs/api/
- JUnit Documentation: https://docs.junit.org/
- Apache Maven: https://maven.apache.org/
- pandas Documentation: https://pandas.pydata.org/docs/
- Matplotlib Documentation: https://matplotlib.org/stable/

## 12. Repository

https://github.com/sperez-808/C272-ProjectA
