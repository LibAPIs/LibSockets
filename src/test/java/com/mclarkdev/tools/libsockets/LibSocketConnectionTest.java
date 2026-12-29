package com.mclarkdev.tools.libsockets;

import static org.junit.Assert.*;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.Test;

import com.mclarkdev.tools.libsockets.lib.LibSocketConnectionCallback;

public class LibSocketConnectionTest {

    @Test(timeout = 8000)
    public void sendsSingleLinesAndReportsCleanPeerClose() throws Exception {
        BlockingQueue<Object> events = new LinkedBlockingQueue<>();
        LibSocketConnectionCallback callback = new LibSocketConnectionCallback() {
            public void onConnect(LibSocketConnection connection) {
                events.add(connection);
            }
            public void onMessage(LibSocketConnection connection, String message) {
                events.add(message);
            }
            public void onDisconnect(LibSocketConnection connection, Throwable cause) {
                events.add(cause);
            }
        };
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (ServerSocket listener = new ServerSocket(0, 1, loopback);
             Socket client = new Socket(loopback, listener.getLocalPort());
             Socket peer = listener.accept()) {
            peer.setSoTimeout(2000);
            LibSocketConnection connection = new LibSocketConnection(client, callback);
            assertSame(connection, events.poll(2, TimeUnit.SECONDS));
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    peer.getInputStream(), StandardCharsets.UTF_8));
            for (String line : new String[] {"register", "event"}) {
                connection.write(line.getBytes(StandardCharsets.UTF_8));
                assertEquals(line, reader.readLine());
            }
            peer.getOutputStream().write("café\n".getBytes(StandardCharsets.UTF_8));
            peer.shutdownOutput();
            assertEquals("café", events.poll(2, TimeUnit.SECONDS));
            assertTrue(events.poll(2, TimeUnit.SECONDS) instanceof EOFException);
            assertNull(reader.readLine());
            assertTrue(events.isEmpty());
        }
    }
}
