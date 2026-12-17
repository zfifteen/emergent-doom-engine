package com.emergent.doom.statistics;

/**
 * Distribution functions and elementary statistical tests, implemented
 * in-repo (issue #185) to replace the small slice of Apache Commons Math
 * this project used: the standard normal CDF, the Student t CDF and its
 * inverse, two-tailed t-test p-values (one-sample, Welch two-sample,
 * paired), and the Pearson correlation coefficient.
 *
 * <p>Numerical methods are the standard ones (Numerical Recipes, 3rd ed.):
 * the regularized incomplete gamma function by series / continued
 * fraction (erf is recovered from it), the regularized incomplete beta
 * function by continued fraction, and a Lanczos log-gamma. The t quantile
 * inverts the CDF by bisection with Newton refinement. Accuracy was
 * verified against Commons Math 3.6.1 reference values baked into
 * DistributionsTest (agreement to ~1e-10 or better on the test grid,
 * including the empirical check that Commons' two-sample tTest is the
 * Welch variant).</p>
 */
public final class Distributions {

    private Distributions() {
    }

    // ------------------------------------------------------------------
    // Special functions
    // ------------------------------------------------------------------

    private static final double[] LANCZOS = {
            0.99999999999980993, 676.5203681218851, -1259.1392167224028,
            771.32342877765313, -176.61502916214059, 12.507343278686905,
            -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7
    };

    /** Natural log of the gamma function (Lanczos approximation). */
    public static double logGamma(double x) {
        if (x < 0.5) {
            return Math.log(Math.PI) - Math.log(Math.sin(Math.PI * x)) - logGamma(1.0 - x);
        }
        x -= 1.0;
        double a = LANCZOS[0];
        double t = x + 7.5;
        for (int i = 1; i < LANCZOS.length; i++) {
            a += LANCZOS[i] / (x + i);
        }
        return 0.5 * Math.log(2.0 * Math.PI) + (x + 0.5) * Math.log(t) - t + Math.log(a);
    }

    /** Regularized lower incomplete gamma function P(a, x). */
    public static double gammaP(double a, double x) {
        if (x < 0.0 || a <= 0.0) {
            throw new IllegalArgumentException("gammaP requires a > 0 and x >= 0");
        }
        if (x == 0.0) {
            return 0.0;
        }
        if (x < a + 1.0) {
            // Series representation.
            double ap = a;
            double sum = 1.0 / a;
            double del = sum;
            for (int n = 0; n < 1000; n++) {
                ap += 1.0;
                del *= x / ap;
                sum += del;
                if (Math.abs(del) < Math.abs(sum) * 1e-15) {
                    break;
                }
            }
            return sum * Math.exp(-x + a * Math.log(x) - logGamma(a));
        }
        return 1.0 - gammaQ(a, x);
    }

    /** Regularized upper incomplete gamma function Q(a, x) = 1 - P(a, x). */
    public static double gammaQ(double a, double x) {
        if (x < 0.0 || a <= 0.0) {
            throw new IllegalArgumentException("gammaQ requires a > 0 and x >= 0");
        }
        if (x == 0.0) {
            return 1.0;
        }
        if (x < a + 1.0) {
            return 1.0 - gammaP(a, x);
        }
        // Continued fraction representation.
        double b = x + 1.0 - a;
        double c = 1e300;
        double d = 1.0 / b;
        double h = d;
        for (int i = 1; i < 1000; i++) {
            double an = -i * (i - a);
            b += 2.0;
            d = an * d + b;
            if (Math.abs(d) < 1e-300) {
                d = 1e-300;
            }
            c = b + an / c;
            if (Math.abs(c) < 1e-300) {
                c = 1e-300;
            }
            d = 1.0 / d;
            double del = d * c;
            h *= del;
            if (Math.abs(del - 1.0) < 1e-15) {
                break;
            }
        }
        return Math.exp(-x + a * Math.log(x) - logGamma(a)) * h;
    }

