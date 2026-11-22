import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HexFormat;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Spike Story 0.1 (S0, S3, S4, S5). Vứt đi được; không phải apps/api.
 * Chạy: ZALO_APP_SECRET=... java ZaloLoginSpike.java   |   java ZaloLoginSpike.java --selftest
 * Không log token, proof hay thân trả về của Graph.
 */
public class ZaloLoginSpike {

    static final String GRAPH_ME = "https://graph.zalo.me/v2.0/me?fields=id";
    static final Pattern TOKEN = Pattern.compile("\"accessToken\"\\s*:\\s*\"([^\"\\\\]+)\"");
    static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    static String secret;

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("--selftest")) {
            selftest();
            return;
        }
        secret = System.getenv("ZALO_APP_SECRET");
        if (secret == null || secret.isBlank()) {
            System.err.println("Thiếu biến môi trường: ZALO_APP_SECRET");
            System.exit(1);
        }
        String port = System.getenv().getOrDefault("PORT", "8080");
        HttpServer server = HttpServer.create(new InetSocketAddress(Integer.parseInt(port)), 0);
        server.createContext("/", ZaloLoginSpike::handle);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("spike nghe ở cổng " + port);
    }

    static void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        String origin = ex.getRequestHeaders().getFirst("Origin");
        System.out.println(method + " " + path + " origin=" + origin);
        try (ex) {
            // ponytail: phản chiếu mọi Origin chỉ để đo origin thật (S5); bản chính thức dùng danh sách cố định (AD-24).
            if (origin != null) {
                ex.getResponseHeaders().set("Access-Control-Allow-Origin", origin);
                ex.getResponseHeaders().set("Vary", "Origin");
            }
            if (method.equals("OPTIONS")) {
                ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, ngrok-skip-browser-warning");
                ex.getResponseHeaders().set("Access-Control-Max-Age", "600");
                ex.sendResponseHeaders(204, -1);
            } else if (method.equals("GET") && path.equals("/spike/ping")) {
                send(ex, 200, "{\"origin\":" + json(origin)
                        + ",\"host\":" + json(ex.getRequestHeaders().getFirst("Host"))
                        + ",\"forwardedProto\":" + json(ex.getRequestHeaders().getFirst("X-Forwarded-Proto")) + "}");
            } else if (method.equals("POST") && path.equals("/spike/zalo/me")) {
                Matcher m = TOKEN.matcher(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                if (!m.find()) {
                    send(ex, 400, "{\"error\":\"MISSING_TOKEN\"}");
                    return;
                }
                send(ex, 200, "{\"origin\":" + json(origin) + ",\"results\":" + callGraph(m.group(1)) + "}");
            } else {
                send(ex, 404, "{\"error\":\"NOT_FOUND\"}");
            }
        } catch (Exception e) {
            System.out.println("lỗi xử lý " + path + ": " + e.getClass().getSimpleName());
        }
    }

    /** Ba biến thể gọi song song; lỗi của một biến thể chỉ nằm trong kết quả của biến thể đó. */
    static String callGraph(String token) {
        String proof = appsecretProof(token, secret);
        HttpRequest.Builder base = HttpRequest.newBuilder().timeout(Duration.ofSeconds(10)).header("access_token", token);
        var headerProof = call(base.copy().uri(URI.create(GRAPH_ME)).header("appsecret_proof", proof).build());
        var noProof = call(base.copy().uri(URI.create(GRAPH_ME)).build());
        var queryProof = call(base.copy().uri(URI.create(GRAPH_ME + "&appsecret_proof=" + proof)).build());
        return "{\"header-proof\":" + headerProof.join()
                + ",\"no-proof\":" + noProof.join()
                + ",\"query-proof\":" + queryProof.join() + "}";
    }

    static CompletableFuture<String> call(HttpRequest req) {
        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).handle((r, e) -> e == null
                ? "{\"status\":" + r.statusCode() + ",\"body\":" + json(r.body()) + "}"
                : "{\"status\":null,\"error\":" + json(String.valueOf(e.getCause() != null ? e.getCause() : e)) + "}");
    }

    static String appsecretProof(String token, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(token.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** RFC 4231 test case 2. */
    static void selftest() {
        String want = "5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843";
        String got = appsecretProof("what do ya want for nothing?", "Jefe");
        if (!want.equals(got)) {
            System.err.println("selftest FAIL: " + got);
            System.exit(1);
        }
        System.out.println("selftest ok");
    }

    static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
    }

    static String json(String s) {
        if (s == null) return "null";
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> b.append(c < 0x20 ? String.format("\\u%04x", (int) c) : String.valueOf(c));
            }
        }
        return b.append('"').toString();
    }
}
