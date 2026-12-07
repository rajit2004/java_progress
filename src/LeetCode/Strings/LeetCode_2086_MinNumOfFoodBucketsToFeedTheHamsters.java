package LeetCode.Strings;

public class LeetCode_2086_MinNumOfFoodBucketsToFeedTheHamsters {

    public static void main(String[] args) {
        System.out.println(minimumBucketsGreedy("H..H") + " " + minimumBucketsDp("H..H"));
        System.out.println(minimumBucketsGreedy(".H.H.") + " " + minimumBucketsDp(".H.H."));
        System.out.println(minimumBucketsGreedy("HH") + " " + minimumBucketsDp("HH"));
    }

    /* Approach 1: Greedy scan, place the bucket to the right when possible
       Walk the string left to right. For every hamster 'H' at index i:
         - if a bucket could go at i+1 ('.' on the right), place it there and
           skip i + 2 (both i and i+2 hamsters, if any, can be served by it);
         - else if a bucket could go at i-1 ('.' on the left), place it there
           and continue (the next index is not skipped because the bucket is
           behind us and cannot help any future hamster);
         - else no legal placement exists -> return -1.
       Placing the bucket to the right whenever possible is optimal because
       it can also serve the hamster at i+2 for free, so it never costs more
       than placing on the left.
       Example: "H..H"
                i=0: '.' at 1 -> place, skip to 2; i=3: '.' at 2 already used
                by the same bucket? no — i=3 looks at i+1 (out of bounds),
                then i-1 (index 2, '.'), places a bucket there -> answer 2.
                ".H.H." -> i=1: '.' at 2 -> ans 1, skip to 3; i=3: '.' at 2
                already used, but i-1 = 2 as well, and the bucket at 2 serves
                i=3 -> answer 1.
    */
    static int minimumBucketsGreedy(String hamsters) {
        int n = hamsters.length();
        int ans = 0;

        for (int i = 0; i < n; i++) {
            if (hamsters.charAt(i) == 'H') {
                if (i + 1 < n && hamsters.charAt(i + 1) == '.') {
                    ans++;
                    i += 2;
                } else if (i - 1 >= 0 && hamsters.charAt(i - 1) == '.') {
                    ans++;
                } else {
                    return -1;
                }
            }
        }

        return ans;
    }

    /* Approach 2: Backward DP over (index, bucket at i-1?)
       dp[i][prev] = minimum buckets needed to feed hamsters from index i to
       the end, given whether a bucket was placed at i-1 (prev = 0/1).
       Base: dp[n][0] = dp[n][1] = 0 (no characters left, no cost).
       Recurrence (process i from n-1 down to 0):
         - s[i] == '.'  -> the bucket at i-1 (if any) does not matter, so we
                           can either not place a bucket at i, or place one
                           at i (costing 1) — take the min.
         - s[i] == 'H' and prev == 1 -> hamster already fed by the bucket at
                           i-1, move on with no extra cost.
         - s[i] == 'H' and prev == 0 -> must place a bucket at i+1; this
                           requires s[i+1] == '.', and the bucket then also
                           feeds the hamster at i+2 (if any), so we jump
                           straight to i+2 with prev = 1.
       Answer is dp[0][0], or -1 if it stays INF.
       Example: "H..H" -> 2, ".H.H." -> 1, "HH" -> -1.
    */
    static int minimumBucketsDp(String hamsters) {
        int n = hamsters.length();
        final int INF = 1_000_000;

        int[][] dp = new int[n + 1][2];
        for (int[] row : dp) java.util.Arrays.fill(row, INF);

        dp[n][0] = dp[n][1] = 0;

        for (int i = n - 1; i >= 0; i--) {
            for (int prev = 0; prev <= 1; prev++) {
                if (hamsters.charAt(i) == '.') {
                    dp[i][prev] = Math.min(dp[i + 1][0], 1 + dp[i + 1][1]);
                } else if (prev == 1) {
                    dp[i][prev] = dp[i + 1][0];
                } else if (i + 1 < n && hamsters.charAt(i + 1) == '.') {
                    dp[i][prev] = 1 + dp[i + 2][1];
                }
            }
        }

        return dp[0][0] >= INF ? -1 : dp[0][0];
    }
}

/* Complexity Analysis
   Let n = hamsters.length().

   Approach 1: Greedy scan (recommended)
     Time : O(n)  - one left-to-right pass; the i += 2 skip only shortens the
            scan and never revisits an index.
     Space: O(1)  - only a counter and the loop index.
     Key Observation: whenever a hamster has a '.' on its right, putting the
            bucket there never costs more than putting it on the left, and it
            can additionally serve the hamster at i+2 for free; so greedy
            placement to the right is optimal, and any 'H' with '.' on
            neither side is unsolvable.

   Approach 2: Backward DP over (index, bucket at i-1?)
     Time : O(n)  - n * 2 states, each with O(1) transitions.
     Space: O(n)  - dp table of size (n + 1) x 2.
     Key Observation: a hamster only ever needs to know whether the cell to
            its immediate left already has a bucket, so a two-state DP per
            position captures the whole problem; the transition on '.' also
            allows placing the bucket anywhere, which reproduces the greedy
            choice as the only viable case when the hamster has no bucket on
            its left.
*/

