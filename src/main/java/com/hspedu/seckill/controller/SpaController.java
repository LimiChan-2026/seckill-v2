package com.hspedu.seckill.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class SpaController {

    @RequestMapping({
            "/",
            "/login",
            "/goods",
            "/goods/{goodsId}",
            "/orders/{orderId}",
            "/result"
    })
    public String index() {
        return "forward:/index.html";
    }
}
