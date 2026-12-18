package org.networks;

import java.io.*;
import java.net.Socket;

public class Client {

    private static final String savePath = "clientFiles";
    private static final int TOTAL_FILES = 160;

    static void requestFromServer(String ip, int port, String request) {
        try (Socket socket = new Socket(ip, port)) {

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
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // usage: Client <filesFromA> <filesFromB> <serverA_ip> <serverB_ip>
    public static void main(String[] args) {

        if (args.length < 4) {
            System.err.println("Usage: Client <filesFromA> <filesFromB> <serverA_ip> <serverB_ip>");
            return;
        }

        new File(savePath).mkdirs();
        int filesFromA = Integer.parseInt(args[0]); // how many files per request to server A
        int filesFromB = Integer.parseInt(args[1]);

        int AServerPort = 5000;
        int BServerPort = 5001;
        String AServerIP = args[2];
        String BServerIP = args[3];

        if (filesFromA < 1 || filesFromB < 1 || filesFromA > TOTAL_FILES || filesFromB > TOTAL_FILES) {
            System.err.println("Batch sizes must be between 1 and " + TOTAL_FILES);
            return;
        }

        int i = 1; // index of the next file to request
        long timeA = 0L;
        long timeB = 0L;

        while (i <= TOTAL_FILES) {

            // request for server A
            String request = buildRequest(i, filesFromA);
            if (request.isEmpty()) {
                break;
            }
            long startTimeA = System.currentTimeMillis();
            requestFromServer(AServerIP, AServerPort, request);
            timeA += System.currentTimeMillis() - startTimeA;
            i += filesFromA;

            // request for server B
            request = buildRequest(i, filesFromB);
            if (request.isEmpty()) {
                break;
            }
            long startTimeB = System.currentTimeMillis();
            requestFromServer(BServerIP, BServerPort, request);
            timeB += System.currentTimeMillis() - startTimeB;
            i += filesFromB;
        }

        System.out.println("Time for the A server: " + timeA + " ms");
        System.out.println("Time for the B server: " + timeB + " ms");
        System.out.println("Total time for both servers: " + (timeA + timeB) + " ms");
    }

    // comma-separated list of `count` file names starting at index `start`
    private static String buildRequest(int start, int count) {
        StringBuilder sb = new StringBuilder();
        for (int j = start; j < start + count && j <= TOTAL_FILES; j++) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(format(j));
        }
        return sb.toString();
    }

    private static String format(int i) {
        return String.format("s%03d.m4s", i);
    }
}
