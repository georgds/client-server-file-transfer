import java.io.*;
import java.net.Socket;

public class Client {

    private static final String savePath = "clientFiles"; 

    static void requestFromServer(String ip, int port, String request){
        try(Socket socket = new Socket(ip, port)) {

            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            DataInputStream in = new DataInputStream(socket.getInputStream());

            out.write(request);
            out.newLine();
            out.flush();

            while (true) {
                String header = in.readUTF();

                if (header.equals("END")) {
                    break;
                }

                if (header.startsWith("ERROR:")) {
                    System.out.println("Error: " + header);
                    continue;
                }

                if (header.startsWith("FILE:")) {

                    String filename = header.substring(5);
                    long size = in.readLong();

                    File outFile = new File(savePath, filename);

                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        byte[] buffer = new byte[4096];
                        long remaining = size;
                        int bytesRead;

                        while (remaining > 0 &&
                                (bytesRead = in.read(buffer, 0,
                                        (int) Math.min(buffer.length, remaining))) != -1) {

                            fos.write(buffer, 0, bytesRead);
                            remaining -= bytesRead;
                        }
                    }

                        //System.out.println("Downloaded: " + filename);
                }
            }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    
    

    public static void main(String[] args) {

        new File(savePath).mkdirs();
        int filesFromA = Integer.parseInt(args[0]); // how many files from A server
        int filesFromB = Integer.parseInt(args[1]);

        int AServerPort = 5000;
        int BServerPort = 5001;
        String AServerIP = (args[2]);
        String BServerIP = (args[3]);

        int i = 1; // index for the first file
        boolean flag = true;
        Long TimeA=0L;
        Long TimeB=0L;

        if(filesFromA > 160 || filesFromB > 160){
            flag = false;
        }
        
        String request = "";

        while(flag) {
            if(i>160) {
                flag = false;
                break;
            }

            // request for server A
            long startTimeA = System.currentTimeMillis();

            for (int j = i; j < filesFromA+i && j<=160; j++){
                if(j == filesFromA+i-1){
                    request += format(j);
                } else {
                request += format(j) + ",";
                }
            }
            if(request == ""){
                break;
            }else{
            requestFromServer(AServerIP, AServerPort, request);
            }
            long endTimeA = System.currentTimeMillis() - startTimeA;
            TimeA += endTimeA;

            request = "";
            i += filesFromA;
            
            long startTimeB = System.currentTimeMillis();
          // request for server B  
            for (int j = i; j < filesFromB+i && j<=160; j++){
                if(j == filesFromB+i-1){
                    request += format(j);
                } else {
                request += format(j) + ",";
                }
            }
            if(request == ""){
                break;
            }else{
            requestFromServer(BServerIP, BServerPort, request);
            }
            long endTimeB = System.currentTimeMillis() - startTimeB;
            TimeB += endTimeB;
            request = "";
            i += filesFromB;
        } 
        System.out.println("Time for the A server: " + TimeA + " ms");
        System.out.println("Time for the B server: " + TimeB + " ms");
        long totalTime = TimeA+TimeB;
        System.out.println("Total time for both servers: " + totalTime + " ms");
    }

    private static String format(int i) {
        return String.format("s%03d.m4s", i);
    }
}


