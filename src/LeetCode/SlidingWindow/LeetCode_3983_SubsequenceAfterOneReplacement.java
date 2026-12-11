package LeetCode.SlidingWindow;

public class LeetCode_3983_SubsequenceAfterOneReplacement {

    public static void main(String[] args) {
        System.out.println(canMakeSubsequenceTwoPointer("abc", "abd") + " " + canMakeSubsequenceTwoState("abc", "abd"));
        System.out.println(canMakeSubsequenceTwoPointer("abc", "xyz") + " " + canMakeSubsequenceTwoState("abc", "xyz"));
    }

    /* Approach 1: Two-pointer with staggered match progress
       Walk every character of s and maintain two independent pointers over
       t: `a` is the farthest position reachable using only exact matches,
       and `b` is the farthest position reachable when the single allowed
       replacement has been used. For each s[i] = ch:
         - advance `b` to the next position in t that equals ch (this is the
           "used replacement" track, since it may consume a replacement to
           match ch);
         - advance `a` to the next position in t that equals ch (pure exact
           match track);
         - if `b` reaches the end of t, no further character of s can fit,
           so return false.
       Return true if every character of s was matched by one of the tracks.
       Example: s = "abc", t = "abd" -> 'a','b' exact, 'c' skipped by a but
                matched by b via the replacement 'c' -> 'd' -> true.
    */
    static boolean canMakeSubsequenceTwoPointer(String s, String t) {
        int n = s.length(), m = t.length();
        if (n > m) return false;

        int a = -1;
        int b = -1;

        for (int i = 0; i < n; i++) {
            char ch = s.charAt(i);

            // advance the "replacement used" pointer
            while (b + 1 < m && t.charAt(b + 1) != ch) b++;
            b = Math.min(a + 1, b + 1);

            // advance the "exact match only" pointer
            while (a + 1 < m && t.charAt(a + 1) != ch) a++;
            a++;

            if (b >= m) return false;
        }

        return true;
    }

    /* Approach 2: Two-state greedy (optimal)
       Scan t once. Maintain two counters:
         a = how many characters of s have been matched with zero
             replacements used so far;
         b = how many characters of s have been matched with at most one
             replacement used so far.
       For each t[i] = ch:
         - Advance b: if ch equals s[b], extend the "≤ 1 replacement"
           track by 1; otherwise keep b (a replacement could be used here).
           Always keep b at least a + 1, since using the replacement on this
           character is always an option.
         - Advance a independently: if ch equals s[a], the zero-replacement
           track grows by 1.
       Return true iff b >= n, meaning all of s was matched with at most one
       replacement.
       Example: s = "abc", t = "xyz" -> after scanning t, b < 3 -> false
                (three replacements would be needed).
    */
    static boolean canMakeSubsequenceTwoState(String s, String t) {
        int n = s.length(), m = t.length();
        if (n > m) return false;

        int a = 0;  // matched length with 0 replacements
        int b = 0;  // matched length with at most 1 replacement

        for (int i = 0; i < m; i++) {
            char ch = t.charAt(i);

            b = Math.max(a + 1, (b < n && ch == s.charAt(b)) ? b + 1 : b);

            if (a < n && ch == s.charAt(a)) a++;
        }

        return b >= n;
    }
}

/* Complexity Analysis
   Let n = s.length(), m = t.length().

   Approach 1: Two-pointer with staggered match progress
     Time : O(n + m)  - each pointer only moves forward; the total work is
            bounded by the sum of forward moves across all n iterations.
     Space: O(1)      - two integer pointers plus the loop index.
     Key Observation: the two tracks (with / without the replacement) can be
            advanced independently through t in a single fused scan, since
            each track only ever moves right.

   Approach 2: Two-state greedy (recommended)
     Time : O(m)  - single pass over t, constant work per character.
     Space: O(1)  - two counters plus loop index.
     Key Observation: the problem decomposes into "match s greedily with 0
            replacements" and "match s greedily with ≤ 1 replacement"; the
            ≤ 1 replacement counter is just max of the 0-replacement counter
            advanced by one (using the replacement on this char) or matching
            exactly. All of s is matched iff the ≤ 1 replacement counter
            reaches n.
*/

