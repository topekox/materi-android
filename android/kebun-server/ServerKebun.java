import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

/**
 * Server latihan untuk aplikasi Kebun. Jalankan dengan: java ServerKebun.java
 *
 * Datanya hanya di memori, jadi kembali seperti semula setiap kali dijalankan.
 */
public class ServerKebun {

    record Tanaman(long id, String nama, int jarakSiram, String catatan) {

        String json() {
            return """
                    {"id":%d,"nama":%s,"jarakSiram":%d,"catatan":%s,"gambar":"gambar/%d.png"}"""
                    .formatted(id, teksJson(nama), jarakSiram, teksJson(catatan), id);
        }
    }

    /** Dilempar kalau permintaannya tidak bisa dipenuhi. */
    static class Ditolak extends RuntimeException {

        final int kode;

        Ditolak(int kode, String pesan) {
            super(pesan);
            this.kode = kode;
        }
    }

    static final int PORT = 8080;

    static final Map<Long, Tanaman> kebun = new TreeMap<>();
    static long idTerakhir = 0;
    static volatile String mode = "normal";

    public static void main(String[] args) throws IOException {
        System.setProperty("java.awt.headless", "true");
        tambah("Lidah mertua", 14, "Tahan di tempat teduh.");
        tambah("Kaktus", 21, "Jangan terlalu sering disiram.");
        tambah("Monstera", 7, "Suka cahaya tidak langsung.");
        tambah("Bunga matahari", 1, "Letakkan di tempat paling cerah.");

        // 127.0.0.1 berarti hanya komputer ini yang bisa membukanya.
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", PORT), 0);
        server.createContext("/", ServerKebun::layani);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("Server kebun menyala di http://127.0.0.1:" + PORT + "/tanaman");
        System.out.println("Ketik lambat, error, atau normal, lalu Enter. Berhenti: Ctrl+C.");
        Scanner masukan = new Scanner(System.in);
        while (masukan.hasNextLine()) {
            String baru = masukan.nextLine().trim();
            if (baru.equals("lambat") || baru.equals("error") || baru.equals("normal")) {
                mode = baru;
                System.out.println("Mode: " + mode);
            }
        }
    }

    static void layani(HttpExchange tukar) throws IOException {
        String metode = tukar.getRequestMethod();
        String jalur = tukar.getRequestURI().getPath();
        int kode;
        try {
            if (mode.equals("lambat")) {
                Thread.sleep(4_000);
            }
            if (mode.equals("error")) {
                throw new Ditolak(500, "Server sedang bermasalah.");
            }
            kode = jawab(tukar, metode, jalur);
        } catch (Ditolak e) {
            kode = e.kode;
            kirim(tukar, kode, "application/json", "{\"pesan\":" + teksJson(e.getMessage()) + "}");
        } catch (InterruptedException e) {
            kode = 503;
            kirim(tukar, kode, "application/json", "{\"pesan\":\"Server berhenti.\"}");
        } finally {
            tukar.close();
        }
        System.out.println(metode + " " + jalur + " -> " + kode);
    }

