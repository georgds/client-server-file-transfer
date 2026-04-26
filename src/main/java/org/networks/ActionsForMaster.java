import java.net.Socket;
import java.io.*;

public class ActionsForMaster implements Runnable{

    Socket socket;
    static final File path = new File("C:\\Users\\Aimilios\\Documents\\repos\\client-server-file-transfer\\src\\main\\java\\org\\networks\\resources");

    public ActionsForMaster(Socket socket){
        this.socket = socket;
    }

    public void run(){
        System.out.println("Client connected from " + socket.getInetAddress().getHostAddress() + " ip and port: " + socket.getPort());

        try{BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                DataOutputStream out = new DataOutputStream(socket.getOutputStream());

                String filenames = in.readLine();
                System.out.println("[" + socket.getInetAddress().getHostAddress() + "] requested: " + filenames);

                String[] files = filenames.split(",");

                for (String fileName : files) {

                    File file = new File(path, fileName.trim());

                    if (!file.exists()) {
                        out.writeUTF("ERROR:" + fileName.trim());
                        continue;
                    }
                out.writeUTF("FILE:" + fileName.trim());
                out.writeLong(file.length());

                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    while ((bytesRead = fis.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }
                }
            }
            out.writeUTF("END");
            out.flush();
        }catch (IOException e) {
            System.err.println("Error handling client " + socket.getInetAddress().getHostAddress() + ": " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

}