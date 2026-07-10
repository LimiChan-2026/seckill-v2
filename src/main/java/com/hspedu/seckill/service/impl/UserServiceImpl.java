package com.hspedu.seckill.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hspedu.seckill.exception.GlobalException;
import com.hspedu.seckill.mapper.UserMapper;
import com.hspedu.seckill.pojo.User;
import com.hspedu.seckill.service.UserService;
import com.hspedu.seckill.util.CookieUtil;
import com.hspedu.seckill.util.MD5Util;
import com.hspedu.seckill.util.UUIDUtil;
import com.hspedu.seckill.util.ValidatorUtil;
import com.hspedu.seckill.vo.LoginVo;
import com.hspedu.seckill.vo.RegisterVo;
import com.hspedu.seckill.vo.RespBean;
import com.hspedu.seckill.vo.RespBeanEnum;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
/**
 * @author 温李旻
 * @version 1.0
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private UserMapper userMapper;
    //配置RedisTemplate,操作Redis
    @Resource
    private RedisTemplate redisTemplate;

    @Override
    public RespBean doLogin(LoginVo loginVo, HttpServletRequest request, HttpServletResponse response) {

        //接收到mobile/id和password[midPass]
        String mobile = loginVo.getMobile();
        String password = loginVo.getPassword();

        //判断手机号/id 和密码是否为空
        //if (!StringUtils.hasText(mobile) || !StringUtils.hasText(password)) {
        //    return RespBean.error(RespBeanEnum.LOGIN_ERROR);
        //}

        //校验手机号码是否合格
        //if (!ValidatorUtil.isMobile(mobile)) {
        //    return RespBean.error(RespBeanEnum.MOBILE_ERROR);
        //}

        //查询DB, 看看用户是否存在
        User user = userMapper.selectById(mobile);
        if (null == user) {//说明用户不存在
            //return RespBean.error(RespBeanEnum.LOGIN_ERROR);
            throw new GlobalException(RespBeanEnum.LOGIN_ERROR);
        }

        //如果用户存在，则比对密码!!
        //注意，我们从loginVo取出的密码是中间密码(即客户端经过一次加密加盐处理的密码)
        if (!MD5Util.midPassToDBPass(password, user.getSlat()).equals(user.getPassword())) {
            return RespBean.error(RespBeanEnum.LOGIN_ERROR);
        }
        //用户登录成功

        //给每个用户生成ticket-唯一
        String ticket = UUIDUtil.uuid();
        //将登录成功的用户保存到session
        //request.getSession().setAttribute(ticket, user);

        //为了实现分布式Session, 把登录的用户存放到Redis
        System.out.println("使用的 redisTemplate->" + redisTemplate.hashCode());
        redisTemplate.opsForValue().set("user:" + ticket, user);
        //将ticket保存到cookie
        CookieUtil.setCookie(request, response, "userTicket", ticket);
        //这里我们需要返回userTicket
        return RespBean.success(ticket);
    }

    @Override
    public RespBean register(RegisterVo registerVo) {
        String mobile = registerVo.getMobile();
        if (userMapper.selectById(mobile) != null) {
            return new RespBean(500215, "MOBILE_EXIST", null);
        }

        User user = new User();
        user.setId(Long.valueOf(mobile));
        user.setNickname(registerVo.getNickname().trim());
        String salt = UUIDUtil.uuid().substring(0, 8);
        user.setSlat(salt);
        user.setPassword(MD5Util.midPassToDBPass(registerVo.getPassword(), salt));

        try {
            if (userMapper.insert(user) == 1) {
                return RespBean.success();
            }
        } catch (DuplicateKeyException e) {
            return new RespBean(500215, "MOBILE_EXIST", null);
        }
        return new RespBean(500216, "REGISTER_ERROR", null);
    }

    //根据Cookie-ticket 获取用户
    @Override
    public User getUserByCookie(String userTicket, HttpServletRequest request, HttpServletResponse response) {

        if (!StringUtils.hasText(userTicket)) {
            return null;
        }

        //根据userTicket到Redis获取user
        User user = (User) redisTemplate.opsForValue().get("user:" + userTicket);
        //如果用户不为null, 就重新设置cookie,刷新, 这里是根据你的业务需要来的
        if (user != null) {
            CookieUtil.setCookie(request, response, "userTicket", userTicket);
        }

        return user;
    }

    //更新用户密码
    @Override
    public RespBean updatePassword(String userTicket,
                                   String password,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        User user =
                getUserByCookie(userTicket, request, response);
        if (user == null) {
            //抛出异常
            throw new GlobalException(RespBeanEnum.MOBILE_NOT_EXIST);
        }
        //设置新密码
        user.setPassword(MD5Util.inputPassToDBPass(password, user.getSlat()));
        int i = userMapper.updateById(user);
        if (i == 1) {//更新成功
            //删除该用户在Redis数据
            redisTemplate.delete("user:" + userTicket);
            return RespBean.success();
        }
        return RespBean.error(RespBeanEnum.PASSWROD_UPDATE_FAIL);
    }
}
