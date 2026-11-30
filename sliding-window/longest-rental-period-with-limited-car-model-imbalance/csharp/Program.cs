/*
Title: Longest Rental Period With Limited Car Model Imbalance
Difficulty: Hard
Topic: Sliding Window

Problem Description:
A car-sharing company records the model ID of every vehicle rented each hour in a busy city.
You are given an integer array models where models[i] is the model ID rented during the i-th hour,
and an integer limit.

A contiguous time period is called balanced if, within that period, the difference between the
highest rental frequency of any model and the lowest rental frequency among models that appear
at least once in the period is at most limit.

Your task is to return the length of the longest balanced contiguous period.

Important details:
- Only model IDs that appear inside the current period are considered when computing the minimum frequency.
- If a period contains only one distinct model, its imbalance is 0.
- The answer is based on a contiguous subarray of the original array.

This problem is harder than a standard sliding window because both the maximum and minimum positive
frequencies inside the window change dynamically as the window expands and shrinks. Efficient solutions
typically maintain model counts together with a structure that can track how many models currently have
each frequency.

Constraints:
- 1 <= models.length <= 200000
- 1 <= models[i] <= 1000000000
- 0 <= limit <= models.length

Example 1:
Input: models = [5,7,5,7,5,8,8], limit = 1
Output: 6

Example 2:
Input: models = [3,3,1,2,1,2,2,1,3], limit = 1
Output: 8
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    O(n log n), where n is the length of the array.
    Reason:
    - Each element enters the sliding window once and leaves once.
    - Every add/remove operation updates dictionaries in O(1) average time.
    - We also update a SortedSet of active frequencies in O(log n) per frequency change.
    - Therefore the total is O(n log n).

    Space Complexity:
    O(n) in the worst case.
    Reason:
    - The count dictionary may store up to the number of distinct model IDs in the window.
    - The frequency-of-frequency dictionary and SortedSet may store up to O(n) different frequencies.
    */
    public int LongestBalancedPeriod(int[] models, int limit)
    {
        // This dictionary stores:
        // model ID -> how many times that model appears in the current window.
        //
        // Example:
        // If the current window is [7,5,7,5,8,8], then:
        // counts[7] = 2
        // counts[5] = 2
        // counts[8] = 2
        var counts = new Dictionary<int, int>();

        // This dictionary stores:
        // frequency -> how many distinct model IDs currently have exactly that frequency.
        //
        // Why do we need this?
        // Because the problem asks for:
        // max frequency - min positive frequency
        // among all model IDs currently present in the window.
        //
        // If we only store counts per model, then finding the current minimum and maximum
        // frequency every time would be too slow.
        //
        // Example:
        // If counts are {7:2, 5:2, 8:2}, then:
        // freqCount[2] = 3
        //
        // If counts are {5:3, 7:2, 8:1}, then:
        // freqCount[1] = 1
        // freqCount[2] = 1
        // freqCount[3] = 1
        var freqCount = new Dictionary<int, int>();

        // This sorted set contains all frequencies that are currently active,
        // meaning freqCount[f] > 0.
        //
        // Why a SortedSet?
        // Because we need to quickly know:
        // - the smallest positive frequency currently present
        // - the largest frequency currently present
        //
        // SortedSet gives us:
        // - Min in O(1) / effectively very fast
        // - Max in O(1) / effectively very fast
        // - insert/remove in O(log n)
        var activeFrequencies = new SortedSet<int>();

        int left = 0;
        int best = 0;

        // Expand the window by moving 'right' from left to right across the array.
        for (int right = 0; right < models.Length; right++)
        {
            // Add the new model at position 'right' into the window.
            AddModel(models[right], counts, freqCount, activeFrequencies);

            // After adding a new element, the window may become invalid.
            // A window is valid if:
            // currentMaxFrequency - currentMinPositiveFrequency <= limit
            //
            // If it is invalid, we repeatedly shrink from the left until it becomes valid again.
            while (!IsBalanced(limit, activeFrequencies))
            {
                RemoveModel(models[left], counts, freqCount, activeFrequencies);
                left++;
            }

            // At this point, the window [left..right] is valid.
            // So we can safely update the best answer.
            int currentLength = right - left + 1;
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        return best;
    }

    private static void AddModel(
        int model,
        Dictionary<int, int> counts,
        Dictionary<int, int> freqCount,
        SortedSet<int> activeFrequencies)
    {
        // Step 1:
        // Find the old frequency of this model in the current window.
        // If the model is not present yet, its old frequency is 0.
        counts.TryGetValue(model, out int oldFrequency);

        // Step 2:
        // The model's frequency increases by 1 because we are adding one occurrence.
        int newFrequency = oldFrequency + 1;

        // Step 3:
        // Update the model -> count dictionary.
        counts[model] = newFrequency;

        // Step 4:
        // If oldFrequency was positive, then before this add operation,
        // one model belonged to the "oldFrequency bucket".
        // We must remove that membership from freqCount.
        //
        // Example:
        // If model 5 had frequency 2 and becomes 3,
        // then freqCount[2] decreases by 1,
        // and freqCount[3] increases by 1.
        if (oldFrequency > 0)
        {
            DecreaseFrequencyBucket(oldFrequency, freqCount, activeFrequencies);
        }

        // Step 5:
        // Now the model belongs to the "newFrequency bucket",
        // so we increase that bucket count.
        IncreaseFrequencyBucket(newFrequency, freqCount, activeFrequencies);
    }

    private static void RemoveModel(
        int model,
        Dictionary<int, int> counts,
        Dictionary<int, int> freqCount,
        SortedSet<int> activeFrequencies)
    {
        // Step 1:
        // The model must exist in the current window because we are removing
        // the leftmost element that is currently inside the window.
        int oldFrequency = counts[model];

        // Step 2:
        // After removing one occurrence, the frequency decreases by 1.
        int newFrequency = oldFrequency - 1;

        // Step 3:
        // This model is no longer in the old frequency bucket.
        DecreaseFrequencyBucket(oldFrequency, freqCount, activeFrequencies);

        // Step 4:
        // Update the model -> count dictionary.
        // If the new frequency becomes 0, the model disappears from the window,
        // so we remove it from the counts dictionary entirely.
        if (newFrequency == 0)
        {
            counts.Remove(model);
        }
        else
        {
            counts[model] = newFrequency;

            // Step 5:
            // If the model still exists in the window, it now belongs to the new frequency bucket.
            IncreaseFrequencyBucket(newFrequency, freqCount, activeFrequencies);
        }
    }

    private static void IncreaseFrequencyBucket(
        int frequency,
        Dictionary<int, int> freqCount,
        SortedSet<int> activeFrequencies)
    {
        // Increase how many model IDs currently have this exact frequency.
        if (freqCount.TryGetValue(frequency, out int current))
        {
            freqCount[frequency] = current + 1;
        }
        else
        {
            freqCount[frequency] = 1;
        }

        // Make sure this frequency is marked as active.
        activeFrequencies.Add(frequency);
    }

    private static void DecreaseFrequencyBucket(
        int frequency,
        Dictionary<int, int> freqCount,
        SortedSet<int> activeFrequencies)
    {
        // Decrease how many model IDs currently have this exact frequency.
        int current = freqCount[frequency];

        if (current == 1)
        {
            // If this was the last model with this frequency,
            // remove the bucket completely and also remove the frequency
            // from the sorted set of active frequencies.
            freqCount.Remove(frequency);
            activeFrequencies.Remove(frequency);
        }
        else
        {
            freqCount[frequency] = current - 1;
        }
    }

    private static bool IsBalanced(int limit, SortedSet<int> activeFrequencies)
    {
        // If the window is empty, we can treat it as balanced.
        // In this algorithm, this case is harmless and keeps the logic simple.
        if (activeFrequencies.Count == 0)
        {
            return true;
        }

        // The smallest active frequency is the minimum positive frequency
        // among model IDs present in the current window.
        int minFrequency = activeFrequencies.Min;

        // The largest active frequency is the maximum frequency
        // among model IDs present in the current window.
        int maxFrequency = activeFrequencies.Max;

        // The window is balanced exactly when the difference is within the limit.
        return maxFrequency - minFrequency <= limit;
    }
}

// Demo code
var solution = new Solution();

int[] models1 = { 5, 7, 5, 7, 5, 8, 8 };
int limit1 = 1;
int result1 = solution.LongestBalancedPeriod(models1, limit1);
Console.WriteLine(result1); // Expected: 6

int[] models2 = { 3, 3, 1, 2, 1, 2, 2, 1, 3 };
int limit2 = 1;
int result2 = solution.LongestBalancedPeriod(models2, limit2);
Console.WriteLine(result2); // Expected: 8

// Additional quick sanity checks
int[] models3 = { 1 };
int limit3 = 0;
Console.WriteLine(solution.LongestBalancedPeriod(models3, limit3)); // Expected: 1

int[] models4 = { 4, 4, 4, 4 };
int limit4 = 0;
Console.WriteLine(solution.LongestBalancedPeriod(models4, limit4)); // Expected: 4

int[] models5 = { 1, 2, 3, 4 };
int limit5 = 0;
Console.WriteLine(solution.LongestBalancedPeriod(models5, limit5)); // Expected: 4