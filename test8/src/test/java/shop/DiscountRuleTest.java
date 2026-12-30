package shop;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * DiscountRule 单元测试：覆盖 R1–R8。
 * 24 条合法输入用例（含 1000 元边界、周二/非周二、三类品类、四舍五入）+ 7 条非法输入用例。
 */
class DiscountRuleTest {

    private final DiscountRule rule = new DiscountRule();

    /** 2026-12-15 为周二（会员日）；2026-12-16 为周三；2026-12-13 为周日。 */
    private static final LocalDate TUE = LocalDate.of(2026, 12, 15);
    private static final LocalDate WED = LocalDate.of(2026, 12, 16);
    private static final LocalDate SUN = LocalDate.of(2026, 12, 13);

    static Stream<Arguments> validCases() {
        return Stream.of(
                // ---------- 非会员日：仅会员折扣 R1–R4 ----------
                Arguments.of("TC01 周三 金卡 500 生鲜", MemberType.GOLD, 500.00, WED, Category.FRESH, 400.00),
                Arguments.of("TC02 周三 金卡 1000 洗护", MemberType.GOLD, 1000.00, WED, Category.DAILY, 800.00),
                Arguments.of("TC03 周三 金卡 0.01 其他", MemberType.GOLD, 0.01, WED, Category.OTHER, 0.01),
                Arguments.of("TC04 周三 银卡 500 生鲜", MemberType.SILVER, 500.00, WED, Category.FRESH, 450.00),
                Arguments.of("TC05 周三 银卡 1000 洗护", MemberType.SILVER, 1000.00, WED, Category.DAILY, 900.00),
                Arguments.of("TC06 周三 银卡 1234.56 其他", MemberType.SILVER, 1234.56, WED, Category.OTHER, 1111.10),
                Arguments.of("TC07 周三 普通 999.99 其他", MemberType.NORMAL, 999.99, WED, Category.OTHER, 999.99),
                Arguments.of("TC08 周三 普通 1000.00 其他（R4 边界）", MemberType.NORMAL, 1000.00, WED, Category.OTHER, 950.00),
                Arguments.of("TC09 周三 普通 1000.01 其他", MemberType.NORMAL, 1000.01, WED, Category.OTHER, 950.01),
                Arguments.of("TC10 周日 普通 500 生鲜（非周二无品类折扣）", MemberType.NORMAL, 500.00, SUN, Category.FRESH, 500.00),

                // ---------- 会员日（周二）：会员折扣 × 品类折扣 R5–R7 ----------
                Arguments.of("TC11 周二 普通 500 生鲜", MemberType.NORMAL, 500.00, TUE, Category.FRESH, 440.00),
                Arguments.of("TC12 周二 普通 500 洗护", MemberType.NORMAL, 500.00, TUE, Category.DAILY, 425.00),
                Arguments.of("TC13 周二 普通 500 其他", MemberType.NORMAL, 500.00, TUE, Category.OTHER, 500.00),
                Arguments.of("TC14 周二 普通 1000.00 生鲜（边界+叠加）", MemberType.NORMAL, 1000.00, TUE, Category.FRESH, 836.00),
                Arguments.of("TC15 周二 普通 1000.00 洗护（边界+叠加）", MemberType.NORMAL, 1000.00, TUE, Category.DAILY, 807.50),
                Arguments.of("TC16 周二 普通 999.99 生鲜", MemberType.NORMAL, 999.99, TUE, Category.FRESH, 879.99),
                Arguments.of("TC17 周二 金卡 500 生鲜", MemberType.GOLD, 500.00, TUE, Category.FRESH, 352.00),
                Arguments.of("TC18 周二 金卡 1000.00 洗护", MemberType.GOLD, 1000.00, TUE, Category.DAILY, 680.00),
                Arguments.of("TC19 周二 金卡 123.45 生鲜（四舍五入）", MemberType.GOLD, 123.45, TUE, Category.FRESH, 86.91),
                Arguments.of("TC20 周二 金卡 500 其他", MemberType.GOLD, 500.00, TUE, Category.OTHER, 400.00),
                Arguments.of("TC21 周二 银卡 500 生鲜", MemberType.SILVER, 500.00, TUE, Category.FRESH, 396.00),
                Arguments.of("TC22 周二 银卡 1000.00 洗护", MemberType.SILVER, 1000.00, TUE, Category.DAILY, 765.00),
                Arguments.of("TC23 周二 银卡 500 其他", MemberType.SILVER, 500.00, TUE, Category.OTHER, 450.00),
                Arguments.of("TC24 周二 普通 0.15 生鲜（四舍五入）", MemberType.NORMAL, 0.15, TUE, Category.FRESH, 0.13)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validCases")
    @DisplayName("合法输入：应付金额计算（R1–R7）")
    void checkoutValid(String name, MemberType type, double amount,
                       LocalDate date, Category category, double expected) {
        assertEquals(expected, rule.checkout(type, amount, date, category), 1e-9, name);
    }

    static Stream<Arguments> invalidCases() {
        return Stream.of(
                Arguments.of("TC25 会员类型为空", null, 100.0, WED, Category.FRESH),
                Arguments.of("TC26 日期为空", MemberType.GOLD, 100.0, null, Category.FRESH),
                Arguments.of("TC27 品类为空", MemberType.GOLD, 100.0, WED, null),
                Arguments.of("TC28 金额为 0", MemberType.GOLD, 0.0, WED, Category.FRESH),
                Arguments.of("TC29 金额为负", MemberType.GOLD, -100.0, WED, Category.FRESH),
                Arguments.of("TC30 金额为 NaN", MemberType.GOLD, Double.NaN, WED, Category.FRESH),
                Arguments.of("TC31 金额为 Infinity", MemberType.GOLD, Double.POSITIVE_INFINITY, WED, Category.FRESH)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCases")
    @DisplayName("非法输入：抛出 IllegalArgumentException（R8）")
    void checkoutInvalid(String name, MemberType type, double amount,
                         LocalDate date, Category category) {
        assertThrows(IllegalArgumentException.class,
                () -> rule.checkout(type, amount, date, category), name);
    }
}
