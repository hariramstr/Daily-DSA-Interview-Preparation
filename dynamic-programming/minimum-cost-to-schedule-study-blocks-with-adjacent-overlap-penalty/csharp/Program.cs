/*
Title: Minimum Cost to Schedule Study Blocks with Adjacent Overlap Penalty

Problem Description:
You are organizing a student's revision plan over several days. There are n topics to study, and each topic i has a difficulty value topics[i]. The topics must be covered in the given order, and every topic must belong to exactly one study block. You may split the sequence into any number of non-empty contiguous study blocks.

The cost of one study block is defined as:
1. the maximum difficulty among topics inside that block, plus
2. an overlap penalty if this block is not the first block.

The overlap penalty between two consecutive blocks is the absolute difference between the maximum difficulty of the previous block and the maximum difficulty of the current block.

Your task is to return the minimum total cost to partition the topics into study blocks.

Formally, if the block maxima are m1, m2, ..., mk, then the total cost is:
m1 + (m2 + |m2 - m1|) + (m3 + |m3 - m2|) + ... + (mk + |mk - m(k-1)|)

Find the minimum possible total cost.

Constraints:
- 1 <= n <= 1000
- 1 <= topics[i] <= 10^9
- The answer fits in a 64-bit signed integer
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n^2)
    Space Complexity: O(n^2)

    Beginner-friendly idea:
    -----------------------
    A partition of the array creates a sequence of block maximums:
        m1, m2, m3, ..., mk

    The total cost is:
        m1 + (m2 + |m2 - m1|) + (m3 + |m3 - m2|) + ...

    A very useful simplification is:
        x + |x - y| = max(x, y) + (x >= y ? x - y : 0) ... not ideal directly

    But because all values are positive, we can think in terms of dynamic programming
    over the "maximum of the last block".

    Key observation:
    ----------------
    If the last block ends at position i and starts at position j, then its maximum is some value M.
    The previous part topics[0..j-1] must end with some previous block maximum P.
    The transition cost added by this last block is:
        M + |M - P|
    except when j == 0, where the total cost is simply M.

    Since n <= 1000, we can afford an O(n^2) dynamic programming approach if we carefully
    store states by possible block maximum values that arise from subarrays.

    State definition:
    -----------------
    dpEnd[i] is a dictionary:
        key   = maximum of the last block in some optimal partition of topics[0..i]
        value = minimum total cost for topics[0..i] among all partitions whose last block maximum equals key

    Why this works:
    ---------------
    The overlap penalty depends only on the previous block maximum and the current block maximum.
    So if we know the previous partition's last block maximum, we can correctly compute the cost
    of appending a new block.

    Transition:
    -----------
    To compute dpEnd[i], we try every possible starting position j of the last block [j..i].
    While moving j from i down to 0, we maintain the maximum M of topics[j..i].

    - If j == 0:
        The whole prefix topics[0..i] is one block.
        Cost = M

    - If j > 0:
        We append block [j..i] with maximum M to every valid state in dpEnd[j-1].
        If a previous state has last maximum P and total cost C, then:
            newCost = C + M + |M - P|
        This creates a partition of topics[0..i] whose last block maximum is M.
        We keep the minimum such cost for this M.

    Final answer:
    -------------
    The answer is the minimum value among all states in dpEnd[n-1].

    Important note:
    ---------------
    Although a dictionary is used, the number of distinct maxima for subarrays ending at a fixed i
    is at most i + 1, so the total number of states remains manageable for n <= 1000.
    */
    public long MinimumCost(int[] topics)
    {
        int n = topics.Length;

        // dpEnd[i]:
        // For prefix topics[0..i], store:
        //   last block maximum -> minimum total cost
        //
        // We use Dictionary<long, long> because:
        // - topic values can be up to 1e9
        // - total cost must fit in 64-bit signed integer
        var dpEnd = new Dictionary<long, long>[n];

        // We process prefixes from left to right.
        for (int i = 0; i < n; i++)
        {
            // This dictionary will collect all possible states for prefix [0..i].
            var currentStates = new Dictionary<long, long>();

            // We will consider every possible last block [j..i].
            // As j moves leftward, we update the maximum of that block incrementally.
            long currentBlockMax = 0;

            for (int j = i; j >= 0; j--)
            {
                // Expand the block to include topics[j].
                // This lets us maintain the maximum of topics[j..i] in O(1) per step.
                currentBlockMax = Math.Max(currentBlockMax, topics[j]);

                if (j == 0)
                {
                    // Case 1:
                    // The entire prefix [0..i] is one single block.
                    //
                    // Then there is no previous block, so there is no overlap penalty.
                    // The total cost is simply the maximum of this block.
                    UpdateMin(currentStates, currentBlockMax, currentBlockMax);
                }
                else
                {
                    // Case 2:
                    // The last block is [j..i], and there is a previous partition for [0..j-1].
                    //
                    // We must try appending this block to every valid previous state.
                    // Each previous state tells us:
                    //   - the maximum P of the previous last block
                    //   - the minimum cost C to partition [0..j-1] ending with that maximum P
                    //
                    // Appending the new block with maximum M adds:
                    //   M + |M - P|
                    //
                    // The resulting partition for [0..i] now ends with last block maximum M.
                    foreach (var entry in dpEnd[j - 1])
                    {
                        long previousLastBlockMax = entry.Key;
                        long previousCost = entry.Value;

                        long addedCost = currentBlockMax + Math.Abs(currentBlockMax - previousLastBlockMax);
                        long newTotalCost = previousCost + addedCost;

                        UpdateMin(currentStates, currentBlockMax, newTotalCost);
                    }
                }
            }

            // Save all best states for prefix [0..i].
            dpEnd[i] = currentStates;
        }

        // The answer is the minimum total cost among all possible last block maxima
        // for the full array prefix [0..n-1].
        long answer = long.MaxValue;
        foreach (var entry in dpEnd[n - 1])
        {
            answer = Math.Min(answer, entry.Value);
        }

        return answer;
    }

    // Helper method:
    // Store the minimum value for a given key in a dictionary.
    private static void UpdateMin(Dictionary<long, long> map, long key, long value)
    {
        if (!map.TryGetValue(key, out long existing) || value < existing)
        {
            map[key] = value;
        }
    }
}

// Demo code
var solution = new Solution();

int[] topics1 = { 4, 2, 7, 3 };
long result1 = solution.MinimumCost(topics1);
Console.WriteLine(result1); // Expected: 7

int[] topics2 = { 5, 1, 5, 1 };
long result2 = solution.MinimumCost(topics2);
Console.WriteLine(result2); // Expected: 5

int[] topics3 = { 3 };
long result3 = solution.MinimumCost(topics3);
Console.WriteLine(result3); // Expected: 3

int[] topics4 = { 2, 8, 1, 8 };
long result4 = solution.MinimumCost(topics4);
Console.WriteLine(result4); // One valid demonstration case