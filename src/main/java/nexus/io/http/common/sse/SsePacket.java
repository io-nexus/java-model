package nexus.io.http.common.sse;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

import nexus.io.http.common.HttpResponsePacket;

public class SsePacket extends HttpResponsePacket {
  private static final byte[] CRLF = { 13, 10 };
  private static final byte[] LF = { 10 };
  public enum LineEnding { CRLF, LF }

  private static final byte[] idBytes = { 105, 100, 58 };
  private static final byte[] eventBytes = { 101, 118, 101, 110, 116, 58 };
  private static final byte[] dataBytes = { 100, 97, 116, 97, 58 };

  private static final long serialVersionUID = 1L;
  private LineEnding ending = LineEnding.CRLF;
  private boolean multiline;

  private Long eventId;
  private String event;
  private byte[] data;

  public Long getEventId() {
    return eventId;
  }

  public void setEventId(Long eventId) {
    this.eventId = eventId;
  }

  public String getEvent() {
    return event;
  }

  public void setEvent(String event) {
    this.event = event;
  }

  public byte[] getData() {
    return data;
  }

  public void setData(byte[] data) {
    this.data = data;
  }

  public SsePacket(Long id, String event, byte[] data) {
    this.eventId = id;
    this.event = event;
    this.data = data;
  }

  public SsePacket(String event, byte[] data) {
    this.event = event;
    this.data = data;
  }

  public SsePacket(String event, String data) {
    this(event, data.getBytes(StandardCharsets.UTF_8));
  }

  public SsePacket(byte[] data) {
    this.data = data;
  }

  public SsePacket(String data) {
    this(null, data);
  }

  public SsePacket() {
  }

  public SsePacket id(int i) {
    eventId = ((long) i);
    return this;
  }

  public SsePacket id(Long id) {
    eventId = (id);
    return this;
  }

  public SsePacket event(String event) {
    this.event = event;
    return this;
  }

  public SsePacket data(byte[] data) {
    this.data = data;
    return this;
  }

  public SsePacket lineEnding(LineEnding ending) {
    this.ending = ending;
    return this;
  }

  /** Prefix each logical line with data:, retaining empty lines. Default: raw data bytes. */
  public SsePacket multiline(boolean multiline) {
    this.multiline = multiline;
    return this;
  }

  @Override
  public ByteBuffer toByteBuffer(ByteOrder byteOrder) {
    byte[] eol = ending == LineEnding.LF ? LF : CRLF;
    byte[] id = eventId == null ? null : eventId.toString().getBytes(StandardCharsets.UTF_8);
    byte[] name = event == null ? null : event.getBytes(StandardCharsets.UTF_8);
    int size = eol.length;
    if (id != null) size += idBytes.length + id.length + eol.length;
    if (name != null) size += eventBytes.length + name.length + eol.length;
    if (data != null) size += writeData(null, eol);
    ByteBuffer buffer = ByteBuffer.allocate(size).order(byteOrder);
    if (id != null) buffer.put(idBytes).put(id).put(eol);
    if (name != null) buffer.put(eventBytes).put(name).put(eol);
    if (data != null) writeData(buffer, eol);
    buffer.put(eol).flip();
    return buffer;
  }

  // A null target measures the exact wire size using the same line boundaries.
  private int writeData(ByteBuffer target, byte[] eol) {
    int size = 0;
    int start = 0;
    while (start <= data.length) {
      int end = multiline ? start : data.length;
      while (end < data.length && data[end] != '\r' && data[end] != '\n') end++;
      size += dataBytes.length + end - start + eol.length;
      if (target != null) target.put(dataBytes).put(data, start, end - start).put(eol);
      start = end + 1;
      if (start < data.length && data[end] == '\r' && data[start] == '\n') start++;
    }
    return size;
  }
}