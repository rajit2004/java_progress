package LeetCode.Maths;

public class LeetCode_1201_UglyNumber_III {

    public static void main(String[] args) {
        System.out.println(nthUglyNumberLinear(3, 2, 3, 5) + " " + nthUglyNumberBinarySearch(3, 2, 3, 5));
        System.out.println(nthUglyNumberLinear(4, 2, 3, 4) + " " + nthUglyNumberBinarySearch(4, 2, 3, 4));
        System.out.println(nthUglyNumberLinear(5, 2, 11, 13) + " " + nthUglyNumberBinarySearch(5, 2, 11, 13));
    }

    /* Approach 1: Linear scan -- count divisible numbers one by one
       Walk x = 1, 2, 3, ... and count how many values are divisible by a,
       b, or c using the same inclusion-exclusion formula as Approach 2.
       Return the first x whose count reaches n. Correct but O(answer)
       iterations, which can be huge for large n.
       Example: n = 3, a = 2, b = 3, c = 5
                x = 1 -> count 0
                x = 2 -> count 1
                x = 3 -> count 2
                x = 4 -> count 3 -> answer 4.
    */
    static int nthUglyNumberLinear(int n, int a, int b, int c) {
        long x = 1;
        while (countUgly(x, a, b, c) < n) x++;
        return (int) x;
    }

    /* Approach 2: Binary search + inclusion-exclusion (optimal)
       Let count(x) = # integers in [1, x] divisible by a, b, or c. Using
       inclusion-exclusion:
         count(x) = x/a + x/b + x/c
                  - x/lcm(a,b) - x/lcm(a,c) - x/lcm(b,c)
                  + x/lcm(a,b,c)
       count(x) is monotone non-decreasing in x, so we binary-search the
       smallest x with count(x) >= n over [1, 2e9].
       Example: n = 3, a = 2, b = 3, c = 5 -> answer 4 (same as Approach 1).
    */
    static int nthUglyNumberBinarySearch(int n, int a, int b, int c) {
        long ab  = lcm(a, b);
        long ac  = lcm(a, c);
        long bc  = lcm(b, c);
        long abc = lcm(ab, c);

        long lo = 1, hi = 2_000_000_000L;

        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;

            long count = mid / a + mid / b + mid / c
                    - mid / ab - mid / ac - mid / bc
                    + mid / abc;

            if (count >= n) hi = mid;
            else            lo = mid + 1;
        }

        return (int) lo;
    }

    // Count of integers in [1, x] divisible by a, b, or c.
    static long countUgly(long x, long a, long b, long c) {
        long ab  = lcm(a, b);
        long ac  = lcm(a, c);
        long bc  = lcm(b, c);
        long abc = lcm(ab, c);

        return x / a + x / b + x / c
                - x / ab - x / ac - x / bc
                + x / abc;
    }

    static long lcm(long x, long y) {
        return (x / gcd(x, y)) * y;
    }

    static long gcd(long x, long y) {
        while (y != 0) {
            long t = x % y;
            x = y;
            y = t;
        }
        return x;
    }
}

/* Complexity Analysis
   Let V = upper bound on the answer (2e9 in the binary search),
   and G = log(min(a, b, c)) = cost of a gcd call.

   Approach 1: Linear scan
     Time : O(answer * G)  - one inclusion-exclusion count per candidate x,
            each needing 4 lcm calls (each O(G)).
     Space: O(1)           - a handful of longs.
     Key Observation: count(x) is monotone non-decreasing in x, so scanning
            x upward and stopping at the first x with count(x) >= n is
            correct; only practical for very small answers.

   Approach 2: Binary search + inclusion-exclusion (recommended)
     Time : O(log V * G)   - one O(log V) binary search; each step is one
            inclusion-exclusion count with four lcm calls.
     Space: O(1)           - a fixed set of longs for the pairwise and
            triple lcms, plus two pointers.
     Key Observation: count(x) is monotone, so binary search finds the
            smallest x whose count reaches n; inclusion-exclusion over the
            three divisors gives count(x) in constant time.
*/

