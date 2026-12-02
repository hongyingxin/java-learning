# Day 5：集合与对象相等性练习

聊天室里同一个用户 ID 只能出现一次：先用 Set<Long> 实现加入、退出与人数查询。再思考何时需要 Set<User>；无需为了去重先创建复杂对象。

完成后让导师 Review。验收重点：能选 List/Map/Set；能解释 remove 重载、Map 键类型，以及为什么重写 equals 时必须同步考虑 hashCode。

先自己尝试，不因示例可运行就记为练习完成。

## 泛型补充任务

自己定义并使用 ApiResponse<Integer> 表达聊天室人数，观察 getData 返回值的类型约束。参考 GenericResponseDemo 的结构，但练习代码由你完成。
