package thinice;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.Executors;

public class WebUI {
    private static final Path PAGE = Path.of("ui", "index.html");
    private static final List<Heuristic> HEURISTICS = List.of(new H1(), new H2(), new H3());
    private static final int MAX_DEPTH = 12;

    private interface Handler {
        String handle(Map<String, String> query);
    }

    public static void main(String[] args) throws IOException {
        if (!Files.exists(PAGE)) {
            System.out.println("ui/index.html not found. Run this from the project folder.");
            return;
        }
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8787;
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 0);
        server.setExecutor(Executors.newCachedThreadPool());
        server.createContext("/", WebUI::sendPage);
        server.createContext("/api/state", e -> sendJson(e, WebUI::state));
        server.createContext("/api/ai", e -> sendJson(e, WebUI::ai));
        server.start();
        System.out.println("Thin Ice: http://127.0.0.1:" + port + "  (Ctrl+C to stop)");
    }

    private static String state(Map<String, String> query) {
        Board board = replay(query);
        boolean over = board.isGameOver();
        StringJoiner cells = new StringJoiner(",", "[", "]");
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Square s = new Square(r, c);
                String mark = s.equals(board.getPosition(Piece.X)) ? "X"
                        : s.equals(board.getPosition(Piece.O)) ? "O" : board.isBroken(s) ? "#" : "";
                cells.add(text(mark));
            }
        }
        StringJoiner legal = new StringJoiner(",", "[", "]");
        for (Square s : board.getLegalMoves(board.getTurn())) legal.add(text(s.toString()));

        StringJoiner values = new StringJoiner(",", "[", "]");
        for (Heuristic h : HEURISTICS) {
            String item;
            try {
                item = over ? "{}" : "{\"X\":" + number(h.evaluate(new Board(board), Piece.X))
                        + ",\"O\":" + number(h.evaluate(new Board(board), Piece.O)) + "}";
            } catch (RuntimeException e) {
                item = "{\"error\":" + text(describe(e)) + "}";
            }
            values.add(item);
        }
        String hints = "{}";
        String hintError = "null";
        if (query.containsKey("h") && !over) {
            try {
                hints = moveScores(board, heuristic(query), depth(query));
            } catch (RuntimeException e) {
                hintError = text(describe(e));
            }
        }
        return "{\"cells\":" + cells + ",\"turn\":" + text(board.getTurn().toString())
                + ",\"legal\":" + legal
                + ",\"winner\":" + (over ? text(board.getWinner().toString()) : "null")
                + ",\"values\":" + values + ",\"hints\":" + hints + ",\"hintError\":" + hintError + "}";
    }

    private static String moveScores(Board board, Heuristic heuristic, int depth) {
        Piece mover = board.getTurn();
        Heuristic fromMover = new Heuristic() {
            @Override
            public double evaluate(Board b, Piece opponent) {
                return -heuristic.evaluate(b, opponent.opponent());
            }

            @Override
            public String getName() {
                return heuristic.getName();
            }
        };
        StringJoiner out = new StringJoiner(",", "{", "}");
        for (Square move : board.getLegalMoves(mover)) {
            Board child = new Board(board);
            child.makeMove(move);
            double score;
            if (child.isGameOver()) score = Double.POSITIVE_INFINITY;
            else if (depth == 1) score = heuristic.evaluate(child, mover);
            else score = -new Search().findBestMove(child, depth - 1, fromMover).score();
            out.add(text(move.toString()) + ":" + number(score));
        }
        return out.toString();
    }

    private static String ai(Map<String, String> query) {
        Board board = replay(query);
        if (board.isGameOver()) throw new IllegalArgumentException("Game is over");
        long start = System.nanoTime();
        SearchResult result = new Search().findBestMove(board, depth(query), heuristic(query));
        double seconds = (System.nanoTime() - start) / 1e9;
        return "{\"move\":" + text(result.move().toString()) + ",\"score\":" + number(result.score())
                + ",\"seconds\":" + seconds + "}";
    }

    private static Board replay(Map<String, String> query) {
        Board board = new Board();
        String moves = query.getOrDefault("moves", "");
        if (!moves.isEmpty()) {
            for (String m : moves.split(",")) board.makeMove(Square.parse(m));
        }
        return board;
    }

    private static Heuristic heuristic(Map<String, String> query) {
        return HEURISTICS.get(Integer.parseInt(query.get("h")) - 1);
    }

    private static int depth(Map<String, String> query) {
        return Math.max(1, Math.min(MAX_DEPTH, Integer.parseInt(query.get("d"))));
    }

    private static String describe(RuntimeException e) {
        return e instanceof UnsupportedOperationException ? "henüz yazılmadı" : "hata: " + e;
    }

    private static String number(double v) {
        if (Double.isNaN(v)) return "\"NaN\"";
        if (Double.isInfinite(v)) return v > 0 ? "\"+∞\"" : "\"−∞\"";
        return String.valueOf(v == 0 ? 0.0 : v);
    }

    private static String text(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') sb.append('\\').append(c);
            else if (c < ' ') sb.append(' ');
            else sb.append(c);
        }
        return sb.append('"').toString();
    }

    private static void sendPage(HttpExchange exchange) throws IOException {
        boolean root = exchange.getRequestURI().getPath().equals("/");
        send(exchange, root ? 200 : 404, "text/html", root ? Files.readString(PAGE) : "Not found");
    }

    private static void sendJson(HttpExchange exchange, Handler handler) throws IOException {
        int status = 200;
        String body;
        try {
            Map<String, String> query = new HashMap<>();
            String raw = exchange.getRequestURI().getRawQuery();
            if (raw != null) {
                for (String pair : raw.split("&")) {
                    String[] kv = pair.split("=", 2);
                    query.put(kv[0], kv.length < 2 ? "" : URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                }
            }
            body = handler.handle(query);
        } catch (RuntimeException e) {
            status = 400;
            body = "{\"error\":" + text(describe(e)) + "}";
        }
        send(exchange, status, "application/json", body);
    }

    private static void send(HttpExchange exchange, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
