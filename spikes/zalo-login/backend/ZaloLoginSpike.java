import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Spike Story 0.1 (S0, S3, S4, S5), 0.2 (S1, S2, S10) và 0.3 (S6). Vứt đi được; không phải apps/api.
 * Chạy: ZALO_APP_SECRET=... java ZaloLoginSpike.java   |   java ZaloLoginSpike.java --selftest
 * Không log token, proof, Authorization, khóa Maps hay thân trả về của Graph; số điện thoại, tọa độ chỉ trả bản đã che.
 */
public class ZaloLoginSpike {

    static final String GRAPH_ME = "https://graph.zalo.me/v2.0/me?fields=id";
    static final String GRAPH_INFO = "https://graph.zalo.me/v2.0/me/info";
    static final Pattern TOKEN = Pattern.compile("\"accessToken\"\\s*:\\s*\"([^\"\\\\]+)\"");
    static final Pattern CODE = Pattern.compile("\"code\"\\s*:\\s*\"([^\"\\\\]+)\"");
    static final Pattern NUMBER = Pattern.compile("(\"number\"\\s*:\\s*)\"?\\+?(\\d+)\"?");
    static final Pattern COORD = Pattern.compile("(\"(?:latitude|longitude)\"\\s*:\\s*)\"?(-?\\d+(?:\\.\\d+)?)\"?");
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
                ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization, ngrok-skip-browser-warning");
                ex.getResponseHeaders().set("Access-Control-Max-Age", "600");
                ex.sendResponseHeaders(204, -1);
            } else if (method.equals("GET") && path.equals("/spike/ping")) {
                send(ex, 200, "{\"origin\":" + json(origin)
                        + ",\"host\":" + json(ex.getRequestHeaders().getFirst("Host"))
                        + ",\"forwardedProto\":" + json(ex.getRequestHeaders().getFirst("X-Forwarded-Proto")) + "}");
            } else if (method.equals("GET") && path.equals("/spike/maps-key")) {
                // Đọc mỗi lần gọi: đổi khóa (có/không giới hạn referrer) chỉ cần chạy lại backend, không phải deploy lại.
                String key = System.getenv("GOOGLE_MAPS_KEY");
                if (key == null || key.isBlank()) send(ex, 404, "{\"error\":\"NO_MAPS_KEY\"}");
                else send(ex, 200, "{\"key\":" + json(key) + "}");
            } else if (method.equals("POST") && path.equals("/spike/zalo/me")) {
                Matcher m = TOKEN.matcher(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                if (!m.find()) {
                    send(ex, 400, "{\"error\":\"MISSING_TOKEN\"}");
                    return;
                }
                send(ex, 200, "{\"origin\":" + json(origin) + ",\"results\":" + callGraph(m.group(1)) + "}");
            } else if (method.equals("POST") && path.equals("/spike/upload")) {
                send(ex, 200, uploadInfo(ex, null));
            } else if (method.equals("POST") && path.equals("/spike/upload-zalo")) {
                String q = ex.getRequestURI().getRawQuery();
                Matcher t = Pattern.compile("(?:^|&)ticket=([^&]*)").matcher(q == null ? "" : q);
                String ticket = t.find() ? t.group(1) : null;
                System.out.println("  ticket=" + ticket);
                String info = uploadInfo(ex, ticket);
                // Dạng JSON server mẫu của openMediaPicker; Zalo trả nguyên thân này về Mini App trong `data`.
                send(ex, 200, info.contains("\"name\":\"file\"")
                        ? "{\"error\":0,\"message\":\"Success\",\"data\":{\"urls\":[" + json("https://" + ex.getRequestHeaders().getFirst("Host") + "/spike/not-stored") + "]," + info.substring(1) + "}"
                        : "{\"error\":-1,\"message\":\"Fail\"}");
            } else if (method.equals("POST") && path.equals("/spike/zalo/info")) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Matcher tok = TOKEN.matcher(body), code = CODE.matcher(body);
                if (!tok.find() || !code.find()) {
                    send(ex, 400, "{\"error\":\"MISSING_TOKEN\"}");
                    return;
                }
                send(ex, 200, callInfo(tok.group(1), code.group(1)));
            } else {
                send(ex, 404, "{\"error\":\"NOT_FOUND\"}");
            }
        } catch (Exception e) {
            System.out.println("lỗi xử lý " + path + ": " + e.getClass().getSimpleName());
        }
    }

    /**
     * Bốn biến thể gọi song song; lỗi của một biến thể chỉ nằm trong kết quả của biến thể đó.
     * bad-proof là đối chứng âm: proof đúng dạng nhưng sai giá trị. Bị từ chối thì Graph có kiểm proof và công thức đúng;
     * vẫn nhận id thì Graph bỏ qua proof, công thức chưa được kiểm.
     */
    static String callGraph(String token) {
        String proof = appsecretProof(token, secret);
        HttpRequest.Builder base = HttpRequest.newBuilder().timeout(Duration.ofSeconds(10)).header("access_token", token);
        var headerProof = call(base.copy().uri(URI.create(GRAPH_ME)).header("appsecret_proof", proof).build());
        var noProof = call(base.copy().uri(URI.create(GRAPH_ME)).build());
        var queryProof = call(base.copy().uri(URI.create(GRAPH_ME + "&appsecret_proof=" + proof)).build());
        var badProof = call(base.copy().uri(URI.create(GRAPH_ME)).header("appsecret_proof", appsecretProof(token + "x", secret)).build());
        return "{\"header-proof\":" + headerProof.join()
                + ",\"no-proof\":" + noProof.join()
                + ",\"query-proof\":" + queryProof.join()
                + ",\"bad-proof\":" + badProof.join() + "}";
    }

    /** Đổi token của getPhoneNumber/getLocation lấy dữ liệu; thân Graph đã che trước khi trả. */
    static String callInfo(String accessToken, String code) {
        HttpRequest req = HttpRequest.newBuilder(URI.create(GRAPH_INFO)).timeout(Duration.ofSeconds(10))
                .header("access_token", accessToken).header("code", code).header("secret_key", secret).build();
        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).handle((r, e) -> e == null
                ? "{\"status\":" + r.statusCode() + ",\"body\":" + json(maskInfo(r.body())) + "}"
                : "{\"status\":null,\"error\":" + json(String.valueOf(e.getCause() != null ? e.getCause() : e)) + "}").join();
    }

    /** Số điện thoại chỉ giữ 3 số cuối, tọa độ làm tròn 2 chữ số; các trường khác (error, message...) giữ nguyên. */
    static String maskInfo(String body) {
        String s = NUMBER.matcher(body).replaceAll(m -> Matcher.quoteReplacement(
                m.group(1) + "\"…" + m.group(2).substring(Math.max(0, m.group(2).length() - 3)) + "\""));
        return COORD.matcher(s).replaceAll(m -> Matcher.quoteReplacement(
                m.group(1) + "\"" + new BigDecimal(m.group(2)).setScale(2, RoundingMode.HALF_UP).toPlainString() + "\""));
    }

    record Part(String name, String filename, String contentType, byte[] data) {}

    /** Đọc thân multipart/form-data chỉ bằng JDK. Không phải multipart hoặc thiếu boundary: danh sách rỗng. */
    static List<Part> parseMultipart(String contentType, byte[] body) {
        List<Part> parts = new ArrayList<>();
        if (contentType == null || !contentType.toLowerCase().startsWith("multipart/form-data")) return parts;
        Matcher b = Pattern.compile("boundary=\"?([^\";\\s]+)\"?", Pattern.CASE_INSENSITIVE).matcher(contentType);
        if (!b.find()) return parts;
        // ISO-8859-1 ánh xạ 1 byte = 1 char, nên cắt chuỗi rồi đổi lại byte không làm hỏng dữ liệu nhị phân.
        String s = new String(body, StandardCharsets.ISO_8859_1);
        String delim = "--" + b.group(1);
        int pos = s.indexOf(delim);
        while (pos >= 0) {
            int start = pos + delim.length();
            if (s.startsWith("--", start)) break;
            start = s.indexOf("\r\n", start) + 2;
            int next = s.indexOf("\r\n" + delim, start);
            int headEnd = s.indexOf("\r\n\r\n", start);
            if (start < 2 || next < 0 || headEnd < 0 || headEnd > next) break;
            Map<String, String> headers = new HashMap<>();
            for (String line : new String(s.substring(start, headEnd).getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8).split("\r\n")) {
                int c = line.indexOf(':');
                if (c > 0) headers.put(line.substring(0, c).trim().toLowerCase(), line.substring(c + 1).trim());
            }
            String disp = headers.getOrDefault("content-disposition", "");
            parts.add(new Part(param(disp, "name"), param(disp, "filename"), headers.get("content-type"),
                    s.substring(headEnd + 4, next).getBytes(StandardCharsets.ISO_8859_1)));
            pos = next + 2;
        }
        return parts;
    }

    static String param(String header, String key) {
        Matcher m = Pattern.compile("(?:^|;)\\s*" + key + "=\"([^\"]*)\"").matcher(header);
        return m.find() ? m.group(1) : null;
    }

    static String magic(byte[] d) {
        if (d.length >= 3 && (d[0] & 0xff) == 0xFF && (d[1] & 0xff) == 0xD8 && (d[2] & 0xff) == 0xFF) return "jpeg";
        if (d.length >= 4 && (d[0] & 0xff) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G') return "png";
        if (d.length >= 12 && new String(d, 4, 4, StandardCharsets.ISO_8859_1).equals("ftyp")
                && List.of("heic", "heix", "heim", "heis", "hevc", "hevx", "mif1", "msf1").contains(new String(d, 8, 4, StandardCharsets.ISO_8859_1))) return "heic";
        return "unknown";
    }

    /** Có đoạn `Exif\0\0` (APP1 của JPEG, khối Exif của HEIC) ở bất kỳ đâu trong file. */
    static boolean hasExifMarker(byte[] d) {
        return new String(d, StandardCharsets.ISO_8859_1).contains("Exif\0\0");
    }

    /** JSON mô tả request tải ảnh; không chứa nội dung Authorization, chỉ có/không và độ dài. Cũng ghi log một dòng. */
    static String uploadInfo(HttpExchange ex, String ticket) throws IOException {
        String auth = ex.getRequestHeaders().getFirst("Authorization");
        String ct = ex.getRequestHeaders().getFirst("Content-Type");
        byte[] body = ex.getRequestBody().readAllBytes();
        StringBuilder out = new StringBuilder("{\"authorization\":{\"present\":" + (auth != null) + ",\"length\":" + (auth == null ? 0 : auth.length()) + "}"
                + ",\"contentType\":" + json(ct) + ",\"bytes\":" + body.length
                + (ticket == null ? "" : ",\"ticket\":" + json(ticket)) + ",\"parts\":[");
        StringBuilder log = new StringBuilder("  authorization=" + (auth == null ? "không" : "có(" + auth.length() + ")") + " bytes=" + body.length);
        List<Part> parts = parseMultipart(ct, body);
        for (int i = 0; i < parts.size(); i++) {
            Part p = parts.get(i);
            String m = magic(p.data());
            boolean exif = hasExifMarker(p.data());
            out.append(i == 0 ? "" : ",").append("{\"name\":").append(json(p.name())).append(",\"filename\":").append(json(p.filename()))
                    .append(",\"contentType\":").append(json(p.contentType())).append(",\"bytes\":").append(p.data().length)
                    .append(",\"magic\":").append(json(m)).append(",\"exifMarker\":").append(exif).append("}");
            log.append(" part=").append(p.name()).append(':').append(p.data().length).append(':').append(m).append(":exif=").append(exif);
        }
        System.out.println(log);
        return out.append("]}").toString();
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

    /** HMAC theo RFC 4231 test case 2; parseMultipart trên thân dựng sẵn; maskInfo trên hai mẫu Graph. */
    static void selftest() {
        check(appsecretProof("what do ya want for nothing?", "Jefe"), "5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843");

        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1, 0, 16, 'E', 'x', 'i', 'f', 0, 0, (byte) 0x80, '\r', '\n', (byte) 0xFF, (byte) 0xD9};
        String head = "--XyZ\r\nContent-Disposition: form-data; name=\"note\"\r\n\r\nxin chào\r\n"
                + "--XyZ\r\nContent-Disposition: form-data; name=\"file\"; filename=\"ảnh.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n";
        byte[] h = head.getBytes(StandardCharsets.UTF_8), t = "\r\n--XyZ--\r\n".getBytes(StandardCharsets.UTF_8);
        byte[] body = new byte[h.length + jpeg.length + t.length];
        System.arraycopy(h, 0, body, 0, h.length);
        System.arraycopy(jpeg, 0, body, h.length, jpeg.length);
        System.arraycopy(t, 0, body, h.length + jpeg.length, t.length);
        List<Part> parts = parseMultipart("multipart/form-data; boundary=XyZ", body);
        check(parts.size() + "", "2");
        check(new String(parts.get(0).data(), StandardCharsets.UTF_8), "xin chào");
        Part f = parts.get(1);
        check(f.name() + "|" + f.filename() + "|" + f.contentType() + "|" + f.data().length + "|" + magic(f.data()) + "|" + hasExifMarker(f.data()),
                "file|ảnh.jpg|image/jpeg|" + jpeg.length + "|jpeg|true");
        check(parseMultipart("multipart/form-data; Boundary=XyZ ; charset=utf-8", body).size() + "", "2");
        check(parseMultipart("application/json", body).size() + "", "0");
        check(hasExifMarker(new byte[]{(byte) 0x89, 'P', 'N', 'G'}) + magic(new byte[]{(byte) 0x89, 'P', 'N', 'G'}), "falsepng");

        check(maskInfo("{\"data\":{\"number\":\"84912345678\"},\"error\":0,\"message\":\"Success\"}"),
                "{\"data\":{\"number\":\"…678\"},\"error\":0,\"message\":\"Success\"}");
        check(maskInfo("{\"data\":{\"provider\":\"gps\",\"latitude\":\"16.0544563\",\"longitude\":\"108.2021667\",\"timestamp\":\"1732262400000\"},\"error\":0,\"message\":\"Success\"}"),
                "{\"data\":{\"provider\":\"gps\",\"latitude\":\"16.05\",\"longitude\":\"108.20\",\"timestamp\":\"1732262400000\"},\"error\":0,\"message\":\"Success\"}");
        System.out.println("selftest ok");
    }

    static void check(String got, String want) {
        if (!want.equals(got)) {
            System.err.println("selftest FAIL: got " + got + ", want " + want);
            System.exit(1);
        }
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
