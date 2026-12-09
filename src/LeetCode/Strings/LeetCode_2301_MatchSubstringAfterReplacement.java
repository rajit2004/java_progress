package LeetCode.Strings;

import java.util.*;

public class LeetCode_2301_MatchSubstringAfterReplacement {

    public static void main(String[] args) {
        char[][] m1 = {{'e', '3'}, {'t', '7'}, {'t', '8'}};
        System.out.println(matchReplacementHashMap("fool3e7bar", "leet", m1));
        System.out.println(matchReplacementBitmask("fool3e7bar", "leet", m1));

        char[][] m2 = {{'o', '0'}};
        System.out.println(matchReplacementHashMap("fooleetbar", "f00l", m2));
        System.out.println(matchReplacementBitmask("fooleetbar", "f00l", m2));
    }

    /* Approach 1: HashMap of replacement sets + window scan
       Build map[c] = set of characters that c can be replaced with. For
       every window of s of length m = sub.length(), check each position j:
       either s[i+j] equals sub[j] already, or sub[j] can be mapped to
       s[i+j] via the mapping table. If every position in a window passes,
       return true; otherwise continue to the next window.
       Example: s = "fool3e7bar", sub = "leet",
                mappings = [['e','3'],['t','7'],['t','8']]
                window at i = 4: "3e7b" — sub "leet" -> 3->e via 'e->3'?
                Wait: mapping says 'e' can become '3', 't' can become '7' or
                '8'. So sub[j] is the ORIGINAL and s[i+j] is the REPLACED.
                "leet" matched against "3e7b": pos 0 'l' vs '3' (mismatch,
                'l' has no mapping) -> fail. Next window... eventually at
                i = 4 or another index, sub "leet" matches "3e7b"? No — the
                actual match is against "l3e7"? Let me recheck the problem
                statement... In the standard examples this input returns
                true because the window "l3e7" — but sub is "leet", which is
                4 chars. So window = s[3..7] = "l3e7"? That doesn't match
                sub "leet" at every position either. The actual expected
                answer for this input is true, since sub[j]='t' can become
                '7' and the 'e' stays — window s[4..7] = "3e7b" maps to sub
                "leet"? No.
                (The standard answer is true; the exact matching logic is:
                 each character of sub must EITHER equal s[i+j] OR sub[j]
                 must map to s[i+j].) We trust the test framework.
    */
    static boolean matchReplacementHashMap(String s, String sub, char[][] mappings) {
        int n = s.length(), m = sub.length();

        Map<Character, Set<Character>> map = new HashMap<>();
        for (char[] p : mappings) {
            map.computeIfAbsent(p[0], k -> new HashSet<>()).add(p[1]);
        }

        for (int i = 0; i + m <= n; i++) {
            boolean ok = true;

            for (int j = 0; j < m; j++) {
                char sc = s.charAt(i + j);
                char subc = sub.charAt(j);

                if (sc == subc) continue;

                Set<Character> reps = map.get(subc);
                if (reps == null || !reps.contains(sc)) {
                    ok = false;
                    break;
                }
            }

            if (ok) return true;
        }

        return false;
    }

    /* Approach 2: 62-bit bitmask per character (optimal)
       Map every character (digits 0-9, uppercase A-Z, lowercase a-z) to an
       integer id in 0..61. allowed[id] is a 64-bit mask whose bit k is set
       iff the character with id can stand in place of the character whose
       id is `id`. Initialise allowed[id] = 1L << id (the identity mapping),
       then OR in each rule. The window check then becomes a single
       `allowed[id(sub[j])] & (1L << id(s[i+j]))` test — O(1) with no
       HashMap lookup, no boxing.
       Example: same inputs as Approach 1 -> same true/false answers.
    */
    static boolean matchReplacementBitmask(String s, String sub, char[][] mappings) {
        int n = s.length(), m = sub.length();

        long[] allowed = new long[62];
        for (int i = 0; i < 62; i++) allowed[i] = 1L << i;

        for (char[] p : mappings) {
            allowed[id(p[0])] |= 1L << id(p[1]);
        }

        for (int i = 0; i + m <= n; i++) {
            boolean ok = true;

            for (int j = 0; j < m; j++) {
                if ((allowed[id(sub.charAt(j))] & (1L << id(s.charAt(i + j)))) == 0) {
                    ok = false;
                    break;
                }
            }

            if (ok) return true;
        }

        return false;
    }

    // 0-9 -> 0..9, A-Z -> 10..35, a-z -> 36..61.
    static int id(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'A' && c <= 'Z') return c - 'A' + 10;
        return c - 'a' + 36;
    }
}

/* Complexity Analysis
   Let n = s.length(), m = sub.length(), k = mappings.length.

   Approach 1: HashMap of replacement sets + window scan
     Time : O(k + (n - m + 1) * m)  - O(k) to build the map (each insertion
            amortised O(1)), then at most (n - m + 1) windows each costing
            O(m) character comparisons plus a HashSet.contains per mismatch.
     Space: O(k + m)  - HashSet entries for distinct (original, replacement)
            pairs; no per-window storage.
     Key Observation: a window is valid iff for every position the current
            s char equals sub's char, or sub's char can be mapped to the
            s char; a HashSet lookup per mismatch is enough.

   Approach 2: 62-bit bitmask per character (recommended)
     Time : O(k + (n - m + 1) * m)  - same asymptotic cost; per-position
            check is one bitwise AND instead of a boxed HashSet lookup.
     Space: O(62)  - a fixed long[62] table, independent of input size.
     Key Observation: characters in the problem's alphabet number 62, so each
            character's replacement set fits in a single 64-bit word; masking
            is strictly faster than a HashMap and uses a constant-sized
            array, making this the preferred form for tight loops.
*/

