"""
Title: Minimum Energy to Sync a Split Assembly Line

Problem Description:
A factory has two parallel assembly lanes, lane A and lane B, each processing exactly n stations
from left to right. At station i, the product must be processed on exactly one of the two lanes.
If you choose lane A at station i, you pay energy cost a[i]; if you choose lane B, you pay b[i].

However, the line has synchronization rules. The product state after station i depends on whether
the previous station used the same lane or switched lanes. Switching lanes between consecutive
stations causes a reconfiguration penalty switchCost[i] (for switching between station i-1 and i,
where 1 <= i < n). In addition, some stations are marked as coupled checkpoints: if station i is
a checkpoint, then the lane chosen at station i must be different from the lane chosen at station
i-1 and also different from the lane chosen at station i+1 whenever those neighbors exist. In
other words, a checkpoint forces a local zigzag through that station.

Your task is to compute the minimum total energy needed to process all n stations while satisfying
all checkpoint constraints. If it is impossible, return -1.

Constraints:
- 1 <= n <= 200000
- 0 <= a[i], b[i] <= 10^9
- 0 <= switchCost[i] <= 10^9 for 1 <= i < n
- checkpoint is a binary array of length n, where checkpoint[i] is 1 if station i is a coupled
  checkpoint, else 0
- The answer may exceed 32-bit integer range
"""

from typing import List


