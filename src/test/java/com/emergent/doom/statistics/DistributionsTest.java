package com.emergent.doom.statistics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies the in-repo distribution functions (issue #185) against
 * reference values generated with Apache Commons Math 3.6.1 before the
 * dependency was removed. Tolerances reflect the accuracy of the
 * series/continued-fraction implementations (~1e-10 or better).
 */
public class DistributionsTest {

    @Test
    public void normalCdfMatchesReference() {
        assertEquals(0.500000000000000, Distributions.normalCdf(0.0), 1e-12);
        assertEquals(0.691462461274013, Distributions.normalCdf(0.5), 1e-12);
        assertEquals(0.841344746068543, Distributions.normalCdf(1.0), 1e-12);
        assertEquals(0.975002104851780, Distributions.normalCdf(1.96), 1e-12);
        assertEquals(0.993790334674224, Distributions.normalCdf(2.5), 1e-12);
        assertEquals(0.999767370920965, Distributions.normalCdf(3.5), 1e-10);
        assertEquals(0.105649773666855, Distributions.normalCdf(-1.25), 1e-12);
    }

    @Test
    public void tCdfMatchesReference() {
        assertEquals(0.647583617650433, Distributions.tCdf(0.5, 1), 1e-10);
        assertEquals(0.750000000000000, Distributions.tCdf(1.0, 1), 1e-10);
        assertEquals(0.852416382349567, Distributions.tCdf(2.0, 1), 1e-10);
        assertEquals(0.680850564179536, Distributions.tCdf(0.5, 5), 1e-10);
        assertEquals(0.949030260585071, Distributions.tCdf(2.0, 5), 1e-10);
        assertEquals(0.829553433848970, Distributions.tCdf(1.0, 10), 1e-10);
        assertEquals(0.963305982614630, Distributions.tCdf(2.0, 10), 1e-10);
        assertEquals(0.972687477518509, Distributions.tCdf(2.0, 30), 1e-10);
        assertEquals(0.975893910634434, Distributions.tCdf(2.0, 100), 1e-10);
        assertEquals(0.998296042328335, Distributions.tCdf(3.0, 100), 1e-10);
        // Symmetry
        assertEquals(1.0 - 0.963305982614630, Distributions.tCdf(-2.0, 10), 1e-10);
    }

    @Test
    public void tQuantileMatchesReference() {
        assertEquals(3.07768353717535, Distributions.tQuantile(0.90, 1), 1e-8);
        assertEquals(6.31375151467508, Distributions.tQuantile(0.95, 1), 1e-8);
        assertEquals(12.7062047361747, Distributions.tQuantile(0.975, 1), 1e-7);
        assertEquals(63.6567411628808, Distributions.tQuantile(0.995, 1), 1e-6);
        assertEquals(1.47588404838185, Distributions.tQuantile(0.90, 5), 1e-9);
        assertEquals(2.57058183563635, Distributions.tQuantile(0.975, 5), 1e-9);
        assertEquals(4.03214298359570, Distributions.tQuantile(0.995, 5), 1e-9);
        assertEquals(2.22813885198630, Distributions.tQuantile(0.975, 10), 1e-9);
        assertEquals(3.16927267262285, Distributions.tQuantile(0.995, 10), 1e-9);
        assertEquals(2.04227245630124, Distributions.tQuantile(0.975, 30), 1e-9);
        assertEquals(2.74999565356720, Distributions.tQuantile(0.995, 30), 1e-9);
        assertEquals(0.0, Distributions.tQuantile(0.5, 10), 0.0);
    }

    @Test
    public void tTestPValuesMatchReference() {
        double[] a = {12.1, 11.3, 13.2, 10.8, 12.9, 11.7, 12.4, 11.9, 12.2, 11.5};
        double[] b = {10.2, 11.8, 9.9, 12.1, 10.7, 11.1, 10.4, 11.6};
        assertEquals(0.00183026578281198, Distributions.oneSampleTTestPValue(11.0, a), 1e-10);
        assertEquals(0.0136980042117047, Distributions.welchTTestPValue(a, b), 1e-10);

        double[] c = {5.1, 5.4, 4.9, 5.6, 5.2, 5.0, 5.3, 5.5};
        double[] d = {4.8, 5.1, 4.7, 5.0, 4.9, 4.6, 5.2, 4.9};
        assertEquals(0.000829680824624412, Distributions.pairedTTestPValue(c, d), 1e-10);
    }

    @Test
    public void extremeSeparationKeepsRepresentablePValue() {
        // Regression test: computing the p-value as 2 * (1 - tCdf(|t|))
        // cancels to exactly 0.0 for strongly separated samples. Commons
        // Math 3.6.1 returns 3.30566e-24 for this one-sample case; the
        // lower-tail computation must stay in that range, not collapse.
        double[] s = new double[10];
        for (int i = 0; i < 10; i++) {
            s[i] = 1000 + i;
        }
        double p = Distributions.oneSampleTTestPValue(0.0, s);
        assertEquals(3.30566e-24, p, 3.30566e-26);
    }

    @Test
    public void pearsonMatchesReference() {
        double[] rx = {1, 2, 2, 4, 5, 6, 6, 8};
        double[] ry = {2, 1, 3, 3, 5, 4, 6, 7};
        assertEquals(0.902744761327769, Distributions.pearsonCorrelation(rx, ry), 1e-12);
    }
}
