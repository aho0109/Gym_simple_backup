package com.matsuzaka.gs_backend.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.Base64;

public class KeyGenerator {
    public static void main(String[] args) {
        // 1. 自動生成一個符合 HS256 安全長度要求的隨機 SecretKey (Raw Bytes)
        SecretKey key = Jwts.SIG.HS256.key().build(); // 這裡生成的格式資料型是 SecretKey
        byte[] rawBytes = key.getEncoded(); // 取得 Raw Bytes
        // 印出每個 byte 的數值
        for (byte b : rawBytes) {
            System.out.print(b + " ");
        }

        System.out.println();
        // 將每個 byte 轉成字串
        for (byte b : rawBytes) {
            System.out.printf("%02X     ", b);
        }

        System.out.println();


        System.out.println(key); // key 物件本身
        System.out.println(rawBytes); // key 的 Raw Bytes
        System.out.println(key.getAlgorithm()); // HmacSHA256
        System.out.println(Arrays.toString(rawBytes)); // Raw Bytes 內容，[-76, -110, -87, 107, -112, -52, -22, 65, -84, -108, -89, -55, -34, 100, 80, -54, 95, 112, 95, -32, -77, 84, 54, 78, 23, -4, -62, -32, 57, 23, -100, 68]
        System.out.println(key.getEncoded().length); // 應該是 32 bytes

        // 2. 將 Raw Bytes 轉成 Base64 字串，以便你複製貼上到 properties
        String base64Key = Base64.getEncoder().encodeToString(key.getEncoded());

        System.out.println("將以下字串貼到你的 application.properties:");
        System.out.println(base64Key);
    }
}
