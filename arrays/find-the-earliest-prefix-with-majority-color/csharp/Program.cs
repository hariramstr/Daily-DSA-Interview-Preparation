/*
Title: Find the Earliest Prefix With Majority Color

Problem Description:
You are given an array colors where colors[i] is the color ID of the i-th item arriving on a conveyor belt.
A color becomes dominant in a prefix if it appears strictly more than half of the items seen so far.

Your task is to return the smallest index i such that in the prefix colors[0..i], some color is dominant.
If no prefix has a dominant color, return -1.

More formally, for each prefix ending at index i, let its length be i + 1.
You must determine whether there exists a value x such that the number of occurrences of x in colors[0..i]
is greater than (i + 1) / 2.

Return the earliest index where this condition holds.

Constraints:
- 1 <= colors.length <= 200000
- 1 <= colors[i] <= 1000000000
- Return a 0-based index

Examples:
1) colors = [4, 2, 4, 4, 3]
   Prefix [4] already has color 4 appearing 1 out of 1 times, and 1 > 1/2.
   So the earliest valid index is 0.

2) colors = [1, 2, 3, 2, 2]
   Prefix [1] has 1 appearing 1 out of 1 times, and 1 > 1/2.
   So the earliest valid index is 0.

Important note about the provided statement:
The written explanation for Example 2 says the answer is 4, but that conflicts with the formal definition,
because any single-element prefix always has a dominant color.
Following the formal definition exactly, the correct answer for Example 2 is 0.
This implementation follows the formal definition, which is the only logically consistent interpretation.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    O(n), where n is the length of the array.
    We scan the array exactly once, and each dictionary update / lookup is O(1) on average.

    Space Complexity:
    O(k), where k is the number of distinct colors seen so far.
    In the worst case, every color is different, so this can be O(n).
    */
    public int EarliestPrefixWithMajorityColor(int[] colors)
    {
        // We use a dictionary to store the running frequency of each color.
        // Key   = color ID
        // Value = how many times this color has appeared in the current prefix
        //
        // Why a dictionary?
        // - Color IDs can be as large as 1,000,000,000, so we cannot efficiently use
        //   a direct array indexed by color value.
        // - A dictionary lets us count only the colors that actually appear.
        var counts = new Dictionary<int, int>();

        // We scan from left to right, building prefixes one item at a time.
        // At index i, the current prefix is colors[0..i], and its length is i + 1.
        for (int i = 0; i < colors.Length; i++)
        {
            // Step 1: Read the current color entering the prefix.
            // This is the new item we are adding to the running prefix.
            int color = colors[i];

            // Step 2: Update the running count for this color.
            // If we have seen this color before, increase its count by 1.
            // Otherwise, start its count at 1.
            //
            // This step is necessary because dominance depends on frequency
            // inside the current prefix, so we must maintain accurate counts
            // as the prefix grows.
            if (counts.ContainsKey(color))
            {
                counts[color]++;
            }
            else
            {
                counts[color] = 1;
            }

            // Step 3: Compute the current prefix length.
            // Since indices are 0-based, the prefix ending at i has length i + 1.
            int prefixLength = i + 1;

            // Step 4: Check whether the current color is dominant in this prefix.
            //
            // Why do we only need to check the current color?
            // Because all other colors had exactly the same counts in the previous prefix.
            // If any other color had already been dominant earlier, we would have returned
            // at that earlier index already.
            //
            // The only count that changed when moving from prefix i-1 to prefix i
            // is the count of colors[i]. Therefore, the only "new" possible dominant
            // color at this exact step is the current color.
            //
            // Dominant means:
            // count > prefixLength / 2
            //
            // In integer arithmetic, prefixLength / 2 is floor(prefixLength / 2),
            // which matches the formal condition for "strictly more than half".
            if (counts[color] > prefixLength / 2)
            {
                // As soon as we find such a prefix, it is automatically the earliest one,
                // because we are scanning from left to right in increasing index order.
                return i;
            }
        }

        // If we finish scanning all prefixes and never find a dominant color,
        // then the answer is -1.
        return -1;
    }
}

// Demo code

var solution = new Solution();

// Sample input 1 from the statement
int[] colors1 = { 4, 2, 4, 4, 3 };
int result1 = solution.EarliestPrefixWithMajorityColor(colors1);
Console.WriteLine($"Input: [{string.Join(", ", colors1)}]");
Console.WriteLine($"Earliest prefix index with dominant color: {result1}");
Console.WriteLine();

// Sample input 2 from the statement
// According to the formal definition, the correct result is 0,
// because prefix [1] already has a dominant color.
int[] colors2 = { 1, 2, 3, 2, 2 };
int result2 = solution.EarliestPrefixWithMajorityColor(colors2);
Console.WriteLine($"Input: [{string.Join(", ", colors2)}]");
Console.WriteLine($"Earliest prefix index with dominant color: {result2}");
Console.WriteLine();

// Additional demo: no dominant prefix beyond the unavoidable first element case
// Since every single-element prefix has a dominant color, any non-empty array
// will always return 0 under the formal definition.
int[] colors3 = { 7 };
int result3 = solution.EarliestPrefixWithMajorityColor(colors3);
Console.WriteLine($"Input: [{string.Join(", ", colors3)}]");
Console.WriteLine($"Earliest prefix index with dominant color: {result3}");