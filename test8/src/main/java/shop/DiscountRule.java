package shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * 超市结算折扣规则（R1–R8）。
 *
 * 纯计算、无状态：相同入参永远得到相同结果，便于单元测试与回归验证。
 * 折扣叠加策略（R7）：应付金额 = amount × 会员折扣 × 品类折扣，保留两位小数。
 */
public class DiscountRule {

    private static final BigDecimal RATE_GOLD = new BigDecimal("0.80");
    private static final BigDecimal RATE_SILVER = new BigDecimal("0.90");
    private static final BigDecimal RATE_NORMAL_LARGE = new BigDecimal("0.95");
    private static final BigDecimal RATE_NORMAL_SMALL = new BigDecimal("1.00");
    private static final BigDecimal RATE_FRESH = new BigDecimal("0.88");
    private static final BigDecimal RATE_DAILY = new BigDecimal("0.85");
    private static final BigDecimal RATE_NONE = new BigDecimal("1.00");
    private static final BigDecimal THRESHOLD = new BigDecimal("1000");

    /**
     * 计算应付金额。
     *
     * @param type     会员类型，非空
     * @param amount   消费金额，必须大于 0
     * @param date     结算日期，非空
     * @param category 商品品类，非空
     * @return 应付金额，四舍五入保留两位小数
     * @throws IllegalArgumentException 任一参数非法（R8）
     */
    public double checkout(MemberType type, double amount, LocalDate date, Category category) {
        validate(type, amount, date, category);

        BigDecimal memberRate = memberRate(type, amount);
        BigDecimal categoryRate = categoryRate(date, category);

        return BigDecimal.valueOf(amount)
                .multiply(memberRate)
                .multiply(categoryRate)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /** 会员折扣：会员类型优先于金额（R1–R4）。 */
    private BigDecimal memberRate(MemberType type, double amount) {
        switch (type) {
            case GOLD:
                return RATE_GOLD;
            case SILVER:
                return RATE_SILVER;
            case NORMAL:
                // 修复：R4 规定金额“大于或等于 1000”即享 9.5 折，原代码用 > 0 漏掉了 1000.00 边界
                return BigDecimal.valueOf(amount).compareTo(THRESHOLD) >= 0
                        ? RATE_NORMAL_LARGE
                        : RATE_NORMAL_SMALL;
            default:
                throw new IllegalArgumentException("未知会员类型: " + type);
        }
    }

    /** 会员日品类折扣：仅周二生效（R5–R6）。 */
    private BigDecimal categoryRate(LocalDate date, Category category) {
        if (date.getDayOfWeek() != DayOfWeek.TUESDAY) {
            return RATE_NONE;
        }
        switch (category) {
            case FRESH:
                return RATE_FRESH;
            case DAILY:
                return RATE_DAILY;
            default:
                return RATE_NONE;
        }
    }

    /** 非法输入统一抛 IllegalArgumentException（R8）。 */
    private void validate(MemberType type, double amount, LocalDate date, Category category) {
        if (type == null) {
            throw new IllegalArgumentException("会员类型不能为空");
        }
        if (date == null) {
            throw new IllegalArgumentException("结算日期不能为空");
        }
        if (category == null) {
            throw new IllegalArgumentException("商品品类不能为空");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("金额必须是有限数值");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("金额必须大于 0");
        }
    }
}
