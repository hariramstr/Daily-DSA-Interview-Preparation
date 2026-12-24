/*
Title: Longest Whiteboard Session With At Most One Marker Color Change

Problem Description:
A classroom app records the marker color used during each minute of a teacher’s whiteboard session.
The log is represented by a string `colors`, where each character is either 'B' for black marker
or 'R' for red marker.

The teacher wants to find the longest continuous time interval that can be made entirely one color
if they are allowed to change the marker color in at most one recorded minute.

Your task is to return the length of the longest contiguous substring that can become all 'B' or all 'R'
after changing at most one character.

A substring must be contiguous. If the string is empty, the answer is 0.

Constraints:
- 0 <= colors.length <= 100000
- colors[i] is either 'B' or 'R'

Examples:
1) colors = "BBRBBB"
   Output: 6
   Explanation: Change the single 'R' to 'B', and the whole string becomes uniform.

2) colors = "RBRRBR"
   Output: 4
   Explanation: One valid substring is "RBRR". Change the single 'B' to 'R', and it becomes uniform.

Approach:
Use the sliding window technique twice:
- Once to find the longest substring that can become all 'B' by allowing at most one non-'B' character.
- Once to find the longest substring that can become all 'R' by allowing at most one non-'R' character.
Take the maximum of the two results.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - O(n), where n is the length of the string.
      We scan the string a constant number of times, and each character enters and leaves
      the sliding window at most once in each pass.

    Space Complexity:
    - O(1)
      We only use a few integer variables regardless of input size.

    Beginner-friendly idea:
    We want the longest contiguous segment that can become all one color after changing
    at most one character.

    That means:
    - If we want a segment to become all 'B', then inside that segment we can allow
      at most one character that is not 'B' (which must be 'R').
    - If we want a segment to become all 'R', then inside that segment we can allow
      at most one character that is not 'R' (which must be 'B').

    So the problem becomes:
    "Find the longest window with at most one mismatch relative to a target character."

    We solve that with a standard sliding window.
    */
    public int LongestUniformAfterAtMostOneChange(string colors)
    {
        // If the input is null or empty, there is no substring at all,
        // so the correct answer is 0.
        if (string.IsNullOrEmpty(colors))
        {
            return 0;
        }

        // Compute the best answer when we try to make the substring all 'B'.
        int makeAllBlack = LongestWindowWithAtMostOneMismatch(colors, 'B');

        // Compute the best answer when we try to make the substring all 'R'.
        int makeAllRed = LongestWindowWithAtMostOneMismatch(colors, 'R');

        // The final answer is the better of the two possibilities.
        return Math.Max(makeAllBlack, makeAllRed);
    }

    /*
    This helper method finds the longest contiguous substring that can be turned into
    all `targetColor` by changing at most one character.

    Example:
    - targetColor = 'B'
      Then we allow at most one character in the window that is not 'B'.
    - targetColor = 'R'
      Then we allow at most one character in the window that is not 'R'.

    Why sliding window works:
    - We maintain a window [left..right].
    - We expand `right` one step at a time.
    - We count how many characters inside the current window do NOT match the target color.
    - If mismatches become greater than 1, the window is no longer valid,
      because we would need more than one change.
    - So we move `left` forward until the window becomes valid again.
    - At every valid step, we record the window length.

    Data structure choice:
    - We do not need any extra arrays, sets, or dictionaries.
    - Since there are only two possible characters and only one mismatch is allowed,
      a single integer mismatch counter is enough.
    */
    private int LongestWindowWithAtMostOneMismatch(string colors, char targetColor)
    {
        // `left` is the starting index of the current sliding window.
        int left = 0;

        // `mismatchCount` stores how many characters in the current window
        // are different from the target color.
        //
        // Why we need this:
        // If mismatchCount <= 1, then we can fix the whole window with at most one change.
        // If mismatchCount > 1, then the window is invalid and must be shrunk.
        int mismatchCount = 0;

        // `bestLength` stores the maximum valid window length found so far.
        int bestLength = 0;

        // Move `right` from left to right across the string.
        // Each step expands the window by including colors[right].
        for (int right = 0; right < colors.Length; right++)
        {
            // Step 1:
            // Include the new character at index `right` into the current window.
            //
            // If this character does not match the target color,
            // then it is a mismatch that would need to be changed.
            if (colors[right] != targetColor)
            {
                mismatchCount++;
            }

            // Step 2:
            // If the window now has more than one mismatch,
            // it violates the "at most one change" rule.
            //
            // So we must shrink the window from the left side until it becomes valid again.
            while (mismatchCount > 1)
            {
                // Before moving `left` forward, check whether the character
                // leaving the window was a mismatch.
                //
                // If it was, then removing it reduces mismatchCount.
                if (colors[left] != targetColor)
                {
                    mismatchCount--;
                }

                // Move the left boundary rightward to shrink the window.
                left++;
            }

            // Step 3:
            // At this point, the window [left..right] is valid:
            // it contains at most one mismatch.
            //
            // Therefore, this entire window can be converted into all targetColor
            // by changing at most one character.
            int currentLength = right - left + 1;

            // Step 4:
            // Update the best answer if this valid window is larger
            // than any valid window we have seen before.
            if (currentLength > bestLength)
            {
                bestLength = currentLength;
            }
        }

        // Return the longest valid window length for this target color.
        return bestLength;
    }
}

// Demo code:
// Create a solution instance, run the sample inputs, and print the outputs.

var solution = new Solution();

string colors1 = "BBRBBB";
int result1 = solution.LongestUniformAfterAtMostOneChange(colors1);
Console.WriteLine($"Input: {colors1}");
Console.WriteLine($"Output: {result1}");
Console.WriteLine("Expected: 6");
Console.WriteLine();

string colors2 = "RBRRBR";
int result2 = solution.LongestUniformAfterAtMostOneChange(colors2);
Console.WriteLine($"Input: {colors2}");
Console.WriteLine($"Output: {result2}");
Console.WriteLine("Expected: 4");
Console.WriteLine();

string colors3 = "";
int result3 = solution.LongestUniformAfterAtMostOneChange(colors3);
Console.WriteLine($"Input: \"{colors3}\"");
Console.WriteLine($"Output: {result3}");
Console.WriteLine("Expected: 0");
Console.WriteLine();

string colors4 = "B";
int result4 = solution.LongestUniformAfterAtMostOneChange(colors4);
Console.WriteLine($"Input: {colors4}");
Console.WriteLine($"Output: {result4}");
Console.WriteLine("Expected: 1");
Console.WriteLine();

string colors5 = "BR";
int result5 = solution.LongestUniformAfterAtMostOneChange(colors5);
Console.WriteLine($"Input: {colors5}");
Console.WriteLine($"Output: {result5}");
Console.WriteLine("Expected: 2");
Console.WriteLine();

string colors6 = "BRBRBR";
int result6 = solution.LongestUniformAfterAtMostOneChange(colors6);
Console.WriteLine($"Input: {colors6}");
Console.WriteLine($"Output: {result6}");
Console.WriteLine("Expected: 3");