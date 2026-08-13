package org.ttldtor;

import java.util.concurrent.CountDownLatch;

public final class Main {
    static void main(String[] args) throws Exception {
        if (args.length == 0) {
            return;
        }

        switch (args[0]) {
            case "startup" -> {
                // We don't do anything intentionally.
            }

            case "loom" -> {
                int threads = args.length >= 2
                        ? Integer.parseInt(args[1])
                        : 100_000;

                int rounds = args.length >= 3
                        ? Integer.parseInt(args[2])
                        : 5;

                runLoomBenchmark(threads, rounds);
            }

            default -> throw new IllegalArgumentException(
                    "Unknown benchmark: " + args[0]
            );
        }
    }

    private static void runLoomBenchmark(
            int threadCount,
            int rounds
    ) throws Exception {
        System.out.printf(
                "Java: %s%nVM:   %s%nThreads: %,d%nRounds:  %d%n%n",
                Runtime.version(),
                System.getProperty("java.vm.name"),
                threadCount,
                rounds
        );

        // The JVM needs to be given a chance to warm up.
        // This round is not taken into account.
        runLoomRound(Math.min(threadCount, 10_000), -1);

        long totalCreate = 0;
        long totalStartAndPark = 0;
        long totalResumeAndJoin = 0;

        for (int round = 0; round < rounds; ++round) {
            var result = runLoomRound(threadCount, round);

            totalCreate += result.createNanos();
            totalStartAndPark += result.startAndParkNanos();
            totalResumeAndJoin += result.resumeAndJoinNanos();
        }

        System.out.println();
        System.out.printf(
                "Average create:           %8.3f ms%n",
                nanosToMillis(totalCreate / rounds)
        );
        System.out.printf(
                "Average start + park:     %8.3f ms%n",
                nanosToMillis(totalStartAndPark / rounds)
        );
        System.out.printf(
                "Average resume + join:    %8.3f ms%n",
                nanosToMillis(totalResumeAndJoin / rounds)
        );
    }

    private static Result runLoomRound(
            int threadCount,
            int round
    ) throws Exception {
        var ready = new CountDownLatch(threadCount);
        var release = new CountDownLatch(1);

        var threads = new Thread[threadCount];

        long createStart = System.nanoTime();

        for (int i = 0; i < threadCount; ++i) {
            threads[i] = Thread.ofVirtual().unstarted(() -> {
                ready.countDown();

                try {
                    release.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            });
        }

        long createEnd = System.nanoTime();

        for (var thread : threads) {
            thread.start();
        }

        ready.await();

        long parked = System.nanoTime();

        release.countDown();

        for (var thread : threads) {
            thread.join();
        }

        long finished = System.nanoTime();

        var result = new Result(
                createEnd - createStart,
                parked - createEnd,
                finished - parked
        );

        if (round >= 0) {
            System.out.printf(
                    "%2d: create=%8.3f ms, start+park=%8.3f ms, resume+join=%8.3f ms%n",
                    round,
                    nanosToMillis(result.createNanos()),
                    nanosToMillis(result.startAndParkNanos()),
                    nanosToMillis(result.resumeAndJoinNanos())
            );
        }

        return result;
    }

    private static double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0;
    }

    private record Result(
            long createNanos,
            long startAndParkNanos,
            long resumeAndJoinNanos
    ) {
    }
}
