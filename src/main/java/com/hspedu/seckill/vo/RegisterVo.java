package com.hspedu.seckill.vo;

import com.hspedu.seckill.validator.IsMobile;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

@Data
public class RegisterVo {

    @IsMobile
    private String mobile;

    @NotBlank
    @Length(min = 2, max = 20)
    private String nickname;

    @NotBlank
    @Length(min = 32, max = 32)
    private String password;
}
