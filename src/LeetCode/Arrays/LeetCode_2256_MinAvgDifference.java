package LeetCode.Arrays;

public class LeetCode_2256_MinAvgDifference {

    public static void main(String[] args) {
        int[] nums = {2, 5, 3, 9, 5, 3};
        System.out.println(minimumAverageDifferenceBrute(nums));
        System.out.println(minimumAverageDifferencePrefix(nums));
        System.out.println(minimumAverageDifferenceRunning(nums));
    }

    /* Approach 1: Brute force -- recompute both sums per split
       For each split index i, compute sum(nums[0..i]) and sum(nums[i+1..n-1])
       from scratch, form the two integer averages, and track the split with
       the smallest absolute difference. The last index uses divisor 1 on the
       right so the right average is 0 instead of a divide-by-zero.
       Example: nums = [2,5,3,9,5,3] -> best split at i = 3 (diffs 3,2,2,0,1,4).
    */
    static int minimumAverageDifferenceBrute(int[] nums) {
        int n = nums.length;
        int ans = 0;
        long best = Long.MAX_VALUE;

        for (int i = 0; i < n; i++) {
            long leftSum = 0, rightSum = 0;
            for (int j = 0; j <= i; j++)  leftSum  += nums[j];
            for (int j = i + 1; j < n; j++) rightSum += nums[j];

            long leftAvg  = leftSum / (i + 1);
            long rightAvg = (i + 1 == n) ? 0 : rightSum / (n - i - 1);
            long diff = Math.abs(leftAvg - rightAvg);

            if (diff < best) {
                best = diff;
                ans = i;
            }
        }

        return ans;
    }

    /* Approach 2: Prefix-sum array
       Precompute prefix[k] = sum(nums[0..k-1]). The left sum at split i is
       prefix[i+1] and the right sum is prefix[n] - prefix[i+1], so each split
       is O(1). Same average/difference logic and tie-breaking (leftmost wins
       because we use strict `<`).
       Example: nums = [2,5,3,9,5,3] -> answer 3 (same as Approach 1).
    */
    static int minimumAverageDifferencePrefix(int[] nums) {
        int n = nums.length;
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) prefix[i + 1] = prefix[i] + nums[i];

        long best = Long.MAX_VALUE;
        int ans = 0;

        for (int i = 0; i < n; i++) {
            long leftSum  = prefix[i + 1];
            long rightSum = prefix[n] - leftSum;

            long leftAvg  = leftSum / (i + 1);
            long rightAvg = (i + 1 == n) ? 0 : rightSum / (n - i - 1);

            long diff = Math.abs(leftAvg - rightAvg);
            if (diff < best) {
                best = diff;
                ans = i;
            }
        }

        return ans;
    }

    /* Approach 3: Running left sum (optimal)
       Compute total once. Then sweep i left to right, maintaining
       left = sum(nums[0..i]); right = total - left. Each step is O(1) and
       there is no extra array. `Math.max(n - i - 1, 1)` folds the last-index
       divide-by-zero guard into the divisor.
       Example: nums = [2,5,3,9,5,3] -> answer 3 (same as Approaches 1 and 2).
    */
    static int minimumAverageDifferenceRunning(int[] nums) {
        int n = nums.length;
        int ans = 0;

        long total = 0, left = 0, best = Long.MAX_VALUE;
        for (int x : nums) total += x;

        for (int i = 0; i < n; i++) {
            left += nums[i];
            long diff = Math.abs(
                    left / (i + 1)
                            - (total - left) / Math.max(n - i - 1, 1)
            );

            if (diff < best) {
                best = diff;
                ans = i;
            }
        }

        return ans;
    }
}

/* Complexity Analysis
   Let n = nums.length.

   Approach 1: Brute force -- recompute both sums per split
     Time : O(n^2)  - O(n) recompute per split, n splits.
     Space: O(1)    - only two running sums plus the best/ans trackers.
     Key Observation: the two averages are pure functions of prefix sums, so
            recomputing them from scratch is correct but redundant across i.

   Approach 2: Prefix-sum array
     Time : O(n)  - one O(n) build, then O(1) per split.
     Space: O(n)  - prefix array of length n + 1.
     Key Observation: with prefix[] precomputed, both half sums are index
            differences, so each split's difference is a constant-time
            computation; the strict `<` preserves the leftmost tie-break.

   Approach 3: Running left sum (recommended)
     Time : O(n)  - one pass to compute total, one pass for the sweep.
     Space: O(1)  - only total/left/best/ans.
     Key Observation: at step i, right = total - left, so a single running
            left sum replaces the whole prefix array; folding the last-index
            guard into `Math.max(n - i - 1, 1)` keeps the right average at 0
            without a branch.
*/

