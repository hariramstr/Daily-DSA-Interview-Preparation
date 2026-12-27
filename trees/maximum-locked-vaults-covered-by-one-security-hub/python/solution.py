"""
Maximum Locked Vaults Covered by One Security Hub

Problem Description:
A company stores sensitive assets in a hierarchical facility represented as a rooted tree
with nodes labeled from 0 to n - 1. Node 0 is the main entrance (the root). Each node is
either a regular room or a locked vault. You are given the parent-child structure of the
tree and a binary array locked where locked[i] = 1 means node i is a locked vault, and
0 means it is not.

The company wants to install exactly one high-security control hub at some node u.
A hub placed at u protects every locked vault x such that:
1. x is inside the subtree of u, and
2. the distance from u to x is at most k.

So for every node u, we must count how many locked nodes exist among descendants of u
(including u itself) whose depth relative to u is at most k, and return the maximum such
count over all possible hub placements.

Constraints:
- 1 <= n <= 2 * 10^5
- 0 <= k <= n - 1
- parent.length == n
- parent[0] == -1
- For every i > 0, 0 <= parent[i] < n
- locked.length == n
- locked[i] is either 0 or 1
- The input always forms a valid rooted tree

Key Insight:
For a node u, descendants within distance k are exactly the nodes in u's subtree whose
absolute depth is in the range [depth[u], depth[u] + k].

If we perform an Euler tour of the tree, every subtree becomes one contiguous interval
[tin[u], tout[u]] in Euler order. Therefore, for a fixed depth d, if we know all locked
nodes at depth d and their Euler entry times, then we can count how many of them lie in
u's subtree using binary search on that sorted list.

Thus, for each node u:
answer_for_u = sum over depths d from depth[u] to depth[u] + k of
               (# locked nodes at depth d whose tin is in [tin[u], tout[u]])

To make this efficient for all nodes, we use the "DSU on tree" / "small-to-large" idea:
- Each subtree returns a dictionary:
  depth -> sorted list of tin values of locked nodes in that subtree at that depth
- When combining children, we always merge the smaller dictionary into the larger one
- For the current node u, after all children are merged, we insert u itself if locked
- Then we compute the number of locked nodes in the merged subtree whose depth is
  at most depth[u] + k

Because each depth bucket list remains sorted in Euler order and subtrees occupy contiguous
Euler intervals, the count for node u is simply the total size of all lists for depths
<= depth[u] + k inside its own merged subtree dictionary.

Even better: since the dictionary already represents only nodes inside u's subtree,
we do not need subtree-range binary searches during the DFS merge phase. We only need
to count how many locked nodes in the merged dictionary have depth <= depth[u] + k.

To support that efficiently, each subtree structure stores:
- buckets: depth -> list of locked nodes at that exact depth in this subtree
- fenwick-like summary is not necessary
Instead, we maintain:
- a sorted list of depths present
- counts per depth
But merging sorted depth structures repeatedly is expensive.

A cleaner and efficient approach:
Use Euler tour + offline processing by depth with a Fenwick tree.

For each node u, we need count of locked descendants x such that:
- x in subtree(u)
- depth[x] <= depth[u] + k

This equals:
prefix_query(subtree(u), max_depth = depth[u] + k)

If we process locked nodes in increasing depth and activate them in a Fenwick tree over
Euler positions, then for each node u we can answer:
number of active locked nodes in subtree(u)
when all locked nodes with depth <= depth[u] + k are active.

So:
- Compute depth, tin, tout by DFS
- Create nodes sorted by threshold = depth[u] + k
- Create locked nodes sorted by depth
- Sweep through thresholds, activating locked nodes whose depth <= threshold
- Query Fenwick on subtree interval [tin[u], tout[u]]
- Take maximum over all u

This is O(n log n), which is fast enough for n up to 2 * 10^5.
"""

from typing import List, Tuple


