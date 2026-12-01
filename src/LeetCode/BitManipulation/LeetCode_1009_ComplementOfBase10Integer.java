package LeetCode.BitManipulation;

public class LeetCode_1009_ComplementOfBase10Integer {

    public static void main(String[] args) {
        System.out.println(bitwiseComplementBitByBit(5) + " " + bitwiseComplementMask(5));
        System.out.println(bitwiseComplementBitByBit(7) + " " + bitwiseComplementMask(7));
        System.out.println(bitwiseComplementBitByBit(0) + " " + bitwiseComplementMask(0));
    }

    /* Approach 1: Extract bits one by one and rebuild the complement
       While n > 0, take the lowest bit n % 2; the complement of that bit is
       (bit == 0 ? 1 : 0). Place it at the current power-of-two factor, then
       shift n right and double the factor. n = 0 is special-cased to 1
       because its binary representation is "0" and its complement is "1".
       Example: n = 5 (101) -> 0,1,0 at positions 0,1,2 -> 010 = 2.
    */
    static int bitwiseComplementBitByBit(int n) {
        if (n == 0) return 1;

        int res = 0;
        int fac = 1;

        while (n != 0) {
            res += fac * (n % 2 == 0 ? 1 : 0);
            fac *= 2;
            n /= 2;
        }

        return res;
    }

    /* Approach 2: XOR with a mask of all ones (optimal)
       If the highest set bit of n is at position h, the bit-length of n is
       h+1. Build mask = (1 << (h+1)) - 1 — a number whose low h+1 bits are
       all 1. XOR with n flips every bit of n within that range, which is
       exactly the bitwise complement (no leading zero issue, since we stop
       at the top set bit). n = 0 is special-cased to 1.
       Example: n = 5 (101) -> mask = 7 (111) -> 5 ^ 7 = 2 (010).
    */
    static int bitwiseComplementMask(int n) {
        if (n == 0) return 1;

        int mask = (1 << (32 - Integer.numberOfLeadingZeros(n))) - 1;
        return n ^ mask;
    }
}

/* Complexity Analysis
   Let b = number of bits in n (≤ 30 under the problem's constraints).

   Approach 1: Extract bits one by one and rebuild the complement
     Time : O(b)  - one iteration per bit of n.
     Space: O(1)  - two integers (res, fac).
     Key Observation: complementing bit-by-bit is trivially correct as long
            as we build the answer at the same positions as the source bits;
            n = 0 collapses to 1 because "0" -> "1".

   Approach 2: XOR with a mask of all ones (recommended)
     Time : O(1)  - Integer.numberOfLeadingZeros is a single instruction,
            and the rest is one shift, one subtract, one XOR.
     Space: O(1)  - three integers.
     Key Observation: bitwise complement of an integer (ignoring leading
            zeros) is exactly n XOR ((1 << bitLength) - 1); the bit length is
            captured by 32 - numberOfLeadingZeros(n).
*/

