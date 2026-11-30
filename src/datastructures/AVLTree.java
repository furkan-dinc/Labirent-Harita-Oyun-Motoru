package datastructures;

import model.ScoreRecord;
import java.util.ArrayList;
import java.util.List;

public class AVLTree {
    private static class Node {
        int key; // ScoreRecord.scoreId
        ScoreRecord record;
        int height;
        Node left, right;

        Node(ScoreRecord record) {
            this.key = record.scoreId;
            this.record = record;
            this.height = 1;
        }
    }

    private Node root;

    private int height(Node n) { return n == null ? 0 : n.height; }
    private int getBalance(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }

    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    public void insert(ScoreRecord record) {
        root = insertNode(root, record);
    }

    private Node insertNode(Node node, ScoreRecord record) {
        if (node == null) return new Node(record);

        if (record.scoreId < node.key)
            node.left = insertNode(node.left, record);
        else if (record.scoreId > node.key)
            node.right = insertNode(node.right, record);
        else {
            node.record = record;
            return node;
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        // LL
        if (balance > 1 && record.scoreId < node.left.key) return rightRotate(node);
        // RR
        if (balance < -1 && record.scoreId > node.right.key) return leftRotate(node);
        // LR
        if (balance > 1 && record.scoreId > node.left.key) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        // RL
        if (balance < -1 && record.scoreId < node.right.key) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    public ScoreRecord search(int scoreId) {
        Node curr = root;
        while (curr != null) {
            if (scoreId == curr.key) return curr.record;
            curr = (scoreId < curr.key) ? curr.left : curr.right;
        }
        return null;
    }

    public void delete(int scoreId) {
        root = deleteNode(root, scoreId);
    }

    private Node deleteNode(Node node, int key) {
        if (node == null) return null;

        if (key < node.key) node.left = deleteNode(node.left, key);
        else if (key > node.key) node.right = deleteNode(node.right, key);
        else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                Node temp = minValueNode(node.right);
                node.key = temp.key;
                node.record = temp.record;
                node.right = deleteNode(node.right, temp.key);
            }
        }
        if (node == null) return null;

        node.height = Math.max(height(node.left), height(node.right)) + 1;
        int balance = getBalance(node);

        if (balance > 1 && getBalance(node.left) >= 0) return rightRotate(node);
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) return leftRotate(node);
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) current = current.left;
        return current;
    }

    public List<ScoreRecord> inOrderList() {
        List<ScoreRecord> list = new ArrayList<>();
        inOrder(root, list);
        return list;
    }

    private void inOrder(Node node, List<ScoreRecord> list) {
        if (node != null) {
            inOrder(node.left, list);
            list.add(node.record);
            inOrder(node.right, list);
        }
    }
}
