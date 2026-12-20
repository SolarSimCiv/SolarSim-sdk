package net.notaglitch.solarsim.sandbox;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * Pure-Java RFC 8032 Ed25519 key generation, signing, and verification.
 * Runs identically on Android API 21–36 (where JCA Ed25519 is unavailable pre-API 33)
 * and JVM 17–25 without any external cryptography library.
 */
public final class Ed25519Signer {
    private static final BigInteger P = BigInteger.ONE.shiftLeft(255).subtract(BigInteger.valueOf(19));
    private static final BigInteger L = BigInteger.ONE.shiftLeft(252)
            .add(new BigInteger("27742317777372353535851937790883648493"));
    private static final BigInteger D = BigInteger.valueOf(-121665)
            .multiply(BigInteger.valueOf(121666).modInverse(P)).mod(P);
    private static final BigInteger TWO_D = D.shiftLeft(1).mod(P);
    private static final BigInteger SQRT_M1 = BigInteger.TWO.modPow(P.subtract(BigInteger.ONE).shiftRight(2), P);
    private static final BigInteger INV_8 = BigInteger.valueOf(8).modInverse(P);

    private static final BigInteger BY = BigInteger.valueOf(4).multiply(BigInteger.valueOf(5).modInverse(P)).mod(P);
    private static final BigInteger BX = recoverX(BY, 0);
    private static final ExtPoint B = new ExtPoint(BX, BY, BigInteger.ONE, BX.multiply(BY).mod(P));

    public static final String PRIV_HEADER = "SOLARSIM-ED25519-PRIV-V1:";
    public static final String PUB_HEADER = "SOLARSIM-ED25519-PUB-V1:";

    public record KeyPair(byte[] privateKeySeed, byte[] publicKey) {
        public String encodePrivate() {
            return PRIV_HEADER + Base64.getEncoder().encodeToString(privateKeySeed);
        }

        public String encodePublic() {
            return PUB_HEADER + Base64.getEncoder().encodeToString(publicKey);
        }

        public String fingerprint() {
            return Ed25519Signer.fingerprint(publicKey);
        }
    }

    private Ed25519Signer() {}

    public static KeyPair generateKeyPair() {
        byte[] seed = new byte[32];
        new SecureRandom().nextBytes(seed);
        return fromSeed(seed);
    }

    public static KeyPair fromSeed(byte[] seed) {
        if (seed == null || seed.length != 32) {
            throw new IllegalArgumentException("Ed25519 private key seed must be 32 bytes");
        }
        byte[] h = sha512(seed);
        BigInteger a = clampScalar(h);
        byte[] pub = encodePoint(scalarMult(B, a));
        return new KeyPair(seed.clone(), pub);
    }

    public static byte[] decodePrivateSeed(String encoded) {
        String s = encoded.trim();
        if (!s.startsWith(PRIV_HEADER)) {
            throw new IllegalArgumentException("Invalid SolarSim Ed25519 private key format");
        }
        byte[] raw = Base64.getDecoder().decode(s.substring(PRIV_HEADER.length()).trim());
        if (raw.length != 32) throw new IllegalArgumentException("Ed25519 private seed must be 32 bytes");
        return raw;
    }

    public static byte[] decodePublicKey(String encoded) {
        String s = encoded.trim();
        if (s.startsWith(PUB_HEADER)) s = s.substring(PUB_HEADER.length()).trim();
        byte[] raw = Base64.getDecoder().decode(s);
        if (raw.length != 32) throw new IllegalArgumentException("Ed25519 public key must be 32 bytes");
        return raw;
    }

