package com.matsuzaka.gs_backend.ecpay;

import com.matsuzaka.gs_backend.model.entity.Payment;
import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class EcpayService {
    private final EcpayProperties ecpayProperties;

    public EcpayService(EcpayProperties ecpayProperties) {
        this.ecpayProperties = ecpayProperties;
    }

    /**
     * 產生綠界 AioCheckOut 所需的 Form Data 參數
     * 這些參數將由前端 POST 到綠界
     */
    public String buildPaymentForm(TicketOrder order, Payment payment) {
        // 1. 準備參數 (使用 TreeMap 確保參數按字母排序，這對 CheckMacValue 很重要)
        TreeMap<String, String> params = new TreeMap<>();

        params.put("MerchantID", ecpayProperties.getMerchantId());
        params.put("MerchantTradeNo", payment.getMerchantTradeNo());
        params.put("MerchantTradeDate", order.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")));
        params.put("PaymentType", "aio");
        params.put("TotalAmount", String.valueOf(payment.getAmount()));
        params.put("TradeDesc", "SportsCenterTicketPurchase");
        params.put("ItemName", order.getTicketPlan().getTitle()); // 商品名稱
        params.put("ReturnURL", ecpayProperties.getReturnUrl()); // Server端回調
        // Client端付款完成導回，附加訂單 ID
        params.put("ClientBackURL", ecpayProperties.getClientBackUrl() + "?orderId=" + order.getId());
        params.put("ChoosePayment", "ALL"); // 允許所有支付方式
        params.put("EncryptType", "1"); // SHA256
        // 注意：ClientBackURL 是使用者在綠界付款成功後，瀏覽器會被導向的URL。
        // 而 ReturnURL 是綠界服务器對我們後端發送付款結果通知的URL。

        // 2. 計算檢查碼 (CheckMacValue)
        String checkMacValue = generateCheckMacValue(params);
        params.put("CheckMacValue", checkMacValue);

        // 3. 產生 HTML Form (自動送出) 或者回傳參數讓前端組裝
        // 這裡我們產生一個 JSON 物件字串，或者簡單的 Form HTML
        // 為了讓前端方便，這裡回傳完整的付款 URL (如果是 GET) 或建構好的 Form
        // 簡單起見，我們回傳綠界付款網址，但綠界通常要求 POST Form。
        // 所以這裡回傳的是「前端需要 POST 給綠界的參數集合」比較合適，或者一段 Auto-Submit 的 HTML

        return createAutoSubmitForm(params);
    }

    /**
     * 計算 CheckMacValue (綠界簽章邏輯)
     */
    private String generateCheckMacValue(TreeMap<String, String> params) {
        String rawString = params.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));

        rawString = "HashKey=" + ecpayProperties.getHashKey() + "&" + rawString + "&HashIV=" + ecpayProperties.getHashIv();

        // URL Encode
        String urlEncoded = URLEncoder.encode(rawString, StandardCharsets.UTF_8)
                .toLowerCase();

        // 綠界特殊的 .NET URL Encode 轉換
        urlEncoded = urlEncoded.replace("%2d", "-")
                .replace("%5f", "_")
                .replace("%2e", ".")
                .replace("%21", "!")
                .replace("%2a", "*")
                .replace("%28", "(")
                .replace("%29", ")");

        // SHA256 Encryption (需自行實作或引用 DigestUtils)
        return sha256(urlEncoded).toUpperCase();
    }

    /**
     * 計算 SHA256 雜湊值
     */
    private String sha256(String input) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 產生一個自動提交的 HTML Form
     */
    private String createAutoSubmitForm(TreeMap<String, String> params) {
        StringBuilder html = new StringBuilder();
        html.append("<form id='ecpay-form' action='").append(ecpayProperties.getApiUrl()).append("' method='POST'>");
        for (java.util.Map.Entry<String, String> entry : params.entrySet()) {
            html.append("<input type='hidden' name='").append(entry.getKey()).append("' value='").append(entry.getValue()).append("'/>");
        }
        html.append("</form>");
        html.append("<script>document.getElementById('ecpay-form').submit();</script>");
        return html.toString();
    }

    /**
     * 驗證綠界回傳的參數簽章是否正確
     * @param params 綠界回傳的所有參數
     * @return true=驗證通過
     */
    public boolean verifyCheckMacValue(Map<String, String> params) {
        if (!params.containsKey("CheckMacValue")) {
            return false;
        }

        String receivedCheckMacValue = params.get("CheckMacValue");

        // 重新計算本地的 CheckMacValue
        // 注意：綠界回傳參數中，CheckMacValue 本身不參與計算，需移除
        TreeMap<String, String> sortedParams = new TreeMap<>(params);
        sortedParams.remove("CheckMacValue");

        String calculatedCheckMacValue = generateCheckMacValue(sortedParams);

        return calculatedCheckMacValue.equalsIgnoreCase(receivedCheckMacValue);
    }

}