    /** Error function, via erf(x) = sign(x) * P(1/2, x^2). */
    public static double erf(double x) {
        double p = gammaP(0.5, x * x);
        return x < 0 ? -p : p;
    }

    /** Regularized incomplete beta function I_x(a, b). */
    public static double betaI(double a, double b, double x) {
        if (x < 0.0 || x > 1.0) {
            throw new IllegalArgumentException("betaI requires 0 <= x <= 1");
        }
        if (x == 0.0 || x == 1.0) {
            return x;
        }
        double bt = Math.exp(logGamma(a + b) - logGamma(a) - logGamma(b)
                + a * Math.log(x) + b * Math.log(1.0 - x));
        if (x < (a + 1.0) / (a + b + 2.0)) {
            return bt * betaContinuedFraction(a, b, x) / a;
        }
        return 1.0 - bt * betaContinuedFraction(b, a, 1.0 - x) / b;
    }

    private static double betaContinuedFraction(double a, double b, double x) {
        double qab = a + b;
        double qap = a + 1.0;
        double qam = a - 1.0;
        double c = 1.0;
        double d = 1.0 - qab * x / qap;
        if (Math.abs(d) < 1e-300) {
            d = 1e-300;
        }
        d = 1.0 / d;
        double h = d;
        for (int m = 1; m < 1000; m++) {
            int m2 = 2 * m;
            double aa = m * (b - m) * x / ((qam + m2) * (a + m2));
            d = 1.0 + aa * d;
            if (Math.abs(d) < 1e-300) {
                d = 1e-300;
            }
            c = 1.0 + aa / c;
            if (Math.abs(c) < 1e-300) {
                c = 1e-300;
            }
            d = 1.0 / d;
            h *= d * c;
            aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2));
            d = 1.0 + aa * d;
            if (Math.abs(d) < 1e-300) {
                d = 1e-300;
            }
            c = 1.0 + aa / c;
            if (Math.abs(c) < 1e-300) {
                c = 1e-300;
            }
            d = 1.0 / d;
            double del = d * c;
            h *= del;
            if (Math.abs(del - 1.0) < 3e-15) {
                break;
            }
        }
        return h;
    }

    // ------------------------------------------------------------------
    // Distributions
    // ------------------------------------------------------------------

    /** Standard normal CDF, Phi(z). */
    public static double normalCdf(double z) {
        return 0.5 * (1.0 + erf(z / Math.sqrt(2.0)));
    }

    /** Student t CDF with df degrees of freedom. */
    public static double tCdf(double t, double df) {
        if (df <= 0) {
            throw new IllegalArgumentException("degrees of freedom must be positive");
        }
        double x = df / (df + t * t);
        double ib = betaI(df / 2.0, 0.5, x);
        return t >= 0 ? 1.0 - 0.5 * ib : 0.5 * ib;
    }

    /** Student t density, used by the quantile inverter. */
    private static double tPdf(double t, double df) {
        return Math.exp(logGamma((df + 1.0) / 2.0) - logGamma(df / 2.0))
                / Math.sqrt(df * Math.PI)
                * Math.pow(1.0 + t * t / df, -(df + 1.0) / 2.0);
    }

    /**
     * Student t quantile: the value t with P(T <= t) = p, for 0 < p < 1.
     * Bisection to bracket, then Newton refinement on the CDF.
     */
    public static double tQuantile(double p, double df) {
        if (p <= 0.0 || p >= 1.0) {
            throw new IllegalArgumentException("p must be in (0, 1)");
        }
        if (df <= 0) {
            throw new IllegalArgumentException("degrees of freedom must be positive");
        }
        if (p == 0.5) {
            return 0.0;
        }
        if (p < 0.5) {
            return -tQuantile(1.0 - p, df);
        }
        double lo = 0.0;
        double hi = 1.0;
        while (tCdf(hi, df) < p) {
            lo = hi;
            hi *= 2.0;
        }
        double t = 0.5 * (lo + hi);
        for (int i = 0; i < 200; i++) {
            double cdf = tCdf(t, df);
            if (cdf < p) {
                lo = t;
            } else {
                hi = t;
            }
            double pdf = tPdf(t, df);
            double next = pdf > 0 ? t - (cdf - p) / pdf : Double.NaN;
            if (!(next > lo && next < hi)) {
                next = 0.5 * (lo + hi);
            }
            if (Math.abs(next - t) < 1e-12 * Math.max(1.0, Math.abs(t))) {
                t = next;
                break;
            }
            t = next;
        }
        return t;
    }

    // ------------------------------------------------------------------
    // Elementary tests (two-tailed p-values, matching Commons Math semantics)
    // ------------------------------------------------------------------

    private static double mean(double[] sample) {
        double sum = 0.0;
        for (double v : sample) {
            sum += v;
        }
        return sum / sample.length;
    }

    private static double sampleVariance(double[] sample, double mean) {
        double sum = 0.0;
        for (double v : sample) {
            double d = v - mean;
            sum += d * d;
        }
        return sum / (sample.length - 1);
    }

    private static double twoTailedP(double t, double df) {
        // Compute from the lower tail: for strongly separated samples
        // 1 - tCdf(|t|) cancels to exactly 0.0 while the true p-value is
        // still representable (e.g. ~3.3e-24). tCdf(-|t|) evaluates the
        // incomplete beta on the side where it keeps full precision.
        return 2.0 * tCdf(-Math.abs(t), df);
    }

    /** One-sample t-test p-value: sample mean against mu. */
    public static double oneSampleTTestPValue(double mu, double[] sample) {
        double m = mean(sample);
        double v = sampleVariance(sample, m);
        double t = (m - mu) / Math.sqrt(v / sample.length);
        return twoTailedP(t, sample.length - 1);
    }

    /**
     * Two-sample t-test p-value with unequal variances (Welch). This is
     * the variant Commons Math's TTest.tTest(sample1, sample2) computes,
     * verified empirically against 3.6.1 before the dependency was removed.
     */
    public static double welchTTestPValue(double[] sample1, double[] sample2) {
        double m1 = mean(sample1);
        double m2 = mean(sample2);
        double v1 = sampleVariance(sample1, m1);
        double v2 = sampleVariance(sample2, m2);
        double n1 = sample1.length;
        double n2 = sample2.length;
        double t = (m1 - m2) / Math.sqrt(v1 / n1 + v2 / n2);
        double df = (v1 / n1 + v2 / n2) * (v1 / n1 + v2 / n2)
                / ((v1 / n1) * (v1 / n1) / (n1 - 1) + (v2 / n2) * (v2 / n2) / (n2 - 1));
        return twoTailedP(t, df);
    }

    /** Paired t-test p-value: one-sample test on the pairwise differences. */
    public static double pairedTTestPValue(double[] sample1, double[] sample2) {
        if (sample1.length != sample2.length) {
            throw new IllegalArgumentException("paired samples must have equal length");
        }
        double[] diffs = new double[sample1.length];
        for (int i = 0; i < diffs.length; i++) {
            diffs[i] = sample1[i] - sample2[i];
        }
        return oneSampleTTestPValue(0.0, diffs);
    }

    /** Pearson correlation coefficient between equal-length samples. */
    public static double pearsonCorrelation(double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("samples must have equal length");
        }
        double mx = mean(x);
        double my = mean(y);
        double sxy = 0.0;
        double sxx = 0.0;
        double syy = 0.0;
        for (int i = 0; i < x.length; i++) {
            double dx = x[i] - mx;
            double dy = y[i] - my;
            sxy += dx * dy;
            sxx += dx * dx;
            syy += dy * dy;
        }
        return sxy / Math.sqrt(sxx * syy);
    }
}
