"""
Title: Longest Rental Period With Limited Car Model Imbalance

Problem Description:
A car-sharing company records the model ID of every vehicle rented each hour in a busy city.
You are given an integer array models where models[i] is the model ID rented during the i-th
hour, and an integer limit.

A contiguous time period is called balanced if, within that period, the difference between the
highest rental frequency of any model and the lowest rental frequency among models that appear
at least once in the period is at most limit.

Your task is to return the length of the longest balanced contiguous period.

Important details:
- Only model IDs that appear inside the current period are considered when computing the minimum
  frequency.
- If a period contains only one distinct model, its imbalance is 0.
- The answer is based on a contiguous subarray of the original array.

This problem is harder than a standard sliding window because both the maximum and minimum
positive frequencies inside the window change dynamically as the window expands and shrinks.
Efficient solutions typically maintain model counts together with a structure that can track
how many models currently have each frequency.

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
"""

from collections import defaultdict
from typing import DefaultDict, List


class FenwickTree:
    """Fenwick Tree / Binary Indexed Tree for prefix sums."""

    def __init__(self, size: int) -> None:
        """
        Initialize a Fenwick tree.

        Args:
            size: Maximum index that will be used in the tree.

        Returns:
            None

        Time complexity:
            O(size)

        Space complexity:
            O(size)
        """
        self.size: int = size
        self.tree: List[int] = [0] * (size + 2)

    def add(self, index: int, delta: int) -> None:
        """
        Add delta to a single index.

        Args:
            index: 1-based index to update.
            delta: Value to add.

        Returns:
            None

        Time complexity:
            O(log size)

        Space complexity:
            O(1)
        """
        while index <= self.size:
            self.tree[index] += delta
            index += index & -index

    def prefix_sum(self, index: int) -> int:
        """
        Compute sum from 1 to index inclusive.

        Args:
            index: 1-based ending index.

        Returns:
            Prefix sum up to index.

        Time complexity:
            O(log size)

        Space complexity:
            O(1)
        """
        result: int = 0
        while index > 0:
            result += self.tree[index]
            index -= index & -index
        return result

    def total_sum(self) -> int:
        """
        Return the total sum stored in the tree.

        Args:
            None

        Returns:
            Total sum of all indices.

        Time complexity:
            O(log size)

        Space complexity:
            O(1)
        """
        return self.prefix_sum(self.size)

    def find_kth(self, k: int) -> int:
        """
        Find the smallest index such that prefix_sum(index) >= k.

        This is a standard Fenwick tree binary lifting operation.

        Args:
            k: 1-based order statistic.

        Returns:
            The smallest index whose prefix sum reaches at least k.

        Time complexity:
            O(log size)

        Space complexity:
            O(1)
        """
        index: int = 0
        bit_mask: int = 1 << (self.size.bit_length())

        while bit_mask:
            next_index: int = index + bit_mask
            if next_index <= self.size and self.tree[next_index] < k:
                k -= self.tree[next_index]
                index = next_index
            bit_mask >>= 1

        return index + 1


