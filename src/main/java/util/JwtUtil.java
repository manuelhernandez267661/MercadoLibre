package util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.naming.InitialContext;
import javax.naming.NamingException;

/**
 * Utilidad para crear y validar tokens JWT firmados con HMAC-SHA256.
 */
public final class JwtUtil {

    private static volatile String cachedSecret;

    private JwtUtil() {
    }

    private static String getSecret() {
        if (cachedSecret != null) {
            return cachedSecret;
        }
        String secret = System.getenv("JWT_SECRET");
        if (isInvalidSecret(secret)) {
            secret = System.getProperty("JWT_SECRET");
        }
        if (isInvalidSecret(secret)) {
            secret = lookupJndiSecret();
        }
        if (isInvalidSecret(secret)) {
            throw new IllegalStateException(
                    "JWT_SECRET debe configurarse con al menos 32 caracteres (variable de entorno o JNDI jwtSecret)");
        }
        cachedSecret = secret;
        return secret;
    }

    private static boolean isInvalidSecret(String secret) {
        return secret == null || secret.trim().length() < 32;
    }

    private static String lookupJndiSecret() {
        try {
            Object val = new InitialContext().lookup("java:comp/env/jwtSecret");
            return val != null ? val.toString() : null;
        } catch (NamingException ignored) {
            return null;
        }
    }

    public static String create(int userId, String email, String role) {
        JsonObject header = new JsonObject();
        header.addProperty("alg", "HS256");
        header.addProperty("typ", "JWT");

        Instant now = Instant.now();
        JsonObject payload = new JsonObject();
        payload.addProperty("sub", String.valueOf(userId));
        payload.addProperty("email", email);
        payload.addProperty("role", role);
        payload.addProperty("iat", now.getEpochSecond());
        payload.addProperty("exp", now.plusSeconds(8 * 60 * 60).getEpochSecond());

        String body = base64(header) + "." + base64(payload);
        return body + "." + sign(body);
    }

    public static JsonObject validate(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }

        String token = authorization.substring(7).trim();
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }

        byte[] expectedSig = sign(parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8);
        byte[] actualSig = parts[2].getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expectedSig, actualSig)) {
            return null;
        }

        try {
            JsonObject payload = JsonParser.parseString(
                    new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8)
            ).getAsJsonObject();

            if (!payload.has("exp") || payload.get("exp").getAsLong() < Instant.now().getEpochSecond()) {
                return null;
            }
            return payload;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String base64(JsonObject json) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(getSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo firmar el token JWT", e);
        }
    }
}
