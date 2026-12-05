"""
Title: Minimum Dock Extensions to Load All Crates

Problem Description:
A shipping company has crates lined up in a fixed order, represented by an integer array
weights, where weights[i] is the weight of the i-th crate. A loading dock can load crates
only from the left end or the right end of the line. In one loading operation, the team
chooses exactly one crate from either end. The dock must maintain a nondecreasing sequence
of loaded weights over time: if the previously loaded crate had weight x, then the next
loaded crate must have weight at least x.

Before loading begins, the company may perform dock extensions. One dock extension allows
the team to permanently skip exactly one crate from either end when that crate becomes
exposed. A skipped crate is removed from the line and is not loaded. The goal is to remove
as few crates as possible so that all remaining crates can be loaded, one by one from either
end, while keeping the loaded sequence nondecreasing.

This is not the same as deleting arbitrary elements from the middle at any time: at every
step, you may only interact with the current leftmost or rightmost remaining crate. An
optimal strategy may alternate between loading from the left and right, and may also choose
to skip some exposed crates.

Return the minimum number of dock extensions required.

Constraints:
- 1 <= weights.length <= 200000
- 1 <= weights[i] <= 1000000000
- You must design an algorithm efficient enough for large inputs.
"""

from typing import List


class Solution:
    def minimumDockExtensions(self, weights: List[int]) -> int:
        """
        Compute the minimum number of exposed-end skips needed so that the remaining crates
        can be loaded from the two ends in nondecreasing order.

        Key insight:
        Any set of crates that can be loaded without skips must form a contiguous block
        [l..r] that can be removed by repeatedly taking one of its ends while producing a
        nondecreasing sequence. Therefore, the answer is:

            n - (maximum size of a contiguous block that is "two-end nondecreasing removable")

        A contiguous block [l..r] is removable exactly when there exists some split point k
        such that:
        - weights[l..k] is nondecreasing
        - weights[r], weights[r-1], ..., weights[k+1] is nondecreasing
          which is equivalent to weights[k+1..r] being nonincreasing in normal left-to-right order
        - and the last value taken from the left part is <= the first value taken from the right part,
          i.e. weights[k] <= weights[r] (when both parts are non-empty)

        We precompute:
        - inc_end[i]: the farthest index j >= i such that weights[i..j] is nondecreasing
        - dec_start[i]: the farthest index j <= i such that weights[j..i] is nonincreasing

        Then for each possible right endpoint r, we find the earliest left endpoint l such that
        [l..r] is removable. This can be done with a monotone pointer over candidate split points.

        Args:
            weights: List of crate weights.

        Returns:
            Minimum number of dock extensions (skips).

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(weights)

        # Trivial case:
        # A single crate can always be loaded directly, so no skip is needed.
        if n <= 1:
            return 0

        # ---------------------------------------------------------------------
        # Step 1: Precompute maximal nondecreasing runs starting at each index.
        #
        # inc_end[i] = largest j such that weights[i..j] is nondecreasing.
        #
        # Example:
        # weights = [1, 2, 2, 1, 3]
        # inc_end might be [2, 2, 2, 4, 4]
        #
        # Why this helps:
        # If we choose a split point k and want to load the left part [l..k] from left to right,
        # then that segment must be nondecreasing. This is equivalent to saying k <= inc_end[l].
        # ---------------------------------------------------------------------
        inc_end: List[int] = [0] * n
        inc_end[n - 1] = n - 1

        for i in range(n - 2, -1, -1):
            if weights[i] <= weights[i + 1]:
                inc_end[i] = inc_end[i + 1]
            else:
                inc_end[i] = i

        # ---------------------------------------------------------------------
        # Step 2: Precompute maximal nonincreasing runs ending at each index.
        #
        # dec_start[i] = smallest j such that weights[j..i] is nonincreasing.
        #
        # Example:
        # weights = [5, 4, 4, 6, 3]
        # dec_start might be [0, 0, 0, 3, 3]
        #
        # Why this helps:
        # If we want to load the right part [k+1..r] from right to left, then the sequence
        # produced is weights[r], weights[r-1], ..., weights[k+1]. For that sequence to be
        # nondecreasing, the original segment [k+1..r] must be nonincreasing.
        # This is equivalent to saying dec_start[r] <= k + 1.
        # ---------------------------------------------------------------------
        dec_start: List[int] = [0] * n
        dec_start[0] = 0

        for i in range(1, n):
            if weights[i - 1] >= weights[i]:
                dec_start[i] = dec_start[i - 1]
            else:
                dec_start[i] = i

        # ---------------------------------------------------------------------
        # Step 3: Build the list of candidate split positions k.
        #
        # For a fixed left endpoint l, valid split points k for the left-loaded part satisfy:
        #   l <= k <= inc_end[l]
        #
        # For a fixed right endpoint r, valid split points k for the right-loaded part satisfy:
        #   k >= dec_start[r] - 1
        #
        # Also, if both sides are non-empty, we need:
        #   weights[k] <= weights[r]
        #
        # We will scan right endpoints r from left to right and maintain a pointer over
        # candidate split points. The candidate split points are simply indices 0..n-1.
        #
        # The important monotonicity:
        # - dec_start[r] - 1 is nondecreasing as r increases
        # - weights[r] changes, but we can still maintain a pointer because we are interested
        #   in the earliest feasible left endpoint, and the structure below reduces the problem
        #   to checking a best split for each r in O(1) amortized.
        # ---------------------------------------------------------------------

        # ---------------------------------------------------------------------
        # Step 4: For each possible split point k, determine the earliest left endpoint l
        # such that [l..k] is nondecreasing.
        #
        # Since [l..k] must be nondecreasing, l must lie inside the maximal nondecreasing run
        # that ends at k. Let:
        #   inc_start[k] = smallest l such that weights[l..k] is nondecreasing
        #
        # This is the symmetric counterpart of inc_end.
        # ---------------------------------------------------------------------
        inc_start: List[int] = [0] * n
        inc_start[0] = 0

        for i in range(1, n):
            if weights[i - 1] <= weights[i]:
                inc_start[i] = inc_start[i - 1]
            else:
                inc_start[i] = i

        # ---------------------------------------------------------------------
        # Step 5: We now compute the maximum removable contiguous block length.
        #
        # A block [l..r] is removable if there exists k with l <= k <= r such that:
        #   1) [l..k] is nondecreasing  -> l >= inc_start[k]
        #   2) [k+1..r] is nonincreasing -> k >= dec_start[r] - 1
        #   3) If k < r, then weights[k] <= weights[r]
        #
        # There are two special cases:
        #   - Entire block loaded only from the left:
        #       [l..r] nondecreasing
        #   - Entire block loaded only from the right:
        #       [l..r] nonincreasing
        #
        # We handle all cases uniformly:
        #   - k = r means only-left loading, requiring [l..r] nondecreasing
        #   - k = l-1 would mean only-right loading, which is easier to handle separately
        #
        # We therefore compute:
        #   best = max(
        #       longest nondecreasing subarray,
        #       longest nonincreasing subarray,
        #       longest mixed block with non-empty left and right parts
        #   )
        # ---------------------------------------------------------------------

        best_keep: int = 1

        # Longest purely left-loaded block = longest nondecreasing contiguous subarray.
        i: int = 0
        while i < n:
            j: int = inc_end[i]
            best_keep = max(best_keep, j - i + 1)
            i = j + 1

        # Longest purely right-loaded block = longest nonincreasing contiguous subarray.
        i = 0
        while i < n:
            j = i
            while j + 1 < n and weights[j] >= weights[j + 1]:
                j += 1
            best_keep = max(best_keep, j - i + 1)
            i = j + 1

        # ---------------------------------------------------------------------
        # Step 6: Mixed case.
        #
        # For each right endpoint r, we need a split point k < r such that:
        #   - [k+1..r] is nonincreasing  => k >= dec_start[r] - 1
        #   - and weights[k] <= weights[r]
        #
        # Among all such k, the best left endpoint is inc_start[k], giving block length:
        #   r - inc_start[k] + 1
        #
        # So for each r, we want:
        #   minimize inc_start[k] among k in [dec_start[r]-1, r-1] with weights[k] <= weights[r]
        #
        # This is a range query with a value constraint. To keep the solution O(n), we use
        # a monotone stack-like structure over increasing weights while tracking the minimum
        # inc_start seen so far among currently valid k.
        #
        # Because k must also satisfy k >= dec_start[r] - 1, the valid window's left boundary
        # moves only to the right as r increases. That allows a standard two-pointer / deque
        # style maintenance.
        #
        # We maintain candidate indices k in the current valid window, grouped by increasing
        # weights, and for each weight frontier we keep the minimum inc_start.
        #
        # To support efficient deletions from the left boundary and queries by weights[k] <= weights[r],
        # we coordinate-compress weights and use a Fenwick tree for prefix minimum.
        # ---------------------------------------------------------------------

        # Coordinate compression of weights so Fenwick tree can index them.
        sorted_unique: List[int] = sorted(set(weights))

        def compress(value: int) -> int:
            """
            Map an original weight value to a 1-based compressed coordinate.

            Args:
                value: Original weight.

            Returns:
                1-based compressed index.

            Time complexity:
                O(log n)

            Space complexity:
                O(1)
            """
            left: int = 0
            right: int = len(sorted_unique) - 1
            while left <= right:
                mid: int = (left + right) // 2
                if sorted_unique[mid] < value:
                    left = mid + 1
                elif sorted_unique[mid] > value:
                    right = mid - 1
                else:
                    return mid + 1
            return left + 1

        class FenwickMin:
            """
            Fenwick tree variant for prefix minimum queries with rebuild support.

            This structure stores, for each compressed weight, the minimum inc_start among
            active split points having that exact weight. Since we also need deletions, we
            keep per-weight stacks/counters externally and rebuild Fenwick values by point updates.

            The Fenwick tree itself supports:
            - update(index, value): tree[index] = min(tree[index], value)
            - query(index): minimum value over [1..index]

            Because deletions cannot be handled directly by a standard Fenwick min tree,
            we pair it with exact per-weight current minima and occasionally rebuild from
            scratch in linear total amortized time over blocks. However, to keep the code
            simple and still efficient enough in practice, we instead use a segment tree below.
            """
            pass

        # ---------------------------------------------------------------------
        # Step 7: Segment tree for "minimum inc_start among active k with weight <= current".
        #
        # We need:
        #   - insert a split point k into the active window
        #   - remove a split point k when it leaves the active window
        #   - query the minimum inc_start among active points whose weight <= weights[r]
        #
        # We use:
        #   - compressed weights
        #   - for each compressed weight, a multiset represented by a stack of counts of inc_start
        #     via a small list + lazy heap
        #   - a segment tree over compressed weights storing the current minimum inc_start
        #
        # Each index k enters and leaves the active window exactly once, so total complexity
        # remains O(n log n).
        # ---------------------------------------------------------------------
        import heapq

        m: int = len(sorted_unique)

        # For each compressed weight, maintain:
        # - add_heap: min-heap of active inc_start values
        # - del_heap: min-heap of values scheduled for deletion
        add_heaps: List[List[int]] = [[] for _ in range(m + 1)]
        del_heaps: List[List[int]] = [[] for _ in range(m + 1)]

        size: int = 1
        while size < m:
            size <<= 1

        seg: List[int] = [10**18] * (2 * size)

        def clean_bucket(pos: int) -> int:
            """
            Remove lazily deleted values from a weight bucket and return its current minimum.

            Args:
                pos: 1-based compressed weight position.

            Returns:
                Current minimum inc_start in that bucket, or INF if empty.

            Time complexity:
                Amortized O(log n)
            Space complexity:
                O(1) extra
            """
            add_heap: List[int] = add_heaps[pos]
            remove_heap: List[int] = del_heaps[pos]

            while add_heap and remove_heap and add_heap[0] == remove_heap[0]:
                heapq.heappop(add_heap)
                heapq.heappop(remove_heap)

            if add_heap:
                return add_heap[0]
            return 10**18

        def seg_set(pos: int, value: int) -> None:
            """
            Set the segment tree leaf for one compressed weight to the given value.

            Args:
                pos: 1-based compressed weight position.
                value: Minimum inc_start currently active for that weight.

            Returns:
                None

            Time complexity:
                O(log m)

            Space complexity:
                O(1)
            """
            idx: int = pos - 1 + size
            seg[idx] = value
            idx //= 2
            while idx >= 1:
                seg[idx] = min(seg[2 * idx], seg[2 * idx + 1])
                idx //= 2

        def activate(k: int) -> None:
            """
            Add split point k to the active window.

            Args:
                k: Split index.

            Returns:
                None

            Time complexity:
                O(log n)

            Space complexity:
                O(1) extra
            """
            pos: int = compress(weights[k])
            heapq.heappush(add_heaps[pos], inc_start[k])
            seg_set(pos, clean_bucket(pos))

        def deactivate(k: int) -> None:
            """
            Remove split point k from the active window.

            Args:
                k: Split index.

            Returns:
                None

            Time complexity:
                O(log n)

            Space complexity:
                O(1) extra
            """
            pos: int = compress(weights[k])
            heapq.heappush(del_heaps[pos], inc_start[k])
            seg_set(pos, clean_bucket(pos))

        def query_prefix_min(right_pos: int) -> int:
            """
            Query the minimum active inc_start among compressed weights in [1..right_pos].

            Args:
                right_pos: Right boundary in compressed coordinates.

            Returns:
                Minimum inc_start among active split points with weight <= threshold,
                or INF if none exists.

            Time complexity:
                O(log m)

            Space complexity:
                O(1)
            """
            left_idx: int = size
            right_idx: int = right_pos - 1 + size
            result: int = 10**18

            while left_idx <= right_idx:
                if left_idx % 2 == 1:
                    result = min(result, seg[left_idx])
                    left_idx += 1
                if right_idx % 2 == 0:
                    result = min(result, seg[right_idx])
                    right_idx -= 1
                left_idx //= 2
                right_idx //= 2

            return result

        # Active window of split points k for current r:
        # valid k satisfy k in [dec_start[r] - 1, r - 1]
        left_k: int = 0
        right_k: int = -1

        for r in range(n):
            needed_left: int = dec_start[r] - 1

            # Expand right boundary so all k <= r-1 are active.
            while right_k < r - 1:
                right_k += 1
                activate(right_k)

            # Shrink left boundary so all k < dec_start[r]-1 are removed.
            while left_k < needed_left:
                deactivate(left_k)
                left_k += 1

            # Query best mixed block ending at r.
            # We need weights[k] <= weights[r].
            pos_r: int = compress(weights[r])
            best_left_start: int = query_prefix_min(pos_r)

            if best_left_start != 10**18:
                best_keep = max(best_keep, r - best_left_start + 1)

        # ---------------------------------------------------------------------
        # Final answer:
        # We keep the largest removable contiguous block and skip everything else.
        # Since skipped crates can always be removed from exposed ends before touching
        # the kept block, this number of skips is achievable.
        # ---------------------------------------------------------------------
        return n - best_keep


if __name__