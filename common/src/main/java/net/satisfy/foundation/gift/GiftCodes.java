package net.satisfy.foundation.gift;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public final class GiftCodes {
    private static final String PUBLIC_KEY = "MCowBQYDK2VwAyEARG/CGSX7FwA9Zd4efkwUqzZTBgIjuTAp4n7vO/mjKMI=";
    private static final Pattern FORMAT = Pattern.compile("[a-z_]{1,24}-\\d{4}\\.[A-Za-z0-9_-]{86}");
    private static final int CACHE_LIMIT = 512;
    private static final Map<String, Boolean> CACHE = new ConcurrentHashMap<>();

    private GiftCodes() {
    }

    public static boolean isValid(String owner, String code) {
        if (!FORMAT.matcher(code).matches()) {
            return false;
        }
        String key = owner.toLowerCase(Locale.ROOT) + ":" + code;
        Boolean known = CACHE.get(key);
        if (known != null) {
            return known;
        }
        if (CACHE.size() >= CACHE_LIMIT) {
            CACHE.clear();
        }
        boolean valid = verify(owner, code);
        CACHE.put(key, valid);
        return valid;
    }

    public static String event(String code) {
        return code.substring(0, code.indexOf('.'));
    }

    public static String season(String code) {
        String event = event(code);
        return event.substring(0, event.lastIndexOf('-'));
    }

    private static boolean verify(String owner, String code) {
        try {
            byte[] encoded = Base64.getDecoder().decode(PUBLIC_KEY);
            PublicKey key = KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(encoded));
            Signature signature = Signature.getInstance("Ed25519");
            signature.initVerify(key);
            signature.update(("letsdo-gift:" + event(code) + ":" + owner.toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.getUrlDecoder().decode(code.substring(code.indexOf('.') + 1)));
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }
}
