
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class RedisServer{
    private int port;
    private ConcurrentCache cache;
    private CommandParser commandParser;

    public RedisServer(int port , int capacity){
        this.port = port;
        this.cache = new ConcurrentCache(capacity);
        this.commandParser = new CommandParser(cache);
    }

    public void start(){
        try{
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Redis Server started on port : " + port);

            while(true){
                Socket clientSocket = serverSocket.accept();
                System.out.println("New Client Connnected from : " + clientSocket.getInetAddress());
                ClientHandler clientHandler = new ClientHandler(clientSocket , commandParser);
                new Thread(clientHandler).start();
            }
        }catch(IOException e){
            System.out.println("Network Error " + e.getMessage());
            e.printStackTrace();
        }
    }   

    public static void main(String[] args) {
        RedisServer redisServer = new RedisServer(6060 , 5);
        redisServer.start();

        // TO TEST PROGRAM , FOLLOW THE STEPS (IN WINDOWS) :-
        // 1. OPEN WINDOWS POWERSHELL
        // 2. TYPE THE COMMAND "telnet localhost 6060" , HERE 6060 IS THE PORT NUMBER
        // 3. NOW TYPE THE QUERY SUCH AS GET OR SET
        // 4. TRY IN DIFFERNT DIFFERNT POWERSHELL
    }
}