public class Queue<T> {

    private static class Node<T> {
        private T data;
        private Node<T> next;

        Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int count;

    public Queue() {
        this.front = null;
        this.rear = null;
        this.count = 0;
    }

    public void enqueue(T element) {
        Node<T> newNode = new Node<>(element);
        if (isEmpty()) {
            front = newNode;
        } else {
            rear.next = newNode;
        }
        rear = newNode;
        count++;
    }

    public T dequeue() {
        if (isEmpty()) {
            return null;
        }
        T element = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        count--;
        return element;
    }

    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return count;
    }
}