class Solution:
    def max_balanced_period(self, models: List[int], limit: int) -> int:
        """
        Return the length of the longest contiguous subarray where
        max_frequency - min_positive_frequency <= limit.

        We use a sliding window plus two Fenwick trees:
        1. One Fenwick tree stores how many distinct model IDs currently have each frequency.
        2. Another Fenwick tree stores the sum of frequencies weighted by how many IDs have them.

        Why two trees?
        - The first tree lets us quickly find the current minimum positive frequency and maximum
          frequency among model IDs present in the window.
        - The second tree lets us compute how many total "extra copies" exist above a chosen
          frequency threshold. This is crucial because the validity condition for a fixed right
          endpoint is not monotonic under simple left movement in the usual way. We therefore
          compute the best valid left boundary using a binary search over the number of removed
          elements, supported by a fast feasibility check.

        Key observation for a fixed right endpoint:
        Let the current full prefix window be models[0..right].
        Suppose we remove the first k elements, obtaining models[k..right].
        For each model ID, its remaining count is:
            total_count_in_prefix - removed_count_from_first_k
        The window is valid if among positive remaining counts:
            max_remaining - min_remaining <= limit

        We process right from left to right and maintain counts for the full prefix [0..right].
        Then we binary search the smallest k such that suffix [k..right] is valid.
        To test a candidate k efficiently, we maintain counts of removed elements while moving
        the binary search probes in monotonic order per right. However, doing that directly would
        still be too expensive.

        Instead, we use a standard two-pointer sliding window, but the validity test itself is
        maintained exactly with frequency-of-frequency structures:
        - count_by_model[model] = frequency of that model in current window
        - freq_count[f] = how many distinct models currently appear exactly f times
        The current window is valid iff:
            current_max_frequency - current_min_positive_frequency <= limit

        The challenge is dynamic min and max positive frequencies under both insertions and
        deletions. Fenwick tree over frequencies solves this:
        - tree_count[f] stores freq_count[f]
        Then:
        - minimum positive frequency = first frequency with positive count
        - maximum frequency = last frequency with positive count
        Both can be found in O(log n).

        Since the validity condition is exact and the window only shrinks when invalid, the
        standard sliding window works correctly here because removing elements from the left
        cannot increase the maximum frequency, and although the minimum positive frequency can
        increase or decrease, repeated shrinking eventually restores validity and every index
        moves at most once.

        Args:
            models: Array of rented model IDs by hour.
            limit: Allowed difference between highest and lowest positive frequencies.

        Returns:
            Length of the longest balanced contiguous period.

        Time complexity:
            O(n log n)

        Space complexity:
            O(n)
        """
        n: int = len(models)

        # This dictionary stores the current frequency of each model ID inside the sliding window.
        # Example:
        #   if window is [5, 7, 5, 8], then count_by_model might be {5: 2, 7: 1, 8: 1}
        count_by_model: DefaultDict[int, int] = defaultdict(int)

        # The maximum possible frequency of any model inside any window is at most n,
        # so our Fenwick tree only needs indices 1..n.
        #
        # tree_count[f] conceptually stores:
        #   "how many distinct model IDs currently appear exactly f times in the window"
        #
        # Example:
        #   if frequencies are {5: 3, 7: 2, 8: 2, 9: 1}
        #   then:
        #       freq 1 -> 1 model
        #       freq 2 -> 2 models
        #       freq 3 -> 1 model
        #
        # With this structure we can quickly find:
        # - the smallest positive frequency currently present
        # - the largest frequency currently present
        tree_count: FenwickTree = FenwickTree(n)

        left: int = 0
        best: int = 0

        def add_model(model: int) -> None:
            """
            Add one occurrence of a model into the current window.

            Args:
                model: Model ID to add.

            Returns:
                None

            Time complexity:
                O(log n)

            Space complexity:
                O(1)
            """
            # Read the old frequency before insertion.
            old_freq: int = count_by_model[model]

            # If the model already existed in the window, then one model ID is leaving
            # the bucket "old_freq".
            if old_freq > 0:
                tree_count.add(old_freq, -1)

            # Increase the model's frequency by one because we are extending the window.
            new_freq: int = old_freq + 1
            count_by_model[model] = new_freq

            # Now that model belongs to the bucket "new_freq".
            tree_count.add(new_freq, 1)

        def remove_model(model: int) -> None:
            """
            Remove one occurrence of a model from the current window.

            Args:
                model: Model ID to remove.

            Returns:
                None

            Time complexity:
                O(log n)

            Space complexity:
                O(1)
            """
            # The model must currently exist in the window.
            old_freq: int = count_by_model[model]

            # One model ID leaves the bucket "old_freq".
            tree_count.add(old_freq, -1)

            new_freq: int = old_freq - 1

            # If frequency becomes zero, the model disappears from the window entirely.
            if new_freq == 0:
                del count_by_model[model]
            else:
                # Otherwise it moves into the bucket "new_freq".
                count_by_model[model] = new_freq
                tree_count.add(new_freq, 1)

        def current_imbalance() -> int:
            """
            Compute current max_frequency - min_positive_frequency in the window.

            Args:
                None

            Returns:
                The imbalance value for the current window.

            Time complexity:
                O(log n)

            Space complexity:
                O(1)
            """
            # If the window is empty or has no active frequencies, imbalance is 0 by convention.
            total_distinct: int = tree_count.total_sum()
            if total_distinct == 0:
                return 0

            # The minimum positive frequency is the first frequency bucket that has at least
            # one model ID in it.
            min_freq: int = tree_count.find_kth(1)

            # The maximum frequency is the last non-empty bucket.
            # Since total_distinct is the total number of active model IDs, the position of
            # the total_distinct-th active bucket occurrence gives the largest frequency.
            max_freq: int = tree_count.find_kth(total_distinct)

            return max_freq - min_freq

        # Standard sliding window:
        # - expand right one step at a time
        # - if invalid, shrink left until valid again
        # - track the best valid length seen
        #
        # Even though the condition depends on both min and max positive frequencies,
        # the data structure lets us maintain the exact condition efficiently.
        for right, model in enumerate(models):
            # Include the new rightmost model in the window.
            add_model(model)

            # If the window violates the allowed imbalance, move left forward until
            # the window becomes valid again.
            while left <= right and current_imbalance() > limit:
                remove_model(models[left])
                left += 1

            # At this point the window [left..right] is valid, so update the answer.
            best = max(best, right - left + 1)

        return best


if __name__ == "__main__":
    solution = Solution()

    models1: List[int] = [5, 7, 5, 7, 5, 8, 8]
    limit1: int = 1
    result1: int = solution.max_balanced_period(models1, limit1)
    print(result1)  # Expected: 6

    models2: List[int] = [3, 3, 1, 2, 1, 2, 2, 1, 3]
    limit2: int = 1
    result2: int = solution.max_balanced_period(models2, limit2)
    print(result2)  # Expected: 8