    public static byte[] sign(byte[] privateKeySeed, byte[] message) {
        if (privateKeySeed == null || privateKeySeed.length != 32) {
            throw new IllegalArgumentException("Ed25519 private key seed must be 32 bytes");
        }
        byte[] h = sha512(privateKeySeed);
        BigInteger a = clampScalar(h);
        byte[] pub = encodePoint(scalarMult(B, a));

        byte[] rInput = new byte[32 + message.length];
        System.arraycopy(h, 32, rInput, 0, 32);
        System.arraycopy(message, 0, rInput, 32, message.length);
        BigInteger r = fromLittleEndian(sha512(rInput)).mod(L);
        byte[] R = encodePoint(scalarMult(B, r));

        byte[] kInput = new byte[64 + message.length];
        System.arraycopy(R, 0, kInput, 0, 32);
        System.arraycopy(pub, 0, kInput, 32, 32);
        System.arraycopy(message, 0, kInput, 64, message.length);
        BigInteger k = fromLittleEndian(sha512(kInput)).mod(L);

        BigInteger s = r.add(k.multiply(a)).mod(L);
        byte[] sig = new byte[64];
        System.arraycopy(R, 0, sig, 0, 32);
        byte[] sBytes = toLittleEndian32(s);
        System.arraycopy(sBytes, 0, sig, 32, 32);
        return sig;
    }

    public static boolean verify(byte[] publicKey, byte[] message, byte[] signature) {
        if (publicKey == null || publicKey.length != 32 || signature == null || signature.length != 64 || message == null) {
            return false;
        }
        try {
            ExtPoint A = decodePoint(publicKey);
            byte[] Rbytes = Arrays.copyOfRange(signature, 0, 32);
            ExtPoint R = decodePoint(Rbytes);
            BigInteger S = fromLittleEndian(Arrays.copyOfRange(signature, 32, 64));
            if (S.signum() < 0 || S.compareTo(L) >= 0) return false;

            byte[] kInput = new byte[64 + message.length];
            System.arraycopy(Rbytes, 0, kInput, 0, 32);
            System.arraycopy(publicKey, 0, kInput, 32, 32);
            System.arraycopy(message, 0, kInput, 64, message.length);
            BigInteger k = fromLittleEndian(sha512(kInput)).mod(L);

            ExtPoint left = scalarMult(B, S);
            ExtPoint right = add(R, scalarMult(A, k));
            return equalPoints(left, right);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Short uppercase SHA-256 fingerprint (16 hex chars) for consent UI display. */
    public static String fingerprint(byte[] publicKey) {
        byte[] digest = sha256(publicKey);
        StringBuilder sb = new StringBuilder(19);
        for (int i = 0; i < 8; i++) {
            if (i > 0 && i % 2 == 0) sb.append('-');
            sb.append(String.format("%02X", digest[i] & 0xFF));
        }
        return sb.toString();
    }

    public static String sha256Hex(byte[] data) {
        byte[] digest = sha256(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) sb.append(String.format("%02x", b & 0xFF));
        return sb.toString();
    }

    public static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private static byte[] sha512(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-512").digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-512 unavailable", e);
        }
    }

    private static BigInteger clampScalar(byte[] h) {
        byte[] clamped = Arrays.copyOfRange(h, 0, 32);
        clamped[0] &= (byte) 248;
        clamped[31] &= (byte) 127;
        clamped[31] |= (byte) 64;
        return fromLittleEndian(clamped);
    }

