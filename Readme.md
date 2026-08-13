# 0.

This example is a benchmark for virtual threads (`Project Loom`). It creates a specified number of virtual threads, each 
of which immediately decrements a `CountDownLatch` and then parks waiting for a signal. 

It measures three phases:
- Thread creation.
- Thread startup and parking (waiting on `release.await()`).
- Resuming (releasing the latch) and joining all threads.

After several rounds, it computes and prints average times for each phase in milliseconds. The first round is a warm‑up and is not counted.


## 1. JIT

```powershell
.\mvnw.cmd clean package
java -jar .\target\Sample-1.0-SNAPSHOT.jar loom 100000 5
```

<details>
<summary>Output</summary>
<br>

```text
Java: 25.0.4+7-jvmci-25.2-b20
VM:   OpenJDK 64-Bit Server VM
Threads: 100,000
Rounds:  5

 0: create=  19.042 ms, start+park=  60.154 ms, resume+join=  93.792 ms
 1: create=   4.165 ms, start+park=  53.171 ms, resume+join=  93.801 ms
 2: create=   8.489 ms, start+park=  49.219 ms, resume+join=  91.184 ms
 3: create=   9.971 ms, start+park=  48.515 ms, resume+join=  86.255 ms
 4: create=   5.013 ms, start+park=  50.867 ms, resume+join=  83.584 ms

Average create:              9.336 ms
Average start + park:       52.385 ms
Average resume + join:      89.723 ms
```

</details>

## 2. AOT

```powershell
.\mvnw.cmd -Pnative clean package
.\target\Sample.exe loom 100000 5
```

<details>
<summary>Output</summary>
<br>

```text
Java: 25.0.4+7-jvmci-25.2-b20
VM:   Substrate VM
Threads: 100,000
Rounds:  5

 0: create=   5.684 ms, start+park= 196.989 ms, resume+join=  96.547 ms
 1: create=  66.020 ms, start+park= 350.974 ms, resume+join=  96.962 ms
 2: create=   2.570 ms, start+park= 249.624 ms, resume+join=  91.419 ms
 3: create=   2.509 ms, start+park= 146.722 ms, resume+join=  95.260 ms
 4: create=  28.060 ms, start+park= 176.357 ms, resume+join=  90.359 ms

Average create:             20.968 ms
Average start + park:      224.133 ms
Average resume + join:      94.109 ms
```

</details>

## 3. AOT + `-march=native`

```powershell
.\mvnw.cmd "-Pnative,native-perf" clean package
.\target\Sample.exe loom 100000 5
```

<details>
<summary>Output</summary>
<br>

```text
Java: 25.0.4+7-jvmci-25.2-b20
VM:   Substrate VM
Threads: 100,000
Rounds:  5

 0: create=   6.027 ms, start+park= 172.687 ms, resume+join=  91.193 ms
 1: create=  63.706 ms, start+park= 342.753 ms, resume+join=  89.015 ms
 2: create=   2.427 ms, start+park= 247.307 ms, resume+join=  89.344 ms
 3: create=   2.498 ms, start+park= 132.224 ms, resume+join=  91.490 ms
 4: create=  29.151 ms, start+park= 166.441 ms, resume+join=  89.644 ms

Average create:             20.762 ms
Average start + park:      212.282 ms
Average resume + join:      90.137 ms
```

</details>

### GC? GC! SerialGC! Dumb GC

```powershell
.\target\Sample.exe -XX:+PrintGC -XX:+VerboseGC loom 100000 5
```

<details>
<summary>Output</summary>
<br>

