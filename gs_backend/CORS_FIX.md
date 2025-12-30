# CORS 跨域問題修復報告

## 🐛 問題描述

**錯誤訊息**:
```
Access to fetch at 'http://localhost:8010/api/v1/scanner/scan-entry' 
from origin 'http://localhost:63342' has been blocked by CORS policy
```

**原因**: 
- 前端在 `http://localhost:63342`（IntelliJ 內建伺服器）
- 後端在 `http://localhost:8010`
- 不同的 origin，瀏覽器阻擋跨域請求

---

## ✅ 修復方案

### 方案 1: Controller 級別 CORS（已實現）

**ScannerController.java**:
```java
@CrossOrigin(origins = "*", maxAge = 3600)
public class ScannerController {
    // ...
}
```

**優點**:
- 快速簡單
- 針對特定 Controller

**缺點**:
- 需要在每個 Controller 添加
- 不夠集中管理

---

### 方案 2: 全局 CORS 配置（推薦）✅

**CorsConfig.java**:
```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

**優點**:
- 集中管理
- 適用所有 `/api/**` 端點
- 易於維護

---

## 📋 修復內容

### 1. ScannerController.java
**新增**:
```java
@CrossOrigin(origins = "*", maxAge = 3600)
```

### 2. CorsConfig.java（新建）
**位置**: `src/main/java/com/matsuzaka/gs_backend/config/CorsConfig.java`

**功能**:
- 允許所有來源（`*`）
- 支援所有常用 HTTP 方法
- 允許憑證（Credentials）
- 預檢請求快取 1 小時

---

## 🔒 安全性說明

### 開發環境（當前配置）

```java
.allowedOriginPatterns("*") // 允許所有來源
```

**適用於**: 開發、測試階段

---

### 生產環境（建議修改）

```java
.allowedOriginPatterns(
    "http://localhost:5174",      // Vue 前端
    "http://localhost:63342",     // IntelliJ 預覽
    "https://your-domain.com"     // 實際域名
)
```

**建議**:
1. 只允許特定的前端域名
2. 使用 HTTPS
3. 移除萬用字元 `*`

---

## 🧪 測試驗證

### 測試步驟

1. **重啟後端**
   ```bash
   # 確保新的 CORS 配置生效
   ```

2. **重新測試掃描器**
   - 開啟 `scanner.html`
   - 掃描 QR Code
   - 應該不再出現 CORS 錯誤

3. **檢查 Console**
   ```
   ✅ 應該看到：POST http://localhost:8010/api/v1/scanner/scan-entry 200
   ❌ 不應該看到：CORS policy error
   ```

---

## 📊 CORS 配置詳解

### allowedOriginPatterns vs allowedOrigins

| 屬性 | 支援萬用字元 | 範例 |
|------|-------------|------|
| `allowedOrigins` | ❌ 否 | `http://localhost:5174` |
| `allowedOriginPatterns` | ✅ 是 | `http://localhost:*`, `*` |

**使用 `allowedOriginPatterns`**:
- Spring Boot 2.4+ 推薦
- 支援萬用字元模式
- 更靈活

### allowCredentials

```java
.allowCredentials(true)
```

**作用**: 允許發送 Cookie、Authorization Header

**重要**: 
- 如果設為 `true`，不能使用 `allowedOrigins("*")`
- 必須使用 `allowedOriginPatterns("*")`

### maxAge

```java
.maxAge(3600)
```

**作用**: 預檢請求（OPTIONS）的快取時間（秒）

**好處**: 減少預檢請求次數，提升效能

---

## 🔍 常見問題

### Q1: 仍然出現 CORS 錯誤？

**檢查**:
1. 後端是否重啟
2. CORS 配置是否生效
3. 瀏覽器快取（F5 重新整理）

### Q2: OPTIONS 請求失敗？

**原因**: Spring Security 可能阻擋 OPTIONS 請求

**解決**: 在 SecurityConfig 中允許 OPTIONS

```java
.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
```

### Q3: 仍然看到「No 'Access-Control-Allow-Origin' header」？

**可能原因**:
1. 端點路徑不匹配 `/api/**`
2. Security 配置優先攔截
3. 配置未生效

---

## ✅ 完成檢查

- [x] ScannerController 添加 @CrossOrigin
- [x] 創建 CorsConfig 全局配置
- [x] 編譯無錯誤
- [x] 文檔完成

---

## 🚀 下一步

1. **重啟後端**
2. **重新測試掃描器**
3. **確認 CORS 錯誤消失**

---

**CORS 問題已修復！請重啟後端並重新測試！** 🎉

