/*
Title: Pair Couriers for a Tandem Elevator
Difficulty: Medium
Topic: Two Pointers

Problem Description:
A logistics company uses a small service elevator to move couriers and their hand carts between floors.
For safety reasons, exactly two couriers may ride together, and the combined weight of the two couriers
must not exceed a given elevator limit. Each courier can be used in at most one pair.

You are given an array `weights` where `weights[i]` is the weight of the `i`th courier, and an integer
`limit` representing the elevator capacity.

Return the maximum number of valid courier pairs that can be formed.

You may reorder the couriers in any way before pairing them. A pair is valid only if it contains two
different couriers and their total weight is less than or equal to `limit`. Couriers who cannot be paired
are simply left out.

This problem asks for the largest number of disjoint valid pairs, not the list of pairs themselves.
An efficient solution is expected for large inputs.

Constraints:
- 1 <= weights.length <= 2 * 10^5
- 1 <= weights[i] <= 10^9
- 1 <= limit <= 10^9

Example 1:
Input: weights = [40, 55, 60, 65, 80], limit = 120
Output: 2
Explanation: One optimal pairing is (40, 80) and (55, 65). The courier weighing 60 remains unpaired.

Example 2:
Input: weights = [30, 30, 45, 70, 75, 90], limit = 105
Output: 2
Explanation: One optimal solution is (30, 75) and (30, 70). The couriers with weights 45 and 90 cannot
form a valid pair together, and no additional valid pair is possible.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Sorting the array takes O(n log n)
    - The two-pointer scan takes O(n)
    - Total: O(n log n)

    Space Complexity:
    - If we sort the input array in place, the extra working space used by the algorithm itself is O(1)
      (ignoring any internal implementation details of the sorting routine)
    */
    public int MaxValidPairs(int[] weights, int limit)
    {
        // Step 1:
        // Sort the weights in non-decreasing order.
        //
        // Why this is necessary:
        // The key greedy idea of this problem depends on being able to compare the lightest remaining
        // courier with the heaviest remaining courier.
        //
        // Once the array is sorted:
        // - The left side contains the lightest available couriers
        // - The right side contains the heaviest available couriers
        //
        // This structure lets us make efficient pairing decisions without trying all combinations.
        Array.Sort(weights);

        // Step 2:
        // Create two pointers:
        // - left  -> points to the lightest courier not yet considered
        // - right -> points to the heaviest courier not yet considered
        //
        // We will move these pointers inward as couriers are either paired or discarded from pairing.
        int left = 0;
        int right = weights.Length - 1;

        // Step 3:
        // Keep track of how many valid pairs we successfully form.
        int pairs = 0;

        // Step 4:
        // Continue while there are at least two couriers left to consider.
        //
        // Condition left < right means:
        // - There are at least two different indices available
        // - So a pair is still possible in principle
        while (left < right)
        {
            // Step 5:
            // Compute the combined weight of the lightest and heaviest remaining couriers.
            //
            // Why these two?
            // - The heaviest courier is the hardest one to place into any valid pair.
            // - If the heaviest courier can ride with the lightest courier, then that is a safe and
            //   efficient choice because it preserves as much room as possible for the remaining couriers.
            // - If the heaviest courier cannot ride with the lightest courier, then the heaviest courier
            //   cannot ride with anyone at all, because everyone else is heavier than the lightest.
            long sum = (long)weights[left] + weights[right];

            // Step 6:
            // If the lightest + heaviest fit within the limit, we should pair them.
            if (sum <= limit)
            {
                // We found one valid pair.
                pairs++;

                // Move both pointers inward because both couriers have now been used exactly once.
                left++;
                right--;
            }
            else
            {
                // Step 7:
                // If even the lightest courier cannot pair with the heaviest courier,
                // then the heaviest courier cannot pair with any remaining courier.
                //
                // Why?
                // Because the array is sorted, every courier between left and right-1 is at least as heavy
                // as weights[left]. So replacing the lightest courier with anyone else would only increase
                // the total weight.
                //
                // Therefore, the heaviest courier must remain unpaired, and we discard it from consideration.
                right--;
            }
        }

        // Step 8:
        // Return the maximum number of valid disjoint pairs found.
        return pairs;
    }
}

// Demo code:
// Create sample inputs from the problem statement, call the solution, and print the results.

var solution = new Solution();

// Example 1:
// Sorted form would be [40, 55, 60, 65, 80], limit = 120
// Check:
// 40 + 80 = 120 -> pair
// 55 + 65 = 120 -> pair
// 60 remains alone
// Answer should be 2
int[] weights1 = { 40, 55, 60, 65, 80 };
int limit1 = 120;
int result1 = solution.MaxValidPairs(weights1, limit1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2:
// Sorted form would be [30, 30, 45, 70, 75, 90], limit = 105
// Check:
// 30 + 90 = 120 -> too heavy, so 90 cannot pair with anyone -> discard 90
// 30 + 75 = 105 -> pair
// 30 + 70 = 100 -> pair
// 45 remains alone
// Answer should be 2
int[] weights2 = { 30, 30, 45, 70, 75, 90 };
int limit2 = 105;
int result2 = solution.MaxValidPairs(weights2, limit2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional quick sanity checks:
int[] weights3 = { 50, 50, 50, 50 };
int limit3 = 100;
Console.WriteLine($"Additional Test 1 Result: {solution.MaxValidPairs(weights3, limit3)}"); // Expected 2

int[] weights4 = { 100, 101, 102 };
int limit4 = 150;
Console.WriteLine($"Additional Test 2 Result: {solution.MaxValidPairs(weights4, limit4)}"); // Expected 0

int[] weights5 = { 20, 80, 40, 60, 40 };
int limit5 = 100;
Console.WriteLine($"Additional Test 3 Result: {solution.MaxValidPairs(weights5, limit5)}"); // Expected 2