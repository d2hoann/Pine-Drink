package com.hoandev.pinedrink.security;

import com.hoandev.pinedrink.utils.Constants;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/** Đại diện tài khoản, vai trò và quyền dùng khi xác thực và phân quyền. */
@Getter
public class UserPrincipal implements UserDetails {

    private final String id;
    private final String username;
    private final String email;
    private final String password;
    private final String status;
    private final List<GrantedAuthority> authorities;

    /**
     * Khởi tạo thành phần xử lý danh tính và quyền của người dùng với các phụ thuộc cần dùng.
     *
     * @param id định danh danh tính và quyền của người dùng
     * @param username tên đăng nhập
     * @param email địa chỉ email của tài khoản
     * @param password mật khẩu
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param authorities tập vai trò và quyền của tài khoản
     */
    public UserPrincipal(String id, String username, String email, String password, String status, List<GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.status = status;
        this.authorities = authorities;
    }

    /** {@inheritDoc} */
    @Override
    public String getUsername() {
        return username;
    }

    /** {@inheritDoc} */
    @Override
    public String getPassword() {
        return password;
    }

    /** {@inheritDoc} */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Lấy vai trò dưới dạng authority.
     *
     * @return danh sách danh tính và quyền của người dùng thỏa các điều kiện yêu cầu
     */
    public List<String> getRoleAuthorities() {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Lấy quyền dưới dạng authority.
     *
     * @return danh sách danh tính và quyền của người dùng thỏa các điều kiện yêu cầu
     */
    public List<String> getPermissionAuthorities() {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("PERM_"))
                .distinct()
                .collect(Collectors.toList());
    }

    /** {@inheritDoc} */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isEnabled() {
        return Constants.STATUS_ACTIVE.equals(status);
    }
}
