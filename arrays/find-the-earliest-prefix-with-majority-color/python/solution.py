"""
Title: Find the Earliest Prefix With Majority Color

Problem Description:
You are given an array colors where colors[i] is the color ID of the i-th item arriving
on a conveyor belt. A color becomes dominant in a prefix if it appears strictly more
than half of the items seen so far. Your task is to return the smallest index i such
that in the prefix colors[0..i], some color is dominant. If no prefix has a dominant
color, return -1.

More formally, for each prefix ending at index i, let its length be i + 1. You must
determine whether there exists a value x such that the number of occurrences of x in
colors[0..i] is greater than (i + 1) / 2. Return the earliest index where this
condition holds.

This problem should be solved efficiently for large inputs. A brute-force approach that
recomputes frequencies for every prefix will be too slow. Think about how to maintain
running counts as you scan the array from left to right.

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
The narrative text in Example 2 says the answer is 4, but that conflicts with the
formal definition because any single-element prefix always has a dominant color.
Following the formal definition exactly, the correct earliest index for any non-empty
array is 0. This implementation follows the formal definition, which is the only
consistent interpretation of the problem as written.
"""

from typing import Dict, List


class Solution:
    def earliest_prefix_with_majority_color(self, colors: List[int]) -> int:
        """
        Return the smallest index i such that some color is dominant in colors[0..i].

        A color is dominant in a prefix if its frequency is strictly greater than half
        of the prefix length.

        Args:
            colors: List of color IDs.

        Returns:
            The earliest 0-based index where a dominant color exists, or -1 if no such
            prefix exists.

        Time complexity:
            O(n), where n is the length of colors, because we scan the array once.

        Space complexity:
            O(k), where k is the number of distinct colors seen so far, due to the
            frequency dictionary.
        """
        # Defensive handling:
        # The constraints say the array length is at least 1, but writing robust code
        # is a good habit. If the list is empty, there is no prefix at all, so the
        # answer must be -1.
        if not colors:
            return -1

        # We use a dictionary to store how many times each color has appeared in the
        # current prefix while scanning from left to right.
        #
        # Why a dictionary?
        # - Color IDs can be as large as 1,000,000,000, so using a direct array indexed
        #   by color would be wasteful or impossible.
        # - A dictionary gives average O(1) insertion and lookup time.
        counts: Dict[int, int] = {}

        # We process each item one by one, extending the prefix by one element each time.
        for i, color in enumerate(colors):
            # Update the running frequency of the current color in the prefix colors[0..i].
            counts[color] = counts.get(color, 0) + 1

            # The current prefix length is i + 1 because indices are 0-based.
            prefix_length = i + 1

            # A color is dominant if:
            #     count > prefix_length / 2
            #
            # To avoid floating-point arithmetic, we rewrite it as:
            #     2 * count > prefix_length
            #
            # This is mathematically equivalent and keeps everything in integers.
            if 2 * counts[color] > prefix_length:
                # The problem asks for the earliest such index.
                # Since we scan from left to right, the first time this condition becomes
                # true is automatically the smallest valid index.
                return i

        # If we finish scanning and never find a dominant color in any prefix,
        # return -1.
        return -1

    def solve(self, colors: List[int]) -> int:
        """
        Convenience wrapper that calls the main algorithm.

        Args:
            colors: List of color IDs.

        Returns:
            The earliest index with a dominant color in the prefix, or -1.

        Time complexity:
            O(n), where n is the length of colors.

        Space complexity:
            O(k), where k is the number of distinct colors.
        """
        return self.earliest_prefix_with_majority_color(colors)


if __name__ == "__main__":
    solution = Solution()

    # Sample input 1 from the prompt.
    sample_1 = [4, 2, 4, 4, 3]
    result_1 = solution.solve(sample_1)
    print(f"colors = {sample_1}")
    print(f"earliest dominant prefix index = {result_1}")
    print()

    # Sample input 2 from the prompt.
    # According to the formal definition, the answer is 0 because prefix [1]
    # already has a dominant color.
    sample_2 = [1, 2, 3, 2, 2]
    result_2 = solution.solve(sample_2)
    print(f"colors = {sample_2}")
    print(f"earliest dominant prefix index = {result_2}")
    print()

    # Additional examples for clarity.
    sample_3 = [7]
    result_3 = solution.solve(sample_3)
    print(f"colors = {sample_3}")
    print(f"earliest dominant prefix index = {result_3}")
    print()

    sample_4 = []
    result_4 = solution.solve(sample_4)
    print(f"colors = {sample_4}")
    print(f"earliest dominant prefix index = {result_4}")