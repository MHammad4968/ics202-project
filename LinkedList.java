public class LinkedList<T> {

    // Internal Node class from Lab04 SLL
    public class SLLNode<T> {
        public T info;
        public SLLNode<T> next;
        
        public SLLNode() {
            this(null, null);
        }

        public SLLNode(T e) {
            this(e, null);
        }

        public SLLNode(T e, SLLNode<T> ptr) {
            info = e;
            next = ptr;
        }
    }

    private SLLNode<T> head, tail;

    public LinkedList() {
        head = tail = null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public SLLNode<T> getHead() {
        return head;
    }

    public SLLNode<T> getTail() {
        return tail;
    }

    public void addToHead(T e) {
        SLLNode<T> newNode = new SLLNode<>(e);

        if (isEmpty()) {
            tail = newNode;
            head = newNode;
        } else {
            newNode.next = head;
            head = newNode;
        }
    }

    public void addToTail(T e) {
        SLLNode<T> newNode = new SLLNode<>(e);

        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
    }

    public T deleteFromHead() { // delete the head and return its info
        if (isEmpty())
            return null;

        T e = head.info;

        if (head == tail) // if only one node on the list
            head = tail = null;
        else
            head = head.next;

        return e;
    }

    public T deleteFromTail() { // delete the tail and return its info
        if (isEmpty())
            return null;

        T el = tail.info;

        if (head == tail) { // if only one node in the list
            head = tail = null;
        } else { // if more than one node in the list, find predecessor of tail
            SLLNode<T> tmp = head;
            while (tmp.next != tail)
                tmp = tmp.next;

            tail = tmp; // the predecessor of tail becomes tail
            tail.next = null;
        }

        return el;
    }

    public boolean find(T e) {
        if (isEmpty())
            return false;
        SLLNode<T> tmp = head;
        while (tmp != null) {
            if (tmp.info != null && tmp.info.equals(e))
                return true;
            tmp = tmp.next;
        }
        return false;
    }

    // Delete a specific element from the list
    public boolean delete(T e) {
        if (isEmpty())
            return false;

        if (head.info.equals(e)) {
            deleteFromHead();
            return true;
        }

        SLLNode<T> pred = head;
        SLLNode<T> tmp = head.next;

        while (tmp != null && !tmp.info.equals(e)) {
            pred = pred.next;
            tmp = tmp.next;
        }

        if (tmp == null)
            return false; // not found

        pred.next = tmp.next;
        if (tmp == tail)
            tail = pred;

        return true;
    }

    public int size() {
        int count = 0;
        SLLNode<T> tmp = head;
        while (tmp != null) {
            count++;
            tmp = tmp.next;
        }
        return count;
    }

    @Override
    public String toString() {
        if (isEmpty())
            return "[ ]";
        String str = "[ ";
        SLLNode<T> tmp = head;
        while (tmp != null) {
            str += tmp.info + "  ";
            tmp = tmp.next;
        }
        return str + "]";
    }
}
