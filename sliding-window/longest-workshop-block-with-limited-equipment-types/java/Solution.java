import java.util.*;

/*
 * Title: Longest Workshop Block With Limited Equipment Types
 * Difficulty: Medium
 * Topic: Sliding Window
 *
 * Problem Description:
 * A training center records the type of equipment used in each minute of a workshop.
 * You are given an array equipment, where equipment[i] is a string representing the
 * equipment used during minute i (for example, "laptop", "tablet", "camera").
 *
 * The instructor wants to find the longest continuous block of time that is easy to
 * supervise, meaning that the block uses at most k distinct equipment types.
 *
 * Return the length of the longest contiguous subarray of equipment that contains
 * no more than k distinct strings.
 *
 * This is a realistic streaming-style problem: you are not allowed to reorder the
 * minutes, and only continuous time blocks count. If k is 0, then no equipment type
 * is allowed, so the answer is 0. If the same equipment type appears many times,
 * it only counts once toward the distinct-type limit.
 *
 * Constraints:
 * - 1 <= equipment.length <= 100000
 * - 0 <= k <= equipment.length
 * - 1 <= equipment[i].length <= 20
 * - equipment[i] consists of lowercase English letters
 *
 * Example 1:
 * Input: equipment = ["camera","laptop","camera","tablet","camera","laptop"], k = 2
 * Output: 3
 * Explanation: One valid longest block is ["camera","laptop","camera"].
 * Any longer block would contain 3 distinct types: camera, laptop, and tablet.
 *
 * Example 2:
 * Input: equipment = ["drill","drill","saw","saw","saw","meter","drill"], k = 2
 * Output: 5
 * Explanation: The longest valid block is ["drill","drill","saw","saw","saw"],
 * which uses only 2 distinct equipment types.
 */

public class Solution {

    /**
     * Finds the length of the longest contiguous subarray that contains
     * at most k distinct equipment types.
     *
     * This method uses the classic sliding window technique:
     * - Expand the right side of the window one step at a time.
     * - Track frequencies of equipment types inside the current window.
     * - If the window becomes invalid (more than k distinct types),
     *   shrink it from the left until it becomes valid again.
     * - Keep track of the maximum valid window length seen so far.
     *
     * @param equipment the array where each element represents the equipment type used at a minute
     * @param k the maximum number of distinct equipment types allowed in the block
     * @return the length of the longest contiguous block containing at most k distinct equipment types
     *
     * Time complexity: O(n), where n is the length of the equipment array,
     * because each element is added to and removed from the sliding window at most once.
     *
     * Space complexity: O(k) in the typical sliding-window sense, or more precisely
     * O(m), where m is the number of distinct equipment types currently tracked in the map.
     * In the worst case, this can be O(n) if many distinct strings appear.
     */
    public int longestWorkshopBlock(String[] equipment, int k) {
        // If no distinct equipment types are allowed, then no non-empty block can be valid.
        // Therefore, the answer must be 0 immediately.
        if (k == 0) {
            return 0;
        }

        // This map stores the frequency of each equipment type inside the current window.
        // Key   -> equipment type string
        // Value -> how many times that type appears between left and right inclusive
        Map<String, Integer> frequencyMap = new HashMap<>();

        // left marks the start of the current sliding window.
        int left = 0;

        // maxLength stores the best (largest) valid window length found so far.
        int maxLength = 0;

        // We expand the window by moving right from 0 to equipment.length - 1.
        for (int right = 0; right < equipment.length; right++) {
            // Step 1: Include equipment[right] into the current window.
            String currentEquipment = equipment[right];
            frequencyMap.put(currentEquipment, frequencyMap.getOrDefault(currentEquipment, 0) + 1);

            // Step 2: If the window now contains more than k distinct equipment types,
            // it is invalid. We must shrink it from the left until it becomes valid again.
            while (frequencyMap.size() > k) {
                // Identify the equipment type that is leaving the window.
                String leftEquipment = equipment[left];

                // Decrease its frequency because we are moving left forward by one position.
                int updatedCount = frequencyMap.get(leftEquipment) - 1;

                // If its frequency becomes zero, that equipment type is no longer present
                // in the current window, so we remove it from the map completely.
                if (updatedCount == 0) {
                    frequencyMap.remove(leftEquipment);
                } else {
                    frequencyMap.put(leftEquipment, updatedCount);
                }

                // Move the left boundary rightward to shrink the window.
                left++;
            }

            // Step 3: At this point, the window [left, right] is guaranteed to be valid,
            // meaning it contains at most k distinct equipment types.
            int currentWindowLength = right - left + 1;

            // Step 4: Update the best answer if this valid window is larger than any
            // previously seen valid window.
            if (currentWindowLength > maxLength) {
                maxLength = currentWindowLength;
            }
        }

        // After processing all positions, maxLength is the answer.
        return maxLength;
    }

    /**
     * A helper method that prints an input array in a readable form and
     * displays the computed answer.
     *
     * @param equipment the equipment array to test
     * @param k the maximum number of distinct equipment types allowed
     * @return the computed longest valid block length
     *
     * Time complexity: O(n), because it calls the main algorithm once.
     * Space complexity: O(m), due to the frequency map used by the algorithm.
     */
    public int demonstrateCase(String[] equipment, int k) {
        int result = longestWorkshopBlock(equipment, k);
        System.out.println("Equipment: " + Arrays.toString(equipment));
        System.out.println("k = " + k);
        System.out.println("Longest workshop block length = " + result);
        System.out.println();
        return result;
    }

    /**
     * Runs sample demonstrations for the problem.
     *
     * This main method verifies the examples from the problem statement:
     * Example 1 should produce 3.
     * Example 2 should produce 5.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) per demonstrated test case.
     * Space complexity: O(m) per demonstrated test case.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        String[] equipment1 = {"camera", "laptop", "camera", "tablet", "camera", "laptop"};
        int k1 = 2;
        int result1 = solution.demonstrateCase(equipment1, k1);
        System.out.println("Expected: 3, Actual: " + result1);
        System.out.println();

        String[] equipment2 = {"drill", "drill", "saw", "saw", "saw", "meter", "drill"};
        int k2 = 2;
        int result2 = solution.demonstrateCase(equipment2, k2);
        System.out.println("Expected: 5, Actual: " + result2);
        System.out.println();

        String[] equipment3 = {"camera", "camera", "camera"};
        int k3 = 1;
        int result3 = solution.demonstrateCase(equipment3, k3);
        System.out.println("Expected: 3, Actual: " + result3);
        System.out.println();

        String[] equipment4 = {"camera", "laptop", "tablet"};
        int k4 = 0;
        int result4 = solution.demonstrateCase(equipment4, k4);
        System.out.println("Expected: 0, Actual: " + result4);
    }
}