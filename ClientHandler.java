
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


public class ClientHandler implements Runnable{
    
    Socket clientSocket;
    CommandParser commandParser;

    public ClientHandler(Socket clienSocket , CommandParser commandParser){
        this.clientSocket = clienSocket;
        this.commandParser = commandParser;
    }
    @Override
    public void run()  {
            try{
                BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

                PrintWriter writer = new PrintWriter(clientSocket.getOutputStream() , true);

                String clientMessage;
                while((clientMessage = reader.readLine()) != null){
                    String response = commandParser.parseAndExecute(clientMessage);
                    writer.println(response);
                }

                System.out.println("Client Disconnected");
                clientSocket.close();
                writer.close();
                reader.close();
            }catch(IOException exception){
                System.out.println("Unable to Connect : " + exception.getMessage());
            }
        }
}   