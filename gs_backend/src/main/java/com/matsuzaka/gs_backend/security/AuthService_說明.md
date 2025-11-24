這段代碼是一個**私有輔助方法**，用於從 Spring Security 的 `SecurityContext` 中安全地擷取當前已登入使用者的自訂 `UserDetails` 實作（`MyUDImpl`）。

## 核心功能

從 Spring Security 的上下文中取得目前已認證使用者的詳細資訊，並確保型別安全。

## 逐行解析

### 1. 取得認證物件
```java
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
```
- `SecurityContextHolder`：Spring Security 的核心類別，儲存目前執行緒的安全上下文
- `getAuthentication()`：取得當前請求的認證資訊（包含使用者身分、權限等）
- 如果使用者已登入，`auth` 會包含使用者資訊；未登入則可能為 `null` 或匿名使用者

### 2. 三重驗證 + 型別轉換（Java 14+ 模式匹配）
```java
if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof MyUDImpl principal)
```
這行程式碼做了**四件事**：

1. **`auth != null`**：確保認證物件存在
2. **`auth.isAuthenticated()`**：確認使用者已通過認證（排除匿名使用者）
3. **`auth.getPrincipal() instanceof MyUDImpl`**：檢查 `principal`（使用者主體）是否為你自訂的 `MyUDImpl` 型別
4. **`principal`**：如果型別匹配，自動將其轉型為 `MyUDImpl` 並指定給變數 `principal`（Java 14+ 的 **Pattern Matching for instanceof** 特性）

### 3. 成功返回
```java
return principal;
```
若所有驗證通過，直接回傳已轉型的 `MyUDImpl` 物件。

### 4. 例外處理
```java
throw new RuntimeException("使用者未登入或身份異常");
```
如果任一驗證失敗，拋出執行期例外，表示：
- 使用者未登入
- 認證狀態異常
- `principal` 型別不匹配（理論上不該發生，除非混用其他 `UserDetails` 實作）

## 使用場景

這個方法可以在需要取得當前登入使用者資訊的地方重複使用，例如：
- 取得使用者 ID
- 取得使用者電子郵件
- 取得使用者角色／權限

## 與 `getCurrentMember()` 的區別

- **`getPrincipal()`**：回傳 `MyUDImpl`（輕量級，包含基本資訊）
- **`getCurrentMember()`**（第 174-199 行）：回傳 `Member` 實體的 Hibernate Proxy，用於關聯操作（如設定訂單的會員）

## 優勢

1. **型別安全**：確保回傳的物件是 `MyUDImpl`，避免型別轉換錯誤
2. **防禦性程式設計**：多重驗證，避免空指標例外
3. **程式碼重用**：統一的取得使用者資訊邏輯，避免重複程式碼
4. **現代語法**：使用 Java 14+ 的模式匹配，程式碼更簡潔
