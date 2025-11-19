UserDetailsService（介面） 
UserDetails（介面）

前者一定要由開發者自行實作
後者則可以選擇自己實作或是直接使用 Spring Security 提供的 User 類別。


UserDetailsService 實作的 loadUserByUsername 方法，其回傳值型別必須是 UserDetails

UserDetails 需實作以下方法：
- getUsername(): 回傳使用者名稱
- getPassword(): 回傳使用者密碼
- getAuthorities(): 回傳使用者的權限集合
- isAccountNonExpired(): 帳號是否未過期
- isAccountNonLocked(): 帳號是否未鎖定
- isCredentialsNonExpired(): 憑證是否未過期
- isEnabled(): 帳號是否啟用