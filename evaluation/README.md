# OWL evaluation harness

Runs all 14 competency questions on `knowledge_base/owl/restaurant-menu.rdf` with HermiT 1.4.5.519 (OWL API 5.1.9). It also checks consistency and coherence, runs isolated fixtures, contradiction tests and open-world tests, and records timings.

Requirements: Java 17+ and Maven.

```bash
cd evaluation
mvn -q dependency:copy-dependencies -DoutputDirectory=lib
mkdir -p out && javac -cp "lib/*" -d out CQEval.java
KB=../knowledge_base/owl/restaurant-menu.rdf
java -cp "out:lib/*" CQEval full $KB 1       # consistency, unsatisfiable classes, all CQ answers, timing
java -cp "out:lib/*" CQEval full $KB 21      # warm timings (discard rep 0)
java -cp "out:lib/*" CQEval fixtures $KB     # isolated fixture per CQ
java -cp "out:lib/*" CQEval contra $KB       # deliberately contradictory additions (expect consistent=false)
java -cp "out:lib/*" CQEval owa $KB          # open-world checks (entailed vs. negation entailed)
```

On Windows, use `;` instead of `:` in the classpath.

`results/` contains the output from 22 November 2026: 2 vCPU Intel Xeon 2.10 GHz, 7 GiB RAM, Linux, OpenJDK 21.0.13.
Cold timings use a new JVM per run (n=10). Warm timings use 21 runs in one JVM, and the first run is discarded.
