class Solution {

    public long minimumCost(int[] nums, int[] cost, int k) {
        int n = nums.length;
        long[] s = new long[n + 1];
        long[] c = new long[n + 1];
        for (int i = 0; i < n; ++i) {
            s[i + 1] = s[i] + nums[i];
            c[i + 1] = c[i] + cost[i];
        }

        long[] f = new long[n + 1];
        Arrays.fill(f, Long.MAX_VALUE);
        f[0] = 0;
        for (int i = 1; i <= n; ++i) {
            for (int j = 0; j < i; ++j) {
                long val =
                    f[j] + s[i] * (c[i] - c[j]) + (long) k * (c[n] - c[j]);
                f[i] = Math.min(f[i], val);
            }
        }
        return f[n];
    }
}