```gc
Java: 25.0.4+7-jvmci-25.2-b20
VM:   Substrate VM
Threads: 100,000
Rounds:  5

[0.038s] GC(0) Using Serial GC
[0.038s] GC(0)   Memory: 130991M
[0.038s] GC(0)   GC policy: adaptive2
[0.039s] GC(0)   Maximum young generation size: 10920M
[0.039s] GC(0)   Maximum heap size: 32761M
[0.039s] GC(0)   Minimum heap size: 16M
[0.040s] GC(0)   Aligned chunk size: 512K
[0.040s] GC(0)   Large array threshold: 128K
[0.040s] GC(0) Collect on allocation
[0.077s] GC(0)   Eden: 48.38M->0.00M
[0.078s] GC(0)   Survivor: 0.00M->7.88M
[0.079s] GC(0)   Old: 0.00M->28.00M
[0.080s] GC(0)   Free: 0.00M->48.00M
[0.080s] GC(0) Pause Incremental GC (Collect on allocation) 48.38M->35.88M 36.826ms
[0.125s] GC(1) Collect on allocation
[0.210s] GC(1)   Eden: 51.26M->0.00M
[0.210s] GC(1)   Survivor: 7.88M->35.89M
[0.211s] GC(1)   Old: 28.00M->47.50M
[0.211s] GC(1)   Free: 0.00M->58.00M
[0.211s] GC(1) Pause Incremental GC (Collect on allocation) 87.14M->83.39M 83.955ms
 0: create=   5.409 ms, start+park= 192.594 ms, resume+join=  88.053 ms
[0.318s] GC(2) Collect on allocation
[0.378s] GC(2)   Eden: 56.88M->0.00M
[0.379s] GC(2)   Survivor: 35.89M->34.89M
[0.379s] GC(2)   Old: 47.50M->47.50M
[0.380s] GC(2)   Free: 1.50M->90.00M
[0.380s] GC(2) Pause Incremental GC (Collect on allocation) 140.27M->82.39M 60.311ms
[0.410s] GC(3) Collect on allocation
[0.685s] GC(3)   Eden: 56.50M->0.00M
[0.686s] GC(3)   Survivor: 34.89M->0.00M
[0.686s] GC(3)   Old: 47.50M->81.39M
[0.687s] GC(3)   Free: 33.50M->62.00M
[0.687s] GC(3) Pause Full GC (Collect on allocation) 138.89M->81.39M 274.037ms
 1: create=  65.572 ms, start+park= 323.852 ms, resume+join=  90.535 ms
[0.799s] GC(4) Collect on allocation
[0.848s] GC(4)   Eden: 62.88M->0.00M
[0.849s] GC(4)   Survivor: 0.00M->33.38M
[0.849s] GC(4)   Old: 81.39M->81.39M
[0.850s] GC(4)   Free: 0.00M->62.50M
[0.850s] GC(4) Pause Incremental GC (Collect on allocation) 144.27M->114.77M 48.982ms
[0.885s] GC(5) Collect on allocation
[1.019s] GC(5)   Eden: 62.50M->0.00M
[1.019s] GC(5)   Survivor: 33.38M->90.38M
[1.020s] GC(5)   Old: 81.39M->82.89M
[1.020s] GC(5)   Free: 0.00M->95.50M
[1.020s] GC(5) Pause Incremental GC (Collect on allocation) 177.27M->173.27M 133.544ms
 2: create=  54.129 ms, start+park= 182.610 ms, resume+join=  89.225 ms
[1.132s] GC(6) Collect on allocation
[1.190s] GC(6)   Eden: 69.38M->0.00M
[1.190s] GC(6)   Survivor: 90.38M->47.88M
[1.190s] GC(6)   Old: 82.89M->82.89M
[1.191s] GC(6)   Free: 26.50M->115.50M
[1.191s] GC(6) Pause Incremental GC (Collect on allocation) 242.65M->130.77M 57.455ms
[1.261s] GC(7) Collect on allocation
[1.380s] GC(7)   Eden: 69.00M->0.00M
[1.380s] GC(7)   Survivor: 47.88M->88.38M
[1.381s] GC(7)   Old: 82.89M->82.89M
[1.381s] GC(7)   Free: 47.00M->116.00M
[1.382s] GC(7) Pause Incremental GC (Collect on allocation) 199.77M->171.27M 117.989ms
 3: create=   2.437 ms, start+park= 106.356 ms, resume+join= 216.025 ms
[1.473s] GC(8) Collect on allocation
[1.599s] GC(8)   Eden: 76.38M->0.00M
[1.599s] GC(8)   Survivor: 88.38M->74.88M
[1.600s] GC(8)   Old: 82.89M->82.89M
[1.600s] GC(8)   Free: 40.00M->149.50M
[1.600s] GC(8) Pause Incremental GC (Collect on allocation) 247.66M->157.77M 125.446ms
 4: create=   2.562 ms, start+park= 175.100 ms, resume+join= 104.275 ms

Average create:             26.022 ms
Average start + park:      196.102 ms
Average resume + join:     117.623 ms
```

