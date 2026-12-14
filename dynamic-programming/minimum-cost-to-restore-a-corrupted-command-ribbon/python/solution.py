"""
Title: Minimum Cost to Restore a Corrupted Command Ribbon

Problem Description:
A robotics lab stores movement instructions on a long command ribbon. Each cell of the
ribbon should contain one of the characters 'L', 'R', or 'S', representing turn left,
turn right, or stay straight. Due to transmission damage, some cells are corrupted and
appear as '?'. You are given a string `ribbon` of length `n` consisting of 'L', 'R',
'S', and '?'. You are also given a 3 x 3 integer matrix `cost`, where `cost[a][b]` is
the transition penalty for placing command `b` immediately after command `a`. The
commands are indexed in the order L=0, R=1, S=2.

Your task is to replace every '?' with one of the three commands so that the total
transition penalty of the final ribbon is minimized. The total penalty is the sum of
penalties for every adjacent pair in the final string. Fixed characters cannot be
changed. Return the minimum possible total penalty.

For example, if the final ribbon is `LRSL`, the total cost is:
cost[L][R] + cost[R][S] + cost[S][L]

This is a global optimization problem: choosing the cheapest character for one position
may force expensive transitions later, so greedy methods do not work in general.

Constraints:
- 1 <= n <= 200000
- ribbon[i] is one of 'L', 'R', 'S', '?'
- cost.length == 3
- cost[i].length == 3
- 0 <= cost[i][j] <= 10^9
- The answer fits in a 64-bit signed integer
"""

from typing import List


class Solution:
    def _allowed_states(self, ch: str) -> List[int]:
        """
        Return the list of command indices allowed for a ribbon character.

        Args:
            ch: A single character from the ribbon: 'L', 'R', 'S', or '?'.

        Returns:
            A list of valid command indices using the mapping:
            L -> 0, R -> 1, S -> 2.

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        if ch == 'L':
            return [0]
        if ch == 'R':
            return [1]
        if ch == 'S':
            return [2]
        return [0, 1, 2]

    def minimum_cost(self, ribbon: str, cost: List[List[int]]) -> int:
        """
        Compute the minimum total transition penalty after replacing all '?' characters.

        This uses dynamic programming over the ribbon from left to right.
        At each position, we track the minimum total penalty if the current position
        ends with command L, R, or S.

        Args:
            ribbon: The input ribbon string containing 'L', 'R', 'S', and '?'.
            cost: A 3x3 matrix where cost[a][b] is the penalty for transition a -> b.

        Returns:
            The minimum possible total transition penalty.

        Time complexity:
            O(n), because for each of n positions we process at most 3 current states
            and 3 previous states, which is a constant amount of work.

        Space complexity:
            O(1), excluding the input, because we only keep DP values for the previous
            and current positions.
        """
        n: int = len(ribbon)

        # If the ribbon has only one character, there are no adjacent pairs.
        # Therefore, no transition penalty exists, and the answer is always 0
        # as long as we can place some valid character there (which we always can).
        if n <= 1:
            return 0

        # We use a very large number to represent "impossible" states.
        # Since costs are non-negative and the answer fits in 64-bit signed integer,
        # this large sentinel is safe for comparisons.
        inf: int = 10**30

        # DP meaning:
        # prev_dp[x] = minimum total cost for positions [0..i-1]
        #              such that position i-1 is assigned command x.
        #
        # We initialize for position 0.
        # There is no transition cost yet because no adjacent pair exists before index 0.
        prev_dp: List[int] = [inf, inf, inf]
        for state in self._allowed_states(ribbon[0]):
            prev_dp[state] = 0

        # Process positions 1 through n-1.
        for i in range(1, n):
            # curr_dp[y] will store the minimum total cost for positions [0..i]
            # such that position i is assigned command y.
            curr_dp: List[int] = [inf, inf, inf]

            # Determine which commands are allowed at the current ribbon position.
            # If ribbon[i] is fixed, only one state is allowed.
            # If ribbon[i] is '?', all three states are allowed.
            allowed_current: List[int] = self._allowed_states(ribbon[i])

            # For every allowed current command y, try all possible previous commands x.
            # Transition cost added is cost[x][y].
            for y in allowed_current:
                best_for_y: int = inf

                # Try coming from previous command x.
                # Since there are only 3 possible commands, this loop is constant time.
                for x in range(3):
                    if prev_dp[x] == inf:
                        # This previous state was impossible, so skip it.
                        continue

                    candidate: int = prev_dp[x] + cost[x][y]
                    if candidate < best_for_y:
                        best_for_y = candidate

                curr_dp[y] = best_for_y

            # Move current row into previous row for the next iteration.
            prev_dp = curr_dp

        # The final answer is the minimum cost among all valid ending commands
        # at the last position.
        return min(prev_dp)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    # ribbon = "L?S?"
    # cost = [[5,1,4],[2,3,6],[7,2,1]]
    #
    # Let's verify carefully:
    # Position 0 is L.
    # Position 1 can be L/R/S.
    # Position 2 is S.
    # Position 3 can be L/R/S.
    #
    # We want minimum of:
    # cost[pos0][pos1] + cost[pos1][pos2] + cost[pos2][pos3]
    #
    # Try all choices for ?:
    # L L S L = 5 + 4 + 7 = 16
    # L L S R = 5 + 4 + 2 = 11
    # L L S S = 5 + 4 + 1 = 10
    # L R S L = 1 + 6 + 7 = 14
    # L R S R = 1 + 6 + 2 = 9
    # L R S S = 1 + 6 + 1 = 8
    # L S S L = 4 + 1 + 7 = 12
    # L S S R = 4 + 1 + 2 = 7
    # L S S S = 4 + 1 + 1 = 6
    #
    # So the true minimum is 6, achieved by "LSSS".
    # The problem statement's sample explanation contains inconsistent arithmetic,
    # but the algorithm correctly computes the true minimum from the given matrix.
    ribbon1 = "L?S?"
    cost1 = [
        [5, 1, 4],
        [2, 3, 6],
        [7, 2, 1],
    ]
    print(solution.minimum_cost(ribbon1, cost1))  # Expected by actual computation: 6

    # Example 2
    # ribbon = "??"
    # There is exactly one adjacent pair.
    # We choose the ordered pair with minimum cost in the matrix.
    # Matrix:
    # [8,2,5]
    # [1,7,4]
    # [3,6,9]
    # Minimum is 1 at R -> L.
    ribbon2 = "??"
    cost2 = [
        [8, 2, 5],
        [1, 7, 4],
        [3, 6, 9],
    ]
    print(solution.minimum_cost(ribbon2, cost2))  # Expected: 1

    # Additional small sanity checks
    print(solution.minimum_cost("L", cost1))      # Expected: 0
    print(solution.minimum_cost("LS", cost1))     # Expected: cost[L][S] = 4
    print(solution.minimum_cost("???", cost2))    # Valid test for all unknowns