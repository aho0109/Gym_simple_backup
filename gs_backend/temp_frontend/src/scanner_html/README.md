# 運動中心掃描器系統使用說明

## 📁 文件位置

**掃描器頁面**: `temp_frontend/src/scanner_html/scanner.html`

## 🎯 功能說明

### 掃描器頁面特點

- **統一介面**：一個頁面支援所有掃描器功能
- **動態切換**：可即時切換場域（健身房/游泳池）和出入口（入口/出口）
- **即時回饋**：掃描後立即顯示結果，成功/失敗有不同提示
- **統計功能**：顯示掃描次數、成功次數、失敗次數
- **音效提示**：成功/失敗有不同的提示音

### 支援的掃描器模式

| 場域 | 出入口 | 掃描器 ID | API 端點 |
|------|--------|-----------|----------|
| 健身房 | 入口 | gym_entry_001 | /scanner/scan-entry |
| 健身房 | 出口 | gym_exit_001 | /scanner/scan-exit |
| 游泳池 | 入口 | swim_entry_001 | /scanner/scan-entry |
| 游泳池 | 出口 | swim_exit_001 | /scanner/scan-exit |

## 🚀 使用方式

### 1. 開啟掃描器頁面

直接在瀏覽器開啟：
```
file:///Users/demo0820/IdeaProjects/Gym_simple/gs_backend/temp_frontend/src/scanner_html/scanner.html
```

或使用 Live Server（VS Code 插件）：
```
右鍵點擊 scanner.html → Open with Live Server
```

### 2. 選擇模式

1. **選擇場域**：點擊「🏋️ 健身房」或「🏊 游泳池」
2. **選擇出入口**：點擊「➡️ 入口」或「⬅️ 出口」
3. **掃描器 ID 會自動更新**

### 3. 掃描 QR Code

1. 允許瀏覽器訪問攝像頭
2. 將會員的 QR Code 對準掃描框
3. 系統自動處理並顯示結果

### 4. 查看結果

**成功時**：
- 綠色背景
- ✓ 圖示
- 顯示會員名稱
- （出口）顯示使用時間和獲得點數
- 播放高音提示

**失敗時**：
- 紅色背景
- ✗ 圖示
- 顯示錯誤訊息
- 播放低音提示

## 🔧 後端 API

### 入場 API

**端點**: `POST /api/v1/scanner/scan-entry`

**請求**:
```json
{
  "qrToken": "QR Code 內容",
  "scannerId": "gym_entry_001"
}
```

**成功回應**:
```json
{
  "code": 200,
  "message": "success",
  "apiData": {
    "message": "進場成功",
    "memberName": "測試USER",
    "entryLogId": 1
  }
}
```

**錯誤回應**:
```json
{
  "code": 400,
  "message": "您沒有有效的票券，請先購買"
}
```

### 離場 API

**端點**: `POST /api/v1/scanner/scan-exit`

**請求**:
```json
{
  "qrToken": "QR Code 內容",
  "scannerId": "gym_exit_001"
}
```

**成功回應**:
```json
{
  "code": 200,
  "message": "success",
  "apiData": {
    "message": "離場成功",
    "memberName": "測試USER",
    "entryLogId": 1,
    "minutes": 90,
    "pointReward": 45.0
  }
}
```

## 🛠️ 技術實現

### 前端

- **html5-qrcode**: QR Code 掃描庫
- **Web Audio API**: 提示音效
- **原生 JavaScript**: 無需框架依賴

### 後端

- **EntryLogService**: 處理進出場邏輯
- **QrInfoService**: QR Code 驗證
- **PurchasedTicketRepository**: 票券驗證
- **RewardRateRepository**: 回饋比率計算

## 📊 業務流程

### 入場流程

```
掃描 QR Code
  ↓
驗證 QR Code（有效性、是否已使用、是否過期）
  ↓
驗證掃描器（存在性、用途=ENTRY）
  ↓
檢查是否已在場內
  ↓
驗證票券（是否有效、是否過期）
  ↓
建立進場記錄（EntryLog）
  ↓
標記 QR Code 為已使用
  ↓
回傳成功
```

### 離場流程

```
掃描 QR Code
  ↓
驗證 QR Code
  ↓
驗證掃描器（用途=EXIT）
  ↓
查詢進場記錄
  ↓
計算使用時間
  ↓
查詢時數回饋比率
  ↓
計算回饋點數
  ↓
發放點數到點數帳戶
  ↓
更新進場記錄（離場時間、點數）
  ↓
標記 QR Code 為已使用
  ↓
回傳成功（含使用時間和獲得點數）
```

## ⚠️ 注意事項

### 安全性

1. **API Key 認證**（建議）：
   - 掃描器 API 應該使用獨立的 API Key 認證
   - 而不是 JWT Token
   - 目前已在 SecurityConfig 中放行：`/api/v1/scanner/**`

2. **QR Code 安全**：
   - QR Code 一次性使用（掃描後立即失效）
   - QR Code 有效期限（預設 5 分鐘）
   - 防止重放攻擊

### 瀏覽器要求

- **HTTPS**: 攝像頭訪問需要 HTTPS（或 localhost）
- **權限**: 需要授予攝像頭權限
- **支援度**: 現代瀏覽器（Chrome、Edge、Safari）

### 測試建議

1. **使用測試 QR Code**：
   - 先在會員端生成 QR Code
   - 使用截圖或列印進行測試

2. **模擬掃描**：
   - 可以用手機顯示 QR Code
   - 電腦攝像頭掃描手機螢幕

## 🐛 常見問題

### 1. 攝像頭無法開啟

**原因**: 瀏覽器未授予權限或使用 HTTP

**解決**: 
- 檢查瀏覽器權限設定
- 使用 HTTPS 或 localhost
- 重新載入頁面並允許權限

### 2. 掃描後沒有反應

**原因**: QR Code 格式不正確或後端未啟動

**解決**:
- 檢查 Console 日誌
- 確認後端服務運行中
- 確認 API 端點正確

### 3. 顯示「系統錯誤」

**原因**: 無法連接到後端

**解決**:
- 檢查 `API_BASE_URL` 配置
- 確認後端服務運行在 `localhost:8010`
- 檢查網路連線

## 📈 統計資訊

掃描器頁面實時顯示：

- **掃描狀態**: 就緒 / 處理中 / 錯誤
- **已掃描次數**: 總掃描次數
- **成功次數**: 成功處理的次數
- **失敗次數**: 失敗處理的次數
- **最後掃描時間**: 最近一次掃描的時間

## ✅ 完成檢查

- [x] 後端 API 完成（Entry/Exit）
- [x] 前端掃描器頁面完成
- [x] 模式切換功能完成
- [x] QR Code 掃描功能完成
- [x] 結果顯示完成
- [x] 音效提示完成
- [x] 統計功能完成

**掃描器系統已完成！可以開始測試！** 🎉