</details>

## 4. AOT + `-march=native` + "memory management"

```powershell
.\target\Sample.exe -Xms1g -Xmx1g -Xmn512m loom 100000 10
```

<details>
<summary>Output</summary>
<br>

```text
Java: 25.0.4+7-jvmci-25.2-b20
VM:   Substrate VM
Threads: 100,000
Rounds:  10

 0: create=   5.857 ms, start+park=  45.682 ms, resume+join=  99.244 ms
 1: create=   5.360 ms, start+park=  46.042 ms, resume+join=  98.746 ms
 2: create=   5.476 ms, start+park=  62.846 ms, resume+join= 102.134 ms
 3: create=  25.434 ms, start+park=  46.620 ms, resume+join=  96.396 ms
 4: create=   2.305 ms, start+park=  46.652 ms, resume+join=  94.778 ms
 5: create=   2.264 ms, start+park=  46.574 ms, resume+join=  94.374 ms
 6: create=   2.481 ms, start+park= 119.026 ms, resume+join=  91.363 ms
 7: create=   2.294 ms, start+park=  47.910 ms, resume+join=  94.952 ms
 8: create=   2.345 ms, start+park=  47.253 ms, resume+join=  96.392 ms
 9: create=   2.319 ms, start+park= 231.349 ms, resume+join=  91.065 ms

Average create:              5.613 ms
Average start + park:       73.996 ms
Average resume + join:      95.944 ms
```

</details>

## 5. AOT + `-march=native` + "NO GC" (`--gc=epsilon`) + "MOAR MEMORY"

```powershell
.\mvnw.cmd "-Pnative,native-bench" clean package
.\target\Sample.exe -Xmx4g loom 100000 5
```

<details>
<summary>Output</summary>
<br>

```text
Java: 25.0.4+7-jvmci-25.2-b20
VM:   Substrate VM
Threads: 100,000
Rounds:  5

 0: create=   5.265 ms, start+park=  44.993 ms, resume+join=  97.190 ms
 1: create=   5.238 ms, start+park=  43.731 ms, resume+join=  91.531 ms
 2: create=   4.896 ms, start+park=  45.571 ms, resume+join=  94.301 ms
 3: create=   5.104 ms, start+park=  44.728 ms, resume+join=  96.890 ms
 4: create=   5.226 ms, start+park=  44.704 ms, resume+join=  98.168 ms

Average create:              5.146 ms
Average start + park:       44.745 ms
Average resume + join:      95.616 ms
```

</details>

## 6. AOT + `-march=native` + `SerialGC` + "memory management"

```powershell
.\mvnw.cmd "-Pnative,native-perf" clean package
.\target\Sample.exe -XX:+PrintGC -XX:+VerboseGC -Xms1g -Xmx1g -Xmn512m loom 100000 10
```

<details>
<summary>Output</summary>
<br>

