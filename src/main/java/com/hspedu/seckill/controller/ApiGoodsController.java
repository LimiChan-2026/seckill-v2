package com.hspedu.seckill.controller;

import com.hspedu.seckill.pojo.User;
import com.hspedu.seckill.service.GoodsService;
import com.hspedu.seckill.vo.GoodsVo;
import com.hspedu.seckill.vo.RespBean;
import com.hspedu.seckill.vo.RespBeanEnum;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/goods")
public class ApiGoodsController {

    @Resource
    private GoodsService goodsService;

    @RequestMapping({"", "/"})
    public RespBean list(User user) {
        if (user == null) {
            return RespBean.error(RespBeanEnum.SESSION_ERROR);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("user", userView(user));
        data.put("goodsList", goodsService.findGoodsVo());
        return RespBean.success(data);
    }

    @RequestMapping("/{goodsId}")
    public RespBean detail(User user, @PathVariable Long goodsId) {
        if (user == null) {
            return RespBean.error(RespBeanEnum.SESSION_ERROR);
        }

        GoodsVo goodsVo = goodsService.findGoodsVoByGoodsId(goodsId);
        if (goodsVo == null) {
            return RespBean.error(RespBeanEnum.ERROR);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("user", userView(user));
        data.put("goods", goodsVo);
        data.putAll(seckillStatus(goodsVo));
        return RespBean.success(data);
    }

    private Map<String, Object> seckillStatus(GoodsVo goodsVo) {
        Date startDate = goodsVo.getStartDate();
        Date endDate = goodsVo.getEndDate();
        Date nowDate = new Date();

        int secKillStatus = 1;
        int remainSeconds = 0;

        if (startDate != null && nowDate.before(startDate)) {
            secKillStatus = 0;
            remainSeconds = (int) ((startDate.getTime() - nowDate.getTime()) / 1000);
        } else if (endDate != null && nowDate.after(endDate)) {
            secKillStatus = 2;
            remainSeconds = -1;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("secKillStatus", secKillStatus);
        data.put("remainSeconds", remainSeconds);
        data.put("serverTime", nowDate);
        return data;
    }

    private Map<String, Object> userView(User user) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("nickname", user.getNickname());
        data.put("head", user.getHead());
        return data;
    }
}
