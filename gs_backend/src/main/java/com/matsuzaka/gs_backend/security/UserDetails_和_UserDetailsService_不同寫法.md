UserDetailsService（介面） 
UserDetails（介面）

前者一定要由開發者自行實作
後者則可以選擇自己實作或是直接使用 Spring Security 提供的 User 類別。


UserDetailsService 實作的 loadUserByUsername 方法，其回傳值型別必須是 UserDetails

UserDetails 有三個必須實作的方法（其餘方法皆有預設實作，有需求可自行覆寫）：
- getAuthorities(): 回傳使用者的權限集合
- getPassword(): 回傳使用者的密碼
- getUsername(): 回傳使用者的帳號

public interface UserDetails extends Serializable {

    Collection<? extends GrantedAuthority> getAuthorities();
    String getPassword();
    String getUsername();

    default boolean isAccountNonExpired() {
        return true;
    }
    default boolean isAccountNonLocked() {
        return true;
    }
    default boolean isCredentialsNonExpired() {
        return true;
    }
    default boolean isEnabled() {
        return true;
    }
}