class FenwickTree:
    """Fenwick Tree / Binary Indexed Tree for point updates and prefix/range sums.

    Args:
        size: Number of positions in the Fenwick tree.

    Returns:
        None

    Time complexity:
        - Initialization: O(size)
        - add: O(log size)
        - prefix_sum: O(log size)
        - range_sum: O(log size)

    Space complexity:
        O(size)
    """

    def __init__(self, size: int) -> None:
        """Initialize the Fenwick tree.

        Args:
            size: Number of indices to support.

        Returns:
            None

        Time complexity:
            O(size)

        Space complexity:
            O(size)
        """
        self.size: int = size
        self.tree: List[int] = [0] * (size + 1)

    def add(self, index: int, delta: int) -> None:
        """Add delta to one position.

        Args:
            index: Zero-based index to update.
            delta: Value to add.

        Returns:
            None

        Time complexity:
            O(log n)

        Space complexity:
            O(1)
        """
        i: int = index + 1
        while i <= self.size:
            self.tree[i] += delta
            i += i & -i

    def prefix_sum(self, index: int) -> int:
        """Compute sum of values in range [0, index].

        Args:
            index: Zero-based ending index.

        Returns:
            Prefix sum up to and including index.

        Time complexity:
            O(log n)

        Space complexity:
            O(1)
        """
        if index < 0:
            return 0

        result: int = 0
        i: int = index + 1
        while i > 0:
            result += self.tree[i]
            i -= i & -i
        return result

    def range_sum(self, left: int, right: int) -> int:
        """Compute sum of values in range [left, right].

        Args:
            left: Left boundary, zero-based.
            right: Right boundary, zero-based.

        Returns:
            Sum over the inclusive range.

        Time complexity:
            O(log n)

        Space complexity:
            O(1)
        """
        if left > right:
            return 0
        return self.prefix_sum(right) - self.prefix_sum(left - 1)


