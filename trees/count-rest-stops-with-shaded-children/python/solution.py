"""
Title: Count Rest Stops With Shaded Children

Problem Description:
You are given the root of a binary tree representing rest stops in a park. Each node
stores an integer value 0 or 1, where 1 means the stop is shaded and 0 means it is not.

A rest stop is considered "comfortable" if:
1. It has a left child
2. It has a right child
3. Both of those children have value 1

The value of the current node itself does not matter.

Your task is to return the number of comfortable rest stops in the tree.

This can be solved with a tree traversal such as depth-first search (DFS) or
breadth-first search (BFS). While visiting each node, check whether both children
exist and whether both children are shaded.

Constraints:
- The number of nodes is in the range [0, 1000]
- Each node value is either 0 or 1
- The tree is a binary tree and is not necessarily complete or balanced

Example 1:
Input: root = [0,1,1,1,0,1,1]
Output: 2

Reason:
- The root has left child 1 and right child 1, so it is comfortable.
- The left child of the root has children 1 and 0, so it is not comfortable.
- The right child of the root has children 1 and 1, so it is comfortable.
Total = 2

Example 2:
Input: root = [1,1,null,1,1]
Output: 1

Reason:
- The root does not have a right child, so it is not comfortable.
- The left child of the root has two children, both with value 1, so it is comfortable.
Total = 1
"""

from __future__ import annotations

from collections import deque
from typing import Deque, List, Optional


class TreeNode:
    """Binary tree node.

    Args:
        val: Integer value stored in the node, expected to be 0 or 1.
        left: Reference to the left child node.
        right: Reference to the right child node.

    Time complexity:
        O(1)

    Space complexity:
        O(1)
    """

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        self.val: int = val
        self.left: Optional["TreeNode"] = left
        self.right: Optional["TreeNode"] = right


class Solution:
    def count_comfortable_stops(self, root: Optional[TreeNode]) -> int:
        """Count how many nodes have both left and right children shaded with value 1.

        This method performs a depth-first traversal of the tree. For each node,
        it checks whether:
        - the left child exists,
        - the right child exists,
        - the left child's value is 1,
        - the right child's value is 1.

        If all conditions are true, that node is counted as a comfortable stop.

        Args:
            root: The root of the binary tree.

        Returns:
            The total number of comfortable rest stops in the tree.

        Time complexity:
            O(n), where n is the number of nodes in the tree, because each node
            is visited exactly once.

        Space complexity:
            O(h), where h is the height of the tree due to recursion stack.
            In the worst case of a skewed tree, this can be O(n).
        """

        # If the tree is empty, there are no nodes to inspect.
        # Therefore, the answer must be 0.
        if root is None:
            return 0

        def dfs(node: Optional[TreeNode]) -> int:
            """Recursively traverse the tree and count comfortable nodes.

            Args:
                node: The current node being processed.

            Returns:
                The number of comfortable nodes in the subtree rooted at `node`.

            Time complexity:
                O(n) across the full traversal.

            Space complexity:
                O(h) recursion stack, where h is the tree height.
            """

            # Base case:
            # If the current node is None, there is no actual tree node here,
            # so there is nothing to count.
            if node is None:
                return 0

            # Start by assuming the current node does not contribute to the count.
            current_count: int = 0

            # A node can only be comfortable if BOTH children exist.
            # We must check existence first to avoid accessing `.val` on None.
            if node.left is not None and node.right is not None:
                # Now that both children are guaranteed to exist, we can safely
                # inspect their values.
                #
                # The current node is comfortable if both child values are 1.
                # The current node's own value does NOT matter.
                if node.left.val == 1 and node.right.val == 1:
                    current_count = 1

            # Recursively count comfortable nodes in the left subtree.
            left_count: int = dfs(node.left)

            # Recursively count comfortable nodes in the right subtree.
            right_count: int = dfs(node.right)

            # The total for this subtree is:
            # - 1 if the current node is comfortable, otherwise 0
            # - plus everything found in the left subtree
            # - plus everything found in the right subtree
            return current_count + left_count + right_count

        # Start the DFS from the root and return the final count.
        return dfs(root)

    def count_comfortable_stops_bfs(self, root: Optional[TreeNode]) -> int:
        """Count comfortable rest stops using breadth-first search.

        This is an alternative iterative solution. It uses a queue to visit nodes
        level by level. For each node, it checks whether both children exist and
        whether both children have value 1.

        Args:
            root: The root of the binary tree.

        Returns:
            The total number of comfortable rest stops in the tree.

        Time complexity:
            O(n), where n is the number of nodes, because each node is processed once.

        Space complexity:
            O(w), where w is the maximum width of the tree, due to the queue.
            In the worst case, this can be O(n).
        """

        # An empty tree contains no comfortable nodes.
        if root is None:
            return 0

        # We use a deque because it provides efficient O(1) append and popleft
        # operations, which are ideal for queue behavior in BFS.
        queue: Deque[TreeNode] = deque([root])

        # This variable stores the running total of comfortable nodes found so far.
        comfortable_count: int = 0

        # Continue processing until there are no more nodes left in the queue.
        while queue:
            # Remove the node at the front of the queue.
            current: TreeNode = queue.popleft()

            # Check whether the current node has both children.
            # If one child is missing, this node cannot be comfortable.
            if current.left is not None and current.right is not None:
                # If both children exist and both are shaded (value 1),
                # then this current node qualifies.
                if current.left.val == 1 and current.right.val == 1:
                    comfortable_count += 1

            # Add the left child to the queue if it exists,
            # so it can be processed later.
            if current.left is not None:
                queue.append(current.left)

            # Add the right child to the queue if it exists.
            if current.right is not None:
                queue.append(current.right)

        # After BFS finishes, we have counted all qualifying nodes.
        return comfortable_count


