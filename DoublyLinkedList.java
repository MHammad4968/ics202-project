public class DoublyLinkedList<T>{
    
    private static class DLLNode<T> {
        public T info;
        public DLLNode<T> next, prev;

        public DLLNode() {
            this(null,null,null);
        }

        public DLLNode(T e) {
            this(e,null,null);
        }

        public DLLNode(T el, DLLNode<T> n, DLLNode<T> p) {
            info = el; next = n; prev = p;
        }

    }

    private DLLNode<T> head, tail;

    public DoublyLinkedList() {
        head = tail = null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public void clear() {
        head = tail = null;
    }

    public void addToHead(T e){
        DLLNode<T> newNode = new DLLNode<T>(e);
        if(isEmpty())
            head = tail = newNode;
        else{
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
    }


    public void addToTail(T e) {
        DLLNode<T> newNode = new DLLNode<T>(e);
        if (isEmpty()) // or if tail == null
            head = tail = newNode;
        else{
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
    }

    public void insertAfter(T e, T e1) {
        DLLNode<T> tmp = head;
        while (tmp != null && !e1.equals(tmp.info))
            tmp = tmp.next;
        if (tmp == null)
            return;
        if (tmp == tail) {
            addToTail(e);
            return;
        }
        DLLNode<T> newNode = new DLLNode<T>(e);
        newNode.next = tmp.next;
        newNode.prev = tmp;
        tmp.next = newNode;
        newNode.next.prev = newNode;
    }




    public T deleteFromHead() {
        // if list is empty;
        if (isEmpty())
            return null;

        T e = head.info;

        // if only one node on the list;
        if (head == tail)
            head = tail = null;
        // if more than one node in the list;
        else {
            head = head.next;
            head.prev.next=null;// optional
            head.prev = null;
        }
        return e;
    }

    public T deleteFromTail() {
        // if list is empty;
        if (isEmpty())
            return null;

        T e = tail.info;
        // if only one node on the list;
        if (head == tail)
            head = tail = null;

        // if more than one node in the list;
        else {
            tail = tail.prev;
            tail.next.prev = null; //optional
            tail.next = null;
        }

        return e;
    }

    public void deleteNode(T e1) {
        DLLNode<T> tmp = head;
        while (tmp != null && !e1.equals(tmp.info))
            tmp = tmp.next;
        if (tmp == null)
            return;
        if (tmp == head) {
            deleteFromHead();
            return;
        }
        if (tmp == tail) {
            deleteFromTail();
            return;
        }
        tmp.prev.next = tmp.next;
        tmp.next.prev = tmp.prev;
        tmp.next = null;
        tmp.prev = null;
    }


    @Override
    public String toString() {
        if (head == null)
            return "[ ]";
        StringBuilder str = new StringBuilder("[ ");
        DLLNode<T> tmp = head;
        while (tmp != null) {
            str.append(tmp.info).append("  ");
            tmp = tmp.next;
        }
        return str.append("]").toString();
    }
    
    public boolean find(T el) {
        DLLNode<T> tmp = head;
        while (tmp != null && !tmp.info.equals(el)){
            tmp = tmp.next;
        }
        if (tmp == null)
            return false;
        else return true;
    }










}