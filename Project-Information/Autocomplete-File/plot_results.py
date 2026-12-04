
import pandas as pd
import matplotlib.pyplot as plt

# Read the benchmark results
df = pd.read_csv("benchmark_results.csv")

# Select only build-time measurements
build = df[df["workload"] == "build"]

# Calculate minimum, median, and maximum for each solution and size
summary = (
    build.groupby(["size", "solution"])["time_ns"]
    .agg(["min", "median", "max"])
    .reset_index()
)

# Convert nanoseconds to milliseconds
for column in ["min", "median", "max"]:
    summary[column] = summary[column] / 1_000_000

# Save the complete results table
summary.to_csv("build_time_table.csv", index=False)

# Create a table of median times for plotting
plot_data = summary.pivot(
    index="size",
    columns="solution",
    values="median"
)

# Create the graph
plt.figure(figsize=(9, 5))

for solution in plot_data.columns:
    plt.plot(
        plot_data.index,
        plot_data[solution],
        marker="o",
        label=solution
    )

plt.xscale("log")
plt.xlabel("Dataset Size (Number of Words)")
plt.ylabel("Median Build Time (ms)")
plt.title("Hash Map vs AVL Tree: Dictionary Build Time")
plt.legend()
plt.grid(True, alpha=0.3)
plt.tight_layout()

# Save the graph
plt.savefig("build_time_graph.png", dpi=300)
plt.show()

print("\nBuild Time Results:")
print(summary.to_string(index=False))

# ---------------------------------------
# 1.2 Spell-Check Lookup Performance
# ---------------------------------------

# Check available workload names
print("Available workloads:", df["workload"].unique())

# Select spell-check measurements
spell = df[
    df["workload"].str.contains("spell", case=False, na=False)
].copy()

if spell.empty:
    raise ValueError(
        "No spell-check workload found. Check the workload names printed above."
    )

# Calculate minimum, median, and maximum
spell_summary = (
    spell.groupby(["size", "solution"])["time_ns"]
    .agg(["min", "median", "max"])
    .reset_index()
)

# Convert nanoseconds to milliseconds
for column in ["min", "median", "max"]:
    spell_summary[column] /= 1_000_000

# Each spell-check run searches 22,377 book words
LOOKUPS = 22377

# Calculate latency and throughput from median time
spell_summary["latency_ns"] = (
    spell_summary["median"] * 1_000_000 / LOOKUPS
)

spell_summary["throughput_ops_sec"] = (
    LOOKUPS / (spell_summary["median"] / 1000)
)

# Save the results table
spell_summary.to_csv("spellcheck_table.csv", index=False)

# Prepare median times for graphing
spell_plot = spell_summary.pivot(
    index="size",
    columns="solution",
    values="latency_ns"
)

# Create graph
plt.figure(figsize=(9, 5))

for solution in spell_plot.columns:
    plt.plot(
        spell_plot.index,
        spell_plot[solution],
        marker="o",
        label=solution
    )

plt.xscale("log")
plt.xlabel("Dictionary Size (Number of Words)")
plt.ylabel("Median Lookup Latency (ns/lookup)")
plt.title("Hash Map vs AVL Tree: Spell-Check Lookup")
plt.legend()
plt.grid(True, alpha=0.3)
plt.tight_layout()

# Save graph
plt.savefig("spellcheck_graph.png", dpi=300)
plt.show()

print("\nSpell-Check Lookup Results:")
print(spell_summary.to_string(index=False))

# ---------------------------------------
# 1.3 Autocomplete Performance
# ---------------------------------------

# Select autocomplete measurements
autocomplete = df[
    df["workload"].str.contains("autocomplete", case=False, na=False)
].copy()

if autocomplete.empty:
    raise ValueError(
        "No autocomplete workload found. "
        "Check the workload names in benchmark_results.csv."
    )

# Calculate minimum, median, and maximum
auto_summary = (
    autocomplete.groupby(["size", "solution"])["time_ns"]
    .agg(["min", "median", "max"])
    .reset_index()
)

# Convert nanoseconds to milliseconds
for column in ["min", "median", "max"]:
    auto_summary[column] /= 1_000_000

# Each run tests 16 prefixes
QUERIES = 16

# Calculate latency and throughput from median time
auto_summary["latency_ns"] = (
    auto_summary["median"] * 1_000_000 / QUERIES
)

auto_summary["throughput_queries_sec"] = (
    QUERIES / (auto_summary["median"] / 1000)
)

# Save results table
auto_summary.to_csv("autocomplete_table.csv", index=False)

# Prepare graph data
auto_plot = auto_summary.pivot(
    index="size",
    columns="solution",
    values="median"
)

# Create graph
plt.figure(figsize=(9, 5))

for solution in auto_plot.columns:
    plt.plot(
        auto_plot.index,
        auto_plot[solution],
        marker="o",
        label=solution
    )

plt.xscale("log")
plt.xlabel("Dictionary Size (Number of Words)")
plt.ylabel("Median Autocomplete Time (ms)")
plt.title("Hash Map vs AVL Tree: Autocomplete Performance")
plt.legend()
plt.grid(True, alpha=0.3)
plt.tight_layout()

