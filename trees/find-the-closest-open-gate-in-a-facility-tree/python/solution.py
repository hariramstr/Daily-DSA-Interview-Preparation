"""
Title: Find the Closest Open Gate in a Facility Tree

Problem Description:
A secure facility is modeled as a binary tree. Each room is represented by a node
with a unique integer id, and each node has references to its left and right child
rooms. Some rooms contain an emergency gate that is currently open. You are given
the root of the tree, the id of a starting room, and a list of room ids that contain
open gates.

Your task is to return the id of the open gate that can be reached from the starting
room using the fewest number of edges. Movement is allowed both downward to children
and upward to a parent, so the shortest route is not restricted to the starting room's
subtree. If multiple open gates are tied for the same minimum distance, return the one
with the smallest room id. If the starting room itself is an open gate, return its id.

You may assume the starting room id exists in the tree, and every gate id in the list
also exists in the tree. The tree can be large, so your solution should be efficient.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- Node ids are unique integers in the range [1, 10^9].
- The number of open gates is in the range [1, n].
- The tree is a valid binary tree.
"""

from __future__ import annotations

from collections import deque
from typing import Deque, Dict, List, Optional, Set


class TreeNode:
    """Binary tree node used to model a room in the facility."""

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        self.val = val
        self.left = left
        self.right = right


class Solution:
    def build_parent_map_and_find_start(
        self, root: Optional[TreeNode], start: int
    ) -> tuple[Dict[int, Optional[TreeNode]], Optional[TreeNode]]:
        """
        Build a mapping from node value to its parent node, and locate the start node.

        Args:
            root: The root of the binary tree.
            start: The value of the starting node.

        Returns:
            A tuple containing:
            - A dictionary mapping each node value to its parent TreeNode
              (root maps to None).
            - The TreeNode whose value equals start, or None if not found.

        Time complexity:
            O(n), where n is the number of nodes in the tree.

        Space complexity:
            O(n), for the parent map and traversal queue.
        """
        if root is None:
            return {}, None

        parent_map: Dict[int, Optional[TreeNode]] = {root.val: None}
        start_node: Optional[TreeNode] = None

        queue: Deque[TreeNode] = deque([root])

        while queue:
            current = queue.popleft()

            if current.val == start:
                start_node = current

            if current.left is not None:
                parent_map[current.left.val] = current
                queue.append(current.left)

            if current.right is not None:
                parent_map[current.right.val] = current
                queue.append(current.right)

        return parent_map, start_node

    def findClosestOpenGate(
        self, root: Optional[TreeNode], start: int, openGates: List[int]
    ) -> int:
        """
        Return the id of the closest open gate reachable from the start node.

        The algorithm treats the tree like an undirected graph:
        from any node, we may move to its left child, right child, or parent.
        Because every edge has equal cost, Breadth-First Search (BFS) finds the
        minimum number of edges from the start node to every reachable node.

        To satisfy the tie-breaking rule:
        - We process BFS level by level.
        - As soon as we find one or more open gates in the current level,
          we know this level is the minimum possible distance.
        - We return the smallest gate id among the gates found in that level.

        Args:
            root: The root of the binary tree.
            start: The value of the starting room.
            openGates: A list of room ids that contain open gates.

        Returns:
            The id of the closest open gate. If multiple are tied by distance,
            returns the smallest id.

        Time complexity:
            O(n), where n is the number of nodes in the tree.

        Space complexity:
            O(n), for the parent map, visited set, and BFS queue.
        """
        # Convert the list of open gate ids into a set.
        # Why:
        # - We need to check very frequently whether a node is an open gate.
        # - Set membership is O(1) average time, which is much faster than
        #   repeatedly scanning a list.
        gate_set: Set[int] = set(openGates)

        # Special case:
        # If the tree is empty, there is no valid answer under normal constraints.
        # We keep this guard for completeness and defensive programming.
        if root is None:
            raise ValueError("The tree must contain at least one node.")

        # First pass over the tree:
        # Build parent links so that later we can move "upward" in the tree.
        # A normal binary tree node only knows its children, not its parent.
        # Since the problem allows movement in both directions, we must create
        # that missing parent information ourselves.
        parent_map, start_node = self.build_parent_map_and_find_start(root, start)

        # The problem guarantees the start id exists in the tree.
        # Still, we validate it to keep the function robust and clear.
        if start_node is None:
            raise ValueError("The start node value was not found in the tree.")

        # If the starting room itself is already an open gate, it is trivially
        # the closest one because the distance is 0 edges.
        if start_node.val in gate_set:
            return start_node.val

        # Standard BFS setup:
        # - queue stores nodes to explore in increasing order of distance
        # - visited prevents revisiting nodes and getting stuck in cycles
        #   now that we effectively turned the tree into an undirected graph
        #   (child <-> parent connections go both ways)
        queue: Deque[TreeNode] = deque([start_node])
        visited: Set[int] = {start_node.val}

        # We process BFS one level at a time.
        # Each full level corresponds to all nodes at the same distance
        # from the starting room.
        while queue:
            level_size = len(queue)

            # Collect all open gates found at the current BFS distance.
            # We do NOT return immediately when we see the first one because
            # another gate in the same level may have a smaller id, and the
            # problem requires the smallest id among equally close gates.
            gates_found_this_level: List[int] = []

            for _ in range(level_size):
                current = queue.popleft()

                # Check whether the current node is an open gate.
                # If yes, record its id for tie-breaking within this level.
                if current.val in gate_set:
                    gates_found_this_level.append(current.val)

                # Build the list of neighbors we can move to from the current node:
                # 1. left child
                # 2. right child
                # 3. parent
                #
                # This is the key idea that transforms the tree into an
                # undirected graph for shortest-path traversal.
                neighbors: List[Optional[TreeNode]] = [
                    current.left,
                    current.right,
                    parent_map[current.val],
                ]

                # Explore each neighbor if it exists and has not been visited.
                for neighbor in neighbors:
                    if neighbor is not None and neighbor.val not in visited:
                        visited.add(neighbor.val)
                        queue.append(neighbor)

            # After finishing the entire level:
            # If we found any open gates here, then this level is the minimum
            # possible distance from the start to an open gate.
            # We return the smallest id among them to satisfy the tie rule.
            if gates_found_this_level:
                return min(gates_found_this_level)

        # Under the problem constraints, at least one open gate exists in the tree,
        # so BFS should always return before reaching this line.
        raise ValueError("No open gate could be found, which violates constraints.")


