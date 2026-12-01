"""
Title: Minimum Energy to Read Consecutive Chapters

Problem Description:
You are given an array energy where energy[i] represents the energy cost to read
chapter i of a digital textbook. You want to finish reading the book by reaching
the last chapter. From any chapter, you may move forward by reading either the
next chapter or skipping ahead exactly one extra chapter. In other words, if you
are currently before chapter i, you can arrive at chapter i from chapter i - 1
or chapter i - 2.

Your task is to compute the minimum total energy needed to reach the last chapter.
You must pay the energy cost of every chapter you land on, including the last
chapter. You may start by reading chapter 0 or chapter 1, whichever gives a lower
total cost path.

This is a classic one-dimensional dynamic programming problem: the cheapest way
to reach a chapter depends only on the cheapest ways to reach the previous one
or two chapters. An efficient solution should run in linear time.

Constraints:
- 2 <= energy.length <= 1000
- 0 <= energy[i] <= 1000
- Return the minimum total energy required to land on the last chapter

Example 1:
Input: energy = [3, 2, 4, 1, 5]
Output: 8
Explanation: One optimal path is chapter 1 -> chapter 3 -> chapter 4,
with cost 2 + 1 + 5 = 8.

Example 2:
Input: energy = [1, 100, 1, 1, 100, 1]
Output: 4
Explanation: One optimal path is chapter 0 -> chapter 2 -> chapter 3 -> chapter 5,
with cost 1 + 1 + 1 + 1 = 4.
"""

from typing import List


class Solution:
    def min_energy(self, energy: List[int]) -> int:
        """
        Compute the minimum total energy required to land on the last chapter.

        The idea is to use dynamic programming:
        - dp[i] stores the minimum energy needed to land on chapter i
        - To reach chapter i, we can only come from chapter i - 1 or chapter i - 2
        - Therefore:
              dp[i] = energy[i] + min(dp[i - 1], dp[i - 2])

        We are allowed to start at chapter 0 or chapter 1, so:
        - dp[0] = energy[0]
        - dp[1] = energy[1]

        Args:
            energy: A list where energy[i] is the energy cost of chapter i.

        Returns:
            The minimum total energy needed to reach the last chapter.

        Time complexity:
            O(n), where n is the number of chapters, because we process each chapter once.

        Space complexity:
            O(n), because we store a DP array of size n.
        """
        # The number of chapters in the book.
        # We will use this many times, so storing it in a variable makes the code clearer.
        n: int = len(energy)

        # Base case 1:
        # If there are exactly 2 chapters, we can start at chapter 0 or chapter 1.
        # Since the goal is to land on the last chapter, and the last chapter is chapter 1,
        # the minimum energy is simply the cost of chapter 1 because we are allowed to start there.
        if n == 2:
            return energy[1]

        # Create a DP array where:
        # dp[i] = minimum energy required to land on chapter i.
        #
        # We initialize all values to 0 first, then fill them in from left to right.
        # This is a natural fit because each chapter depends only on earlier chapters.
        dp: List[int] = [0] * n

        # Starting at chapter 0 is allowed, so the cost to land on chapter 0
        # is simply the energy cost of chapter 0 itself.
        dp[0] = energy[0]

        # Starting at chapter 1 is also allowed, so the cost to land on chapter 1
        # is simply the energy cost of chapter 1 itself.
        #
        # This is important:
        # We do NOT write dp[1] = energy[0] + energy[1], because the problem says
        # we may start at chapter 0 OR chapter 1.
        dp[1] = energy[1]

        # Now fill the DP table for every chapter from index 2 to the last chapter.
        for i in range(2, n):
            # To land on chapter i, there are only two legal previous positions:
            # 1. chapter i - 1
            # 2. chapter i - 2
            #
            # If we come from chapter i - 1, the total cost would be:
            # dp[i - 1] + energy[i]
            #
            # If we come from chapter i - 2, the total cost would be:
            # dp[i - 2] + energy[i]
            #
            # Since we want the minimum total energy, we choose the cheaper of the two.
            dp[i] = energy[i] + min(dp[i - 1], dp[i - 2])

        # The answer is the minimum energy required to land on the last chapter.
        return dp[n - 1]

    def min_energy_optimized(self, energy: List[int]) -> int:
        """
        Compute the minimum total energy required to land on the last chapter
        using optimized space.

        Instead of storing the entire DP array, we only keep track of the last
        two DP values because each new state depends only on the previous two.

        Args:
            energy: A list where energy[i] is the energy cost of chapter i.

        Returns:
            The minimum total energy needed to reach the last chapter.

        Time complexity:
            O(n), where n is the number of chapters.

        Space complexity:
            O(1), because we use only a constant amount of extra space.
        """
        # Number of chapters.
        n: int = len(energy)

        # If there are only 2 chapters, the last chapter is chapter 1,
        # and we may start directly there.
        if n == 2:
            return energy[1]

        # prev2 represents dp[i - 2]
        # Initially, for i = 2, dp[0] is simply energy[0].
        prev2: int = energy[0]

        # prev1 represents dp[i - 1]
        # Initially, for i = 2, dp[1] is simply energy[1].
        prev1: int = energy[1]

        # Process chapters from 2 onward.
        for i in range(2, n):
            # Current minimum cost to land on chapter i.
            current: int = energy[i] + min(prev1, prev2)

            # Shift the window forward:
            # - old prev1 becomes new prev2
            # - current becomes new prev1
            prev2 = prev1
            prev1 = current

        # After the loop, prev1 stores the minimum cost to reach the last chapter.
        return prev1


if __name__ == "__main__":
    solution = Solution()

    sample_1: List[int] = [3, 2, 4, 1, 5]
    result_1: int = solution.min_energy(sample_1)
    print(f"Energy: {sample_1}")
    print(f"Minimum energy to reach last chapter: {result_1}")
    print("Expected: 8")
    print()

    sample_2: List[int] = [1, 100, 1, 1, 100, 1]
    result_2: int = solution.min_energy(sample_2)
    print(f"Energy: {sample_2}")
    print(f"Minimum energy to reach last chapter: {result_2}")
    print("Expected: 4")
    print()

    optimized_result_1: int = solution.min_energy_optimized(sample_1)
    optimized_result_2: int = solution.min_energy_optimized(sample_2)
    print("Optimized method results:")
    print(f"Sample 1: {optimized_result_1}")
    print(f"Sample 2: {optimized_result_2}")