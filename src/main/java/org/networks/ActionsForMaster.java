package org.networks;

import java.io.*;
import java.net.Socket;

public class ActionsForMaster implements Runnable {

    private final Socket socket;
    private final File path;

    public ActionsForMaster(Socket socket, File path) {
        this.socket = socket;
        this.path = path;
    }

    public void run() {
        System.out.println("Client connected from " + socket.getInetAddress().getHostAddress() + " ip and port: " + socket.getPort());

        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            String filenames = in.readLine();
            System.out.println("[" + socket.getInetAddress().getHostAddress() + "] requested: " + filenames);

            String[] files = filenames.split(",");

            for (String fileName : files) {
                String name = fileName.trim();

                // only plain file names are allowed (no path separators)
                File file = new File(path, name);
                if (!name.equals(new File(name).getName()) || !file.isFile()) {
                    out.writeUTF("ERROR:" + name);
                    continue;
                }

                out.writeUTF("FILE:" + name);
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
        } catch (IOException e) {
            System.err.println("Error handling client " + socket.getInetAddress().getHostAddress() + ": " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