    private static BigInteger fromLittleEndian(byte[] bytes) {
        byte[] be = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            be[bytes.length - 1 - i] = bytes[i];
        }
        return new BigInteger(1, be);
    }

    private static byte[] toLittleEndian32(BigInteger v) {
        byte[] be = v.toByteArray();
        byte[] out = new byte[32];
        int srcPos = Math.max(0, be.length - 32);
        int len = Math.min(be.length, 32);
        for (int i = 0; i < len; i++) {
            out[i] = be[srcPos + len - 1 - i];
        }
        return out;
    }

    private static BigInteger recoverX(BigInteger y, int sign) {
        if (y.compareTo(P) >= 0) throw new IllegalArgumentException("y >= p");
        BigInteger y2 = y.multiply(y).mod(P);
        BigInteger x2 = y2.subtract(BigInteger.ONE).multiply(D.multiply(y2).add(BigInteger.ONE).modInverse(P)).mod(P);
        if (x2.signum() == 0) {
            if (sign != 0) throw new IllegalArgumentException("Invalid x=0 sign bit");
            return BigInteger.ZERO;
        }
        BigInteger x = x2.modPow(P.add(BigInteger.valueOf(3)).multiply(INV_8).mod(P.subtract(BigInteger.ONE)), P);
        // RFC 8032 exponent is (p+3)/8 exact integer:
        x = x2.modPow(P.add(BigInteger.valueOf(3)).shiftRight(3), P);
        if (!x.multiply(x).mod(P).equals(x2)) {
            x = x.multiply(SQRT_M1).mod(P);
        }
        if (!x.multiply(x).mod(P).equals(x2)) {
            throw new IllegalArgumentException("Point is not on curve");
        }
        if (x.testBit(0) != (sign == 1)) {
            x = P.subtract(x);
        }
        return x;
    }

    private static byte[] encodePoint(ExtPoint pt) {
        BigInteger zInv = pt.z.modInverse(P);
        BigInteger x = pt.x.multiply(zInv).mod(P);
        BigInteger y = pt.y.multiply(zInv).mod(P);
        byte[] out = toLittleEndian32(y);
        if (x.testBit(0)) out[31] |= (byte) 0x80;
        return out;
    }

    private static ExtPoint decodePoint(byte[] enc) {
        byte[] copy = enc.clone();
        int sign = (copy[31] >> 7) & 1;
        copy[31] &= 0x7F;
        BigInteger y = fromLittleEndian(copy);
        if (y.compareTo(P) >= 0) throw new IllegalArgumentException("Encoded y out of range");
        BigInteger x = recoverX(y, sign);
        return new ExtPoint(x, y, BigInteger.ONE, x.multiply(y).mod(P));
    }

    private static ExtPoint add(ExtPoint p1, ExtPoint p2) {
        BigInteger a = p1.y.subtract(p1.x).multiply(p2.y.subtract(p2.x)).mod(P);
        BigInteger b = p1.y.add(p1.x).multiply(p2.y.add(p2.x)).mod(P);
        BigInteger c = p1.t.multiply(TWO_D).multiply(p2.t).mod(P);
        BigInteger d = p1.z.multiply(p2.z).shiftLeft(1).mod(P);
        BigInteger e = b.subtract(a).mod(P);
        BigInteger f = d.subtract(c).mod(P);
        BigInteger g = d.add(c).mod(P);
        BigInteger h = b.add(a).mod(P);
        return new ExtPoint(
                e.multiply(f).mod(P),
                g.multiply(h).mod(P),
                f.multiply(g).mod(P),
                e.multiply(h).mod(P)
        );
    }

    private static ExtPoint scalarMult(ExtPoint base, BigInteger scalar) {
        ExtPoint result = new ExtPoint(BigInteger.ZERO, BigInteger.ONE, BigInteger.ONE, BigInteger.ZERO);
        ExtPoint addend = base;
        BigInteger k = scalar;
        while (k.signum() > 0) {
            if (k.testBit(0)) result = add(result, addend);
            addend = add(addend, addend);
            k = k.shiftRight(1);
        }
        return result;
    }

    private static boolean equalPoints(ExtPoint p1, ExtPoint p2) {
        BigInteger xEq = p1.x.multiply(p2.z).subtract(p2.x.multiply(p1.z)).mod(P);
        BigInteger yEq = p1.y.multiply(p2.z).subtract(p2.y.multiply(p1.z)).mod(P);
        return xEq.signum() == 0 && yEq.signum() == 0;
    }

    private record ExtPoint(BigInteger x, BigInteger y, BigInteger z, BigInteger t) {}
}
