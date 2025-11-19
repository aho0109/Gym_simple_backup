## 1. 最新提取 Claims 寫法
```java
// 從 JWT 中提取所有 Claims
// 以改成最新寫法
private Claims extractAllClaims(String token) {
    return Jwts.parser()
            .verifyWith((SecretKey) getSignKey()) // 取代setSigningKey，verifyWith 會更嚴格檢視用的是什麼類型的鑰，公或私，會檢查 payload 與簽名是否一致，通常用於 HMAC 或 RSA 簽章。
            //.decryptWith((SecretKey) getSignKey()) 不能用這個，是用於加密 JWT 的情境（JWE），會使用密鑰對加密過的內容進行解密，與簽名驗證的目的不同。
            .build()
            .parseSignedClaims(token)  // 取代parseClaimsJws
            .getPayload();             // 取代getBody
}
```

`decryptWith` 是專門用於處理**加密的 JWT (JWE - JSON Web Encryption)**，而你目前使用的是**簽名的 JWT (JWS - JSON Web Signature)**。
**關鍵差異：**

1. **JWS (你的情況)**：
   - Token 內容是**明文 Base64 編碼**，任何人都能讀取
   - 使用 `signWith` **簽名**，防止竄改
   - 使用 `verifyWith` **驗證簽名**後即可讀取 Claims
   - 流程：簽名 → 驗證 → 讀取
   
2. **JWE (加密場景)**：
- Token 內容是**加密的**，無法直接讀取
- 需要先用 `decryptWith` **解密**才能取得 Claims
- 流程：加密 → 解密 → 讀取

**你的程式碼分析：**
```java
 .signWith(getSignKey())  // 使用 HS256 簽名，產生 JWS
 ```


因為你用的是 `signWith` 產生**簽名 JWT**，所以必須用 `verifyWith` 來驗證；若改用 `decryptWith` 會失敗，因為 token 根本沒有被加密，只是被簽名而已。

**總結：**
- 簽名 (JWS) → `verifyWith` - 驗證完整性
- 加密 (JWE) → `decryptWith` - 解密內容


## 2. 最新提取 Claims 寫法的 verifyWith 該用 SecretKey 還是 PublicKey

我的寫法是使用 jjwt，其 `Keys.hmacShaKeyFor(...)` 會產生對稱 HMAC 密鑰，用來對稱簽名／驗證。
RSA/ECDSA 屬於非對稱簽名，常見於需要伺服器公開簽名、讓不同系統驗證的情境，例如 API gateway 驗證由授權中心簽發的 JWT。
這種情況下會公開 `PublicKey` 供其他服務驗證，只有簽發者持有私鑰。

範例（RSA）：
```java
var keyPair = Keys.keyPairFor(SignatureAlgorithm.RS256);
String token = Jwts.builder()
        .setSubject("user@example.com")
        .signWith(keyPair.getPrivate())
        .compact();

Claims claims = Jwts.parserBuilder()
        .setSigningKey(keyPair.getPublic())
        .build()
        .parseClaimsJws(token)
        .getBody();
```

此模式讓發行者用私鑰簽章，其他服務拿公開鑰驗證。


總結：
- **對稱簽名 (HMAC)**：使用 `SecretKey` 進行簽名與驗證。
- **非對稱簽名 (RSA/ECDSA)**：使用 `PrivateKey` 簽名，`PublicKey` 驗證。


## 3. `extractClaim` 方法的使用示例


以下是 `extractClaim` 方法的各種使用示例，示範如何通過不同的 `claimsResolver` 函數提取不同的 claim。這些示例基於 JWT 標準 claim 和自定義 claim。

### 1. 提取主題（Subject，通常為用戶名）
```java
public String extractUsername(String token) {
    return extractClaim(token, Claims::getSubject);
}
```

### 2. 提取過期時間（Expiration）
```java
public Date extractExpiration(String token) {
    return extractClaim(token, Claims::getExpiration);
}
```

### 3. 提取發行時間（Issued At）
```java
public Date extractIssuedAt(String token) {
    return extractClaim(token, Claims::getIssuedAt);
}
```

### 4. 提取自定義 claim（例如角色列表）
```java
public String extractRoles(String token) {
    return extractClaim(token, claims -> claims.get("roles", String.class));
}
```

### 5. 提取其他標準 claim（例如發行者 Issuer）
```java
public String extractIssuer(String token) {
    return extractClaim(token, Claims::getIssuer);
}
```

