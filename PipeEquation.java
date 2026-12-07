/*
 * Module 1: PipeEquation
 * Holds the selected pressure/flow equation, its constants, and the
 * observed measurement. The leak is where g(x) = f(x) - observed = 0.
 */
public class PipeEquation {

    private final int model;          // 1..4
    private final double[] p;         // equation constants p[0]..p[3]
    private final double observed;    // observed measurement

    public PipeEquation(int model, double[] p, double observed) {
        this.model = model;
        this.p = p;
        this.observed = observed;
    }

    // f(x): pressure or flow at distance x along the pipe
    public double f(double x) {
        switch (model) {
            case 1:  return p[0] - p[1] * x;                                      // P0 - k*x
            case 2:  return p[0] * x * x + p[1] * x + p[2];                       // a*x^2 + b*x + c
            case 3:  return p[0] * Math.exp(-p[1] * x);                           // Q0 * e^(-k*x)
            default: return p[0] * x * x * x + p[1] * x * x + p[2] * x + p[3];    // cubic
        }
    }

    // g(x) = f(x) - observed  ->  the root of g is the leak location
    public double g(double x) {
        return f(x) - observed;
    }
}