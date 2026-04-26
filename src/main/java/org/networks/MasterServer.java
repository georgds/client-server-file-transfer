import java.io.IOException;
import java.net.*;

public class MasterServer{
    private final int port = 5000;
    
    public MasterServer(){
    }

    void openServer () {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Master Server A is listening on port " + serverSocket.getLocalPort());

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Master connected" + socket.getInetAddress());

                ActionsForMaster actionsForMaster = new ActionsForMaster(socket);
                new Thread(actionsForMaster).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static void main(String [] args){
        MasterServer server= new MasterServer();
        server.openServer();
    }
}