    static int jawab(HttpExchange tukar, String metode, String jalur) throws IOException {
        String isi = new String(tukar.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Matcher satu = Pattern.compile("/tanaman/(\\d{1,18})").matcher(jalur);
        Matcher gambar = Pattern.compile("/gambar/(\\d{1,18})\\.png").matcher(jalur);

        if (jalur.equals("/tanaman") && metode.equals("GET")) {
            return kirim(tukar, 200, "application/json", semua());
        }
        if (jalur.equals("/tanaman") && metode.equals("POST")) {
            return kirim(tukar, 201, "application/json", simpan(0, isi).json());
        }
        if (satu.matches()) {
            long id = Long.parseLong(satu.group(1));
            switch (metode) {
                case "GET":
                    return kirim(tukar, 200, "application/json", cari(id).json());
                case "PUT":
                    return kirim(tukar, 200, "application/json", simpan(id, isi).json());
                case "DELETE":
                    hapus(id);
                    tukar.sendResponseHeaders(204, -1);
                    return 204;
                default:
                    throw new Ditolak(405, "Metode " + metode + " tidak didukung.");
            }
        }
        if (gambar.matches() && metode.equals("GET")) {
            long id = Long.parseLong(gambar.group(1));
            cari(id);
            tukar.getResponseHeaders().set("Cache-Control", "max-age=86400");
            return kirim(tukar, 200, "image/png", gambar(id));
        }
        throw new Ditolak(404, "Alamat tidak ditemukan.");
    }

    // ---------- Data ----------

    static synchronized String semua() {
        return kebun.values().stream().map(Tanaman::json).collect(Collectors.joining(",", "[", "]"));
    }

    static synchronized Tanaman cari(long id) {
        Tanaman tanaman = kebun.get(id);
        if (tanaman == null) {
            throw new Ditolak(404, "Tanaman tidak ditemukan.");
        }
        return tanaman;
    }

    static synchronized void hapus(long id) {
        cari(id);
        kebun.remove(id);
    }

    /** Id 0 berarti tanaman baru. Server memeriksa semuanya, karena aplikasi bisa saja salah. */
    static synchronized Tanaman simpan(long id, String isi) {
        if (id != 0) {
            cari(id);
        }
        Map<String, String> data = bacaJson(isi);
        String nama = data.getOrDefault("nama", "").trim();
        String catatan = data.getOrDefault("catatan", "").trim();
        int jarakSiram;
        try {
            jarakSiram = Integer.parseInt(data.getOrDefault("jarakSiram", ""));
        } catch (NumberFormatException e) {
            throw new Ditolak(422, "Jarak siram harus berupa angka.");
        }
        if (nama.isEmpty() || nama.length() > 40) {
            throw new Ditolak(422, "Nama harus 1 sampai 40 huruf.");
        }
        if (jarakSiram < 1 || jarakSiram > 60) {
            throw new Ditolak(422, "Jarak siram harus 1 sampai 60 hari.");
        }
        if (kebun.values().stream().anyMatch(t -> t.id() != id && t.nama().equalsIgnoreCase(nama))) {
            throw new Ditolak(409, "Sudah ada tanaman bernama " + nama + ".");
        }
        if (id == 0) {
            return tambah(nama, jarakSiram, catatan);
        }
        Tanaman baru = new Tanaman(id, nama, jarakSiram, catatan);
        kebun.put(id, baru);
        return baru;
    }

    static Tanaman tambah(String nama, int jarakSiram, String catatan) {
        Tanaman baru = new Tanaman(++idTerakhir, nama, jarakSiram, catatan);
        kebun.put(baru.id(), baru);
        return baru;
    }

    // ---------- HTTP dan JSON ----------

    static int kirim(HttpExchange tukar, int kode, String jenis, String isi) throws IOException {
        return kirim(tukar, kode, jenis + "; charset=utf-8", isi.getBytes(StandardCharsets.UTF_8));
    }

    static int kirim(HttpExchange tukar, int kode, String jenis, byte[] isi) throws IOException {
        tukar.getResponseHeaders().set("Content-Type", jenis);
        tukar.sendResponseHeaders(kode, isi.length);
        tukar.getResponseBody().write(isi);
        return kode;
    }

    static String teksJson(String teks) {
        StringBuilder hasil = new StringBuilder("\"");
        for (char huruf : teks.toCharArray()) {
            if (huruf == '"' || huruf == '\\') {
                hasil.append('\\').append(huruf);
            } else if (huruf < ' ') {
                hasil.append("\\u%04x".formatted((int) huruf));
            } else {
                hasil.append(huruf);
            }
        }
        return hasil.append('"').toString();
    }

    /** Cukup untuk objek JSON sederhana tanpa objek di dalamnya. Aplikasi sungguhan memakai library. */
    static Map<String, String> bacaJson(String isi) {
        Map<String, String> hasil = new TreeMap<>();
        Matcher pasangan = Pattern.compile("\"(\\w+)\"\\s*:\\s*(?:\"((?:[^\"\\\\]|\\\\.)*)\"|(-?\\d+))")
                .matcher(isi);
        while (pasangan.find()) {
            String nilai = pasangan.group(2) != null ? tanpaEscape(pasangan.group(2)) : pasangan.group(3);
            hasil.put(pasangan.group(1), nilai);
        }
        return hasil;
    }

    static String tanpaEscape(String teks) {
        return Pattern.compile("\\\\(?:u([0-9a-fA-F]{4})|(.))").matcher(teks).replaceAll(cocok -> {
            if (cocok.group(1) != null) {
                return Matcher.quoteReplacement(
                        String.valueOf((char) Integer.parseInt(cocok.group(1), 16)));
            }
            return Matcher.quoteReplacement(switch (cocok.group(2)) {
                case "n" -> "\n";
                case "t" -> "\t";
                case "r", "b", "f" -> "";
                default -> cocok.group(2);
            });
        });
    }

    // ---------- Gambar ----------

    static final Color[] LATAR = {
            new Color(0xDCEFE0), new Color(0xFCE8D2), new Color(0xDDEBF7), new Color(0xFFF3C9)};

    /** Menggambar tanaman dalam pot. Bentuk dan warnanya ditentukan oleh id. */
    static byte[] gambar(long id) throws IOException {
        int jenis = (int) ((id - 1) % 4);
        BufferedImage kanvas = new BufferedImage(600, 450, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = kanvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(LATAR[jenis]);
        g.fillRect(0, 0, 600, 450);
        g.setColor(LATAR[jenis].darker());
        g.fillRect(0, 390, 600, 60);
        switch (jenis) {
            case 0 -> lidahMertua(g);
            case 1 -> kaktus(g);
            case 2 -> monstera(g);
            default -> matahari(g);
        }
        g.setColor(new Color(0xC4673F));
        g.fillPolygon(new Polygon(new int[]{220, 380, 360, 240}, new int[]{300, 300, 410, 410}, 4));
        g.setColor(new Color(0xA9522F));
        g.fillRoundRect(208, 285, 184, 30, 10, 10);
        g.dispose();
        ByteArrayOutputStream hasil = new ByteArrayOutputStream();
        ImageIO.write(kanvas, "png", hasil);
        return hasil.toByteArray();
    }

    static void lidahMertua(Graphics2D g) {
        int[][] daun = {{235, 150}, {265, 80}, {300, 40}, {335, 95}, {365, 160}};
        for (int[] d : daun) {
            int bawah = 270 + (d[0] - 235) * 60 / 130;
            g.setColor(new Color(0xB9C95A));
            g.fillPolygon(new int[]{bawah - 20, d[0], bawah + 20}, new int[]{300, d[1], 300}, 3);
            g.setColor(new Color(0x3F7D4A));
            g.fillPolygon(new int[]{bawah - 12, d[0], bawah + 12}, new int[]{300, d[1] + 25, 300}, 3);
        }
    }

    static void kaktus(Graphics2D g) {
        g.setColor(new Color(0x4E9A5B));
        g.fillRoundRect(260, 90, 80, 220, 80, 80);
        g.fillRoundRect(195, 150, 36, 80, 36, 36);
        g.fillRoundRect(195, 200, 80, 34, 34, 34);
        g.fillRoundRect(369, 120, 36, 90, 36, 36);
        g.fillRoundRect(325, 180, 80, 34, 34, 34);
        g.setColor(new Color(0xDCEFE0));
        g.setStroke(new BasicStroke(3));
        for (int x = 280; x <= 320; x += 20) {
            for (int y = 125; y < 280; y += 28) {
                g.drawLine(x - 4, y, x + 4, y + 4);
            }
        }
        g.setColor(new Color(0xE76F8A));
        g.fillOval(284, 70, 32, 32);
    }

    static void monstera(Graphics2D g) {
        int[][] daun = {{190, 170}, {300, 90}, {410, 170}, {245, 220}, {355, 220}};
        g.setStroke(new BasicStroke(6));
        for (int[] d : daun) {
            g.setColor(new Color(0x2F6B45));
            g.drawLine(300, 300, d[0], d[1]);
            g.setColor(new Color(0x3C8A57));
            g.fillOval(d[0] - 55, d[1] - 45, 110, 90);
            g.setColor(LATAR[2]);
            for (int i = 0; i < 3; i++) {
                g.fillOval(d[0] - 50 + i * 38, d[1] + (i == 1 ? 24 : 12), 22, 12);
            }
            g.setColor(new Color(0x2F6B45));
            g.drawLine(d[0], d[1] - 40, d[0], d[1] + 30);
        }
    }

    static void matahari(Graphics2D g) {
        g.setColor(new Color(0x4E9A5B));
        g.setStroke(new BasicStroke(12));
        g.drawLine(300, 300, 300, 140);
        g.fillOval(300, 215, 80, 34);
        g.fillOval(220, 235, 80, 34);
        g.setColor(new Color(0xF4B728));
        for (int i = 0; i < 14; i++) {
            AffineTransform putar = AffineTransform.getRotateInstance(i * Math.PI / 7, 300, 125);
            g.fill(putar.createTransformedShape(new Ellipse2D.Double(284, 30, 32, 80)));
        }
        g.setColor(new Color(0x6B4226));
        g.fillOval(258, 83, 84, 84);
    }
}
