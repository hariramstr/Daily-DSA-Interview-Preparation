import java.util.*;

/*
 * Title: Maximum Stable Shelf Span After One Reorder
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * A warehouse stores products on a long shelf, where each position contains one product category
 * represented by an integer. A shelf segment is called stable if all products in that contiguous
 * segment belong to the same category.
 *
 * You are allowed to perform at most one reorder operation:
 * choose a single product from any index and move it to any other position in the array.
 * All elements between those positions shift by one to make room.
 *
 * After this optional operation, return the maximum possible length of a stable shelf segment.
 *
 * You may also choose not to move anything if the array is already optimal.
 * The moved product keeps its value; only its position changes.
 * The goal is to create the longest contiguous block of equal values after at most one such move.
 *
 * Constraints:
 * - 1 <= nums.length <= 200000
 * - 1 <= nums[i] <= 1000000000
 * - The answer must be computed in O(n) or O(n log n) time
 * - Extra space should be reasonable for interview settings
 *
 * Examples:
 * 1) nums = [2,2,3,2,2]
 *    Output: 4
 *    Explanation: Move the 3 to the end, producing [2,2,2,2,3]. The longest stable shelf segment has length 4.
 *
 * 2) nums = [1,4,1,1,4,1]
 *    Correct Output: 3
 *
 * Key Insight:
 * Since only one element can be moved, the best contiguous block for some value x can only arise from:
 * 1) keeping an existing run of x as-is,
 * 2) extending one run of x by moving one additional x next to it,
 * 3) merging two runs of x that are separated by exactly one non-x element by moving that separator away.
 *
 * Why only "gap size 1" can be merged:
 * A single move removes only one element from its original position. Therefore, only one separating
 * element can be eliminated. If two runs of the same value are separated by two or more elements,
 * one move cannot make them adjacent.
 *
 * Therefore, for each distinct value x:
 * - Let total[x] be the total number of occurrences of x in the whole array.
 * - Consider every run of x with length len:
 *     We can make a block of size min(total[x], len + 1),
 *     because if there exists another x elsewhere, we can move one such x next to this run.
 * - Consider every pair of consecutive runs of x separated by exactly one element:
 *     If their lengths are a and b, then after moving that one separator away,
 *     they become adjacent and form a+b.
 *     If there is at least one more x elsewhere, we can further extend to a+b+1.
 *     So the achievable size is min(total[x], a + b + 1).
 *
 * Taking the maximum over all values gives the answer.
 */

public class Solution {

