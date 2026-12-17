class Solution {

    public int longestArithmetic(int[] nums) {
        int n = nums.length;

        // pre[i]: the longest arithmetic subarray ending at nums[i]
        // Store the length and common difference, respectively
        int[][] pre = new int[n][2];

        pre[0][0] = 1;

        int ans = 1;

        for (int i = 1; i < n; i++) {
            int d = nums[i] - nums[i - 1];

            if (i > 1 && pre[i - 1][1] == d) {
                pre[i][0] = pre[i - 1][0] + 1;
            } else {
                pre[i][0] = 2;
            }

            pre[i][1] = d;
            ans = Math.max(ans, pre[i][0]);
        }

        // The entire array is already an arithmetic subarray
        if (ans == n) {
            return n;
        }

        // Modify an element adjacent to the longest arithmetic subarray;
        // this always increases its length by 1
        ans++;

        // suf[i]: the longest arithmetic subarray starting at nums[i]
        int[][] suf = new int[n][2];

        suf[n - 1][0] = 1;

        for (int i = n - 2; i >= 0; i--) {
            int d = nums[i + 1] - nums[i];

            if (i < n - 2 && suf[i + 1][1] == d) {
                suf[i][0] = suf[i + 1][0] + 1;
            } else {
                suf[i][0] = 2;
            }

            suf[i][1] = d;
        }

        // Enumerate the element to modify
        for (int i = 1; i < n - 1; i++) {
            int d = nums[i + 1] - nums[i - 1];

            // The modified element must be an integer
            if (d % 2 != 0) {
                continue;
            }

            int diff = d / 2;

            // Case 1: Append two elements to the left arithmetic subarray
            if (pre[i - 1][1] == diff) {
                ans = Math.max(ans, pre[i - 1][0] + 2);
            }

            // Case 2: Prepend two elements to the right arithmetic subarray
            if (suf[i + 1][1] == diff) {
                ans = Math.max(ans, suf[i + 1][0] + 2);
            }

            // Case 3: Connect the arithmetic subarrays on both sides
            if (pre[i - 1][1] == diff && suf[i + 1][1] == diff) {
                ans = Math.max(ans, pre[i - 1][0] + suf[i + 1][0] + 1);
            }
        }

        return ans;
    }
}
