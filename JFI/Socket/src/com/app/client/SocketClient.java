package com.app.client;

import com.app.protocol.ProtocolUtils;
import com.app.protocol.ProtocolUtils.Response;

import java.io.*;
import java.net.Socket;

public class SocketClient {
    private final String host;
    private final int port;
    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;

    public SocketClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
    }

    public Response send(
            String className,
            String methodName,
            Object[] args,
            String[] types) throws IOException {
        String reqText = ProtocolUtils.buildRequest(className, methodName, args, types);
        out.write(reqText);
        out.newLine();
        out.flush();
        String respText = in.readLine();
        return ProtocolUtils.parseResponse(respText);
    }

    public void close() throws IOException {
        socket.close();
    }
}