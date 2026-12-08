"""
Title: Minimum Downtime to Patch Service Clusters

Problem Description:
A company runs n service clusters in a fixed left-to-right order. You must patch every
cluster exactly once. Patching cluster i alone causes downtime cost downtime[i]. To reduce
repeated setup work, you are allowed to patch consecutive clusters as a batch. If you patch
clusters j through i together in one batch, the total downtime for that batch is:

    max(downtime[j], downtime[j+1], ..., downtime[i]) + setupCost

In other words, a batch pays one shared setup cost plus the largest downtime among clusters
inside that batch.

Your task is to compute the minimum total downtime needed to patch all clusters.

You may split the array into any number of non-empty contiguous batches. Every cluster must
belong to exactly one batch, and batches cannot overlap or reorder clusters.

Return the minimum possible total downtime.

Constraints:
- 1 <= n <= 1000
- 1 <= downtime[i] <= 10^6
- 0 <= setupCost <= 10^6
- The answer fits in a 64-bit signed integer.
"""

from typing import List


class Solution:
    def minimum_total_downtime(self, downtime: List[int], setupCost: int) -> int:
        """
        Compute the minimum total downtime by partitioning the array into contiguous batches.

        We use dynamic programming where:
        - dp[i] = minimum total downtime needed to patch the first i clusters
        - dp[0] = 0 because patching zero clusters costs nothing

        For each ending position i, we try every possible starting position j for the final
        batch. The final batch is downtime[j..i-1]. Its cost is:
            max(downtime[j..i-1]) + setupCost

        Then:
            dp[i] = min(dp[j] + batch_cost) for all 0 <= j < i

        Args:
            downtime: List of downtime values for each cluster.
            setupCost: Shared setup cost paid once per batch.

        Returns:
            The minimum possible total downtime.

        Time complexity:
            O(n^2), because for each ending position we scan backward through all possible
            starting positions.

        Space complexity:
            O(n), for the dynamic programming array.
        """
        n: int = len(downtime)

        # dp[i] will store the minimum cost to patch the first i clusters.
        #
        # Important indexing note:
        # - The clusters themselves are stored in downtime[0] through downtime[n - 1].
        # - dp uses a "prefix length" interpretation:
        #     dp[0] -> cost for patching no clusters
        #     dp[1] -> cost for patching downtime[0]
        #     dp[2] -> cost for patching downtime[0:2]
        #     ...
        #     dp[n] -> cost for patching all clusters
        #
        # We initialize all values to a very large number because we want to minimize them.
        # Using float("inf") is a common and clear way to represent "not computed / very bad".
        dp: List[int] = [float("inf")] * (n + 1)

        # Base case:
        # If there are no clusters to patch, the total downtime is 0.
        dp[0] = 0

        # We now build answers from smaller prefixes to larger prefixes.
        #
        # Outer loop meaning:
        # i is the number of clusters covered so far.
        # So we are computing dp[i], the best answer for the first i clusters.
        for i in range(1, n + 1):
            # We will consider every possible final batch that ends at cluster i - 1.
            #
            # Example:
            # If i = 4, then we are solving for downtime[0..3].
            # The last batch could be:
            # - just cluster 3
            # - clusters 2..3
            # - clusters 1..3
            # - clusters 0..3
            #
            # To evaluate these efficiently, we scan j backward and keep track of the maximum
            # downtime in the current candidate batch downtime[j..i-1].
            current_batch_max: int = 0

            # j is the starting index of the final batch.
            # We move backward from i - 1 down to 0.
            for j in range(i - 1, -1, -1):
                # Expand the candidate batch to include downtime[j].
                #
                # Because we are moving j backward one step at a time, the batch grows from:
                # downtime[i-1..i-1]
                # downtime[i-2..i-1]
                # downtime[i-3..i-1]
                # ...
                #
                # Instead of recomputing max(downtime[j..i-1]) from scratch each time,
                # we update it incrementally:
                # current_batch_max = max(previous_batch_max, downtime[j])
                #
                # This is a key optimization that keeps the solution O(n^2) instead of O(n^3).
                current_batch_max = max(current_batch_max, downtime[j])

                # Cost of making clusters j through i - 1 one single batch:
                # largest downtime in that batch + one setup cost
                batch_cost: int = current_batch_max + setupCost

                # If we choose j..i-1 as the final batch, then:
                # - the first j clusters must already be optimally patched, costing dp[j]
                # - then we add the cost of this final batch
                candidate_total: int = dp[j] + batch_cost

                # Keep the best (minimum) total cost among all possible choices of j.
                if candidate_total < dp[i]:
                    dp[i] = candidate_total

        # dp[n] is the answer for all n clusters.
        return dp[n]


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the prompt:
    # downtime = [4, 2, 7, 3], setupCost = 2
    #
    # Check the best partition:
    # - All together: max(4,2,7,3) + 2 = 7 + 2 = 9
    # This is better than splitting into multiple batches.
    #
    # So the correct answer is 9.
    downtime1: List[int] = [4, 2, 7, 3]
    setup_cost1: int = 2
    result1: int = solution.minimum_total_downtime(downtime1, setup_cost1)
    print("Example 1 Result:", result1)  # Expected: 9

    # Example 2 from the prompt:
    # downtime = [1, 10, 1, 10], setupCost = 3
    #
    # Check the best partition:
    # - All together: max(1,10,1,10) + 3 = 10 + 3 = 13
    # Any split would pay setup cost more than once, so it cannot do better here.
    #
    # Therefore the correct answer is 13.
    #
    # Note:
    # The prompt's stated output "16" is inconsistent with its own explanation.
    # The explanation correctly shows that patching all together costs 13, which is minimal.
    downtime2: List[int] = [1, 10, 1, 10]
    setup_cost2: int = 3
    result2: int = solution.minimum_total_downtime(downtime2, setup_cost2)
    print("Example 2 Result:", result2)  # Expected: 13

    # Additional small sanity checks for beginners:
    # Single cluster must be one batch.
    downtime3: List[int] = [5]
    setup_cost3: int = 4
    result3: int = solution.minimum_total_downtime(downtime3, setup_cost3)
    print("Single Cluster Result:", result3)  # Expected: 9

    # If setup cost is 0, grouping everything together is often best because
    # one batch costs only the maximum of the whole array.
    downtime4: List[int] = [3, 1, 6, 2]
    setup_cost4: int = 0
    result4: int = solution.minimum_total_downtime(downtime4, setup_cost4)
    print("Zero Setup Cost Result:", result4)  # Expected: 6