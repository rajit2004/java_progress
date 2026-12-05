package LeetCode.Strings;

import java.util.*;

public class LeetCode_3561_ResultingStringAfterAdjacentRemovals {

    public static void main(String[] args) {
        String s = "zadb";
        System.out.println(resultingStringStringBuilder(s) + " " + resultingStringDeque(s) + " " + resultingStringBrute(s));
    }

    /* Approach 1: StringBuilder as a stack (optimal)
       Process s left to right, keeping a StringBuilder that acts as a stack.
       For each incoming char c, compare it with the current top:
         - if |top - c| == 1  (consecutive letters)  -> pop
         - if |top - c| == 25 (the 'a'/'z' wrap)     -> pop
         - in both cases, skip pushing c as well (both characters are gone)
       Otherwise push c. The StringBuilder's contents at the end is the
       resulting string.
       Example: s = "zadb"
                'z' -> ["z"]
                'a' -> |z-a| = 25 -> pop, stack = []
                'd' -> ["d"]
                'b' -> |d-b| = 2 -> push, stack = ["d","b"] -> "db".
    */
    static String resultingStringStringBuilder(String s) {
        StringBuilder st = new StringBuilder();

        for (char c : s.toCharArray()) {
            if (st.length() > 0) {
                int d = Math.abs(st.charAt(st.length() - 1) - c);
                if (d == 1 || d == 25) {
                    st.deleteCharAt(st.length() - 1);
                    continue;
                }
            }
            st.append(c);
        }

        return st.toString();
    }

    /* Approach 2: Explicit Deque as a stack
       Same idea as Approach 1 but using an ArrayDeque<Character>. Push to
       the tail, peek at the tail, pop from the tail — so the deque's tail
       acts exactly like the StringBuilder's last character. At the end,
       iterate the deque front-to-back to assemble the result string.
       Example: s = "zadb" -> "db" (same as Approach 1).
    */
    static String resultingStringDeque(String s) {
        Deque<Character> stack = new ArrayDeque<>();

        for (char c : s.toCharArray()) {
            if (!stack.isEmpty()) {
                int d = Math.abs(stack.peekLast() - c);
                if (d == 1 || d == 25) {
                    stack.pollLast();
                    continue;
                }
            }
            stack.addLast(c);
        }

        StringBuilder sb = new StringBuilder();
        for (char c : stack) sb.append(c);
        return sb.toString();
    }

    /* Approach 3: Brute force -- repeatedly scan and remove the first pair
       Keep the characters in an ArrayList. Walk left to right; when the
       current pair differs by 1 or 25, remove both and step `i` back by one
       (so the new left/right neighbours get compared). If a removal happens,
       keep going; otherwise advance i. Loop ends when no more removals are
       possible.
       Example: s = "abba"
                'a','b' -> |a-b|=1 -> remove -> "ba"
                'b','a' -> |b-a|=1 -> remove -> "" -> answer "".
    */
    static String resultingStringBrute(String s) {
        List<Character> list = new ArrayList<>();
        for (char c : s.toCharArray()) list.add(c);

        int i = 0;
        while (i < list.size() - 1) {
            int d = Math.abs(list.get(i) - list.get(i + 1));
            if (d == 1 || d == 25) {
                list.remove(i + 1);
                list.remove(i);
                if (i > 0) i--;
            } else {
                i++;
            }
        }

        StringBuilder sb = new StringBuilder();
        for (char c : list) sb.append(c);
        return sb.toString();
    }
}

/* Complexity Analysis
   Let n = s.length().

   Approach 1: StringBuilder as a stack (recommended)
     Time : O(n)  - each character is pushed at most once and popped at most
            once; deleteCharAt on the tail is O(1).
     Space: O(n)  - StringBuilder capacity grows to at most n.
     Key Observation: removals can be decided greedily left to right because
            the removal rule is confluent — the final string does not depend
            on the order in which removable adjacent pairs are eliminated,
            so a stack that resolves pairs as soon as they touch is correct.

   Approach 2: Explicit Deque as a stack
     Time : O(n)  - same push/pop pattern on an ArrayDeque; peekLast,
            pollLast, addLast are all amortised O(1).
     Space: O(n)  - deque holds at most n characters plus the result builder.
     Key Observation: identical algorithm to Approach 1, just with a more
            explicit stack abstraction; useful when the logic also needs to
            inspect the stack contents from the front (e.g. printing
            intermediate states).

   Approach 3: Brute force -- repeatedly scan and remove
     Time : O(n^2)  - each removal costs O(n) for list shifting; up to n/2
            removals happen, and the walk-back-by-one keeps the scan from
            rescanning untouched prefixes, but ArrayList element moves still
            dominate.
     Space: O(n)    - the ArrayList copy of the input.
     Key Observation: this is the most literal restatement of the problem —
            repeatedly eliminate any adjacent pair that is alphabetically
            adjacent or the 'a'/'z' wrap — and serves as an oracle to
            validate the linear stack-based approaches.
*/

