package org.gradle.wrapper;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Minimal bootstrap for downloading and launching the official Gradle distribution. */
public final class GradleWrapperMain {
    private GradleWrapperMain() { }

    public static void main(String[] args) throws Exception {
        File projectDir = new File(System.getProperty("user.dir")).getCanonicalFile();
        File propertiesFile = new File(projectDir, "gradle/wrapper/gradle-wrapper.properties");
        if (!propertiesFile.isFile()) {
            System.err.println("No se encontró gradle/wrapper/gradle-wrapper.properties en " + projectDir);
            System.exit(1);
        }

        Properties properties = new Properties();
        try (InputStream input = new FileInputStream(propertiesFile)) { properties.load(input); }
        String distributionUrl = properties.getProperty("distributionUrl");
        if (distributionUrl == null || distributionUrl.trim().isEmpty()) {
            System.err.println("Falta distributionUrl en gradle-wrapper.properties");
            System.exit(1);
        }

        String archiveName = distributionUrl.substring(distributionUrl.lastIndexOf('/') + 1);
        String distributionName = archiveName.endsWith(".zip") ? archiveName.substring(0, archiveName.length() - 4) : archiveName;
        File cacheBase = new File(System.getProperty("user.home"), ".gradle/wrapper/dists/" + distributionName + "-bootstrap");
        String extractedFolder = distributionName.endsWith("-bin") ? distributionName.substring(0, distributionName.length() - 4) : distributionName;
        File gradleHome = new File(cacheBase, extractedFolder);
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        File executable = new File(gradleHome, windows ? "bin/gradle.bat" : "bin/gradle");

        if (!executable.isFile()) {
            if (!cacheBase.exists() && !cacheBase.mkdirs()) throw new IllegalStateException("No se pudo crear " + cacheBase);
            File archive = new File(cacheBase, archiveName);
            if (!archive.isFile() || archive.length() == 0) download(distributionUrl, archive);
            extract(archive, cacheBase);
            archive.delete();
        }
        if (!executable.isFile()) throw new IllegalStateException("No se encontró el ejecutable de Gradle en " + gradleHome);
        if (!windows) executable.setExecutable(true);

        List<String> command = new ArrayList<>();
        if (windows) {
            command.add(System.getenv().getOrDefault("COMSPEC", "cmd.exe"));
            command.add("/d");
            command.add("/c");
            StringBuilder line = new StringBuilder("\"").append(executable.getAbsolutePath()).append("\"");
            for (String arg : args) line.append(' ').append(quoteWindows(arg));
            command.add(line.toString());
        } else {
            command.add(executable.getAbsolutePath());
            for (String arg : args) command.add(arg);
        }
        Process process = new ProcessBuilder(command).directory(projectDir).inheritIO().start();
        System.exit(process.waitFor());
    }

    private static String quoteWindows(String value) {
        if (value.indexOf(' ') < 0 && value.indexOf('\t') < 0 && value.indexOf('"') < 0) return value;
        return "\"" + value.replace("\"", "\\\"") + "\"";
    }

    private static void download(String address, File destination) throws Exception {
        System.out.println("Descargando la distribución oficial de Gradle: " + address);
        URL url = new URL(address);
        java.net.URLConnection connection = url.openConnection();
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(60000);
        connection.setRequestProperty("User-Agent", "RepositorioMovilESUCAR-GradleBootstrap/1.0");
        long count = 0;
        try (InputStream input = new BufferedInputStream(connection.getInputStream());
             BufferedOutputStream output = new BufferedOutputStream(new FileOutputStream(destination))) {
            byte[] buffer = new byte[1024 * 128];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
                count += read;
                if (count > 0 && count % (10L * 1024 * 1024) < buffer.length) {
                    System.out.println("Descargados " + (count / (1024 * 1024)) + " MB...");
                }
            }
        } catch (Exception error) {
            destination.delete();
            throw error;
        }
    }

    private static void extract(File archive, File destination) throws Exception {
        Path root = destination.toPath().toAbsolutePath().normalize();
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(new FileInputStream(archive)))) {
            ZipEntry entry;
            byte[] buffer = new byte[1024 * 64];
            while ((entry = zip.getNextEntry()) != null) {
                Path target = root.resolve(entry.getName()).normalize();
                if (!target.startsWith(root)) throw new SecurityException("Entrada ZIP fuera del directorio de destino");
                File output = target.toFile();
                if (entry.isDirectory()) {
                    if (!output.exists() && !output.mkdirs()) throw new IllegalStateException("No se pudo crear " + output);
                } else {
                    File parent = output.getParentFile();
                    if (!parent.exists() && !parent.mkdirs()) throw new IllegalStateException("No se pudo crear " + parent);
                    try (BufferedOutputStream stream = new BufferedOutputStream(new FileOutputStream(output))) {
                        int read;
                        while ((read = zip.read(buffer)) != -1) stream.write(buffer, 0, read);
                    }
                }
                zip.closeEntry();
            }
        }
    }
}
