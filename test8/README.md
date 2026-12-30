# 超市结算系统 · 折扣计算与测试

一个 Java 17 教学工程：实现超市会员折扣 + 会员日品类折扣，并配套 JUnit 5 单元测试。
可直接用于“需求 → 开发 → 测试用例设计 → 测试代码实现”完整实验。

## 1. 需求规则（R1–R8）

| 编号 | 规则 |
| --- | --- |
| R1 | 金卡 GOLD：不限金额，8 折（0.80） |
| R2 | 银卡 SILVER：不限金额，9 折（0.90） |
| R3 | 普通 NORMAL 且金额 < 1000：全款（1.00） |
| R4 | 普通 NORMAL 且金额 ≥ 1000：9.5 折（0.95） |
| R5 | 每周二为会员日；非周二无品类折扣 |
| R6 | 周二：生鲜肉菜 FRESH 8.8 折（0.88）、洗护粮油 DAILY 8.5 折（0.85）、其他 OTHER 无折扣 |
| R7 | 会员折扣 × 品类折扣 相乘叠加；结果四舍五入保留两位小数 |
| R8 | 金额 ≤ 0、类型/日期/品类为空、金额 NaN/Infinity → 抛 `IllegalArgumentException` |

**教学简化假设**：一次结算只归属一个品类（按主品类处理），不做多品类金额分摊。

## 2. 目录结构

```
src/main/java/shop/
  MemberType.java    会员类型枚举
  Category.java      商品品类枚举
  DiscountRule.java  核心折扣规则（checkout 方法）
  Main.java          演示入口
src/test/java/shop/
  DiscountRuleTest.java  31 条测试（24 正常 + 7 异常）
tools/
  RunAllTests.java       无 Maven 时的本地测试运行器
pom.xml                  Maven 构建（JUnit 5.10.1）
```

## 3. 运行方式

### 方式 A：Maven（推荐，需本机有 mvn）

```bash
mvn test                 # 运行全部测试
mvn package              # 打包为 target/supermarket-checkout-1.0.0.jar
java -jar target/supermarket-checkout-1.0.0.jar   # 运行演示
```

### 方式 B：无 Maven，用本地 JDK + JUnit jar

```bash
# 1) 编译主代码
javac -encoding UTF-8 -d build/classes src/main/java/shop/*.java
# 2) 编译测试代码（classpath 指向本地 JUnit 5.10.1 jars）
javac -encoding UTF-8 -cp "build/classes;<JUnit_CP>" -d build/test-classes src/test/java/shop/*.java
# 3) 编译运行器并运行
javac -encoding UTF-8 -cp "<JUnit_CP>" -d build/tools tools/RunAllTests.java
java -cp "build/classes;build/test-classes;build/tools;<JUnit_CP>" RunAllTests
# 4) 演示
java -Dfile.encoding=UTF-8 -cp build/classes shop.Main
```

`<JUnit_CP>` 为本机 `~/.m2/repository` 下 junit-jupiter-api/params/engine 5.10.1、
junit-platform commons/engine/launcher 1.10.1、opentest4j 1.2.0、apiguardian-api 1.0.0 的 jar 路径，分号分隔。

## 4. 测试用例设计

| 分组 | 用例 | 覆盖点 |
| --- | --- | --- |
| 普通日会员折扣 | TC01–TC08 | R1–R4；含 999.99 / 1000.00 / 1000.01 边界、0.01 下限 |
| 周二 × 普通会员 | TC09–TC13 | R5–R7；生鲜/洗护/其他品类，含 1200 大额 |
| 周二 × 金卡 | TC14–TC16 | 会员折扣 × 品类折扣叠加 |
| 周二 × 银卡 | TC17–TC19 | 会员折扣 × 品类折扣叠加 |
| 会员日 × 1000 元边界 | TC20–TC24 | R4+R6+R7 组合；四舍五入 |
| 非法输入 | 7 条 | R8：空类型/空日期/空品类/0/负数/NaN/Infinity |

完整用例与预期值见 `src/test/java/shop/DiscountRuleTest.java` 的 `validCases()`。

## 5. 验证结果

本机 JDK 17 + JUnit 5.10.1 实测：**31 tests / PASS 31 / FAIL 0**（详见 `测试运行结果.txt`）。

## 6. 课堂用法建议

1. 先发需求规则，让学生自己写判定表与用例，再发代码。
2. 让学生运行 `mvn test` 。
3. 变异练习：把 `DiscountRule.memberRate()` 中的 `>= 0` 改成 `> 0`，重跑测试，观察 TC06、TC20、TC21、TC22 变红——体会边界用例的价值。
4. 再把 `DayOfWeek.TUESDAY` 改成 `DayOfWeek.WEDNESDAY`，观察所有周二用例变红。
