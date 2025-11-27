是的，**前後端都需要檢查**，這是最佳實踐：

## 後端（Spring Boot）

<!-- replace lines 16 to 16 -->
```java
@Min(value = 0, message = "兌換點數不能為負數")
@NotNull(message = "兌換點數不能為空")
private Integer pointRedeemed = 0;
```

在類別上加入：
```java
@Validated
```

在 Controller 的方法參數前加上 `@Valid`：
```java
public ResponseEntity<?> createOrder(@Valid @RequestBody CreateOrderRequest request)
```

## 前端（Vue）

**使用 `type="number"` + 驗證規則：**

```vue
<template>
  <el-form :model="form" :rules="rules" ref="formRef">
    <el-form-item label="兌換點數" prop="pointRedeemed">
      <el-input-number 
        v-model="form.pointRedeemed"
        :min="0"
        :step="1"
        :precision="0"
        :controls="true"
        placeholder="請輸入兌換點數"
      />
    </el-form-item>
  </el-form>
</template>

<script setup>
const rules = {
  pointRedeemed: [
    { required: true, message: '請輸入兌換點數', trigger: 'blur' },
    { type: 'integer', message: '請輸入整數', trigger: 'blur' },
    { type: 'number', min: 0, message: '不能為負數', trigger: 'blur' }
  ]
}

const form = reactive({
  pointRedeemed: 0  // 預設值為 0
})
</script>
```

**關鍵點：**
- 後端：使用 `@Min`、`@NotNull` 驗證，設定預設值 `= 0`
- 前端：使用 `el-input-number` 限制只能輸入整數，設定 `min="0"` 和表單驗證規則
- 雙重驗證確保資料安全性