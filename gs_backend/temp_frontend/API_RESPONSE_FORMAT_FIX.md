# 🐛 API 回應格式不統一問題

## 問題分析

### 當前狀況

後端的 API 回應格式不統一：

#### 格式 1：使用 ApiResponse（正確）✅
```java
// AuthController.java
return ResponseEntity.ok(ApiResponse.success(authResponse));

// 回應格式
{
  "code": 200,
  "message": "Success", 
  "data": { ... }
}
```

#### 格式 2：直接返回資料（不一致）❌
```java
// MemberController.java - 修復前
return ResponseEntity.ok(profile);

// 回應格式
{
  "id": 6,
  "name": "測試USER",
  ...
}
```

---

## ✅ 已修復

### MemberController.java - getMyProfile()

```java
// 修復前 ❌
@GetMapping("/me")
public ResponseEntity<MemberProfileResponse> getMyProfile() {
    MemberProfileResponse profile = memberService.getMyProfile();
    return ResponseEntity.ok(profile);  // 直接返回
}

// 修復後 ✅
@GetMapping("/me")
public ResponseEntity<ApiResponse<MemberProfileResponse>> getMyProfile() {
    MemberProfileResponse profile = memberService.getMyProfile();
    return ResponseEntity.ok(ApiResponse.success(profile));  // 包裝
}
```

---

## 📋 需要檢查的其他端點

根據前端 API 檔案，以下端點可能也有相同問題：

### 點數相關
- `GET /api/v1/point-accounts/my-account`
- `GET /api/v1/point-accounts/balance`
- `GET /api/v1/point-logs/my-logs`

### 票券相關
- `GET /api/v1/purchased-tickets/my-tickets`
- `GET /api/v1/ticket-plans`
- `GET /api/v1/ticket-plans/{id}`

### 訂單相關
- `GET /api/v1/ticket-orders/my-orders`
- `GET /api/v1/ticket-orders/{orderId}`

### 進場記錄
- `GET /api/v1/entry-logs/my-logs`

### QR Code
- `POST /api/v1/qr/generate`

---

## 🎯 統一標準

**所有 API 都應該使用 ApiResponse 包裝：**

```java
// ✅ 正確的格式
return ResponseEntity.ok(ApiResponse.success(data));

// ✅ 帶訊息
return ResponseEntity.ok(ApiResponse.success("操作成功", data));

// ✅ 錯誤情況
return ResponseEntity.badRequest()
    .body(ApiResponse.error(400, "錯誤訊息"));
```

---

## 前端處理

### Profile.vue 已修復

現在可以處理兩種格式：

```javascript
// 格式 1: { code: 200, data: {...} }
if (response.data.code !== undefined) {
  user.value = response.data.apiData
}
// 格式 2: 直接是資料 { id, name, ... }
else if (response.data.id !== undefined) {
  user.value = response.data
}
```

但**建議後端統一格式**，前端就不需要這麼複雜的判斷。

---

## 🚀 測試

### 1. 重啟後端（必須！）
```bash
# MemberController.java 已修改
```

### 2. 測試個人資料

訪問個人資料頁面，Console 應該看到：

```
=== 開始載入個人資料 ===
個人資料回應: { data: { code: 200, data: {...} } }
✅ 個人資料載入成功 (格式1): { id: 6, name: "測試USER", ... }
user.value: { id: 6, name: "測試USER", ... }
```

**頁面應該顯示：**
- 姓名：測試USER
- Email：user@example.com
- 手機：0933222111
- 角色：一般會員

---

## 📝 修改文件

| 文件 | 修改內容 | 狀態 |
|------|---------|------|
| MemberController.java | getMyProfile() 使用 ApiResponse | ✅ |
| Profile.vue | 兼容兩種回應格式 | ✅ |

---

**立即重啟後端測試！** 🚀

