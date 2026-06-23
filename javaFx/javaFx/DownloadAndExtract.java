import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class DownloadAndExtract {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java DownloadAndExtract <url> <outDir>");
            System.exit(1);
        }

        String url = args[0];
        Path outDir = Path.of(args[1]);

        try {
            Files.createDirectories(outDir);
            Path zipPath = outDir.resolve("download.zip");
            download(url, zipPath, 0);
            extract(zipPath, outDir);
            Files.deleteIfExists(zipPath);
            System.out.println("Download and extraction complete.");
            System.exit(0);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(2);
        }
    }

    private static void download(String urlString, Path destination, int redirectDepth) throws IOException {
        if (redirectDepth > 5) {
            throw new IOException("Too many HTTP redirects while downloading " + urlString);
        }

        System.out.println("Downloading: " + urlString);
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(30000);
        conn.setRequestProperty("User-Agent", "DownloadAndExtract/1.0");

        int status = conn.getResponseCode();
        if (status >= 300 && status < 400) {
            String location = conn.getHeaderField("Location");
            conn.disconnect();
            if (location == null || location.isBlank()) {
                throw new IOException("Redirect response received without a Location header.");
            }
            URL nextUrl = new URL(url, location);
            download(nextUrl.toString(), destination, redirectDepth + 1);
            return;
        }

        if (status != HttpURLConnection.HTTP_OK) {
            throw new IOException("Failed to download file: HTTP " + status + " " + conn.getResponseMessage());
        }

        try (InputStream in = conn.getInputStream()) {
            Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            conn.disconnect();
        }

        System.out.println("Saved to: " + destination);
    }

    private static void extract(Path zipPath, Path outDir) throws IOException {
        System.out.println("Extracting: " + zipPath + " -> " + outDir);
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path outPath = outDir.resolve(entry.getName()).normalize();
                if (!outPath.startsWith(outDir.normalize())) {
                    throw new IOException("Zip entry is outside target directory: " + entry.getName());
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(outPath);
                } else {
                    Path parent = outPath.getParent();
                    if (parent != null) {
                        Files.createDirectories(parent);
                    }
                    try (OutputStream out = Files.newOutputStream(outPath)) {
                        byte[] buffer = new byte[8192];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            out.write(buffer, 0, len);
                        }
                    }
                }
                zis.closeEntry();
            }
        }
    }
}
