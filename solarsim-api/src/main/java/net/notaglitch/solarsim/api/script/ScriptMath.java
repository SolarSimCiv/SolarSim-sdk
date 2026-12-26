package net.notaglitch.solarsim.api.script;

/**
 * Mathematics that gives the same bits everywhere. The platforms' own sin, exp and log differ in the last digits, so
 * these are worked out here from adding, multiplying and dividing alone (the method and constants of fdlibm).
 */
final class ScriptMath {
    private ScriptMath() {}

    static final double PI = 3.141592653589793, HALF_PI = 1.5707963267948966;
    private static final double LN2_HI = 6.93147180369123816490e-01, LN2_LO = 1.90821492927058770002e-10;

    private static double power2(int k) { return Double.longBitsToDouble((long) (k + 1023) << 52); }

    static double exp(double x) {
        if (x > 709.7) throw new ScriptException("exp() of " + ScriptText.number(x) + " is too large");
        if (x < -700) return 0;
        double k = Math.floor(x / 0.6931471805599453 + 0.5);
        double hi = x - k * LN2_HI, lo = k * LN2_LO, r = hi - lo, t = r * r;
        double c = r - t * (1.66666666666666019037e-01 + t * (-2.77777777770155933842e-03 + t * (6.61375632143793436117e-05
                + t * (-1.65339022054652515390e-06 + t * 4.13813679705723846039e-08))));
        double y = 1 - ((lo - (r * c) / (2 - c)) - hi);
        int n = (int) k;
        return n > 1000 ? y * power2(1000) * power2(n - 1000) : y * power2(n);
    }

    static double log(double x) {
        if (!(x > 0)) throw new ScriptException("log() needs a number above 0");
        int k = 0;
        if (x < 2.2250738585072014E-308) {
            x *= 18014398509481984.0;
            k = -54;
        }
        long bits = Double.doubleToLongBits(x);
        k += (int) (bits >>> 52) - 1023;
        double m = Double.longBitsToDouble(bits & 0xFFFFFFFFFFFFFL | 0x3FF0000000000000L);
        if (m > 1.4142135623730951) {
            m = m / 2;
            k++;
        }
        double f = m - 1, s = f / (2 + f), z = s * s, w = z * z;
        double a = w * (3.999999999940941908e-01 + w * (2.222219843214978396e-01 + w * 1.531383769920937332e-01));
        double b = z * (6.666666666666735130e-01 + w * (2.857142874366239149e-01 + w * (1.818357216161805012e-01 + w * 1.479819860511658591e-01)));
        double h = 0.5 * f * f;
        return k * LN2_HI - ((h - (s * (h + (a + b)) + k * LN2_LO)) - f);
    }

    static double pow(double x, double y) {
        if (y == Math.floor(y) && Math.abs(y) <= 1024) {
            double out = 1, b = x;
            for (int n = (int) Math.abs(y); n > 0; n >>= 1) {
                if ((n & 1) != 0) out *= b;
                b *= b;
            }
            return y < 0 ? 1 / out : out;
        }
        if (x == 0 && y > 0) return 0;
        if (!(x > 0)) throw new ScriptException("pow() of a number below 0 needs a whole power");
        return exp(y * log(x));
    }

    private static double sinPart(double x) {
        double z = x * x;
        return x + x * z * (-1.66666666666666324348e-01 + z * (8.33333333332248946124e-03 + z * (-1.98412698298579493134e-04
                + z * (2.75573137070700676789e-06 + z * (-2.50507602534068634195e-08 + z * 1.58969099521155010221e-10)))));
    }

    private static double cosPart(double x) {
        double z = x * x;
        return 1 - (0.5 * z - z * z * (4.16666666666666019037e-02 + z * (-1.38888888888741095749e-03 + z * (2.48015872894767294178e-05
                + z * (-2.75573143513906633035e-07 + z * (2.08757232129817482790e-09 + z * -1.13596475577881948265e-11))))));
    }

    /** @param quarter 0 for the sine, 1 for the cosine */
    static double sin(double x, int quarter) {
        if (Math.abs(x) > 1e6) throw new ScriptException("Angles go up to 1000000");
        double k = Math.floor(x / HALF_PI + 0.5);
        double r = ((x - k * 1.57079632673412561417e+00) - k * 6.07710050630396597660e-11) - k * 2.02226624879595063154e-21;
        int q = (int) ((long) k + quarter & 3);
        double v = (q & 1) == 0 ? sinPart(r) : cosPart(r);
        return q >= 2 ? -v : v;
    }

    private static double atan(double x) {
        if (x < 0) return -atan(-x);
        if (x > 1) return HALF_PI - atan(1 / x);
        if (x > 0.4142135623730951) return PI / 4 + atanPart((x - 1) / (x + 1));
        return atanPart(x);
    }

    private static double atanPart(double x) {
        double z = x * x;
        double s = z * (3.33333333333329318027e-01 + z * (-1.99999999998764832476e-01 + z * (1.42857142725034663711e-01 + z * (-1.11111104054623557880e-01
                + z * (9.09088713343650656196e-02 + z * (-7.69187620504482999495e-02 + z * (6.66107313738753120669e-02 + z * (-5.83357013379057348645e-02
                + z * (4.97687799461593236017e-02 + z * (-3.65315727442169155270e-02 + z * 1.62858201153657823623e-02))))))))));
        return x - x * s;
    }

    static double atan2(double y, double x) {
        if (x == 0) return y > 0 ? HALF_PI : y < 0 ? -HALF_PI : 0;
        double a = atan(y / x);
        return x > 0 ? a : y >= 0 ? a + PI : a - PI;
    }
}