class Solution:
    """Solve the maximum protected locked vaults problem on a rooted tree."""

    def _build_tree(self, parent: List[int]) -> List[List[int]]:
        """Build adjacency list of children from parent array.

        Args:
            parent: parent[i] is the parent of node i, with parent[0] = -1.

        Returns:
            Children adjacency list.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(parent)
        children: List[List[int]] = [[] for _ in range(n)]
        for node in range(1, n):
            children[parent[node]].append(node)
        return children

    def _compute_euler_and_depth(
        self, children: List[List[int]]
    ) -> Tuple[List[int], List[int], List[int]]:
        """Compute Euler tour entry/exit times and node depths iteratively.

        We use an iterative DFS instead of recursive DFS because the tree can have up to
        200,000 nodes, and Python recursion depth would be unsafe without manual changes.

        Args:
            children: Adjacency list of children.

        Returns:
            A tuple (tin, tout, depth):
            - tin[u]  = Euler entry time of node u
            - tout[u] = Euler exit time of node u
            - depth[u] = depth of node u from the root

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(children)
        tin: List[int] = [0] * n
        tout: List[int] = [0] * n
        depth: List[int] = [0] * n

        timer: int = 0

        # Stack entries:
        # (node, state)
        # state = 0 means "enter node"
        # state = 1 means "exit node"
        stack: List[Tuple[int, int]] = [(0, 0)]

        while stack:
            node, state = stack.pop()

            if state == 0:
                # Entering the node:
                # assign Euler entry time
                tin[node] = timer
                timer += 1

                # We will come back later to assign tout[node]
                stack.append((node, 1))

                # Push children in reverse order so traversal order is natural.
                # The exact order does not matter for correctness, only consistency.
                for child in reversed(children[node]):
                    depth[child] = depth[node] + 1
                    stack.append((child, 0))
            else:
                # Exiting the node:
                # because subtree nodes were visited contiguously,
                # the subtree interval is [tin[node], tout[node]]
                tout[node] = timer - 1

        return tin, tout, depth

    def max_locked_vaults(self, parent: List[int], locked: List[int], k: int) -> int:
        """Return the maximum number of locked vaults protected by one hub.

        Core idea:
        1. Compute depth and Euler tour intervals for every node.
        2. A node x is a valid protected vault for hub at u iff:
           - x is in subtree(u), which means tin[x] is in [tin[u], tout[u]]
           - depth[x] <= depth[u] + k
           - locked[x] == 1
        3. Process locked nodes in increasing depth.
        4. For each node u, when all locked nodes with depth <= depth[u] + k are active,
           query how many active locked nodes lie in subtree(u) using a Fenwick tree.
        5. Take the maximum over all nodes.

        Args:
            parent: Parent array describing the rooted tree.
            locked: Binary array where 1 means the node is locked.
            k: Maximum allowed downward distance from the hub.

        Returns:
            Maximum number of locked vaults protected by the best hub placement.

        Time complexity:
            O(n log n)

        Space complexity:
            O(n)
        """
        n: int = len(parent)

        # Step 1: Build the rooted tree as children lists.
        # This makes traversal from parent to descendants straightforward.
        children: List[List[int]] = self._build_tree(parent)

        # Step 2: Compute Euler tour indices and depths.
        # Important property:
        # All nodes in subtree(u) occupy one contiguous Euler interval [tin[u], tout[u]].
        tin, tout, depth = self._compute_euler_and_depth(children)

        # Step 3: Collect all locked nodes together with their depths and Euler positions.
        # We will sort them by depth so we can "activate" them in increasing depth order.
        locked_nodes: List[Tuple[int, int]] = []
        for node in range(n):
            if locked[node] == 1:
                locked_nodes.append((depth[node], tin[node]))

        locked_nodes.sort()

        # Step 4: For every node u, define its threshold:
        # all locked descendants with depth <= depth[u] + k are protectable.
        # We sort nodes by this threshold so we can sweep once.
        thresholds: List[Tuple[int, int]] = []
        for node in range(n):
            thresholds.append((depth[node] + k, node))
        thresholds.sort()

        # Step 5: Fenwick tree over Euler positions.
        # If a locked node is active, we add +1 at tin[node].
        # Then the number of active locked nodes in subtree(u) is:
        # sum over Euler interval [tin[u], tout[u]].
        fenwick = FenwickTree(n)

        answer: int = 0
        active_index: int = 0
        total_locked: int = len(locked_nodes)

        # Step 6: Sweep through nodes in increasing threshold.
        # Before answering node u, activate every locked node whose depth <= threshold.
        for threshold, node in thresholds:
            while active_index < total_locked and locked_nodes[active_index][0] <= threshold:
                _, euler_pos = locked_nodes[active_index]
                fenwick.add(euler_pos, 1)
                active_index += 1

            # Now Fenwick contains exactly all locked nodes with depth <= depth[node] + k.
            # Query how many of them are inside subtree(node).
            protected_count: int = fenwick.range_sum(tin[node], tout[node])

            if protected_count > answer:
                answer = protected_count

        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    parent1: List[int] = [-1, 0, 0, 1, 1, 2, 2]
    locked1: List[int] = [0, 1, 0, 1, 1, 1, 0]
    k1: int = 1
    result1: int = solution.max_locked_vaults(parent1, locked1, k1)
    print(result1)  # Expected: 3

    # Example 2
    parent2: List[int] = [-1, 0, 0, 1, 1, 3, 3, 4]
    locked2: List[int] = [1, 0, 1, 1, 0, 1, 0, 1]
    k2: int = 2
    result2: int = solution.max_locked_vaults(parent2, locked2, k2)
    print(result2)  # Based on the provided statement, expected: 4

    # Additional quick sanity checks
    parent3: List[int] = [-1]
    locked3: List[int] = [1]
    k3: int = 0
    result3: int = solution.max_locked_vaults(parent3, locked3, k3)
    print(result3)  # Expected: 1

    parent4: List[int] = [-1, 0, 1, 2]
    locked4: List[int] = [0, 1, 1, 1]
    k4: int = 2
    result4: int = solution.max_locked_vaults(parent4, locked4, k4)
    print(result4)  # Expected: 3 for hub at node 1