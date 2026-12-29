import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.jar.*;

/** Run locally with a JDK. Keytool and jarsigner prompt directly for passwords. */
class PlayUpload {
    private static final String KEY = "lis-upload.p12";
    private static final String ALIAS = "lis-upload";

    static void run(String name, String... args) throws Exception {
        String exe = File.separatorChar == '\\' ? name + ".exe" : name;
        var cmd = new ArrayList<String>();
        cmd.add(Path.of(System.getProperty("java.home"), "bin", exe).toString());
        cmd.addAll(List.of(args));
        if (new ProcessBuilder(cmd).inheritIO().start().waitFor() != 0)
            throw new IOException(name + " failed. Do not upload.");
    }

    static void create() throws Exception {
        if (Files.exists(Path.of(KEY))) throw new IOException("Upload key already exists.");
        run("keytool", "-genkeypair", "-keystore", KEY, "-storetype", "PKCS12",
            "-alias", ALIAS, "-keyalg", "RSA", "-keysize", "3072", "-validity", "10000",
            "-dname", "CN=Feuscel LIS Upload");
        run("keytool", "-exportcert", "-rfc", "-keystore", KEY,
            "-alias", ALIAS, "-file", "lis-upload-certificate.pem");
        System.out.println("Back up the .p12 file and its password before signing.");
    }

    static void sign(Path input, String expected) throws Exception {
        String name = input.getFileName().toString();
        if (!name.endsWith("-UNSIGNED.aab")) throw new IOException("Expected an -UNSIGNED.aab input.");
        var sha = MessageDigest.getInstance("SHA-256");
        String hash = HexFormat.of().formatHex(sha.digest(Files.readAllBytes(input)));
        if (!hash.equalsIgnoreCase(expected)) throw new IOException("Unexpected input checksum.");
        Path output = input.resolveSibling(name.replace("-UNSIGNED.aab", "-PLAY.aab"));
        if (Files.exists(output)) throw new IOException("Output already exists. Verify it first.");
        var certificate = java.security.cert.CertificateFactory.getInstance("X.509");
        java.security.cert.Certificate upload;
        try (var stream = Files.newInputStream(Path.of("lis-upload-certificate.pem"))) {
            upload = certificate.generateCertificate(stream);
        }
        Path tmp = Files.createTempFile(input.toAbsolutePath().getParent(), "signing-", ".tmp");
        try {
            run("jarsigner", "-keystore", KEY, "-storetype", "PKCS12",
                "-signedjar", tmp.toString(), input.toString(), ALIAS);
            run("jarsigner", "-verify", tmp.toString());
            boolean manifest = false;
            try (JarFile jar = new JarFile(tmp.toFile(), true)) {
                for (JarEntry e : Collections.list(jar.entries())) {
                    if (e.isDirectory() || e.getName().startsWith("META-INF/")) continue;
                    try (var in = jar.getInputStream(e)) { in.transferTo(OutputStream.nullOutputStream()); }
                    var certs = e.getCertificates();
                    if (certs == null || !upload.equals(certs[0])) throw new IOException("Unexpected signer");
                    if (e.getName().equals("base/manifest/AndroidManifest.xml")) manifest = true;
                }
            }
            if (!manifest) throw new IOException("Missing Android manifest.");
            Files.move(tmp, output);
            System.out.println("Verified upload certificate SHA-256 " +
                HexFormat.ofDelimiter(":").withUpperCase().formatHex(sha.digest(upload.getEncoded())));
            System.out.println("Upload this file only: " + output);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("create")) create();
        else if (args.length == 3 && args[0].equals("sign")) sign(Path.of(args[1]), args[2]);
        else throw new IllegalArgumentException("Expected create or sign FILE-UNSIGNED.aab SHA256");
    }
}
