package nexus.io.model;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import junit.framework.TestCase;
import nexus.io.http.common.sse.SsePacket;
import nexus.io.model.page.CursorPage;

public class SseCursorModelTest extends TestCase {
  private String wire(SsePacket packet) {
    ByteBuffer buffer = packet.toByteBuffer(ByteOrder.LITTLE_ENDIAN);
    assertEquals(ByteOrder.LITTLE_ENDIAN, buffer.order());
    return StandardCharsets.UTF_8.decode(buffer).toString();
  }

  public void testLegacyRawData() {
    assertEquals("id:1\r\nevent:e\r\ndata:a\nb\r\n\r\n", wire(new SsePacket("e", "a\nb").id(1)));
    assertEquals("\r\n", wire(new SsePacket()));
  }

  public void testLfMultiline() {
    SsePacket packet = new SsePacket("事件", "中\r\n\rb\n").id(8).lineEnding(SsePacket.LineEnding.LF).multiline(true);
    assertEquals("id:8\nevent:事件\ndata:中\ndata:\ndata:b\ndata:\n\n", wire(packet));
  }

  public void testCrlfMultiline() {
    SsePacket packet = new SsePacket(new byte[] { 10 }).multiline(true);
    assertEquals("data:\r\ndata:\r\n\r\n", wire(packet));
    packet.setData(new byte[0]);
    assertEquals("data:\r\n\r\n", wire(packet));
  }

  public void testCursorPage() {
    assertEquals(Boolean.FALSE, new CursorPage<>().getIsLast());
    CursorPage<String> page = CursorPage.empty();
    assertNull(page.getCursor());
    assertTrue(page.getIsLast());
    assertEquals(Long.valueOf(0), page.getTotal());
    page.getList().add("a");
    assertTrue(CursorPage.empty().getList().isEmpty());
  }
}
