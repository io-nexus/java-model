# java-model

`nexus.io:java-model:1.2.8` 提供多个 Java 项目共用的数据模型。版本可由 [nexus-bom](https://github.com/io-nexus/nexus-bom) 管理。早期同版本 JAR 若缺少以下接口，请先从本仓库安装当前源码。

## 游标分页

```java
import java.util.Arrays;
import nexus.io.model.page.CursorPage;

// 参数依次是下一页游标、是否末页、当前页数据、总数。
CursorPage<String> page = new CursorPage<>("next-42", false, Arrays.asList("A", "B"), 5L);
CursorPage<String> empty = CursorPage.empty();
```

[CursorPage](src/main/java/nexus/io/model/page/CursorPage.java#L17-L31) 只承载结果，不计算游标或查询总数。`empty()` 返回空列表，游标为 `null`，`getIsLast()` 为 `true`，总数为 `0L`。

## 多行 SSE 事件

```java
import nexus.io.http.common.sse.SsePacket;

SsePacket packet = new SsePacket("progress", "第一行\n第二行")
    .id(42).lineEnding(SsePacket.LineEnding.LF).multiline(true);
```

[SsePacket](src/main/java/nexus/io/http/common/sse/SsePacket.java#L96-L145) 默认使用 CRLF，默认不拆分数据行。上例对同一个事件的每一行分别写入 `data:`，并用 LF 分隔；要发送多个事件，应分别构造数据包。
