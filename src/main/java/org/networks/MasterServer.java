package org.networks;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MasterServer {
    private final int port;
    private final File resourceDir;

    public MasterServer(int port, File resourceDir) {
        this.port = port;
        this.resourceDir = resourceDir;
    }

    void openServer() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server is listening on port " + serverSocket.getLocalPort()
                    + ", serving files from " + resourceDir.getAbsolutePath());

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Master connected " + socket.getInetAddress());

                new Thread(new ActionsForMaster(socket, resourceDir)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // usage: MasterServer [port] [resourceDir]
    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        File dir = new File(args.length > 1 ? args[1] : "resources");

        if (!dir.isDirectory()) {
            System.err.println("Resource directory not found: " + dir.getAbsolutePath());
            return;
        }

        new MasterServer(port, dir).openServer();
    }
}
