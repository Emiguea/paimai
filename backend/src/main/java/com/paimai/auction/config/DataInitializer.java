package com.paimai.auction.config;

import com.paimai.auction.entity.Item;
import com.paimai.auction.entity.User;
import com.paimai.auction.repository.ItemRepository;
import com.paimai.auction.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Profile("default")
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setEmail("admin@auction.com");
            admin.setNickname("管理员");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
            
            User seller = new User();
            seller.setUsername("seller");
            seller.setPassword("seller123");
            seller.setEmail("seller@auction.com");
            seller.setNickname("卖家用户");
            seller.setRole(User.Role.SELLER);
            userRepository.save(seller);
            
            User buyer1 = new User();
            buyer1.setUsername("buyer1");
            buyer1.setPassword("buyer123");
            buyer1.setEmail("buyer1@auction.com");
            buyer1.setNickname("买家一");
            userRepository.save(buyer1);
            
            User buyer2 = new User();
            buyer2.setUsername("buyer2");
            buyer2.setPassword("buyer123");
            buyer2.setEmail("buyer2@auction.com");
            buyer2.setNickname("买家二");
            userRepository.save(buyer2);
        }
        
        if (itemRepository.count() == 0) {
            Item item1 = new Item();
            item1.setName("清代青花瓷瓶");
            item1.setDescription("清代乾隆年间官窑青花瓷瓶，高约35厘米，保存完好，釉色温润如玉，纹饰精美绝伦，具有极高的收藏价值和艺术价值。此瓶历经数百年岁月洗礼，依然光彩照人，是瓷器收藏中的精品之作。");
            item1.setStartPrice(new BigDecimal("10000"));
            item1.setCurrentPrice(new BigDecimal("10000"));
            item1.setIncrementPrice(new BigDecimal("500"));
            item1.setStartTime(LocalDateTime.now());
            item1.setEndTime(LocalDateTime.now().plusHours(24));
            item1.setSellerId(2L);
            item1.setStatus(Item.AuctionStatus.ONGOING);
            item1.setImageUrl("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=antique%20Chinese%20blue%20and%20white%20porcelain%20vase%20qing%20dynasty%20elegant%20display&image_size=square_hd");
            itemRepository.save(item1);
            
            Item item2 = new Item();
            item2.setName("限量版劳力士手表");
            item2.setDescription("劳力士Submariner系列限量版腕表，全自动机械机芯，防水深度300米，蓝宝石水晶镜面，904L不锈钢表壳表带。此表为专柜正品，附带全套包装和保修卡，收藏自用两相宜。");
            item2.setStartPrice(new BigDecimal("50000"));
            item2.setCurrentPrice(new BigDecimal("50000"));
            item2.setIncrementPrice(new BigDecimal("2000"));
            item2.setStartTime(LocalDateTime.now().plusHours(2));
            item2.setEndTime(LocalDateTime.now().plusHours(26));
            item2.setSellerId(2L);
            item2.setStatus(Item.AuctionStatus.PUBLISHED);
            item2.setImageUrl("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=luxury%20Rolex%20Submariner%20watch%20premium%20display%20elegant%20lighting&image_size=square_hd");
            itemRepository.save(item2);
            
            Item item3 = new Item();
            item3.setName("名家字画真迹");
            item3.setDescription("当代著名画家齐白石晚年作品《虾趣图》，纸本设色，尺寸68x68cm。此画笔墨精练，气韵生动，虾体透明游动，栩栩如生。附有权威鉴定证书，是书画收藏中的珍品。");
            item3.setStartPrice(new BigDecimal("80000"));
            item3.setCurrentPrice(new BigDecimal("80000"));
            item3.setIncrementPrice(new BigDecimal("5000"));
            item3.setStartTime(LocalDateTime.now().minusHours(1));
            item3.setEndTime(LocalDateTime.now().minusMinutes(30));
            item3.setSellerId(2L);
            item3.setStatus(Item.AuctionStatus.ENDED);
            item3.setHighestBidderId(3L);
            item3.setCurrentPrice(new BigDecimal("95000"));
            item3.setImageUrl("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=traditional%20Chinese%20ink%20painting%20shrimp%20artwork%20elegant%20calligraphy&image_size=square_hd");
            itemRepository.save(item3);
            
            Item item4 = new Item();
            item4.setName("稀有古籍善本");
            item4.setDescription("明代万历年间刻本《本草纲目》残卷，共12册，保存基本完好。此版本为李时珍亲自审定的早期版本，具有极高的文献价值和收藏价值。配有定制红木书盒。");
            item4.setStartPrice(new BigDecimal("200000"));
            item4.setCurrentPrice(new BigDecimal("200000"));
            item4.setIncrementPrice(new BigDecimal("10000"));
            item4.setStartTime(LocalDateTime.now().plusDays(1));
            item4.setEndTime(LocalDateTime.now().plusDays(3));
            item4.setSellerId(2L);
            item4.setStatus(Item.AuctionStatus.DRAFT);
            item4.setImageUrl("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=ancient%20Chinese%20rare%20books%20old%20manuscripts%20wooden%20display&image_size=square_hd");
            itemRepository.save(item4);
            
            Item item5 = new Item();
            item5.setName("翡翠冰种手镯");
            item5.setDescription("缅甸老坑冰种翡翠手镯，内径58mm，条宽14mm，厚度8mm。玉质细腻温润，通透度高，色泽均匀，无纹无裂。附带国家珠宝玉石质量监督检验中心鉴定证书。");
            item5.setStartPrice(new BigDecimal("30000"));
            item5.setCurrentPrice(new BigDecimal("30000"));
            item5.setIncrementPrice(new BigDecimal("1500"));
            item5.setStartTime(LocalDateTime.now());
            item5.setEndTime(LocalDateTime.now().plusHours(48));
            item5.setSellerId(2L);
            item5.setStatus(Item.AuctionStatus.ONGOING);
            item5.setImageUrl("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=premium%20jadeite%20jade%20bracelet%20icy%20translucent%20elegant%20display&image_size=square_hd");
            itemRepository.save(item5);
        }
        
        System.out.println("========================================");
        System.out.println("     在线拍卖平台启动成功！");
        System.out.println("========================================");
        System.out.println("后端API地址: http://localhost:8080");
        System.out.println("H2控制台: http://localhost:8080/h2-console");
        System.out.println("WebSocket端点: ws://localhost:8080/ws");
        System.out.println("========================================");
        System.out.println("测试用户账号:");
        System.out.println("  管理员: admin / admin123");
        System.out.println("  卖家: seller / seller123");
        System.out.println("  买家1: buyer1 / buyer123");
        System.out.println("  买家2: buyer2 / buyer123");
        System.out.println("========================================");
    }
}
