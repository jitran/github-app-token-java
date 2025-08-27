import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.bouncycastle.util.io.pem.PemReader;
import org.kohsuke.github.*;

import java.io.FileReader;
import java.security.interfaces.RSAPrivateKey;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Date;
import java.util.Base64;

public class GenerateInstallationToken {
    // Replace with your actual values
    private static final String APP_ID = System.getenv("APP_ID");
    private static final long INSTALLATION_ID = Long.parseLong(System.getenv("INSTALLATION_ID"));
    private static final String PRIVATE_KEY_PATH = System.getenv("PRIVATE_KEY_PATH");

    public static void main(String[] args) throws Exception {
        String jwt = generateJWT(APP_ID, PRIVATE_KEY_PATH);

        GitHub github = new GitHubBuilder().withJwtToken(jwt).build();

        GHApp app = github.getApp();
        GHAppInstallation installation = app.getInstallationById(INSTALLATION_ID);
        GHAppInstallationToken token = installation.createToken().create();

        System.out.println("Installation Token: " + token.getToken());
        System.out.println("Expires at: " + token.getExpiresAt());
    }

    // Reads a PEM private key file and returns an RSAPrivateKey
    private static RSAPrivateKey readPrivateKey(String filename) throws Exception {
        PemReader pemReader = new PemReader(new FileReader(filename));
        byte[] pemContent = pemReader.readPemObject().getContent();
        pemReader.close();
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(pemContent);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return (RSAPrivateKey) kf.generatePrivate(keySpec);
    }

    // Generates a JWT for GitHub App authentication
    private static String generateJWT(String appId, String privateKeyPath) throws Exception {
        RSAPrivateKey privateKey = readPrivateKey(privateKeyPath);
        long now = System.currentTimeMillis();
        Algorithm algorithm = Algorithm.RSA256(null, privateKey);

        return JWT.create()
            .withIssuer(appId)
            .withIssuedAt(new Date(now))
            .withExpiresAt(new Date(now + 600000)) // 10 minutes
            .sign(algorithm);
    }
}