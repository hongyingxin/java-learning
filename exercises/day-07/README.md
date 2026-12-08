# Day 7 练习

## 异常处理

在个人副本中运行 ExceptionDemo，先预测空白昵称和有效昵称的输出，再运行验证。指出异常抛出后哪些语句被跳过，哪些继续执行；不新增复杂业务模块。受检异常、注解与反射练习随课程继续补充。

## 受检异常

在 CheckedExceptionDemo 的个人副本中临时删除 readConfig 的 throws IOException，查看编译提示并修复；区分声明传播和实际抛出的语句。

## finally

阅读 FinallyDemo，先预测成功、失败和 return 场景的日志顺序，再运行；在个人副本中于 process 的成功路径添加 return，观察哪些后续语句仍执行。

## 自动关闭资源

在 ResourceDemo 的个人副本中读取两行，保持读取逻辑在 try 内；解释为何不再手写 close。

## 注解

在 AnnotationDemo 个人副本中改错子类的方法名，保留 @Override 观察编译器如何检查重写，读懂错误后修复。

## 反射

在 ReflectionDemo 的个人副本中拼错 getMethod 的方法名，观察错误发生阶段后修复。普通业务仍使用直接方法调用。

## 注解与反射串联（理解即可）

在 RuntimeAnnotationDemo 的个人副本中移除 rename 上的 @Action，观察读取标记与显式 invoke 的独立性。不要求自己实现框架。
