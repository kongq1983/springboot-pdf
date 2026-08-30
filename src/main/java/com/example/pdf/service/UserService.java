package com.example.pdf.service;

import com.example.pdf.model.User;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 用户服务（硬编码数据，无数据库）
 */
@Service
public class UserService {

    private final Map<Long, User> userStore = new LinkedHashMap<>();

    public UserService() {
        userStore.put(1L, new User(1L, "zhangsan", "张三", "男", 28,
                "zhangsan@example.com", "13800138001", "研发部", "高级Java工程师",
                LocalDate.of(2020, 3, 15), 25000.0, "北京市海淀区中关村大街1号"));
        userStore.put(2L, new User(2L, "lisi", "李四", "女", 26,
                "lisi@example.com", "13800138002", "研发部", "前端工程师",
                LocalDate.of(2021, 6, 20), 18000.0, "上海市浦东新区张江高科技园区"));
        userStore.put(3L, new User(3L, "wangwu", "王五", "男", 32,
                "wangwu@example.com", "13800138003", "产品部", "产品经理",
                LocalDate.of(2018, 9, 1), 22000.0, "深圳市南山区科技园"));
        userStore.put(4L, new User(4L, "zhaoliu", "赵六", "女", 30,
                "zhaoliu@example.com", "13800138004", "人力资源部", "HR主管",
                LocalDate.of(2019, 11, 11), 15000.0, "杭州市西湖区文三路"));
        userStore.put(5L, new User(5L, "sunqi", "孙七", "男", 24,
                "sunqi@example.com", "13800138005", "研发部", "测试工程师",
                LocalDate.of(2022, 2, 14), 14000.0, "成都市高新区天府软件园"));
        userStore.put(6L, new User(6L, "zhouba", "周八", "女", 35,
                "zhouba@example.com", "13800138006", "财务部", "财务经理",
                LocalDate.of(2017, 4, 1), 20000.0, "广州市天河区珠江新城"));
        userStore.put(7L, new User(7L, "wujiu", "吴九", "男", 27,
                "wujiu@example.com", "13800138007", "研发部", "算法工程师",
                LocalDate.of(2021, 8, 23), 28000.0, "南京市雨花台区软件大道"));
        userStore.put(8L, new User(8L, "zhengshi", "郑十", "女", 29,
                "zhengshi@example.com", "13800138008", "市场部", "市场专员",
                LocalDate.of(2020, 12, 1), 13000.0, "武汉市东湖高新区光谷大道"));
    }

    /**
     * 查询所有用户
     */
    public List<User> listAll() {
        return new ArrayList<>(userStore.values());
    }

    /**
     * 根据 ID 查询用户
     */
    public User getById(Long id) {
        return userStore.get(id);
    }

    /**
     * 按姓名模糊查询（可选）
     */
    public List<User> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return listAll();
        }
        return userStore.values().stream()
                .filter(u -> u.getName() != null && u.getName().contains(keyword.trim()))
                .collect(Collectors.toList());
    }
}