def build_tree_from_level_order(values: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    Example:
        [10, 5, 15, 2, 7, None, 20]

    Means:
              10
             /  \
            5    15
           / \     \
          2   7     20

    Args:
        values: Level-order list where None means no node.

    Returns:
        The root TreeNode of the constructed binary tree, or None if the input is empty.

    Time complexity:
        O(n), where n is the number of list entries.

    Space complexity:
        O(n), for the queue used during construction.
    """
    if not values:
        return None

    if values[0] is None:
        return None

    root = TreeNode(values[0])
    queue: Deque[TreeNode] = deque([root])
    index = 1

    while queue and index < len(values):
        current = queue.popleft()

        if index < len(values) and values[index] is not None:
            current.left = TreeNode(values[index])
            queue.append(current.left)
        index += 1

        if index < len(values) and values[index] is not None:
            current.right = TreeNode(values[index])
            queue.append(current.right)
        index += 1

    return root


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    # Tree: [10,5,15,2,7,null,20]
    # Start: 7
    # Open gates: [2,20]
    # Distances:
    # - to 2: 7 -> 5 -> 2 = 2 edges
    # - to 20: 7 -> 5 -> 10 -> 15 -> 20 = 4 edges
    # Expected answer: 2
    root1 = build_tree_from_level_order([10, 5, 15, 2, 7, None, 20])
    result1 = solution.findClosestOpenGate(root1, 7, [2, 20])
    print(result1)  # Expected: 2

    # Example 2
    # Tree: [8,4,12,1,6,10,14,null,null,5,7]
    # Start: 6
    # Open gates: [5,7,10]
    # Distances:
    # - to 5: 6 -> 5 = 1 edge
    # - to 7: 6 -> 7 = 1 edge
    # - to 10: 6 -> 4 -> 8 -> 12 -> 10 = 4 edges
    # Tie between 5 and 7, choose smaller id => 5
    # Expected answer: 5
    root2 = build_tree_from_level_order([8, 4, 12, 1, 6, 10, 14, None, None, 5, 7])
    result2 = solution.findClosestOpenGate(root2, 6, [5, 7, 10])
    print(result2)  # Expected: 5

    # Additional quick check:
    # If start itself is an open gate, return it immediately.
    root3 = build_tree_from_level_order([3, 1, 4])
    result3 = solution.findClosestOpenGate(root3, 1, [1, 4])
    print(result3)  # Expected: 1