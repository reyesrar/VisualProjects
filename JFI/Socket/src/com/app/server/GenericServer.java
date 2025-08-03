package com.app.server;

import com.app.protocol.ProtocolUtils;
import com.app.protocol.ProtocolUtils.Request;

import java.io.*;
import java.lang.reflect.*;
import java.net.ServerSocket;
import java.net.Socket;

public class GenericServer {
    private final int port;

    public GenericServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);
            while (true) {
                Socket client = server.accept();
                new Thread(() -> handle(client)).start();
            }
        }
    }

    private void handle(Socket sock) {
        BufferedReader in = null;
        BufferedWriter out = null;
        try {
            in = new BufferedReader(new InputStreamReader(sock.getInputStream()));
            out = new BufferedWriter(new OutputStreamWriter(sock.getOutputStream()));
            String line;

            while ((line = in.readLine()) != null) {
                Request req = ProtocolUtils.parseRequest(line);
                String result;
                String error;
                try {
                    Object[] args = ProtocolUtils.convertArgs(req.argStrs, req.typeNames);
                    Class<?>[] types = ProtocolUtils.resolveTypes(req.typeNames);
                    Class<?> cls = Class.forName(req.className);
                    Method m = cls.getMethod(req.methodName, types);
                    Object instance = cls.getDeclaredConstructor().newInstance();
                    Object ret = m.invoke(instance, args);
                    result = ret == null ? "null" : ret.toString();
                    error = null;
                } catch (Exception e) {
                    result = null;
                    error = e.getClass().getName() + ": " + e.getMessage();
                }
                String responseLine = ProtocolUtils.buildResponse(result, error);
                out.write(responseLine);
                out.newLine();
                out.flush();
            }
        } catch (IOException e) {
        } finally {
            try {
                if (in != null)
                    in.close();
                if (out != null)
                    out.close();
                sock.close();
            } catch (IOException ignore) {
            }
        }
    }

    public static void main(String[] args) throws IOException {
        new GenericServer(5555).start();
    }
}
