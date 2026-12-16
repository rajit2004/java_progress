class Solution {

    public int longestSubarray(int[] nums) {
        int n = nums.length;
        int ans = 1,
            pre = 0;
        int l = 0;
        while (l < n) {
            int r = l;
            while (r + 1 < n && nums[r] <= nums[r + 1]) {
                r++;
            }
            int length = r - l + 1;
            ans = Math.max(ans, Math.min(n, length + 1));
            if (
                l > 0 &&
                (pre == 1 ||
                    length == 1 ||
                    nums[l - 2] <= nums[l] ||
                    nums[l - 1] <= nums[l + 1])
            ) {
                ans = Math.max(ans, pre + length);
            }
            pre = length;
            l = r + 1;
        }
        return ans;
    }
}
