package model;

public class BenchmarkResult {
    private final int inputSize;
    private final String scenario;
    private final Double iterativeMs;
    private final Double recursiveMs;

    public BenchmarkResult(int inputSize, String scenario, Double iterativeMs, Double recursiveMs) {
        this.inputSize = inputSize;
        this.scenario = scenario;
        this.iterativeMs = iterativeMs;
        this.recursiveMs = recursiveMs;
    }

    public int getInputSize() {
        return inputSize;
    }

    public String getScenario() {
        return scenario;
    }

    public Double getIterativeMs() {
        return iterativeMs;
    }

    public Double getRecursiveMs() {
        return recursiveMs;
    }

    public Double getDifferenceMs() {
        if (iterativeMs != null && recursiveMs != null) {
            return Math.abs(iterativeMs - recursiveMs);
        }
        return null;
    }
}
