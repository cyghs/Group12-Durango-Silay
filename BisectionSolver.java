import java.util.ArrayList;
import java.util.List;

/*
 * Module 2: BisectionSolver
 * Root-finding by the bisection method (implemented from scratch).
 * Works on any PipeEquation and returns a Result object.
 */
public class BisectionSolver {

    public static final int MAX_ITER = 100;

    public enum Status { FOUND, NO_SIGN_CHANGE, NOT_CONVERGED }

    // Holds everything the GUI needs to display
    public static class Result {
        public Status status;
        public double root;
        public int iterations;
        public List<double[]> steps = new ArrayList<>();   // each row: {i, a, b, c, g(c)}
    }

    public static Result solve(PipeEquation eq, double a, double b, double tol) {
        Result r = new Result();

        // a root exactly at an endpoint
        if (eq.g(a) == 0) { r.status = Status.FOUND; r.root = a; return r; }
        if (eq.g(b) == 0) { r.status = Status.FOUND; r.root = b; return r; }

        // bisection needs opposite signs at both ends
        if (eq.g(a) * eq.g(b) > 0) {
            r.status = Status.NO_SIGN_CHANGE;
            return r;
        }

        for (int i = 1; i <= MAX_ITER; i++) {
            double c  = (a + b) / 2.0;      // midpoint
            double fa = eq.g(a);
            double fc = eq.g(c);

            r.steps.add(new double[] { i, a, b, c, fc });
            r.root = c;
            r.iterations = i;

            if (fc == 0 || (b - a) / 2.0 < tol) {   // stopping condition
                r.status = Status.FOUND;
                return r;
            }

            if (fa * fc < 0) b = c;     // root is in the left half
            else             a = c;     // root is in the right half
        }
        r.status = Status.NOT_CONVERGED;
        return r;
    }
}