package shop;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** 演示入口：展示三种会员在普通日与会员日的结算结果。 */
public class Main {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd E");

    public static void main(String[] args) {
        DiscountRule rule = new DiscountRule();
        LocalDate normalDay = LocalDate.of(2026, 12, 16); // 周三
        LocalDate memberDay = LocalDate.of(2026, 12, 15); // 周二

        System.out.println("=== 超市结算系统 · 折扣计算演示 ===");
        show(rule, MemberType.NORMAL, 999.99, normalDay, Category.FRESH);
        show(rule, MemberType.NORMAL, 1000.00, normalDay, Category.FRESH);
        show(rule, MemberType.GOLD, 500.00, normalDay, Category.DAILY);
        show(rule, MemberType.SILVER, 1200.00, normalDay, Category.FRESH);
        System.out.println("--- 会员日（周二）---");
        show(rule, MemberType.NORMAL, 500.00, memberDay, Category.FRESH);
        show(rule, MemberType.GOLD, 500.00, memberDay, Category.DAILY);
        show(rule, MemberType.SILVER, 1200.00, memberDay, Category.DAILY);
        show(rule, MemberType.NORMAL, 1000.00, memberDay, Category.FRESH);
    }

    private static void show(DiscountRule rule, MemberType type, double amount,
                             LocalDate date, Category category) {
        double payable = rule.checkout(type, amount, date, category);
        System.out.printf("%s | %8.2f 元 | %s | %-6s -> 应付 %8.2f 元%n",
                date.format(FMT), amount, type, category, payable);
    }
}
