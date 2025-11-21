package com.example;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AnchorTcpServer {

    private final int port;
    private final AnchorSerialReader reader;
    private final Set<PrintWriter> clients = ConcurrentHashMap.newKeySet();
    private volatile boolean running = true;

    public AnchorTcpServer(int port, AnchorSerialReader reader) {
        this.port = port;
        this.reader = reader;
    }

    public void start() {
        new Thread(this::acceptLoop, "TCP-Accept-" + port).start();
        new Thread(this::broadcastLoop, "TCP-Broadcast-" + port).start();
    }

    private void acceptLoop() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("✅ TCP 서버 시작 : 포트 " + port);

            while (running) {
                Socket socket = serverSocket.accept();
                System.out.println("🟢 TCP 클라이언트 접속 : " + socket.getRemoteSocketAddress());

                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                clients.add(out);
            }
        } catch (IOException e) {
            System.out.println("⚠ TCP 서버 에러: " + e.getMessage());
        }
    }

    private void broadcastLoop() {
        String lastSent = "";
        while (running) {
            try {
                String cur = reader.getLatestLine();
                if (cur != null && !cur.isEmpty() && !cur.equals(lastSent)) {
                    String msg = cur + "\n";
                    for (PrintWriter client : clients) {
                        try {
                            client.print(msg);
                            client.flush();
                        } catch (Exception ex) {
                            clients.remove(client);
                        }
                    }
                    lastSent = cur;
                }
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void stopServer() {
        running = false;
    }
}