```gc
Java: 25.0.4+7-jvmci-25.2-b20
VM:   Substrate VM
Threads: 100,000
Rounds:  10

 0: create=   5.690 ms, start+park=  54.454 ms, resume+join=  98.685 ms
 1: create=   5.647 ms, start+park=  45.082 ms, resume+join=  96.344 ms
 2: create=   5.220 ms, start+park=  45.517 ms, resume+join=  96.390 ms
[0.478s] GC(0) Using Serial GC
[0.479s] GC(0)   Memory: 130991M
[0.479s] GC(0)   GC policy: adaptive2
[0.479s] GC(0)   Maximum young generation size: 512M
[0.480s] GC(0)   Maximum heap size: 1024M
[0.480s] GC(0)   Minimum heap size: 1024M
[0.481s] GC(0)   Aligned chunk size: 512K
[0.481s] GC(0)   Large array threshold: 128K
[0.481s] GC(0) Collect on allocation
[0.502s] GC(0)   Eden: 384.29M->0.00M
[0.503s] GC(0)   Survivor: 0.00M->24.89M
[0.503s] GC(0)   Old: 0.00M->0.00M
[0.504s] GC(0)   Free: 0.00M->382.00M
[0.504s] GC(0) Pause Incremental GC (Collect on allocation) 384.29M->24.89M 20.452ms
 3: create=  31.464 ms, start+park=  45.325 ms, resume+join=  94.018 ms
 4: create=   2.487 ms, start+park=  45.986 ms, resume+join= 101.170 ms
 5: create=   2.282 ms, start+park=  45.849 ms, resume+join=  99.743 ms
[0.961s] GC(1) Collect on allocation
[1.031s] GC(1)   Eden: 384.15M->0.00M
[1.031s] GC(1)   Survivor: 24.89M->54.14M
[1.032s] GC(1)   Old: 0.00M->6.00M
[1.032s] GC(1)   Free: 0.00M->406.50M
[1.033s] GC(1) Pause Incremental GC (Collect on allocation) 409.04M->60.14M 69.577ms
 6: create=   2.606 ms, start+park= 118.343 ms, resume+join=  89.252 ms
 7: create=   2.346 ms, start+park=  46.741 ms, resume+join=  98.263 ms
 8: create=   2.547 ms, start+park=  46.596 ms, resume+join=  92.878 ms
[1.482s] GC(2) Collect on allocation
[1.665s] GC(2)   Eden: 378.14M->0.00M
[1.666s] GC(2)   Survivor: 54.14M->66.64M
[1.666s] GC(2)   Old: 6.00M->64.00M
[1.667s] GC(2)   Free: 29.50M->299.00M
[1.667s] GC(2) Pause Incremental GC (Collect on allocation) 438.28M->130.64M 182.598ms
 9: create=   2.533 ms, start+park= 232.467 ms, resume+join=  98.763 ms

Average create:              6.282 ms
Average start + park:       72.636 ms
Average resume + join:      96.550 ms
```

</details>

## 7. AOT + `-march=native` + `-O3` (Oracle GraalVM)

```powershell
.\mvnw.cmd "-Pnative,native-perf,O3" clean package
.\target\Sample.exe loom 100000 5
```

<details>
<summary>Output</summary>
<br>

```text
Java: 25.0.4+7-LTS-jvmci-25.2-b20
VM:   Substrate VM
Threads: 100,000
Rounds:  5

 0: create=   3.876 ms, start+park= 225.237 ms, resume+join=  75.932 ms
 1: create=   2.013 ms, start+park= 465.532 ms, resume+join=  83.775 ms
 2: create=   2.327 ms, start+park= 171.883 ms, resume+join=  90.962 ms
 3: create=  40.606 ms, start+park= 210.578 ms, resume+join=  85.517 ms
 4: create=   2.380 ms, start+park= 165.772 ms, resume+join=  84.676 ms

Average create:             10.240 ms
Average start + park:      247.800 ms
Average resume + join:      84.173 ms
```

</details>

## 8. AOT + `-march=native` + `-O3` + PGO (Oracle GraalVM) + "memory management"

```powershell
.\mvnw.cmd "-Pnative,native-pgo-instrument,O3" clean package
.\target\Sample.exe -Xms1g -Xmx1g -Xmn512m loom 100000 10
.\mvnw.cmd "-Pnative,native-pgo,O3" clean package
.\target\Sample.exe -Xms1g -Xmx1g -Xmn512m loom 100000 10
```

<details>
<summary>Output</summary>
<br>

```text
Java: 25.0.4+7-LTS-jvmci-25.2-b20
VM:   Substrate VM
Threads: 100,000
Rounds:  10

 0: create=   4.200 ms, start+park=  45.144 ms, resume+join=  85.192 ms
 1: create=   4.052 ms, start+park=  45.426 ms, resume+join=  85.153 ms
 2: create=   3.788 ms, start+park=  45.670 ms, resume+join=  84.838 ms
 3: create=   4.460 ms, start+park=  45.482 ms, resume+join=  85.586 ms
 4: create=   6.394 ms, start+park=  45.909 ms, resume+join=  81.995 ms
 5: create=   1.752 ms, start+park=  46.080 ms, resume+join=  82.797 ms
 6: create=   1.819 ms, start+park=  46.299 ms, resume+join=  83.135 ms
 7: create=   1.897 ms, start+park=  45.954 ms, resume+join=  81.292 ms
 8: create=  24.565 ms, start+park=  46.452 ms, resume+join=  83.343 ms
 9: create=   1.681 ms, start+park=  46.345 ms, resume+join=  81.011 ms

Average create:              5.461 ms
Average start + park:       45.876 ms
Average resume + join:      83.434 ms
```

</details>