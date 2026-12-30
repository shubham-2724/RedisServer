
public class ConcurrentCache{
    private int numSegments = 16;
    private LRUSegment[] segments;

    public ConcurrentCache(int totalCapacity){
        segments = new LRUSegment[numSegments];
        int segmentCapacity = (int) Math.ceil((double) totalCapacity / numSegments);
        for(int i = 0 ; i < numSegments ; i++){
            segments[i] = new LRUSegment(segmentCapacity);
        }
        startSweeperThread();
    }

    private LRUSegment getSegments(String key){
        int hash = Math.abs(key.hashCode());
        int index = hash % numSegments;
        return segments[index];
    }

    // PUBLIC API
    public String get(String key){
        return getSegments(key).get(key);
    }
    
    public void set(String key , String value){
        getSegments(key).set(key, value);
    }
    public void set(String key , String value , String expiryTime){
        long deadTime = Long.parseLong(expiryTime); 
        getSegments(key).set(key, value , deadTime);
    }

    public void startSweeperThread(){
        Thread sweeper = new Thread(()->{
            while(true){
                // System.out.println("Deamon thread activated");
                try {
                    Thread.sleep(1000);
                    for(int i = 0 ; i < numSegments ; i++){
                        segments[i].cleanupExpiry();
                    }
                } catch (InterruptedException e) {
                    System.out.println("Sweeper Thread Interrupted");
                    break;
                }
            }
        });
        sweeper.setDaemon(true);
        sweeper.start();
    }
}