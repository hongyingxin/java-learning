# Day 5：集合与对象相等性

## 学习目标

复习聊天已讲内容，通过现有语音社交场景理解 Java 与 TypeScript 的差异。日程编号代表主题，不代表已经完成验收。

## 知识点优先级

必须掌握下列核心规则及调用行为；理解即可：示例中嵌套 static class 用于让单文件可运行，实际项目通常拆成多个文件；源码和性能细节后续按需学习。

## 核心概念、前端对照与 Java 语法

- List 有序、允许重复、可按位置访问；ArrayList 是常见实现。对应 TS Array，但 API 为 add/get/set/size。
- Map 用 key 查 value，HashMap 不保证遍历顺序；需要插入顺序可用 LinkedHashMap。
- Set 保存不重复元素，HashSet 不保证遍历顺序；需要插入顺序可用 LinkedHashSet。
- 泛型参数必须是引用类型，写 List<Integer> 而不是 List<int>；装箱/拆箱连接基本类型与包装类。
- remove(int) 按下标，remove(Object) 按值；整数列表按值删除要明确包装类型。
- Map.get 接收 Object，因此 Long 键用 Integer 查找可能可以编译但返回 null。
- getOrDefault 仅在键不存在时提供默认值，不替换已有 null。
- List.contains、indexOf、按值 remove 使用 equals 判断匹配；ArrayList 不依赖 hashCode 定位。
- HashMap 的键及 HashSet 的元素需要遵循 equals/hashCode 约定；Map 的值并非仅因存入就要求重写两者。
- 自定义类默认 equals 按身份，String、Long 等常用值类型已实现合适规则。equals 相等必有相同 hashCode，反过来不成立。
- 根据哈希定位后再判断相等；参与 equals/hashCode 的字段在存入后不能随意改变。首选不可变键，如 Long、String。
- Objects.hash(id) 为示例方便，并非要求所有对象都按 ID 比较；真实项目需明确身份、值对象和 ID 生命周期。
- JS Set/Map 对普通对象按身份比较，Java HashSet/HashMap 可以通过对象的 equals/hashCode 定义相等性。

## 可运行代码示例

打开 `examples/day-05/CollectionsDemo.java`，在 IDEA 中运行 main；另运行 `UserEqualityDemo` 查看按 ID 去重与可变键反例。每个示例自包含，不依赖前一天的类。完整代码保存在该文件中。

终端在项目根目录执行：

```bash
mkdir -p examples/day-05/out
javac -encoding UTF-8 -d examples/day-05/out examples/day-05/*.java
java -cp examples/day-05/out CollectionsDemo
```

## 实际项目应用场景

用户资料建模、注册后通知，以及聊天室成员维护。示例只在本地打印，不调用外部服务或数据库。

## 常见错误与注意事项

不要把 JS/TS 的结构类型、数组方法和对象相等行为直接照搬到 Java。先明确声明类型、实际对象类型及集合操作的比较规则。嵌套类仅用于演示组织，不是业务分层建议。

## 实战练习

聊天室里同一个用户 ID 只能出现一次：先用 Set<Long> 实现加入、退出与人数查询。再思考何时需要 Set<User>；无需为了去重先创建复杂对象。

任务同时记录在 `exercises/day-05/README.md`；没有提供练习答案。

## 学习验收

能选 List/Map/Set；能解释 remove 重载、Map 键类型，以及为什么重写 equals 时必须同步考虑 hashCode。 以实际理解和代码审查为准，不强制面试口述。

## 本章总结

运行时观察结果，回到代码解释行为；示例通过仅说明示例可运行，不说明学习者已掌握。

## 参考资料

- https://liaoxuefeng.com/books/java/collection/index.html
- https://dev.java/learn/api/collections-framework/

## 自然关联的经典题：为什么重写 equals 时也要重写 hashCode？

因为哈希集合先根据哈希值缩小范围，再按相等性匹配。只重写 equals 可能使逻辑相等的对象无法被正确查找、去重。相等对象必须有相同哈希值；哈希相同的对象仍可能不同。结合 UserEqualityDemo 理解即可，不要求背诵或单独口述。

反例故意提供可变 key，JDK 21 下运行会展示修改 ID 后 contains 为 false 而 size 仍为 1；不要把这个反例当作业务实现。
