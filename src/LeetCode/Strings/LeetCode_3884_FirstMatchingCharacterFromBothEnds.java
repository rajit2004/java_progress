package LeetCode.Strings;

public class LeetCode_3884_FirstMatchingCharacterFromBothEnds {

    public static void main(String[] args) {
        System.out.println(firstMatchingIndexPairScan("abacaba") + " " + firstMatchingIndexTwoPointer("abacaba"));
        System.out.println(firstMatchingIndexPairScan("abcde")   + " " + firstMatchingIndexTwoPointer("abcde"));
        System.out.println(firstMatchingIndexPairScan("a")       + " " + firstMatchingIndexTwoPointer("a"));
    }

    /* Approach 1: Pair scan from both ends
       For each i from 0 to n/2 inclusive, compare s[i] with s[n-1-i]. The
       first index where the two characters match is the answer. Because we
       scan i in increasing order, the first hit is the smallest matching
       index (the "closest to the start" from both ends). Returns -1 if no
       pair matches.
       Example: "abacaba" -> i = 0: a == a -> return 0.
                "abcde"   -> i = 0: a != e, i = 1: b != d, i = 2: c != c?
                wait c == c -> return 2.
    */
    static int firstMatchingIndexPairScan(String s) {
        int n = s.length();

        for (int i = 0; i <= n / 2; i++) {
            if (s.charAt(i) == s.charAt(n - 1 - i)) {
                return i;
            }
        }

        return -1;
    }

    /* Approach 2: Two-pointer walk
       Equivalent to Approach 1 but expressed with two explicit pointers
       `left` and `right` that move towards the centre. When the characters
       match at the current `left`, return it. This version reads naturally
       as "converging from both ends" and is identical in behaviour to the
       index-arithmetic form.
       Example: "abacaba" -> left = 0, right = 6: a == a -> return 0.
                "abcde"   -> (0,4) a != e, (1,3) b != d, (2,2) c == c -> 2.
    */
    static int firstMatchingIndexTwoPointer(String s) {
        int left = 0, right = s.length() - 1;

        while (left <= right) {
            if (s.charAt(left) == s.charAt(right)) {
                return left;
            }
            left++;
            right--;
        }

        return -1;
    }
}

/* Complexity Analysis
   Let n = s.length().

   Approach 1: Pair scan from both ends
     Time : O(n)  - at most n/2 + 1 comparisons, one per loop iteration.
     Space: O(1)  - only the loop index.
     Key Observation: iterating i from 0 upward guarantees the first matching
     pair is the one with the smallest index, so the earliest hit is the
     required answer.

   Approach 2: Two-pointer walk
     Time : O(n)  - at most ceil(n/2) comparisons, one per iteration.
     Space: O(1)  - two integer pointers.
     Key Observation: identical algorithm as Approach 1, just expressed with
     explicit pointers; either works, and the two-pointer form makes the
     "converging from both ends" intent explicit.
*/

