package com.kebi.supermarket.config;

import com.kebi.supermarket.entity.*;
import com.kebi.supermarket.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private MemberLevelService memberLevelService;

    @Autowired
    private MemberTagService memberTagService;

    @Override
    public void run(String... args) throws Exception {
        initMemberLevels();
        initMemberTags();
        initCategories();
        initSuppliers();
        initWarehouses();
        initUsers();
        initEmployees();
        initMembers();
        initProducts();
        initInventory();
        initPromotions();
    }

    private void initMemberLevels() {
        if (memberLevelService.getAll().isEmpty()) {
            List<MemberLevel> levels = new ArrayList<>();
            
            MemberLevel level1 = new MemberLevel();
            level1.setCode("BRONZE");
            level1.setName("青铜会员");
            level1.setMinPoints(0);
            levels.add(level1);

            MemberLevel level2 = new MemberLevel();
            level2.setCode("SILVER");
            level2.setName("白银会员");
            level2.setMinPoints(1000);
            levels.add(level2);

            MemberLevel level3 = new MemberLevel();
            level3.setCode("GOLD");
            level3.setName("黄金会员");
            level3.setMinPoints(5000);
            levels.add(level3);

            MemberLevel level4 = new MemberLevel();
            level4.setCode("DIAMOND");
            level4.setName("钻石会员");
            level4.setMinPoints(20000);
            levels.add(level4);

            for (MemberLevel level : levels) {
                memberLevelService.create(level);
            }
            System.out.println("初始化会员等级数据完成");
        }
    }

    private void initMemberTags() {
        if (memberTagService.getAll().isEmpty()) {
            List<MemberTag> tags = new ArrayList<>();
            
            MemberTag tag1 = new MemberTag();
            tag1.setName("VIP客户");
            tags.add(tag1);

            MemberTag tag2 = new MemberTag();
            tag2.setName("新客户");
            tags.add(tag2);

            MemberTag tag3 = new MemberTag();
            tag3.setName("高消费");
            tags.add(tag3);

            MemberTag tag4 = new MemberTag();
            tag4.setName("沉睡客户");
            tags.add(tag4);

            for (MemberTag tag : tags) {
                memberTagService.create(tag);
            }
            System.out.println("初始化会员标签数据完成");
        }
    }

    private void initCategories() {
        if (categoryService.getAll().isEmpty()) {
            List<Category> categories = new ArrayList<>();
            
            String[][] catData = {
                {"Food & Beverage", "食品饮料类"},
                {"Snacks", "休闲零食"},
                {"Fresh", "生鲜蔬果"},
                {"Household", "日用百货"},
                {"Personal Care", "个人护理"},
                {"Electronics", "电子产品"},
                {"Clothing", "服装鞋帽"},
                {"Toys", "玩具文具"}
            };

            for (int i = 0; i < catData.length; i++) {
                Category cat = new Category();
                cat.setName(catData[i][0]);
                cat.setDescription(catData[i][1]);
                cat.setSortOrder(i + 1);
                cat.setStatus("ACTIVE");
                cat.setCreatedAt(LocalDateTime.now());
                categories.add(cat);
            }

            for (Category cat : categories) {
                categoryService.save(cat);
            }
            System.out.println("初始化商品分类数据完成");
        }
    }

    private void initSuppliers() {
        if (supplierService.getAll().isEmpty()) {
            List<Supplier> suppliers = new ArrayList<>();

            Supplier s1 = new Supplier();
            s1.setName("Xinyuan Food Co.");
            s1.setContactName("Zhang San");
            s1.setPhone("13800138001");
            s1.setEmail("zhang@xinyuan.com");
            s1.setAddress("88 Jianguo Road, Chaoyang District, Beijing");
            s1.setTaxId("CN1100000000001");
            s1.setStatus("ACTIVE");
            s1.setCreatedAt(LocalDateTime.now());
            suppliers.add(s1);

            Supplier s2 = new Supplier();
            s2.setName("Hengtong Electronics");
            s2.setContactName("Li Si");
            s2.setPhone("13800138002");
            s2.setEmail("li@hengtong.com");
            s2.setAddress("Lujiazui, Pudong New Area, Shanghai");
            s2.setTaxId("CN3100000000002");
            s2.setStatus("ACTIVE");
            s2.setCreatedAt(LocalDateTime.now());
            suppliers.add(s2);

            Supplier s3 = new Supplier();
            s3.setName("Fashion Clothing Ltd");
            s3.setContactName("Wang Wu");
            s3.setPhone("13800138003");
            s3.setEmail("wang@fashion.com");
            s3.setAddress("Tiyu West Road, Tianhe District, Guangzhou");
            s3.setTaxId("CN4400000000003");
            s3.setStatus("ACTIVE");
            s3.setCreatedAt(LocalDateTime.now());
            suppliers.add(s3);

            Supplier s4 = new Supplier();
            s4.setName("Daily Home Supplies");
            s4.setContactName("Zhao Liu");
            s4.setPhone("13800138004");
            s4.setEmail("zhao@daily.com");
            s4.setAddress("Science Park, Nanshan District, Shenzhen");
            s4.setTaxId("CN4400000000004");
            s4.setStatus("ACTIVE");
            s4.setCreatedAt(LocalDateTime.now());
            suppliers.add(s4);

            Supplier s5 = new Supplier();
            s5.setName("Beauty Care Co.");
            s5.setContactName("Sun Qi");
            s5.setPhone("13800138005");
            s5.setEmail("sun@beauty.com");
            s5.setAddress("Jinjiang District, Chengdu");
            s5.setTaxId("CN5100000000005");
            s5.setStatus("ACTIVE");
            s5.setCreatedAt(LocalDateTime.now());
            suppliers.add(s5);

            Supplier s6 = new Supplier();
            s6.setName("Fresh Farm");
            s6.setContactName("Zhou Ba");
            s6.setPhone("13800138006");
            s6.setEmail("zhou@fresh.com");
            s6.setAddress("Xiaoshan District, Hangzhou");
            s6.setTaxId("CN3300000000006");
            s6.setStatus("ACTIVE");
            s6.setCreatedAt(LocalDateTime.now());
            suppliers.add(s6);

            for (Supplier s : suppliers) {
                supplierService.save(s);
            }
            System.out.println("初始化供应商数据完成");
        }
    }

    private void initWarehouses() {
        if (warehouseService.getAll().isEmpty()) {
            List<Warehouse> warehouses = new ArrayList<>();

            Warehouse w1 = new Warehouse();
            w1.setName("北京主仓库");
            w1.setAddress("北京市朝阳区建国路88号");
            w1.setCapacity(10000);
            w1.setStatus("ACTIVE");
            w1.setCreatedAt(LocalDateTime.now());
            warehouses.add(w1);

            Warehouse w2 = new Warehouse();
            w2.setName("上海分仓库");
            w2.setAddress("上海市浦东新区陆家嘴");
            w2.setCapacity(8000);
            w2.setStatus("ACTIVE");
            w2.setCreatedAt(LocalDateTime.now());
            warehouses.add(w2);

            Warehouse w3 = new Warehouse();
            w3.setName("广州仓库");
            w3.setAddress("广州市天河区体育西路");
            w3.setCapacity(6000);
            w3.setStatus("ACTIVE");
            w3.setCreatedAt(LocalDateTime.now());
            warehouses.add(w3);

            Warehouse w4 = new Warehouse();
            w4.setName("深圳仓库");
            w4.setAddress("深圳市南山区科技园");
            w4.setCapacity(5000);
            w4.setStatus("ACTIVE");
            w4.setCreatedAt(LocalDateTime.now());
            warehouses.add(w4);

            for (Warehouse w : warehouses) {
                warehouseService.save(w);
            }
            System.out.println("初始化仓库数据完成");
        }
    }

    private void initUsers() {
        if (userService.getAll().isEmpty()) {
            List<User> users = new ArrayList<>();

            User u1 = new User();
            u1.setUsername("admin");
            u1.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u1.setRealName("Admin");
            u1.setEmail("admin@kebi.com");
            u1.setPhone("13800138000");
            u1.setRole("ADMIN");
            u1.setStatus("ACTIVE");
            u1.setCreatedAt(LocalDateTime.now());
            users.add(u1);

            User u2 = new User();
            u2.setUsername("manager");
            u2.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u2.setRealName("张经理");
            u2.setEmail("manager@kebi.com");
            u2.setPhone("13800138001");
            u2.setRole("MANAGER");
            u2.setStatus("ACTIVE");
            u2.setCreatedAt(LocalDateTime.now());
            users.add(u2);

            User u3 = new User();
            u3.setUsername("sales001");
            u3.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u3.setRealName("李销售");
            u3.setEmail("sales001@kebi.com");
            u3.setPhone("13800138002");
            u3.setRole("EMPLOYEE");
            u3.setStatus("ACTIVE");
            u3.setCreatedAt(LocalDateTime.now());
            users.add(u3);

            User u4 = new User();
            u4.setUsername("purchaser001");
            u4.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u4.setRealName("王采购");
            u4.setEmail("purchaser001@kebi.com");
            u4.setPhone("13800138003");
            u4.setRole("EMPLOYEE");
            u4.setStatus("ACTIVE");
            u4.setCreatedAt(LocalDateTime.now());
            users.add(u4);

            User u5 = new User();
            u5.setUsername("warehouse001");
            u5.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u5.setRealName("赵仓管");
            u5.setEmail("warehouse001@kebi.com");
            u5.setPhone("13800138004");
            u5.setRole("EMPLOYEE");
            u5.setStatus("ACTIVE");
            u5.setCreatedAt(LocalDateTime.now());
            users.add(u5);

            User u6 = new User();
            u6.setUsername("cashier001");
            u6.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u6.setRealName("孙收银");
            u6.setEmail("cashier001@kebi.com");
            u6.setPhone("13800138005");
            u6.setRole("EMPLOYEE");
            u6.setStatus("ACTIVE");
            u6.setCreatedAt(LocalDateTime.now());
            users.add(u6);

            User u7 = new User();
            u7.setUsername("accountant001");
            u7.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u7.setRealName("周会计");
            u7.setEmail("accountant001@kebi.com");
            u7.setPhone("13800138006");
            u7.setRole("EMPLOYEE");
            u7.setStatus("ACTIVE");
            u7.setCreatedAt(LocalDateTime.now());
            users.add(u7);

            User u8 = new User();
            u8.setUsername("customer001");
            u8.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u8.setRealName("吴顾客");
            u8.setEmail("customer001@kebi.com");
            u8.setPhone("13800138007");
            u8.setRole("CUSTOMER");
            u8.setStatus("ACTIVE");
            u8.setCreatedAt(LocalDateTime.now());
            users.add(u8);

            User u9 = new User();
            u9.setUsername("customer002");
            u9.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u9.setRealName("郑顾客");
            u9.setEmail("customer002@kebi.com");
            u9.setPhone("13800138008");
            u9.setRole("CUSTOMER");
            u9.setStatus("ACTIVE");
            u9.setCreatedAt(LocalDateTime.now());
            users.add(u9);

            User u10 = new User();
            u10.setUsername("customer003");
            u10.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u10.setRealName("王顾客");
            u10.setEmail("customer003@kebi.com");
            u10.setPhone("13800138009");
            u10.setRole("CUSTOMER");
            u10.setStatus("ACTIVE");
            u10.setCreatedAt(LocalDateTime.now());
            users.add(u10);

            User u11 = new User();
            u11.setUsername("cashier002");
            u11.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u11.setRealName("钱收银");
            u11.setEmail("cashier002@kebi.com");
            u11.setPhone("13800138010");
            u11.setRole("EMPLOYEE");
            u11.setStatus("ACTIVE");
            u11.setCreatedAt(LocalDateTime.now());
            users.add(u11);

            User u12 = new User();
            u12.setUsername("sales002");
            u12.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u12.setRealName("冯销售");
            u12.setEmail("sales002@kebi.com");
            u12.setPhone("13800138011");
            u12.setRole("EMPLOYEE");
            u12.setStatus("ACTIVE");
            u12.setCreatedAt(LocalDateTime.now());
            users.add(u12);

            User u13 = new User();
            u13.setUsername("warehouse002");
            u13.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u13.setRealName("陈仓管");
            u13.setEmail("warehouse002@kebi.com");
            u13.setPhone("13800138012");
            u13.setRole("EMPLOYEE");
            u13.setStatus("ACTIVE");
            u13.setCreatedAt(LocalDateTime.now());
            users.add(u13);

            User u14 = new User();
            u14.setUsername("purchaser002");
            u14.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u14.setRealName("杨采购");
            u14.setEmail("purchaser002@kebi.com");
            u14.setPhone("13800138013");
            u14.setRole("EMPLOYEE");
            u14.setStatus("ACTIVE");
            u14.setCreatedAt(LocalDateTime.now());
            users.add(u14);

            User u15 = new User();
            u15.setUsername("customer004");
            u15.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u15.setRealName("许顾客");
            u15.setEmail("customer004@kebi.com");
            u15.setPhone("13800138014");
            u15.setRole("CUSTOMER");
            u15.setStatus("ACTIVE");
            u15.setCreatedAt(LocalDateTime.now());
            users.add(u15);

            User u16 = new User();
            u16.setUsername("customer005");
            u16.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq");
            u16.setRealName("何顾客");
            u16.setEmail("customer005@kebi.com");
            u16.setPhone("13800138015");
            u16.setRole("CUSTOMER");
            u16.setStatus("ACTIVE");
            u16.setCreatedAt(LocalDateTime.now());
            users.add(u16);

            for (User u : users) {
                userService.save(u);
            }
            System.out.println("初始化用户数据完成");
        }
    }

    private void initEmployees() {
        if (employeeService.getAll().isEmpty()) {
            List<Employee> employees = new ArrayList<>();

            Employee e1 = new Employee();
            e1.setEmployeeNo("EMP001");
            e1.setName("张三");
            e1.setPhone("13800138001");
            e1.setEmail("zhang@kebi.com");
            e1.setDepartment("Management");
            e1.setPosition("General Manager");
            e1.setStatus("ACTIVE");
            e1.setCreatedAt(LocalDateTime.now());
            employees.add(e1);

            Employee e2 = new Employee();
            e2.setEmployeeNo("EMP002");
            e2.setName("李四");
            e2.setPhone("13800138002");
            e2.setEmail("li@kebi.com");
            e2.setDepartment("Sales");
            e2.setPosition("Department Manager");
            e2.setStatus("ACTIVE");
            e2.setCreatedAt(LocalDateTime.now());
            employees.add(e2);

            Employee e3 = new Employee();
            e3.setEmployeeNo("EMP003");
            e3.setName("王五");
            e3.setPhone("13800138003");
            e3.setEmail("wang@kebi.com");
            e3.setDepartment("Purchase");
            e3.setPosition("Purchaser");
            e3.setStatus("ACTIVE");
            e3.setCreatedAt(LocalDateTime.now());
            employees.add(e3);

            Employee e4 = new Employee();
            e4.setEmployeeNo("EMP004");
            e4.setName("赵六");
            e4.setPhone("13800138004");
            e4.setEmail("zhao@kebi.com");
            e4.setDepartment("Warehouse");
            e4.setPosition("Warehouse Keeper");
            e4.setStatus("ACTIVE");
            e4.setCreatedAt(LocalDateTime.now());
            employees.add(e4);

            Employee e5 = new Employee();
            e5.setEmployeeNo("EMP005");
            e5.setName("孙七");
            e5.setPhone("13800138005");
            e5.setEmail("sun@kebi.com");
            e5.setDepartment("Sales");
            e5.setPosition("Salesperson");
            e5.setStatus("ACTIVE");
            e5.setCreatedAt(LocalDateTime.now());
            employees.add(e5);

            Employee e6 = new Employee();
            e6.setEmployeeNo("EMP006");
            e6.setName("周八");
            e6.setPhone("13800138006");
            e6.setEmail("zhou@kebi.com");
            e6.setDepartment("Finance");
            e6.setPosition("Accountant");
            e6.setStatus("ACTIVE");
            e6.setCreatedAt(LocalDateTime.now());
            employees.add(e6);

            Employee e7 = new Employee();
            e7.setEmployeeNo("EMP007");
            e7.setName("吴九");
            e7.setPhone("13800138016");
            e7.setEmail("wu@kebi.com");
            e7.setDepartment("Sales");
            e7.setPosition("Salesperson");
            e7.setStatus("ACTIVE");
            e7.setCreatedAt(LocalDateTime.now());
            employees.add(e7);

            Employee e8 = new Employee();
            e8.setEmployeeNo("EMP008");
            e8.setName("郑十");
            e8.setPhone("13800138017");
            e8.setEmail("zheng@kebi.com");
            e8.setDepartment("Warehouse");
            e8.setPosition("Warehouse Keeper");
            e8.setStatus("ACTIVE");
            e8.setCreatedAt(LocalDateTime.now());
            employees.add(e8);

            Employee e9 = new Employee();
            e9.setEmployeeNo("EMP009");
            e9.setName("王十一");
            e9.setPhone("13800138018");
            e9.setEmail("wang3@kebi.com");
            e9.setDepartment("Purchase");
            e9.setPosition("Purchaser");
            e9.setStatus("ACTIVE");
            e9.setCreatedAt(LocalDateTime.now());
            employees.add(e9);

            Employee e10 = new Employee();
            e10.setEmployeeNo("EMP010");
            e10.setName("刘十二");
            e10.setPhone("13800138019");
            e10.setEmail("liu2@kebi.com");
            e10.setDepartment("Management");
            e10.setPosition("Assistant Manager");
            e10.setStatus("ACTIVE");
            e10.setCreatedAt(LocalDateTime.now());
            employees.add(e10);

            for (Employee e : employees) {
                employeeService.save(e);
            }
            System.out.println("初始化员工数据完成");
        }
    }

    private void initMembers() {
        if (memberService.getAll().isEmpty()) {
            List<Member> members = new ArrayList<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            Member m1 = new Member();
            m1.setCardNo("M20240001");
            m1.setName("刘小明");
            m1.setPhone("13900139001");
            m1.setPassword("123456");
            m1.setEmail("liu@example.com");
            m1.setBirthday(LocalDate.parse("1990-01-15", formatter));
            m1.setPoints(5000);
            m1.setLevel("GOLD");
            m1.setStatus("ACTIVE");
            m1.setCreatedAt(LocalDateTime.now());
            m1.setUpdatedAt(LocalDateTime.now());
            members.add(m1);

            Member m2 = new Member();
            m2.setCardNo("M20240002");
            m2.setName("陈小红");
            m2.setPhone("13900139002");
            m2.setPassword("123456");
            m2.setEmail("chen@example.com");
            m2.setBirthday(LocalDate.parse("1985-05-20", formatter));
            m2.setPoints(2500);
            m2.setLevel("SILVER");
            m2.setStatus("ACTIVE");
            m2.setCreatedAt(LocalDateTime.now());
            m2.setUpdatedAt(LocalDateTime.now());
            members.add(m2);

            Member m3 = new Member();
            m3.setCardNo("M20240003");
            m3.setName("王小强");
            m3.setPhone("13900139003");
            m3.setPassword("123456");
            m3.setEmail("wang2@example.com");
            m3.setBirthday(LocalDate.parse("1992-08-10", formatter));
            m3.setPoints(12000);
            m3.setLevel("DIAMOND");
            m3.setStatus("ACTIVE");
            m3.setCreatedAt(LocalDateTime.now());
            m3.setUpdatedAt(LocalDateTime.now());
            members.add(m3);

            Member m4 = new Member();
            m4.setCardNo("M20240004");
            m4.setName("赵丽丽");
            m4.setPhone("13900139004");
            m4.setPassword("123456");
            m4.setEmail("zhao2@example.com");
            m4.setBirthday(LocalDate.parse("1988-11-25", formatter));
            m4.setPoints(800);
            m4.setLevel("BRONZE");
            m4.setStatus("ACTIVE");
            m4.setCreatedAt(LocalDateTime.now());
            m4.setUpdatedAt(LocalDateTime.now());
            members.add(m4);

            Member m5 = new Member();
            m5.setCardNo("M20240005");
            m5.setName("孙伟伟");
            m5.setPhone("13900139005");
            m5.setPassword("123456");
            m5.setEmail("sun2@example.com");
            m5.setBirthday(LocalDate.parse("1995-03-08", formatter));
            m5.setPoints(3500);
            m5.setLevel("SILVER");
            m5.setStatus("ACTIVE");
            m5.setCreatedAt(LocalDateTime.now());
            m5.setUpdatedAt(LocalDateTime.now());
            members.add(m5);

            Member m6 = new Member();
            m6.setCardNo("M20240006");
            m6.setName("周杰杰");
            m6.setPhone("13900139006");
            m6.setPassword("123456");
            m6.setEmail("zhou2@example.com");
            m6.setBirthday(LocalDate.parse("1987-06-18", formatter));
            m6.setPoints(15000);
            m6.setLevel("DIAMOND");
            m6.setStatus("ACTIVE");
            m6.setCreatedAt(LocalDateTime.now());
            m6.setUpdatedAt(LocalDateTime.now());
            members.add(m6);

            Member m7 = new Member();
            m7.setCardNo("M20240007");
            m7.setName("吴芳芳");
            m7.setPhone("13900139007");
            m7.setPassword("123456");
            m7.setEmail("wu2@example.com");
            m7.setBirthday(LocalDate.parse("1993-09-22", formatter));
            m7.setPoints(2000);
            m7.setLevel("SILVER");
            m7.setStatus("ACTIVE");
            m7.setCreatedAt(LocalDateTime.now());
            m7.setUpdatedAt(LocalDateTime.now());
            members.add(m7);

            Member m8 = new Member();
            m8.setCardNo("M20240008");
            m8.setName("郑明明");
            m8.setPhone("13900139008");
            m8.setPassword("123456");
            m8.setEmail("zheng2@example.com");
            m8.setBirthday(LocalDate.parse("1991-12-05", formatter));
            m8.setPoints(600);
            m8.setLevel("BRONZE");
            m8.setStatus("ACTIVE");
            m8.setCreatedAt(LocalDateTime.now());
            m8.setUpdatedAt(LocalDateTime.now());
            members.add(m8);

            Member m9 = new Member();
            m9.setCardNo("M20240009");
            m9.setName("王芳芳");
            m9.setPhone("13900139009");
            m9.setPassword("123456");
            m9.setEmail("wang4@example.com");
            m9.setBirthday(LocalDate.parse("1989-04-18", formatter));
            m9.setPoints(7500);
            m9.setLevel("GOLD");
            m9.setStatus("ACTIVE");
            m9.setCreatedAt(LocalDateTime.now());
            m9.setUpdatedAt(LocalDateTime.now());
            members.add(m9);

            Member m10 = new Member();
            m10.setCardNo("M20240010");
            m10.setName("刘强强");
            m10.setPhone("13900139010");
            m10.setPassword("123456");
            m10.setEmail("liu3@example.com");
            m10.setBirthday(LocalDate.parse("1996-07-30", formatter));
            m10.setPoints(1800);
            m10.setLevel("SILVER");
            m10.setStatus("ACTIVE");
            m10.setCreatedAt(LocalDateTime.now());
            m10.setUpdatedAt(LocalDateTime.now());
            members.add(m10);

            Member m11 = new Member();
            m11.setCardNo("M20240011");
            m11.setName("陈美玲");
            m11.setPhone("13900139011");
            m11.setPassword("123456");
            m11.setEmail("chen3@example.com");
            m11.setBirthday(LocalDate.parse("1986-09-12", formatter));
            m11.setPoints(25000);
            m11.setLevel("DIAMOND");
            m11.setStatus("ACTIVE");
            m11.setCreatedAt(LocalDateTime.now());
            m11.setUpdatedAt(LocalDateTime.now());
            members.add(m11);

            Member m12 = new Member();
            m12.setCardNo("M20240012");
            m12.setName("赵小龙");
            m12.setPhone("13900139012");
            m12.setPassword("123456");
            m12.setEmail("zhao3@example.com");
            m12.setBirthday(LocalDate.parse("1994-02-22", formatter));
            m12.setPoints(900);
            m12.setLevel("BRONZE");
            m12.setStatus("ACTIVE");
            m12.setCreatedAt(LocalDateTime.now());
            m12.setUpdatedAt(LocalDateTime.now());
            members.add(m12);

            Member m13 = new Member();
            m13.setCardNo("M20240013");
            m13.setName("孙丽华");
            m13.setPhone("13900139013");
            m13.setPassword("123456");
            m13.setEmail("sun3@example.com");
            m13.setBirthday(LocalDate.parse("1990-11-08", formatter));
            m13.setPoints(4200);
            m13.setLevel("SILVER");
            m13.setStatus("ACTIVE");
            m13.setCreatedAt(LocalDateTime.now());
            m13.setUpdatedAt(LocalDateTime.now());
            members.add(m13);

            Member m14 = new Member();
            m14.setCardNo("M20240014");
            m14.setName("周大海");
            m14.setPhone("13900139014");
            m14.setPassword("123456");
            m14.setEmail("zhou3@example.com");
            m14.setBirthday(LocalDate.parse("1987-06-15", formatter));
            m14.setPoints(18000);
            m14.setLevel("DIAMOND");
            m14.setStatus("ACTIVE");
            m14.setCreatedAt(LocalDateTime.now());
            m14.setUpdatedAt(LocalDateTime.now());
            members.add(m14);

            Member m15 = new Member();
            m15.setCardNo("M20240015");
            m15.setName("吴小雪");
            m15.setPhone("13900139015");
            m15.setPassword("123456");
            m15.setEmail("wu3@example.com");
            m15.setBirthday(LocalDate.parse("1993-03-28", formatter));
            m15.setPoints(6000);
            m15.setLevel("GOLD");
            m15.setStatus("ACTIVE");
            m15.setCreatedAt(LocalDateTime.now());
            m15.setUpdatedAt(LocalDateTime.now());
            members.add(m15);

            for (Member m : members) {
                memberService.save(m);
            }
            System.out.println("初始化会员数据完成");
        }
    }

    private void initProducts() {
        List<Product> existingProducts = productService.getAll();
        Set<String> existingSkus = existingProducts.stream().map(Product::getSku).collect(java.util.stream.Collectors.toSet());
        List<Product> products = new ArrayList<>();

        String[][] productData = {
            {"P0013", "康师傅方便面 5连包", "2", "1", "组", "12.0", "16.8", "红烧牛肉面口味", "noodles.jpg"},
            {"P0014", "旺仔牛奶 245ml", "1", "1", "罐", "3.5", "4.5", "儿童牛奶饮品", "wangzai.jpg"},
            {"P0015", "维达纸巾 3层*10包", "5", "4", "提", "25.0", "35.9", "面巾纸家庭装", "tissue.jpg"},
            {"P0016", "蓝月亮洗衣液 2kg", "5", "4", "瓶", "35.0", "45.9", "深层洁净洗衣液", "laundry.jpg"},
            {"P0017", "美的电饭煲", "6", "2", "台", "150.0", "199.0", "3L容量智能电饭煲", "rice-cooker.jpg"},
            {"P0018", "海尔冰箱 200L", "6", "2", "台", "1200.0", "1599.0", "双门家用冰箱", "refrigerator.jpg"},
            {"P0019", "华为蓝牙耳机", "6", "2", "副", "180.0", "299.0", "无线蓝牙耳机", "earphone.jpg"},
            {"P0020", "安踏运动服套装", "7", "3", "套", "180.0", "299.0", "男女运动套装", "sports.jpg"},
            {"P0021", "青岛啤酒 500ml", "1", "1", "瓶", "3.5", "5.0", "经典啤酒", "beer.jpg"},
            {"P0022", "旺旺雪饼", "2", "1", "包", "8.0", "12.0", "米制零食", "cookies.jpg"},
            {"P0023", "大宝SOD蜜", "5", "4", "瓶", "8.0", "12.0", "滋润保湿霜", "cream.jpg"},
            {"P0024", "飞利浦剃须刀", "5", "4", "个", "150.0", "219.0", "电动剃须刀", "shaver.jpg"}
        };

        for (String[] data : productData) {
            String sku = data[0];
            if (!existingSkus.contains(sku)) {
                Product p = new Product();
                p.setSku(sku);
                p.setName(data[1]);
                p.setCategoryId(Long.parseLong(data[2]));
                p.setSupplierId(Long.parseLong(data[3]));
                p.setUnit(data[4]);
                p.setPurchasePrice(Double.parseDouble(data[5]));
                p.setSalePrice(Double.parseDouble(data[6]));
                p.setDescription(data[7]);
                p.setImageUrl("/api/products/image/" + data[8]);
                p.setStatus("ACTIVE");
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                products.add(p);
            }
        }

        if (!products.isEmpty()) {
            for (Product p : products) {
                productService.save(p);
            }
            System.out.println("添加商品数据完成，共添加 " + products.size() + " 条记录");
        } else {
            System.out.println("商品数据已完整");
        }
    }

    private void initInventory() {
        List<Product> products = productService.getAll();
        List<Warehouse> warehouses = warehouseService.getAll();
        List<Inventory> existingInventory = inventoryService.getAll();
        
        if (!products.isEmpty() && !warehouses.isEmpty()) {
            List<Inventory> inventories = new ArrayList<>();
            
            for (Product product : products) {
                for (Warehouse warehouse : warehouses) {
                    boolean exists = existingInventory.stream()
                        .anyMatch(inv -> inv.getProductId().equals(product.getId()) && 
                                        inv.getWarehouseId().equals(warehouse.getId()));
                    
                    if (!exists) {
                        Inventory inv = new Inventory();
                        inv.setProductId(product.getId());
                        inv.setWarehouseId(warehouse.getId());
                        inv.setQuantity(50 + (int)(Math.random() * 300));
                        inv.setMinStock(10);
                        inv.setMaxStock(500);
                        inventories.add(inv);
                    }
                }
            }
            
            if (!inventories.isEmpty()) {
                for (Inventory inv : inventories) {
                    inventoryService.save(inv);
                }
                System.out.println("补充库存数据完成，新增 " + inventories.size() + " 条库存记录");
            } else {
                System.out.println("库存数据已完整，无需补充");
            }
        }
    }

    private void initPromotions() {
        List<Promotion> existingPromotions = promotionService.getAll();
        
        if (existingPromotions.isEmpty()) {
            List<Promotion> promotions = new ArrayList<>();

            Promotion p1 = new Promotion();
            p1.setName("Summer Sale 2024");
            p1.setType("DISCOUNT");
            p1.setDiscountValue(BigDecimal.valueOf(0.8));
            p1.setMinAmount(BigDecimal.valueOf(100));
            p1.setStartTime(LocalDateTime.now().minusDays(1));
            p1.setEndTime(LocalDateTime.now().plusDays(30));
            p1.setRemark("Summer promotion");
            p1.setStatus("ACTIVE");
            p1.setCreatedAt(LocalDateTime.now());
            p1.setUpdatedAt(LocalDateTime.now());
            promotions.add(p1);

            Promotion p2 = new Promotion();
            p2.setName("Member Exclusive");
            p2.setType("FULL_REDUCTION");
            p2.setDiscountValue(BigDecimal.valueOf(50.0));
            p2.setMinAmount(BigDecimal.valueOf(300));
            p2.setStartTime(LocalDateTime.now());
            p2.setEndTime(LocalDateTime.now().plusDays(15));
            p2.setRemark("Member special offer");
            p2.setStatus("ACTIVE");
            p2.setCreatedAt(LocalDateTime.now());
            p2.setUpdatedAt(LocalDateTime.now());
            promotions.add(p2);

            Promotion p3 = new Promotion();
            p3.setName("Double Points");
            p3.setType("POINT_MULTIPLIER");
            p3.setMinAmount(BigDecimal.valueOf(100));
            p3.setPointMultiplier(2);
            p3.setStartTime(LocalDateTime.now().minusDays(3));
            p3.setEndTime(LocalDateTime.now().plusDays(10));
            p3.setRemark("Double points promotion");
            p3.setStatus("ACTIVE");
            p3.setCreatedAt(LocalDateTime.now());
            p3.setUpdatedAt(LocalDateTime.now());
            promotions.add(p3);

            Promotion p4 = new Promotion();
            p4.setName("国庆特惠");
            p4.setType("DISCOUNT");
            p4.setDiscountValue(BigDecimal.valueOf(0.75));
            p4.setMinAmount(BigDecimal.valueOf(200));
            p4.setStartTime(LocalDateTime.of(2024, 10, 1, 0, 0));
            p4.setEndTime(LocalDateTime.of(2024, 10, 7, 23, 59));
            p4.setRemark("国庆节全场75折优惠");
            p4.setStatus("INACTIVE");
            p4.setCreatedAt(LocalDateTime.now());
            p4.setUpdatedAt(LocalDateTime.now());
            promotions.add(p4);

            Promotion p5 = new Promotion();
            p5.setName("满减大促");
            p5.setType("FULL_REDUCTION");
            p5.setDiscountValue(BigDecimal.valueOf(100.0));
            p5.setMinAmount(BigDecimal.valueOf(500));
            p5.setStartTime(LocalDateTime.now().minusDays(2));
            p5.setEndTime(LocalDateTime.now().plusDays(8));
            p5.setRemark("满500减100");
            p5.setStatus("ACTIVE");
            p5.setCreatedAt(LocalDateTime.now());
            p5.setUpdatedAt(LocalDateTime.now());
            promotions.add(p5);

            Promotion p6 = new Promotion();
            p6.setName("新会员专享");
            p6.setType("FULL_REDUCTION");
            p6.setDiscountValue(BigDecimal.valueOf(30.0));
            p6.setMinAmount(BigDecimal.valueOf(100));
            p6.setStartTime(LocalDateTime.now());
            p6.setEndTime(LocalDateTime.now().plusDays(30));
            p6.setRemark("新注册会员首单立减30元");
            p6.setStatus("ACTIVE");
            p6.setCreatedAt(LocalDateTime.now());
            p6.setUpdatedAt(LocalDateTime.now());
            promotions.add(p6);

            Promotion p7 = new Promotion();
            p7.setName("周末特价");
            p7.setType("DISCOUNT");
            p7.setDiscountValue(BigDecimal.valueOf(0.9));
            p7.setMinAmount(BigDecimal.valueOf(50));
            LocalDate today = LocalDate.now();
            int dayOfWeek = today.getDayOfWeek().getValue();
            int daysUntilSaturday = (7 - dayOfWeek + 6) % 7 + 1;
            LocalDate nextSaturday = today.plusDays(daysUntilSaturday);
            p7.setStartTime(nextSaturday.atStartOfDay());
            p7.setEndTime(nextSaturday.plusDays(1).atTime(23, 59));
            p7.setRemark("周末全场9折");
            p7.setStatus("INACTIVE");
            p7.setCreatedAt(LocalDateTime.now());
            p7.setUpdatedAt(LocalDateTime.now());
            promotions.add(p7);

            Promotion p8 = new Promotion();
            p8.setName("会员日双倍积分");
            p8.setType("POINT_MULTIPLIER");
            p8.setMinAmount(BigDecimal.valueOf(50));
            p8.setPointMultiplier(3);
            p8.setStartTime(LocalDateTime.now().plusDays(7));
            p8.setEndTime(LocalDateTime.now().plusDays(8));
            p8.setRemark("每月8号会员日三倍积分");
            p8.setStatus("ACTIVE");
            p8.setCreatedAt(LocalDateTime.now());
            p8.setUpdatedAt(LocalDateTime.now());
            promotions.add(p8);

            Promotion p9 = new Promotion();
            p9.setName("年末清仓");
            p9.setType("DISCOUNT");
            p9.setDiscountValue(BigDecimal.valueOf(0.6));
            p9.setMinAmount(BigDecimal.valueOf(300));
            p9.setStartTime(LocalDateTime.now().plusDays(60));
            p9.setEndTime(LocalDateTime.now().plusDays(90));
            p9.setRemark("年末清仓大甩卖，全场6折起");
            p9.setStatus("INACTIVE");
            p9.setCreatedAt(LocalDateTime.now());
            p9.setUpdatedAt(LocalDateTime.now());
            promotions.add(p9);

            Promotion p10 = new Promotion();
            p10.setName("开学季特惠");
            p10.setType("DISCOUNT");
            p10.setDiscountValue(BigDecimal.valueOf(0.85));
            p10.setMinAmount(BigDecimal.valueOf(100));
            p10.setStartTime(LocalDateTime.now().minusDays(30));
            p10.setEndTime(LocalDateTime.now().minusDays(1));
            p10.setRemark("开学季文具85折");
            p10.setStatus("EXPIRED");
            p10.setCreatedAt(LocalDateTime.now().minusDays(35));
            p10.setUpdatedAt(LocalDateTime.now().minusDays(1));
            promotions.add(p10);

            for (Promotion p : promotions) {
                promotionService.create(p);
            }
            System.out.println("初始化促销活动数据完成");
        } else {
            for (Promotion promotion : existingPromotions) {
                if ("国庆特惠".equals(promotion.getName())) {
                    promotion.setStartTime(LocalDateTime.of(2024, 10, 1, 0, 0));
                    promotion.setEndTime(LocalDateTime.of(2024, 10, 7, 23, 59));
                    promotion.setStatus("INACTIVE");
                    promotionService.update(promotion.getId(), promotion);
                } else if ("周末特价".equals(promotion.getName())) {
                    LocalDate today = LocalDate.now();
                    int dayOfWeek = today.getDayOfWeek().getValue();
                    int daysUntilSaturday = (7 - dayOfWeek + 6) % 7 + 1;
                    LocalDate nextSaturday = today.plusDays(daysUntilSaturday);
                    promotion.setStartTime(nextSaturday.atStartOfDay());
                    promotion.setEndTime(nextSaturday.plusDays(1).atTime(23, 59));
                    promotion.setStatus("INACTIVE");
                    promotionService.update(promotion.getId(), promotion);
                } else if ("会员日双倍积分".equals(promotion.getName())) {
                    LocalDate nextMonth8th = LocalDate.now().plusMonths(1).withDayOfMonth(8);
                    promotion.setStartTime(nextMonth8th.atStartOfDay());
                    promotion.setEndTime(nextMonth8th.atTime(23, 59));
                    promotion.setStatus("INACTIVE");
                    promotionService.update(promotion.getId(), promotion);
                } else if ("年末清仓".equals(promotion.getName())) {
                    promotion.setStartTime(LocalDateTime.of(2024, 12, 20, 0, 0));
                    promotion.setEndTime(LocalDateTime.of(2024, 12, 31, 23, 59));
                    promotion.setStatus("INACTIVE");
                    promotionService.update(promotion.getId(), promotion);
                }
            }
            System.out.println("更新促销活动时间完成");
        }
    }
}