    /**
     * Computes the maximum possible length of a contiguous segment containing the same value
     * after performing at most one move operation.
     *
     * The algorithm first compresses the array into runs:
     * each run stores a value and the length of its contiguous block.
     *
     * Then for each value:
     * - we know its total frequency in the whole array,
     * - we inspect each run of that value,
     * - and we inspect neighboring runs of the same value separated by exactly one element.
     *
     * @param nums the input array representing product categories on the shelf
     * @return the maximum achievable stable segment length after at most one reorder
     *
     * Time complexity: O(n)
     * - Building frequencies: O(n)
     * - Building runs: O(n)
     * - Scanning runs: O(number of runs) <= O(n)
     *
     * Space complexity: O(n)
     * - Frequency map and run arrays/maps together use linear extra space in the worst case
     */
    public int maximumStableShelfSpanAfterOneReorder(int[] nums) {
        int n = nums.length;

        // Edge case:
        // If there is only one element, the answer is trivially 1.
        if (n == 1) {
            return 1;
        }

        // Step 1:
        // Count total occurrences of each value in the entire array.
        //
        // Example:
        // nums = [2,2,3,2,2]
        // totalCount[2] = 4
        // totalCount[3] = 1
        Map<Integer, Integer> totalCount = new HashMap<>();
        for (int value : nums) {
            totalCount.put(value, totalCount.getOrDefault(value, 0) + 1);
        }

        // Step 2:
        // Compress the array into runs.
        //
        // A run is a maximal contiguous block of equal values.
        //
        // Example:
        // [2,2,3,2,2] becomes:
        // values  = [2,3,2]
        // lengths = [2,1,2]
        //
        // Example:
        // [1,4,1,1,4,1] becomes:
        // values  = [1,4,1,4,1]
        // lengths = [1,1,2,1,1]
        List<Integer> runValues = new ArrayList<>();
        List<Integer> runLengths = new ArrayList<>();

        int i = 0;
        while (i < n) {
            int value = nums[i];
            int j = i;
            while (j < n && nums[j] == value) {
                j++;
            }

            runValues.add(value);
            runLengths.add(j - i);

            i = j;
        }

        int runCount = runValues.size();
        int answer = 1;

        // Step 3:
        // For every run, consider using one move to extend that run by one more same-valued element.
        //
        // If a run has length len and total occurrences of that value are total,
        // then the best we can do with this single run is:
        // min(total, len + 1)
        //
        // Why?
        // - If there is another same value elsewhere, move one copy next to this run => len + 1
        // - But we can never exceed the total number of that value in the whole array
        //
        // This also naturally covers the "do nothing" case:
        // if total == len, then min(total, len + 1) = len
        for (int r = 0; r < runCount; r++) {
            int value = runValues.get(r);
            int len = runLengths.get(r);
            int total = totalCount.get(value);

            answer = Math.max(answer, Math.min(total, len + 1));
        }

        // Step 4:
        // Try merging two runs of the same value that are separated by exactly one element.
        //
        // Pattern in run-compressed form:
        // value X, then some run of length 1 with a different value, then value X again
        //
        // Example:
        // [2,2,3,2,2] => runs [2x2], [3x1], [2x2]
        // The middle run has length 1, so moving that single separator away merges the two 2-runs.
        // Combined size becomes 2 + 2 = 4.
        //
        // If there is yet another X elsewhere, we can also bring one extra X next to the merged block,
        // making it 2 + 2 + 1. But we still cannot exceed total occurrences of X.
        //
        // Therefore:
        // candidate = min(total[X], leftLen + rightLen + 1)
        //
        // If total[X] == leftLen + rightLen, then there is no extra X elsewhere,
        // and min(...) correctly becomes leftLen + rightLen.
        for (int r = 1; r + 1 < runCount; r++) {
            int middleLen = runLengths.get(r);

            // We can only remove exactly one separator element with one move.
            if (middleLen != 1) {
                continue;
            }

            int leftValue = runValues.get(r - 1);
            int rightValue = runValues.get(r + 1);

            // The two neighboring runs must contain the same value to be mergeable.
            if (leftValue != rightValue) {
                continue;
            }

            int leftLen = runLengths.get(r - 1);
            int rightLen = runLengths.get(r + 1);
            int total = totalCount.get(leftValue);

            int candidate = Math.min(total, leftLen + rightLen + 1);
            answer = Math.max(answer, candidate);
        }

        return answer;
    }

    /**
     * Convenience wrapper matching a short interview-style method name.
     *
     * @param nums the input array
     * @return the maximum achievable stable segment length after at most one move
     *
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int solve(int[] nums) {
        return maximumStableShelfSpanAfterOneReorder(nums);
    }

    /**
     * Demonstrates the solution on sample and additional test cases.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     *
     * Time complexity: O(total size of demonstrated inputs)
     * Space complexity: O(total size of demonstrated inputs) for the invoked method
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] nums1 = {2, 2, 3, 2, 2};
        int[] nums2 = {1, 4, 1, 1, 4, 1};
        int[] nums3 = {5};
        int[] nums4 = {7, 7, 7, 7};
        int[] nums5 = {1, 2, 1, 2, 1};
        int[] nums6 = {3, 3, 1, 3};
        int[] nums7 = {8, 9, 8, 8, 10, 8};

        System.out.println(solution.maximumStableShelfSpanAfterOneReorder(nums1)); // Expected: 4
        System.out.println(solution.maximumStableShelfSpanAfterOneReorder(nums2)); // Expected: 3
        System.out.println(solution.maximumStableShelfSpanAfterOneReorder(nums3)); // Expected: 1
        System.out.println(solution.maximumStableShelfSpanAfterOneReorder(nums4)); // Expected: 4
        System.out.println(solution.maximumStableShelfSpanAfterOneReorder(nums5)); // Expected: 2
        System.out.println(solution.maximumStableShelfSpanAfterOneReorder(nums6)); // Expected: 3
        System.out.println(solution.maximumStableShelfSpanAfterOneReorder(nums7)); // Expected: 4
    }
}