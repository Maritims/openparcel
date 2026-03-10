package no.clueless.openparcel.webapi;

import io.javalin.Javalin;
import no.clueless.openparcel.core.BinPackers;
import no.clueless.openparcel.serialization.BinDeserializer;
import no.clueless.openparcel.serialization.ItemDeserializer;

public class Application {
    private final BinDeserializer  binDeserializer;
    private final ItemDeserializer itemDeserializer;
    private final BinPackers       binPackers;

    public Application(BinDeserializer binDeserializer, ItemDeserializer itemDeserializer, BinPackers binPackers) {
        if (binDeserializer == null) {
            throw new IllegalArgumentException("binDeserializer must not be null");
        }
        if (itemDeserializer == null) {
            throw new IllegalArgumentException("itemDeserializer must not be null");
        }
        if (binPackers == null) {
            throw new IllegalArgumentException("binPackers must not be null");
        }
        this.binDeserializer  = binDeserializer;
        this.itemDeserializer = itemDeserializer;
        this.binPackers       = binPackers;
    }

    Javalin createServer() {
        return Javalin.create(config -> {
            config.routes.post("/", ctx -> {
                var body = ctx.bodyAsClass(OpenParcelRequest.class);
                ctx.result(body.toString());
            });
        });
    }

    public void run(String[] args) {
        if (args == null) {
            throw new IllegalArgumentException("args must not be null");
        }

        var server = createServer();
        server.start(7000);
    }

    public static void main(String[] args) {
        new Application(new BinDeserializer(), new ItemDeserializer(), new BinPackers());
    }
}
