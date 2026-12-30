
import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class LRUSegment{
    PriorityQueue<Node>expirationQueue;

    private static class Node {

        String key;
        String value;
        Node prev;
        Node next;
        long expiryTime;

        public Node(String key, String value , long expiryTime) {
            this.key = key;
            this.value = value;
            this.expiryTime = System.currentTimeMillis() + (expiryTime*1000);
        }
        public Node(String key, String value) {
            this.key = key;
            this.value = value;
            this.expiryTime = -1;
        }

    }

    private int capacity;
    private HashMap<String, Node> cache;
    private Node head;
    private Node tail;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();


    public LRUSegment(int capacity) {
        this.capacity = capacity;
        cache = new HashMap<>();

        head = new Node("", "");
        tail = new Node("", "");

        head.next = tail;
        tail.prev = head;
        this.expirationQueue = new PriorityQueue<>((a ,b) -> Long.compare(a.expiryTime, b.expiryTime));
    }

    private void addNode(Node node) {
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
        node.prev = head;
    }

    private void removeNode(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void moveToHead(Node node) {
        removeNode(node);
        addNode(node);
    }

    private Node popTail() {
        Node temp = tail.prev;
        removeNode(temp);
        return temp;
    }

    // PUBLIC API
    public String get(String key) {
        lock.writeLock().lock();
        Node fetchedNode;
        try{
            if (!cache.containsKey(key)) {
                return "NIL";
            }
            fetchedNode = cache.get(key);
            moveToHead(fetchedNode);
        }
        finally{
            lock.writeLock().unlock();
        }
        return fetchedNode.value;
    }

    public void set(String key, String value) {
        // System.out.println("entered");
        lock.writeLock().lock();
        try {
            if (cache.containsKey(key)) {
                Node fetchedNode = cache.get(key);
                fetchedNode.value = value;
                moveToHead(fetchedNode);
                lock.writeLock().unlock();
                return;
            }
            if (cache.size() == capacity) {
                Node leastNode = popTail();
                cache.remove(leastNode.key);
            }
            Node newNode = new Node(key, value);
            cache.put(key, newNode);
            addNode(newNode);
        }   
        finally{
            lock.writeLock().unlock();
        }
    }
    public void set(String key, String value , long expiryTime) {
        // System.out.println("entered with exp");
        lock.writeLock().lock();
        try {
            if (cache.containsKey(key)) {
                Node fetchedNode = cache.get(key);
                fetchedNode.value = value;
                if(fetchedNode.expiryTime == -1){
                    fetchedNode.expiryTime = expiryTime;
                    expirationQueue.add(fetchedNode);
                }
                else fetchedNode.expiryTime = expiryTime;
                moveToHead(fetchedNode);
                lock.writeLock().unlock();
                return;
            }
            if (cache.size() == capacity) {
                Node leastNode = popTail();
                cache.remove(leastNode.key);
            }
            Node newNode = new Node(key, value , expiryTime);
            cache.put(key, newNode);
            addNode(newNode);
            expirationQueue.add(newNode);
            // System.out.println(newNode.expiryTime);
        }   
        finally{
            lock.writeLock().unlock();
        }
    }

    public void cleanupExpiry(){
        long now = System.currentTimeMillis();
        // System.out.println(now);
        try{
            lock.writeLock().lock();
            // if(!expirationQueue.isEmpty()) System.out.println(now + "  " + expirationQueue.peek().expiryTime);
            while(!expirationQueue.isEmpty() && expirationQueue.peek().expiryTime <= now){
                Node expired = expirationQueue.poll();
                if(cache.containsKey(expired.key)){
                    cache.remove(expired.key);
                    removeNode(expired);
                }
            }
        }
        finally{
            lock.writeLock().unlock();
        }
    }


}