# Save graph
plt.savefig("autocomplete_graph.png", dpi=300)
plt.show()

print("\nAutocomplete Results:")
print(auto_summary.to_string(index=False))


# ---------------------------------------
# 1.4 Stress-Test Performance
# ---------------------------------------

print("Available workloads:", df["workload"].unique())

def plot_stress_test(workload_keyword, filename, title, ylabel,
                     use_latency=False):

    # Select the matching workload
    stress = df[
        df["workload"].str.contains(
            workload_keyword, case=False, na=False
        )
    ].copy()

    if stress.empty:
        print(f"No workload found for: {workload_keyword}")
        return

    # Calculate minimum, median, and maximum
    summary = (
        stress.groupby(["size", "solution"])["time_ns"]
        .agg(["min", "median", "max"])
        .reset_index()
    )

    # Convert nanoseconds to milliseconds
    for column in ["min", "median", "max"]:
        summary[column] /= 1_000_000

    # Each stress workload performs n operations
    summary["latency_ns"] = (
        summary["median"] * 1_000_000 / summary["size"]
    )

    summary["throughput_ops_sec"] = (
        summary["size"] / (summary["median"] / 1000)
    )

    # Save table
    summary.to_csv(f"{filename}_table.csv", index=False)

    # Select metric to plot
    metric = "latency_ns" if use_latency else "median"

    plot_data = summary.pivot(
        index="size",
        columns="solution",
        values=metric
    )

    # Create graph
    plt.figure(figsize=(9, 5))

    for solution in plot_data.columns:
        plt.plot(
            plot_data.index,
            plot_data[solution],
            marker="o",
            label=solution
        )

    plt.xscale("log")
    plt.xlabel("Dictionary Size (Number of Words)")
    plt.ylabel(ylabel)
    plt.title(title)
    plt.legend()
    plt.grid(True, alpha=0.3)
    plt.tight_layout()

    plt.savefig(f"{filename}_graph.png", dpi=300)
    plt.show()

    print(f"\n{title}")
    print(summary.to_string(index=False))


# Test 1: Sorted insertion
plot_stress_test(
    workload_keyword="sorted",
    filename="sorted_insertion",
    title="Hash Map vs AVL Tree: Sorted Insertion",
    ylabel="Median Insertion Time (ms)"
)

# Test 2: Unsuccessful lookup
plot_stress_test(
    workload_keyword="missing",
    filename="missing_lookup",
    title="Hash Map vs AVL Tree: Unsuccessful Lookup",
    ylabel="Median Lookup Latency (ns/op)",
    use_latency=True
)

# ---------------------------------------
# 1.5 Memory Usage
# ---------------------------------------

# Read memory measurements
memory = pd.read_csv("memory_results.csv")

# Display original column names
print("Memory CSV columns:", memory.columns.tolist())

# Calculate memory in MiB
memory["memory_mib"] = (
    memory["memory_bytes"] / (1024 * 1024)
)

# Create a formatted table
memory_summary = memory[
    ["size", "solution", "memory_bytes",
     "memory_mib", "bytes_per_element"]
].copy()

memory_summary = memory_summary.sort_values(
    ["size", "solution"]
)

# Save table
memory_summary.to_csv(
    "memory_usage_table.csv",
    index=False
)

# Prepare data for graph
memory_plot = memory_summary.pivot(
    index="size",
    columns="solution",
    values="bytes_per_element"
)

# Create graph
plt.figure(figsize=(9, 5))

for solution in memory_plot.columns:
    plt.plot(
        memory_plot.index,
        memory_plot[solution],
        marker="o",
        label=solution
    )

plt.xscale("log")
plt.xlabel("Dictionary Size (Number of Words)")
plt.ylabel("Memory Usage (Bytes per Element)")
plt.title("Hash Map vs AVL Tree: Memory Usage")
plt.legend()
plt.grid(True, alpha=0.3)
plt.tight_layout()

# Save graph
plt.savefig("memory_usage_graph.png", dpi=300)
plt.show()

print("\nMemory Usage Results:")
print(memory_summary.to_string(index=False))


# ---------------------------------------
# Structure-Specific Measurements
# ---------------------------------------

structure = pd.read_csv("structure_results.csv")

# Create comparison table
structure_table = structure.pivot(
    index="size",
    columns="metric",
    values="value"
).reset_index()

structure_table.to_csv(
    "structure_results_table.csv",
    index=False
)

# Create graph
plt.figure(figsize=(9, 5))

for metric, group in structure.groupby("metric"):
    plt.plot(
        group["size"],
        group["value"],
        marker="o",
        label=metric.replace("_", " ").title()
    )

plt.xscale("log")
plt.xlabel("Dictionary Size (Number of Words)")
plt.ylabel("Structural Measurement")
plt.title("Hash Map Chain Length and AVL Tree Height")
plt.legend()
plt.grid(True, alpha=0.3)
plt.tight_layout()

plt.savefig("structure_results_graph.png", dpi=300)
plt.show()

print("\nStructure-Specific Results:")
print(structure_table.to_string(index=False))
