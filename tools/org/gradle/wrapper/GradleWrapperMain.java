package org.gradle.wrapper;

import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Duration;
import java.util.*;
import java.util.zip.*;

/**
 * Minimal audited distribution launcher created for this course ZIP.
 * It is NOT the Gradle project's official Gradle Wrapper JAR.
 * It downloads a SHA-256-verified Gradle ZIP and executes its gradle/gradle.bat.
 * When possible, replace it with the official JAR produced by `gradle wrapper`.
 */
public final class GradleWrapperMain {
    private GradleWrapperMain() {}

    public static void main(String[] args) {
        try {
            Path root = Paths.get(GradleWrapperMain.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).toAbsolutePath()
                .getParent().getParent().getParent();
            Path propertiesPath = root.resolve("gradle/wrapper/gradle-wrapper.properties");
            Properties settings = new Properties();
            try (InputStream in = Files.newInputStream(propertiesPath)) { settings.load(in); }
            String url = Objects.requireNonNull(settings.getProperty("distributionUrl"), "Missing distributionUrl");
            String sha = Objects.requireNonNull(settings.getProperty("distributionSha256Sum"), "Missing distributionSha256Sum");
            if (!sha.matches("[a-fA-F0-9]{64}")) throw new IllegalArgumentException("Invalid distribution SHA-256");
            URI uri = URI.create(url);
            if (!("https".equals(uri.getScheme()) || "file".equals(uri.getScheme()))) {
                throw new SecurityException("Gradle distribution URL must be HTTPS");
            }
            String filename = Paths.get(uri.getPath()).getFileName().toString();
            if (!filename.matches("gradle-[0-9]+\\.[0-9]+(?:\\.[0-9]+)?-bin\\.zip")) {
                throw new IllegalArgumentException("Unrecognized Gradle ZIP name: " + filename);
            }
            String version = filename.substring("gradle-".length(), filename.length() - "-bin.zip".length());
            Path home = Optional.ofNullable(System.getenv("GRADLE_USER_HOME"))
                .map(Paths::get).orElseGet(() -> Paths.get(System.getProperty("user.home"), ".gradle"));
            Path installDir = home.resolve("wrapper/dists/gradle-" + version + "-bin");
            Path gradleRoot = installDir.resolve("gradle-" + version);
            String executable = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win")
                ? "gradle.bat" : "gradle";
            Path executablePath = gradleRoot.resolve("bin").resolve(executable);

            Files.createDirectories(installDir);
            // Lock prevents two builds from extracting the same ZIP simultaneously.
            try (RandomAccessFile raf = new RandomAccessFile(installDir.resolve(".bootstrap.lock").toFile(), "rw");
                 java.nio.channels.FileLock lock = raf.getChannel().lock()) {
                if (!Files.isRegularFile(executablePath)) {
                    Path zip = installDir.resolve(filename);
                    if (!Files.isRegularFile(zip) || !sha256(zip).equalsIgnoreCase(sha)) {
                        Files.deleteIfExists(zip);
                        Path tmp = installDir.resolve(filename + ".partial");
                        System.out.println("Descargando Gradle " + version + " desde " + uri + " ...");
                        if ("file".equals(uri.getScheme())) {
                            Files.copy(Paths.get(uri), tmp, StandardCopyOption.REPLACE_EXISTING);
                        } else {
                            HttpClient http = HttpClient.newBuilder()
                                .followRedirects(HttpClient.Redirect.NORMAL)
                                .connectTimeout(Duration.ofSeconds(40)).build();
                            HttpRequest req = HttpRequest.newBuilder(uri)
                                .GET().timeout(Duration.ofMinutes(15)).build();
                            HttpResponse<Path> response = http.send(req, HttpResponse.BodyHandlers.ofFile(tmp));
                            if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode());
                        }
                        if (!sha256(tmp).equalsIgnoreCase(sha)) {
                            Files.deleteIfExists(tmp);
                            throw new SecurityException("SHA-256 verification failed for Gradle ZIP");
                        }
                        Files.move(tmp, zip, StandardCopyOption.REPLACE_EXISTING);
                    }
                    System.out.println("Extrayendo Gradle " + version + " ...");
                    unpackZip(zip, installDir);
                    if (!Files.isRegularFile(executablePath)) {
                        throw new IOException("Cannot locate Gradle after extraction: " + executablePath);
                    }
                }
            }
            ArrayList<String> command = new ArrayList<>();
            if (executable.equals("gradle.bat")) {
                command.add("cmd.exe"); command.add("/c"); command.add(executablePath.toString());
            } else {
                command.add("sh"); command.add(executablePath.toString());
            }
            Collections.addAll(command, args);
            Process process = new ProcessBuilder(command).directory(root.toFile())
                .inheritIO().start();
            System.exit(process.waitFor());
        } catch (Exception ex) {
            System.err.println("No se pudo iniciar Gradle: " + ex.getMessage());
            ex.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static String sha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192]; int read;
            while ((read = input.read(buffer)) != -1) digest.update(buffer, 0, read);
        }
        StringBuilder result = new StringBuilder();
        for (byte b : digest.digest()) result.append(String.format("%02x", b & 255));
        return result.toString();
    }

    private static void unpackZip(Path file, Path output) throws IOException {
        try (ZipInputStream stream = new ZipInputStream(Files.newInputStream(file))) {
            ZipEntry entry;
            while ((entry = stream.getNextEntry()) != null) {
                Path target = output.resolve(entry.getName()).normalize();
                if (!target.startsWith(output)) throw new SecurityException("Zip path escape");
                if (entry.isDirectory()) Files.createDirectories(target);
                else {
                    Files.createDirectories(target.getParent());
                    Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);
                }
                stream.closeEntry();
            }
        }
    }
}
