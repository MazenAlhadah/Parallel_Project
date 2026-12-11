# Parallel K-Means Clustering (Java Fork/Join)

**Project:** Project 4 — Parallel K-Means Clustering (Fork/Join)

**IDE / GUI Framework:** NetBeans / Java Swing

## 1. Project Structure

```
PP_Project/
├── src/
│   ├── algorithm/
│   │   ├── KMeans.java             
│   │   ├── KMeansSequential.java   
│   │   ├── KMeansParallel.java    
│   │   └── KMeansAssignTask.java  
│   ├── data/
│   │   └── DataGenerator.java     
│   ├── gui/
│   │   ├── MainFrame.java        
│   │   └── ClusterPanel.java       
│   ├── model/
│   │   ├── Point.java          
│   │   ├── Cluster.java             
│   │   ├── KMeansConfig.java       
│   │   └── KMeansResult.java       
│   ├── app/
│   │   ├── Main.java             
│   │   └── ComparisonTest.java      
│   └── test/
│       ├── PerformanceTest.java   
│       ├── SequentialTest.java     
│       ├── ParallelTest.java      
│       └── ValidationTest.java  
├── dist/
│   └── PP_Project.jar            
├── Report.pdf
└── README.md


```
<div style="page-break-after: always;"></div>


## 2. Requirements

* Java Development Java 21

* IDE : NetBeans

* External Libraries: `java.util.concurrent.ForkJoinPool`, `RecursiveTask`, and `javax.swing`

## 3. Build and Run

**From NetBeans:** File → Open Project → select the `PP_Project` folder → Clean and Build (Shift+F11) → Run (F6). The main class is `app.Main`, which opens the GUI.

**Run the ready-made JAR (no IDE needed):**

```
java -jar dist/PP_Project.jar
```

**Run the console programs** (in NetBeans: right-click the file → Run File):

* `test.PerformanceTest` – benchmark: dataset sizes 10k–250k, K = 3, 5, 8, 3 warm-up runs + 15 measured runs, median time, speedup, per-iteration times, and a sequential-vs-parallel result check.
* `test.ValidationTest` – input validation and edge cases (empty data, invalid K, K > unique points, NaN values, K = 1, K = n) for both implementations.
* `test.SequentialTest`, `test.ParallelTest`, `app.ComparisonTest` – single runs with cluster details.

From the command line (after Clean and Build):

```
java -cp build/classes test.PerformanceTest
java -cp build/classes test.ValidationTest
```



## 4. Using the GUI

1. Enter Dataset Size (e.g. `50000`), Number of Clusters (K) (e.g. `5`), and Max Iterations (e.g. `100`).

2. Click Run. Both Sequential and Parallel algorithms execute on the same generated dataset in the background.

3. View Sequential Time, Parallel Time, Speedup, Sequential SSE, Parallel SSE, and Iterations in the metrics bar.

4. Use next and prev buttons to step through the centroid movement history from initial positions to convergence.