def build_tree_from_level_order(values: List[Optional[int]]) -> Optional[TreeNode]:
    """Build a binary tree from a level-order list representation.

    The input format follows the common convention:
    - values[i] is the node value at a position in level order
    - None means that position does not contain a node

    Example:
        [0, 1, 1, 1, 0, 1, 1]

    builds the tree:
              0
            /   \
           1     1
          / \   / \
         1   0 1   1

    Args:
        values: A list of integers or None values representing the tree.

    Returns:
        The root node of the constructed binary tree, or None if the list is empty
        or starts with None.

    Time complexity:
        O(n), where n is the number of items in the input list.

    Space complexity:
        O(n), due to the queue and created tree nodes.
    """

    # If the input list is empty, there is no tree to build.
    if not values:
        return None

    # If the first value is None, the root does not exist,
    # so the entire tree is empty.
    if values[0] is None:
        return None

    # Create the root node from the first value.
    root: TreeNode = TreeNode(values[0])

    # Queue used to keep track of nodes whose children we still need to assign.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the list that has not yet been used.
    index: int = 1

    # Process nodes in the queue one by one, assigning left and right children
    # from the level-order list.
    while queue and index < len(values):
        current: TreeNode = queue.popleft()

        # Assign the left child if there is still input remaining.
        if index < len(values):
            left_value: Optional[int] = values[index]
            index += 1

            # Only create a node if the value is not None.
            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign the right child if there is still input remaining.
        if index < len(values):
            right_value: Optional[int] = values[index]
            index += 1

            # Only create a node if the value is not None.
            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Example 1 from the problem statement:
    # Tree: [0,1,1,1,0,1,1]
    #
    # Structure:
    #         0
    #       /   \
    #      1     1
    #     / \   / \
    #    1   0 1   1
    #
    # Comfortable nodes:
    # - Root: children are 1 and 1 -> yes
    # - Left child of root: children are 1 and 0 -> no
    # - Right child of root: children are 1 and 1 -> yes
    # Total expected = 2
    example_1: List[Optional[int]] = [0, 1, 1, 1, 0, 1, 1]
    root_1: Optional[TreeNode] = build_tree_from_level_order(example_1)
    result_1: int = solution.count_comfortable_stops(root_1)
    print("Example 1 Output:", result_1)  # Expected: 2

    # Example 2 from the problem statement:
    # Tree: [1,1,None,1,1]
    #
    # Structure:
    #       1
    #      /
    #     1
    #    / \
    #   1   1
    #
    # Comfortable nodes:
    # - Root: missing right child -> no
    # - Left child of root: children are 1 and 1 -> yes
    # Total expected = 1
    example_2: List[Optional[int]] = [1, 1, None, 1, 1]
    root_2: Optional[TreeNode] = build_tree_from_level_order(example_2)
    result_2: int = solution.count_comfortable_stops(root_2)
    print("Example 2 Output:", result_2)  # Expected: 1

    # Additional small test: empty tree
    example_3: List[Optional[int]] = []
    root_3: Optional[TreeNode] = build_tree_from_level_order(example_3)
    result_3: int = solution.count_comfortable_stops(root_3)
    print("Example 3 Output:", result_3)  # Expected: 0

    # Additional small test: single node only
    example_4: List[Optional[int]] = [1]
    root_4: Optional[TreeNode] = build_tree_from_level_order(example_4)
    result_4: int = solution.count_comfortable_stops(root_4)
    print("Example 4 Output:", result_4)  # Expected: 0

    # Also demonstrate the BFS version on Example 1 for completeness.
    bfs_result_1: int = solution.count_comfortable_stops_bfs(root_1)
    print("Example 1 Output using BFS:", bfs_result_1)  # Expected: 2