class Solution:
    def minimum_energy(
        self,
        a: List[int],
        b: List[int],
        switchCost: List[int],
        checkpoint: List[int],
    ) -> int:
        """
        Compute the minimum total energy needed to process all stations.

        We use dynamic programming over the last chosen lane.
        Let lane 0 mean A and lane 1 mean B.

        A transition from station i-1 to station i is valid if:
        - If checkpoint[i - 1] == 1, then lane[i] must differ from lane[i - 1]
          because station i-1 must differ from its right neighbor.
        - If checkpoint[i] == 1, then lane[i] must differ from lane[i - 1]
          because station i must differ from its left neighbor.

        Therefore, for every adjacent pair (i-1, i):
        - If checkpoint[i - 1] == 1 or checkpoint[i] == 1, then the two lanes must differ.
        - Otherwise, they may be same or different.

        Args:
            a: Energy cost of choosing lane A at each station.
            b: Energy cost of choosing lane B at each station.
            switchCost: Penalty for switching lanes between consecutive stations.
            checkpoint: Binary array marking checkpoint stations.

        Returns:
            Minimum total energy, or -1 if no valid assignment exists.

        Time complexity:
            O(n)

        Space complexity:
            O(1)
        """
        n: int = len(a)

        # Basic input consistency checks.
        # These are not strictly required by many online judges, but they make the
        # function safer and easier to understand for beginners.
        if len(b) != n or len(checkpoint) != n or len(switchCost) != max(0, n - 1):
            return -1

        # Cost of choosing lane A or B at station 0.
        # There is no previous station, so no switching penalty applies here.
        dp_a: int = a[0]
        dp_b: int = b[0]

        # We process stations from left to right.
        # At each step, we compute the best total cost ending at station i on lane A
        # and the best total cost ending at station i on lane B.
        #
        # dp_a = minimum cost for stations [0..i] with station i on lane A
        # dp_b = minimum cost for stations [0..i] with station i on lane B
        #
        # Transition logic:
        # For adjacent stations (i-1, i), if either endpoint is a checkpoint,
        # then the lanes must differ. Otherwise, both same-lane and switch-lane
        # transitions are allowed.
        INF: int = 10**30

        for i in range(1, n):
            # Determine whether the edge between station i-1 and station i
            # is forced to be a switch.
            #
            # Why?
            # - If station i-1 is a checkpoint, it must differ from station i.
            # - If station i is a checkpoint, it must differ from station i-1.
            #
            # So if either is a checkpoint, the pair must be different.
            must_differ: bool = checkpoint[i - 1] == 1 or checkpoint[i] == 1

            # Initialize next-state values to "infinity", meaning currently unreachable.
            next_a: int = INF
            next_b: int = INF

            if must_differ:
                # Only switching is allowed.
                #
                # To end on lane A at station i, station i-1 must have been on lane B.
                # We pay:
                # - previous best cost ending on B
                # - switching penalty for moving from i-1 to i
                # - processing cost of lane A at station i
                if dp_b < INF:
                    next_a = dp_b + switchCost[i - 1] + a[i]

                # To end on lane B at station i, station i-1 must have been on lane A.
                if dp_a < INF:
                    next_b = dp_a + switchCost[i - 1] + b[i]
            else:
                # Both staying on the same lane and switching lanes are allowed.
                #
                # For lane A at station i:
                # 1) Stay on A from previous A: no switch penalty
                # 2) Switch from previous B to A: add switch penalty
                stay_a: int = dp_a + a[i] if dp_a < INF else INF
                switch_to_a: int = dp_b + switchCost[i - 1] + a[i] if dp_b < INF else INF
                next_a = min(stay_a, switch_to_a)

                # For lane B at station i:
                # 1) Stay on B from previous B: no switch penalty
                # 2) Switch from previous A to B: add switch penalty
                stay_b: int = dp_b + b[i] if dp_b < INF else INF
                switch_to_b: int = dp_a + switchCost[i - 1] + b[i] if dp_a < INF else INF
                next_b = min(stay_b, switch_to_b)

            # Move the rolling DP window forward.
            dp_a, dp_b = next_a, next_b

        answer: int = min(dp_a, dp_b)
        return -1 if answer >= INF else answer

    def solve(
        self,
        a: List[int],
        b: List[int],
        switchCost: List[int],
        checkpoint: List[int],
    ) -> int:
        """
        Wrapper method that calls the main dynamic programming solution.

        Args:
            a: Energy cost of choosing lane A at each station.
            b: Energy cost of choosing lane B at each station.
            switchCost: Penalty for switching lanes between consecutive stations.
            checkpoint: Binary array marking checkpoint stations.

        Returns:
            Minimum total energy, or -1 if impossible.

        Time complexity:
            O(n)

        Space complexity:
            O(1)
        """
        return self.minimum_energy(a, b, switchCost, checkpoint)


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the prompt.
    #
    # Important note:
    # If we apply the problem statement literally, the minimum valid cost for this input
    # is 14, achieved by lanes [A, B, A, B]:
    # 3 + 2 + 4 + 3 + 4 + 1 = 17? Let's compute carefully:
    # station costs = 3 + 2 + 4 + 3 = 12
    # switches at 0->1 and 1->2 and 2->3 = 4 + 1 + 5 = 10
    # total = 22
    #
    # But there is an even better valid plan [A, B, A, A]?
    # station costs = 3 + 2 + 4 + 6 = 15
    # switches = 4 + 1 = 5
    # total = 20
    #
    # Also [A, A, B, B] is invalid because station 1 is checkpoint and must differ from station 0.
    #
    # Let's let the algorithm compute the literal interpretation of the rules.
    a1 = [3, 8, 4, 6]
    b1 = [5, 2, 7, 3]
    switch1 = [4, 1, 5]
    checkpoint1 = [0, 1, 0, 0]
    result1 = solution.solve(a1, b1, switch1, checkpoint1)
    print(result1)

    # Example 2 from the prompt.
    #
    # Under the literal local-neighbor rule, [A, B, A] and [B, A, B] are both valid,
    # so the minimum would be 7:
    # station costs = 1 + 1 + 1 = 3
    # switches = 2 + 2 = 4
    # total = 7
    #
    # The prompt says -1, but that contradicts the stated local constraints.
    # We again follow the exact written rule and print the algorithm's result.
    a2 = [1, 1, 1]
    b2 = [1, 1, 1]
    switch2 = [2, 2]
    checkpoint2 = [1, 1, 1]
    result2 = solution.solve(a2, b2, switch2, checkpoint2)
    print(result2)