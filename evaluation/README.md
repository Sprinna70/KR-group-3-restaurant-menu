# Evaluation

## OWL (HermiT 1.4.5.519, OWL API 5.1.9)
Requirements: Java 17+ and Maven.

```bash
cd evaluation
mvn -q dependency:copy-dependencies -DoutputDirectory=lib
mkdir -p out && javac -cp "lib/*" -d out CQEval.java
KB=../knowledge_base/owl/restaurant-menu.rdf
java -cp "out:lib/*" CQEval full $KB 1       # consistency, unsatisfiable classes, all CQ answers
java -cp "out:lib/*" CQEval full $KB 21      # warm timings (discard rep 0)
java -cp "out:lib/*" CQEval fixtures $KB     # isolated fixture per CQ
java -cp "out:lib/*" CQEval contra $KB       # contradictory additions T1-T4 (expect consistent=false)
java -cp "out:lib/*" CQEval owa $KB          # open-world checks (entailed vs. negation entailed)
java -cp "out:lib/*" CQEval closure $KB      # closure axioms on four dairy dishes (CQ12 check)
```
On Windows, use `;` instead of `:` in the classpath.

## Datalog (Nemo 0.10.1)
Requirements: Python 3 and `pip install nemo-python==0.10.1` (the official Nemo bindings).

```bash
python3 dl_eval.py ../knowledge_base/datalog/restaurant-menu.rls all       # integrated, fixtures, T1-T3, completeness
python3 dl_eval.py ../knowledge_base/datalog/restaurant-menu.rls time 21   # warm timings (discard rep 0)
```
For cold timings, run `time 1` ten times, each in a new process.

## Results (6 December 2026)
Both engines ran on the same machine: 2 vCPU Intel Xeon 2.30 GHz, 7 GiB RAM, Linux 6.18, OpenJDK 21.0.13 and Python 3.13.
- `integrated.txt`, `contra.txt`, `owa.txt`: OWL results (22 Nov run; the knowledge base has not changed since).
- `owl_closure.txt`: OWL closure test for CQ12.
- `timings_cold.txt`, `timings_warm.txt`: OWL timings (6 Dec rerun on the same machine as Datalog).
- `datalog_results.txt`: Datalog integrated answers, fixtures, contradiction and completeness tests.
- `datalog_timings_cold.txt`, `datalog_timings_warm.txt`: Datalog timings.
- `datalog_trace_mushroom_pasta.json`: Nemo derivation trace used in the report.
