package com.kamwithk.ankiconnectandroid.routing;

import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.SocketAddress;
import android.content.Context;
import fi.iki.elonen.NanoHTTPD;
import fi.iki.elonen.router.RouterNanoHTTPD;

import java.io.IOException;

public class Router extends RouterNanoHTTPD {
    private Context context;
    public static String contentType;

    public Router(Integer port, Context context) throws IOException {
        super(port);

        // Listen on this device only, so other devices on the network cannot connect.
        setServerSocketFactory(() -> new ServerSocket() {
            @Override
            public void bind(SocketAddress endpoint) throws IOException {
                int p = ((InetSocketAddress) endpoint).getPort();
                super.bind(new InetSocketAddress("127.0.0.1", p));
            }
        });
        this.context = context;

        contentType = new ContentType("; charset=UTF-8").getContentTypeHeader();
        addMappings();
        start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
    }

    public void setContext(Context context) {
        this.context = context;
    }

    @Override
    public void addMappings() {
        addRoute("/", RouteHandler.class, this.context);
        addRoute("/localaudio/(.)+", LocalAudioRouteHandler.class, this.context);
        // for some reason, none of these work, so the above is used instead
        // addRoute("/localaudio/:source/(.)+", LocalAudioRouteHandler.class, this.context);
        // addRoute("/localaudio/:source/:file", LocalAudioRouteHandler.class, this.context);
    }
}