### 6. 提取自定義 claim（例如用戶 ID）
```java
public String extractUserId(String token) {
    return extractClaim(token, claims -> claims.get("userId", String.class));
}
```

這段程式碼是 Java JWT 工具類（Utility Class）中非常經典的寫法，它運用了 **Java 泛型 (Generics)** 和 **Java 8 函數式介面 (Functional Interface)** 的概念。
簡單來說，這個方法是一個「**萬能提取器**」。
它的作用是：**「幫我把 JWT 解析開來，然後用我指定的邏輯，抓出裡面某一個特定的值。」**
我們來拆解它的三個關鍵部分：

### 1\. 泛型 `<T> T`：它是變色龍

```java
public <T> T ...
```

* **意義**：這代表這個方法的回傳型態是不固定的，由呼叫者決定。
* **為什麼這樣寫？**：
    * 如果你想拿用戶名（String），它就回傳 `String`。
    * 如果你想拿過期時間（Date），它就回傳 `Date`。
    * 如果你想拿某個權限列表（List），它就回傳 `List`。
* 這個 `T` 會根據你傳入的第二個參數（`claimsResolver`）自動變成對應的型態。

### 2\. 參數 `Function<Claims, T> claimsResolver`：你是大腦

這是這段程式碼最漂亮的地方。它使用了策略模式（Strategy Pattern）的變形。

* `Function<Claims, T>` 是一個函數式介面。它的意思是：**「給我一個 `Claims` 物件（輸入），我會回傳一個 `T` 型態的東西（輸出）。」**
* 這個 `claimsResolver` 只是**一段邏輯**，它還沒被執行。
* **白話文**：這就像是你給了這個方法一個「指令」。
    * 指令 A：「給我裡面的 `Subject` 欄位」。
    * 指令 B：「給我裡面的 `Expiration` 欄位」。

### 3\. 執行流程拆解

```java
public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    // 第一步：苦力活。先驗證簽名並把整顆 JWT 拆開，變成一個 Claims 物件 (類似 Map)
    final Claims claims = extractAllClaims(token);
    
    // 第二步：執行你的指令。把剛剛拆開的 claims 丟進去你給的邏輯裡
    return claimsResolver.apply(claims);
}
```

-----

### 實際使用範例 (讓你秒懂)

假設你在 `JwtService` 類別裡。

#### 場景 A：我想拿用戶名 (Subject)

JWT 的 `Subject` 通常存的是用戶名，型態是 `String`。

```java
// 呼叫方式
String username = extractClaim(token, Claims::getSubject);

// 這裡發生了什麼事？
// 1. T 自動變成了 String
// 2. Claims::getSubject 等同於傳入這個邏輯： (c) -> c.getSubject()
// 3. 方法內部先拿到所有 claims，然後執行 .getSubject()，最後把字串回傳給你。
```

#### 場景 B：我想拿過期時間 (Expiration)

JWT 的 `Expiration` 存的是時間，型態是 `Date`。

```java
// 呼叫方式
Date expiration = extractClaim(token, Claims::getExpiration);

// 這裡發生了什麼事？
// 1. T 自動變成了 Date
// 2. Claims::getExpiration 告訴方法：「拿到 claims 後，請幫我呼叫 .getExpiration()」
// 3. 最後回傳 Date 物件。
```

### 為什麼要這樣寫？ (Best Practice)

你可能會問：「為什麼不直接寫 `extractUsername(token)` 和 `extractExpiration(token)` 兩個方法就好？」

如果不這樣寫，你的程式碼會充滿重複的邏輯（DRY 原則 - Don't Repeat Yourself）：

**不好的寫法 (重複代碼太多)：**

```java
public String extractUsername(String token) {
    Claims claims = extractAllClaims(token); // 重複 1
    return claims.getSubject();
}

public Date extractExpiration(String token) {
    Claims claims = extractAllClaims(token); // 重複 1
    return claims.getExpiration();
}
```

**好的寫法 (使用 extractClaim)：**
你把「**解析 Token 並驗證簽名**」（最重、最容易出錯的邏輯）封裝在 `extractAllClaims` 裡，然後透過 `extractClaim` 讓外部自由決定要拿什麼資料。這樣程式碼更乾淨、更靈活。

### 總結

這個方法就是一個\*\*「代工廠」\*\*：

1.  你給它原料（`token`）。
2.  你給它加工圖紙（`claimsResolver`，例如「我要取名字」）。
3.  它負責幫你把原料拆開，照著圖紙拿出你要的部分，然後交給你。