package com.hspedu.seckill.controller;

import com.hspedu.seckill.service.UserService;
import com.hspedu.seckill.vo.LoginVo;
import com.hspedu.seckill.vo.RegisterVo;
import com.hspedu.seckill.vo.RespBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
/**
 * @author 温李旻
 * @version 1.0
 */
@Controller
@RequestMapping("/login")
@Slf4j
public class LoginController {

    //装配UserService
    @Resource
    private UserService userService;

    //编写方法,可以进入到登录页面
    @RequestMapping("/toLogin")
    public String toLogin() {
        return "login"; //到templates/login.html
    }

    //方法: 处理用户登录请求
    //回顾springboot的相关知识
    @RequestMapping("/doLogin")
    @ResponseBody
    public RespBean doLogin(@Valid LoginVo loginVo,
                            HttpServletRequest request,
                            HttpServletResponse response) {
        //log.info("{}", loginVo);//观察数据
        return userService.doLogin(loginVo, request, response);
    }

    @PostMapping("/register")
    @ResponseBody
    public RespBean register(@Valid RegisterVo registerVo) {
        return userService.register(registerVo);
    }

}
