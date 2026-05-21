# BÀI 3 - VẬN DỤNG CHUYÊN SÂU: BẢO MẬT ĐỒNG BẰNG CUSTOM ANNOTATION

## 1. Bối cảnh
Hệ thống Fintech có 3 nghiệp vụ chính:
- `withdraw(double amount, String otp)`
- `transfer(String toUser, double amount, String otp)`
- `getBalance(String userId)`

Quy tắc bảo mật:
- `withdraw`, `transfer` bắt buộc OTP.
- `getBalance` không bắt buộc OTP.
- OTP `null`, rỗng, hoặc chỉ khoảng trắng phải bị chặn.

## 2. Input / Output

| Nghiệp vụ | Input chính | Điều kiện OTP | Output |
|---|---|---|---|
| `withdraw` | `amount`, `otp` | Bắt buộc | Thành công nếu OTP đúng; lỗi nếu OTP thiếu/sai |
| `transfer` | `toUser`, `amount`, `otp` | Bắt buộc | Thành công nếu OTP đúng; lỗi nếu OTP thiếu/sai |
| `getBalance` | `userId` | Không bắt buộc | Trả về số dư |

Quy ước OTP trong demo:
- OTP hợp lệ: `123456`
- OTP không hợp lệ: khác `123456`

## 3. Test nhanh trên Postman

### 3.1. Rút tiền
```http
POST http://localhost:8080/api/transactions/withdraw
```

Body:
```json
{
  "amount": 100000,
  "otp": "123456"
}
```

Kết quả mong đợi:
- OTP đúng: `{"message":"Rút tiền thành công"}`
- OTP rỗng/null: `{"message":"Rút tiền thất bại: OTP không được để trống"}`
- OTP sai: `{"message":"Rút tiền thất bại: Sai OTP"}`

### 3.2. Chuyển khoản
```http
POST http://localhost:8080/api/transactions/transfer
```

Body:
```json
{
  "toUser": "user_b",
  "amount": 200000,
  "otp": "123456"
}
```

Kết quả mong đợi:
- OTP đúng: `{"message":"Chuyển khoản thành công"}`
- OTP rỗng/null: `{"message":"Chuyển khoản thất bại: OTP không được để trống"}`
- OTP sai: `{"message":"Chuyển khoản thất bại: Sai OTP"}`

### 3.3. Xem số dư
```http
GET http://localhost:8080/api/transactions/balance?userId=user_a
```

Kết quả mong đợi:
- `{"message":"Số dư hiện tại: 10,000,000 VND"}`

## 4. Thiết kế giải pháp

### 4.1. Custom Annotation
Tạo annotation `@RequiresOTP` để đánh dấu đúng method nhạy cảm, kèm metadata:
- `otpArgIndex`: vị trí tham số OTP trong danh sách tham số method.
- `missingMessage`: thông báo khi OTP thiếu (`null`/rỗng).
- `invalidMessage`: thông báo khi OTP sai.

### 4.2. Aspect bảo mật
Aspect dùng `@Around("@annotation(requiresOTP)")` để:
1. Chặn đúng method có `@RequiresOTP`.
2. Lấy OTP theo `otpArgIndex`.
3. Kiểm tra dữ liệu bẩn: `null` hoặc `strip().isEmpty()`.
4. Xác thực OTP.
5. Chỉ cho phép chạy business logic khi OTP hợp lệ.

### 4.3. Service sau refactor
`TransactionService` chỉ còn nghiệp vụ chính, không chứa `if (!verifyOtp(...))` lặp lại.

## 5. Vì sao Annotation tốt hơn Pointcut theo tên hàm?

| Tiêu chí | Pointcut theo tên hàm | `@RequiresOTP` |
|---|---|---|
| Độ rõ nghĩa | Phụ thuộc pattern tên | Đọc method là biết yêu cầu OTP |
| Độ ổn định khi refactor | Dễ sai khi đổi tên method | Không phụ thuộc tên |
| Kiểm soát phạm vi | Dễ bắt nhầm hoặc bỏ sót | Đánh dấu tường minh từng method |
| Khả năng cấu hình | Khó gắn metadata theo method | Gắn trực tiếp `otpArgIndex`, message lỗi |
| Bảo trì | Regex pointcut dễ phình và khó đọc | Rule bảo mật tập trung, dễ mở rộng |

## 6. Kết quả đạt được
- Loại bỏ lặp code xác thực OTP trong service.
- Tách biệt rõ Security Concern và Business Logic.
- Xử lý triệt để OTP `null`/rỗng/sai tại một điểm duy nhất.
- Khi thêm giao dịch mới, chỉ cần gắn `@RequiresOTP` nếu là nghiệp vụ nhạy cảm.

## 7. Kết luận
Giải pháp `Custom Annotation + Aspect` đáp ứng đầy đủ yêu cầu đề bài: gọn, đúng nghiệp vụ, dễ bảo trì, và an toàn hơn cách kiểm tra OTP thủ công trong từng hàm.
