package com.musiconline.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musiconline.user.entity.AppUser;
import com.musiconline.user.mapper.AppUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser user = userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getEmail, email));
        if (user == null) {
            throw new UsernameNotFoundException("user not found: " + email);
        }
        return AuthUser.from(user);
    }
}
