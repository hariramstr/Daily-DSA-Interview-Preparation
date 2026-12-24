"""
Title: Minimum Cost to Align a Beacon Strip With Mirror Pairing

Problem Description:
A security team maintains a linear strip of beacons represented by a binary string `s`
of length `n`, where `s[i] = '1'` means beacon `i` is ON and `s[i] = '0'` means it is OFF.

The strip must be reconfigured so that every beacon is paired with its mirrored position:
for every index `i`, the final state at position `i` must equal the final state at
position `n - 1 - i`. In other words, the final string must be a palindrome.

Allowed operations:
1. Flip beacon `i` (change `0` to `1` or `1` to `0`) with cost `flipCost[i]`.
2. Delete beacon `i` from the strip with cost `deleteCost[i]`.
   After deletion, the remaining beacons close the gap and form a shorter strip.
3. Keep beacon `i` unchanged with cost `0`.

Task:
Compute the minimum total cost required to transform `s` into any palindrome,
including a palindrome of smaller length after deletions. The relative order of
undeleted beacons must remain unchanged.

Constraints:
- 1 <= n <= 300
- s.length == n
- s[i] is either '0' or '1'
- 0 <= flipCost[i], deleteCost[i] <= 10^9
- The answer fits in a 64-bit signed integer
"""

from typing import List


class Solution:
    def _pair_cost(self, left_char: str, right_char: str, left_flip: int, right_flip: int) -> int:
        """
        Compute the minimum cost to keep two characters and make them equal.

        We are NOT deleting either character in this helper.
        We only decide whether to flip none / left / right / both so that
        the final two characters are identical.

        Because the alphabet is binary {'0', '1'}, the logic is simple:
        - If the two characters are already equal, cost is 0.
        - If they differ, exactly one of them must be flipped to make them equal.
          Flipping both would still keep them different, so that is never useful.

        Args:
            left_char: Character at the left side.
            right_char: Character at the right side.
            left_flip: Flip cost for the left character.
            right_flip: Flip cost for the right character.

        Returns:
            Minimum cost to make the two kept characters equal.

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        if left_char == right_char:
            return 0
        return min(left_flip, right_flip)

    def min_cost_to_palindrome(self, s: str, flip_cost: List[int], delete_cost: List[int]) -> int:
        """
        Compute the minimum total cost to transform the string into any palindrome.

        Dynamic programming idea:
        Let dp[i][j] be the minimum cost to transform the substring s[i..j]
        into a palindrome.

        For substring s[i..j], we have three meaningful choices:
        1. Delete s[i], then solve s[i+1..j]
        2. Delete s[j], then solve s[i..j-1]
        3. Keep both ends, pay the minimum cost to make s[i] and s[j] equal
           using flips only, then solve s[i+1..j-1]

        Why this works:
        In any final palindrome formed from s[i..j], the first surviving character
        and the last surviving character must match each other.
        For the current outermost characters, either one of them is deleted,
        or both survive and are matched together.
        This gives an optimal substructure and leads directly to interval DP.

        Base cases:
        - Empty substring: cost 0
        - Single character: already a palindrome, cost 0

        Args:
            s: Original binary string.
            flip_cost: flip_cost[i] is the cost to flip s[i].
            delete_cost: delete_cost[i] is the cost to delete s[i].

        Returns:
            Minimum total cost as an integer.

        Time complexity:
            O(n^2), because we fill an n x n DP table and each state is O(1)

        Space complexity:
            O(n^2), for the DP table
        """
        n: int = len(s)

        # dp[i][j] will store the minimum cost to convert substring s[i..j]
        # into a palindrome.
        #
        # Important note:
        # We only need values where i <= j.
        # For convenience, we allocate the full n x n table.
        dp: List[List[int]] = [[0] * n for _ in range(n)]

        # We process substrings by increasing length.
        #
        # Why increasing length?
        # Because dp[i][j] depends on:
        # - dp[i + 1][j]
        # - dp[i][j - 1]
        # - dp[i + 1][j - 1]
        #
        # All of those correspond to strictly smaller substrings,
        # so they must be computed first.
        for length in range(2, n + 1):
            for i in range(0, n - length + 1):
                j: int = i + length - 1

                # Option 1:
                # Delete the left character s[i].
                #
                # After deleting s[i], the remaining problem is exactly the substring
                # s[i+1..j], because deletion closes the gap and preserves order.
                cost_delete_left: int = delete_cost[i] + dp[i + 1][j]

                # Option 2:
                # Delete the right character s[j].
                #
                # Symmetric to deleting the left character.
                cost_delete_right: int = delete_cost[j] + dp[i][j - 1]

                # Option 3:
                # Keep both ends and make them equal using flips if necessary.
                #
                # Once the two ends are made equal, the inside substring s[i+1..j-1]
                # must also be transformed into a palindrome.
                #
                # For length == 2, the inside substring is empty, so its cost is 0.
                inside_cost: int = dp[i + 1][j - 1] if i + 1 <= j - 1 else 0
                cost_match_both: int = self._pair_cost(
                    s[i],
                    s[j],
                    flip_cost[i],
                    flip_cost[j],
                ) + inside_cost

                # The optimal answer for this interval is the best among the three choices.
                dp[i][j] = min(cost_delete_left, cost_delete_right, cost_match_both)

        # If n == 0 this would be 0, but constraints guarantee n >= 1.
        # For a single character string, dp[0][0] is already 0.
        return dp[0][n - 1]


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    s1 = "10010"
    flip_cost1 = [4, 1, 7, 3, 2]
    delete_cost1 = [5, 6, 2, 8, 4]
    result1 = solution.min_cost_to_palindrome(s1, flip_cost1, delete_cost1)
    print(result1)  # Expected: 0

    # Example 2
    s2 = "101001"
    flip_cost2 = [3, 8, 2, 5, 1, 4]
    delete_cost2 = [6, 3, 7, 2, 9, 5]
    result2 = solution.min_cost_to_palindrome(s2, flip_cost2, delete_cost2)
    print(result2)  # Expected: 4