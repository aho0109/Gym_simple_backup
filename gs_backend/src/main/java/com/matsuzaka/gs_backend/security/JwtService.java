package com.matsuzaka.gs_backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys; // 從 JJWT 庫中導入的工具類，用於生成和管理 JWT 簽名密鑰（例如 Keys.hmacShaKeyFor() 方法，其回傳值型別為 Key）。

import java.security.Key; // 用於簽名的密鑰，這是從 Java 標準庫中導入的介面，表示簽名密鑰的抽象類型（例如用作方法返回類型）。
import java.util.Date;
import java.util.function.Function; // 用於提取 Claims 的函數介面

import org.springframework.beans.factory.annotation.Value; // 用於讀取 application.properties 的值
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

// 處理 Access Token 的生成與驗證
@Service
public class JwtService {

    // 從 application.properties 讀取密鑰
    private final String jwtSecretKey;

    // Access Token 過期時間
    private final long accessTokenExpirationMs;

    // 最佳實踐：使用建構子注入
    public JwtService(@Value("${jwt.secret-key-32}") String jwtSecretKey, @Value("${jwt.expiration-time}") long accessTokenExpirationMs) {
        this.jwtSecretKey = jwtSecretKey;
        this.accessTokenExpirationMs = accessTokenExpirationMs;
    }

    /**
     * 從 Token 中提取使用者名稱 (email)
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * 產生 Access Token
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();

        // 額外資訊：將 "roles" 加入到 JWT 的 claims 中
        String roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));
        claims.put("roles", roles);

        return buildToken(claims, userDetails, accessTokenExpirationMs);
    }

    /**
     * 驗證 Token 是否有效
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        // 檢查 1: 使用者名稱是否相符
        // 檢查 2: Token 是否已過期
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    // --- Private 輔助方法 ---

    /**
     * 檢查 Token 是否過期
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * 從 Token 中提取過期時間
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 建立 Token
     */
    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        System.out.println("🔨 buildToken - 開始生成 Token");
        System.out.println("👤 使用者: " + userDetails.getUsername());
        System.out.println("🔑 使用密鑰: " + jwtSecretKey);
        System.out.println("🔑 密鑰長度: " + jwtSecretKey.length() + " 字元");
        System.out.println("🔑 密鑰 Hash: " + Integer.toHexString(jwtSecretKey.hashCode()));
        System.out.println("⏰ 過期時間(ms): " + expiration);

        String token = Jwts.builder()
                .claims(extraClaims)                                  // 設置額外的 claims (例如 roles)
                .subject(userDetails.getUsername())                   // 將 email 設為 Subject
                .issuedAt(new Date(System.currentTimeMillis()))      // 設定發行時間
                .expiration(new Date(System.currentTimeMillis() + expiration)) // 設定過期時間
                // .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                // 關鍵修復：使用 getSigningKeyAfter64() 保持與驗證時一致
                .signWith(getSigningKeyAfter64())
                .compact();

        System.out.println("✅ Token 生成完成");
        System.out.println("📝 Token 長度: " + token.length());
        System.out.println("📝 Token 前30字元: " + token.substring(0, Math.min(30, token.length())));

