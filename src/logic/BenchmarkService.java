
package logic;

import model.BenchmarkResult;
import model.Transaction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BenchmarkService {

    public enum AlgorithmMode {
        BOTH,
        ITERATIVE_ONLY,
        RECURSIVE_ONLY
    }

    public static class BenchmarkRunOutput {
        private final List<BenchmarkResult> results;
        private final Transaction[] lastSortedSample;

        public BenchmarkRunOutput(List<BenchmarkResult> results, Transaction[] lastSortedSample) {
            this.results = results;
            this.lastSortedSample = lastSortedSample;
        }

        public List<BenchmarkResult> getResults() {
            return results;
        }

        public Transaction[] getLastSortedSample() {
            return lastSortedSample;
        }
    }

    private final DatasetRepository repository;

    public BenchmarkService(DatasetRepository repository) {
        this.repository = repository;
    }

    public BenchmarkRunOutput runBenchmark(List<Integer> sizes, AlgorithmMode mode, DatasetRepository.Scenario scenario) {

        Transaction[] warmup = repository.prepareSubArray(
            Math.min(500, repository.getDatasetSize()),
            DatasetRepository.Scenario.AVERAGE
        );

        MergeSorter.sortIterative(Arrays.copyOf(warmup, warmup.length));

        Transaction[] warmupRecursive = Arrays.copyOf(warmup, warmup.length);
        Transaction[] warmupTemp = new Transaction[warmupRecursive.length];

        MergeSorter.sortRecursive(
            warmupRecursive,
            warmupTemp,
            0,
            warmupRecursive.length - 1
        );

        List<BenchmarkResult> batchResults = new ArrayList<>();
        Transaction[] lastSortedSample = null;

        for (int n : sizes) {
            Transaction[] baseData = repository.prepareSubArray(n, scenario);

            Double iterMs = null;
            Double recMs = null;

            if (mode == AlgorithmMode.BOTH || mode == AlgorithmMode.ITERATIVE_ONLY) {
                Transaction[] arrIter = Arrays.copyOf(baseData, baseData.length);

                long start = System.nanoTime();
                MergeSorter.sortIterative(arrIter);
                long end = System.nanoTime();

                iterMs = (end - start) / 1_000_000.0;
                lastSortedSample = arrIter;
            }

            if (mode == AlgorithmMode.BOTH || mode == AlgorithmMode.RECURSIVE_ONLY) {
                Transaction[] arrRec = Arrays.copyOf(baseData, baseData.length);
                Transaction[] temp = new Transaction[arrRec.length];

                long start = System.nanoTime();

                MergeSorter.sortRecursive(
                    arrRec,
                    temp,
                    0,
                    arrRec.length - 1
                );

                long end = System.nanoTime();

                recMs = (end - start) / 1_000_000.0;

                if (lastSortedSample == null) {
                    lastSortedSample = arrRec;
                }
            }

            batchResults.add(
                new BenchmarkResult(n, scenario.getLabel(), iterMs, recMs)
            );
        }

        return new BenchmarkRunOutput(batchResults, lastSortedSample);
    }
}
