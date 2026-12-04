# COMP 272/400C — Term Project

## Application A — Autocomplete and Spell-Checking Service

This project implements and compares two dictionary data structures for an autocomplete and spell-checking service.

- **Solution1:** A custom chained Hash Map using separate chaining.
- **Solution2:** A self-balancing AVL Tree.

Both implementations follow the same `Dictionary` interface and support adding words, removing words, checking whether words exist, retrieving word frequencies, and generating autocomplete suggestions.

The project evaluates their correctness, time complexity, execution performance, and memory consumption.

## What is in this folder

| File | What it is |
|---|---|
| `src/main/java/autocomplete/Dictionary.java` | The interface defining the functional requirements. It has not been modified. |
| `src/main/java/autocomplete/Solution1.java` | Dictionary implementation using a custom chained Hash Map. |
| `src/main/java/autocomplete/ChainHashMap.java` | Separate-chaining Hash Map adapted from COMP 272 course code, with automatic resizing. |
| `src/main/java/autocomplete/Solution2.java` | Dictionary implementation using a self-balancing AVL Tree. |
| `src/main/java/autocomplete/DatasetReader.java` | Reads word-frequency data and book text for testing and benchmarking. |
| `src/main/java/autocomplete/Benchmark.java` | Runs performance, memory, and structure-specific measurements for both implementations. |
| `src/test/java/autocomplete/DictionaryTest.java` | Shared JUnit tests for both implementations. |
| `src/test/java/autocomplete/Solution1Test.java` | Runs the shared tests using Solution1. |
| `src/test/java/autocomplete/Solution2Test.java` | Runs the shared tests using Solution2. |
| `data/` | Contains the datasets used for testing and benchmarking. Dataset files are not included in the submission. |
| `pom.xml` | Maven build file, including JUnit dependencies. |
| `benchmark_results.csv` | Raw timing measurements for the benchmark workloads. |
| `memory_results.csv` | Memory usage measurements for both implementations. |
| `structure_results.csv` | Hash Map maximum chain lengths and AVL Tree heights. |
| `plot_results.py` | Python script for generating performance graphs and tables. |

## Opening the project

Java 17 or later is required.

- **IntelliJ IDEA:** File → Open, select the folder containing `pom.xml`, and open it as a Maven project.
- **Eclipse:** File → Import → Maven → Existing Maven Projects, then select the project folder.
- **VS Code:** Install the Extension Pack for Java, then open the project folder.

The project was developed and benchmarked using Eclipse Temurin OpenJDK 25.0.4.1.

## Dataset Setup

The application uses two datasets.

### Word-frequency dataset

Download `count_1w.txt` from:

https://norvig.com/ngrams/

Place the file in:

`data/count_1w.txt`

The dataset contains words and their frequency counts. The benchmark uses 333,333 entries from this dataset.

### Book dataset

Download a plain-text UTF-8 book from:

https://www.gutenberg.org/

Save the processed book dataset as:

`data/book.txt`

The benchmark uses this file for spell-check testing. The dataset used in our experiment contained 22,377 words after processing.

The dataset files should remain in the `data/` folder when running the tests or benchmarks. They are not required to be included in the final submission.

## Running the Tests

### In an IDE

- **IntelliJ IDEA:** Right-click `src/test/java` and select Run All Tests.
- **Eclipse:** Right-click the test folder and select Run As → JUnit Test.
- **VS Code:** Use the Testing panel to execute the JUnit tests.

### On the command line

From the project root, run:

```bash
mvn test
```

The tests evaluate the functionality of both dictionary implementations using the shared `DictionaryTest` class.

The tests cover dictionary operations such as insertion, removal, word lookup, frequency retrieval, and autocomplete.

Dataset-based tests require the corresponding files in the `data/` folder.

## Implementations

### Solution1 — Chained Hash Map

Solution1 uses a custom `ChainHashMap<String, Long>` adapted from the COMP 272 course code.

The implementation uses separate chaining with linked lists to resolve hash collisions.

The Hash Map begins with 101 buckets and doubles its capacity when the load factor exceeds 0.75.

Expected time complexities:

| Operation | Expected complexity |
|---|---|
| Add | O(1) average |
| Remove | O(1) average |
| Contains | O(1) average |
| Frequency lookup | O(1) average |
| Autocomplete | O(n + m log m) |
| Size | O(1) |

Here, n represents the number of stored words and m represents the number of words matching the requested prefix.

Autocomplete requires scanning all stored keys because the Hash Map does not maintain alphabetical ordering. Matching words are sorted by descending frequency, with alphabetical order used to break ties.

### Solution2 — AVL Tree

Solution2 uses a self-balancing AVL binary search tree adapted from the COMP 272 BinarySearchTree and AVLTree course implementations.

Each node stores a word, its frequency count, references to its parent and children, and its subtree height.

The tree performs rotations during insertion and deletion to maintain balance.

Expected time complexities:

| Operation | Expected complexity |
|---|---|
| Add | O(log n) |
| Remove | O(log n) |
| Contains | O(log n) |
| Frequency lookup | O(log n) |
| Autocomplete | O(log n + m log m) |
| Size | O(1) |