        return token;
    }

    /**
     * 從 Token 提取特定(額外，單個)的 Claim
     */
    // 泛型方法，可以根據傳入的 claimsResolver 函數來提取不同類型的 Claim。
    // extractClaim 方法每次調用只能提取一個特定的 claim（數量為一），
    // 但可以通過傳入的 claimsResolver 函數來指定要提取哪個 claim（例如，使用 Claims::getSubject 提取主題，或自定義函數提取其他 claim）。
    // 用場景包括從 JWT token 中提取用戶名、角色、過期時間或其他自定義 claim，以進行驗證或業務邏輯處理。
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        System.out.println("🔍 extractClaim - 提取的 Claims: " + claims);
        return claimsResolver.apply(claims);
    }

    //

    /**
     * 解析 Token 並獲取所有的 Claims
     */
    private Claims extractAllClaims(String token) {
        /* 原版，沒有除錯
        return Jwts.parser()
                //.setSigningKey(getSigningKeyAfter64())
                .verifyWith((SecretKey) getSigningKeyAfter64())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        */
        System.out.println("🔍 extractAllClaims - 開始解析 Token");
        System.out.println("📝 Token 長度: " + token.length());
        System.out.println("📝 Token 前30字元: " + token.substring(0, Math.min(30, token.length())));
        System.out.println("🔑 密鑰設定: " + jwtSecretKey);
        System.out.println("🔑 密鑰長度: " + jwtSecretKey.length());
        System.out.println("🔑 密鑰長度: " + jwtSecretKey.length() + " 字元");
        System.out.println("🔑 密鑰 Hash: " + Integer.toHexString(jwtSecretKey.hashCode()));

        try {
            Key signingKey = getSigningKeyAfter64();
            System.out.println("✅ 簽名密鑰已生成: " + signingKey.getAlgorithm());

            Claims claims = Jwts.parser()
                    .verifyWith((SecretKey) signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            System.out.println("✅ Token 解析成功");
            System.out.println("📋 Subject: " + claims.getSubject());
            System.out.println("📋 Issued At: " + claims.getIssuedAt());
            System.out.println("📋 Expiration: " + claims.getExpiration());

            return claims;
        } catch (Exception e) {
            System.err.println("❌ Token 解析失敗: " + e.getClass().getName());
            System.err.println("❌ 錯誤訊息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    // 因為你簽名是用 HMAC（對稱金鑰），所以 verifyWith() 需要 SecretKey。
    // publicKey 只用在 RSA/ECDSA（非對稱）簽名。
    // 不能直接用 Key 因為那個過於泛，JJWT 的 builder 會要求具體型別。


    // 前提知識
    // HMAC-SHA512 是一種基於 SHA-512 雜湊函數（Secure Hash Algorithm）的 HMAC（Hash-based Message Authentication Code）演算法 。
    // 它使用一個密鑰和 SHA-512 雜湊函數來生成訊息的驗證碼，以確保訊息的完整性和身份驗證。
    // 在 JJWT（Java JWT）庫中，HMAC-SHA512 可以通過 Keys.hmacShaKeyFor(byte[] keyBytes) 方法來生成對應的簽名密鑰。
    // 用密鑰 + 雜湊產生訊息認證碼，確保完整性與來源驗證（不能還原原文）
    // ＊＊＊＊＊不是加密＊＊＊＊＊
    // 演算法所能接收的資料型別是 Byte Array (byte[])。
    // Keys.hmacShaKeyFor(keyBytes) 方法會根據提供的密鑰字節數組長度自動選擇合適的 HMAC 演算法：
    //   如果密鑰長度 ≥ 64 字節（512 位元），使用 HMAC-SHA-512
    //   如果密鑰長度 ≥ 48 字節（384 位元），使用 HMAC-SHA-384
    //   如果密鑰長度 ≥ 32 字節（256 位元），使用 HMAC-SHA-256

    // 所以有加密嗎？
    // 可以沒有，也可以有
    // 若有，通常是使用加密演算法 (如 RSA 或 AES) 和金鑰，將 JWT 的 Header 和/或 Payload 加密，使內容變成亂碼。

    // HMAC-SHA512 需要一個足夠長度的密鑰（至少 64 字節）來確保安全性。
    // 如果密鑰長度不足，JJWT 庫會拋出錯誤，提示密鑰過短。
    // 因此，確保密鑰長度符合要求是使用 HMAC-SHA512 的關鍵。
    // 在實際應用中，建議使用隨機生成的 64 字節（512 位元）長度的密鑰，並將其以 Base64 編碼形式存儲在配置文件中，以確保安全性和兼容性。

    // Base64 作用：將二進制或任意數據轉換成由 ASCII 字符組成的字串，以便在不支持二進制數據的環境中傳輸。
    // base64 編碼後的密鑰通常比原始二進制密鑰長，這是因為 Base64 編碼會將每 3 個字節轉換為 4 個可打印字符。
    // 具體來說，Base64 編碼會增加約 33% 的長度。因此，為了確保解碼後的密鑰長度足夠，存儲在 application.properties 中的 Base64 編碼密鑰需要更長一些

    /**
     * 獲取簽名和密鑰
     * @return Key (這是個密鑰物件，用於 JWT 簽名，包含了密鑰和指派的加密方式）
     */
    // 使用 Raw Bytes 經過 base64 編碼後 ver.
    // 使用 Base64 編碼碼後的密鑰，在這裡解碼回二進制形式
    private Key getSigningKeyAfter64() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    // 在 JWT 實現中，密鑰原始樣貌通常是二進制數據（如隨機生成的字節數組），但 application.properties 文件只能存儲文本字符串。
    // 因此，密鑰經常先進行 Base64 編碼後存儲在配置中，然後在代碼中解碼回二進制形式以供 Keys.hmacShaKeyFor() 使用。
    // 這確保了密鑰的安全存儲和正確的加密操作，避免直接處理原始二進制數據導致的編碼問題。

    // 直接使用字串 ver.
    private Key getSigningKeyOrig() {
        byte[] keyBytes = jwtSecretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
    // HMAC-SHA 加密算法（如 Keys.hmacShaKeyFor）需要以字節數組（byte[]）作為密鑰輸入，
    // 而 jwtSecretKey 是字符串類型。
    // getBytes() 方法將字符串轉換為 UTF-8 編碼的字節數組，以便用於生成密鑰。
    // 這樣可以確保密鑰的二進制表示正確，否則無法進行加密操作。

    // Keys.hmacShaKeyFor(keyBytes) 負責將字節數組包裝成一個 Key 對象，
    // 並根據密鑰長度自動選擇合適的 HMAC 演算法（如 HMAC-SHA-256、SHA-384 或 SHA-512）。
    // 實際的簽名操作是由 Jwts.builder().signWith(key) 方法執行的，它使用該 Key 對象來生成 JWT 的簽名。
}
