/*
Title: Pair Campers for a Shared Tent
Difficulty: Easy
Topic: Two Pointers

Problem Description:
A campsite organizer has a list of camper gear weights. Each tent can hold at most two campers,
and the combined gear weight of the two campers assigned to the same tent cannot exceed a given limit.
Every camper must be assigned to exactly one tent, either alone or paired with one other camper.

Given an integer array weights where weights[i] is the gear weight of the i-th camper, and an integer
limit representing the maximum total gear weight allowed in one tent, return the minimum number of tents
needed to accommodate all campers.

Efficient idea:
- Sort the weights.
- Use two pointers:
  - one at the lightest remaining camper
  - one at the heaviest remaining camper
- If the lightest and heaviest can share a tent, pair them.
- Otherwise, the heaviest must go alone.
- Count how many tents are used.

Constraints:
- 1 <= weights.length <= 50000
- 1 <= weights[i] <= limit <= 100000
- At most two campers can be placed in one tent

Example 1:
Input: weights = [3, 2, 2, 1], limit = 3
Output: 3
Explanation: One optimal arrangement is [1,2], [2], [3]. So 3 tents are enough.

Example 2:
Input: weights = [1, 2, 4, 3], limit = 4
Output: 3
Explanation: One optimal arrangement is [1,3], [2], [4]. Using only 2 tents is impossible because
the camper with weight 4 cannot share with anyone.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n log n)
    - Sorting the array takes O(n log n)
    - The two-pointer scan takes O(n)

    Space Complexity: O(1) extra space (ignoring the space used internally by sorting)
    - We only use a few integer variables after sorting in place

    Beginner-friendly intuition:
    We want to use as few tents as possible, so whenever possible we should place two campers together.
    The best greedy strategy is:
    - Always consider the heaviest remaining camper first, because they are the hardest to pair.
    - Try to pair that heaviest camper with the lightest remaining camper.
    - If even the lightest camper is too heavy to pair with the heaviest, then the heaviest cannot pair
      with anyone at all, so they must take a tent alone.
    */
    public int NumRescueBoats(int[] weights, int limit)
    {
        // Step 1: Sort the weights in non-decreasing order.
        //
        // Why do we sort?
        // Sorting lets us efficiently compare the lightest remaining camper and the heaviest remaining camper.
        // This is the key to the two-pointer technique.
        //
        // After sorting:
        // - weights[left]  is the lightest unassigned camper
        // - weights[right] is the heaviest unassigned camper
        //
        // This structure makes it easy to decide whether a pair is possible.
        Array.Sort(weights);

        // Step 2: Create two pointers.
        //
        // left  starts at the beginning of the array (lightest camper).
        // right starts at the end of the array (heaviest camper).
        //
        // These pointers mark the range of campers who have not yet been assigned a tent.
        int left = 0;
        int right = weights.Length - 1;

        // Step 3: Keep a counter for the number of tents used.
        //
        // Every iteration of the loop will assign at least the heaviest remaining camper to a tent.
        // So each loop iteration will increase this count by exactly 1.
        int tents = 0;

        // Step 4: Process campers until all have been assigned.
        //
        // Condition: left <= right
        // - If left < right, there are at least two campers left to consider.
        // - If left == right, exactly one camper remains, and they need one final tent.
        while (left <= right)
        {
            // Step 5: Try to pair the lightest remaining camper with the heaviest remaining camper.
            //
            // Why this specific pair?
            // The heaviest camper is the most difficult to place because they leave the least room
            // for a partner. If the lightest camper can fit with the heaviest, then this is a great
            // pairing because it uses one tent for two people.
            //
            // If this pair does NOT fit, then the heaviest camper cannot fit with anyone else either,
            // because everyone else is heavier than the lightest camper.
            if (weights[left] + weights[right] <= limit)
            {
                // The pair fits in one tent.
                //
                // So we assign both campers:
                // - the lightest one at index left
                // - the heaviest one at index right
                //
                // Then we move both pointers inward because both campers are now assigned.
                left++;
                right--;
            }
            else
            {
                // The pair does NOT fit.
                //
                // This means the heaviest camper must go alone.
                //
                // Important reasoning:
                // Since weights[left] is the lightest remaining camper, and even they are too heavy
                // to pair with weights[right], then no other camper can pair with weights[right].
                //
                // Therefore, the only valid choice is to place the heaviest camper alone in a tent.
                right--;
            }

            // Step 6: We have used exactly one tent in this iteration.
            //
            // Why exactly one?
            // - Either we placed two campers together in one tent
            // - Or we placed the heaviest camper alone in one tent
            tents++;
        }

        // Step 7: Return the total number of tents used.
        return tents;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] weights1 = { 3, 2, 2, 1 };
int limit1 = 3;
int result1 = solution.NumRescueBoats(weights1, limit1);
Console.WriteLine("Example 1:");
Console.WriteLine($"Weights: [{string.Join(", ", weights1)}]");
Console.WriteLine($"Limit: {limit1}");
Console.WriteLine($"Minimum tents needed: {result1}");
Console.WriteLine("Expected: 3");
Console.WriteLine();

// Example 2
int[] weights2 = { 1, 2, 4, 3 };
int limit2 = 4;
int result2 = solution.NumRescueBoats(weights2, limit2);
Console.WriteLine("Example 2:");
Console.WriteLine($"Weights: [{string.Join(", ", weights2)}]");
Console.WriteLine($"Limit: {limit2}");
Console.WriteLine($"Minimum tents needed: {result2}");
Console.WriteLine("Expected: 3");
Console.WriteLine();

// Additional demo
int[] weights3 = { 2, 2 };
int limit3 = 3;
int result3 = solution.NumRescueBoats(weights3, limit3);
Console.WriteLine("Additional Demo:");
Console.WriteLine($"Weights: [{string.Join(", ", weights3)}]");
Console.WriteLine($"Limit: {limit3}");
Console.WriteLine($"Minimum tents needed: {result3}");
Console.WriteLine("Expected: 2");