The AVL Tree maintains words in alphabetical order, allowing autocomplete searches to avoid traversing unrelated subtrees.

Matching words are sorted by descending frequency, with alphabetical order used to break ties.

## Running the Benchmark

The benchmark compares both implementations across six dictionary sizes:

- 100
- 1,000
- 5,000
- 10,000
- 100,000
- 333,333

Each timing workload uses five warmup runs followed by seven measured runs.

The program records minimum, median, and maximum execution times, as well as latency and throughput where applicable.

### Compile the project

From the project root, run:

```bash
mvn compile
```

### Run the benchmark

```bash
java -cp target/classes autocomplete.Benchmark
```

The benchmark reads the datasets from the `data/` folder and prints results to the terminal.

### Benchmark workloads

**1. Build Time**

Measures the time required to construct each dictionary by inserting words into an initially empty data structure.

**2. Spell-Check Lookup**

Measures the time required to check whether words from the book dataset are present in each dictionary.

**3. Autocomplete**

Measures the time required to generate autocomplete suggestions using the same 16 prefixes for both implementations.

**4. Sorted Insertion Stress Test**

Measures insertion performance when words are inserted in sorted order.

**5. Unsuccessful Lookup Stress Test**

Measures the performance of searches for words that do not exist in the dictionary.

**6. Memory Usage**

Estimates the memory consumed by each implementation using changes in JVM heap usage before and after dictionary construction.

Garbage collection is requested before memory measurements to reduce interference from unused objects.

**7. Structure-Specific Measurements**

Records the maximum chain length of the Hash Map and the height of the AVL Tree.

These measurements help evaluate collision behavior and tree balancing as the dataset grows.

## Benchmark Output Files

Running the benchmark generates three CSV files.

| Output file | Contents |
|---|---|
| `benchmark_results.csv` | Raw execution times for each workload, implementation, dataset size, and measured run. |
| `memory_results.csv` | Memory consumption in bytes and bytes per stored element. |
| `structure_results.csv` | Maximum Hash Map chain length and AVL Tree height for each dataset size. |

The raw CSV files are included to support reproducibility and independent analysis.

## Generating Graphs

Python is used to create visualizations of the benchmark results.

The plotting script requires pandas and matplotlib.

Install the dependencies using:

```bash
python3 -m pip install pandas matplotlib
```

Run the plotting script from the project root:

```bash
python3 plot_results.py
```

The script reads the benchmark CSV files and generates graphs comparing the implementations across the tested dictionary sizes.

## Experimental Environment

The benchmarks were conducted using the following system:

| Component | Specification |
|---|---|
| Computer | Apple MacBook Air |
| Processor | Apple M3 |
| CPU | 8 cores: 4 performance and 4 efficiency |
| Memory | 16 GB unified memory |
| Operating system | macOS 26.5.1 |
| Java version | Eclipse Temurin OpenJDK 25.0.4.1, 64-bit |
| Warmup runs | 5 |
| Measured runs | 7 |

The median execution time was used as the primary performance comparison metric.

## Summary of Results

At the largest dataset size of 333,333 words, the latest benchmark produced the following results:

| Measurement | Hash Map | AVL Tree |
|---|---:|---:|
| Median build time | 124.8425 ms | 323.6198 ms |
| Spell-check latency | 19.02 ns/lookup | 172.23 ns/lookup |
| Median autocomplete time | 356.2553 ms | 32.9484 ms |
| Median sorted insertion time | 125.1019 ms | 139.2003 ms |
| Unsuccessful lookup latency | 47.43 ns/op | 384.67 ns/op |
| Memory usage | 37,087,848 bytes | 13,364,752 bytes |
| Structure-specific measurement | Maximum chain length: 7 | Tree height: 21 edges |

The Hash Map generally performed better for dictionary construction and exact-match lookups.

The AVL Tree performed substantially better for autocomplete and required less memory.

The structure-specific measurements also showed that the Hash Map maintained short collision chains and the AVL Tree maintained a relatively shallow, balanced structure as the dataset grew.

## Experimental Limitations

Benchmark results may vary depending on JVM optimization, garbage collection, CPU scheduling, and background processes.

Memory measurements are estimates based on JVM heap usage rather than exact retained-object measurements.

The autocomplete benchmark uses a fixed set of 16 prefixes, so the results may not represent every possible query distribution.

The experiment was conducted on one computer and JVM configuration. Results may differ on other systems.

## Project Rules and Notes

- The `Dictionary` interface and the signatures of the `DatasetReader` methods must remain unchanged.
- The provided tests must not be deleted or weakened.
- Both implementations must follow the same functional requirements.
- Dataset files are stored locally in `data/` and should not be submitted unless specifically requested.
- Implementation choices and code adapted from COMP 272 course materials are documented in the source code and project report.
- The project report contains the detailed complexity analysis, memory estimates, experimental results, and discussion of trade-offs.

## Conclusion

This project demonstrates the practical differences between a chained Hash Map and an AVL Tree when used for spell-checking and autocomplete.

The Hash Map is generally preferable when exact-match lookup speed is the primary concern.

The AVL Tree is more suitable when autocomplete performance and memory efficiency are priorities.

The results show that the most appropriate data structure depends on the operations an application performs most frequently.